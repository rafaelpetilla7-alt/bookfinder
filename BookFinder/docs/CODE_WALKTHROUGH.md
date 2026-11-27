# Code walkthrough (study notes for the whole team)

Para sa Q&A. Basahin ito kasama ang mismong code. Dapat kaya ninyong ipaliwanag ang bawat bahagi sa sarili ninyong salita.

## 1. DynamicArray (`ds/DynamicArray.java`)
- Gawa ito sa isang ordinaryong `Object[]` at isang `size`.
- Kapag puno na, `grow()` ang gagawa ng bagong array na **doble** ang laki at kokopyahin ang laman.
- Bakit doble? Bihira lang mangyari ang pagkopya, kaya ang average na gastos ng `add` ay O(1) (amortized).
- `get` at `set` ay O(1) kasi diretso sa index.
- **Tanong na malamang itanong:** "Bakit hindi ArrayList?" Sagot: kailangang sarili namin ang core structures ayon sa guidelines.

## 2. Trie (`ds/Trie.java`, `ds/TrieNode.java`)
- Bawat node ay isang letra o numero; ang daan mula root ay bumubuo ng salita.
- Ang mga salitang magkapareho ang simula ay nagbabahagi ng daan, kaya `ca` -> root, c, a, tapos tingnan lahat ng nasa ibaba.
- Bawat node ay may `children[36]` (a-z at 0-9), `isEndOfWord`, at listahan ng `bookIds`.
- **Insert:** bumaba letra por letra; gumawa ng node kapag wala pa. O(L).
- **findNode:** bumaba lang sa prefix; kapag walang daan, walang match. O(L).
- **Autocomplete (DFS):** pagkatapos ng prefix, bisitahin ang lahat ng nasa ilalim. Dinadagdagan ang `path` kapag bumababa at inaalis kapag umaakyat (backtracking). O(L + M).
- Alphabetical ang resulta kasi a-z ang pagkakasunod ng pagbisita sa children.
- **Trade-off:** mabilis ang lookup pero malaki ang memory (36 slots bawat node).
- **Limitasyon:** may accent (hal. "e" na may tuldok) ay nalalaktawan; titles/authors lang ang naka-index.

## 3. Merge Sort (`algo/MergeSort.java`)
- Hatiin sa dalawa, ayusin ang bawat kalahati, pagsamahin (merge).
- Sa `merge`, dalawang pointer (kaliwa at kanan) ang gumagalaw; kinukuha ang mas maliit.
- **Stable:** kapag magkapareho, kaliwa ang inuuna (`<= 0`), kaya hindi nagbabago ang pagkakasunod ng magkapareho.
- **O(n log n)** sa lahat ng kaso (log n na antas ng paghahati, n na trabaho bawat antas). **Space O(n)** dahil sa temp array.
- **Bakit hindi Quick Sort?** Pwede itong umabot sa O(n^2) sa pinakamasamang kaso at hindi stable.
- **Bakit hindi Bubble/Insertion?** O(n^2): masyadong mabagal sa 10,000 records.

## 4. SortService (`service/SortService.java`)
- Gumagamit ng MergeSort na may iba't ibang comparator (rating, year, title).
- Ang `ascending = false` ay gumagamit ng `reversed()` sa comparator; stable pa rin ito.

## 5. SearchService (`service/SearchService.java`)
- Sa simula, bawat salita ng title at author ay ini-insert sa Trie kasama ang book id.
- Sa search: hinahati ang query sa mga salita; bawat salita ay tinatanong sa Trie para sa book ids.
- Bina-bilang kung ilang salita ang tumugma sa bawat libro; ang mga libro na tumugma sa **lahat** ng salita ang lalabas.
- Ang `lastWordSeen` array ay pumipigil na mabilang nang dalawang beses ang isang libro sa iisang salita (walang HashSet).
- Ang `id` ng libro ay katumbas ng posisyon sa array, kaya O(1) ang pagkuha ng libro sa id.

## 6. Midterm demo (`demo/MidtermDemo.java`)
- 12 sample na libro (gawa-gawa lang ang ratings). I-type ang prefix, makikita ang suggestions, mga libro, at pwedeng i-sort.
- Palitan ito ng totoong Goodbooks-10k kapag handa na ang DataLoader.

## Susunod na bubuuin
HashTable, MinHeap, TopKSelector, TagCleaner, JaccardSimilarity, DataLoader, RecommendService, CLIMenu, BenchmarkRunner.

---

# Batch 2: the rest of the system

## 7. SinglyLinkedList (`ds/SinglyLinkedList.java`)
- Isang chain ng nodes; bawat node ay may `value` at `next`. May `head` (una) at `tail` (huli).
- `addFirst` at `addLast` ay O(1) dahil may pointer tayo sa magkabilang dulo.
- `removeLast` ay O(n) kasi kailangang hanapin ang node bago ang tail (singly linked, walang `prev`).
- **Saan ginagamit:** "Recent searches" sa CLI (pinakabago sa harap, hanggang 5). Maliit lang ito kaya hindi problema ang O(n).
- Ang mga bucket chain ng HashTable ay linked list din (`HashEntry.next`).

## 8. HashTable (`ds/HashTable.java`, `ds/HashEntry.java`)
- Array ng "buckets". Ang `hashCode()` ng key ang nagsasabi kung saang bucket ilalagay.
- **Collision:** kapag dalawang key ang napunta sa iisang bucket, naka-chain sila (linked list). Subukan: "Aa" at "BB" ay may parehong hashCode sa Java.
- **Resize:** kapag lampas 0.75 ang load factor (size / capacity), dodoblehin ang bucket array at ililipat ang lahat (rehash). Mahalaga: **bago** ang index kaya kailangang i-compute ulit gamit ang bagong capacity.
- `indexFor`: hinahalo ang taas na bits sa baba (`h ^ h>>>16`), ginagawang non-negative, tapos `% capacity`.
- O(1) average; O(n) sa pinakamasamang kaso (lahat ng key sa iisang bucket).
- **Saan ginagamit:** ISBN -> id; tag -> listahan ng libro (inverted index); listahan ng "noisy" na salita sa TagCleaner; Goodreads id -> posisyon ng libro sa DataLoader.

## 9. MinHeap (`ds/MinHeap.java`)
- Complete binary tree na nakalagay sa array: ang parent ng `i` ay `(i-1)/2`; ang mga anak ay `2i+1` at `2i+2`.
- Laging nasa index 0 ang pinakamaliit (ayon sa comparator).
- **insert:** ilagay sa dulo, tapos `siftUp` hanggang hindi na mas maliit sa parent.
- **extractMin:** kunin ang index 0, ilagay ang huling item sa 0, tapos `siftDown` hanggang hindi na mas malaki sa mga anak.
- Dahil kalahati lang ng taas ng tree ang nilalakbay, O(log n).

## 10. TopKSelector (`algo/TopKSelector.java`)
- Para makuha ang pinakamahusay na K na item nang hindi isina-sort lahat.
- Gumagamit ng min-heap na may sukat na K. Ang root nito ay ang **pinakamasama** sa K na napili.
- Para sa bawat item: kung hindi pa puno ang heap, idagdag; kung mas mahusay kaysa sa root, alisin ang root at idagdag ang bago.
- O(n log k). Kapag k = 10 at n = 10,000: mga 10,000 x 3.3 hakbang, kumpara sa 10,000 x 13.3 sa full sort.
- Ang comparator ay "mas mahusay = mas malaki". Ang resulta ay best-first.

## 11. JaccardSimilarity (`algo/JaccardSimilarity.java`)
- `J(A, B) = |A at B| / |A o B|`. Halimbawa: {fantasy, magic, young-adult} at {fantasy, magic, dragons} -> 2 / 4 = 0.5.
- Ang union ay `|A| + |B| - shared` (ibinabawas ang shared kasi dalawang beses nabilang).
- Dahil 15 tags lang ang max bawat libro, ayos na ang nested loop (O(t x t)).

## 12. TagCleaner (`util/TagCleaner.java`)
- Ang tags ng Goodbooks ay galing sa personal shelves ng users ("to-read", "favorites"). Kapag hindi tinanggal, magmumukhang magkatulad ang mga libro na walang kinalaman sa isa't isa.
- Hinahati ang tag sa mga salita; kapag may salita sa noise list (nasa HashTable), tinatanggihan. Sinusuri rin ang pinagdugtong na salita ("e-book" -> "ebook").
- **Limitasyon:** listahan ito na gawa namin; may mga tag na mali ang pagkakategorya. Pwedeng dagdagan.

## 13. DataLoader (`service/DataLoader.java`)
- Binabasa ang tatlong CSV. Hinahanap ang mga column sa **pangalan** ng header, kaya hindi nakadepende sa pagkakasunod.
- Hakbang: (1) books.csv -> Book list + HashTable na "goodreads id -> posisyon"; (2) tags.csv -> HashTable ng **kapaki-pakinabang** na tags lang; (3) book_tags.csv (mga 1M na row) -> bawat row ay dalawang O(1) lookup.
- Bawat libro ay may hanggang 15 pinaka-popular na tags (`Book.offerTag`): kapag puno na, papalitan ang pinakamababang count kung mas mataas ang bago.
- Sariling `parseCsvLine`: kaya ang `"Smith, Anna"` at `""` sa loob ng quotes. **Limitasyon:** hindi kaya ang field na tumutuloy sa susunod na linya.

## 14. RecommendService (`service/RecommendService.java`)
- **Inverted index:** HashTable na `tag -> listahan ng book ids`.
- **similarTo(book):** (1) kunin ang lahat ng libro na may kahit isang parehong tag (candidates); (2) i-score ang bawat isa gamit ang Jaccard; (3) TopKSelector para sa pinakamataas na K.
- **Bakit mabilis:** hindi inihahambing sa lahat ng 10,000, kundi sa mga candidate lang.
- **topByTag:** kunin ang listahan ng tag, tapos Top-N ayon sa rating (tie: dami ng ratings).
- **topTags:** pinakamaraming tag (gumagamit din ng TopKSelector).

## 15. SearchService (update)
- Dagdag: `findById` (diretso sa array, O(1)) at `findByIsbn` (HashTable, O(1) average; tinatanggal ang hyphens).

## 16. CLIMenu (`ui/CLIMenu.java`)
- Input at output ay ipinapasa (Scanner, PrintStream), kaya na-test ito gamit ang pekeng input.
- Walang logic sa DSA dito; tumatawag lang sa mga service. Ang "recent searches" ay SinglyLinkedList.

## 17. BenchmarkRunner (`benchmark/BenchmarkRunner.java`)
- Naghahambing ng aming structures laban sa "naive" na paraan sa 1,000 / 5,000 / 10,000 na gawa-gawang libro.
- May warm-up pass muna dahil mabagal ang unang takbo ng Java (JIT). Ang resulta ay nakadepende sa computer, kaya gamitin ang sarili ninyong numero.

## Buong daloy ng data (para sa defense)
`CSV files -> DataLoader (HashTable + TagCleaner) -> books (DynamicArray)`
`-> SearchService (Trie + ISBN HashTable)` at `RecommendService (tag HashTable)`
`-> CLIMenu -> user`
- Search: Trie DFS. Similar: HashTable + Jaccard + MinHeap. Top-N: HashTable + MinHeap. Sort: MergeSort. Recent searches: SinglyLinkedList.


---

# Batch 3: ang GUI (desktop application)

## 18. BookTableModel (`ui/BookTableModel.java`)
- Ito ang datos sa likod ng table. Hawak nito ang listahan ng libro (DynamicArray) at nagsa-sort gamit ang **SortService** (aming Merge Sort). **Hindi** ginagamit ang built-in na sorter ng JTable, kaya ang sorting na nakikita ay ang algorithm natin.
- May dagdag na "Similarity" column pagkatapos ng "Find similar". Ang mga score ay nasa **HashTable** (`book id -> score`), kaya hindi nagkakahalo kapag nag-sort.
- Walang window sa loob nito, kaya na-test ito nang walang screen (`BookTableModelTest`).

## 19. MainWindow (`ui/MainWindow.java`)
- Ang GUI na bersyon ng CLIMenu. Walang DSA logic dito; tumatawag lang sa parehong services.
- **Suggestions habang nagta-type:** bawat keystroke ay tumatawag sa `SearchService.autocomplete` (Trie). Pag pinili ang suggestion, papalitan ang huling salita at magse-search.
- **Click sa column header:** Title, Year, o Rating -> `BookTableModel.sortBy` -> MergeSort. Unang click ay ascending, ikalawa ay descending.
- **Find similar:** kunin ang napiling libro -> `RecommendService.similarTo`.
- **Top books by tag:** `RecommendService.topByTag`; ang listahan ng tag ay galing sa `topTags`.
- **Recent searches:** SinglyLinkedList (parehong gamit sa CLI).
- **Pag-load ng data:** sa `SwingWorker` (sa background) para hindi mag-freeze ang window.
- **Bakit hiwalay ang UI at logic?** Kaya napalitan namin ang CLI ng GUI nang hindi ginagalaw ang Trie, HashTable, at iba pa. Magandang sagot ito sa Q&A tungkol sa "modular design".

## 20. Main
- Walang argument: GUI. `--cli`: text menu. `--demo`: maliit na demo. Kung walang screen, text menu ang awtomatikong gagamitin.
- Hinahanap ang `data/sample` sa kasalukuyang folder, tapos sa tabi ng jar, para gumana kahit double-click lang.
