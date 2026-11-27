package com.bookfinder.model;

import com.bookfinder.ds.DynamicArray;

/**
 * One book record. The id is the book's position in the main books array
 * (id 0 is the first book), so books.get(id) is an O(1) lookup.
 */
public class Book {

    private final int id;
    private final String isbn;
    private final String title;
    private final String authors;
    private final int publicationYear;
    private final double averageRating;
    private final int ratingsCount;
    private final DynamicArray<String> tags = new DynamicArray<>();
    private final DynamicArray<Integer> tagCounts = new DynamicArray<>(); // how many users used each tag

    public Book(int id, String isbn, String title, String authors,
                int publicationYear, double averageRating, int ratingsCount) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.authors = authors;
        this.publicationYear = publicationYear;
        this.averageRating = averageRating;
        this.ratingsCount = ratingsCount;
    }

    /** Adds a tag with no count (used in tests and demos). */
    public void addTag(String tag) {
        tags.add(tag);
        tagCounts.add(0);
    }

    /**
     * Offers a tag with its popularity count. The book keeps at most maxTags tags:
     * when full, the new tag replaces the least popular one, but only if it is more popular.
     * O(maxTags) per call.
     */
    public void offerTag(String tag, int count, int maxTags) {
        if (tags.size() < maxTags) {
            tags.add(tag);
            tagCounts.add(count);
            return;
        }
        int weakest = 0; // find the least popular kept tag
        for (int i = 1; i < tagCounts.size(); i++) {
            if (tagCounts.get(i) < tagCounts.get(weakest)) {
                weakest = i;
            }
        }
        if (count > tagCounts.get(weakest)) {
            tags.set(weakest, tag);
            tagCounts.set(weakest, count);
        }
    }

    public int getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthors() { return authors; }
    public int getPublicationYear() { return publicationYear; }
    public double getAverageRating() { return averageRating; }
    public int getRatingsCount() { return ratingsCount; }
    public DynamicArray<String> getTags() { return tags; }

    @Override
    public String toString() {
        return String.format("[%d] %s by %s (%d) - rating %.2f", id, title, authors, publicationYear, averageRating);
    }
}
