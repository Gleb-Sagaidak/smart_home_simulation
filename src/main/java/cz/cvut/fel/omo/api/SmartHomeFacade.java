package cz.cvut.fel.omo.api;

import cz.cvut.fel.omo.SmartHomeWiring;
import cz.cvut.fel.omo.devices.factories.DefaultDeviceFactory;
import cz.cvut.fel.omo.devices.factories.DeviceFactory;
import cz.cvut.fel.omo.devices.sports.SportEquipmentPool;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.events.EventBus;
import cz.cvut.fel.omo.events.EventStorage;
import cz.cvut.fel.omo.events.InMemoryLog;
import cz.cvut.fel.omo.security.AccessControlService;
import cz.cvut.fel.omo.security.AccessPolicy;

/**
 * Factory for creating fully configured SmartHomeAPI instances.
 */
public final class SmartHomeFacade {

    private SmartHomeFacade() {}

    /**
     * Creates a SmartHomeAPI with default configuration.
     */
    public static SmartHomeAPI createDefault() {
        return create(new House(), createDefaultAccessPolicy());
    }

    /**
     * Creates a SmartHomeAPI with custom house and access policy.
     */
    public static SmartHomeAPI create(House house, AccessPolicy accessPolicy) {
        EventStorage eventStorage = new InMemoryLog();
        EventBus eventBus = SmartHomeWiring.createBus(house, eventStorage);
        DeviceFactory deviceFactory = new DefaultDeviceFactory();
        SportEquipmentPool sportPool = new SportEquipmentPool();
        AccessControlService accessControl = new AccessControlService(accessPolicy);

        return new SmartHomeAPI(
                house,
                eventBus,
                eventStorage,
                deviceFactory,
                sportPool,
                accessControl
        );
    }

    /**
     * Creates default access policy with reasonable permissions.
     */
    public static AccessPolicy createDefaultAccessPolicy() {
        AccessPolicy policy = new AccessPolicy();

        policy.allowAll(cz.cvut.fel.omo.people.Role.MOTHER, cz.cvut.fel.omo.devices.DeviceKind.FRIDGE);
        policy.allowAll(cz.cvut.fel.omo.people.Role.MOTHER, cz.cvut.fel.omo.devices.DeviceKind.TV);
        policy.allowAll(cz.cvut.fel.omo.people.Role.MOTHER, cz.cvut.fel.omo.devices.DeviceKind.THERMOSTAT);
        policy.allowAll(cz.cvut.fel.omo.people.Role.MOTHER, cz.cvut.fel.omo.devices.DeviceKind.VACUUM_CLEANER);
        policy.allowAll(cz.cvut.fel.omo.people.Role.MOTHER, cz.cvut.fel.omo.devices.DeviceKind.DISH_WASHER);
        policy.allowAll(cz.cvut.fel.omo.people.Role.MOTHER, cz.cvut.fel.omo.devices.DeviceKind.WINDOW);
        policy.allowAll(cz.cvut.fel.omo.people.Role.MOTHER, cz.cvut.fel.omo.devices.DeviceKind.AIR_PURIFIER);
        policy.allowAll(cz.cvut.fel.omo.people.Role.MOTHER, cz.cvut.fel.omo.devices.DeviceKind.IRRIGATION_SYSTEM);

        policy.allowAll(cz.cvut.fel.omo.people.Role.FATHER, cz.cvut.fel.omo.devices.DeviceKind.FRIDGE);
        policy.allowAll(cz.cvut.fel.omo.people.Role.FATHER, cz.cvut.fel.omo.devices.DeviceKind.TV);
        policy.allowAll(cz.cvut.fel.omo.people.Role.FATHER, cz.cvut.fel.omo.devices.DeviceKind.THERMOSTAT);
        policy.allowAll(cz.cvut.fel.omo.people.Role.FATHER, cz.cvut.fel.omo.devices.DeviceKind.VACUUM_CLEANER);
        policy.allowAll(cz.cvut.fel.omo.people.Role.FATHER, cz.cvut.fel.omo.devices.DeviceKind.DISH_WASHER);
        policy.allowAll(cz.cvut.fel.omo.people.Role.FATHER, cz.cvut.fel.omo.devices.DeviceKind.WINDOW);
        policy.allowAll(cz.cvut.fel.omo.people.Role.FATHER, cz.cvut.fel.omo.devices.DeviceKind.AIR_PURIFIER);
        policy.allowAll(cz.cvut.fel.omo.people.Role.FATHER, cz.cvut.fel.omo.devices.DeviceKind.IRRIGATION_SYSTEM);

        policy.allow(cz.cvut.fel.omo.people.Role.SON, cz.cvut.fel.omo.devices.DeviceKind.TV, "TURN_ON", "TURN_OFF", "SET_CHANNEL", "SET_VOLUME");
        policy.allow(cz.cvut.fel.omo.people.Role.SON, cz.cvut.fel.omo.devices.DeviceKind.FRIDGE, "CONSUME");
        policy.allow(cz.cvut.fel.omo.people.Role.SON, cz.cvut.fel.omo.devices.DeviceKind.WINDOW, "TURN_ON", "TURN_OFF");

        policy.allow(cz.cvut.fel.omo.people.Role.DAUGHTER, cz.cvut.fel.omo.devices.DeviceKind.TV, "TURN_ON", "TURN_OFF", "SET_CHANNEL", "SET_VOLUME");
        policy.allow(cz.cvut.fel.omo.people.Role.DAUGHTER, cz.cvut.fel.omo.devices.DeviceKind.FRIDGE, "CONSUME");
        policy.allow(cz.cvut.fel.omo.people.Role.DAUGHTER, cz.cvut.fel.omo.devices.DeviceKind.WINDOW, "TURN_ON", "TURN_OFF");

        policy.allowAll(cz.cvut.fel.omo.people.Role.GRANDPA, cz.cvut.fel.omo.devices.DeviceKind.TV);
        policy.allowAll(cz.cvut.fel.omo.people.Role.GRANDPA, cz.cvut.fel.omo.devices.DeviceKind.FRIDGE);
        policy.allowAll(cz.cvut.fel.omo.people.Role.GRANDPA, cz.cvut.fel.omo.devices.DeviceKind.THERMOSTAT);

        policy.allowAll(cz.cvut.fel.omo.people.Role.GRANDMA, cz.cvut.fel.omo.devices.DeviceKind.TV);
        policy.allowAll(cz.cvut.fel.omo.people.Role.GRANDMA, cz.cvut.fel.omo.devices.DeviceKind.FRIDGE);
        policy.allowAll(cz.cvut.fel.omo.people.Role.GRANDMA, cz.cvut.fel.omo.devices.DeviceKind.THERMOSTAT);

        return policy;
    }
}