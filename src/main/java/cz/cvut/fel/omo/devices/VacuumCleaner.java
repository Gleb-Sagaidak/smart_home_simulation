package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.states.IdleState;

public class VacuumCleaner extends AbstractDevice {
    public VacuumCleaner(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.TV);
        this.state = new IdleState();
    }
}