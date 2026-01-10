package cz.cvut.fel.omo;

import cz.cvut.fel.omo.automation.PowerOutageShutdown;
import cz.cvut.fel.omo.automation.RestockListener;
import cz.cvut.fel.omo.automation.WindAutoCloser;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.events.EventBus;
import cz.cvut.fel.omo.events.EventStorage;

/**
 * Utility class responsible for wiring up system components.
 * Configures the {@link EventBus} with standard automation listeners (Wind, Power, Restock)
 * and connects it to the event storage.
 */
public final class SmartHomeWiring {
    private SmartHomeWiring() {}

    /**
     * Creates and configures a new EventBus with default automation rules.
     *
     * @param house the house instance to control.
     * @param log   the storage where events should be persisted.
     * @return a fully configured {@link EventBus}.
     */
    public static EventBus createBus(House house, EventStorage log) {
        EventBus bus = new EventBus();
        bus.subscribe(log::append);
        bus.subscribe(new WindAutoCloser(house));
        bus.subscribe(new RestockListener(house));
        bus.subscribe(new PowerOutageShutdown(house));
        return bus;
    }
}

