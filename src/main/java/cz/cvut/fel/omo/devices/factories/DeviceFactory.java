package cz.cvut.fel.omo.devices.factories;

import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.devices.DeviceKind;

public interface DeviceFactory {
    Device createDevice(DeviceKind kind, String name);
}