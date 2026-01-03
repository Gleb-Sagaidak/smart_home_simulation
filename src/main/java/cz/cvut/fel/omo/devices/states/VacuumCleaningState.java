package cz.cvut.fel.omo.devices.states;

import cz.cvut.fel.omo.devices.AbstractDevice;
import cz.cvut.fel.omo.devices.DeviceState;

public class VacuumCleaningState implements DeviceState {
    @Override
    public void turnOn(AbstractDevice device) {
    }

    @Override
    public void turnOff(AbstractDevice device) {
        System.out.println(device.getName() + " returning to dock.");
        device.changeState(new VacuumDockingState());
    }

    @Override
    public void breakDevice(AbstractDevice device) {
        device.changeState(new BrokenState());
    }

    @Override
    public void repair(AbstractDevice device) {}

    @Override
    public double consume(AbstractDevice device) {
        return device.getConsumptionProfile().getPerTick();
    }

    @Override
    public String toString() { return "CLEANING"; }
}