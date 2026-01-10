package cz.cvut.fel.omo.security;

import cz.cvut.fel.omo.devices.*;
import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.people.Role;
import java.util.Objects;


public final class SecuredInteractionProxy {

    private final AccessControlService access;

    public SecuredInteractionProxy(AccessControlService access) {
        this.access = Objects.requireNonNull(access, "access");
    }

    public void turnOn(Role role, DeviceKind deviceKind, Device device) {
        require(role, deviceKind, device);
        access.check(role, deviceKind, DeviceAction.TURN_ON);
        device.turnOn();
    }

    public void turnOff(Role role, DeviceKind deviceKind, Device device) {
        require(role, deviceKind, device);
        access.check(role, deviceKind, DeviceAction.TURN_OFF);
        device.turnOff();
    }

    public void breakDevice(Role role, DeviceKind deviceKind, Device device) {
        require(role, deviceKind, device);
        access.check(role, deviceKind, DeviceAction.BREAK_DEVICE);
        device.breakDevice();
    }

    public void repair(Role role, DeviceKind deviceKind, Device device, Person by) {
        require(role, deviceKind, device);
        Objects.requireNonNull(by, "by");
        access.check(role, deviceKind, DeviceAction.REPAIR);
        device.repair(by);
    }

    public double consume(Role role, DeviceKind deviceKind, Device device) {
        require(role, deviceKind, device);
        access.check(role, deviceKind, DeviceAction.CONSUME);
        return device.consume();
    }

    public void perform(Role role, DeviceKind deviceKind, Device device, Action action, Person by) {
        require(role, deviceKind, device);
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(by, "by");

        access.check(role, deviceKind, action);
        device.perform(action, by);
    }

    private static void require(Role role, DeviceKind deviceKind, Device device) {
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(deviceKind, "deviceKind");
        Objects.requireNonNull(device, "device");
    }

    private static Device unwrapDecorators(Device device) {
        Device current = device;
        while (current instanceof DeviceDecorator decorator) {
            current = decorator.getDecoratedDevice();
        }
        return current;
    }
}
