package com.bookfinder.algo;

import com.bookfinder.ds.DynamicArray;

/**
 * Jaccard similarity between two sets of tags:
 *
 *      J(A, B) = |A intersect B| / |A union B|
 *
 * 0.0 means nothing in common; 1.0 means exactly the same tags.
 * Example: A = {fantasy, magic, young-adult}, B = {fantasy, magic, dragons}
 *          shared = 2, union = 3 + 3 - 2 = 4, so J = 2 / 4 = 0.5
 *
 * Complexity (a = tags in A, b = tags in B):
 *   score       O(a * b)  (we check every tag of A against every tag of B; a and b are small
 *               because each book keeps at most 15 tags)
 *   fromCounts  O(1)
 *   Space       O(1)
 *
 * Note: each list is treated as a set, so it must not contain the same tag twice.
 */
public class JaccardSimilarity {

    private JaccardSimilarity() {
    }

    public static double score(DynamicArray<String> a, DynamicArray<String> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0; // a book with no tags has nothing to compare
        }
        return fromCounts(countShared(a, b), a.size(), b.size());
    }

    /** Computes the score when the number of shared tags is already known. O(1). */
    public static double fromCounts(int shared, int sizeA, int sizeB) {
        int union = sizeA + sizeB - shared; // inclusion-exclusion: shared tags were counted twice
        if (union <= 0) {
            return 0.0;
        }
        return (double) shared / union;
    }

    private static int countShared(DynamicArray<String> a, DynamicArray<String> b) {
        int shared = 0;
        for (int i = 0; i < a.size(); i++) {
            for (int j = 0; j < b.size(); j++) {
                if (a.get(i).equals(b.get(j))) {
                    shared++;
                    break; // a tag can match only once
                }
            }
        }
        return shared;
    }
}
