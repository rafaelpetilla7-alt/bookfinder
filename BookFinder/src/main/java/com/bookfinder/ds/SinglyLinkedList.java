package com.bookfinder.ds;

/**
 * Custom singly linked list: a chain of nodes, each pointing to the next one.
 * We keep a pointer to both the head (first) and the tail (last) node.
 *
 * Used for: the "recent searches" list in the CLI (newest first, only a few items).
 *
 * Complexity (n = number of items):
 *   addFirst / addLast  O(1)
 *   removeLast          O(n)  (we must walk to the node before the tail)
 *   get(index)          O(n)
 *   contains / remove   O(n)
 *   Space               O(n)
 *
 * @param <T> type of the items stored
 */
public class SinglyLinkedList<T> {

    private static class Node<T> {
        T value;
        Node<T> next;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    /** Adds an item at the front. O(1). */
    public void addFirst(T value) {
        Node<T> node = new Node<>(value);
        node.next = head;
        head = node;
        if (tail == null) {
            tail = node; // the list was empty
        }
        size++;
    }

    /** Adds an item at the end. O(1). */
    public void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (tail == null) {
            head = node;
            tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** Removes and returns the last item. O(n). */
    public T removeLast() {
        if (head == null) {
            throw new IndexOutOfBoundsException("The list is empty");
        }
        T value = tail.value;
        if (head == tail) {
            head = null;
            tail = null;
        } else {
            Node<T> current = head;
            while (current.next != tail) { // stop at the node just before the tail
                current = current.next;
            }
            current.next = null;
            tail = current;
        }
        size--;
        return value;
    }

    /** Returns the item at the index (0 = first). O(n). */
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.value;
    }

    /** True if an equal item is in the list. O(n). */
    public boolean contains(T value) {
        Node<T> current = head;
        while (current != null) {
            if (current.value.equals(value)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /** Removes the first item equal to the value. Returns true if something was removed. O(n). */
    public boolean remove(T value) {
        Node<T> previous = null;
        Node<T> current = head;
        while (current != null) {
            if (current.value.equals(value)) {
                if (previous == null) {
                    head = current.next;     // removing the first node
                } else {
                    previous.next = current.next;
                }
                if (current == tail) {
                    tail = previous;         // removing the last node
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }
}
