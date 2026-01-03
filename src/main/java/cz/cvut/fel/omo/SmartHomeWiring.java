package cz.cvut.fel.omo;

import cz.cvut.fel.omo.automation.PowerOutageShutdown;
import cz.cvut.fel.omo.automation.RestockListener;
import cz.cvut.fel.omo.automation.WindAutoCloser;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.events.EventBus;
import cz.cvut.fel.omo.events.EventStorage;

public final class SmartHomeWiring {
    private SmartHomeWiring() {}

    public static EventBus createBus(House house, EventStorage log) {
        EventBus bus = new EventBus();
        bus.subscribe(log::append);
        bus.subscribe(new WindAutoCloser(house));
        bus.subscribe(new RestockListener(house));
        bus.subscribe(new PowerOutageShutdown(house));
        return bus;
    }
}

