package cz.cvut.fel.omo.devices;

public class AirPurifier extends AbstractDevice {
    public AirPurifier(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.AIR_PURIFIER);
    }
}