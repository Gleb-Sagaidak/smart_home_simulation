package cz.cvut.fel.omo.devices;

public class Window extends AbstractDevice {
    public Window(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.WINDOW);
    }
}