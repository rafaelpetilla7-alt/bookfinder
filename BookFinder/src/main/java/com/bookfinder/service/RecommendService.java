package com.bookfinder.service;

import com.bookfinder.algo.JaccardSimilarity;
import com.bookfinder.algo.TopKSelector;
import com.bookfinder.ds.DynamicArray;
import com.bookfinder.ds.HashTable;
import com.bookfinder.model.Book;
import com.bookfinder.model.ScoredBook;
import com.bookfinder.util.TagCleaner;
import java.util.Comparator;

/**
 * "Similar books" and "Top-N by tag".
 *
 * Inverted index: a HashTable that maps each tag to the list of books that have it.
 *     fantasy -> [3, 17, 42, ...]      dystopian -> [9, 17, ...]
 * Instead of comparing a book with all n books, we only look at the books that share
 * at least one tag with it (the candidates).
 *
 * Similar books to book X:
 *   1. For each tag of X, read its list from the index; collect the candidates (no duplicates).
 *   2. Score each candidate with Jaccard similarity of the tag sets.
 *   3. Keep the best K with TopKSelector (MinHeap).
 *
 * Requirement: books.get(i).getId() must equal i.
 *
 * Complexity (t = tags per book, P = average list length, C = candidates, n = books):
 *   build index   O(n * t) average
 *   similarTo     O(t * P + C * t^2 + C log k)   instead of O(n * t^2) for comparing everything
 *   topByTag      O(m log k)  m = books with that tag
 *   topTags       O(T log k)  T = number of different tags
 */
public class RecommendService {

    /** A tag with the number of books that have it. */
    public static class TagCount {
        public final String tag;
        public final int count;

        public TagCount(String tag, int count) {
            this.tag = tag;
            this.count = count;
        }
    }

    // "Better = greater" rules for TopKSelector.
    private static final Comparator<ScoredBook> SIMILARITY_ORDER = (a, b) -> {
        int c = Double.compare(a.getScore(), b.getScore());
        if (c != 0) {
            return c;
        }
        c = Double.compare(a.getBook().getAverageRating(), b.getBook().getAverageRating());
        if (c != 0) {
            return c;
        }
        return Integer.compare(b.getBook().getId(), a.getBook().getId()); // smaller id wins a tie
    };

    private static final Comparator<ScoredBook> RATING_ORDER = (a, b) -> {
        int c = Double.compare(a.getScore(), b.getScore());
        if (c != 0) {
            return c;
        }
        c = Integer.compare(a.getBook().getRatingsCount(), b.getBook().getRatingsCount());
        if (c != 0) {
            return c;
        }
        return Integer.compare(b.getBook().getId(), a.getBook().getId());
    };

    private static final Comparator<TagCount> TAG_COUNT_ORDER = (a, b) -> {
        int c = Integer.compare(a.count, b.count);
        if (c != 0) {
            return c;
        }
        return b.tag.compareTo(a.tag); // alphabetically earlier wins a tie
    };

    private final DynamicArray<Book> books;
    private final HashTable<String, DynamicArray<Integer>> tagIndex = new HashTable<>();

    public RecommendService(DynamicArray<Book> books) {
        this.books = books;
        for (int i = 0; i < books.size(); i++) {
            DynamicArray<String> tags = books.get(i).getTags();
            for (int t = 0; t < tags.size(); t++) {
                String tag = TagCleaner.normalize(tags.get(t));
                DynamicArray<Integer> list = tagIndex.get(tag);
                if (list == null) {
                    list = new DynamicArray<>();
                    tagIndex.put(tag, list);
                }
                list.add(i);
            }
        }
    }

    /** The K most similar books to the given book (best first). Empty if the book has no tags. */
    public DynamicArray<ScoredBook> similarTo(int bookId, int k) {
        if (bookId < 0 || bookId >= books.size() || k <= 0) {
            return new DynamicArray<>();
        }
        Book target = books.get(bookId);
        DynamicArray<String> targetTags = target.getTags();

        // 1. Candidates: every other book that shares at least one tag.
        boolean[] seen = new boolean[books.size()];
        DynamicArray<Integer> candidates = new DynamicArray<>();
        for (int t = 0; t < targetTags.size(); t++) {
            DynamicArray<Integer> list = tagIndex.get(TagCleaner.normalize(targetTags.get(t)));
            if (list == null) {
                continue;
            }
            for (int j = 0; j < list.size(); j++) {
                int id = list.get(j);
                if (id != bookId && !seen[id]) {
                    seen[id] = true;
                    candidates.add(id);
                }
            }
        }

        // 2. Score each candidate with Jaccard similarity.
        DynamicArray<ScoredBook> scored = new DynamicArray<>();
        for (int c = 0; c < candidates.size(); c++) {
            Book other = books.get(candidates.get(c));
            scored.add(new ScoredBook(other, JaccardSimilarity.score(targetTags, other.getTags())));
        }

        // 3. Keep the best K using the MinHeap.
        return TopKSelector.selectTopK(scored, k, SIMILARITY_ORDER);
    }

    /** The N highest-rated books that have the tag (best first). */
    public DynamicArray<ScoredBook> topByTag(String tag, int n) {
        DynamicArray<Integer> list = tagIndex.get(TagCleaner.normalize(tag));
        if (list == null || n <= 0) {
            return new DynamicArray<>();
        }
        DynamicArray<ScoredBook> scored = new DynamicArray<>();
        for (int i = 0; i < list.size(); i++) {
            Book book = books.get(list.get(i));
            scored.add(new ScoredBook(book, book.getAverageRating()));
        }
        return TopKSelector.selectTopK(scored, n, RATING_ORDER);
    }

    /** Number of books that have the tag. O(1) average. */
    public int bookCountForTag(String tag) {
        DynamicArray<Integer> list = tagIndex.get(TagCleaner.normalize(tag));
        return list == null ? 0 : list.size();
    }

    /** The most common tags (most books first). Helps users discover valid tags. */
    public DynamicArray<TagCount> topTags(int limit) {
        DynamicArray<String> keys = tagIndex.keys();
        DynamicArray<TagCount> all = new DynamicArray<>();
        for (int i = 0; i < keys.size(); i++) {
            all.add(new TagCount(keys.get(i), tagIndex.get(keys.get(i)).size()));
        }
        return TopKSelector.selectTopK(all, limit, TAG_COUNT_ORDER);
    }
}
