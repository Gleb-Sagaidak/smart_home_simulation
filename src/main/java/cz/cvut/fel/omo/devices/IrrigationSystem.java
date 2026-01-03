package cz.cvut.fel.omo.devices;

public class IrrigationSystem extends AbstractDevice {
    public IrrigationSystem(String name, ConsumptionProfile consumption) {
        super(name, consumption, false);
    }
}