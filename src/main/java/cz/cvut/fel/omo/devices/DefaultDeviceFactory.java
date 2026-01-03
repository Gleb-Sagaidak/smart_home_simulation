package cz.cvut.fel.omo.devices;

public class DefaultDeviceFactory implements DeviceFactory {

    @Override
    public Device createDevice(DeviceKind kind, String name) {
        ConsumptionProfile profile = getProfile(kind);
        return switch (kind) {
            case FRIDGE -> new Fridge(name, profile);
            case TV -> new TV(name, profile);
            case THERMOSTAT -> new Thermostat(name, profile);
            case VACUUM_CLEANER -> new VacuumCleaner(name, profile); // Важно: тут будет своя логика состояний
            case WINDOW -> new Window(name, profile);
            case DISH_WASHER -> new Dishwasher(name, profile);
            case IRRIGATION_SYSTEM -> new IrrigationSystem(name, profile);
            case AIR_PURIFIER -> new AirPurifier(name, profile);
        };
    }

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