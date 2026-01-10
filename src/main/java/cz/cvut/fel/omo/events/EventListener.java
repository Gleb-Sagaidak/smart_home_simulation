package cz.cvut.fel.omo.events;

/**
 * Functional interface for objects that want to subscribe to and handle system events.
 */
@FunctionalInterface
public interface EventListener {
    /**
     * Invoked when an event is published to the bus.
     * @param event the event to process.
     */
    void onEvent(Event event);
}
