package com.bookfinder.util;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.ds.HashTable;

/**
 * Filters noisy tags. The Goodbooks-10k tags come from users' personal shelves, so many are not
 * subjects at all ("to-read", "favorites", "currently-reading", "owned", "kindle", ...).
 * These would make unrelated books look similar, so we remove them before computing similarity.
 *
 * Rule: split the tag into words (on '-' and '_'). If ANY word is in the noise list (or all the
 * words glued together are, like "e-book" -> "ebook"), the tag is rejected. Very short tags and tags that are only digits are rejected too.
 *
 * The noise list is stored in our own HashTable, so each check is O(1) on average.
 *
 * Complexity: O(len) per tag (length of the tag text).
 */
public class TagCleaner {

    private static final String[] NOISE_WORDS = {
        "read", "reads", "reading", "reread", "rereads", "unread", "tbr", "currently",
        "favorite", "favorites", "favourite", "favourites", "fav", "favs",
        "own", "owned", "owns", "my", "mine",
        "kindle", "nook", "ebook", "ebooks", "ibooks", "audible", "audio", "audiobook", "audiobooks",
        "library", "libraries", "shelf", "shelves", "bookshelf", "club",
        "wishlist", "wish", "buy", "bought", "borrowed", "default",
        "abandoned", "dnf", "unfinished", "finished", "owned-books"
    };

    private static final HashTable<String, Boolean> NOISE = new HashTable<>();

    static {
        for (int i = 0; i < NOISE_WORDS.length; i++) {
            NOISE.put(NOISE_WORDS[i], Boolean.TRUE);
        }
    }

    private TagCleaner() {
    }

    /** Lowercase, trim, and use '-' instead of spaces: "Science Fiction" becomes "science-fiction". */
    public static String normalize(String tag) {
        if (tag == null) {
            return "";
        }
        return tag.trim().toLowerCase().replace(' ', '-');
    }

    /** True if the tag looks like a real subject/genre and not a personal shelf label. */
    public static boolean isUsefulTag(String tag) {
        String t = normalize(tag);
        if (t.length() < 3) {
            return false;
        }
        if (isAllDigits(t)) {
            return false;
        }
        DynamicArray<String> words = splitWords(t);
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < words.size(); i++) {
            if (NOISE.containsKey(words.get(i))) {
                return false;
            }
            joined.append(words.get(i));
        }
        // Also check the words glued together: "e-book" -> "ebook", "wish-list" -> "wishlist".
        return !NOISE.containsKey(joined.toString());
    }

    private static boolean isAllDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Splits on '-' and '_' (we do it by hand to avoid regex overhead on a million rows). */
    private static DynamicArray<String> splitWords(String text) {
        DynamicArray<String> words = new DynamicArray<>();
        int start = 0;
        for (int i = 0; i <= text.length(); i++) {
            if (i == text.length() || text.charAt(i) == '-' || text.charAt(i) == '_') {
                if (i > start) {
                    words.add(text.substring(start, i));
                }
                start = i + 1;
            }
        }
        return words;
    }
}
