package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.states.VacuumIdleState;

public class VacuumCleaner extends AbstractDevice {
    public VacuumCleaner(String name, ConsumptionProfile consumption) {
        super(name, consumption, false);
        this.state = new VacuumIdleState();
    }
}