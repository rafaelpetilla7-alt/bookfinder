package com.bookfinder.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import com.bookfinder.model.ScoredBook;
import org.junit.jupiter.api.Test;

public class RecommendServiceTest {

    private static Book book(int id, String title, double rating, String... tags) {
        Book b = new Book(id, "", title, "Author", 2000, rating, 100);
        for (String t : tags) {
            b.addTag(t);
        }
        return b;
    }

    private RecommendService service() {
        DynamicArray<Book> books = new DynamicArray<>();
        books.add(book(0, "A", 4.0, "fantasy", "magic", "dragons"));          // target
        books.add(book(1, "B", 3.5, "fantasy", "magic", "dragons"));          // identical tags -> 1.0
        books.add(book(2, "C", 4.5, "fantasy", "magic", "romance"));          // 2 shared of 4 -> 0.5
        books.add(book(3, "D", 4.9, "fantasy", "mystery", "crime"));          // 1 shared of 5 -> 0.2
        books.add(book(4, "E", 5.0, "cooking", "non-fiction"));               // nothing in common
        books.add(book(5, "F", 2.0));                                         // no tags at all
        return new RecommendService(books);
    }

    @Test
    void similarBooksAreOrderedByJaccardScore() {
        DynamicArray<ScoredBook> r = service().similarTo(0, 10);
        assertEquals(3, r.size());                    // E and F share nothing, so they are not candidates
        assertEquals(1, r.get(0).getBook().getId());
        assertEquals(1.0, r.get(0).getScore(), 1e-9);
        assertEquals(2, r.get(1).getBook().getId());
        assertEquals(0.5, r.get(1).getScore(), 1e-9);
        assertEquals(3, r.get(2).getBook().getId());
        assertEquals(0.2, r.get(2).getScore(), 1e-9);
    }

    @Test
    void similarDoesNotReturnTheBookItself() {
        DynamicArray<ScoredBook> r = service().similarTo(0, 10);
        for (int i = 0; i < r.size(); i++) {
            assertTrue(r.get(i).getBook().getId() != 0);
        }
    }

    @Test
    void similarRespectsK() {
        assertEquals(2, service().similarTo(0, 2).size());
    }

    @Test
    void bookWithoutTagsOrBadIdGivesEmpty() {
        assertTrue(service().similarTo(5, 5).isEmpty());
        assertTrue(service().similarTo(99, 5).isEmpty());
        assertTrue(service().similarTo(-1, 5).isEmpty());
    }

    @Test
    void topByTagOrdersByRating() {
        DynamicArray<ScoredBook> r = service().topByTag("fantasy", 2);
        assertEquals(2, r.size());
        assertEquals(3, r.get(0).getBook().getId());   // rating 4.9
        assertEquals(2, r.get(1).getBook().getId());   // rating 4.5
    }

    @Test
    void topByTagIsCaseInsensitiveAndHandlesUnknownTag() {
        assertEquals(4, service().topByTag("FANTASY", 10).size());
        assertTrue(service().topByTag("does-not-exist", 5).isEmpty());
        assertEquals(4, service().bookCountForTag("Fantasy"));
    }

    @Test
    void topTagsAreOrderedByBookCount() {
        DynamicArray<RecommendService.TagCount> tags = service().topTags(2);
        assertEquals(2, tags.size());
        assertEquals("fantasy", tags.get(0).tag);
        assertEquals(4, tags.get(0).count);
        assertEquals("magic", tags.get(1).tag);
        assertEquals(3, tags.get(1).count);
    }
}
