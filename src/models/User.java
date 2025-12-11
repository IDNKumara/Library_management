package models;

import java.util.ArrayList;
import java.util.List;
import patterns.strategy.FacultyFineStrategy;
import patterns.strategy.FineCalculationStrategy;
import patterns.strategy.GuestFineStrategy;
import patterns.strategy.StudentFineStrategy;

public class User {
    private String userId;
    private String name;
    private String email;
    private String contactNumber;
    private MembershipType membershipType;
    private List<String> borrowedBooks;
    private FineCalculationStrategy fineStrategy;
    private int borrowingLimit;
    private int borrowingDays;
    
    public enum MembershipType {
        STUDENT, FACULTY, GUEST
    }
    
    public User(String userId, String name, String email, String contactNumber, MembershipType type) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.contactNumber = contactNumber;
        this.membershipType = type;
        this.borrowedBooks = new ArrayList<>();
        setMembershipType(type);
    }
    
    public void setMembershipType(MembershipType type) {
        this.membershipType = type;
        switch(type) {
            case STUDENT:
                fineStrategy = new StudentFineStrategy();
                borrowingLimit = 5;
                borrowingDays = 14;
                break;
            case FACULTY:
                fineStrategy = new FacultyFineStrategy();
                borrowingLimit = 10;
                borrowingDays = 30;
                break;
            case GUEST:
                fineStrategy = new GuestFineStrategy();
                borrowingLimit = 2;
                borrowingDays = 7;
                break;
        }
    }
    
    public double calculateFine(int daysOverdue) {
        return fineStrategy.calculateFine(daysOverdue);
    }
    
    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getContactNumber() { return contactNumber; }
    public MembershipType getMembershipType() { return membershipType; }
    public List<String> getBorrowedBooks() { return borrowedBooks; }
    public int getBorrowingLimit() { return borrowingLimit; }
    public int getBorrowingDays() { return borrowingDays; }
    
    // Setters
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    
    public void addBorrowedBook(String bookId) { borrowedBooks.add(bookId); }
    public void removeBorrowedBook(String bookId) { borrowedBooks.remove(bookId); }
    public boolean canBorrowMore() { return borrowedBooks.size() < borrowingLimit; }
}