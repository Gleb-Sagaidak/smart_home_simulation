package cz.cvut.fel.omo.devices.states;

import cz.cvut.fel.omo.devices.AbstractDevice;
import cz.cvut.fel.omo.devices.DeviceState;

public class DockingState implements DeviceState {

    @Override
    public void turnOn(AbstractDevice device) {
        System.out.println("Resuming cleaning immediately!");
        device.changeState(new CleaningState());
    }

    @Override
    public void turnOff(AbstractDevice device) {
        System.out.println("Docked safely. Charging.");
        device.changeState(new IdleState());
    }

    @Override
    public void breakDevice(AbstractDevice device) {
        System.out.println(device.getName() + " broke down while DOCKING!");
        device.changeState(new IdleState());
    }

    @Override
    public void repair(AbstractDevice device) {
    }

    @Override
    public double consume(AbstractDevice device) {
        return device.getConsumptionProfile().getPerTick() * 0.5;
    }

    @Override
    public String toString() { return "DOCKING"; }
}