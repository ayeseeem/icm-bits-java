package org.ayeseeem.say.java.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Helpers and extensions for {@link java.util.Map}.
 */
public class MapSupport {

    /**
     * Creates an empty, unmodifiable {@link Map} in a more expressive way than using
     * a constructor or one of the more specific static methods such as
     * {@link #keySortedMap()}. If modifiability is significant, consider
     * {@link #initiallyEmptyMap()} or {@link #alwaysEmptyMap()}.
     * <p>
     * The precise type of the created map is deliberately not specified, and should
     * be considered implementation-dependent and subject to change.
     *
     * @param <KeyT>
     *            key type
     * @param <ValueT>
     *            value type
     * @return an empty map
     *
     * @see #initiallyEmptyMap()
     * @see #alwaysEmptyMap()
     */
    public static <KeyT, ValueT> Map<KeyT, ValueT> emptyMap() {
        return alwaysEmptyMap();
    }

    /**
     * Creates an empty, modifiable {@link Map}. This is a convenience method where
     * the "initially" in the name makes is clearer and more explicit that the map
     * is modifiable, compared with the simple {@link #emptyMap()}.
     * <p>
     * The precise type of the created map is deliberately not specified, and should
     * be considered implementation-dependent and subject to change.
     *
     * @param <KeyT>
     *            key type
     * @param <ValueT>
     *            value type
     * @return a new, modifiable {@code Map}
     *
     * @see #emptyMap()
     * @see #alwaysEmptyMap()
     */
    public static <KeyT, ValueT> Map<KeyT, ValueT> initiallyEmptyMap() {
        return new HashMap<>();
    }

    /**
     * Creates an empty, unmodifiable {@link Map} in a more expressive way than
     * using {@link Collections#emptyMap()}, in that the name makes it clearer that
     * the empty map cannot be modified.
     *
     * @param <KeyT>
     *            key type
     * @param <ValueT>
     *            value type
     * @return a new, unmodifiable {@code Map}
     *
     * @see #emptyMap()
     * @see #initiallyEmptyMap()
     */
    public static <KeyT, ValueT> Map<KeyT, ValueT> alwaysEmptyMap() {
        return Collections.emptyMap();
    }

    /**
     * Creates an empty, modifiable {@link SortedMap} where sorting is by key.
     * <p>
     * This is a descriptive convenience method. It creates a {@link TreeMap}, but
     * the method describes <em>why</em> this type of map is being chosen. The
     * implementation is an irrelevant detail, it's the behaviour that is important.
     *
     * @param <KeyT>
     *            key type
     * @param <ValueT>
     *            value type
     * @return a new, modifiable {@code SortedMap}
     */
    public static <KeyT, ValueT> SortedMap<KeyT, ValueT> keySortedMap() {
        return new TreeMap<>();
    }

    /**
     * Creates an empty, modifiable {@code Map} where iteration order is insertion
     * order.
     * <p>
     * This is a descriptive convenience method. It creates a {@link LinkedHashMap},
     * but the method describes <em>why</em> this type of map is being chosen. The
     * implementation is an irrelevant detail, it's the behaviour that is important.
     *
     * @param <KeyT>
     *            key type
     * @param <ValueT>
     *            value type
     * @return a new, modifiable {@code Map}
     */
    public static <KeyT, ValueT> Map<KeyT, ValueT> insertionOrderedMap() {
        return new LinkedHashMap<>();
    }

}
