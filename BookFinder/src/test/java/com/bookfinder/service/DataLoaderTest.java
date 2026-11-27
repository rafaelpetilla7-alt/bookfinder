package com.bookfinder.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookfinder.ds.DynamicArray;
import com.bookfinder.model.Book;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class DataLoaderTest {

    private void write(Path dir, String name, String content) throws IOException {
        Files.write(new File(dir.toFile(), name).toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    private void writeSample(Path dir) throws IOException {
        write(dir, "books.csv",
            "book_id,goodreads_book_id,isbn,authors,original_publication_year,title,average_rating,ratings_count\n"
          + "1,100,111,\"Smith, Anna\",2008.0,\"Dust, Salt and Stars\",4.30,500\n"
          + "2,200,,Lee Park,,\"The \"\"Last\"\" Lantern\",3.80,50\n"
          + "3,300,333,Short Row\n");               // incomplete row: must be skipped
        write(dir, "tags.csv",
            "tag_id,tag_name\n0,fantasy\n1,to-read\n2,magic\n3,favorites\n");
        write(dir, "book_tags.csv",
            "goodreads_book_id,tag_id,count\n100,0,900\n100,1,99999\n100,2,500\n100,3,88888\n200,0,10\n999,0,5\n");
    }

    @Test
    void loadsBooksAndHandlesQuotedFields(@TempDir Path dir) throws IOException {
        writeSample(dir);
        DataLoader loader = new DataLoader();
        DynamicArray<Book> books = loader.load(dir.toString());

        assertEquals(2, books.size());
        assertEquals(1, loader.getSkippedRows());
        assertEquals("Dust, Salt and Stars", books.get(0).getTitle());   // comma inside quotes
        assertEquals("Smith, Anna", books.get(0).getAuthors());
        assertEquals("The \"Last\" Lantern", books.get(1).getTitle());   // doubled quotes
        assertEquals(2008, books.get(0).getPublicationYear());           // "2008.0" parsed
        assertEquals(0, books.get(1).getPublicationYear());              // blank year
        assertEquals(4.30, books.get(0).getAverageRating(), 1e-9);
        assertEquals(0, books.get(0).getId());
        assertEquals(1, books.get(1).getId());
    }

    @Test
    void removesNoisyTagsAndIgnoresUnknownBooks(@TempDir Path dir) throws IOException {
        writeSample(dir);
        DataLoader loader = new DataLoader();
        DynamicArray<Book> books = loader.load(dir.toString());

        DynamicArray<String> tags = books.get(0).getTags();
        assertEquals(2, tags.size());               // fantasy and magic only
        assertEquals("fantasy", tags.get(0));
        assertEquals("magic", tags.get(1));
        assertEquals(1, books.get(1).getTags().size());
        assertEquals(3, loader.getTagRowsUsed());   // 100-fantasy, 100-magic, 200-fantasy
    }

    @Test
    void keepsOnlyTheMostPopularTagsPerBook(@TempDir Path dir) throws IOException {
        write(dir, "books.csv", "goodreads_book_id,title,authors,average_rating\n1,Book,Author,4.0\n");
        StringBuilder tags = new StringBuilder("tag_id,tag_name\n");
        StringBuilder rows = new StringBuilder("goodreads_book_id,tag_id,count\n");
        for (int i = 0; i < 30; i++) {
            tags.append(i).append(",subject").append(i).append("\n");
            rows.append("1,").append(i).append(",").append(i + 1).append("\n"); // counts 1..30
        }
        write(dir, "tags.csv", tags.toString());
        write(dir, "book_tags.csv", rows.toString());

        Book book = new DataLoader().load(dir.toString()).get(0);
        assertEquals(DataLoader.MAX_TAGS_PER_BOOK, book.getTags().size());
        for (int i = 0; i < book.getTags().size(); i++) {
            String name = book.getTags().get(i);
            int number = Integer.parseInt(name.substring("subject".length()));
            assertTrue(number >= 15, name + " should be among the 15 most popular");
        }
    }

    @Test
    void missingFileThrows(@TempDir Path dir) {
        assertThrows(IOException.class, () -> new DataLoader().load(dir.toString()));
    }

    @Test
    void missingColumnThrows(@TempDir Path dir) throws IOException {
        write(dir, "books.csv", "wrong,header\n1,2\n");
        write(dir, "tags.csv", "tag_id,tag_name\n");
        write(dir, "book_tags.csv", "goodreads_book_id,tag_id,count\n");
        assertThrows(IOException.class, () -> new DataLoader().load(dir.toString()));
    }

    @Test
    void parseCsvLineHandlesQuotes() {
        String[] f = DataLoader.parseCsvLine("a,\"b,c\",\"say \"\"hi\"\"\",,d");
        assertEquals(5, f.length);
        assertEquals("b,c", f[1]);
        assertEquals("say \"hi\"", f[2]);
        assertEquals("", f[3]);
        assertEquals("d", f[4]);
    }
}
