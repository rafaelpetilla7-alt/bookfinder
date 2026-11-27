package com.bookfinder;

import com.bookfinder.demo.MidtermDemo;
import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import com.bookfinder.service.DataLoader;
import com.bookfinder.service.RecommendService;
import com.bookfinder.service.SearchService;
import com.bookfinder.ui.CLIMenu;
import com.bookfinder.ui.MainWindow;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of BookFinder.
 *
 * Usage:
 *   (no arguments)     opens the desktop window (GUI) with the data in data/sample
 *   &lt;folder&gt;         opens the window with books.csv, tags.csv, book_tags.csv from that folder
 *   --cli [folder]     uses the text menu instead of the window
 *   --demo             runs the small 12-book midterm demo
 *
 * If the computer has no screen (for example a server), the text menu is used automatically.
 * In NetBeans: right-click the project > Properties > Run > Arguments to pass a folder.
 */
public class Main {

    public static void main(String[] args) {
        boolean cli = false;
        boolean demo = false;
        String folder = null;
        for (String arg : args) {
            if (arg.equals("--cli")) {
                cli = true;
            } else if (arg.equals("--demo")) {
                demo = true;
            } else {
                folder = arg;
            }
        }

        if (demo) {
            MidtermDemo.run();
        } else if (cli) {
            runCli(folder != null ? folder : orDefault(findDefaultDataFolder()));
        } else if (GraphicsEnvironment.isHeadless()) {
            System.out.println("No screen found, so the text menu is used instead.");
            runCli(folder != null ? folder : orDefault(findDefaultDataFolder()));
        } else {
            launchGui(folder != null ? folder : findDefaultDataFolder());
        }
    }

    private static void launchGui(String folder) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // keep Java's default look if the system look is not available
            }
            new MainWindow(folder).setVisible(true);
        });
    }

    private static void runCli(String folder) {
        System.out.println("Loading data from '" + folder + "' ...");
        long start = System.nanoTime();
        DataLoader loader = new DataLoader();
        DynamicArray<Book> books;
        try {
            books = loader.load(folder);
        } catch (IOException e) {
            System.out.println("Could not load the data: " + e.getMessage());
            System.out.println("Put books.csv, tags.csv, and book_tags.csv in the folder, "
                    + "or pass the folder path as an argument (see data/README.md).");
            return;
        }

        SearchService search = new SearchService(books);          // builds the Trie and the ISBN hash table
        RecommendService recommend = new RecommendService(books); // builds the tag index
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Loaded " + books.size() + " books in " + ms + " ms"
                + (loader.getSkippedRows() > 0 ? " (" + loader.getSkippedRows() + " rows skipped)" : "") + ".");

        new CLIMenu(search, recommend, new Scanner(System.in), System.out).run();
    }

    private static String orDefault(String folder) {
        return folder != null ? folder : "data/sample";
    }

    /**
     * Looks for data/sample in the current folder first, then next to the program
     * (the jar, or a few levels above target/classes). Returns null if it is not found.
     */
    static String findDefaultDataFolder() {
        File inCurrent = new File("data/sample");
        if (new File(inCurrent, "books.csv").isFile()) {
            return inCurrent.getPath();
        }
        try {
            File location = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File base = location.isFile() ? location.getParentFile() : location;
            for (int level = 0; level < 3 && base != null; level++) {
                File candidate = new File(base, "data/sample");
                if (new File(candidate, "books.csv").isFile()) {
                    return candidate.getPath();
                }
                base = base.getParentFile();
            }
        } catch (Exception e) {
            // could not work out where the program is: fall through
        }
        return null;
    }
}
