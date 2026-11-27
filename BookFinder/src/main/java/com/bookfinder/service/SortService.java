package com.bookfinder.service;

import com.bookfinder.algo.MergeSort;
import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import java.util.Comparator;

/**
 * Sorts lists of books by rating, year, or title using our own MergeSort.
 * Each method sorts the given list in place. O(n log n) time, O(n) space.
 */
public class SortService {

    private SortService() {
    }

    public static void sortByRating(DynamicArray<Book> books, boolean ascending) {
        Comparator<Book> byRating = (a, b) -> Double.compare(a.getAverageRating(), b.getAverageRating());
        MergeSort.sort(books, ascending ? byRating : byRating.reversed());
    }

    public static void sortByYear(DynamicArray<Book> books, boolean ascending) {
        Comparator<Book> byYear = (a, b) -> Integer.compare(a.getPublicationYear(), b.getPublicationYear());
        MergeSort.sort(books, ascending ? byYear : byYear.reversed());
    }

    public static void sortByTitle(DynamicArray<Book> books, boolean ascending) {
        Comparator<Book> byTitle = (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle());
        MergeSort.sort(books, ascending ? byTitle : byTitle.reversed());
    }
}
