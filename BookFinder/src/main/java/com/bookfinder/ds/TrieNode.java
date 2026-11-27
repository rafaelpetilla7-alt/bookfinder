package com.bookfinder.ds;

/**
 * One node of the Trie. A node stands for one letter/digit; the path from the
 * root to a node spells a prefix.
 *
 * Fields are package-private on purpose: only Trie works with the nodes directly.
 */
public class TrieNode {

    /** One slot per allowed character (a-z, 0-9). null means "no word continues with this letter". */
    final TrieNode[] children = new TrieNode[Trie.ALPHABET_SIZE];

    /** True if a complete word ends at this node. */
    boolean isEndOfWord = false;

    /** Ids of the books that contain this word (only used when isEndOfWord is true). */
    DynamicArray<Integer> bookIds = null;

    /**
     * Remembers that this word belongs to the given book.
     * If the same book id was just added, it is not added again
     * (happens when a title repeats a word, like "the ... the").
     */
    void addBookId(int bookId) {
        if (bookIds == null) {
            bookIds = new DynamicArray<>();
        }
        int n = bookIds.size();
        if (n > 0 && bookIds.get(n - 1) == bookId) {
            return;
        }
        bookIds.add(bookId);
    }
}
