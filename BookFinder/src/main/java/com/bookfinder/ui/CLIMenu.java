package com.bookfinder.ui;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.ds.SinglyLinkedList;
import com.bookfinder.model.Book;
import com.bookfinder.model.ScoredBook;
import com.bookfinder.service.RecommendService;
import com.bookfinder.service.SearchService;
import com.bookfinder.service.SortService;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Menu-driven command-line interface (the frontend).
 *
 *   1 Search by title/author     2 Find similar books     3 Top-N by tag
 *   4 Sort the last results      5 Exit
 *
 * The CLI only reads input and prints. All the real work is done by the services.
 * Recent searches are kept in our SinglyLinkedList (newest first, at most 5).
 * Input and output are passed in, so the menu can be tested with fake input.
 */
public class CLIMenu {

    private static final int DISPLAY_LIMIT = 20;
    private static final int MAX_RECENT = 5;

    private final SearchService search;
    private final RecommendService recommend;
    private final Scanner in;
    private final PrintStream out;

    private final SinglyLinkedList<String> recentSearches = new SinglyLinkedList<>();
    private DynamicArray<Book> lastResults = new DynamicArray<>();

    public CLIMenu(SearchService search, RecommendService recommend, Scanner in, PrintStream out) {
        this.search = search;
        this.recommend = recommend;
        this.in = in;
        this.out = out;
    }

    /** Runs the menu loop until the user chooses Exit (or the input ends). */
    public void run() {
        out.println("=== BookFinder ===");
        while (true) {
            printMenu();
            String choice = readLine("Choose an option (1-5): ");
            if (choice == null) {
                return; // input ended
            }
            switch (choice.trim()) {
                case "1": doSearch(); break;
                case "2": doSimilar(); break;
                case "3": doTopByTag(); break;
                case "4": doSort(); break;
                case "5": out.println("Goodbye!"); return;
                default: out.println("Please enter a number from 1 to 5.");
            }
        }
    }

    private void printMenu() {
        out.println();
        out.println("1. Search by title or author");
        out.println("2. Find similar books");
        out.println("3. Top books by tag");
        out.println("4. Sort the last results");
        out.println("5. Exit");
    }

    // ------------------------------------------------------------------
    // 1. Search
    // ------------------------------------------------------------------

    private void doSearch() {
        if (!recentSearches.isEmpty()) {
            StringBuilder sb = new StringBuilder("Recent searches: ");
            for (int i = 0; i < recentSearches.size(); i++) {
                sb.append(recentSearches.get(i));
                if (i < recentSearches.size() - 1) {
                    sb.append(" | ");
                }
            }
            out.println(sb);
        }
        String query = readLine("Search (type the start of a title or author): ");
        if (query == null || query.trim().isEmpty()) {
            return;
        }
        query = query.trim();
        rememberSearch(query);

        DynamicArray<String> suggestions = search.autocomplete(query, 8);
        if (!suggestions.isEmpty()) {
            StringBuilder sb = new StringBuilder("Suggestions: ");
            for (int i = 0; i < suggestions.size(); i++) {
                sb.append(suggestions.get(i));
                if (i < suggestions.size() - 1) {
                    sb.append(", ");
                }
            }
            out.println(sb);
        }

        lastResults = search.search(query);
        if (lastResults.isEmpty()) {
            out.println("No books found.");
        } else {
            out.println("Found " + lastResults.size() + " book(s):");
            printBooks(lastResults);
        }
    }

    private void rememberSearch(String query) {
        recentSearches.remove(query);      // no duplicates: move it to the front
        recentSearches.addFirst(query);
        if (recentSearches.size() > MAX_RECENT) {
            recentSearches.removeLast();
        }
    }

    // ------------------------------------------------------------------
    // 2. Similar books
    // ------------------------------------------------------------------

    private void doSimilar() {
        String input = readLine("Enter a book ID (from the results) or an ISBN: ");
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        Book book = resolveBook(input.trim());
        if (book == null) {
            out.println("Book not found. Tip: use option 1 first to see the book IDs.");
            return;
        }
        out.println("Books similar to: " + book);
        DynamicArray<ScoredBook> similar = recommend.similarTo(book.getId(), 10);
        if (similar.isEmpty()) {
            out.println("No similar books found (this book has no usable tags).");
            return;
        }
        printScored(similar, "similarity");
        lastResults = toBooks(similar);
    }

    /** Short numbers are book ids; anything longer is treated as an ISBN. */
    private Book resolveBook(String input) {
        boolean allDigits = true;
        for (int i = 0; i < input.length(); i++) {
            if (!Character.isDigit(input.charAt(i))) {
                allDigits = false;
                break;
            }
        }
        if (allDigits && input.length() <= 7) {
            return search.findById(Integer.parseInt(input));
        }
        return search.findByIsbn(input);
    }

    // ------------------------------------------------------------------
    // 3. Top-N by tag
    // ------------------------------------------------------------------

    private void doTopByTag() {
        String tag = readLine("Tag (for example fantasy; type ? to see popular tags): ");
        if (tag == null || tag.trim().isEmpty()) {
            return;
        }
        if (tag.trim().equals("?")) {
            DynamicArray<RecommendService.TagCount> popular = recommend.topTags(20);
            out.println("Popular tags:");
            for (int i = 0; i < popular.size(); i++) {
                out.println("  " + popular.get(i).tag + " (" + popular.get(i).count + " books)");
            }
            tag = readLine("Tag: ");
            if (tag == null || tag.trim().isEmpty()) {
                return;
            }
        }
        int n = 10;
        String countText = readLine("How many books? (Enter = 10): ");
        if (countText != null && !countText.trim().isEmpty()) {
            try {
                n = Integer.parseInt(countText.trim());
            } catch (NumberFormatException e) {
                out.println("Not a number, using 10.");
            }
        }
        DynamicArray<ScoredBook> top = recommend.topByTag(tag.trim(), n);
        if (top.isEmpty()) {
            out.println("No books found for the tag '" + tag.trim() + "'. Type ? at the tag prompt to see valid tags.");
            return;
        }
        out.println("Top " + top.size() + " books for '" + tag.trim() + "':");
        printScored(top, "rating");
        lastResults = toBooks(top);
    }

    // ------------------------------------------------------------------
    // 4. Sort
    // ------------------------------------------------------------------

    private void doSort() {
        if (lastResults.isEmpty()) {
            out.println("There are no results to sort yet. Use option 1, 2, or 3 first.");
            return;
        }
        String field = readLine("Sort by 1) rating  2) year  3) title: ");
        if (field == null) {
            return;
        }
        String order = readLine("Order 1) ascending  2) descending: ");
        if (order == null) {
            return;
        }
        boolean ascending = !order.trim().equals("2");

        switch (field.trim()) {
            case "1": SortService.sortByRating(lastResults, ascending); break;
            case "2": SortService.sortByYear(lastResults, ascending); break;
            case "3": SortService.sortByTitle(lastResults, ascending); break;
            default:
                out.println("Please choose 1, 2, or 3.");
                return;
        }
        printBooks(lastResults);
    }

    // ------------------------------------------------------------------
    // Output helpers
    // ------------------------------------------------------------------

    private void printBooks(DynamicArray<Book> list) {
        out.println(String.format("%6s  %-44s %-24s %5s  %s", "ID", "Title", "Author(s)", "Year", "Rating"));
        int shown = Math.min(list.size(), DISPLAY_LIMIT);
        for (int i = 0; i < shown; i++) {
            Book b = list.get(i);
            out.println(String.format("%6d  %-44s %-24s %5s  %.2f", b.getId(), cut(b.getTitle(), 44),
                    cut(b.getAuthors(), 24), year(b), b.getAverageRating()));
        }
        if (list.size() > shown) {
            out.println("... and " + (list.size() - shown) + " more (use option 4 to sort).");
        }
    }

    private void printScored(DynamicArray<ScoredBook> list, String scoreName) {
        out.println(String.format("%6s  %-44s %-24s %5s  %s", "ID", "Title", "Author(s)", "Year", scoreName));
        for (int i = 0; i < list.size(); i++) {
            ScoredBook s = list.get(i);
            Book b = s.getBook();
            out.println(String.format("%6d  %-44s %-24s %5s  %.2f", b.getId(), cut(b.getTitle(), 44),
                    cut(b.getAuthors(), 24), year(b), s.getScore()));
        }
    }

    private DynamicArray<Book> toBooks(DynamicArray<ScoredBook> scored) {
        DynamicArray<Book> books = new DynamicArray<>();
        for (int i = 0; i < scored.size(); i++) {
            books.add(scored.get(i).getBook());
        }
        return books;
    }

    private static String year(Book b) {
        return b.getPublicationYear() == 0 ? "n/a" : String.valueOf(b.getPublicationYear());
    }

    private static String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private String readLine(String prompt) {
        out.print(prompt);
        if (!in.hasNextLine()) {
            return null;
        }
        return in.nextLine();
    }
}
