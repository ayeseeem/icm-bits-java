`icm-bits-java`
===============

[![Build Status](https://github.com/ayeseeem/icm-bits-java/actions/workflows/maven.yml/badge.svg)](https://github.com/ayeseeem/icm-bits-java/actions/workflows/maven.yml)

Expressive Java utilities from [ayeseeem.org](https://www.ayeseeem.org/).
Designed to make code clearer.

For help with dates and times, see [`spectime`](https://github.com/ayeseeem/spectime).


Expressive `Collection` factory methods
---------------------------------------

### Nicer ways to create simple `List`s and `Set`s ###

Use static imports and you can write like this:

```java
List<Month> latinNumberedPeriod = listOf(SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER);

Set<Month> latinNumberedMonths = setOf(SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER);
```

Use `listOf()` instead of `Arrays.asList()`. There was no equivalent for
`setOf()`.

If you want to emphasize the nature of the collection, you can use
`unmodifiableListOf()` and `unmodifiableSetOf()`.
These are like Java's `Collections.unmodifiableList()`, and
`Collections.unmodifiableSet()`, but they take varargs, not a collection.
There are modifiable equivalents: `modifiableListOf()` and `modifiableSetOf()`.

There are also helpers to create empty collections - see below.

Now with Java 9+ you can now use `List.of()` and `Set.of()`, so perhaps some of these
are no longer needed. But note that the details of mutability and modifiability
might be different.

(See
[`ListSupport.java`](src/main/java/org/ayeseeem/say/java/util/ListSupport.java),
[`SetSupport.java`](src/main/java/org/ayeseeem/say/java/util/SetSupport.java),
[`ListSupportExamplesTest.java`](src/test/java/org/ayeseeem/say/example/ListSupportExamplesTest.java),
and
[`SetSupportExamplesTest.java`](src/test/java/org/ayeseeem/say/example/SetSupportExamplesTest.java)
for more details.
)


### Explain your choice of `Map` or `Set` ###

Clearer ways of expressing why you have chosen a particular `Map`
*implementation*. Which expresses more clearly and directly what is being done?:

```java
supportedCodes = keySortedMap();
latestCodes = insertionOrderedMap();
```

```java
supportedCodes = new TreeMap<>(); // key-sorted
latestCodes = new LinkedHashMap<>(); // insertion-ordered
```

There are also helpers to create empty maps - see below.

(See
[`MapSupport.java`](src/main/java/org/ayeseeem/say/java/util/MapSupport.java)
and
[`MapSupportExamplesTest.java`](src/test/java/org/ayeseeem/say/example/MapSupportExamplesTest.java)
for more details.
)

Similarly, there are clearer ways of expressing why you have chosen a particular `Set`
*implementation*.
For example:

```java
attempts = insertionOrderedSet();
guesses = insertionOrderedSetOf(9, 1, 3);
```

Note the distinction between these two: `insertionOrderedSet` creates an
empty set, whereas the `Of` version takes a list of members to initialize
the set with. It can also take zero members, but the version without `Of` is
considered clearer in that case.

(See
[`SetSupport.java`](src/main/java/org/ayeseeem/say/java/util/SetSupport.java)
and
[`SetSupportExamplesTest.java`](src/test/java/org/ayeseeem/say/example/SetSupportExamplesTest.java)
for more details.
)


### Empty Collections ###

If you want an empty list, use `emptyList()`, which is clearer than writing
`listOf()` with no arguments.
If modifiability is significant, use `initiallyEmptyList()` or
`alwaysEmptyList()`.

There are set equivalents: `emptySet()`, `initiallyEmptySet()`, and
`alwaysEmptySet()`.

There are also map equivalents: `emptyMap()`, `initiallyEmptyMap()`, and
`alwaysEmptyMap()`.

Note that the simple `emptyX()` methods here currently produce modifiable
collections. This is for historical reasons, and for consistency with the
behaviour of the methods such as `listOf()`.

This behaviour is in contrast to the Java 5+ `Collections` equivalents,
which produce immutable collections.

The fact that it is not immediately obvious whether `emptyList()` creates
a mutable or immutable list is part of the justifications for the methods
`initiallyEmptyList()` and `alwaysEmptyList()`.


`Collection` Helpers
--------------------

Use `firstOf(list)` and `lastOf(list)` to get the first and last item of a list,
wrapped as an `Optional`, by analogy with Java Stream's `findFirst()`.
See
[`ListSupport.java`](src/main/java/org/ayeseeem/say/java/util/ListSupport.java)
for more details.


`ContainedItem` for better `if`s
--------------------------------

Allows clearer, more expressive `if` statements testing whether an item is in a
group of items. Which of these do you prefer? Which expresses more clearly
and directly what is being asked?:

```java
if (the(month).isOneOf(SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER) {
    // its name derives from its Latin ordinal in the Roman calendar
}

if (Arrays.asList(SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER).contains(month)) {
    // ...
}
```

```java
if (the(month).isIn(myFavouriteMonths) {
    // ...
}

if (myFavouriteMonths.contains(month)) {
    // ...
}
```

Note that this can also be used to avoid certain types of errors that are hard
to spot, often caused by copy-and-paste with repeated tests in long `if`
statements. For example, you can replace the (broken)

```java
if (longComplicatedlyNamedThing1 == 1 || longComplicatedlyNamedThing2 == 3 || longComplicatedlyNamedThing1 == 7)
```

with the less error-prone

```java
if (the(longComplicatedlyNamedThing1).isOneOf(1, 3, 7))
```

Although this appears to sacrifice the "short-circuit" behaviour of `||`,
`List.contains()` presumably acts similarly, at least if the values are simple
values, not expressions to be evaluated.

Works for a `Collection`, an array of objects, or individual items listed
directly (using varargs).
See
[`ContainedItem.java`](src/main/java/org/ayeseeem/say/ContainedItem.java)
and
[`ContainedItemExamplesTest.java`](src/test/java/org/ayeseeem/say/example/ContainedItemExamplesTest.java)
for more details.


Help for Writing Characterization Tests
---------------------------------------

### `@Characterization` annotation for JUnit `@Test`s ###

Marks unit tests (whole test classes, or individual test methods) as
characterization tests. That is, tests that *characterize* (capture,
or describe, or document) the behaviour of the code, but without necessarily
*specifying* the behaviour. For example,

```java
@Characterization
@Test
public void testDefaultResponseIsNull() {
    // ...
}
```

Note that a *reason* can be specified if wanted (using the `value` attribute,
which does not need to be specified explicitly):

```java
@Characterization("Currently null not empty - don't know why")
@Test
public void testDefaultResponse() {
    assertThat(defaultResponse, is(nullValue()));
}
```

See
[`Characterization.java`](src/main/java/org/ayeseeem/test/Characterization.java)
for more details.


### Document and Test Ideal and Current Behaviour ###

Write a characterization test that both shows what the current behaviour is,
*and* what it *should* be. If the behaviour is ever corrected, the test will
start failing, highlighting the fix, so you can consider the implications.

For example, instead of writing

```java
assertThat(store.findBooks("unknown author"),
        is(nullValue())); // should be empty
```

you can write

```java
assertThat(store.findBooks("unknown author"),
        ideally(is(empty()))
        .butCurrently(is(nullValue())));
```

The terms "ideally" and "currently" are chosen to be expressive, and to avoid
confusion with the terms "expected" and "actual" that are used in normal tests.

See
[`CharacterizationMatcher.java`](src/main/java/org/ayeseeem/test/CharacterizationMatcher.java)
and
[`CharacterizationMatcherExamplesTest.java`](src/test/java/org/ayeseeem/test/example/CharacterizationMatcherExamplesTest.java)
for more details.


### Exhaustive Test Cases ###

Consider the scenario where you have some enums whose values are used externally.
Perhaps they form part of an interface, or perhaps they are persisted to a
database - either as integers, or as strings.

In such cases, it is useful to have a set of unit tests that will capture
and characterize the names, values, or representation, and flag up when
these change. If you write such tests, they won't necessarily complain if you add
extra enum values.

So we provide
[`ExhaustiveCaseChecker.java`](src/main/java/org/ayeseeem/test/ExhaustiveCaseChecker.java)
to help.

This allows you to write a test like this:

```java
ExhaustiveCaseChecker<Case> checker = ExhaustiveCaseChecker.forEnum(Case.class);

checker.checkAllFor(Case::name,
        checkResultFor(ONE, is("ONE")),
        checkResultFor(TWO, is("TWO")),
        checkResultFor(THREE, is("THREE"))
        );
```

This replaces a more manual test such as this:

```java
assertThat(ONE.name(), is("ONE"));
assertThat(TWO.name(), is("TWO"));
assertThat(THREE.name(), is("THREE"));
```

The main advantage in this example is that `ExhaustiveCaseChecker` will
automatically flag if extra enum cases are added without the tests being
updated to cover the new case, or if you have missing test cases.

If you want to test an arbitrary set (or just some enum values), use the
general constructor version, like this:

```java
ExhaustiveCaseChecker<Case> checker = new ExhaustiveCaseChecker<>(
    setOf(Case.values()));
```

If you have some tests that need to apply to every case, there are the helper
methods `checkInvariantTest` and `checkInvariant`.
`checkInvariantTest` applies a test to every case, expecting a result of true
if the test passes.
`checkInvariant` comes in two versions.
The one that takes two functions applies a converter to every case, and compares the
result to the output of a separate generator function, which can make it easier
to compare the results and see what is going on.
The simpler version takes one function and generates the expected case from it.
For example:

```java
ExhaustiveCaseChecker<Case> checker = new ExhaustiveCaseChecker<>(setOf(Case.values()));

checker.checkInvariantTest(c -> c.name().equals(c.toString()));
```

```java
ExhaustiveCaseChecker<Case> checker = new ExhaustiveCaseChecker<>(setOf(Case.values()));

// Ensure names match the toString() version
checker.checkInvariant(Case::name, Case::toString);

// Ensure cases can be obtained from upper case strings
checker.checkInvariant(c -> Case.valueOf(c.name().toUpperCase()));
```

See [`ExhaustiveCaseCheckerExamplesTest.java`](src/test/java/org/ayeseeem/test/example/ExhaustiveCaseCheckerExamplesTest.java)
for more details.


Test Helpers
------------

- [`Diagnosably`](./src/main/java/org/ayeseeem/test/hamcrest/Diagnosably.java) -
  a [Hamcrest](https://hamcrest.org/) matcher to make it easier to diagnose why
  `Calendar`s don't match.
  `Calendar`'s unfortunate `toString()` results in exhaustive but
  hard-to-diagnose error messages.
- (Coming Soon/TODO) `isInstantOf` or `hasInstantOf`: similar to `Diagnosably`,
  but designed to detect when two items are/represent the same `Instant`,
  even if they are different objects - different `Calendar`s, for example.
- See also
  [`spectime`](https://github.com/ayeseeem/spectime),
  for expressively creating times and dates, particularly for testing.
  Specifically designed for before Java 8 - that is, before
  [`java.time`](https://docs.oracle.com/javase/8/docs/api/java/time/package-summary.html)
  was introduced - that's [`Instant`](https://docs.oracle.com/javase/8/docs/api/java/time/Instant.html)
  and so on.


TODOs
-----

- [ ] Extend methods: allow `listOf(aCollection, andItem1, andItem2)`
  and similar for `setOf()`.
- [ ] Make something like my `ContainedItem` - `ContainedCollection`? to allow `.containsSubList()`
- [ ] `isInstantOf` or `hasInstantOf` as described above under Test Helpers.
- [ ] Helpers
  - Is there a way to write a helper that has no JUnit dependency, so our
    code is dependency free?
    Is it worth it - we use JUnit for our tests anyway, so live with it?
- [ ] "Test Invariant": repeat an action until some invariant is true - for
  example, year is the same before and after - and then use the result in
  a test?
  - Needs renaming? This is not related to the "invariant" checks provided by
    `ExhaustiveCaseChecker`.
  - Something like `do(...).until(...).isConstant().then(...)` or
    `do(...).until(...).then(...)`. Something like this:

  ```console
  do(
    before = now();
    result = getThing();
    after = now();
  ).until(
    before.year == after.year;
  ).then(
    assertThat(result.year, is(after.year));
  );
  ```

  ```console
  do(
    result1 = getTime();
    result2 = getTime();
  ).until(
    now().year
  ).isConstant().then(
    assertThat(result1.year, is(result2.year));
  );
  ```


Coding Standard
---------------

Basic standard is [icm-java-style](https://github.com/ayeseeem/icm-java-style/).
