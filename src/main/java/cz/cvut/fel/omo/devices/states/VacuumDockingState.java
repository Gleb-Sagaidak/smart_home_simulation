package cz.cvut.fel.omo.devices.states;

import cz.cvut.fel.omo.devices.AbstractDevice;
import cz.cvut.fel.omo.devices.DeviceState;

public class VacuumDockingState implements DeviceState {
    @Override
    public void turnOn(AbstractDevice device) {
        System.out.println("Resuming cleaning!");
        device.changeState(new VacuumCleaningState());
    }

    @Override
    public void turnOff(AbstractDevice device) {
        System.out.println("Docked safely.");
        device.changeState(new VacuumIdleState());
    }

    @Override
    public void breakDevice(AbstractDevice device) {
        device.changeState(new BrokenState());
    }

    @Override
    public void repair(AbstractDevice device) {}

    @Override
    public double consume(AbstractDevice device) {
        return device.getConsumptionProfile().getPerTick() * 0.5;
    }

    @Override
    public String toString() { return "DOCKING"; }
}