package com.bookfinder.model;

/** A book together with a score (similarity for "similar books", or rating for Top-N by tag). */
public class ScoredBook {

    private final Book book;
    private final double score;

    public ScoredBook(Book book, double score) {
        this.book = book;
        this.score = score;
    }

    public Book getBook() {
        return book;
    }

    public double getScore() {
        return score;
    }

    @Override
    public String toString() {
        return String.format("%.2f  %s", score, book);
    }
}
