package cz.cvut.fel.omo.events;

import java.util.List;

/**
 * Defines the contract for persisting and retrieving system events.
 */
public interface EventStorage {
    /**
     * Stores a new event in the log.
     */
    void append(Event event);
    /**
     * @return a read-only list of all recorded events.
     */
    List<Event> getEvents();
    int size();
    void clear();
}
