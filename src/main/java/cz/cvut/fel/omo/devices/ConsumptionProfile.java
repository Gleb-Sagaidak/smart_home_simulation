package cz.cvut.fel.omo.devices;
import java.util.Objects;

public final class ConsumptionProfile {

    private final ConsumptionType type;
    private final String unit;      // example "kWh", "l"
    private final double perTick;

    public ConsumptionProfile(ConsumptionType type, String unit, double perTick) {
        if (perTick < 0) {
            throw new IllegalArgumentException("perTick must be >= 0");
        }
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.unit = Objects.requireNonNull(unit, "unit must not be null");
        this.perTick = perTick;
    }

    public ConsumptionType getType() {
        return type;
    }

    public String getUnit() {
        return unit;
    }

    public double getPerTick() {
        return perTick;
    }

    @Override
    public String toString() {
        return "ConsumptionProfile{" +
                "type=" + type +
                ", unit='" + unit + '\'' +
                ", perTick=" + perTick +
                '}';
    }
}
