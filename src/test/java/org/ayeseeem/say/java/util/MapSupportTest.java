package org.ayeseeem.say.java.util;

import static org.ayeseeem.say.java.util.DummyValue.dummy;
import static org.ayeseeem.say.java.util.ListSupport.emptyList;
import static org.ayeseeem.say.java.util.MapSupport.alwaysEmptyMap;
import static org.ayeseeem.say.java.util.MapSupport.emptyMap;
import static org.ayeseeem.say.java.util.MapSupport.initiallyEmptyMap;
import static org.ayeseeem.say.java.util.MapSupport.insertionOrderedMap;
import static org.ayeseeem.say.java.util.MapSupport.keySortedMap;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;

import java.util.AbstractMap.SimpleEntry;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedMap;
import java.util.TreeMap;

import org.junit.Test;

public class MapSupportTest {

    @Test
    public void testEmptyMap() {
        assertThat(emptyMap().entrySet(), is(empty()));
    }

    @Test
    public void testEmptyMap_ArbitraryType() {
        Map<Object, Object> emptyMap = emptyMap();
        assertThat(emptyMap.entrySet(), is(empty()));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testEmpty_CreatesStructurallyUnmodifiableMap_CannotAddElement() {
        Map<Object, Object> emptyMap = emptyMap();

        emptyMap.put(123, "abc");
    }

    @Test
    public void testEmptyMap_Modifiability_Matches_EmptyList() {
        Map<Integer, String> emptyMap = emptyMap();
        try {
            emptyMap.put(123, "abc");
        } catch (UnsupportedOperationException possible) {
            // might be unmodifiable
        }

        List<Integer> emptyList = emptyList();
        try {
            emptyList.add(123);
        } catch (UnsupportedOperationException possible) {
            // might be unmodifiable
        }

        assertThat(emptyMap.size(), is(emptyList.size()));
    }

    @Test
    public void testAlwaysEmptyMap() {
        assertThat(alwaysEmptyMap().entrySet(), is(empty()));
    }

    @Test
    public void testAlwaysEmptyMap_ArbitraryType() {
        Map<Integer, String> alwaysEmptyMap = alwaysEmptyMap();
        assertThat(alwaysEmptyMap.entrySet(), is(empty()));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAlwaysEmptyMap_CreatesStructurallyUnmodifiableMap_CannotAddElement() {
        Map<Integer, String> alwaysEmptyMap = alwaysEmptyMap();

        alwaysEmptyMap.put(123, "abc");
    }

    @Test
    public void testInitiallyEmptyMap() {
        assertThat(initiallyEmptyMap().entrySet(), is(empty()));
    }

    @Test
    public void testInitiallyEmptyMap_CreatesStructurallyModifiableMap() {
        Map<Integer, String> map = initiallyEmptyMap();

        map.put(123, "abc");
        assertThat(map.entrySet(), is((not(empty()))));
        assertThat(map.keySet(), contains(123));
        assertThat(map.values(), contains("abc"));
    }

    @Test
    public void testInitiallyEmptyMap_ArbitraryType() {
        Map<Integer, DummyValue> map = initiallyEmptyMap();

        map.put(123, dummy(1));
        assertThat(map.entrySet(), is((not(empty()))));
        assertThat(map.keySet(), contains(123));
        assertThat(map.values(), contains(dummy(1)));
    }

    @Test
    public void testInitiallyEmptyMap_CreatesMapWhereElementsCanBeModified() {
        Map<Integer, String> map = initiallyEmptyMap();

        map.put(111, "abc");
        assertThat(map.keySet(), contains(111));
        assertThat(map.values(), contains("abc"));

        map.put(111, "new entry");
        assertThat(map.keySet(), contains(111));
        assertThat(map.values(), contains("new entry"));
    }

    @Test
    public void testKeySortedMap_KeysAreSorted() {
        Map<Integer, String> map = keySortedMap();
        map.put(9, "some string");
        map.put(1, "some string");
        map.put(5, "some string");

        assertThat(map.keySet(), contains(1, 5, 9));
    }

    @Test
    public void testKeySortedMap_KeysAreSorted_DifferentTypes() {
        Map<String, Integer> map = keySortedMap();
        map.put("9", 12345);
        map.put("1", 12345);
        map.put("5", 12345);

        assertThat(map.keySet(), contains("1", "5", "9"));
    }

    @Test
    public void testKeySortedMap_KeysAreSorted_NotCoincidentallySortedByValue() {
        Map<Integer, String> map = keySortedMap();
        map.put(9, "some differently unsorted string aaa");
        map.put(3, "some differently unsorted string bbb");
        map.put(1, "some differently unsorted string zzz");
        map.put(7, "some differently unsorted string yyy");

        assertThat(map.keySet(), contains(1, 3, 7, 9));
    }

    @Test
    public void testKeySortedMap_KeysIterateInOrder() {
        Map<Integer, String> map = keySortedMap();
        map.put(9, "some string");
        map.put(1, "some string");
        map.put(5, "some string");

        Iterator<Integer> keysIterator = map.keySet().iterator();
        assertThat(keysIterator.next(), is(1));
        assertThat(keysIterator.next(), is(5));
        assertThat(keysIterator.next(), is(9));
    }

    @Test
    public void testKeySortedMap_EntriesAreSortedByKey() {
        Map<Integer, String> map = keySortedMap();
        map.put(9, "some string");
        map.put(1, "some string");
        map.put(5, "some string");

        Iterator<Entry<Integer, String>> entriesIterator = map.entrySet().iterator();
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(1, "some string")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(5, "some string")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(9, "some string")));
    }

    @Test
    public void testKeySortedMap_EntriesAreSortedByKey_NotCoincidentallySortedByValue() {
        Map<Integer, String> map = keySortedMap();
        map.put(9, "some differently unsorted string aaa");
        map.put(3, "some differently unsorted string bbb");
        map.put(1, "some differently unsorted string zzz");
        map.put(7, "some differently unsorted string yyy");

        Iterator<Entry<Integer, String>> entriesIterator = map.entrySet().iterator();
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(1, "some differently unsorted string zzz")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(3, "some differently unsorted string bbb")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(7, "some differently unsorted string yyy")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(9, "some differently unsorted string aaa")));
    }

    @Test
    public void testKeySortedMap_CanBeEmpty() {
        Map<Integer, String> map = keySortedMap();

        assertThat(map.isEmpty(), is(true));
    }

    @Test
    public void testKeySortedMap_ImplementationDetails() {
        Map<Integer, String> map = keySortedMap();

        assertThat(map, is(instanceOf(SortedMap.class)));
        assertThat(map, is(instanceOf(TreeMap.class)));
    }

    @Test
    public void testInsertionOrderedMap_KeysAreInInsertionOrder() {
        Map<Integer, String> map = insertionOrderedMap();
        map.put(9, "some string");
        map.put(1, "some string");
        map.put(5, "some string");

        assertThat(map.keySet(), contains(9, 1, 5));
    }

    @Test
    public void testInsertionOrderedMap_KeysAreInInsertionOrder_DifferentTypes() {
        Map<String, Integer> map = insertionOrderedMap();
        map.put("9", 12345);
        map.put("1", 12345);
        map.put("5", 12345);

        assertThat(map.keySet(), contains("9", "1", "5"));
    }

    @Test
    public void testInsertionOrderedMap_KeysAreInInsertionOrder_NotCoincidentallySortedByValue() {
        Map<Integer, String> map = insertionOrderedMap();
        map.put(9, "some differently unsorted string aaa");
        map.put(3, "some differently unsorted string bbb");
        map.put(1, "some differently unsorted string zzz");
        map.put(7, "some differently unsorted string yyy");

        assertThat(map.keySet(), contains(9, 3, 1, 7));
    }

    @Test
    public void testInsertionOrderedMap_KeysIterateInInsertionOrder() {
        Map<Integer, String> map = insertionOrderedMap();
        map.put(9, "some string");
        map.put(1, "some string");
        map.put(5, "some string");

        Iterator<Integer> keysIterator = map.keySet().iterator();
        assertThat(keysIterator.next(), is(9));
        assertThat(keysIterator.next(), is(1));
        assertThat(keysIterator.next(), is(5));
    }

    @Test
    public void testInsertionOrderedMap_EntriesAreInInsertionOrder() {
        Map<Integer, String> map = insertionOrderedMap();
        map.put(9, "some string");
        map.put(1, "some string");
        map.put(5, "some string");

        Iterator<Entry<Integer, String>> entriesIterator = map.entrySet().iterator();
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(9, "some string")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(1, "some string")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(5, "some string")));
    }

    @Test
    public void testInsertionOrderedMap_EntriesAreInInsertionOrder_NotCoincidentallySortedByValue() {
        Map<Integer, String> map = insertionOrderedMap();
        map.put(9, "some differently unsorted string aaa");
        map.put(3, "some differently unsorted string bbb");
        map.put(1, "some differently unsorted string zzz");
        map.put(7, "some differently unsorted string yyy");

        Iterator<Entry<Integer, String>> entriesIterator = map.entrySet().iterator();
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(9, "some differently unsorted string aaa")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(3, "some differently unsorted string bbb")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(1, "some differently unsorted string zzz")));
        assertThat(entriesIterator.next(), is(new SimpleEntry<>(7, "some differently unsorted string yyy")));
    }

    @Test
    public void testInsertionOrderedMap_CanBeEmpty() {
        Map<Integer, String> map = insertionOrderedMap();

        assertThat(map.isEmpty(), is(true));
    }

    @Test
    public void testInsertionOrderedMap_ImplementationDetails() {
        Map<Integer, String> map = insertionOrderedMap();

        assertThat(map, is(instanceOf(HashMap.class)));
        assertThat(map, is(instanceOf(LinkedHashMap.class)));
    }

}
