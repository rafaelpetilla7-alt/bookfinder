package com.bookfinder.demo;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import com.bookfinder.service.SearchService;
import com.bookfinder.service.SortService;
import java.util.Scanner;

/**
 * Small console demo for the midterm checkpoint: Trie autocomplete + Merge Sort.
 * It uses a short hard-coded list of SAMPLE books (ratings are made-up sample values,
 * not real data). The real system will load Goodbooks-10k through DataLoader.
 */
public class MidtermDemo {

    public static void run() {
        DynamicArray<Book> books = buildSampleBooks();
        SearchService search = new SearchService(books); // builds the Trie
        Scanner in = new Scanner(System.in);

        System.out.println("=== BookFinder midterm demo (" + books.size() + " sample books) ===");
        while (true) {
            System.out.print("\nSearch (type a prefix, blank to quit): ");
            if (!in.hasNextLine()) {
                break;
            }
            String query = in.nextLine().trim();
            if (query.isEmpty()) {
                break;
            }

            DynamicArray<String> suggestions = search.autocomplete(query, 8);
            System.out.print("Suggestions: ");
            if (suggestions.isEmpty()) {
                System.out.println("(none)");
            } else {
                for (int i = 0; i < suggestions.size(); i++) {
                    System.out.print(suggestions.get(i) + (i < suggestions.size() - 1 ? ", " : ""));
                }
                System.out.println();
            }

            DynamicArray<Book> matches = search.search(query);
            if (matches.isEmpty()) {
                System.out.println("No books found.");
                continue;
            }
            System.out.println("Found " + matches.size() + " book(s).");

            System.out.print("Sort by: 1) rating  2) year  3) title  (Enter = no sort): ");
            String choice = in.hasNextLine() ? in.nextLine().trim() : "";
            if (choice.equals("1")) {
                SortService.sortByRating(matches, false); // highest first
            } else if (choice.equals("2")) {
                SortService.sortByYear(matches, true);    // oldest first
            } else if (choice.equals("3")) {
                SortService.sortByTitle(matches, true);   // A to Z
            }
            for (int i = 0; i < matches.size(); i++) {
                System.out.println("  " + matches.get(i));
            }
        }
        System.out.println("Goodbye!");
    }

    private static DynamicArray<Book> buildSampleBooks() {
        DynamicArray<Book> b = new DynamicArray<>();
        add(b, "The Hunger Games", "Suzanne Collins", 2008, 4.33, 100);
        add(b, "Harry Potter and the Sorcerer's Stone", "J.K. Rowling", 1997, 4.44, 200);
        add(b, "Harry Potter and the Chamber of Secrets", "J.K. Rowling", 1998, 4.37, 180);
        add(b, "To Kill a Mockingbird", "Harper Lee", 1960, 4.27, 150);
        add(b, "Pride and Prejudice", "Jane Austen", 1813, 4.24, 120);
        add(b, "The Great Gatsby", "F. Scott Fitzgerald", 1925, 3.89, 130);
        add(b, "The Hobbit", "J.R.R. Tolkien", 1937, 4.25, 140);
        add(b, "Animal Farm", "George Orwell", 1945, 3.97, 110);
        add(b, "1984", "George Orwell", 1949, 4.14, 160);
        add(b, "The Catcher in the Rye", "J.D. Salinger", 1951, 3.81, 90);
        add(b, "The Giver", "Lois Lowry", 1993, 4.12, 95);
        add(b, "Hamlet", "William Shakespeare", 1603, 4.00, 85);
        return b;
    }

    private static void add(DynamicArray<Book> list, String title, String authors,
                            int year, double rating, int ratingsCount) {
        list.add(new Book(list.size(), "", title, authors, year, rating, ratingsCount));
    }
}
