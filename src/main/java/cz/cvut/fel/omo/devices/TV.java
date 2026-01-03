package cz.cvut.fel.omo.devices;

public class TV extends AbstractDevice {
    public TV(String name, ConsumptionProfile consumption) {
        super(name, consumption, false);
    }
}