package com.bookfinder.ui;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.ds.HashTable;
import com.bookfinder.model.Book;
import com.bookfinder.model.ScoredBook;
import com.bookfinder.service.SortService;
import javax.swing.table.AbstractTableModel;

/**
 * The data behind the results table in the GUI.
 *
 * It holds the books in our own DynamicArray and sorts them with SortService (our Merge Sort).
 * We do NOT use JTable's built-in row sorter, so the sorting you see is our algorithm.
 *
 * After "Find similar books" the table gets an extra score column (similarity).
 * The scores are kept in our HashTable (book id -> score), so sorting the books
 * does not mix up the scores.
 *
 * This class has no windows or buttons, so it can be tested without a screen.
 */
@SuppressWarnings("serial")
public class BookTableModel extends AbstractTableModel {

    private static final String[] BASE_COLUMNS = {"ID", "Title", "Author(s)", "Year", "Rating"};
    private static final String UP = " \u25B2";    // small triangle pointing up (ascending)
    private static final String DOWN = " \u25BC";  // small triangle pointing down (descending)

    private DynamicArray<Book> books = new DynamicArray<>();
    private HashTable<Integer, Double> scores = null;  // null = no score column
    private String scoreLabel = null;
    private String sortField = null;                   // "title", "year", "rating", or null
    private boolean ascending = true;

    /** Shows a plain list of books (search results). */
    public void showBooks(DynamicArray<Book> list) {
        books = list;
        scores = null;
        scoreLabel = null;
        sortField = null;
        ascending = true;
        fireTableStructureChanged();
    }

    /**
     * Shows scored books. If scoreLabel is not null, a score column with that name is added
     * (for example "Similarity"). If it is null, only the books are shown.
     */
    public void showScored(DynamicArray<ScoredBook> scored, String scoreLabel) {
        DynamicArray<Book> list = new DynamicArray<>();
        HashTable<Integer, Double> table = new HashTable<>();
        for (int i = 0; i < scored.size(); i++) {
            ScoredBook s = scored.get(i);
            list.add(s.getBook());
            table.put(s.getBook().getId(), s.getScore());
        }
        books = list;
        this.scores = scoreLabel == null ? null : table;
        this.scoreLabel = scoreLabel;
        sortField = null;
        ascending = true;
        fireTableStructureChanged();
    }

    /** Sorts the shown books by "title", "year", or "rating" using our Merge Sort. */
    public void sortBy(String field, boolean ascending) {
        if (field.equals("title")) {
            SortService.sortByTitle(books, ascending);
        } else if (field.equals("year")) {
            SortService.sortByYear(books, ascending);
        } else if (field.equals("rating")) {
            SortService.sortByRating(books, ascending);
        } else {
            return; // unknown field: do nothing
        }
        sortField = field;
        this.ascending = ascending;
        fireTableDataChanged();
    }

    public String getSortField() {
        return sortField;
    }

    public boolean isAscending() {
        return ascending;
    }

    /** Which sort a column click means: Title, Year, Rating. Other columns return null. */
    public String sortFieldFor(int column) {
        switch (column) {
            case 1: return "title";
            case 3: return "year";
            case 4: return "rating";
            default: return null;
        }
    }

    /** The book shown in the row, or null if the row does not exist. */
    public Book getBookAt(int row) {
        if (row < 0 || row >= books.size()) {
            return null;
        }
        return books.get(row);
    }

    @Override
    public int getRowCount() {
        return books.size();
    }

    @Override
    public int getColumnCount() {
        return scores == null ? BASE_COLUMNS.length : BASE_COLUMNS.length + 1;
    }

    @Override
    public String getColumnName(int column) {
        String name = column < BASE_COLUMNS.length ? BASE_COLUMNS[column] : scoreLabel;
        String field = sortFieldFor(column);
        if (field != null && field.equals(sortField)) {
            name += ascending ? UP : DOWN;
        }
        return name;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Book b = books.get(row);
        switch (column) {
            case 0: return b.getId();
            case 1: return b.getTitle();
            case 2: return b.getAuthors();
            case 3: return b.getPublicationYear() == 0 ? "n/a" : String.valueOf(b.getPublicationYear());
            case 4: return String.format("%.2f", b.getAverageRating());
            default:
                Double score = scores == null ? null : scores.get(b.getId());
                return score == null ? "" : String.format("%.2f", score);
        }
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
