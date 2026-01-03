package cz.cvut.fel.omo.devices;

public class DefaultDeviceFactory implements DeviceFactory {

    @Override
    public Device createDevice(DeviceKind kind, String name) {
        ConsumptionProfile profile = getProfile(kind);
        boolean isEssential = isEssential(kind);

        return new AbstractDevice(name, profile, isEssential) {
            @Override
            public String toString() {
                return kind + " (" + name + ")";
            }
        };
    }

    private boolean isEssential(DeviceKind kind) {
        return kind == DeviceKind.FRIDGE || kind == DeviceKind.THERMOSTAT;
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