// Location: src/patterns/builder/BookBuilder.java

package patterns.builder;

import models.Book;
import java.util.ArrayList;
import java.util.List;

public class BookBuilder {
    private String bookId;
    private String title;
    private String author;
    private String category;
    private String isbn;
    private List<String> tags;
    private String feature;
    private String edition;
    
    public BookBuilder(String bookId, String title, String author) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.tags = new ArrayList<>();
        this.feature = "Standard";
    }
    
    public BookBuilder category(String category) {
        this.category = category;
        return this;
    }
    
    public BookBuilder isbn(String isbn) {
        this.isbn = isbn;
        return this;
    }
    
    public BookBuilder addTag(String tag) {
        this.tags.add(tag);
        return this;
    }
    
    public BookBuilder feature(String feature) {
        this.feature = feature;
        return this;
    }
    
    public BookBuilder edition(String edition) {
        this.edition = edition;
        return this;
    }
    
    public Book build() {
        Book book = new Book(bookId, title, author, category, isbn);
        book.setFeature(feature);
        book.setEdition(edition);
        for (String tag : tags) {
            book.addTag(tag);
        }
        return book;
    }
}