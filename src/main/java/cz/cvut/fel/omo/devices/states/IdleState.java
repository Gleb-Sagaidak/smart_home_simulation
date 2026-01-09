package cz.cvut.fel.omo.devices.states;

import cz.cvut.fel.omo.devices.AbstractDevice;
import cz.cvut.fel.omo.devices.DeviceState;
import cz.cvut.fel.omo.devices.VacuumCleaner;

public class IdleState implements DeviceState {

    @Override
    public void turnOn(AbstractDevice device) {
        if (device instanceof VacuumCleaner) {
            System.out.println(device.getName() + " starting cleaning...");
            device.changeState(new CleaningState());
        } else {
            System.out.println(device.getName() + " is now ON (Active).");
        }
    }

    @Override
    public void turnOff(AbstractDevice device) {
        System.out.println(device.getName() + " is already IDLE.");
    }

    @Override
    public void breakDevice(AbstractDevice device) {
        System.out.println(device.getName() + " broke down while IDLE!");
    }

    @Override
    public void repair(AbstractDevice device) {
        System.out.println("Device is operational.");
    }

    @Override
    public double consume(AbstractDevice device) {
        return device.getConsumptionProfile().getPerTick();
    }

    @Override
    public String toString() { return "IDLE"; }
}