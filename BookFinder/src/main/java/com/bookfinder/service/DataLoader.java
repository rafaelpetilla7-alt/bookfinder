package com.bookfinder.service;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.ds.HashTable;
import com.bookfinder.model.Book;
import com.bookfinder.util.TagCleaner;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Reads the Goodbooks-10k CSV files and builds the list of Book objects.
 * (java.io is allowed here: file reading is not a core data structure or algorithm.)
 *
 * Files expected in the data folder (columns are found by their header name):
 *   books.csv      goodreads_book_id, title, authors, average_rating   (required)
 *                  isbn, original_publication_year, ratings_count      (optional)
 *   tags.csv       tag_id, tag_name
 *   book_tags.csv  goodreads_book_id, tag_id, count
 *
 * Steps:
 *   1. Read books.csv; remember "Goodreads id -> position in our array" in a HashTable.
 *   2. Read tags.csv; keep only USEFUL tags (TagCleaner) in a HashTable: tag_id -> tag name.
 *   3. Read book_tags.csv (about 1,000,000 rows); for each row, two O(1) hash lookups decide
 *      whether to offer the tag to the book (each book keeps its 15 most popular useful tags).
 *
 * Complexity: O(B + T + R) time (B books, T tags, R book-tag rows), O(B + T) space.
 *
 * Limitation: our CSV parser handles quoted fields and commas inside quotes,
 * but not a quoted field that continues on the next line.
 */
public class DataLoader {

    /** Each book keeps at most this many tags (the most popular useful ones). */
    public static final int MAX_TAGS_PER_BOOK = 15;

    private int skippedRows = 0;
    private int tagRowsUsed = 0;

    /** Loads books.csv, tags.csv, and book_tags.csv from the folder. */
    public DynamicArray<Book> load(String folder) throws IOException {
        skippedRows = 0;
        tagRowsUsed = 0;

        File booksFile = requireFile(folder, "books.csv");
        File tagsFile = requireFile(folder, "tags.csv");
        File bookTagsFile = requireFile(folder, "book_tags.csv");

        HashTable<Integer, Integer> goodreadsToIndex = new HashTable<>();
        DynamicArray<Book> books = loadBooks(booksFile, goodreadsToIndex);
        HashTable<Integer, String> usefulTags = loadUsefulTags(tagsFile);
        loadBookTags(bookTagsFile, books, goodreadsToIndex, usefulTags);
        return books;
    }

    /** Rows that were skipped because they were incomplete or invalid. */
    public int getSkippedRows() {
        return skippedRows;
    }

    /** How many book-tag rows ended up (offered) on a book. */
    public int getTagRowsUsed() {
        return tagRowsUsed;
    }

    // ------------------------------------------------------------------

    private DynamicArray<Book> loadBooks(File file, HashTable<Integer, Integer> goodreadsToIndex)
            throws IOException {
        DynamicArray<Book> books = new DynamicArray<>();
        try (BufferedReader reader = openReader(file)) {
            String[] header = parseCsvLine(stripBom(reader.readLine()));
            int colGoodreads = requireColumn(header, "goodreads_book_id", file);
            int colTitle = requireColumn(header, "title", file);
            int colAuthors = requireColumn(header, "authors", file);
            int colRating = requireColumn(header, "average_rating", file);
            int colIsbn = indexOfColumn(header, "isbn");
            int colYear = indexOfColumn(header, "original_publication_year");
            int colCount = indexOfColumn(header, "ratings_count");

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] f = parseCsvLine(line);
                int needed = Math.max(Math.max(colGoodreads, colTitle), Math.max(colAuthors, colRating));
                if (f.length <= needed || f[colTitle].trim().isEmpty()) {
                    skippedRows++;
                    continue;
                }
                int id = books.size(); // our id = position in the array
                String isbn = colIsbn >= 0 && colIsbn < f.length ? f[colIsbn].trim() : "";
                int year = colYear >= 0 && colYear < f.length ? parseInt(f[colYear], 0) : 0;
                int count = colCount >= 0 && colCount < f.length ? parseInt(f[colCount], 0) : 0;
                double rating = parseDouble(f[colRating], 0.0);

                books.add(new Book(id, isbn, f[colTitle].trim(), f[colAuthors].trim(), year, rating, count));
                goodreadsToIndex.put(parseInt(f[colGoodreads], -1), id);
            }
        }
        return books;
    }

    private HashTable<Integer, String> loadUsefulTags(File file) throws IOException {
        HashTable<Integer, String> useful = new HashTable<>();
        try (BufferedReader reader = openReader(file)) {
            String[] header = parseCsvLine(stripBom(reader.readLine()));
            int colId = requireColumn(header, "tag_id", file);
            int colName = requireColumn(header, "tag_name", file);

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] f = parseCsvLine(line);
                if (f.length <= Math.max(colId, colName)) {
                    skippedRows++;
                    continue;
                }
                if (TagCleaner.isUsefulTag(f[colName])) {
                    useful.put(parseInt(f[colId], -1), TagCleaner.normalize(f[colName]));
                }
            }
        }
        return useful;
    }

    private void loadBookTags(File file, DynamicArray<Book> books,
                              HashTable<Integer, Integer> goodreadsToIndex,
                              HashTable<Integer, String> usefulTags) throws IOException {
        try (BufferedReader reader = openReader(file)) {
            String[] header = parseCsvLine(stripBom(reader.readLine()));
            int colBook = requireColumn(header, "goodreads_book_id", file);
            int colTag = requireColumn(header, "tag_id", file);
            int colCount = requireColumn(header, "count", file);

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] f = parseCsvLine(line);
                if (f.length <= Math.max(colBook, Math.max(colTag, colCount))) {
                    skippedRows++;
                    continue;
                }
                Integer bookIndex = goodreadsToIndex.get(parseInt(f[colBook], -1));
                String tagName = usefulTags.get(parseInt(f[colTag], -1));
                if (bookIndex != null && tagName != null) {  // two O(1) hash lookups
                    books.get(bookIndex).offerTag(tagName, parseInt(f[colCount], 0), MAX_TAGS_PER_BOOK);
                    tagRowsUsed++;
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    /**
     * Splits one CSV line into fields. Handles "quoted, fields" and doubled quotes ("") inside them.
     * Example: a,"b,c",d  ->  [a] [b,c] [d]. O(length of the line).
     */
    static String[] parseCsvLine(String line) {
        DynamicArray<String> fields = new DynamicArray<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"'); // "" means one literal quote
                        i++;
                    } else {
                        inQuotes = false;    // closing quote
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString()); // end of a field
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());

        String[] result = new String[fields.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = fields.get(i);
        }
        return result;
    }

    private static File requireFile(String folder, String name) throws IOException {
        File file = new File(folder, name);
        if (!file.isFile()) {
            throw new IOException("Missing file: " + file.getPath());
        }
        return file;
    }

    private static BufferedReader openReader(File file) throws IOException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
    }

    private static String stripBom(String headerLine) throws IOException {
        if (headerLine == null) {
            throw new IOException("The file is empty");
        }
        return headerLine.startsWith("\uFEFF") ? headerLine.substring(1) : headerLine;
    }

    private static int indexOfColumn(String[] header, String name) {
        for (int i = 0; i < header.length; i++) {
            if (header[i].trim().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static int requireColumn(String[] header, String name, File file) throws IOException {
        int index = indexOfColumn(header, name);
        if (index < 0) {
            throw new IOException("Column '" + name + "' not found in " + file.getName());
        }
        return index;
    }

    /** Accepts "2008", "2008.0", or blank (returns the default). */
    private static int parseInt(String text, int fallback) {
        try {
            return (int) Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double parseDouble(String text, double fallback) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
