# Complexity analysis

n = number of books, L = length of a word/prefix/tag, M = Trie nodes visited under a prefix,
k = size of a Top-K result, t = tags per book (at most 15), P = average length of a tag's book list,
C = number of candidate books, B = books, T = tags, R = book-tag rows in the CSV files.

These are the analyzed values from the code. April: verify each one against the code and the
benchmark table below, and explain the reasoning in your own words in the technical documentation.

## Data structures
| Operation | Structure | Time | Space | Why |
|---|---|---|---|---|
| add | DynamicArray | O(1) amortized, O(n) when it grows | O(n) | Capacity doubles when full, so growing is rare |
| get / set | DynamicArray | O(1) | O(1) | Direct index into an array |
| removeLast | DynamicArray | O(1) | O(1) | Only the last slot changes |
| addFirst / addLast | SinglyLinkedList | O(1) | O(1) | Head and tail pointers are kept |
| removeLast / get(i) / remove(v) / contains | SinglyLinkedList | O(n) | O(1) | Must walk the chain |
| insert word | Trie | O(L) | O(L) new nodes at most | One step per letter |
| contains / startsWith | Trie | O(L) | O(1) | Walk down the prefix |
| autocomplete / bookIdsFor | Trie | O(L + M) | O(M) or O(results) | Walk the prefix, then DFS under it; the limit stops early |
| whole Trie | Trie | | O(N x 36) worst case | N nodes, each with a 36-slot array |
| put / get / containsKey / remove | HashTable | O(1) average, O(n) worst | O(n) | Worst case = all keys in one bucket |
| resize + rehash | HashTable | O(n), amortized O(1) per put | O(n) | Capacity doubles when load factor > 0.75 |
| keys | HashTable | O(capacity + n) | O(n) | Visits every bucket |
| insert / extractMin | MinHeap | O(log n) | O(n) | Tree height is about log2(n) |
| peekMin | MinHeap | O(1) | O(1) | The minimum is at the root |

## Algorithms
| Algorithm | Time | Space | Notes |
|---|---|---|---|
| Merge Sort | O(n log n) best, average, worst | O(n) | Stable; temp array for merging |
| Top-K selection (MinHeap) | O(n log k) | O(k) | Cheaper than a full sort when k is small |
| Jaccard similarity (one pair) | O(t x t) | O(1) | t is at most 15, so about 225 steps |
| Trie DFS (collect words/ids) | O(L + M) | O(M) | Recursion depth = longest word |
| TagCleaner.isUsefulTag | O(len of tag) | O(len) | Hash lookups for each word |
| CSV line parser | O(len of line) | O(len) | One pass over the characters |

## Services (the whole operations the user sees)
| Operation | Time | Space | Notes |
|---|---|---|---|
| DataLoader.load | O(B + T + R) | O(B + T) | Two O(1) hash lookups per book-tag row |
| SearchService (build index) | O(total characters of titles and authors) | O(N x 36) | Trie + ISBN hash table |
| SearchService.autocomplete | O(L + M) | O(limit) | |
| SearchService.search | O(sum of (L + M) over the query words) + O(n) | O(n) | O(n) comes from the counting arrays |
| SearchService.findById / findByIsbn | O(1) / O(1) average | O(1) | |
| RecommendService (build index) | O(n x t) average | O(n x t) | Tag -> list of book ids |
| RecommendService.similarTo | O(t x P + C x t^2 + C log k) | O(n + C) | Only compares books that share a tag |
| RecommendService.topByTag | O(m log k) | O(m) | m = books with the tag |
| SortService.* | O(n log n) | O(n) | Uses MergeSort |

## Why the inverted index matters
Comparing a book with every other book costs O(n x t^2). With the inverted index we only
look at books that share at least one tag (the candidates, C), so the cost depends on how many books
share tags, not on all n books.

## Benchmark results
Run `benchmark.BenchmarkRunner` (NetBeans: right-click the file > Run File) on your own computer and
paste YOUR numbers here. The table below is from the generated test books on the computer used to
write this project, only as an example of what to expect. Times in milliseconds (average of 5 runs
after a warm-up pass).

| Experiment | 1,000 | 5,000 | 10,000 | What it shows |
|---|---|---|---|---|
| Trie search (200 queries) | 1.67 | 13.04 | 18.05 | Much faster than scanning |
| Linear scan (200 queries) | 87.24 | 137.17 | 307.14 | Grows with n |
| Hash table ISBN (1000 lookups) | 0.30 | 0.69 | 0.23 | Stays tiny: O(1) |
| Linear scan ISBN (1000 lookups) | 9.60 | 18.98 | 60.84 | Grows with n: O(n) |
| Merge Sort by rating | 0.18 | 0.75 | 1.51 | About n log n growth |
| Insertion sort by rating | 2.20 | 17.63 | 145.76 | About n^2 growth |
| Top-10 with MinHeap | 0.08 | 1.46 | 1.47 | Cheaper than sorting everything |
| Sort all, take 10 | 0.19 | 1.59 | 5.89 | O(n log n) for only 10 results |

Notes for the documentation:
- The Trie search time still grows a little with n because `SearchService.search` allocates and scans
  two arrays of size n (the O(n) term in the table above). The Trie walk itself does not depend on n.
- Small timings (under 1 ms) are noisy. Compare the trends, not single numbers.
- Also report the load time: about 2.7 seconds for 10,000 books and 1.4 million book-tag rows (synthetic test data).
