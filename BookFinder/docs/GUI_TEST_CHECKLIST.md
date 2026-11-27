# GUI test checklist (manual)

The services and the table model have automatic tests. The window itself is checked by hand.
Do this before the midterm demo and the final demo, on the computer you will present with.
Mark each line and write the date and who tested it.

## Start-up
- [ ] The window opens with the sample data and the status bar says how many books loaded.
- [ ] File > Open data folder... works with a valid folder (books.csv, tags.csv, book_tags.csv).
- [ ] A wrong folder shows an error message and the window keeps working.

## Search
- [ ] Typing 2-3 letters shows suggestions under the box; clicking one searches.
- [ ] Enter and the Search button both search; an empty search shows a hint.
- [ ] A search with no result says "No books found".
- [ ] Two words (for example: harry chamber) show only books that match both.
- [ ] "Recent searches" lists the last 5 searches, newest first, with no duplicates.

## Table
- [ ] Click Title, Year, Rating: sorts ascending; click again: descending; the arrow moves to that header.
- [ ] Clicking ID or Author(s) only shows the hint in the status bar.
- [ ] Double-click a row: the details window shows title, author, year, rating, ISBN, and tags.

## Recommendations
- [ ] Select a book > Find similar to selected: 10 books and a Similarity column; sorting keeps the scores with the right books.
- [ ] No row selected > a message asks you to select a book.
- [ ] Choose a tag and a number > Show top books: highest-rated books first.
- [ ] A tag that does not exist shows a message.

## Performance (real dataset, about 10,000 books)
- [ ] The window stays responsive while loading (it does not freeze).
- [ ] Search and sort feel instant.

## Notes on bugs found
(date / what happened / fixed?)
