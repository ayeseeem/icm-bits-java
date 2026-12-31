package org.ayeseeem.test;

import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.CoreMatchers.not;

import org.hamcrest.Matcher;

/**
 * Provides static helper methods for testing (and documenting) ideal
 * ({@link #ideally}) and current ({@link #currently}) behaviour. The name
 * {@code CharacterizationMatcher} is because this is related to the idea of the
 * {@link Characterization} annotation.
 * <p>
 * Allows you to write things like this:
 * <p>
 * {@code assertThat(result, ideally(is("working")).butCurrently((is("broken"))));}
 * <p>
 * {@code assertThat(result, currently(is("broken")).butIdeally((is("working"))));}
 * <p>
 * This documents and verifies the current behaviour, and will detect if the
 * behaviour ever changes, and whether it has been fixed.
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

    /**
     * A builder that captures the ideal behaviour, for checking and comparison with
     * the current behaviour. Allows you to say "currently ... but ideally ...".
     * <p>
     * Note that this is the same behaviour as the similar
     * {@link IdealMatcherBuilder}, but allows the opposite ordering of the ideal
     * and current behaviour.
     *
     * @param <T>
     *            the result of the type
     */
    public static class CurrentMatcherBuilder<T> {
        private final Matcher<? super T> ideal;

        private CurrentMatcherBuilder(Matcher<? super T> ideal) {
            this.ideal = ideal;
        }

        /**
         * Creates a matcher that checks that the actual behaviour matches the currently
         * expected behaviour and does <em>not</em> match the ideal behaviour. Allows
         * you to say "ideally ... but currently ...".
         * <p>
         * Note that this is the same behaviour as the similar
         * {@link IdealMatcherBuilder#butIdeally(Matcher)}, but allows the opposite
         * ordering of the current and ideal behaviour.
         *
         * @param current
         *            the current behaviour
         * @return a matcher that checks the current and ideal behaviour
         */
        public Matcher<? super T> butCurrently(Matcher<? super T> current) {
            // TODO: ICM 2022-01-29: Return a special CharacterizationMatcher, that encapsulates the behaviour and provides a better message
            return allOf(current, not(ideal));
        }
    }

    /**
     * A builder that captures the current behaviour, for checking and comparison
     * with the ideal behaviour. Allows you to say "currently ... but ideally ...".
     * <p>
     * Note that this is the same behaviour as the similar
     * {@link CurrentMatcherBuilder}, but allows the opposite ordering of the
     * current and ideal behaviour.
     *
     * @param <T>
     *            the result of the type
     */
    public static class IdealMatcherBuilder<T> {
        private final Matcher<? super T> current;

        private IdealMatcherBuilder(Matcher<? super T> current) {
            this.current = current;
        }

        /**
         * Creates a matcher that checks that the actual behaviour matches the currently
         * expected behaviour and does <em>not</em> match the ideal behaviour. Allows
         * you to say "currently ... but ideally ...".
         * <p>
         * Note that this is the same behaviour as the similar
         * {@link CurrentMatcherBuilder#butCurrently(Matcher)}, but allows the opposite
         * ordering of the ideal and current behaviour.
         *
         * @param ideal
         *            the ideal behaviour
         * @return a matcher that checks the current and ideal behaviour
         */
        public Matcher<? super T> butIdeally(Matcher<? super T> ideal) {
            return allOf(current, not(ideal));
        }
    }

}
