package cz.cvut.fel.omo.events;

import java.util.List;

public interface EventStorage {
    void append(Event event);
    List<Event> getEvents();
    int size();
    void clear();
}
