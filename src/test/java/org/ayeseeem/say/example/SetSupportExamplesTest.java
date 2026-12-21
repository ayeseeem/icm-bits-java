package org.ayeseeem.say.example;

import static java.time.Month.DECEMBER;
import static java.time.Month.NOVEMBER;
import static java.time.Month.OCTOBER;
import static java.time.Month.SEPTEMBER;
import static org.ayeseeem.say.java.util.SetSupport.insertionOrderedSetOf;
import static org.ayeseeem.say.java.util.SetSupport.setOf;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;

import java.time.Month;
import java.util.Set;

import org.ayeseeem.say.java.util.SetSupport;
import org.junit.Test;

public class SetSupportExamplesTest {

    @Test
    public void testSetOfExample() {
        Set<Month> latinNumberedMonths = setOf(SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER);

        assertThat(latinNumberedMonths, containsInAnyOrder(SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER));
    }

    @Test
    public void testInsertionOrderedSetOfExample_ItemsAreInInitialConstructionOrder() {
        Set<Integer> guesses = insertionOrderedSetOf(8, 2, 8, 4);

        assertThat(guesses, contains(8, 2, 4));
    }

    @Test
    public void testInsertionOrderedSetExample_ItemsAreInInitialInsertionOrder() {
        Set<Integer> guesses = SetSupport.insertionOrderedSet();
        guesses.add(8);
        guesses.add(2);
        guesses.add(8);
        guesses.add(4);

        assertThat(guesses, contains(8, 2, 4));
    }

}
