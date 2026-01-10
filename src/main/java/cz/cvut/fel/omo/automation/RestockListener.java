package cz.cvut.fel.omo.automation;


import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.devices.Fridge;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.Visitable;
import cz.cvut.fel.omo.events.Event;
import cz.cvut.fel.omo.events.EventListener;
import cz.cvut.fel.omo.events.EventType;

import java.util.Objects;
import java.util.logging.Logger;

/**
 * Automates fridge restocking when {@link EventType#FRIDGE_EMPTY} occurs.
 * Scans the house and refills all detected fridges.
 */
public final class RestockListener implements EventListener {

    private static final Logger LOG = Logger.getLogger(RestockListener.class.getName());

    private final House house;
    private final int amount;

    /**
     * Creates listener with a default restock amount of 10.
     */
    public RestockListener(House house) {
        this(house, 10);
    }

    /**
     * @param amount quantity of food to add (must be > 0).
     */
    public RestockListener(House house, int amount) {
        this.house = Objects.requireNonNull(house, "house");
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");
        this.amount = amount;
    }

    /**
     * Restocks all fridges in the house if the event is {@link EventType#FRIDGE_EMPTY}.
     */
    @Override
    public void onEvent(Event event) {
        if (event == null || event.getEventType() != EventType.FRIDGE_EMPTY) return;

        int restocked = 0;

        for (Visitable v : house) {
            if (!(v instanceof Room room)) continue;

            for (Device d : room.getDevices()) {
                if (d instanceof Fridge fridge) {
                    fridge.restock(amount);
                    restocked++;
                }
            }
        }

        LOG.info("FRIDGE_EMPTY -> restocked fridges: " + restocked);
    }
}

