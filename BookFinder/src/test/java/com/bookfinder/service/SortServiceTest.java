package com.bookfinder.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import org.junit.jupiter.api.Test;

public class SortServiceTest {

    private DynamicArray<Book> books() {
        DynamicArray<Book> list = new DynamicArray<>();
        list.add(new Book(0, "", "Banana", "X", 2001, 3.5, 1));
        list.add(new Book(1, "", "apple", "X", 1999, 4.5, 1));
        list.add(new Book(2, "", "Cherry", "X", 2010, 4.0, 1));
        return list;
    }

    @Test
    void sortsByRatingBothWays() {
        DynamicArray<Book> list = books();
        SortService.sortByRating(list, true);
        assertEquals(0, list.get(0).getId());
        SortService.sortByRating(list, false);
        assertEquals(1, list.get(0).getId());
    }

    @Test
    void sortsByYearBothWays() {
        DynamicArray<Book> list = books();
        SortService.sortByYear(list, true);
        assertEquals(1, list.get(0).getId());
        SortService.sortByYear(list, false);
        assertEquals(2, list.get(0).getId());
    }

    @Test
    void sortsByTitleIgnoringCase() {
        DynamicArray<Book> list = books();
        SortService.sortByTitle(list, true);
        assertEquals("apple", list.get(0).getTitle());
        assertEquals("Cherry", list.get(2).getTitle());
    }
}
