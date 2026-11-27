# Q&A preparation (April and Claire)

Study these with Rafael after each module is finished. Write your answers in your own words.

## Data structures
1. Why a Trie for autocomplete instead of scanning an array?
2. How does the Hash Table handle collisions? What happens when it gets too full?
3. Why is lookup O(1) on average but O(n) in the worst case?
4. Why a Min-Heap for Top-K instead of sorting everything?
5. Where is the Dynamic Array / Linked List used, and why?

## Algorithms
6. Why Merge Sort and not Quick Sort or Bubble Sort?
7. What does "stable sort" mean, and why does it matter here?
8. How is Jaccard similarity computed? Give a small example.
9. What is the inverted index and how does it reduce comparisons?
10. What is the time complexity of finding the top 10 similar books out of 10,000?

## Project and real-world context
11. Who is the target user and what problem does BookFinder solve?
12. Why Goodbooks-10k? What are its limits (noisy tags, no genre column)?
13. The system has a window and a text menu. How can both exist without changing the data structures?
14. How did you test the system, and how did you measure performance?
15. What are the limitations, and what would you improve next?

## Team and integrity
16. Who did what, and how did the team make sure everyone understands the whole system?
17. Where was AI used, and how was it disclosed?

## About the application
18. Why does the table not use Java's built-in sorter? How does a click on a header sort the books?
19. Why is the data loaded in the background (SwingWorker) and not directly when the button is pressed?
20. Where does the suggestion list under the search box come from, and what is its time complexity?
