// Location: src/patterns/observer/Observer.java

package patterns.observer;

import models.Notification;

public interface Observer {
    void update(Notification notification);
}