package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.people.Person;

public class LoggingDecorator extends DeviceDecorator {

    public LoggingDecorator(Device decoratedDevice) {
        super(decoratedDevice);
    }

    @Override
    public double getTotalConsumption() {
        return decoratedDevice.getTotalConsumption();
    }

    @Override
    public void turnOn() {
        System.out.println("[LOG] Device '" + getName() + "' is turning ON...");
        super.turnOn();
        System.out.println("[LOG] ... '" + getName() + "' is now ON.");
    }

    @Override
    public void turnOff() {
        System.out.println("[LOG] Device '" + getName() + "' is turning OFF...");
        super.turnOff();
    }

    @Override
    public void repair(Person person) {
        System.out.println("[LOG] Repairing '" + getName() + "' by " + (person != null ? person.getName() : "Unknown"));
        super.repair(person);
    }
}