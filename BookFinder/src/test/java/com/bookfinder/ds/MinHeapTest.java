package com.bookfinder.ds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Random;
import org.junit.jupiter.api.Test;

public class MinHeapTest {

    @Test
    void extractsInAscendingOrder() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.naturalOrder());
        int[] values = {5, 3, 8, 1, 9, 2, 7};
        for (int v : values) {
            heap.insert(v);
        }
        int[] expected = {1, 2, 3, 5, 7, 8, 9};
        for (int e : expected) {
            assertEquals(e, heap.extractMin());
        }
        assertTrue(heap.isEmpty());
    }

    @Test
    void peekDoesNotRemove() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.naturalOrder());
        heap.insert(4);
        heap.insert(2);
        assertEquals(2, heap.peekMin());
        assertEquals(2, heap.size());
    }

    @Test
    void emptyHeapThrows() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.naturalOrder());
        assertThrows(NoSuchElementException.class, () -> heap.extractMin());
        assertThrows(NoSuchElementException.class, () -> heap.peekMin());
    }

    @Test
    void handlesDuplicates() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.naturalOrder());
        heap.insert(2);
        heap.insert(2);
        heap.insert(1);
        assertEquals(1, heap.extractMin());
        assertEquals(2, heap.extractMin());
        assertEquals(2, heap.extractMin());
    }

    @Test
    void customComparatorMakesItAMaxHeap() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.<Integer>naturalOrder().reversed());
        heap.insert(1);
        heap.insert(9);
        heap.insert(5);
        assertEquals(9, heap.extractMin());
    }

    @Test
    void largeRandomInputComesOutSorted() {
        Random random = new Random(1);
        MinHeap<Integer> heap = new MinHeap<>(Comparator.naturalOrder());
        for (int i = 0; i < 5000; i++) {
            heap.insert(random.nextInt(100000));
        }
        int previous = Integer.MIN_VALUE;
        while (!heap.isEmpty()) {
            int current = heap.extractMin();
            assertTrue(previous <= current);
            previous = current;
        }
    }
}
