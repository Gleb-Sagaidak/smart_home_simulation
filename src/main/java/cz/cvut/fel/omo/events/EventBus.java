package cz.cvut.fel.omo.events;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EventBus {
    private static final Logger LOG = Logger.getLogger(EventBus.class.getName());
    private final Set<EventListener> subscribers = new HashSet<>();

    public void subscribe(EventListener listener) {
        Objects.requireNonNull(listener, "listener");
        subscribers.add(listener);
    }
    public void unsubscribe(EventListener listener) {
        if (listener == null) return;
        subscribers.remove(listener);
    }
    public void publish(Event event) {
        Objects.requireNonNull(event, "event");
        for (EventListener listener : subscribers) {
            try {
                listener.onEvent(event);
            }catch (RuntimeException e) {
                LOG.log(Level.WARNING, "EventListener threw an exception while holding event" + event, e);
            }
        }
    }
    public int subsCount(){
        return subscribers.size();
    }
}

