package cz.cvut.fel.omo.automation;

import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.Visitable;
import cz.cvut.fel.omo.events.Event;
import cz.cvut.fel.omo.events.EventListener;
import cz.cvut.fel.omo.events.EventType;

import java.util.Objects;
import java.util.logging.Logger;

/**
 * Automation handler responsible for managing devices during a power outage.
 * <p>
 * This listener acts as a safety mechanism. When a {@link EventType#POWER_OUTAGE} event occurs,
 * it iterates through the entire {@link House} structure and turns off all devices
 * that are marked as non-essential (i.e., where {@code device.isEssential()} returns {@code false}).
 * </p>
 * <p>
 * Essential devices (like Fridge) remain unaffected.
 * </p>
 */
public final class PowerOutageShutdown implements EventListener {

    private static final Logger LOG = Logger.getLogger(PowerOutageShutdown.class.getName());
    private final House house;

    /**
     * Creates a new automation handler for power outages.
     *
     * @param house the {@link House} instance containing the devices to be managed.
     * @throws NullPointerException if {@code house} is null.
     */
    public PowerOutageShutdown(House house) {
        this.house = Objects.requireNonNull(house, "house");
    }

    /**
     * Handles incoming system events.
     * <p>
     * Specifically listens for {@link EventType#POWER_OUTAGE}. When detected:
     * <ol>
     * <li>Iterates through all visitable components (Rooms) in the House.</li>
     * <li>Checks every device in each room.</li>
     * <li>Turns off the device if it is NOT essential.</li>
     * <li>Logs the total count of devices turned off.</li>
     * </ol>
     * If the event is null or of a different type, the method returns immediately.
     *
     * @param event the event to process.
     */
    @Override
    public void onEvent(Event event) {
        if (event == null || event.getEventType() != EventType.POWER_OUTAGE) return;

        int turnedOff = 0;

        for (Visitable v : house) {
            if (!(v instanceof Room room)) continue;

            for (Device device : room.getDevices()) {
                if (!device.isEssential()) {
                    device.turnOff();
                    turnedOff++;
                }
            }
        }

        LOG.info("POWER_OUTAGE -> turned off non-essential devices: " + turnedOff);
    }
}