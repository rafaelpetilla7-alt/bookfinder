package com.bookfinder.ui;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.ds.SinglyLinkedList;
import com.bookfinder.model.Book;
import com.bookfinder.model.ScoredBook;
import com.bookfinder.service.DataLoader;
import com.bookfinder.service.RecommendService;
import com.bookfinder.service.SearchService;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.DefaultComboBoxModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.JTableHeader;

/**
 * The BookFinder desktop window (Swing). It is the GUI version of CLIMenu: it only shows things
 * and reacts to clicks. All the real work is done by the same services as the CLI.
 *
 *   - Search box with live suggestions (Trie autocomplete) and Enter to search
 *   - Recent searches (our SinglyLinkedList)
 *   - "Top books by tag" (HashTable + MinHeap) with a popular-tags list
 *   - "Find similar to selected" (inverted index + Jaccard + MinHeap)
 *   - Click the Title / Year / Rating header to sort (our Merge Sort)
 *   - Double-click a row for the book details
 *   - File > Open data folder... to load another dataset (loaded in the background)
 */
@SuppressWarnings({"serial", "this-escape"})
public class MainWindow extends JFrame {

    private static final int SUGGESTION_LIMIT = 8;
    private static final int MAX_RECENT = 5;
    private static final int SIMILAR_COUNT = 10;
    private static final String RECENT_PLACEHOLDER = "Recent searches";
    private static final int[] COLUMN_WIDTHS = {50, 380, 220, 60, 60, 90};

    private SearchService search;
    private RecommendService recommend;
    private final SinglyLinkedList<String> recentSearches = new SinglyLinkedList<>();

    private final JTextField searchField = new JTextField(28);
    private final JPopupMenu suggestionPopup = new JPopupMenu();
    private final JButton searchButton = new JButton("Search");
    private final JComboBox<String> recentBox = new JComboBox<>();
    private final JComboBox<String> tagBox = new JComboBox<>();
    private final JSpinner countSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
    private final JButton topButton = new JButton("Show top books");
    private final JButton similarButton = new JButton("Find similar to selected");
    private final BookTableModel tableModel = new BookTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel resultLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");

    private boolean updatingRecent = false;       // true while we rebuild the recent-searches box
    private boolean suppressSuggestions = false;  // true while the program (not the user) sets the text

    /** Opens the window. If initialFolder is null, it asks the user to choose the data folder. */
    public MainWindow(String initialFolder) {
        super("BookFinder");
        buildUi();
        buildMenu();
        setSize(1000, 620);
        setLocationRelativeTo(null);

        setControlsEnabled(false);
        recentBox.addItem(RECENT_PLACEHOLDER);
        if (initialFolder != null) {
            loadData(initialFolder);
        } else {
            resultLabel.setText("No data loaded yet. Use File > Open data folder...");
            SwingUtilities.invokeLater(this::chooseDataFolder);
        }
    }

    // ------------------------------------------------------------------
    // Building the window
    // ------------------------------------------------------------------

    private void buildUi() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Row 1: search
        JPanel row1 = new JPanel(new BorderLayout(6, 0));
        row1.add(new JLabel("Search title or author:"), BorderLayout.WEST);
        row1.add(searchField, BorderLayout.CENTER);
        JPanel row1Right = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row1Right.add(searchButton);
        row1Right.add(recentBox);
        row1.add(row1Right, BorderLayout.EAST);

        // Row 2: tag + similar
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        row2.add(new JLabel("Top books by tag:"));
        tagBox.setEditable(true);
        tagBox.setPreferredSize(new Dimension(190, 26));
        row2.add(tagBox);
        row2.add(new JLabel("How many:"));
        row2.add(countSpinner);
        row2.add(topButton);
        row2.add(Box.createHorizontalStrut(24));
        row2.add(similarButton);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(8, 10, 2, 10));
        top.add(row1);
        top.add(row2);
        add(top, BorderLayout.NORTH);

        // Center: results
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setToolTipText("Click Title, Year, or Rating to sort");

        resultLabel.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        center.add(resultLabel, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 12, 6, 12));
        add(statusLabel, BorderLayout.SOUTH);

        // --- Actions ---
        searchButton.addActionListener(e -> runSearch(searchField.getText()));
        searchField.addActionListener(e -> runSearch(searchField.getText()));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { scheduleSuggestions(); }
            @Override public void removeUpdate(DocumentEvent e) { scheduleSuggestions(); }
            @Override public void changedUpdate(DocumentEvent e) { scheduleSuggestions(); }
        });
        recentBox.addActionListener(e -> {
            if (!updatingRecent && recentBox.getSelectedIndex() > 0) {
                String query = (String) recentBox.getSelectedItem();
                setSearchText(query);
                runSearch(query);
            }
        });
        topButton.addActionListener(e -> runTopByTag());
        similarButton.addActionListener(e -> runSimilar());

        header.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewColumn = header.columnAtPoint(e.getPoint());
                if (viewColumn < 0) {
                    return;
                }
                sortByColumn(table.convertColumnIndexToModel(viewColumn));
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Book book = tableModel.getBookAt(table.rowAtPoint(e.getPoint()));
                    if (book != null) {
                        showDetails(book);
                    }
                }
            }
        });
    }

    private void buildMenu() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        JMenuItem open = new JMenuItem("Open data folder...");
        open.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        open.addActionListener(e -> chooseDataFolder());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(open);
        file.addSeparator();
        file.add(exit);

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "BookFinder\n\nTrie-based search and similarity recommender.\n"
              + "Data structures: Trie, Hash Table, Min-Heap, Dynamic Array, Linked List.\n"
              + "Algorithms: Merge Sort, Top-K selection, Jaccard similarity.\n\n"
              + "Tips:\n- Type in the search box to see suggestions.\n"
              + "- Click the Title, Year, or Rating header to sort.\n"
              + "- Double-click a book to see its details.",
                "About BookFinder", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);

        bar.add(file);
        bar.add(help);
        setJMenuBar(bar);
    }

    // ------------------------------------------------------------------
    // Loading data (in the background so the window does not freeze)
    // ------------------------------------------------------------------

    private void chooseDataFolder() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("Choose the folder with books.csv, tags.csv, and book_tags.csv");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            loadData(chooser.getSelectedFile().getPath());
        }
    }

    /** Everything the background task produces. */
    private static class LoadedData {
        int bookCount;
        int skippedRows;
        long millis;
        SearchService search;
        RecommendService recommend;
        DynamicArray<RecommendService.TagCount> popularTags;
    }

    private void loadData(String folder) {
        setControlsEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        statusLabel.setText("Loading data from " + folder + " ...");

        new SwingWorker<LoadedData, Void>() {
            @Override
            protected LoadedData doInBackground() throws Exception {
                long start = System.nanoTime();
                DataLoader loader = new DataLoader();
                DynamicArray<Book> books = loader.load(folder);

                LoadedData data = new LoadedData();
                data.search = new SearchService(books);        // Trie + ISBN hash table
                data.recommend = new RecommendService(books);  // tag index
                data.popularTags = data.recommend.topTags(60);
                data.bookCount = books.size();
                data.skippedRows = loader.getSkippedRows();
                data.millis = (System.nanoTime() - start) / 1_000_000;
                return data;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    LoadedData data = get();
                    search = data.search;
                    recommend = data.recommend;

                    DefaultComboBoxModel<String> tags = new DefaultComboBoxModel<>();
                    for (int i = 0; i < data.popularTags.size(); i++) {
                        tags.addElement(data.popularTags.get(i).tag);
                    }
                    tagBox.setModel(tags);

                    tableModel.showBooks(new DynamicArray<>());
                    afterTableUpdate();
                    resultLabel.setText("Loaded " + data.bookCount + " books. Type in the search box to begin.");
                    statusLabel.setText("Data folder: " + folder + "  |  loaded in " + data.millis + " ms"
                            + (data.skippedRows > 0 ? "  |  " + data.skippedRows + " rows skipped" : ""));
                    setControlsEnabled(true);
                    searchField.requestFocusInWindow();
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    statusLabel.setText("Could not load the data.");
                    JOptionPane.showMessageDialog(MainWindow.this,
                            "Could not load the data from:\n" + folder + "\n\n" + cause.getMessage()
                          + "\n\nThe folder needs books.csv, tags.csv, and book_tags.csv.",
                            "Load error", JOptionPane.ERROR_MESSAGE);
                    setControlsEnabled(search != null); // keep working with the old data if there is any
                }
            }
        }.execute();
    }

    private void setControlsEnabled(boolean enabled) {
        searchField.setEnabled(enabled);
        searchButton.setEnabled(enabled);
        recentBox.setEnabled(enabled);
        tagBox.setEnabled(enabled);
        countSpinner.setEnabled(enabled);
        topButton.setEnabled(enabled);
        similarButton.setEnabled(enabled);
    }

    // ------------------------------------------------------------------
    // Search + suggestions
    // ------------------------------------------------------------------

    private void scheduleSuggestions() {
        SwingUtilities.invokeLater(this::updateSuggestions);
    }

    /** Shows word suggestions (from the Trie) under the search box while the user types. */
    private void updateSuggestions() {
        if (suppressSuggestions || search == null || !searchField.isShowing()) {
            return;
        }
        String text = searchField.getText();
        if (text.trim().isEmpty() || Character.isWhitespace(text.charAt(text.length() - 1))) {
            suggestionPopup.setVisible(false); // the last word is finished: nothing to complete
            return;
        }
        DynamicArray<String> suggestions = search.autocomplete(text, SUGGESTION_LIMIT);
        if (suggestions.isEmpty()) {
            suggestionPopup.setVisible(false);
            return;
        }
        suggestionPopup.removeAll();
        for (int i = 0; i < suggestions.size(); i++) {
            final String word = suggestions.get(i);
            JMenuItem item = new JMenuItem(word);
            item.addActionListener(e -> applySuggestion(word));
            suggestionPopup.add(item);
        }
        suggestionPopup.setFocusable(false); // keep the cursor in the search box
        suggestionPopup.show(searchField, 0, searchField.getHeight());
    }

    /** Replaces the last word typed with the chosen suggestion, then searches. */
    private void applySuggestion(String word) {
        String text = searchField.getText();
        int lastSpace = text.lastIndexOf(' ');
        String newText = (lastSpace < 0 ? "" : text.substring(0, lastSpace + 1)) + word;
        suggestionPopup.setVisible(false);
        setSearchText(newText);
        runSearch(newText);
    }

    private void setSearchText(String text) {
        suppressSuggestions = true;
        searchField.setText(text);
        suppressSuggestions = false;
    }

    private void runSearch(String query) {
        suggestionPopup.setVisible(false);
        if (search == null) {
            return;
        }
        query = query.trim();
        if (query.isEmpty()) {
            resultLabel.setText("Type a title or author first.");
            return;
        }
        rememberSearch(query);

        DynamicArray<Book> results = search.search(query);
        tableModel.showBooks(results);
        afterTableUpdate();
        if (results.isEmpty()) {
            resultLabel.setText("No books found for \"" + query + "\".");
            statusLabel.setText("Try a shorter word or a different spelling.");
        } else {
            resultLabel.setText("Found " + results.size() + " book(s) for \"" + query + "\"");
            statusLabel.setText("Click the Title, Year, or Rating header to sort. Double-click a book for details.");
        }
    }

    private void rememberSearch(String query) {
        recentSearches.remove(query);   // no duplicates: move it to the front
        recentSearches.addFirst(query);
        if (recentSearches.size() > MAX_RECENT) {
            recentSearches.removeLast();
        }
        updatingRecent = true;
        recentBox.removeAllItems();
        recentBox.addItem(RECENT_PLACEHOLDER);
        for (int i = 0; i < recentSearches.size(); i++) {
            recentBox.addItem(recentSearches.get(i));
        }
        recentBox.setSelectedIndex(0);
        updatingRecent = false;
    }

    // ------------------------------------------------------------------
    // Recommendations
    // ------------------------------------------------------------------

    private void runTopByTag() {
        if (recommend == null) {
            return;
        }
        Object item = tagBox.getEditor().getItem();
        String tag = item == null ? "" : item.toString().trim();
        if (tag.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Choose or type a tag first (for example: fantasy).");
            return;
        }
        int count = (Integer) countSpinner.getValue();
        DynamicArray<ScoredBook> top = recommend.topByTag(tag, count);
        tableModel.showScored(top, null);
        afterTableUpdate();
        if (top.isEmpty()) {
            resultLabel.setText("No books found for the tag \"" + tag + "\".");
            statusLabel.setText("Pick a tag from the list to see valid tags.");
        } else {
            resultLabel.setText("Top " + top.size() + " books for the tag \"" + tag + "\" (highest rating first)");
            statusLabel.setText("Found with the tag index (hash table) and a min-heap.");
        }
    }

    private void runSimilar() {
        if (recommend == null) {
            return;
        }
        Book book = tableModel.getBookAt(table.getSelectedRow());
        if (book == null) {
            JOptionPane.showMessageDialog(this, "Select a book in the table first.");
            return;
        }
        DynamicArray<ScoredBook> similar = recommend.similarTo(book.getId(), SIMILAR_COUNT);
        if (similar.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No similar books found.\nThis book has no usable tags.");
            return;
        }
        tableModel.showScored(similar, "Similarity");
        afterTableUpdate();
        resultLabel.setText("Books similar to: " + book.getTitle());
        statusLabel.setText("Ranked by Jaccard similarity of tags (0.00 to 1.00).");
    }

    // ------------------------------------------------------------------
    // Table helpers
    // ------------------------------------------------------------------

    private void sortByColumn(int modelColumn) {
        String field = tableModel.sortFieldFor(modelColumn);
        if (field == null) {
            statusLabel.setText("You can sort by Title, Year, or Rating.");
            return;
        }
        // First click: ascending. Click the same column again: descending.
        boolean ascending = !(field.equals(tableModel.getSortField()) && tableModel.isAscending());
        tableModel.sortBy(field, ascending);   // our Merge Sort
        refreshHeaders();
        statusLabel.setText("Sorted by " + field + (ascending ? " (low to high)" : " (high to low)")
                + " using our Merge Sort.");
    }

    /** Sets the column widths and header text (the headers show the sort arrow). */
    private void afterTableUpdate() {
        for (int i = 0; i < table.getColumnCount() && i < COLUMN_WIDTHS.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
        }
        refreshHeaders();
    }

    private void refreshHeaders() {
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderValue(tableModel.getColumnName(i));
        }
        table.getTableHeader().repaint();
    }

    private void showDetails(Book book) {
        StringBuilder tags = new StringBuilder();
        for (int i = 0; i < book.getTags().size(); i++) {
            if (i > 0) {
                tags.append(", ");
            }
            tags.append(book.getTags().get(i));
        }
        String text = "Title:    " + book.getTitle() + "\n"
                + "Author(s): " + book.getAuthors() + "\n"
                + "Year:     " + (book.getPublicationYear() == 0 ? "n/a" : String.valueOf(book.getPublicationYear())) + "\n"
                + "Rating:   " + String.format("%.2f", book.getAverageRating())
                + " (" + book.getRatingsCount() + " ratings)\n"
                + "ISBN:     " + (book.getIsbn().isEmpty() ? "n/a" : book.getIsbn()) + "\n"
                + "Book ID:  " + book.getId() + "\n\n"
                + "Tags: " + (tags.length() == 0 ? "none" : tags.toString());
        JTextArea area = new JTextArea(text, 10, 44);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Book details", JOptionPane.PLAIN_MESSAGE);
    }
}
