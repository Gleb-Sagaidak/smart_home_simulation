package cz.cvut.fel.omo.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.cvut.fel.omo.api.SmartHomeAPI;
import cz.cvut.fel.omo.api.SmartHomeFacade;
import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.devices.DeviceKind;
import cz.cvut.fel.omo.devices.Fridge;
import cz.cvut.fel.omo.devices.sports.*;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.RoomType;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.people.Role;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Loads Smart Home configuration from JSON file.
 */
public final class DemoConfigLoader {

    private final ObjectMapper mapper;

    public DemoConfigLoader() {
        this.mapper = new ObjectMapper();
    }

    /**
     * Load configuration from file path.
     * @throws IOException if file is missing or invalid.
     */
    public SmartHomeAPI loadFromFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("Config file not found: " + filePath);
        }

        JsonNode root = mapper.readTree(file);
        return buildFromJson(root);
    }

    /**
     * Load configuration from classpath resource.
     */
    public SmartHomeAPI loadFromResource(String resourceName) throws IOException {
        try(InputStream is = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (is == null) {
                throw new IOException("Resource not found: " + resourceName);
            }

            JsonNode root = mapper.readTree(is);
            return buildFromJson(root);
        }
    }

    /**
     * Load default demo_config.json from current directory or classpath.
     */
    public static SmartHomeAPI loadDefault() throws IOException {
        DemoConfigLoader loader = new DemoConfigLoader();

        File file = new File("demo_config.json");
        if (file.exists()) {
            return loader.loadFromFile("demo_config.json");
        }

        return loader.loadFromResource("demo_config.json");
    }

    private SmartHomeAPI buildFromJson(JsonNode root) {
        SmartHomeAPI api = SmartHomeFacade.createDefault();

        Map<Integer, Floor> floorMap = new HashMap<>();
        Map<String, Room> roomMap = new HashMap<>();

        if (root.has("floors")) {
            for (JsonNode floorNode : root.get("floors")) {
                int level = floorNode.get("level").asInt();
                Floor floor = api.addFloor(level);
                floorMap.put(level, floor);

                if (floorNode.has("rooms")) {
                    for (JsonNode roomNode : floorNode.get("rooms")) {
                        String name = roomNode.get("name").asText();
                        String typeStr = roomNode.get("type").asText();
                        RoomType type = RoomType.valueOf(typeStr);

                        Room room = api.addRoom(floor, name, type);
                        String roomKey = level + ":" + name;
                        roomMap.put(roomKey, room);
                    }
                }
            }
        }

        if (root.has("devices")) {
            for (JsonNode deviceNode : root.get("devices")) {
                try {
                    String kindStr = deviceNode.get("kind").asText();
                    String name = deviceNode.get("name").asText();
                    int floorLevel = deviceNode.get("floor").asInt();
                    String roomName = deviceNode.get("room").asText();

                    DeviceKind kind = DeviceKind.valueOf(kindStr);
                    Device device = api.createDevice(kind, name);

                    if (device instanceof Fridge fridge && deviceNode.has("initialStock")) {
                        int stock = deviceNode.get("initialStock").asInt();
                        fridge.restock(stock);
                    }

                    String roomKey = floorLevel + ":" + roomName;
                    Room room = roomMap.get(roomKey);
                    if (room != null) {
                        api.addDeviceToRoom(room, device);
                    } else {
                        System.err.println("Warning: Room not found for device: " + name);
                    }
                } catch (Exception e) {
                    System.err.println("Error loading device: " + e.getMessage());
                }
            }
        }

        if (root.has("people")) {
            for (JsonNode personNode : root.get("people")) {
                try {
                    String name = personNode.get("name").asText();
                    String role = personNode.get("role").asText();
                    int floorLevel = personNode.get("floor").asInt();
                    String roomName = personNode.get("room").asText();

                    Person person = new Person(UUID.randomUUID(), name, Role.valueOf(role));

                    String roomKey = floorLevel + ":" + roomName;
                    Room room = roomMap.get(roomKey);
                    if (room != null) {
                        api.addPersonToRoom(room, person);
                    } else {
                        System.err.println("Warning: Room not found for person: " + name);
                    }
                } catch (Exception e) {
                    System.err.println("Error loading person: " + e.getMessage());
                }
            }
        }

        if (root.has("sportEquipment")) {
            for (JsonNode equipNode : root.get("sportEquipment")) {
                try {
                    String type = equipNode.get("type").asText();
                    String name = equipNode.get("name").asText();

                    SportEquipment equipment = createSportEquipment(type, name);
                    if (equipment != null) {
                        api.addSportEquipment(equipment);

                        if (equipNode.has("floor") && equipNode.has("room")) {
                            int floorLevel = equipNode.get("floor").asInt();
                            String roomName = equipNode.get("room").asText();
                            String roomKey = floorLevel + ":" + roomName;
                            Room room = roomMap.get(roomKey);
                            if (room != null) {
                                equipment.setRoom(room);
                            }
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error loading sport equipment: " + e.getMessage());
                }
            }
        }

        return api;
    }

    private SportEquipment createSportEquipment(String type, String name) {
        return switch (type) {
            case "Ball" -> new Ball(name);
            case "Bike" -> new Bike(name);
            case "SkippingRope" -> new SkippingRope(name);
            default -> {
                System.err.println("Unknown sport equipment type: " + type);
                yield null;
            }
        };
    }
}