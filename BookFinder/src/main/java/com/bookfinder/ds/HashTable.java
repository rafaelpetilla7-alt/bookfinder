package com.bookfinder.ds;

/**
 * Custom hash table with separate chaining (our own version of HashMap).
 *
 * How it works:
 *   - An array of "buckets". The key's hash code decides which bucket to use.
 *   - Keys that land in the same bucket (a collision) are chained in a linked list.
 *   - When the table gets too full (load factor above 0.75), the array doubles
 *     and every entry is moved to its new bucket (rehash). This keeps the chains short.
 *
 * Used for:
 *   - ISBN -> book id lookup (SearchService)
 *   - tag -> list of book ids, the inverted index (RecommendService)
 *   - the set of noisy tag words (TagCleaner) and Goodreads id -> book index (DataLoader)
 *
 * Complexity (n = number of entries):
 *   put / get / containsKey / remove  O(1) average, O(n) worst case (all keys in one bucket)
 *   resize (rehash)                   O(n), but rare, so put stays O(1) amortized
 *   keys()                            O(capacity + n)
 *   Space                             O(n)
 *
 * @param <K> key type (needs equals and hashCode, like String or Integer)
 * @param <V> value type
 */
public class HashTable<K, V> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double MAX_LOAD_FACTOR = 0.75;

    private HashEntry<K, V>[] buckets;
    private int size;

    public HashTable() {
        this(DEFAULT_CAPACITY);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public HashTable(int initialCapacity) {
        if (initialCapacity < 4) {
            initialCapacity = 4;
        }
        buckets = (HashEntry<K, V>[]) new HashEntry[initialCapacity];
    }

    /** Adds the pair, or replaces the value if the key already exists. O(1) average. */
    public void put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Key must not be null");
        }
        int index = indexFor(key, buckets.length);

        // 1. If the key is already in the chain, just replace its value.
        for (HashEntry<K, V> e = buckets[index]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                e.value = value;
                return;
            }
        }
        // 2. Otherwise add a new entry at the front of the chain.
        HashEntry<K, V> entry = new HashEntry<>(key, value);
        entry.next = buckets[index];
        buckets[index] = entry;
        size++;

        if (size > buckets.length * MAX_LOAD_FACTOR) {
            resize();
        }
    }

    /** Returns the value for the key, or null if it is not there. O(1) average. */
    public V get(K key) {
        HashEntry<K, V> e = findEntry(key);
        return e == null ? null : e.value;
    }

    public boolean containsKey(K key) {
        return findEntry(key) != null;
    }

    /** Removes the key. Returns the removed value, or null if it was not there. O(1) average. */
    public V remove(K key) {
        if (key == null) {
            return null;
        }
        int index = indexFor(key, buckets.length);
        HashEntry<K, V> previous = null;
        for (HashEntry<K, V> e = buckets[index]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                if (previous == null) {
                    buckets[index] = e.next;   // removing the first entry of the chain
                } else {
                    previous.next = e.next;
                }
                size--;
                return e.value;
            }
            previous = e;
        }
        return null;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** All keys, in no particular order. O(capacity + n). */
    public DynamicArray<K> keys() {
        DynamicArray<K> result = new DynamicArray<>();
        for (int i = 0; i < buckets.length; i++) {
            for (HashEntry<K, V> e = buckets[i]; e != null; e = e.next) {
                result.add(e.key);
            }
        }
        return result;
    }

    /** Number of buckets (useful for tests and documentation). */
    public int capacity() {
        return buckets.length;
    }

    /** Length of the longest chain: a quick measure of how well the hash spreads the keys. O(capacity + n). */
    public int longestChain() {
        int longest = 0;
        for (int i = 0; i < buckets.length; i++) {
            int length = 0;
            for (HashEntry<K, V> e = buckets[i]; e != null; e = e.next) {
                length++;
            }
            if (length > longest) {
                longest = length;
            }
        }
        return longest;
    }

    // ------------------------------------------------------------------

    private HashEntry<K, V> findEntry(K key) {
        if (key == null) {
            return null;
        }
        int index = indexFor(key, buckets.length);
        for (HashEntry<K, V> e = buckets[index]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                return e;
            }
        }
        return null;
    }

    /**
     * Turns a key into a bucket number.
     * We mix the high bits into the low bits (h ^ h>>>16) so keys that differ only in
     * their upper bits still spread out, then make it non-negative and wrap with modulo.
     */
    private int indexFor(K key, int capacity) {
        int h = key.hashCode();
        h = h ^ (h >>> 16);
        return (h & 0x7fffffff) % capacity;
    }

    /** Doubles the number of buckets and moves every entry to its new bucket. O(n). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void resize() {
        int newCapacity = buckets.length * 2;
        HashEntry<K, V>[] newBuckets = (HashEntry<K, V>[]) new HashEntry[newCapacity];

        for (int i = 0; i < buckets.length; i++) {
            HashEntry<K, V> e = buckets[i];
            while (e != null) {
                HashEntry<K, V> next = e.next;                 // remember before we change e.next
                int index = indexFor(e.key, newCapacity);      // new bucket (capacity changed!)
                e.next = newBuckets[index];
                newBuckets[index] = e;
                e = next;
            }
        }
        buckets = newBuckets;
    }
}
