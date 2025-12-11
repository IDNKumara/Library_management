package models;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import utils.DateSimulator;

public class BorrowRecord {
    private String recordId;
    private String userId;
    private String bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fine;
    private boolean isReturned;
    
    public BorrowRecord(String recordId, String userId, String bookId, LocalDate borrowDate, LocalDate dueDate) {
        this.recordId = recordId;
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.isReturned = false;
        this.fine = 0.0;
    }
    
    public int getDaysOverdue() {
        LocalDate compareDate = isReturned ? returnDate : DateSimulator.now();
        long days = ChronoUnit.DAYS.between(dueDate, compareDate);
        return days > 0 ? (int) days : 0;
    }
    
    // Getters and Setters
    public String getRecordId() { return recordId; }
    public String getUserId() { return userId; }
    public String getBookId() { return bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFine() { return fine; }
    public boolean isReturned() { return isReturned; }
    
    public void setReturnDate(LocalDate returnDate) { 
        this.returnDate = returnDate;
        this.isReturned = true;
    }
    public void setFine(double fine) { this.fine = fine; }
}