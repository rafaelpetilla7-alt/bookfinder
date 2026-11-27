package com.bookfinder.ds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class SinglyLinkedListTest {

    @Test
    void addFirstAndAddLastKeepOrder() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        list.addLast("b");
        list.addFirst("a");
        list.addLast("c");
        assertEquals(3, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(2));
    }

    @Test
    void removeLastWorksForManyOneAndEmpty() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        list.addLast("a");
        list.addLast("b");
        assertEquals("b", list.removeLast());
        assertEquals("a", list.removeLast());
        assertTrue(list.isEmpty());
        assertThrows(IndexOutOfBoundsException.class, () -> list.removeLast());
        list.addLast("again"); // the tail must be valid after emptying
        assertEquals("again", list.get(0));
    }

    @Test
    void containsAndRemoveValue() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        list.addLast("a");
        list.addLast("b");
        list.addLast("c");
        assertTrue(list.contains("b"));
        assertTrue(list.remove("b"));
        assertFalse(list.contains("b"));
        assertFalse(list.remove("zzz"));
        assertEquals(2, list.size());
        assertTrue(list.remove("c"));      // remove the tail
        list.addLast("d");                 // tail pointer must still work
        assertEquals("d", list.get(list.size() - 1));
        assertTrue(list.remove("a"));      // remove the head
        assertEquals("d", list.get(0));
    }

    @Test
    void getOutOfRangeThrows() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
    }
}
