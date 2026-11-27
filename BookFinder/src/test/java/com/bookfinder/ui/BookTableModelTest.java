package com.bookfinder.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import com.bookfinder.model.ScoredBook;
import org.junit.jupiter.api.Test;

public class BookTableModelTest {

    private DynamicArray<Book> books() {
        DynamicArray<Book> list = new DynamicArray<>();
        list.add(new Book(0, "", "Banana", "X", 2001, 3.5, 1));
        list.add(new Book(1, "", "apple", "Y", 1999, 4.5, 1));
        list.add(new Book(2, "", "Cherry", "Z", 0, 4.0, 1));
        return list;
    }

    @Test
    void showsRowsAndFormatsValues() {
        BookTableModel m = new BookTableModel();
        m.showBooks(books());
        assertEquals(3, m.getRowCount());
        assertEquals(5, m.getColumnCount());
        assertEquals("Banana", m.getValueAt(0, 1));
        assertEquals("2001", m.getValueAt(0, 3));
        assertEquals("n/a", m.getValueAt(2, 3));      // unknown year
        assertEquals("4.50", m.getValueAt(1, 4));
    }

    @Test
    void sortsByRatingYearAndTitle() {
        BookTableModel m = new BookTableModel();
        m.showBooks(books());
        m.sortBy("rating", false);
        assertEquals("apple", m.getValueAt(0, 1));
        m.sortBy("title", true);
        assertEquals("apple", m.getValueAt(0, 1));
        assertEquals("Cherry", m.getValueAt(2, 1));
        m.sortBy("year", true);
        assertEquals("Cherry", m.getValueAt(0, 1));   // year 0 sorts first
    }

    @Test
    void headerShowsSortArrow() {
        BookTableModel m = new BookTableModel();
        m.showBooks(books());
        assertEquals("Rating", m.getColumnName(4));
        m.sortBy("rating", true);
        assertTrue(m.getColumnName(4).startsWith("Rating") && m.getColumnName(4).length() > "Rating".length());
        assertEquals("Title", m.getColumnName(1));
        assertEquals("rating", m.getSortField());
        assertTrue(m.isAscending());
    }

    @Test
    void sortFieldsAreOnlyTitleYearRating() {
        BookTableModel m = new BookTableModel();
        assertEquals("title", m.sortFieldFor(1));
        assertEquals("year", m.sortFieldFor(3));
        assertEquals("rating", m.sortFieldFor(4));
        assertNull(m.sortFieldFor(0));
        assertNull(m.sortFieldFor(2));
    }

    @Test
    void scoreColumnStaysWithTheRightBookAfterSorting() {
        DynamicArray<Book> list = books();
        DynamicArray<ScoredBook> scored = new DynamicArray<>();
        scored.add(new ScoredBook(list.get(0), 0.25));   // Banana
        scored.add(new ScoredBook(list.get(1), 0.75));   // apple
        BookTableModel m = new BookTableModel();
        m.showScored(scored, "Similarity");

        assertEquals(6, m.getColumnCount());
        assertEquals("Similarity", m.getColumnName(5));
        m.sortBy("title", true);                          // apple, Banana
        assertEquals("apple", m.getValueAt(0, 1));
        assertEquals("0.75", m.getValueAt(0, 5));         // the score moved with its book
        assertEquals("Banana", m.getValueAt(1, 1));
        assertEquals("0.25", m.getValueAt(1, 5));
    }

    @Test
    void nullScoreLabelMeansNoScoreColumn() {
        DynamicArray<Book> list = books();
        DynamicArray<ScoredBook> scored = new DynamicArray<>();
        scored.add(new ScoredBook(list.get(0), 0.9));
        BookTableModel m = new BookTableModel();
        m.showScored(scored, null);
        assertEquals(5, m.getColumnCount());
        assertEquals(1, m.getRowCount());
    }

    @Test
    void getBookAtHandlesBadRows() {
        BookTableModel m = new BookTableModel();
        m.showBooks(books());
        assertEquals("Banana", m.getBookAt(0).getTitle());
        assertNull(m.getBookAt(-1));
        assertNull(m.getBookAt(99));
    }
}
