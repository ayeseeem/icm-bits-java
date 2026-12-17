package org.ayeseeem.test;

import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.CoreMatchers.not;

import org.hamcrest.Matcher;

/**
 * Provides static helper methods for testing (and documenting) ideal
 * ({@link #ideally}) and current ({@link #currently}) behaviour. The name
 * {@code CharacterizationMatcher} is because this is related to the idea of the
 * {@link Characterization} annotation.
 */
public class CharacterizationMatcher {

    /**
     * Creates a matcher for the ideal behaviour.
     *
     * @param <T>
     *            The type of the ideal result
     * @param ideal
     *            a matcher for the ideal behaviour
     * @return a matcher for the ideal behaviour
     */
    public static <T> CurrentMatcherBuilder<T> ideally(Matcher<? super T> ideal) {
        return new CurrentMatcherBuilder<>(ideal);
    }

    /**
     * Creates a matcher for the current behaviour.
     *
     * @param <T>
     *            The type of the current result
     * @param current
     *            a matcher for the current behaviour
     * @return a matcher for the current behaviour
     */
    public static <T> IdealMatcherBuilder<T> currently(Matcher<? super T> current) {
        return new IdealMatcherBuilder<>(current);
    }

    public static class CurrentMatcherBuilder<T> {
        private final Matcher<? super T> ideal;

        private CurrentMatcherBuilder(Matcher<? super T> ideal) {
            this.ideal = ideal;
        }

        public Matcher<? super T> butCurrently(Matcher<? super T> current) {
            // TODO: ICM 2022-01-29: Return a special CharacterizationMatcher, that encapsulates the behaviour and provides a better message
            return allOf(current, not(ideal));
        }
    }

    public static class IdealMatcherBuilder<T> {
        private final Matcher<? super T> current;

        private IdealMatcherBuilder(Matcher<? super T> current) {
            this.current = current;
        }

        public Matcher<? super T> butIdeally(Matcher<? super T> ideal) {
            return allOf(current, not(ideal));
        }
    }

}
