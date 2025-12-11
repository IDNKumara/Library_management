package models;

import java.util.ArrayList;
import java.util.List;
import patterns.state.AvailableState;
import patterns.state.BookState;

public class Book {
    private String bookId;
    private String title;
    private String author;
    private String category;
    private String isbn;
    private BookState state;
    private List<String> borrowedHistory;
    private List<String> tags;
    private String feature; // For Decorator Pattern
    private String edition;
    
    public Book(String bookId, String title, String author, String category, String isbn) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isbn = isbn;
        this.state = new AvailableState();
        this.borrowedHistory = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.feature = "Standard";
    }
    
    // Getters and Setters
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public String getIsbn() { return isbn; }
    public BookState getState() { return state; }
    public String getStateString() { return state.getStateName(); }
    public List<String> getBorrowedHistory() { return borrowedHistory; }
    public List<String> getTags() { return tags; }
    public String getFeature() { return feature; }
    public String getEdition() { return edition; }
    
    public void setState(BookState state) { this.state = state; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setCategory(String category) { this.category = category; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setFeature(String feature) { this.feature = feature; }
    public void setEdition(String edition) { this.edition = edition; }
    
    public void addTag(String tag) { tags.add(tag); }
    public void addToBorrowedHistory(String userId) { borrowedHistory.add(userId); }
    
    public boolean canBorrow() { return state.canBorrow(); }
    public boolean canReserve() { return state.canReserve(); }
    public boolean canReturn() { return state.canReturn(); }
}
