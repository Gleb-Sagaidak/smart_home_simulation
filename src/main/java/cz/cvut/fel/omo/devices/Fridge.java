package cz.cvut.fel.omo.devices;

public class Fridge extends AbstractDevice {
    public Fridge(String name, ConsumptionProfile consumption) {
        super(name, consumption, true);
    }

    @Override
    public boolean hasContent() {
        return true;
    }
}