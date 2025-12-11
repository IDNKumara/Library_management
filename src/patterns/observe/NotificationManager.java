// Location: src/patterns/observer/NotificationManager.java

package patterns.observer;

import models.Notification;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationManager implements Subject {
    private Map<String, List<Observer>> userObservers; // userId -> List of observers
    private static NotificationManager instance;

    private NotificationManager() {
        userObservers = new HashMap<>();
    }

    public static synchronized NotificationManager getInstance() {
        if (instance == null) {
            instance = new NotificationManager();
        }
        return instance;
    }

    @Override
    public void attach(Observer observer) {
        // This method attaches observer to all users (global observer)
        // For user-specific, use attachToUser
    }

    public void attachToUser(String userId, Observer observer) {
        userObservers.computeIfAbsent(userId, k -> new ArrayList<>()).add(observer);
    }

    @Override
    public void detach(Observer observer) {
        for (List<Observer> observers : userObservers.values()) {
            observers.remove(observer);
        }
    }

    public void detachFromUser(String userId, Observer observer) {
        List<Observer> observers = userObservers.get(userId);
        if (observers != null) {
            observers.remove(observer);
        }
    }

    @Override
    public void notifyObservers(Notification notification) {
        String userId = notification.getUserId();
        List<Observer> observers = userObservers.get(userId);
        if (observers != null) {
            for (Observer observer : observers) {
                observer.update(notification);
            }
        }
    }
}