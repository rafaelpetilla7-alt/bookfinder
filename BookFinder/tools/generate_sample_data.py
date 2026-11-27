"""
Generates a SYNTHETIC (made-up) dataset in the same CSV format as Goodbooks-10k.

Why: the real dataset is large and must be downloaded and cited separately. This script lets the
team test the program and ship a small Sample Dataset without any personal or copyrighted data.
The titles, authors, ratings, and tags are random. Do NOT present them as real books.

Usage (from the project folder):
    python tools/generate_sample_data.py                       # 1,000 books -> data/sample
    python tools/generate_sample_data.py --books 10000 --out data/full --extra-tags 90
"""
import argparse
import csv
import os
import random

TITLE_WORDS = ["Silent", "Golden", "River", "Winter", "Lantern", "Garden", "Shadow", "Harbor", "Echo",
               "Atlas", "Ember", "Orchard", "Tide", "Compass", "Meadow", "Cipher", "Falcon", "Marble",
               "Harvest", "Voyage", "Mirror", "Summit", "Thread", "Whisper", "Canyon", "Beacon", "Willow",
               "Quarry", "Lighthouse", "Monsoon", "Paper", "Crown", "Island", "Signal", "Valley", "Frost"]
TITLE_NOUNS = ["Letters", "Kingdom", "Machine", "Daughters", "Archive", "Season", "Map", "Orchestra",
               "Secret", "Road", "Library", "Promise", "Engine", "Circus", "Chronicle", "Hour", "Code",
               "Festival", "Fortress", "Journey"]
FIRST = ["Alma", "Ben", "Cora", "Dante", "Elena", "Felix", "Gia", "Hugo", "Iris", "Jon", "Kira", "Leo",
         "Mara", "Nico", "Opal", "Pablo", "Quinn", "Rosa", "Sam", "Tala", "Uri", "Vera", "Wes", "Yara", "Zane"]
LAST = ["Alvarez", "Brooks", "Castillo", "Dalton", "Evers", "Fontana", "Garcia", "Hale", "Ibarra", "Jensen",
        "Kane", "Lopez", "Mendoza", "Nolan", "Ortega", "Park", "Quintero", "Reyes", "Santos", "Tan",
        "Underhill", "Villanueva", "Walsh", "Young", "Zamora"]
# Genre clusters: each book picks 1-2 clusters and gets 3-6 tags from them
CLUSTERS = {
    "fantasy": ["fantasy", "magic", "dragons", "epic-fantasy", "young-adult", "adventure", "mythology"],
    "scifi": ["science-fiction", "dystopian", "space", "aliens", "technology", "adventure", "futuristic"],
    "romance": ["romance", "contemporary", "love-story", "chick-lit", "drama", "historical-romance"],
    "mystery": ["mystery", "thriller", "crime", "detective", "suspense", "psychological-thriller"],
    "historical": ["historical-fiction", "history", "war", "classics", "biography", "politics"],
    "nonfiction": ["non-fiction", "self-help", "psychology", "science", "business", "philosophy", "memoir"],
    "horror": ["horror", "paranormal", "gothic", "supernatural", "vampires", "ghosts"],
    "literary": ["classics", "literary-fiction", "poetry", "drama", "humor", "short-stories", "philosophy"],
}
NOISE_TAGS = ["to-read", "favorites", "currently-reading", "owned", "kindle", "books-i-own", "default",
              "my-library", "2014-reads", "e-book", "audiobook", "wish-list", "dnf", "re-read", "2015"]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--books", type=int, default=1000)
    ap.add_argument("--out", default="data/sample")
    ap.add_argument("--extra-tags", type=int, default=12, help="noisy tag rows per book")
    ap.add_argument("--seed", type=int, default=2026)
    args = ap.parse_args()
    rnd = random.Random(args.seed)
    os.makedirs(args.out, exist_ok=True)

    # ---- tags.csv: subject tags first, then noise tags ----
    subject_tags = sorted({t for tags in CLUSTERS.values() for t in tags})
    all_tags = subject_tags + NOISE_TAGS
    tag_id = {name: i for i, name in enumerate(all_tags)}
    with open(os.path.join(args.out, "tags.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["tag_id", "tag_name"])
        for name in all_tags:
            w.writerow([tag_id[name], name])

    # ---- books.csv (same columns as Goodbooks-10k) ----
    header = ["book_id", "goodreads_book_id", "best_book_id", "work_id", "books_count", "isbn", "isbn13",
              "authors", "original_publication_year", "original_title", "title", "language_code",
              "average_rating", "ratings_count", "work_ratings_count", "work_text_reviews_count",
              "ratings_1", "ratings_2", "ratings_3", "ratings_4", "ratings_5", "image_url", "small_image_url"]
    book_tag_rows = []
    with open(os.path.join(args.out, "books.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(header)
        for i in range(1, args.books + 1):
            gid = 100000 + i * 7
            title = f"{rnd.choice(TITLE_WORDS)} {rnd.choice(TITLE_NOUNS)}"
            r = rnd.random()
            if r < 0.06:
                title = f"{title}, Part {rnd.randint(1, 3)}"            # a comma inside a quoted field
            elif r < 0.10:
                title = f'The "{rnd.choice(TITLE_WORDS)}" {rnd.choice(TITLE_NOUNS)}'  # quotes inside a field
            elif r < 0.35:
                title = f"{title} ({rnd.choice(TITLE_WORDS)} Series, #{rnd.randint(1, 4)})"
            authors = f"{rnd.choice(FIRST)} {rnd.choice(LAST)}"
            if rnd.random() < 0.2:
                authors += f", {rnd.choice(FIRST)} {rnd.choice(LAST)}"
            isbn = "" if rnd.random() < 0.05 else str(rnd.randint(1_000_000_000, 1_999_999_999))
            year = "" if rnd.random() < 0.04 else f"{float(rnd.randint(1850, 2020))}"
            rating = round(rnd.uniform(2.8, 4.8), 2)
            count = rnd.randint(500, 3_000_000)
            w.writerow([i, gid, gid, gid + 1, rnd.randint(1, 300), isbn, "", authors, year, title, title,
                        "eng", rating, count, count, rnd.randint(10, 5000), 0, 0, 0, 0, 0, "", ""])

            # subject tags from 1-2 clusters
            clusters = rnd.sample(list(CLUSTERS), rnd.choice([1, 2]))
            pool = sorted({t for c in clusters for t in CLUSTERS[c]})
            for t in rnd.sample(pool, min(len(pool), rnd.randint(3, 6))):
                book_tag_rows.append([gid, tag_id[t], rnd.randint(50, 20000)])
            # noisy shelf tags with BIG counts (so cleaning really matters)
            for t in rnd.sample(NOISE_TAGS, min(len(NOISE_TAGS), args.extra_tags)):
                book_tag_rows.append([gid, tag_id[t], rnd.randint(20000, 150000)])

    rnd.shuffle(book_tag_rows)
    with open(os.path.join(args.out, "book_tags.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["goodreads_book_id", "tag_id", "count"])
        w.writerows(book_tag_rows)
    print(f"Wrote {args.books} books and {len(book_tag_rows)} book-tag rows to {args.out}")


if __name__ == "__main__":
    main()
