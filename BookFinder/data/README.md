# Data folder

## data/sample (included): SYNTHETIC test data
`data/sample` has 1,000 made-up books in the same CSV format as Goodbooks-10k
(`books.csv`, `tags.csv`, `book_tags.csv`). The titles, authors, ratings, and tags are
**random**, created by `tools/generate_sample_data.py`. They contain no personal data and no real books.
Use them for testing and for the Sample Dataset deliverable. **Do not present them as real books.**

Run the app on it (this is the default):
```
Main            ->  loads data/sample
```

## data/full (not included): the REAL Goodbooks-10k dataset
For the final demo, results, and benchmarks, use the real dataset (about 10,000 books).

1. Search for `goodbooks-10k` on GitHub and download these files:
   - `books.csv`
   - `tags.csv`
   - `book_tags.csv`
2. Put them in `data/full/` (git-ignored because they are large).
3. Run the program with the folder as the argument:
   - NetBeans: right-click the project > Properties > Actions (or Run) > set the program arguments to `data/full`
   - Command line: `java -cp target/classes com.bookfinder.Main data/full`
4. Check that the column names match. The loader finds columns by header name and needs:
   `goodreads_book_id`, `title`, `authors`, `average_rating` in books.csv
   (optional: `isbn`, `original_publication_year`, `ratings_count`),
   `tag_id`, `tag_name` in tags.csv, and `goodreads_book_id`, `tag_id`, `count` in book_tags.csv.
   If your download uses different names, tell your teammate who wrote the loader.
5. **License and citation:** check the dataset repository for its license and exact source, then
   cite it in APA or IEEE in the technical documentation. Do not guess the license.

## Regenerating the synthetic data
```
python tools/generate_sample_data.py                                   # 1,000 books -> data/sample
python tools/generate_sample_data.py --books 10000 --out data/test10k  # bigger test set
```

## Note on tags
The real tags come from user shelves and include noise (`to-read`, `favorites`, ...).
`util/TagCleaner` removes them, and each book keeps its 15 most popular useful tags.
