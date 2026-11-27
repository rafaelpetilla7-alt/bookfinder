package com.bookfinder.benchmark;

import com.bookfinder.algo.MergeSort;
import com.bookfinder.algo.TopKSelector;
import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import com.bookfinder.service.SearchService;
import java.util.Comparator;
import java.util.Random;

/**
 * Empirical validation of the complexity claims: our structures vs the simple "naive" way,
 * on 1,000 / 5,000 / 10,000 generated books.
 *
 *   1. Trie prefix search      vs  linear scan of every title/author
 *   2. Hash table ISBN lookup  vs  linear scan
 *   3. Merge Sort              vs  insertion sort (O(n^2))
 *   4. Top-10 with MinHeap     vs  sorting everything then taking 10
 *
 * Run this class on its own (NetBeans: right-click the file > Run File).
 * Copy the printed table into docs/COMPLEXITY_ANALYSIS.md.
 * Times depend on the computer, so always say which computer you used.
 */
public class BenchmarkRunner {

    private static final int[] SIZES = {1000, 5000, 10000};
    private static final int PREFIX_QUERIES = 200;
    private static final int ISBN_QUERIES = 1000;
    private static final int REPEATS = 5;
    private static final String[] SYLLABLES = {
        "ka", "lo", "mi", "ra", "ten", "sol", "vi", "dor", "an", "bel", "cor", "fen", "gri", "hal",
        "jun", "lum", "mar", "nor", "ost", "pel", "qui", "rin", "sta", "tor", "ul", "ven", "wyn", "zed"
    };

    private static volatile long sink; // stops the JVM from removing work whose result is unused

    public static void main(String[] args) {
        System.out.println("BookFinder benchmark (average of " + REPEATS + " runs, times in milliseconds)");
        System.out.println("Warming up the JVM first, so the first size is not unfairly slow ...");
        measureAll();                        // warm-up pass: results are thrown away
        double[][] rows = measureAll();      // the real measurement

        System.out.println();
        System.out.printf("%-48s %10s %10s %10s%n", "Experiment", "1,000", "5,000", "10,000");
        printRow("Trie search (" + PREFIX_QUERIES + " queries)", rows[0]);
        printRow("Linear scan (" + PREFIX_QUERIES + " queries)", rows[1]);
        printRow("Hash table ISBN (" + ISBN_QUERIES + " lookups)", rows[2]);
        printRow("Linear scan ISBN (" + ISBN_QUERIES + " lookups)", rows[3]);
        printRow("Merge Sort by rating", rows[4]);
        printRow("Insertion sort by rating", rows[5]);
        printRow("Top-10 with MinHeap", rows[6]);
        printRow("Sort all, take 10 (Merge Sort)", rows[7]);
        System.out.println();
        System.out.println("(checksum " + sink + " - ignore, it only keeps the JVM honest)");
    }

    /** Runs every experiment for every size. Returns rows[experiment][size] in milliseconds. */
    private static double[][] measureAll() {
        double[][] rows = new double[8][SIZES.length];
        for (int s = 0; s < SIZES.length; s++) {
            int n = SIZES[s];
            DynamicArray<Book> books = generateBooks(n, 42);
            SearchService service = new SearchService(books);
            String[] prefixes = randomPrefixes(books, PREFIX_QUERIES, 7);
            String[] isbns = randomIsbns(books, ISBN_QUERIES, 9);

            rows[0][s] = timeMs(() -> {
                long total = 0;
                for (String p : prefixes) {
                    total += service.search(p).size();
                }
                sink += total;
            });
            rows[1][s] = timeMs(() -> {
                long total = 0;
                for (String p : prefixes) {
                    total += linearPrefixSearch(books, p);
                }
                sink += total;
            });
            rows[2][s] = timeMs(() -> {
                long total = 0;
                for (String isbn : isbns) {
                    total += service.findByIsbn(isbn) != null ? 1 : 0;
                }
                sink += total;
            });
            rows[3][s] = timeMs(() -> {
                long total = 0;
                for (String isbn : isbns) {
                    total += linearIsbnSearch(books, isbn) != null ? 1 : 0;
                }
                sink += total;
            });
            Comparator<Book> byRating = (a, b) -> Double.compare(a.getAverageRating(), b.getAverageRating());
            rows[4][s] = timeMs(() -> {
                DynamicArray<Book> copy = copyOf(books);
                MergeSort.sort(copy, byRating);
                sink += copy.size();
            });
            rows[5][s] = timeMs(() -> {
                DynamicArray<Book> copy = copyOf(books);
                insertionSort(copy, byRating);
                sink += copy.size();
            });
            rows[6][s] = timeMs(() -> {
                sink += TopKSelector.selectTopK(books, 10, byRating).size();
            });
            rows[7][s] = timeMs(() -> {
                DynamicArray<Book> copy = copyOf(books);
                MergeSort.sort(copy, byRating.reversed());
                sink += Math.min(10, copy.size());
            });
        }

        return rows;
    }

    // ------------------------------------------------------------------
    // Naive baselines (what we compare against)
    // ------------------------------------------------------------------

    /** Counts books that have a word starting with the prefix, by scanning every character. O(n * length). */
    private static int linearPrefixSearch(DynamicArray<Book> books, String prefix) {
        int count = 0;
        for (int i = 0; i < books.size(); i++) {
            Book b = books.get(i);
            if (hasWordStartingWith(b.getTitle(), prefix) || hasWordStartingWith(b.getAuthors(), prefix)) {
                count++;
            }
        }
        return count;
    }

    private static boolean hasWordStartingWith(String text, String prefix) {
        int n = text.length();
        for (int i = 0; i < n; i++) {
            boolean wordStart = i == 0 || text.charAt(i - 1) == ' ';
            if (wordStart && text.regionMatches(true, i, prefix, 0, prefix.length())) {
                return true;
            }
        }
        return false;
    }

    private static Book linearIsbnSearch(DynamicArray<Book> books, String isbn) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getIsbn().equals(isbn)) {
                return books.get(i);
            }
        }
        return null;
    }

    private static void insertionSort(DynamicArray<Book> list, Comparator<Book> cmp) {
        for (int i = 1; i < list.size(); i++) {
            Book key = list.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static double timeMs(Runnable task) {
        task.run(); // warm-up run (lets the JVM optimize the code first)
        long total = 0;
        for (int r = 0; r < REPEATS; r++) {
            long start = System.nanoTime();
            task.run();
            total += System.nanoTime() - start;
        }
        return total / (double) REPEATS / 1_000_000.0;
    }

    private static void printRow(String label, double[] values) {
        System.out.printf("%-48s %10.2f %10.2f %10.2f%n", label, values[0], values[1], values[2]);
    }

    private static DynamicArray<Book> copyOf(DynamicArray<Book> books) {
        DynamicArray<Book> copy = new DynamicArray<>(books.size());
        for (int i = 0; i < books.size(); i++) {
            copy.add(books.get(i));
        }
        return copy;
    }

    private static String randomWord(Random random) {
        int parts = 2 + random.nextInt(2);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts; i++) {
            sb.append(SYLLABLES[random.nextInt(SYLLABLES.length)]);
        }
        return sb.toString();
    }

    private static DynamicArray<Book> generateBooks(int n, long seed) {
        Random random = new Random(seed);
        DynamicArray<Book> books = new DynamicArray<>(n);
        for (int i = 0; i < n; i++) {
            String title = randomWord(random) + " " + randomWord(random) + " " + randomWord(random);
            String authors = randomWord(random) + " " + randomWord(random);
            String isbn = String.format("%010d", 1_000_000_000L + i);
            int year = 1900 + random.nextInt(125);
            double rating = Math.round((2.5 + random.nextDouble() * 2.5) * 100) / 100.0;
            books.add(new Book(i, isbn, title, authors, year, rating, 100 + random.nextInt(5000)));
        }
        return books;
    }

    private static String[] randomPrefixes(DynamicArray<Book> books, int count, long seed) {
        Random random = new Random(seed);
        String[] prefixes = new String[count];
        for (int i = 0; i < count; i++) {
            String title = books.get(random.nextInt(books.size())).getTitle();
            String word = title.split(" ")[random.nextInt(3)];
            prefixes[i] = word.substring(0, Math.min(4, word.length()));
        }
        return prefixes;
    }

    private static String[] randomIsbns(DynamicArray<Book> books, int count, long seed) {
        Random random = new Random(seed);
        String[] isbns = new String[count];
        for (int i = 0; i < count; i++) {
            isbns[i] = books.get(random.nextInt(books.size())).getIsbn();
        }
        return isbns;
    }
}
