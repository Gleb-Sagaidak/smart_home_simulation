package cz.cvut.fel.omo.devices.states;

import cz.cvut.fel.omo.devices.AbstractDevice;
import cz.cvut.fel.omo.devices.DeviceState;

public class CleaningState implements DeviceState {

    @Override
    public void turnOn(AbstractDevice device) {
        System.out.println(device.getName() + " is already cleaning.");
    }

    @Override
    public void turnOff(AbstractDevice device) {
        System.out.println(device.getName() + " stopping cleaning, returning to dock.");
        device.changeState(new DockingState());
    }

    @Override
    public void breakDevice(AbstractDevice device) {
        System.out.println(device.getName() + " broke down during CLEANING!");
        device.changeState(new IdleState());
    }

    @Override
    public void repair(AbstractDevice device) {
    }

    @Override
    public double consume(AbstractDevice device) {
        return device.getConsumptionProfile().getPerTick();
    }

    @Override
    public String toString() { return "CLEANING"; }
}