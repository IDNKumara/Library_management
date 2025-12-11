package models;

import java.time.LocalDateTime;

public class Notification {
    private String notificationId;
    private String userId;
    private String message;
    private NotificationType type;
    private LocalDateTime timestamp;
    private boolean isRead;
    
    public enum NotificationType {
        DUE_DATE_REMINDER, OVERDUE_ALERT, RESERVATION_AVAILABLE, GENERAL
    }
    
    public Notification(String notificationId, String userId, String message, NotificationType type) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.message = message;
        this.type = type;
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
    }
    
    // Getters
    public String getNotificationId() { return notificationId; }
    public String getUserId() { return userId; }
    public String getMessage() { return message; }
    public NotificationType getType() { return type; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public boolean isRead() { return isRead; }
    
    public void markAsRead() { isRead = true; }
}