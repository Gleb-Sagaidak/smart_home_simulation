package cz.cvut.fel.omo.devices.states;

import cz.cvut.fel.omo.devices.AbstractDevice;
import cz.cvut.fel.omo.devices.DeviceState;

public class VacuumIdleState implements DeviceState {
    @Override
    public void turnOn(AbstractDevice device) {
        System.out.println(device.getName() + " starts cleaning.");
        device.changeState(new VacuumCleaningState());
    }

    @Override
    public void turnOff(AbstractDevice device) {
    }

    @Override
    public void breakDevice(AbstractDevice device) {
        device.changeState(new BrokenState());
    }

    @Override
    public void repair(AbstractDevice device) {}

    @Override
    public double consume(AbstractDevice device) { return 0.01; } // Зарядка

    @Override
    public String toString() { return "IDLE (Docked)"; }
}