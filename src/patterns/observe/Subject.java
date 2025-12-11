// Location: src/patterns/observer/Subject.java

package patterns.observer;

import models.Notification;

public interface Subject {
    void attach(Observer observer);
    void detach(Observer observer);
    void notifyObservers(Notification notification);
}