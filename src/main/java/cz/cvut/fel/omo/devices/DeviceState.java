package cz.cvut.fel.omo.devices;

public interface DeviceState {
    void turnOn(AbstractDevice device);
    void turnOff(AbstractDevice device);
    void breakDevice(AbstractDevice device);
    void repair(AbstractDevice device);
    double consume(AbstractDevice device);
}