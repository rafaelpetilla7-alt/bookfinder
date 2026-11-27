package com.bookfinder.ds;

/**
 * Custom resizable array (our own version of ArrayList).
 *
 * How it works: items live in a plain Object[]. When the array is full,
 * grow() creates a new array that is DOUBLE the size and copies everything over.
 * Doubling is the key idea: it makes add() amortized O(1).
 *
 * Complexity:
 *   get / set  O(1)
 *   add        amortized O(1)  (a single add that triggers grow() costs O(n))
 *   Space      O(n)
 *
 * Used for: storing all books, result lists, and the book-id lists inside Trie nodes.
 *
 * @param <T> type of the items stored
 */
public class DynamicArray<T> {

    private static final int DEFAULT_CAPACITY = 10;

    private Object[] data; // the underlying storage
    private int size;      // how many items are really stored (not the same as data.length)

    public DynamicArray() {
        this(DEFAULT_CAPACITY);
    }

    public DynamicArray(int initialCapacity) {
        if (initialCapacity < 1) {
            initialCapacity = DEFAULT_CAPACITY;
        }
        data = new Object[initialCapacity];
        size = 0;
    }

    /** Adds an item at the end. Amortized O(1). */
    public void add(T item) {
        if (size == data.length) {
            grow(); // no room left: make the array bigger first
        }
        data[size] = item;
        size++;
    }

    /** Returns the item at the given index. O(1). */
    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) data[index];
    }

    /** Replaces the item at the given index. O(1). */
    public void set(int index, T item) {
        checkIndex(index);
        data[index] = item;
    }

    /** Removes and returns the last item. O(1). */
    @SuppressWarnings("unchecked")
    public T removeLast() {
        if (size == 0) {
            throw new IndexOutOfBoundsException("The list is empty");
        }
        T item = (T) data[size - 1];
        data[size - 1] = null; // let the garbage collector free it
        size--;
        return item;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** Current capacity of the underlying array (useful for tests and documentation). */
    public int capacity() {
        return data.length;
    }

    /** Removes all items. O(n) because references are cleared so they can be garbage collected. */
    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
    }

    /** Doubles the capacity and copies the old items into the new array. O(n). */
    private void grow() {
        Object[] bigger = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = data[i];
        }
        data = bigger;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }
}
