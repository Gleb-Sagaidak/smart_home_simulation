package cz.cvut.fel.omo.events;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Thread-safe event storage backed by a concurrent queue.
 */
public class InMemoryLog implements EventStorage {
    private final Queue<Event> events = new ConcurrentLinkedQueue<>();
    @Override
    public void append(Event event) {
        Objects.requireNonNull(event, "event");
        events.add(event);
    }

    @Override
    public List<Event> getEvents() {
        return Collections.unmodifiableList(new ArrayList<>(events));
    }

    @Override
    public int size() {
        return events.size();
    }

    @Override
    public void clear() {
        events.clear();
    }
}


