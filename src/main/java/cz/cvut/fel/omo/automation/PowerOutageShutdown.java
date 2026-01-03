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

public final class PowerOutageShutdown implements EventListener {

    private static final Logger LOG = Logger.getLogger(PowerOutageShutdown.class.getName());
    private final House house;

    public PowerOutageShutdown(House house) {
        this.house = Objects.requireNonNull(house, "house");
    }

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