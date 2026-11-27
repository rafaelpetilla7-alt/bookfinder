package com.bookfinder.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import com.bookfinder.service.RecommendService;
import com.bookfinder.service.SearchService;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

public class CLIMenuTest {

    private String run(String input) {
        DynamicArray<Book> books = new DynamicArray<>();
        Book a = new Book(0, "1111111111", "Harry Potter and the Chamber of Secrets", "J.K. Rowling", 1998, 4.37, 10);
        Book b = new Book(1, "2222222222", "Harry Potter and the Sorcerer's Stone", "J.K. Rowling", 1997, 4.44, 10);
        Book c = new Book(2, "3333333333", "The Hobbit", "J.R.R. Tolkien", 1937, 4.25, 10);
        a.addTag("fantasy"); a.addTag("magic");
        b.addTag("fantasy"); b.addTag("magic");
        c.addTag("fantasy"); c.addTag("adventure");
        books.add(a); books.add(b); books.add(c);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new CLIMenu(new SearchService(books), new RecommendService(books),
                new Scanner(input), new PrintStream(bytes)).run();
        return bytes.toString();
    }

    @Test
    void searchShowsMatchingBooks() {
        String out = run("1\nharry\n5\n");
        assertTrue(out.contains("Found 2 book(s)"));
        assertTrue(out.contains("Chamber of Secrets"));
        assertTrue(out.contains("Goodbye!"));
    }

    @Test
    void similarBooksByIdShowsRelatedBooks() {
        String out = run("2\n0\n5\n");
        assertTrue(out.contains("Books similar to"));
        assertTrue(out.contains("Sorcerer's Stone"));
    }

    @Test
    void similarBooksByIsbn() {
        String out = run("2\n3333333333\n5\n");
        assertTrue(out.contains("Books similar to: [2] The Hobbit"));
    }

    @Test
    void topByTagAndSort() {
        String out = run("3\nfantasy\n2\n4\n3\n1\n5\n");
        assertTrue(out.contains("Top 2 books for 'fantasy'"));
        assertTrue(out.contains("Sorcerer's Stone"));
    }

    @Test
    void sortWithoutResultsGivesHint() {
        assertTrue(run("4\n5\n").contains("no results to sort"));
    }

    @Test
    void invalidChoiceAndUnknownBookAreHandled() {
        String out = run("9\n2\n999\n5\n");
        assertTrue(out.contains("Please enter a number from 1 to 5."));
        assertTrue(out.contains("Book not found"));
    }

    @Test
    void recentSearchesAreRemembered() {
        String out = run("1\nharry\n1\nhobbit\n1\n\n5\n");
        assertTrue(out.contains("Recent searches: hobbit | harry"));
    }

    @Test
    void endOfInputDoesNotCrash() {
        assertFalse(run("").contains("Exception"));
    }
}
