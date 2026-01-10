package cz.cvut.fel.omo.devices;

public class Dishwasher extends AbstractDevice {
    public Dishwasher(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.DISH_WASHER);
    }
}