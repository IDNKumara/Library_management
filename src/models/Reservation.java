package models;

import java.time.LocalDateTime;

public class Reservation {
    private String reservationId;
    private String userId;
    private String bookId;
    private LocalDateTime reservationDate;
    private boolean isActive;
    
    public Reservation(String reservationId, String userId, String bookId) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.bookId = bookId;
        this.reservationDate = LocalDateTime.now();
        this.isActive = true;
    }
    
    // Getters and Setters
    public String getReservationId() { return reservationId; }
    public String getUserId() { return userId; }
    public String getBookId() { return bookId; }
    public LocalDateTime getReservationDate() { return reservationDate; }
    public boolean isActive() { return isActive; }
    
    public void setActive(boolean active) { isActive = active; }
}