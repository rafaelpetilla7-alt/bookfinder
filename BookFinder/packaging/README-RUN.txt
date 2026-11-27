BookFinder - how to run the application
=======================================

WHAT YOU NEED
  Java 17 or newer (a JRE or a JDK). Check with:  java -version
  If it is missing, install a JDK (for example Eclipse Temurin or Oracle JDK) from the internet.

RUN IT
  Windows:      double-click  run.bat
  Mac / Linux:  open a terminal in this folder and run  sh run.sh
  Any system:   java -jar app/BookFinder.jar     (run it from inside the app folder)

  The window opens with the sample data (1,000 SYNTHETIC books, not real books).

USE THE REAL DATASET (Goodbooks-10k)
  1. Download books.csv, tags.csv, and book_tags.csv (see data/README.md in the project).
  2. Put the three files in one folder.
  3. In BookFinder:  File > Open data folder...  and choose that folder.
  4. Cite the dataset and check its license in your documentation.

HOW TO USE THE WINDOW
  - Type in the search box: suggestions appear (Trie). Press Enter to search.
  - Click the Title, Year, or Rating column header to sort (click again to reverse).
  - Select a book, then press "Find similar to selected".
  - Pick a tag and a number, then press "Show top books".
  - Double-click a book to see its details and tags.

MAKE A DOUBLE-CLICK .EXE (Windows, optional)
  Needs a JDK 17+ (jpackage). Double-click make_exe.bat.
  It creates  output\BookFinder\BookFinder.exe  with Java included.
  Copy the whole  output\BookFinder  folder to share it. (The output folder is made on your computer.)

TEXT MENU VERSION
  java -jar app/BookFinder.jar --cli          (no window, works in a terminal)
  java -jar app/BookFinder.jar --demo         (the small 12-book demo)

TROUBLESHOOTING
  - "java is not recognized": Java is not installed, or not in PATH.
  - "UnsupportedClassVersionError": your Java is older than 17. Install a newer one.
  - "Could not load the data": the folder must contain books.csv, tags.csv, and book_tags.csv.
  - Window text looks tiny on a high-resolution screen: Windows display scaling affects Java apps;
    run with  java -Dsun.java2d.uiScale=1.5 -jar BookFinder.jar
