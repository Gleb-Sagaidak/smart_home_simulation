package cz.cvut.fel.omo.security;

import cz.cvut.fel.omo.devices.AbstractDevice;
import cz.cvut.fel.omo.devices.Action;
import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.devices.DeviceKind;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.people.Role;
import java.lang.reflect.Field;
import java.util.Objects;


public final class SecuredInteractionProxy {

    public static final String TURN_ON = "TURN_ON";
    public static final String TURN_OFF = "TURN_OFF";
    public static final String BREAK_DEVICE = "BREAK_DEVICE";
    public static final String REPAIR = "REPAIR";
    public static final String CONSUME = "CONSUME";

    private final AccessControlService access;

    public SecuredInteractionProxy(AccessControlService access) {
        this.access = Objects.requireNonNull(access, "access");
    }

    public void turnOn(Role role, DeviceKind deviceKind, Device device) {
        require(role, deviceKind, device);
        access.check(role, deviceKind, TURN_ON);
        device.turnOn();
    }

    public void turnOff(Role role, DeviceKind deviceKind, Device device) {
        require(role, deviceKind, device);
        access.check(role, deviceKind, TURN_OFF);
        device.turnOff();
    }

    public void breakDevice(Role role, DeviceKind deviceKind, Device device) {
        require(role, deviceKind, device);
        access.check(role, deviceKind, BREAK_DEVICE);
        device.breakDevice();
    }

    public void repair(Role role, DeviceKind deviceKind, Device device, Person by) {
        require(role, deviceKind, device);
        Objects.requireNonNull(by, "by");
        access.check(role, deviceKind, REPAIR);
        device.repair(by);
    }

    public double consume(Role role, DeviceKind deviceKind, Device device) {
        require(role, deviceKind, device);
        access.check(role, deviceKind, CONSUME);
        return device.consume();
    }

    public void perform(Role role, DeviceKind deviceKind, Device device, Action action, Person by) {
        require(role, deviceKind, device);
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(by, "by");

        access.check(role, deviceKind, action);

        Device root = unwrapDecorators(device);
        if (root instanceof AbstractDevice ad) {
            ad.perform(action, by);
            return;
        }

        throw new IllegalArgumentException(
                "Device does not support perform(Action, Person): " + root.getClass().getName()
        );
    }

    private static void require(Role role, DeviceKind deviceKind, Device device) {
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(deviceKind, "deviceKind");
        Objects.requireNonNull(device, "device");
    }

    private static Device unwrapDecorators(Device device) {
        Device current = device;

        while (true) {
            Field f = findField(current.getClass(), "decoratedDevice");
            if (f == null) return current;

            try {
                f.setAccessible(true);
                Object inner = f.get(current);
                if (inner instanceof Device innerDevice) {
                    current = innerDevice;
                    continue;
                }
                return current;
            } catch (IllegalAccessException e) {
                return current;
            }
        }
    }

    private static Field findField(Class<?> type, String fieldName) {
        Class<?> c = type;
        while (c != null) {
            try {
                return c.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }
}
