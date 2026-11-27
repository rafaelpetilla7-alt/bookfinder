package com.bookfinder.ds;

import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * Custom binary min-heap (we do NOT use java.util.PriorityQueue).
 *
 * A heap is a "complete binary tree" stored in an array:
 *   - the parent of index i is (i - 1) / 2
 *   - the children of index i are 2i + 1 and 2i + 2
 *   - the smallest item (by the comparator) is always at index 0
 *
 * insert: add at the end, then "sift up" while it is smaller than its parent.
 * extractMin: take index 0, move the last item to index 0, then "sift down"
 *             while it is bigger than one of its children.
 *
 * Used for: Top-K selection (TopKSelector) and the "top tags" list.
 *
 * Complexity (n = items in the heap):
 *   insert / extractMin  O(log n)  (the tree has about log2(n) levels)
 *   peekMin              O(1)
 *   Space                O(n)
 *
 * @param <T> type of the items
 */
public class MinHeap<T> {

    private final DynamicArray<T> items = new DynamicArray<>();
    private final Comparator<? super T> comparator;

    /** The comparator decides what "smaller" means: the item that sorts first is the minimum. */
    public MinHeap(Comparator<? super T> comparator) {
        this.comparator = comparator;
    }

    public void insert(T item) {
        items.add(item);               // put it at the end...
        siftUp(items.size() - 1);      // ...then move it up to its place
    }

    /** Removes and returns the smallest item. */
    public T extractMin() {
        if (items.isEmpty()) {
            throw new NoSuchElementException("The heap is empty");
        }
        T min = items.get(0);
        T last = items.removeLast();
        if (!items.isEmpty()) {
            items.set(0, last);        // the last item takes the root's place...
            siftDown(0);               // ...then sinks down to its place
        }
        return min;
    }

    /** Returns the smallest item without removing it. O(1). */
    public T peekMin() {
        if (items.isEmpty()) {
            throw new NoSuchElementException("The heap is empty");
        }
        return items.get(0);
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (comparator.compare(items.get(index), items.get(parent)) < 0) {
                swap(index, parent);
                index = parent;
            } else {
                break; // the parent is already smaller or equal: done
            }
        }
    }

    private void siftDown(int index) {
        int n = items.size();
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;
            if (left < n && comparator.compare(items.get(left), items.get(smallest)) < 0) {
                smallest = left;
            }
            if (right < n && comparator.compare(items.get(right), items.get(smallest)) < 0) {
                smallest = right;
            }
            if (smallest == index) {
                break; // both children are bigger or equal: done
            }
            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int i, int j) {
        T temp = items.get(i);
        items.set(i, items.get(j));
        items.set(j, temp);
    }
}
