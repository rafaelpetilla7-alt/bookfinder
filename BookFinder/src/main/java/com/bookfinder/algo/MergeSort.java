package com.bookfinder.algo;

import com.bookfinder.ds.DynamicArray;
import java.util.Comparator;

/**
 * Custom stable merge sort (we do NOT use Collections.sort or Arrays.sort).
 *
 * Divide and conquer:
 *   1. Split the range in half.
 *   2. Sort each half (recursively).
 *   3. Merge the two sorted halves into one sorted range.
 *
 * Stable: when two items compare as equal, the one that was first stays first
 * (we take from the LEFT half when compare <= 0). Example: sort by title, then by rating;
 * books with the same rating keep their title order.
 *
 * Complexity:
 *   Time   O(n log n) in the best, average, and worst case
 *          (log n levels of splitting, n work to merge on each level)
 *   Space  O(n) for the temporary array used while merging
 */
public class MergeSort {

    private MergeSort() {
        // utility class: nothing to create
    }

    /**
     * Sorts the list in place using the given rule (comparator).
     * A comparator returns negative if a goes before b, zero if equal, positive if after.
     */
    @SuppressWarnings("unchecked")
    public static <T> void sort(DynamicArray<T> list, Comparator<? super T> cmp) {
        int n = list.size();
        if (n < 2) {
            return; // 0 or 1 item is already sorted
        }
        // Work on plain arrays: simple and fast.
        Object[] a = new Object[n];
        Object[] temp = new Object[n];
        for (int i = 0; i < n; i++) {
            a[i] = list.get(i);
        }

        mergeSort(a, temp, 0, n - 1, (Comparator<Object>) cmp);

        for (int i = 0; i < n; i++) {
            list.set(i, (T) a[i]);
        }
    }

    /** Sorts a[lo..hi] (both ends included). */
    private static void mergeSort(Object[] a, Object[] temp, int lo, int hi, Comparator<Object> cmp) {
        if (lo >= hi) {
            return; // base case: one item
        }
        int mid = lo + (hi - lo) / 2;
        mergeSort(a, temp, lo, mid, cmp);       // sort left half
        mergeSort(a, temp, mid + 1, hi, cmp);   // sort right half
        merge(a, temp, lo, mid, hi, cmp);       // combine
    }

    /** Merges the sorted ranges a[lo..mid] and a[mid+1..hi]. O(hi - lo + 1). */
    private static void merge(Object[] a, Object[] temp, int lo, int mid, int hi, Comparator<Object> cmp) {
        int i = lo;       // pointer in the left half
        int j = mid + 1;  // pointer in the right half
        int k = lo;       // where to write in temp

        while (i <= mid && j <= hi) {
            if (cmp.compare(a[i], a[j]) <= 0) { // <= keeps the sort stable
                temp[k++] = a[i++];
            } else {
                temp[k++] = a[j++];
            }
        }
        while (i <= mid) {   // left half still has items
            temp[k++] = a[i++];
        }
        while (j <= hi) {    // right half still has items
            temp[k++] = a[j++];
        }
        for (int x = lo; x <= hi; x++) { // copy the merged range back
            a[x] = temp[x];
        }
    }
}
