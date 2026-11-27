package com.bookfinder.service;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.ds.HashTable;
import com.bookfinder.ds.Trie;
import com.bookfinder.model.Book;

/**
 * Title/author search using the Trie.
 *
 * At startup every word of every title and author is inserted into the Trie
 * and linked to the book's id. A search then works like this:
 *   - Split the query into words ("hunger ga" -> "hunger", "ga").
 *   - For each word, ask the Trie for the ids of books that have a word with that prefix.
 *   - Keep only the books that matched ALL the words.
 *
 * Requirement: books.get(i).getId() must equal i (id = position in the array).
 *
 * ISBN lookup uses our HashTable (ISBN -> book id); lookup by id is a direct array access.
 *
 * Complexity (w = words in the query, L = word length, M = Trie nodes below each prefix):
 *   building the index  O(total characters of all titles and authors)
 *   autocomplete        O(L + M), stopped early by the limit
 *   search              O(sum of (L + M) over the words) + O(n) to collect the matches
 *   findById            O(1)
 *   findByIsbn          O(1) average (hash table), O(L) to normalize the ISBN text
 */
public class SearchService {

    private final DynamicArray<Book> books;
    private final Trie trie = new Trie();
    private final HashTable<String, Integer> isbnIndex = new HashTable<>();

    public SearchService(DynamicArray<Book> books) {
        this.books = books;
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            indexText(book.getTitle(), book.getId());
            indexText(book.getAuthors(), book.getId());
            String isbn = normalizeIsbn(book.getIsbn());
            if (!isbn.isEmpty()) {
                isbnIndex.put(isbn, book.getId());
            }
        }
    }

    /** Returns the book with this id, or null. O(1). */
    public Book findById(int id) {
        if (id < 0 || id >= books.size()) {
            return null;
        }
        return books.get(id);
    }

    /** Returns the book with this ISBN, or null. O(1) average. */
    public Book findByIsbn(String isbn) {
        Integer id = isbnIndex.get(normalizeIsbn(isbn));
        return id == null ? null : books.get(id);
    }

    /** Removes spaces and hyphens: "0-439-02348-3" becomes "0439023483". */
    private static String normalizeIsbn(String isbn) {
        if (isbn == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < isbn.length(); i++) {
            char c = isbn.charAt(i);
            if (c != '-' && c != ' ') {
                sb.append(Character.toUpperCase(c));
            }
        }
        return sb.toString();
    }

    /** Inserts every word of a text into the Trie. */
    private void indexText(String text, int bookId) {
        if (text == null) {
            return;
        }
        String[] words = text.trim().split("\\s+");
        for (String word : words) {
            trie.insert(word, bookId);
        }
    }

    /** Word suggestions for the LAST word the user typed (like a search box). */
    public DynamicArray<String> autocomplete(String query, int limit) {
        String[] words = splitQuery(query);
        if (words.length == 0) {
            return new DynamicArray<>();
        }
        return trie.autocomplete(words[words.length - 1], limit);
    }

    /** Returns the books whose title/author words match every word typed as a prefix. */
    public DynamicArray<Book> search(String query) {
        DynamicArray<Book> result = new DynamicArray<>();
        String[] words = splitQuery(query);
        if (words.length == 0) {
            return result;
        }

        int n = books.size();
        int[] matchedWords = new int[n];      // how many query words each book matched
        int[] lastWordSeen = new int[n];      // stops a book from counting twice for the same word
        for (int i = 0; i < n; i++) {
            lastWordSeen[i] = -1;
        }

        for (int w = 0; w < words.length; w++) {
            DynamicArray<Integer> ids = trie.bookIdsFor(words[w]);
            for (int k = 0; k < ids.size(); k++) {
                int id = ids.get(k);
                if (id >= 0 && id < n && lastWordSeen[id] != w) {
                    lastWordSeen[id] = w;
                    matchedWords[id]++;
                }
            }
        }

        for (int id = 0; id < n; id++) {
            if (matchedWords[id] == words.length) {
                result.add(books.get(id));
            }
        }
        return result;
    }

    /** Splits the query into words and drops words that have no letters or digits (like "&"). */
    private String[] splitQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new String[0];
        }
        String[] raw = query.trim().split("\\s+");
        DynamicArray<String> kept = new DynamicArray<>();
        for (String word : raw) {
            if (!Trie.normalize(word).isEmpty()) {
                kept.add(word);
            }
        }
        String[] words = new String[kept.size()];
        for (int i = 0; i < words.length; i++) {
            words[i] = kept.get(i);
        }
        return words;
    }
}
