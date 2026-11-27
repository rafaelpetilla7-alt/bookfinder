package com.bookfinder.algo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bookfinder.ds.DynamicArray;
import org.junit.jupiter.api.Test;

public class JaccardSimilarityTest {

    private static DynamicArray<String> tags(String... values) {
        DynamicArray<String> list = new DynamicArray<>();
        for (String v : values) {
            list.add(v);
        }
        return list;
    }

    @Test
    void identicalSetsScoreOne() {
        assertEquals(1.0, JaccardSimilarity.score(tags("a", "b"), tags("b", "a")), 1e-9);
    }

    @Test
    void disjointSetsScoreZero() {
        assertEquals(0.0, JaccardSimilarity.score(tags("a", "b"), tags("c", "d")), 1e-9);
    }

    @Test
    void partialOverlap() {
        // shared = 2 (fantasy, magic); union = 3 + 3 - 2 = 4; score = 0.5
        double score = JaccardSimilarity.score(tags("fantasy", "magic", "young-adult"),
                                               tags("fantasy", "magic", "dragons"));
        assertEquals(0.5, score, 1e-9);
    }

    @Test
    void emptySetsScoreZero() {
        assertEquals(0.0, JaccardSimilarity.score(tags(), tags()), 1e-9);
        assertEquals(0.0, JaccardSimilarity.score(tags("a"), tags()), 1e-9);
    }

    @Test
    void fromCountsMatchesScore() {
        assertEquals(0.5, JaccardSimilarity.fromCounts(2, 3, 3), 1e-9);
        assertEquals(0.0, JaccardSimilarity.fromCounts(0, 0, 0), 1e-9);
    }
}
