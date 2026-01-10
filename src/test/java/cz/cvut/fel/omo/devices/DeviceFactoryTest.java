package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.factories.DefaultDeviceFactory;
import cz.cvut.fel.omo.devices.factories.DeviceFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeviceFactoryTest {

    @Test
    void testFactoryCreatesDevices() {
        DeviceFactory factory = new DefaultDeviceFactory();

        Device fridge = factory.createDevice(DeviceKind.FRIDGE, "Kitchen Fridge");
        Device tv = factory.createDevice(DeviceKind.TV, "LivingRoom TV");

        assertNotNull(fridge);
        assertEquals("Kitchen Fridge", fridge.getName());
        assertEquals(ConsumptionType.ELECTRICITY, fridge.getConsumptionProfile().getType());

        assertNotEquals(fridge.getId(), tv.getId());
    }

    @Test
    void testConsumptionProfiles() {
        DeviceFactory factory = new DefaultDeviceFactory();

        Device irrigation = factory.createDevice(DeviceKind.IRRIGATION_SYSTEM, "Garden Water");

        assertEquals(ConsumptionType.WATER, irrigation.getConsumptionProfile().getType());
        assertEquals("liters", irrigation.getConsumptionProfile().getUnit());
        assertTrue(irrigation.getConsumptionProfile().getPerTick() > 0);

        Device window = factory.createDevice(DeviceKind.WINDOW, "Bedroom Window");
        assertEquals(0.0, window.getConsumptionProfile().getPerTick());
    }
}