package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.domain.Placeable;
import cz.cvut.fel.omo.domain.Visitable;
import cz.cvut.fel.omo.events.EventListener;

public interface Device extends Placeable, Visitable {
    long getId();

    String getName();

    boolean hasContent();

    ConsumptionProfile getConsumptionProfile();

    void subscribe(EventListener listener);

    DeviceState getState();
}