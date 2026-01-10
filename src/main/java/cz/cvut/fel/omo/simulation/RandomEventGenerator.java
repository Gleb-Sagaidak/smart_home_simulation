package cz.cvut.fel.omo.simulation;

import cz.cvut.fel.omo.api.SmartHomeAPI;
import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.devices.Fridge;
import cz.cvut.fel.omo.devices.Window;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.Visitable;
import cz.cvut.fel.omo.events.EventSource;
import cz.cvut.fel.omo.events.EventType;
import cz.cvut.fel.omo.events.Priority;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Generates random events during simulation.
 * Publishes events via SmartHomeAPI -> EventBus -> EventStorage (+ automation listeners).
 */
public final class RandomEventGenerator {

    private final SmartHomeAPI api;
    private final Random random;
    //Probabilities per tick
    private double pWindAlert = 0.002;
    private double pPowerOutage = 0.002;
    private double pBadAir = 0.0015;
    private double pTempWarning = 0.0015;
    private double pDeviceError = 0.0010;
    private double pLowBattery = 0.0005;
    private double pWindowOpened = 0.0010;
    private double pFridgeEmpty = 0.0015;

    public RandomEventGenerator(SmartHomeAPI api, Random random) {
        this.api = Objects.requireNonNull(api, "api");
        this.random = Objects.requireNonNull(random, "random");

        setProbabilities(0.002, 0.002, 0.0015, 0.0015, 0.0010, 0.0005, 0.0010, 0.0015);
    }

    /**
     * Sets all event probabilities at once with validation.
     *
     * @throws IllegalArgumentException if any probability is not in range [0, 1]
     */
    public void setProbabilities(double windAlert, double powerOutage, double badAir,
                                 double tempWarning, double deviceError, double lowBattery,
                                 double windowOpened, double fridgeEmpty) {
        this.pWindAlert = validateProbability(windAlert, "windAlert");
        this.pPowerOutage = validateProbability(powerOutage, "powerOutage");
        this.pBadAir = validateProbability(badAir, "badAir");
        this.pTempWarning = validateProbability(tempWarning, "tempWarning");
        this.pDeviceError = validateProbability(deviceError, "deviceError");
        this.pLowBattery = validateProbability(lowBattery, "lowBattery");
        this.pWindowOpened = validateProbability(windowOpened, "windowOpened");
        this.pFridgeEmpty = validateProbability(fridgeEmpty, "fridgeEmpty");
    }

    /**
     * Validates that a probability is in the valid range [0, 1].
     *
     * @param probability the probability to validate
     * @param name the name of the probability (for error messages)
     * @return the validated probability
     * @throws IllegalArgumentException if probability is not in [0, 1]
     */
    private static double validateProbability(double probability, String name) {
        if (probability < 0.0 || probability > 1.0) {
            throw new IllegalArgumentException(
                    name + " probability must be in range [0, 1], but was: " + probability);
        }
        if (Double.isNaN(probability)) {
            throw new IllegalArgumentException(name + " probability cannot be NaN");
        }
        return probability;
    }

    /** @return number of events published for this tick */
    public int generateTickEvents() {
        int published = 0;

        if (roll(pWindAlert)) {
            api.publishEvent(EventType.WIND_ALERT, EventSource.system(0), Priority.HIGH);
            published++;
        }

        if (roll(pPowerOutage)) {
            api.publishEvent(EventType.POWER_OUTAGE, EventSource.system(0), Priority.CRITICAL);
            published++;
        }

        if (roll(pBadAir)) {
            api.publishEvent(EventType.BAD_AIR_QUALITY, EventSource.system(0), Priority.HIGH);
            published++;
        }

        if (roll(pTempWarning)) {
            api.publishEvent(EventType.TEMPERATURE_WARNING, EventSource.system(0), Priority.NORMAL);
            published++;
        }

        if (roll(pDeviceError)) {
            Device d = pickAnyDevice();
            if (d != null) {
                api.publishEvent(EventType.DEVICE_ERROR, EventSource.device(d.getId()), Priority.HIGH);
                published++;
            }
        }

        if (roll(pLowBattery)) {
            Device d = pickAnyDevice();
            if (d != null) {
                api.publishEvent(EventType.LOW_BATTERY, EventSource.device(d.getId()), Priority.NORMAL);
                published++;
            }
        }

        if (roll(pWindowOpened)) {
            Window w = pickWindow();
            if (w != null) {
                api.publishEvent(EventType.WINDOW_OPENED, EventSource.device(w.getId()), Priority.LOW);
                published++;
            }
        }

        if (roll(pFridgeEmpty)) {
            Fridge f = pickFridge();
            if (f != null) {
                if (f.getStock() > 0) f.takeFood(f.getStock());
                api.publishEvent(EventType.FRIDGE_EMPTY, EventSource.device(f.getId()), Priority.NORMAL);
                published++;
            }
        }

        return published;
    }



    private boolean roll(double p) {
        return random.nextDouble() < p;
    }

    private static double clamp01(double p) {
        if (p < 0) return 0;
        if (p > 1) return 1;
        return p;
    }

    private Device pickAnyDevice() {
        List<Device> devices = new ArrayList<>();
        for (Visitable v : api.getHouse()) {
            if (v instanceof Room room) {
                devices.addAll(room.getDevices());
            }
        }
        if (devices.isEmpty()) return null;
        return devices.get(random.nextInt(devices.size()));
    }

    private Window pickWindow() {
        List<Window> windows = new ArrayList<>();
        for (Visitable v : api.getHouse()) {
            if (v instanceof Room room) {
                for (Device d : room.getDevices()) {
                    if (d instanceof Window w) windows.add(w);
                }
            }
        }
        if (windows.isEmpty()) return null;
        return windows.get(random.nextInt(windows.size()));
    }

    private Fridge pickFridge() {
        List<Fridge> fridges = new ArrayList<>();
        for (Visitable v : api.getHouse()) {
            if (v instanceof Room room) {
                for (Device d : room.getDevices()) {
                    if (d instanceof Fridge f) fridges.add(f);
                }
            }
        }
        if (fridges.isEmpty()) return null;
        return fridges.get(random.nextInt(fridges.size()));
    }
}
