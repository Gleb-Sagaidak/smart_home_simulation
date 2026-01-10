package cz.cvut.fel.omo.devices;

public class Thermostat extends AbstractDevice {
    public Thermostat(String name, ConsumptionProfile consumption) {
        super(name, consumption, true, DeviceKind.THERMOSTAT);
    }
}