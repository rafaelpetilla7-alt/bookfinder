package com.bookfinder.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TagCleanerTest {

    @Test
    void rejectsPersonalShelfTags() {
        String[] noisy = {"to-read", "favorites", "currently-reading", "owned", "kindle", "books-i-own",
                          "my-library", "2014-reads", "e-book", "audiobook", "wish-list", "dnf", "default"};
        for (String tag : noisy) {
            assertFalse(TagCleaner.isUsefulTag(tag), tag + " should be rejected");
        }
    }

    @Test
    void keepsRealSubjectTags() {
        String[] good = {"fantasy", "science-fiction", "young-adult", "historical-fiction", "dystopian", "non-fiction"};
        for (String tag : good) {
            assertTrue(TagCleaner.isUsefulTag(tag), tag + " should be kept");
        }
    }

    @Test
    void rejectsShortAndNumericTags() {
        assertFalse(TagCleaner.isUsefulTag("ab"));
        assertFalse(TagCleaner.isUsefulTag("2015"));
        assertFalse(TagCleaner.isUsefulTag(""));
        assertFalse(TagCleaner.isUsefulTag(null));
    }

    @Test
    void normalizeLowercasesAndUsesHyphens() {
        assertEquals("science-fiction", TagCleaner.normalize("  Science Fiction "));
        assertEquals("", TagCleaner.normalize(null));
    }
}
