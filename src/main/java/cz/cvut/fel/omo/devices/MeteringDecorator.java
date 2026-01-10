package cz.cvut.fel.omo.devices;

public class MeteringDecorator extends DeviceDecorator {

    public MeteringDecorator(Device decoratedDevice) {
        super(decoratedDevice);
    }

    @Override
    public double getTotalConsumption() {
        return decoratedDevice.getTotalConsumption();
    }

    @Override
    public double consume() {
        double consumption = super.consume();
        if (consumption > 0) {
            System.out.println("[METER] Device '" + getName() + "' consumed " + consumption + " units.");
        }
        return consumption;
    }

}