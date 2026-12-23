package org.ayeseeem.test;

import static org.ayeseeem.say.java.util.SetSupport.setOf;
import static org.ayeseeem.test.ExhaustiveCaseCheckerTest.Case.ONE;
import static org.ayeseeem.test.ExhaustiveCaseCheckerTest.Case.THREE;
import static org.ayeseeem.test.ExhaustiveCaseCheckerTest.Case.TWO;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.fail;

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
