package cz.cvut.fel.omo.events;

@FunctionalInterface
public interface EventListener {
    void onEvent(Event event);
}
