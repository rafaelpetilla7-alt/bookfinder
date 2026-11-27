package com.bookfinder.algo;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.ds.MinHeap;
import java.util.Comparator;

/**
 * Picks the K best items using a MinHeap of size K, without sorting everything.
 *
 * Idea: keep a min-heap that holds the best K items seen so far. Its root is the WORST of
 * those K. For each new item: if the heap is not full, add it; otherwise, if the item is
 * better than the root, remove the root and add the item. Everything else is ignored.
 *
 * The comparator must say "better = greater" (compare(a, b) > 0 means a is better than b).
 * Example: to get the highest ratings, compare the ratings in normal ascending order.
 *
 * Complexity (n = items, k = how many we keep):
 *   Time   O(n log k)  (each item costs at most one insert + one remove on a heap of size k)
 *   Space  O(k)
 * Compare with sorting everything: O(n log n). When k is small (like 10), the heap is cheaper.
 */
public class TopKSelector {

    private TopKSelector() {
    }

    /** Returns the k best items, best first. If there are fewer than k items, returns them all. */
    @SuppressWarnings("unchecked")
    public static <T> DynamicArray<T> selectTopK(DynamicArray<T> items, int k,
                                                 Comparator<? super T> betterIsGreater) {
        DynamicArray<T> result = new DynamicArray<>();
        if (k <= 0) {
            return result;
        }

        // The heap's minimum is the worst of the kept items.
        MinHeap<T> heap = new MinHeap<>(betterIsGreater);
        for (int i = 0; i < items.size(); i++) {
            T item = items.get(i);
            if (heap.size() < k) {
                heap.insert(item);
            } else if (betterIsGreater.compare(item, heap.peekMin()) > 0) {
                heap.extractMin();   // drop the worst of the kept items
                heap.insert(item);
            }
        }

        // Extracting gives worst -> best, so we fill the result from the back.
        int m = heap.size();
        Object[] ordered = new Object[m];
        for (int i = 0; i < m; i++) {
            ordered[i] = heap.extractMin();
        }
        for (int i = m - 1; i >= 0; i--) {
            result.add((T) ordered[i]);
        }
        return result;
    }
}
