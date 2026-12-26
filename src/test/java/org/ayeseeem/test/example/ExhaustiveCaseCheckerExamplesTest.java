package org.ayeseeem.test.example;

import static org.ayeseeem.say.java.util.SetSupport.setOf;
import static org.ayeseeem.test.ExhaustiveCaseChecker.checkResultFor;
import static org.ayeseeem.test.example.ExhaustiveCaseCheckerExamplesTest.Case.ONE;
import static org.ayeseeem.test.example.ExhaustiveCaseCheckerExamplesTest.Case.THREE;
import static org.ayeseeem.test.example.ExhaustiveCaseCheckerExamplesTest.Case.TWO;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.EnumSet;

import org.ayeseeem.test.ExhaustiveCaseChecker;
import org.junit.Test;

public class ExhaustiveCaseCheckerExamplesTest {

    enum Case {
        ONE, TWO, THREE
    }

    @Test
    public void testExample_Without() {
        assertThat(ONE.name(), is("ONE"));
        assertThat(TWO.name(), is("TWO"));
        assertThat(THREE.name(), is("THREE"));
    }

    @Test
    public void testCheckAll_SimpleExample() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        subject.checkAll(
                () -> assertThat(ONE.name(), is("ONE")),
                () -> assertThat(TWO.name(), is("TWO")),
                () -> assertThat(THREE.name(), is("THREE")));
    }

    @Test
    public void testCheckAll_SimpleExample_UsingAlternativeEnumSyntax() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                EnumSet.allOf(Case.class));

        subject.checkAll(
                () -> assertThat(ONE.name(), is("ONE")),
                () -> assertThat(TWO.name(), is("TWO")),
                () -> assertThat(THREE.name(), is("THREE")));
    }

    @Test
    public void testCheckAll_SimpleExample_UsingAlternativeEnumConstructor() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(Case.class);

        subject.checkAll(
                () -> assertThat(ONE.name(), is("ONE")),
                () -> assertThat(TWO.name(), is("TWO")),
                () -> assertThat(THREE.name(), is("THREE")));
    }

    @Test
    public void testCheckAll_SimpleExample_UsingStaticFactoryMethodForEnum() {
        ExhaustiveCaseChecker<Case> subject = ExhaustiveCaseChecker.forEnum(Case.class);

        subject.checkAll(
                () -> assertThat(ONE.name(), is("ONE")),
                () -> assertThat(TWO.name(), is("TWO")),
                () -> assertThat(THREE.name(), is("THREE")));
    }

    @Test
    public void testCheckAllFor_SimpleExample() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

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
    public void testCheckInvariantTest_SimpleExample_InlineNotation() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        // Ensure names match the toString() version
        subject.checkInvariantTest(c -> c.name().equals(c.toString()));
    }

    @Test
    public void testCheckInvariant_SimpleExamples_EnsureNamesAreUpperCase() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(
                setOf(Case.values()));

        // Ensure cases can be obtained from upper case strings
        subject.checkInvariant(c -> Case.valueOf(c.name().toUpperCase()));
    }

    @Test
    public void testCheckInvariant_DoubleTransform_SimpleExample_InlineNotation() {
        ExhaustiveCaseChecker<Case> subject = new ExhaustiveCaseChecker<>(setOf(Case.values()));

        subject.checkInvariant(Case::name, Case::toString);
    }

}
