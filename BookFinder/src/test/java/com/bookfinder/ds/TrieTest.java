package com.bookfinder.ds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TrieTest {

    private Trie sample() {
        Trie t = new Trie();
        t.insert("cat", 1);
        t.insert("car", 2);
        t.insert("cap", 3);
        t.insert("dog", 4);
        return t;
    }

    @Test
    void containsExactWordsOnly() {
        Trie t = sample();
        assertTrue(t.contains("cat"));
        assertFalse(t.contains("ca"));   // a prefix is not a word
        assertFalse(t.contains("cow"));
    }

    @Test
    void startsWithWorks() {
        Trie t = sample();
        assertTrue(t.startsWith("ca"));
        assertFalse(t.startsWith("x"));
    }

    @Test
    void autocompleteIsAlphabetical() {
        DynamicArray<String> r = sample().autocomplete("ca", 10);
        assertEquals(3, r.size());
        assertEquals("cap", r.get(0));
        assertEquals("car", r.get(1));
        assertEquals("cat", r.get(2));
    }

    @Test
    void autocompleteRespectsLimit() {
        assertEquals(2, sample().autocomplete("ca", 2).size());
    }

    @Test
    void noMatchGivesEmptyResult() {
        assertTrue(sample().autocomplete("zz", 10).isEmpty());
        assertTrue(sample().bookIdsFor("zz").isEmpty());
    }

    @Test
    void caseAndPunctuationAreIgnored() {
        Trie t = new Trie();
        t.insert("Don't", 7);
        assertTrue(t.contains("DONT"));
        assertTrue(t.startsWith("don'"));
    }

    @Test
    void emptyPrefixReturnsEverything() {
        assertEquals(4, sample().autocomplete("", 10).size());
    }

    @Test
    void bookIdsForPrefix() {
        DynamicArray<Integer> ids = sample().bookIdsFor("ca");
        assertEquals(3, ids.size());
    }

    @Test
    void sameBookIdIsNotRepeatedForSameWord() {
        Trie t = new Trie();
        t.insert("the", 5);
        t.insert("the", 5);
        assertEquals(1, t.bookIdsFor("the").size());
        assertEquals(1, t.wordCount());
    }

    @Test
    void sameWordCanBelongToManyBooks() {
        Trie t = new Trie();
        t.insert("harry", 1);
        t.insert("harry", 2);
        assertEquals(2, t.bookIdsFor("harry").size());
    }
}
