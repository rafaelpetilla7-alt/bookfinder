package com.bookfinder.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import org.junit.jupiter.api.Test;

public class SearchServiceTest {

    private SearchService service() {
        DynamicArray<Book> books = new DynamicArray<>();
        books.add(new Book(0, "0-261-10221-4", "The Hobbit", "J.R.R. Tolkien", 1937, 4.25, 10));
        books.add(new Book(1, "", "Harry Potter and the Chamber of Secrets", "J.K. Rowling", 1998, 4.37, 10));
        books.add(new Book(2, "", "Harry Potter and the Sorcerer's Stone", "J.K. Rowling", 1997, 4.44, 10));
        return new SearchService(books);
    }

    @Test
    void prefixFindsMatchingBooks() {
        DynamicArray<Book> r = service().search("harr");
        assertEquals(2, r.size());
    }

    @Test
    void allWordsMustMatch() {
        DynamicArray<Book> r = service().search("harry chamber");
        assertEquals(1, r.size());
        assertEquals(1, r.get(0).getId());
    }

    @Test
    void searchByAuthorWorks() {
        assertEquals(1, service().search("tolk").size());
    }

    @Test
    void noMatchAndEmptyQuery() {
        assertTrue(service().search("zzz").isEmpty());
        assertTrue(service().search("   ").isEmpty());
    }

    @Test
    void autocompleteUsesLastWord() {
        DynamicArray<String> s = service().autocomplete("harry po", 5);
        assertEquals(1, s.size());
        assertEquals("potter", s.get(0));
    }

    @Test
    void findByIdAndIsbn() {
        SearchService s = service();
        assertEquals("The Hobbit", s.findById(0).getTitle());
        assertEquals(null, s.findById(99));
        assertEquals(0, s.findByIsbn("0261102214").getId());      // hyphens are ignored
        assertEquals(0, s.findByIsbn("0-261-10221-4").getId());
        assertEquals(null, s.findByIsbn("9999999999"));
        assertEquals(null, s.findByIsbn(""));                      // blank ISBNs are not indexed
    }
}
