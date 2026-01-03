package cz.cvut.fel.omo.devices;

public interface DeviceFactory {
    Device createDevice(DeviceKind kind, String name);
}