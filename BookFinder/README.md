# BookFinder

A Trie-based search and similarity recommender for school library reading resources.
Java CLI application for the Data Structures and Algorithms semestral project
(BSIS 2nd Year, AY 2025-2026).

**Team:** Rafael Petilla, April Pabiran, Claire Bautista

## Status
All modules are written and tested (86 JUnit tests): DynamicArray, SinglyLinkedList, Trie,
HashTable, MinHeap, MergeSort, TopKSelector, JaccardSimilarity, TagCleaner, DataLoader,
SearchService, RecommendService, SortService, MainWindow (GUI), BookTableModel, CLIMenu, and BenchmarkRunner.
It is a desktop application (Swing window) with a text-menu version too.
By default the program loads the SYNTHETIC sample data in `data/sample`.
To use the real Goodbooks-10k dataset, see `data/README.md`.
Study notes for the whole team: `docs/CODE_WALKTHROUGH.md`.

## Open in NetBeans
1. Install a JDK (17 or later recommended). NetBeans includes Maven.
2. NetBeans: **File > Open Project...**, select the `BookFinder` folder
   (it shows a Maven icon), then **Open Project**.
3. Wait for Maven to download dependencies (JUnit). This needs internet the first time.
4. If your JDK is older than 17, change `maven.compiler.release` in `pom.xml`.
5. Run: **F6** (main class is `com.bookfinder.Main`). Test: **Alt+F6**.

## Project structure
```
BookFinder/
  pom.xml
  README.md
  data/
    full/        real Goodbooks-10k files (you download them; git-ignored)
    sample/      1,000 SYNTHETIC books in the same format (works out of the box)
  tools/         generate_sample_data.py
  packaging/     run.bat, run.sh, make_exe.bat, README-RUN.txt (for the app folder)
  docs/          proposal, checklists, complexity analysis, AI log, Q&A prep
  src/main/java/com/bookfinder/
    Main.java
    model/       Book
    ds/          Trie, TrieNode, HashTable, HashEntry, MinHeap, DynamicArray, SinglyLinkedList
    algo/        MergeSort, JaccardSimilarity, TopKSelector
    util/        TagCleaner
    service/     DataLoader, SearchService, RecommendService, SortService
    ui/          MainWindow (GUI), BookTableModel (table data), CLIMenu (text menu)
    benchmark/   BenchmarkRunner
    demo/        MidtermDemo (12 hard-coded books)
  src/test/java/com/bookfinder/   JUnit 5 test classes (mirrors main packages)
```

## Rules for core code
- No `HashMap`, `PriorityQueue`, `TreeMap`, or `Collections.sort()` in core logic.
- Java libraries are for CSV reading, input/output, and JUnit only.
- Every data structure and algorithm gets: comments, a unit test, and a row in `docs/COMPLEXITY_ANALYSIS.md`.

## How to use the program
**Window (default):** type in the search box (suggestions come from the Trie) and press Enter;
click the Title, Year, or Rating column header to sort (our Merge Sort; click again to reverse);
select a book and press "Find similar to selected"; choose a tag and press "Show top books";
double-click a book for its details. File > Open data folder... loads another dataset.

**Text menu:** run `Main` with `--cli`. Menu: 1 Search | 2 Similar books | 3 Top books by tag |
4 Sort the last results | 5 Exit. Type `?` at the tag prompt to see popular tags.
`--demo` runs the small 12-book midterm demo. With no screen, the text menu starts automatically.

## Make the application (double-click app)
1. NetBeans: **Run > Clean and Build Project**. This creates `target/BookFinder-1.0-SNAPSHOT.jar`.
   (Java 17 or newer is needed to run it: `java -jar target/BookFinder-1.0-SNAPSHOT.jar`, from the project folder.)
2. To share it as an app folder, make a folder with this layout and copy the files from `packaging/`:
   ```
   BookFinder_App/
     run.bat   run.sh   make_exe.bat   README-RUN.txt      (from packaging/)
     app/
       BookFinder.jar          (the jar from step 1, renamed)
       data/sample/            (copy of the project's data/sample folder)
   ```
3. Double-click `run.bat` (Windows). For a real `BookFinder.exe` with Java inside, double-click
   `make_exe.bat` (needs a JDK 17+; it uses the `jpackage` tool).
A ready-made `BookFinder_App.zip` with this layout may be provided next to this project.

## Remaining work for the team (not code)
1. Run `BenchmarkRunner` on your computer and paste the results in `docs/COMPLEXITY_ANALYSIS.md`.
2. Download the real dataset and test with it (`data/README.md`); cite it.
3. Technical documentation, user manual, slides, demo video, declaration of originality.
4. Study `docs/CODE_WALKTHROUGH.md` and `docs/QA_PREP.md`.

## Git
```
git init
git add .
git commit -m "Initial project skeleton"
```
Every member should commit their own work (code, docs, tests) so the history shows everyone's contribution.
