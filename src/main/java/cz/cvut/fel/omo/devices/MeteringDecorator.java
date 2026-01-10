package cz.cvut.fel.omo.devices;

public class MeteringDecorator extends DeviceDecorator {

    private double totalConsumption = 0.0;


    public MeteringDecorator(Device decoratedDevice) {
        super(decoratedDevice);
    }

    @Override
    public double getTotalConsumption() {
        return totalConsumption;
    }

    @Override
    public double consume() {
        double used = decoratedDevice.consume();
        totalConsumption += used;
        return used;
    }

}