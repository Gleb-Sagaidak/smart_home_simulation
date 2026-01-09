package cz.cvut.fel.omo.api;

import cz.cvut.fel.omo.devices.*;
import cz.cvut.fel.omo.devices.sports.SportEquipment;
import cz.cvut.fel.omo.devices.sports.SportEquipmentPool;
import cz.cvut.fel.omo.domain.*;
import cz.cvut.fel.omo.events.*;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.people.Role;
import cz.cvut.fel.omo.reports.ReportContext;
import cz.cvut.fel.omo.reports.ReportService;
import cz.cvut.fel.omo.reports.ReportType;
import cz.cvut.fel.omo.security.AccessControlService;
import cz.cvut.fel.omo.security.AccessPolicy;
import cz.cvut.fel.omo.security.SecuredInteractionProxy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * Facade API for Smart Home simulation.
 * Provides high-level operations and coordinates all subsystems.
 */
public final class SmartHomeAPI {

    private final House house;
    private final EventBus eventBus;
    private final EventStorage eventStorage;
    private final DeviceFactory deviceFactory;
    private final SportEquipmentPool sportPool;
    private final AccessControlService accessControl;
    private final SecuredInteractionProxy securedProxy;
    private final ReportService reportService;

    public SmartHomeAPI(
            House house,
            EventBus eventBus,
            EventStorage eventStorage,
            DeviceFactory deviceFactory,
            SportEquipmentPool sportPool,
            AccessControlService accessControl
    ) {
        this.house = Objects.requireNonNull(house, "house");
        this.eventBus = Objects.requireNonNull(eventBus, "eventBus");
        this.eventStorage = Objects.requireNonNull(eventStorage, "eventStorage");
        this.deviceFactory = Objects.requireNonNull(deviceFactory, "deviceFactory");
        this.sportPool = Objects.requireNonNull(sportPool, "sportPool");
        this.accessControl = Objects.requireNonNull(accessControl, "accessControl");
        this.securedProxy = new SecuredInteractionProxy(accessControl);
        this.reportService = new ReportService();
    }

    public House getHouse() {
        return house;
    }

    public Floor addFloor(int level) {
        Floor floor = new Floor(level);
        house.addFloor(floor);
        return floor;
    }

    public Room addRoom(Floor floor, String name, RoomType type) {
        Room room = new Room(name, type, floor);
        floor.addRoom(room);
        return room;
    }


    public Device createDevice(DeviceKind kind, String name) {
        return deviceFactory.createDevice(kind, name);
    }

    public void addDeviceToRoom(Room room, Device device) {
        room.addDevice(device);
        device.subscribe(eventBus::publish);
    }

    public void turnOnDevice(Role role, Device device) {
        DeviceKind kind = inferDeviceKind(device);
        securedProxy.turnOn(role, kind, device);
    }

    public void turnOffDevice(Role role, Device device) {
        DeviceKind kind = inferDeviceKind(device);
        securedProxy.turnOff(role, kind, device);
    }

    public void repairDevice(Role role, Device device, Person by) {
        DeviceKind kind = inferDeviceKind(device);
        securedProxy.repair(role, kind, device, by);
    }

    public void performAction(Role role, Device device, Action action, Person by) {
        DeviceKind kind = inferDeviceKind(device);
        securedProxy.perform(role, kind, device, action, by);
    }


    public void addPersonToRoom(Room room, Person person) {
        room.addPerson(person);
    }


    public void addSportEquipment(SportEquipment equipment) {
        sportPool.add(equipment);
    }

    public Optional<SportEquipment> tryAcquireSportEquipment(Person person) {
        return sportPool.tryAcquireRandom(person);
    }

    public SportEquipmentPool getSportPool() {
        return sportPool;
    }


    public void publishEvent(Event event) {
        eventBus.publish(event);
    }

    public void publishEvent(EventType type, EventSource source, Priority priority) {
        Event event = Event.create(type, source, priority);
        eventBus.publish(event);
    }

    public EventStorage getEventStorage() {
        return eventStorage;
    }


    public Path generateReport(ReportType type, Path outputDir) throws IOException {
        ReportContext context = new ReportContext(house, eventStorage, outputDir);
        return reportService.generate(type, context);
    }

    public void generateAllReports(Path outputDir) throws IOException {
        for (ReportType type : ReportType.values()) {
            Path reportPath = generateReport(type, outputDir);
            System.out.println("Generated report: " + reportPath);
        }
    }


    public AccessControlService getAccessControl() {
        return accessControl;
    }

    public boolean isAllowed(Role role, DeviceKind kind, Action action) {
        return accessControl.isAllowed(role, kind, action);
    }


    public int getDeviceCount() {
        int count = 0;
        for (Visitable v : house) {
            if (v instanceof Room room) {
                count += room.getDevices().size();
            }
        }
        return count;
    }

    public int getPeopleCount() {
        int count = 0;
        for (Visitable v : house) {
            if (v instanceof Room room) {
                count += room.getPeople().size();
            }
        }
        return count;
    }

    public int getEventCount() {
        return eventStorage.size();
    }

    private DeviceKind inferDeviceKind(Device device) {
        String className = device.getClass().getSimpleName();
        return switch (className) {
            case "Fridge" -> DeviceKind.FRIDGE;
            case "TV" -> DeviceKind.TV;
            case "Thermostat" -> DeviceKind.THERMOSTAT;
            case "VacuumCleaner" -> DeviceKind.VACUUM_CLEANER;
            case "Window" -> DeviceKind.WINDOW;
            case "Dishwasher" -> DeviceKind.DISH_WASHER;
            case "IrrigationSystem" -> DeviceKind.IRRIGATION_SYSTEM;
            case "AirPurifier" -> DeviceKind.AIR_PURIFIER;
            default -> {
                if (device instanceof DeviceDecorator) {
                    throw new IllegalArgumentException(
                            "Cannot infer DeviceKind from decorated device. Please use direct device reference."
                    );
                }
                throw new IllegalArgumentException("Unknown device type: " + className);
            }
        };
    }
}