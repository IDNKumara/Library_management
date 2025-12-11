// Location: src/services/LibraryService.java

package services;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import models.*;
import patterns.observer.*;
import patterns.state.*;

public class LibraryService {
    private Map<String, Book> books;
    private Map<String, User> users;
    private Map<String, BorrowRecord> borrowRecords;
    private Map<String, Reservation> reservations;
    private NotificationManager notificationManager;
    private int bookCounter;
    private int userCounter;
    private int recordCounter;
    private int reservationCounter;
    private int notificationCounter;
    
    public LibraryService() {
        books = new HashMap<>();
        users = new HashMap<>();
        borrowRecords = new HashMap<>();
        reservations = new HashMap<>();
        notificationManager = NotificationManager.getInstance();
        bookCounter = 1;
        userCounter = 1;
        recordCounter = 1;
        reservationCounter = 1;
        notificationCounter = 1;
        
        // Add sample data
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        // Add sample books
        addBook("Java Programming", "James Gosling", "Programming", "978-0134685991");
        addBook("Design Patterns", "Gang of Four", "Software Engineering", "978-0201633610");
        addBook("Clean Code", "Robert Martin", "Programming", "978-0132350884");
        addBook("Data Structures", "Mark Weiss", "Computer Science", "978-0132576277");
        addBook("Algorithms", "Robert Sedgewick", "Computer Science", "978-0321573513");
        
        // Add sample users
        addUser("John Doe", "john@email.com", "0771234567", User.MembershipType.STUDENT);
        addUser("Dr. Smith", "smith@email.com", "0779876543", User.MembershipType.FACULTY);
        addUser("Jane Guest", "jane@email.com", "0771112222", User.MembershipType.GUEST);
    }
    
    // Book Management
    public String addBook(String title, String author, String category, String isbn) {
        String bookId = "B" + String.format("%03d", bookCounter++);
        Book book = new Book(bookId, title, author, category, isbn);
        books.put(bookId, book);
        return bookId;
    }
    
    public boolean updateBook(String bookId, String title, String author, String category, String isbn) {
        Book book = books.get(bookId);
        if (book != null) {
            book.setTitle(title);
            book.setAuthor(author);
            book.setCategory(category);
            book.setIsbn(isbn);
            return true;
        }
        return false;
    }
    
    public boolean removeBook(String bookId) {
        Book book = books.get(bookId);
        if (book != null && book.getState() instanceof AvailableState) {
            books.remove(bookId);
            return true;
        }
        return false;
    }
    
    public Book getBook(String bookId) {
        return books.get(bookId);
    }
    
    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }
    
    public List<Book> searchBooks(String query) {
        String lowerQuery = query.toLowerCase();
        return books.values().stream()
            .filter(book -> book.getTitle().toLowerCase().contains(lowerQuery) ||
                          book.getAuthor().toLowerCase().contains(lowerQuery) ||
                          book.getCategory().toLowerCase().contains(lowerQuery))
            .collect(Collectors.toList());
    }
    
    // User Management
    public String addUser(String name, String email, String contactNumber, User.MembershipType type) {
        String userId = "U" + String.format("%03d", userCounter++);
        User user = new User(userId, name, email, contactNumber, type);
        users.put(userId, user);
        
        // Attach observer for notifications
        UserNotificationObserver observer = new UserNotificationObserver(userId);
        notificationManager.attachToUser(userId, observer);
        
        return userId;
    }
    
    public boolean updateUser(String userId, String name, String email, String contactNumber) {
        User user = users.get(userId);
        if (user != null) {
            user.setName(name);
            user.setEmail(email);
            user.setContactNumber(contactNumber);
            return true;
        }
        return false;
    }
    
    public User getUser(String userId) {
        return users.get(userId);
    }
    
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }
    
    public boolean removeUser(String userId) {
        User user = users.get(userId);
        if (user == null) {
            return false;
        }
        
        // Check if user has active borrowed books
        if (!user.getBorrowedBooks().isEmpty()) {
            return false;
        }
        
        // Check if user has active reservations
        List<Reservation> userReservations = getUserReservations(userId);
        if (!userReservations.isEmpty()) {
            // Cancel all active reservations before deleting
            for (Reservation reservation : userReservations) {
                if (reservation.isActive()) {
                    cancelReservation(reservation.getReservationId());
                }
            }
        }
        
        // Remove user
        users.remove(userId);
        
        // Detach observer
        notificationManager.detachFromUser(userId, null);
        
        return true;
    }
    
    // Borrowing Operations
    public String borrowBook(String userId, String bookId) {
        User user = users.get(userId);
        Book book = books.get(bookId);
        
        if (user == null || book == null) {
            return null;
        }
        
        if (!book.canBorrow()) {
            return null;
        }
        
        if (!user.canBorrowMore()) {
            return null;
        }
        
        String recordId = "R" + String.format("%03d", recordCounter++);
        LocalDate borrowDate = utils.DateSimulator.now();
        LocalDate dueDate = borrowDate.plusDays(user.getBorrowingDays());
        
        BorrowRecord record = new BorrowRecord(recordId, userId, bookId, borrowDate, dueDate);
        borrowRecords.put(recordId, record);
        
        book.setState(new BorrowedState());
        book.addToBorrowedHistory(userId);
        user.addBorrowedBook(bookId);
        
        // Send notification
        String message = "You have borrowed '" + book.getTitle() + "'. Due date: " + dueDate;
        sendNotification(userId, message, Notification.NotificationType.GENERAL);
        
        return recordId;
    }
    
    public boolean returnBook(String recordId) {
        BorrowRecord record = borrowRecords.get(recordId);
        if (record == null || record.isReturned()) {
            return false;
        }
        
        Book book = books.get(record.getBookId());
        User user = users.get(record.getUserId());
        
        if (book == null || user == null) {
            return false;
        }
        
        record.setReturnDate(utils.DateSimulator.now());
        
        // Calculate fine if overdue
        int daysOverdue = record.getDaysOverdue();
        if (daysOverdue > 0) {
            double fine = user.calculateFine(daysOverdue);
            record.setFine(fine);
            
            String message = "Book '" + book.getTitle() + "' returned late. Fine: LKR " + fine;
            sendNotification(user.getUserId(), message, Notification.NotificationType.OVERDUE_ALERT);
        }
        
        user.removeBorrowedBook(record.getBookId());
        
        // Check for reservations
        Reservation reservation = getActiveReservationForBook(record.getBookId());
        if (reservation != null) {
            book.setState(new ReservedState());
            String message = "Book '" + book.getTitle() + "' is now available for your reservation!";
            sendNotification(reservation.getUserId(), message, Notification.NotificationType.RESERVATION_AVAILABLE);
        } else {
            book.setState(new AvailableState());
        }
        
        return true;
    }
    
    // Reservation Operations
    public String reserveBook(String userId, String bookId) {
        User user = users.get(userId);
        Book book = books.get(bookId);
        
        if (user == null || book == null) {
            return null;
        }
        
        if (!book.canReserve()) {
            return null;
        }
        
        String reservationId = "RES" + String.format("%03d", reservationCounter++);
        Reservation reservation = new Reservation(reservationId, userId, bookId);
        reservations.put(reservationId, reservation);
        
        book.setState(new ReservedState());
        
        String message = "You have reserved '" + book.getTitle() + "'. You will be notified when available.";
        sendNotification(userId, message, Notification.NotificationType.GENERAL);
        
        return reservationId;
    }
    
    public boolean cancelReservation(String reservationId) {
        Reservation reservation = reservations.get(reservationId);
        if (reservation == null || !reservation.isActive()) {
            return false;
        }
        
        reservation.setActive(false);
        
        Book book = books.get(reservation.getBookId());
        if (book != null) {
            // Check if book should go back to borrowed or available
            BorrowRecord activeRecord = getActiveBorrowRecordForBook(book.getBookId());
            if (activeRecord != null) {
                book.setState(new BorrowedState());
            } else {
                book.setState(new AvailableState());
            }
        }
        
        return true;
    }
    
    private Reservation getActiveReservationForBook(String bookId) {
        return reservations.values().stream()
            .filter(r -> r.getBookId().equals(bookId) && r.isActive())
            .findFirst()
            .orElse(null);
    }
    
    private BorrowRecord getActiveBorrowRecordForBook(String bookId) {
        return borrowRecords.values().stream()
            .filter(r -> r.getBookId().equals(bookId) && !r.isReturned())
            .findFirst()
            .orElse(null);
    }
    
    public BorrowRecord getBorrowRecord(String recordId) {
        return borrowRecords.get(recordId);
    }
    
    public List<BorrowRecord> getAllBorrowRecords() {
        return new ArrayList<>(borrowRecords.values());
    }
    
    public List<BorrowRecord> getActiveBorrowRecords() {
        return borrowRecords.values().stream()
            .filter(r -> !r.isReturned())
            .collect(Collectors.toList());
    }
    
    public List<BorrowRecord> getUserBorrowRecords(String userId) {
        return borrowRecords.values().stream()
            .filter(r -> r.getUserId().equals(userId))
            .collect(Collectors.toList());
    }
    
    public List<Reservation> getUserReservations(String userId) {
        return reservations.values().stream()
            .filter(r -> r.getUserId().equals(userId) && r.isActive())
            .collect(Collectors.toList());
    }
    
    // Notification System
    private void sendNotification(String userId, String message, Notification.NotificationType type) {
        String notificationId = "N" + String.format("%03d", notificationCounter++);
        Notification notification = new Notification(notificationId, userId, message, type);
        notificationManager.notifyObservers(notification);
    }
    
    public void checkOverdueBooks() {
        for (BorrowRecord record : borrowRecords.values()) {
            if (!record.isReturned() && record.getDaysOverdue() > 0) {
                User user = users.get(record.getUserId());
                Book book = books.get(record.getBookId());
                
                if (user != null && book != null) {
                    int daysOverdue = record.getDaysOverdue();
                    double fine = user.calculateFine(daysOverdue);
                    String message = "OVERDUE: '" + book.getTitle() + "' is " + daysOverdue + 
                                   " days overdue. Fine: LKR " + fine;
                    sendNotification(user.getUserId(), message, Notification.NotificationType.OVERDUE_ALERT);
                }
            }
        }
    }
    
    public void checkDueDateReminders() {
        LocalDate tomorrow = utils.DateSimulator.now().plusDays(1);
        for (BorrowRecord record : borrowRecords.values()) {
            if (!record.isReturned() && record.getDueDate().equals(tomorrow)) {
                User user = users.get(record.getUserId());
                Book book = books.get(record.getBookId());
                
                if (user != null && book != null) {
                    String message = "REMINDER: '" + book.getTitle() + "' is due tomorrow!";
                    sendNotification(user.getUserId(), message, Notification.NotificationType.DUE_DATE_REMINDER);
                }
            }
        }
    }
    
    // Reports
    public Map<String, Integer> getMostBorrowedBooks() {
        Map<String, Integer> borrowCount = new HashMap<>();
        for (Book book : books.values()) {
            borrowCount.put(book.getTitle(), book.getBorrowedHistory().size());
        }
        return borrowCount.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(10)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }
    
    public Map<String, Integer> getActiveBorrowers() {
        Map<String, Integer> borrowCount = new HashMap<>();
        for (User user : users.values()) {
            if (!user.getBorrowedBooks().isEmpty()) {
                borrowCount.put(user.getName(), user.getBorrowedBooks().size());
            }
        }
        return borrowCount.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }
    
    public List<BorrowRecord> getOverdueRecords() {
        return borrowRecords.values().stream()
            .filter(r -> !r.isReturned() && r.getDaysOverdue() > 0)
            .sorted(Comparator.comparingInt(BorrowRecord::getDaysOverdue).reversed())
            .collect(Collectors.toList());
    }
}