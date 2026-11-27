package com.bookfinder.ds;

/**
 * One key/value pair inside a HashTable bucket. Entries in the same bucket
 * are linked together through 'next' (a small linked list = separate chaining).
 */
class HashEntry<K, V> {

    final K key;
    V value;
    HashEntry<K, V> next;

    HashEntry(K key, V value) {
        this.key = key;
        this.value = value;
    }
}
