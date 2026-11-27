package com.bookfinder.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookfinder.ds.DynamicArray;
import java.util.Comparator;
import org.junit.jupiter.api.Test;

public class TopKSelectorTest {

    private static DynamicArray<Integer> listOf(int... values) {
        DynamicArray<Integer> list = new DynamicArray<>();
        for (int v : values) {
            list.add(v);
        }
        return list;
    }

    @Test
    void returnsKLargestBestFirst() {
        DynamicArray<Integer> top = TopKSelector.selectTopK(listOf(5, 1, 9, 3, 7, 2), 3, Comparator.naturalOrder());
        assertEquals(3, top.size());
        assertEquals(9, top.get(0));
        assertEquals(7, top.get(1));
        assertEquals(5, top.get(2));
    }

    @Test
    void kLargerThanNReturnsEverythingSorted() {
        DynamicArray<Integer> top = TopKSelector.selectTopK(listOf(2, 8, 4), 10, Comparator.naturalOrder());
        assertEquals(3, top.size());
        assertEquals(8, top.get(0));
        assertEquals(2, top.get(2));
    }

    @Test
    void kOfOneReturnsTheBest() {
        DynamicArray<Integer> top = TopKSelector.selectTopK(listOf(4, 6, 5), 1, Comparator.naturalOrder());
        assertEquals(1, top.size());
        assertEquals(6, top.get(0));
    }

    @Test
    void zeroKOrEmptyInputGivesEmpty() {
        assertTrue(TopKSelector.selectTopK(listOf(1, 2), 0, Comparator.<Integer>naturalOrder()).isEmpty());
        assertTrue(TopKSelector.selectTopK(new DynamicArray<Integer>(), 5, Comparator.<Integer>naturalOrder()).isEmpty());
    }

    @Test
    void handlesTies() {
        DynamicArray<Integer> top = TopKSelector.selectTopK(listOf(5, 5, 5, 1), 2, Comparator.naturalOrder());
        assertEquals(2, top.size());
        assertEquals(5, top.get(0));
        assertEquals(5, top.get(1));
    }

    @Test
    void worksWithReversedComparatorForSmallest() {
        DynamicArray<Integer> top = TopKSelector.selectTopK(listOf(5, 1, 9, 3), 2, Comparator.<Integer>naturalOrder().reversed());
        assertEquals(1, top.get(0));
        assertEquals(3, top.get(1));
    }
}
