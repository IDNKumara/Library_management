package patterns.observer;

import models.Notification;
import java.util.ArrayList;
import java.util.List;

public class UserNotificationObserver implements Observer {
    private String userId;
    private List<Notification> notifications;

    public UserNotificationObserver(String userId) {
        this.userId = userId;
        this.notifications = new ArrayList<>();
    }

    @Override
    public void update(Notification notification) {
        notifications.add(notification);
        System.out.println("Notification for user " + userId + ": " + notification.getMessage());
    }

    public List<Notification> getNotifications() {
        return new ArrayList<>(notifications);
    }

    public String getUserId() {
        return userId;
    }
}