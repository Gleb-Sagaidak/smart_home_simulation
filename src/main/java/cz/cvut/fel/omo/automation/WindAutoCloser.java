package cz.cvut.fel.omo.automation;

import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.devices.Window;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.Visitable;
import cz.cvut.fel.omo.events.Event;
import cz.cvut.fel.omo.events.EventListener;
import cz.cvut.fel.omo.events.EventType;

import java.util.Objects;
import java.util.logging.Logger;

/**
 * Automatically closes all windows when {@link EventType#WIND_ALERT} occurs.
 * Acts as a safety mechanism to prevent damage during high winds.
 */
public final class WindAutoCloser implements EventListener {

    private static final Logger LOG = Logger.getLogger(WindAutoCloser.class.getName());

    private final House house;

    /**
     * @param house the house where windows should be managed.
     */
    public WindAutoCloser(House house) {
        this.house = Objects.requireNonNull(house, "house");
    }

    /**
     * Scans the house and closes every {@link Window} instance if the event is a wind alert.
     */
    @Override
    public void onEvent(Event event) {
        Objects.requireNonNull(event, "event");

        if (event.getEventType() != EventType.WIND_ALERT) {
            return;
        }

        int closed = 0;

        for (Visitable v : house) {
            if (v instanceof Room room) {
                for (Device device : room.getDevices()) {
                    if (device instanceof Window) {
                        device.turnOff(); // treat as "close"
                        closed++;
                    }
                }
            }
        }

        LOG.info("WIND_ALERT received -> closed windows: " + closed);
    }
    
}