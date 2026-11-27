package com.bookfinder.ds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class DynamicArrayTest {

    @Test
    void addAndGet() {
        DynamicArray<String> list = new DynamicArray<>();
        list.add("a");
        list.add("b");
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
    }

    @Test
    void growsWhenFullAndKeepsOrder() {
        DynamicArray<Integer> list = new DynamicArray<>(2);
        for (int i = 0; i < 100; i++) {
            list.add(i);
        }
        assertEquals(100, list.size());
        assertTrue(list.capacity() >= 100);
        for (int i = 0; i < 100; i++) {
            assertEquals(i, list.get(i));
        }
    }

    @Test
    void setReplacesItem() {
        DynamicArray<String> list = new DynamicArray<>();
        list.add("old");
        list.set(0, "new");
        assertEquals("new", list.get(0));
    }

    @Test
    void invalidIndexThrows() {
        DynamicArray<String> list = new DynamicArray<>();
        list.add("x");
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(5, "y"));
    }

    @Test
    void clearEmptiesTheList() {
        DynamicArray<String> list = new DynamicArray<>();
        list.add("x");
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    void removeLastReturnsAndRemoves() {
        DynamicArray<String> list = new DynamicArray<>();
        list.add("a");
        list.add("b");
        assertEquals("b", list.removeLast());
        assertEquals(1, list.size());
        assertEquals("a", list.removeLast());
        assertTrue(list.isEmpty());
        assertThrows(IndexOutOfBoundsException.class, () -> list.removeLast());
    }
}
