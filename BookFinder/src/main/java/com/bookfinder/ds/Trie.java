package com.bookfinder.ds;

/**
 * Custom prefix tree (Trie) for autocomplete and prefix search.
 *
 * Idea: every word is stored letter by letter along a path starting at the root.
 * Words that share a prefix share the same path, so finding every word that
 * starts with "ca" means walking root -> c -> a once, then collecting what is below.
 *
 * Rules of this Trie:
 *   - Only letters a-z and digits 0-9 are stored (36 slots per node).
 *   - Upper/lower case is ignored; punctuation and spaces are skipped.
 *     ("Don't" is stored as "dont"; a word with accents loses the accented letter.)
 *   - It stores single WORDS. To index a title, insert each word of the title.
 *
 * Complexity (L = length of the word/prefix, M = number of nodes below the prefix):
 *   insert                 O(L)
 *   contains / startsWith  O(L)
 *   autocomplete           O(L + M)  (the limit stops the DFS early)
 *   bookIdsFor             O(L + M)
 *   Space                  O(N * 36) worst case, N = total nodes. Each node holds a 36-slot
 *                          array: fast lookup, but more memory than a HashMap-based node.
 */
public class Trie {

    /** 26 letters + 10 digits. */
    static final int ALPHABET_SIZE = 36;

    private final TrieNode root = new TrieNode();
    private int wordCount = 0;   // number of distinct words stored
    private int nodeCount = 1;   // starts at 1 because of the root

    // ------------------------------------------------------------------
    // Insert
    // ------------------------------------------------------------------

    /**
     * Stores a word and links it to a book id. O(L).
     * Words with no letters or digits are ignored.
     */
    public void insert(String word, int bookId) {
        if (word == null) {
            return;
        }
        TrieNode node = root;
        boolean hasValidChar = false;

        for (int i = 0; i < word.length(); i++) {
            int idx = indexOf(word.charAt(i));
            if (idx < 0) {
                continue; // skip punctuation, spaces, symbols
            }
            hasValidChar = true;
            if (node.children[idx] == null) {
                node.children[idx] = new TrieNode(); // create the path as we go
                nodeCount++;
            }
            node = node.children[idx];
        }

        if (!hasValidChar) {
            return;
        }
        if (!node.isEndOfWord) {
            node.isEndOfWord = true;
            wordCount++;
        }
        node.addBookId(bookId);
    }

    // ------------------------------------------------------------------
    // Search
    // ------------------------------------------------------------------

    /** True if this exact word is stored. O(L). */
    public boolean contains(String word) {
        if (normalize(word).isEmpty()) {
            return false;
        }
        TrieNode node = findNode(word);
        return node != null && node.isEndOfWord;
    }

    /** True if at least one stored word starts with this prefix. O(L). */
    public boolean startsWith(String prefix) {
        return findNode(prefix) != null;
    }

    /**
     * Returns up to 'limit' stored words that start with the prefix,
     * in alphabetical order. O(L + M), but stops early once 'limit' is reached.
     */
    public DynamicArray<String> autocomplete(String prefix, int limit) {
        DynamicArray<String> results = new DynamicArray<>();
        TrieNode start = findNode(prefix);
        if (start == null || limit <= 0) {
            return results; // nothing starts with this prefix
        }
        StringBuilder path = new StringBuilder(normalize(prefix));
        collectWords(start, path, results, limit);
        return results;
    }

    /**
     * Returns the ids of every book linked to a word that starts with the prefix.
     * The same id can appear more than once if a book has several matching words
     * (the caller removes duplicates). O(L + M).
     */
    public DynamicArray<Integer> bookIdsFor(String prefix) {
        DynamicArray<Integer> ids = new DynamicArray<>();
        TrieNode start = findNode(prefix);
        if (start != null) {
            collectBookIds(start, ids);
        }
        return ids;
    }

    public int wordCount() {
        return wordCount;
    }

    public int nodeCount() {
        return nodeCount;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * Lowercases and removes everything that is not a-z or 0-9.
     * Example: "Don't!" becomes "dont".
     */
    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            int idx = indexOf(text.charAt(i));
            if (idx >= 0) {
                sb.append(charOf(idx));
            }
        }
        return sb.toString();
    }

    /** Walks down the Trie along the prefix. Returns null if the path does not exist. O(L). */
    private TrieNode findNode(String prefix) {
        TrieNode node = root; // an empty prefix stays at the root (= every word)
        if (prefix == null) {
            return node;
        }
        for (int i = 0; i < prefix.length(); i++) {
            int idx = indexOf(prefix.charAt(i));
            if (idx < 0) {
                continue;
            }
            node = node.children[idx];
            if (node == null) {
                return null; // no stored word has this prefix
            }
        }
        return node;
    }

    /**
     * Depth-First Search: visits the subtree under a node and collects every complete word.
     * 'path' holds the letters from the root to the current node (we add a letter when going
     * down and remove it when coming back = backtracking).
     * Children are visited in index order (a..z, then 0..9), so results come out alphabetical.
     */
    private void collectWords(TrieNode node, StringBuilder path, DynamicArray<String> out, int limit) {
        if (out.size() >= limit) {
            return;
        }
        if (node.isEndOfWord) {
            out.add(path.toString());
        }
        for (int i = 0; i < ALPHABET_SIZE; i++) {
            if (out.size() >= limit) {
                return;
            }
            TrieNode child = node.children[i];
            if (child != null) {
                path.append(charOf(i));                  // go down
                collectWords(child, path, out, limit);
                path.setLength(path.length() - 1);       // come back up
            }
        }
    }

    /** Same DFS, but collects book ids instead of words. */
    private void collectBookIds(TrieNode node, DynamicArray<Integer> out) {
        if (node.isEndOfWord) {
            for (int k = 0; k < node.bookIds.size(); k++) {
                out.add(node.bookIds.get(k));
            }
        }
        for (int i = 0; i < ALPHABET_SIZE; i++) {
            if (node.children[i] != null) {
                collectBookIds(node.children[i], out);
            }
        }
    }

    /** a-z -> 0..25, 0-9 -> 26..35, anything else -> -1 (skipped). Case-insensitive. */
    private static int indexOf(char c) {
        char lower = Character.toLowerCase(c);
        if (lower >= 'a' && lower <= 'z') {
            return lower - 'a';
        }
        if (lower >= '0' && lower <= '9') {
            return 26 + (lower - '0');
        }
        return -1;
    }

    /** Reverse of indexOf. */
    private static char charOf(int index) {
        return index < 26 ? (char) ('a' + index) : (char) ('0' + (index - 26));
    }
}
