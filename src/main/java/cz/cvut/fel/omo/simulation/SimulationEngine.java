package cz.cvut.fel.omo.simulation;

import cz.cvut.fel.omo.api.SmartHomeAPI;
import cz.cvut.fel.omo.devices.*;
import cz.cvut.fel.omo.devices.actions.TvAction;
import cz.cvut.fel.omo.devices.sports.SportEquipment;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.Visitable;
import cz.cvut.fel.omo.events.EventSource;
import cz.cvut.fel.omo.events.EventType;
import cz.cvut.fel.omo.events.Priority;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.people.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Day simulation (1440 ticks). Uses SmartHomeAPI.
 * On every tick generates random events via RandomEventGenerator.
 */
public final class SimulationEngine {

    public static final int TICKS_PER_DAY = 1440;

    private final SmartHomeAPI api;
    private final ActivityTracker tracker;
    private final Random random;
    private final RandomEventGenerator eventGenerator;

    public SimulationEngine(SmartHomeAPI api, ActivityTracker tracker) {
        this(api, tracker, System.nanoTime());
    }

    public SimulationEngine(SmartHomeAPI api, ActivityTracker tracker, long seed) {
        this.api = Objects.requireNonNull(api, "api");
        this.tracker = Objects.requireNonNull(tracker, "tracker");
        this.random = new Random(seed);
        this.eventGenerator = new RandomEventGenerator(api, this.random);
    }

    public RandomEventGenerator getEventGenerator() {
        return eventGenerator;
    }

    public void runOneDay() {
        runTicks(TICKS_PER_DAY);
    }

    public void runTicks(int ticks) {
        if (ticks < 0) throw new IllegalArgumentException("ticks must be >= 0");

        List<Person> people = collectPeople();
        List<Device> devices = collectDevices();

        for (int t = 0; t < ticks; t++) {
            eventGenerator.generateTickEvents();

            for (Person person : people) {
                simulatePersonTick(person, devices);
            }

            for (Device d : devices) {
                d.consume();
            }
        }
    }

    private void simulatePersonTick(Person person, List<Device> devices) {
        boolean chooseSport = random.nextBoolean();

        if (chooseSport) {
            if (tryUseSport(person)) return;
        }
        tryUseDevice(person, devices);
    }

    private boolean tryUseSport(Person person) {
        Optional<SportEquipment> acquired = api.tryAcquireSportEquipment(person);
        if (acquired.isEmpty()) return false;

        SportEquipment eq = acquired.get();
        try {
            tracker.recordSportUse(person, eq);
            return true;
        } finally {
            eq.release();
        }
    }

    private boolean tryUseDevice(Person person, List<Device> devices) {
        if (devices.isEmpty()) return false;

        Role role = person.getRole();

        int attempts = Math.min(10, devices.size());
        for (int i = 0; i < attempts; i++) {
            Device device = devices.get(random.nextInt(devices.size()));
            DeviceKind kind = resolveKind(device);

            if (device instanceof TV tv) {
                TvAction action = pickRandomTvAction();
                if (!api.isAllowed(role, kind, action)) continue;
                api.performAction(role, tv, action, person);
                tracker.recordDeviceAction(person, tv, action);
                return true;
            }

            if (device instanceof Fridge fridge) {
                if (!api.getAccessControl().isAllowed(role, DeviceKind.FRIDGE, DeviceAction.CONSUME)) continue;

                int amount = 1 + random.nextInt(3);
                fridge.takeFood(amount);
                tracker.recordDeviceAction(person, fridge, DeviceAction.CONSUME);

                if (!fridge.hasContent()) {
                    api.publishEvent(EventType.FRIDGE_EMPTY, EventSource.device(fridge.getId()), Priority.NORMAL);
                }
                return true;
            }

            boolean turnOn = random.nextBoolean();
            DeviceAction action = turnOn ? DeviceAction.TURN_ON : DeviceAction.TURN_OFF;
            if (!api.getAccessControl().isAllowed(role, kind, action)) continue;

            if (turnOn) {
                api.turnOnDevice(role, device);
                tracker.recordDeviceAction(person, device, DeviceAction.TURN_ON);
            } else {
                api.turnOffDevice(role, device);
                tracker.recordDeviceAction(person, device, DeviceAction.TURN_OFF);
            }
            return true;
        }

        return false;
    }

    private TvAction pickRandomTvAction() {
        TvAction[] values = TvAction.values();
        return values[random.nextInt(values.length)];
    }

    private List<Person> collectPeople() {
        List<Person> people = new ArrayList<>();
        for (Floor floor : api.getHouse().getFloors()) {
            for (Room room : floor.getRooms()) {
                people.addAll(room.getPeople());
            }
        }
        return people;
    }

    private List<Device> collectDevices() {
        List<Device> devices = new ArrayList<>();
        for (Visitable v : api.getHouse()) {
            if (v instanceof Room room) {
                devices.addAll(room.getDevices());
            }
        }
        return devices;
    }



    private static DeviceKind resolveKind(Device device) {
        if (device instanceof Fridge) return DeviceKind.FRIDGE;
        if (device instanceof TV) return DeviceKind.TV;
        if (device instanceof Thermostat) return DeviceKind.THERMOSTAT;
        if (device instanceof VacuumCleaner) return DeviceKind.VACUUM_CLEANER;
        if (device instanceof Window) return DeviceKind.WINDOW;
        if (device instanceof Dishwasher) return DeviceKind.DISH_WASHER;
        if (device instanceof IrrigationSystem) return DeviceKind.IRRIGATION_SYSTEM;
        if (device instanceof AirPurifier) return DeviceKind.AIR_PURIFIER;
        return DeviceKind.TV;
    }
}

