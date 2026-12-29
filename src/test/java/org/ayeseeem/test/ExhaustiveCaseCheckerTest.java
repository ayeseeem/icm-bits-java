package org.ayeseeem.test;

import static org.ayeseeem.say.java.util.SetSupport.setOf;
import static org.ayeseeem.test.ExhaustiveCaseChecker.checkResultFor;
import static org.ayeseeem.test.ExhaustiveCaseCheckerTest.Case.ONE;
import static org.ayeseeem.test.ExhaustiveCaseCheckerTest.Case.THREE;
import static org.ayeseeem.test.ExhaustiveCaseCheckerTest.Case.TWO;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class ExhaustiveCaseCheckerTest {

    enum Case {
        ONE, TWO, THREE
    }

    @Test
    public void testCheckAllFor_SimpleExamples() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        subject.checkAllFor(Case::name,
                checkResultFor(ONE, is("ONE")),
                checkResultFor(TWO, is("TWO")),
                checkResultFor(THREE, is("THREE"))
                );

        subject.checkAllFor(Case::ordinal,
                checkResultFor(ONE, is(0)),
                checkResultFor(TWO, is(1)),
                checkResultFor(THREE, is(2))
                );

        subject.checkAllFor(o -> o.ordinal() + 1,
                checkResultFor(ONE, is(1)),
                checkResultFor(TWO, is(2)),
                checkResultFor(THREE, is(3))
                );
    }

    @Test
    public void testCheckAllFor_FailingResult() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            subject.checkAllFor(Case::name,
                    checkResultFor(ONE, is("ONE")),
                    checkResultFor(TWO, is("FAILHERE")),
                    checkResultFor(THREE, is("THREE"))
                    );
        });
        assertThat(e.getMessage(), containsString("Checking TWO"));
        assertThat(e.getMessage(), containsString("Expected: is \"FAILHERE\""));
        assertThat(e.getMessage(), containsString("but: was \"TWO\""));
    }

    @Test
    public void testCheckAllFor_TestsInOrderOfSuppliedCases() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        List<Case> tested = new ArrayList<>();

        subject.checkAllFor(c -> {
                    tested.add(c);

                    return "tested";
                },
                checkResultFor(TWO, is("tested")),
                checkResultFor(ONE, is("tested")),
                checkResultFor(THREE, is("tested"))
                );

        assertThat(tested, contains(TWO, ONE, THREE));
    }

    @Test
    public void testCheckAllFor_MissingCase() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            subject.checkAllFor(Case::name,
                    checkResultFor(ONE, is("ONE")),
                    //checkResultFor(TWO, is("TWO")),
                    checkResultFor(THREE, is("THREE"))
                    );
        });
        assertThat(e.getMessage(), containsString("No cases missing"));
        assertThat(e.getMessage(), containsString("Expected: is an empty collection"));
        assertThat(e.getMessage(), containsString("TWO"));
    }

    @Test
    public void testCheckAllFor_MissingCase_SuppliedCases_AreActuallyTested() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        List<Case> tested = new ArrayList<>();

        assertThrows(AssertionError.class, () -> {
            subject.checkAllFor(c -> {
                    tested.add(c);

                    return "tested";
                },
                checkResultFor(ONE, is("tested")),
                checkResultFor(THREE, is("tested"))
                );
        });
        assertThat(tested, contains(ONE, THREE));
    }

    @Test
    public void testCheckAllFor_MissingCase_ButCorrectNumberOfTests_ReportsMissingCases() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            subject.checkAllFor(Case::name,
                    checkResultFor(ONE, is("ONE")),
                    checkResultFor(ONE, is("ONE")),
                    checkResultFor(ONE, is("ONE"))
                    );
        });
        assertThat(e.getMessage(), containsString("No cases missing"));
        assertThat(e.getMessage(), containsString("Expected: is an empty collection"));
        assertThat(e.getMessage(), containsString("TWO"));
        assertThat(e.getMessage(), containsString("THREE"));
    }

    @Test
    public void testCheckAllFor_ExtraCases_AreFlagged() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            subject.checkAllFor(Case::name,
                    checkResultFor(ONE, is("ONE")),
                    checkResultFor(TWO, is("TWO")),
                    checkResultFor(THREE, is("THREE")),
                    checkResultFor(THREE, is("THREE"))
                    );
        });
        assertThat(e.getMessage(), containsString("No duplicate cases"));
        assertThat(e.getMessage(), containsString("Expected: is an empty collection"));
        assertThat(e.getMessage(), containsString("THREE"));
    }

    @Test
    public void testCheckAllFor_ExtraCases_AreTested() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        List<Case> tested = new ArrayList<>();

        assertThrows(AssertionError.class, () -> {
            subject.checkAllFor(c -> {
                        tested.add(c);

                        return c.name();
                    },
                    checkResultFor(TWO, is("TWO")),
                    checkResultFor(ONE, is("ONE")),
                    checkResultFor(THREE, is("THREE")),
                    checkResultFor(ONE, is("ONE")),
                    checkResultFor(THREE, is("THREE"))
                    );
        });

        assertThat(tested, contains(TWO, ONE, THREE, ONE, THREE));
    }

    @Test
    public void testCheckAllFor_DuplicateCases_AreIsTested() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        List<Case> tested = new ArrayList<>();
        List<Integer> expecteds = new ArrayList<>();

        assertThrows(AssertionError.class, () -> {
            subject.checkAllFor(c -> {
                        tested.add(c);

                        // Expect different answers each time, to confirm that
                        // every check is executed, rather than for example the
                        // first check for THREE being checked multiple times.
                        int expected = tested.size();
                        expecteds.add(expected);
                        return expected;
                    },
                    checkResultFor(ONE, is(1)),
                    checkResultFor(TWO, is(2)),
                    checkResultFor(THREE, is(3)),
                    checkResultFor(THREE, is(4)),
                    checkResultFor(THREE, is(5))
                    );
        });

        assertThat(tested, contains(ONE, TWO, THREE, THREE, THREE));
        assertThat(expecteds, contains(1, 2, 3, 4, 5));
    }

    @Test
    public void testCheckInvariantTest_SimpleExamples_Working() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        subject.checkInvariantTest(c -> c.name().equals(c.toString()));
        subject.checkInvariantTest(c -> c.equals(Case.valueOf(c.toString())));
        subject.checkInvariantTest(c -> c.equals(Case.values()[c.ordinal()]));
    }

    @Test
    public void testCheckInvariantTest_SimpleExample_Failing() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            // TODO: ICM 2026-12-22: It's set-based, so cannot currently rely on test order. Probably better to be repeatable ("natural" order, whatever that means for an enum)?
            subject.checkInvariantTest(c -> c.name().equals(c.toString() + (c == TWO ? "WRONG" : "")));
        });
        assertThat(e.getMessage(), containsString("Checking TWO"));
        assertThat(e.getMessage(), containsString("Expected: is <true>"));
        assertThat(e.getMessage(), containsString("but: was <false>"));
    }

    @Test
    public void testCheckInvariant_SingleTransform_SimpleExamples_Working() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        subject.checkInvariant(c -> Case.valueOf(c.toString()));
        subject.checkInvariant(c -> Case.values()[c.ordinal()]);
    }

    @Test
    public void testCheckInvariant_SingleTransform_SimpleExample_Failing() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            // TODO: ICM 2026-12-22: It's set-based, so cannot currently rely on test order. Probably better to be repeatable ("natural" order, whatever that means for an enum)?
            subject.checkInvariant(c -> Case.values()[c.ordinal() + (c == TWO ? 1 : 0)]);
        });
        assertThat(e.getMessage(), containsString("Expected: is <THREE>"));
        assertThat(e.getMessage(), containsString("but: was <TWO>"));
    }

    @Test
    public void testCheckInvariant_DoubleTransform_SimpleExamples_Working() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        subject.checkInvariant(Case::name, Case::toString);

        subject.checkInvariant(c -> c, c -> Case.valueOf(c.toString()));
        subject.checkInvariant(c -> Case.valueOf(c.toString()), c -> c);

        subject.checkInvariant(c -> c, c -> Case.values()[c.ordinal()]);
        subject.checkInvariant(c -> Case.values()[c.ordinal()], c -> c);
    }

    @Test
    public void testCheckInvariant_DoubleTransform_SimpleExample_Failing() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            // TODO: ICM 2026-12-22: It's set-based, so cannot currently rely on test order. Probably better to be repeatable ("natural" order, whatever that means for an enum)?
            subject.checkInvariant(Case::name, c -> c.toString() + (c == TWO ? "WRONG" : ""));
        });
        assertThat(e.getMessage(), containsString("Checking TWO"));
        assertThat(e.getMessage(), containsString("Expected: is \"TWOWRONG\""));
        assertThat(e.getMessage(), containsString("but: was \"TWO\""));
    }

}
