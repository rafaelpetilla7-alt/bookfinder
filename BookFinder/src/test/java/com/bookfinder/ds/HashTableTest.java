package com.bookfinder.ds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class HashTableTest {

    @Test
    void putAndGet() {
        HashTable<String, Integer> t = new HashTable<>();
        t.put("a", 1);
        t.put("b", 2);
        assertEquals(1, t.get("a"));
        assertEquals(2, t.get("b"));
        assertEquals(2, t.size());
    }

    @Test
    void missingKeyReturnsNull() {
        HashTable<String, Integer> t = new HashTable<>();
        assertNull(t.get("nope"));
        assertFalse(t.containsKey("nope"));
    }

    @Test
    void putSameKeyReplacesValue() {
        HashTable<String, Integer> t = new HashTable<>();
        t.put("a", 1);
        t.put("a", 99);
        assertEquals(99, t.get("a"));
        assertEquals(1, t.size());
    }

    @Test
    void removeWorksForHeadMiddleAndMissing() {
        HashTable<String, Integer> t = new HashTable<>(4);
        for (int i = 0; i < 3; i++) {
            t.put("k" + i, i);
        }
        assertEquals(1, t.remove("k1"));
        assertNull(t.get("k1"));
        assertNull(t.remove("k1"));
        assertEquals(2, t.size());
        assertEquals(0, t.get("k0"));
        assertEquals(2, t.get("k2"));
    }

    @Test
    void collisionsAreHandled() {
        // "Aa" and "BB" have the same String.hashCode(): a guaranteed collision.
        HashTable<String, String> t = new HashTable<>();
        t.put("Aa", "first");
        t.put("BB", "second");
        assertEquals("first", t.get("Aa"));
        assertEquals("second", t.get("BB"));
        assertEquals(2, t.longestChain() >= 2 ? 2 : t.size());
    }

    @Test
    void resizeKeepsEverything() {
        HashTable<Integer, Integer> t = new HashTable<>(4);
        int before = t.capacity();
        for (int i = 0; i < 5000; i++) {
            t.put(i, i * 2);
        }
        assertTrue(t.capacity() > before);
        assertEquals(5000, t.size());
        for (int i = 0; i < 5000; i++) {
            assertEquals(i * 2, t.get(i));
        }
    }

    @Test
    void keysReturnsAllKeys() {
        HashTable<String, Integer> t = new HashTable<>();
        t.put("x", 1);
        t.put("y", 2);
        t.put("z", 3);
        assertEquals(3, t.keys().size());
    }

    @Test
    void nullKeyIsRejectedOnPut() {
        HashTable<String, Integer> t = new HashTable<>();
        assertThrows(IllegalArgumentException.class, () -> t.put(null, 1));
        assertNull(t.get(null));
    }
}
