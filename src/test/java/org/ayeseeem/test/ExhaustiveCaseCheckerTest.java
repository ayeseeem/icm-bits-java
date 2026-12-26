package org.ayeseeem.test;

import static org.ayeseeem.say.java.util.SetSupport.setOf;
import static org.ayeseeem.test.ExhaustiveCaseChecker.checkResultFor;
import static org.ayeseeem.test.ExhaustiveCaseCheckerTest.Case.ONE;
import static org.ayeseeem.test.ExhaustiveCaseCheckerTest.Case.THREE;
import static org.ayeseeem.test.ExhaustiveCaseCheckerTest.Case.TWO;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;

import org.ayeseeem.test.ExhaustiveCaseChecker.ExhaustiveCaseCheck;
import org.junit.Test;

public class ExhaustiveCaseCheckerTest {

    enum Case {
        ONE, TWO, THREE
    }

    @Test
    public void testCheckAll_SimpleExample_Failing() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        try {
            subject.checkAll(
                    () -> assertThat(ONE.name(), is("ONE")),
                    () -> assertThat(TWO.name(), is("TWO")),
                    () -> assertThat(THREE.name() + "oops!", is("THREE")));
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("Expected: is \"THREE\""));
            assertThat(e.getMessage(), containsString("but: was \"THREEoops!\""));
            return;

        }

        fail(ASSERTION_ERROR_EXPECTED);
    }

    @Test
    public void testCheckAll_CapturesTheCases() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        assertThat(subject.getCases(), containsInAnyOrder(ONE, TWO, THREE));
    }

    @Test
    public void testCheckAll_UsingAlternativeEnumConstructor_CapturesTheCases() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(Case.class);

        assertThat(subject.getCases(), containsInAnyOrder(ONE, TWO, THREE));
    }

    @Test
    public void testCheckAll_UsingStaticFactoryMethodForEnum_CapturesTheCases() {
        ExhaustiveCaseChecker<Case> subject = ExhaustiveCaseChecker.forEnum(Case.class);

        assertThat(subject.getCases(), containsInAnyOrder(ONE, TWO, THREE));
    }

    @Characterization("not implemented yet")
    @Test
    public void testCheckAll_FailsIfCasesAreNotExhaustive() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        Error er = assertThrows(AssertionError.class, () -> {
            subject.checkAll(
                    () -> assertThat(ONE.name(), is("ONE")),
                    () -> assertThat(TWO.name(), is("TWO")),
                    () -> assertThat(TWO.name(), is("TWO")));

            fail(ASSERTION_ERROR_EXPECTED);
        });
        assertThat(er.getMessage(), is(ASSERTION_ERROR_EXPECTED));
        assertThat(er.getMessage(), not(containsString("Not all cases were checked + Details...")));
    }

    @Test
    public void testCheckAll_FailsIfTooFewCases() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        try {
            subject.checkAll(NO_OP, NO_OP);
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("Unexpected number of checks"));
            return;
        }

        fail(ASSERTION_ERROR_EXPECTED);
    }

    @Test
    public void testCheckAll_FailsIfTooManyCases() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        try {
            subject.checkAll(NO_OP, NO_OP, NO_OP, NO_OP);
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("Unexpected number of checks"));
            return;
        }

        fail(ASSERTION_ERROR_EXPECTED);
    }

    @Test
    public void testCheckAll_FailsIfTooFewCases_MessageDetails() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        try {
            subject.checkAll(NO_OP);
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("Expected: is <3>"));
            assertThat(e.getMessage(), containsString("but: was <1>"));
            assertThat(e.getMessage(), containsString("Unexpected number of checks"));
            return;
        }

        fail(ASSERTION_ERROR_EXPECTED);
    }

    @Test
    public void testCheckAll_FailsIfTooManyCases_MessageDetails() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        try {
            subject.checkAll(NO_OP, NO_OP, NO_OP, NO_OP);
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("Expected: is <3>"));
            assertThat(e.getMessage(), containsString("but: was <4>"));
            assertThat(e.getMessage(), containsString("Unexpected number of checks"));
            return;
        }

        fail(ASSERTION_ERROR_EXPECTED);
    }

    @Characterization
    @Test
    public void testCheckAll_DoesNotDetectIfNotAllCasesAreCovered() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        subject.checkAll(
                () -> assertThat(ONE.name(), is("ONE")),
                () -> assertThat(ONE.name(), is("ONE")),
                () -> assertThat(THREE.name(), is("THREE")));
    }

    @Characterization
    @Test
    public void testCheckAll_DoesNotDetectTestCasesAreInvokedAtAll() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        subject.checkAll(
                () -> assertThat(ONE.name(), is("ONE")),
                () -> assertThat(TWO.name(), is("TWO")),
                () -> assertThat("arbitrary unrelated passing case", is("arbitrary unrelated passing case")));
    }

    @Test
    public void testCheckAllFor_SimpleExamples() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        subject.checkAllFor(Case::name,
                checkResultFor(ONE, is("ONE")),
                checkResultFor(TWO, is("TWO")),
                checkResultFor(THREE, is("THREE")),
                checkResultFor(THREE, is("THREE"))
                );

        subject.checkAllFor(Case::ordinal,
                checkResultFor(ONE, is(0)),
                checkResultFor(TWO, is(1)),
                checkResultFor(THREE, is(2)),
                checkResultFor(THREE, is(2))
                );

        subject.checkAllFor(o -> o.ordinal() + 1,
                checkResultFor(ONE, is(1)),
                checkResultFor(TWO, is(2)),
                checkResultFor(THREE, is(3)),
                checkResultFor(THREE, is(3))
                );
    }

    @Test
    public void testCheckAllFor_FailingResult() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            // TODO: ICM 2026-12-22: It's set-based, so cannot currently rely on test order. Probably better to be repeatable ("natural" order, whatever that means for an enum)?
            subject.checkAllFor(c -> c.name() + (c == TWO ? "WRONG" : ""),
                    checkResultFor(ONE, is("ONE")),
                    checkResultFor(TWO, is("TWO")),
                    checkResultFor(THREE, is("THREE"))
                    );
        });
        assertThat(e.getMessage(), containsString("Checking TWO"));
        assertThat(e.getMessage(), containsString("Expected: is \"TWO\""));
        assertThat(e.getMessage(), containsString("but: was \"TWOWRONG\""));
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
        assertThat(e.getMessage(), containsString("All cases are supplied"));
        assertThat(e.getMessage(), containsString("Expected: is <3>"));
        assertThat(e.getMessage(), containsString("but: was <2>"));
    }

    @Characterization
    @Test
    public void testCheckAllFor_ExtraCases_AreNotFlagged() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        subject.checkAllFor(Case::name,
                checkResultFor(ONE, is("ONE")),
                checkResultFor(TWO, is("TWO")),
                checkResultFor(THREE, is("THREE")),
                checkResultFor(THREE, is("THREE"))
                );
    }

    @Test
    public void testCheckAllFor_ExtraCases_AreTested() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        List<Case> tested = new ArrayList<>();

        subject.checkAllFor(c -> {
                    tested.add(c);
                    return "tested";
                },
                checkResultFor(TWO, is("tested")),
                checkResultFor(ONE, is("tested")),
                checkResultFor(ONE, is("tested")),
                checkResultFor(THREE, is("tested"))
                );

        assertThat(tested, contains(TWO, ONE, ONE, THREE));
    }

    @Test
    public void testCheckAllFor_ExtraCases_AreTested_Detail() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            subject.checkAllFor(Case::name,
                    checkResultFor(ONE, is("ONE")),
                    checkResultFor(TWO, is("TWO")),
                    checkResultFor(THREE, is("THREE")),
                    checkResultFor(THREE, is("FAIL_HERE"))
                    );
        });
        assertThat(e.getMessage(), containsString("Checking THREE"));
        assertThat(e.getMessage(), containsString("Expected: is \"FAIL_HERE\""));
        assertThat(e.getMessage(), containsString("but: was \"THREE\""));
    }

    @Test
    public void testCheckAllFor_SimpleExample_ExtraCases_AreTested_InAnyOrder() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        Error e = assertThrows(AssertionError.class, () -> {
            subject.checkAllFor(Case::name,
                    checkResultFor(ONE, is("ONE")),
                    checkResultFor(TWO, is("TWO")),
                    checkResultFor(THREE, is("FAIL_HERE")),
                    checkResultFor(THREE, is("THREE"))
                    );
        });
        assertThat(e.getMessage(), containsString("Checking THREE"));
        assertThat(e.getMessage(), containsString("Expected: is \"FAIL_HERE\""));
        assertThat(e.getMessage(), containsString("but: was \"THREE\""));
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

        try {
            // TODO: ICM 2026-12-22: It's set-based, so cannot currently rely on test order. Probably better to be repeatable ("natural" order, whatever that means for an enum)?
            subject.checkInvariantTest(c -> c.name().equals(c.toString() + (c == TWO ? "WRONG" : "")));
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("Checking TWO"));
            assertThat(e.getMessage(), containsString("Expected: is <true>"));
            assertThat(e.getMessage(), containsString("but: was <false>"));
            return;
        }

        fail(ASSERTION_ERROR_EXPECTED);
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

        try {
            // TODO: ICM 2026-12-22: It's set-based, so cannot currently rely on test order. Probably better to be repeatable ("natural" order, whatever that means for an enum)?
            subject.checkInvariant(c -> Case.values()[c.ordinal() + (c == TWO ? 1 : 0)]);
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("Expected: is <THREE>"));
            assertThat(e.getMessage(), containsString("but: was <TWO>"));
            return;
        }

        fail(ASSERTION_ERROR_EXPECTED);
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

        try {
            // TODO: ICM 2026-12-22: It's set-based, so cannot currently rely on test order. Probably better to be repeatable ("natural" order, whatever that means for an enum)?
            subject.checkInvariant(Case::name, c -> c.toString() + (c == TWO ? "WRONG" : ""));
        } catch (AssertionError e) {
            assertThat(e.getMessage(), containsString("Checking TWO"));
            assertThat(e.getMessage(), containsString("Expected: is \"TWOWRONG\""));
            assertThat(e.getMessage(), containsString("but: was \"TWO\""));
            return;
        }

        fail(ASSERTION_ERROR_EXPECTED);
    }

    private static final String ASSERTION_ERROR_EXPECTED = "AssertionError expected";

    private static final ExhaustiveCaseCheck NO_OP = () -> {
        // "No operation" - does nothing
    };

}
