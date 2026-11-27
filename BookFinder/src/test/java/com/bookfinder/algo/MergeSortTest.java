package com.bookfinder.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookfinder.ds.DynamicArray;
import java.util.Comparator;
import java.util.Random;
import org.junit.jupiter.api.Test;

public class MergeSortTest {

    private static DynamicArray<Integer> listOf(int... values) {
        DynamicArray<Integer> list = new DynamicArray<>();
        for (int v : values) {
            list.add(v);
        }
        return list;
    }

    private static boolean isSorted(DynamicArray<Integer> list) {
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i - 1) > list.get(i)) {
                return false;
            }
        }
        return true;
    }

    @Test
    void sortsRandomOrder() {
        DynamicArray<Integer> list = listOf(5, 2, 9, 1, 7, 3);
        MergeSort.sort(list, Comparator.naturalOrder());
        assertTrue(isSorted(list));
        assertEquals(1, list.get(0));
        assertEquals(9, list.get(5));
    }

    @Test
    void sortsReversedAndAlreadySorted() {
        DynamicArray<Integer> reversed = listOf(5, 4, 3, 2, 1);
        MergeSort.sort(reversed, Comparator.naturalOrder());
        assertTrue(isSorted(reversed));

        DynamicArray<Integer> sorted = listOf(1, 2, 3, 4, 5);
        MergeSort.sort(sorted, Comparator.naturalOrder());
        assertTrue(isSorted(sorted));
    }

    @Test
    void handlesDuplicates() {
        DynamicArray<Integer> list = listOf(3, 1, 3, 1, 2, 2);
        MergeSort.sort(list, Comparator.naturalOrder());
        assertTrue(isSorted(list));
        assertEquals(6, list.size());
    }

    @Test
    void handlesEmptyAndSingle() {
        DynamicArray<Integer> empty = new DynamicArray<>();
        MergeSort.sort(empty, Comparator.naturalOrder());
        assertEquals(0, empty.size());

        DynamicArray<Integer> single = listOf(42);
        MergeSort.sort(single, Comparator.naturalOrder());
        assertEquals(42, single.get(0));
    }

    @Test
    void supportsDescendingOrder() {
        DynamicArray<Integer> list = listOf(1, 3, 2);
        MergeSort.sort(list, Comparator.<Integer>naturalOrder().reversed());
        assertEquals(3, list.get(0));
        assertEquals(1, list.get(2));
    }

    @Test
    void isStable() {
        // Sort pairs by the first digit only: equal keys must keep their original order.
        DynamicArray<String> list = new DynamicArray<>();
        list.add("2a");
        list.add("1a");
        list.add("2b");
        list.add("1b");
        MergeSort.sort(list, (x, y) -> Character.compare(x.charAt(0), y.charAt(0)));
        assertEquals("1a", list.get(0));
        assertEquals("1b", list.get(1));
        assertEquals("2a", list.get(2));
        assertEquals("2b", list.get(3));
    }

    @Test
    void sortsLargeRandomList() {
        Random random = new Random(42);
        DynamicArray<Integer> list = new DynamicArray<>();
        for (int i = 0; i < 10000; i++) {
            list.add(random.nextInt(1000));
        }
        MergeSort.sort(list, Comparator.naturalOrder());
        assertEquals(10000, list.size());
        assertTrue(isSorted(list));
    }
}
