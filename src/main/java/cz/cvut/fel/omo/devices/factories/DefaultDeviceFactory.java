package cz.cvut.fel.omo.devices.factories;

import cz.cvut.fel.omo.devices.*;

/**
 * Standard implementation of the {@link DeviceFactory} interface.
 * <p>
 * This factory is responsible for creating instances of specific devices
 * (like Fridge, TV, etc.) based on the provided {@link DeviceKind}.
 * It also assigns a default {@link ConsumptionProfile} to each device
 * upon creation, defining whether it consumes electricity or water, and how much.
 * </p>
 */
public class DefaultDeviceFactory implements DeviceFactory {

    /**
     * Creates a device of the specified kind with the given name.
     * <p>
     * The device is created with a predefined consumption profile
     * appropriate for its type.
     *
     * @param kind the type of device to create
     * @param name the name of the device
     * @return a new device instance
     * @throws NullPointerException if kind or name is null
     */
    @Override
    public Device createDevice(DeviceKind kind, String name) {
        ConsumptionProfile profile = getProfile(kind);
        Device base = switch (kind) {
            case FRIDGE -> new Fridge(name, profile);
            case TV -> new TV(name, profile);
            case THERMOSTAT -> new Thermostat(name, profile);
            case VACUUM_CLEANER -> new VacuumCleaner(name, profile);
            case WINDOW -> new Window(name, profile);
            case DISH_WASHER -> new Dishwasher(name, profile);
            case IRRIGATION_SYSTEM -> new IrrigationSystem(name, profile);
            case AIR_PURIFIER -> new AirPurifier(name, profile);
        };

        Device d = base;
        d = new MeteringDecorator(d);
        return d;
    }

    /**
     * Helper method to generate a default consumption profile for a given device kind.
     * <p>
     * Defines values for:
     * <ul>
     * <li>{@link ConsumptionType#ELECTRICITY} (kWh) for electronics.</li>
     * <li>{@link ConsumptionType#WATER} (liters) for appliances like dishwashers.</li>
     * </ul>
     * </p>
     *
     * @param kind The type of device.
     * @return A pre-configured {@link ConsumptionProfile} for that device type.
     */
    private ConsumptionProfile getProfile(DeviceKind kind) {
        return switch (kind) {
            case FRIDGE -> new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 0.15);
            case TV -> new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 0.10);
            case VACUUM_CLEANER -> new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 0.05);
            case AIR_PURIFIER -> new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 0.03);
            case THERMOSTAT -> new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 0.01);

            case DISH_WASHER -> new ConsumptionProfile(ConsumptionType.WATER, "liters", 12.0);
            case IRRIGATION_SYSTEM -> new ConsumptionProfile(ConsumptionType.WATER, "liters", 20.0);
            case WINDOW -> new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 0.0);
        };
    }
}