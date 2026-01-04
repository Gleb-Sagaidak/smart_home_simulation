package cz.cvut.fel.omo.config;

import cz.cvut.fel.omo.api.SmartHomeAPI;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DemoConfigLoaderTest {

    @Test
    void testLoadDefaultConfig() {
        try {
            SmartHomeAPI api = DemoConfigLoader.loadDefault();

            assertNotNull(api, "API should not be null");
            assertTrue(api.getDeviceCount() > 0, "Should have devices");
            assertTrue(api.getPeopleCount() > 0, "Should have people");

            System.out.println("Config loaded successfully!");
            System.out.println("Devices: " + api.getDeviceCount());
            System.out.println("People: " + api.getPeopleCount());

        } catch (Exception e) {
            fail("Failed to load config: " + e.getMessage());
        }
    }
}