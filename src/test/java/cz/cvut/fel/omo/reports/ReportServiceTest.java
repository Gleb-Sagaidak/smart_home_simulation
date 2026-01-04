package cz.cvut.fel.omo.reports;

import cz.cvut.fel.omo.devices.ConsumptionProfile;
import cz.cvut.fel.omo.devices.ConsumptionType;
import cz.cvut.fel.omo.devices.Fridge;
import cz.cvut.fel.omo.devices.TV;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.RoomType;
import cz.cvut.fel.omo.events.*;
import cz.cvut.fel.omo.people.Person;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void generate_all_report_types_not_empty() throws Exception {
        Path outDir = Path.of("reports-test");
        Files.createDirectories(outDir);
        House house = new House();
        Floor floor = new Floor(0);
        house.addFloor(floor);

        Room room = new Room("kitchen", RoomType.KITCHEN, floor);
        floor.addRoom(room);

        ConsumptionProfile cp = new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 1.0);

        TV tv = new TV("tv", cp);
        Fridge fridge = new Fridge("fridge", cp);

        room.addDevice(tv);
        room.addDevice(fridge);

        room.addPerson(new Person(UUID.randomUUID(), "Son"));

        EventStorage log = new InMemoryLog();
        log.append(Event.create(EventType.WIND_ALERT, EventSource.system(0), Priority.HIGH));
        log.append(Event.create(EventType.DEVICE_ERROR, EventSource.device(tv.getId()), Priority.NORMAL));

        ReportService service = new ReportService();

        for (ReportType type : ReportType.values()) {
            Object result = invokeGenerate(service, type, house, log, tempDir);

            if (result instanceof Path p) {
                assertTrue(Files.exists(p), "Report file should exist for " + type + ": " + p);
                assertTrue(Files.size(p) > 0, "Report file should not be empty for " + type);

                List<String> lines = Files.readAllLines(p);
                long nonBlank = lines.stream().filter(s -> s != null && !s.isBlank()).count();
                assertTrue(nonBlank >= 2, "Report should have at least 2 non-blank lines for " + type);

            } else if (result instanceof Report r) {
                assertNotNull(r.getTitle());
                assertNotNull(r.getLines());
                assertFalse(r.getLines().isEmpty(), "Report lines should not be empty for " + type);

            } else {
                fail("Unsupported generate(...) return type for " + type + ": " +
                        (result == null ? "null" : result.getClass().getName()));
            }
        }
    }


    private static Object invokeGenerate(ReportService service,
                                         ReportType type,
                                         House house,
                                         EventStorage storage,
                                         Path outDir) throws Exception {

        Method[] methods = service.getClass().getMethods();

        for (Method m : methods) {
            if (!m.getName().equals("generate")) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0] == ReportType.class) {
                Object ctx = tryCreateContext(p[1], house, storage, outDir);
                if (ctx != null) {
                    return invoke(m, service, type, ctx);
                }
            }
        }

        for (Method m : methods) {
            if (!m.getName().equals("generate")) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 4 && p[0] == ReportType.class
                    && p[1] == House.class
                    && EventStorage.class.isAssignableFrom(p[2])
                    && p[3] == Path.class) {
                return invoke(m, service, type, house, storage, outDir);
            }
        }

        for (Method m : methods) {
            if (!m.getName().equals("generate")) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 3 && p[0] == ReportType.class
                    && p[1] == House.class
                    && EventStorage.class.isAssignableFrom(p[2])) {
                return invoke(m, service, type, house, storage);
            }
        }

        for (Method m : methods) {
            if (!m.getName().equals("generate")) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0] == ReportType.class && p[1] == House.class) {
                return invoke(m, service, type, house);
            }
        }

        throw new IllegalStateException("No supported ReportService.generate(...) method found");
    }

    private static Object invoke(Method m, Object target, Object... args) throws Exception {
        try {
            return m.invoke(target, args);
        } catch (InvocationTargetException e) {
            Throwable t = e.getTargetException();
            if (t instanceof Exception ex) throw ex;
            throw new RuntimeException(t);
        }
    }

    private static Object tryCreateContext(Class<?> ctxClass,
                                           House house,
                                           EventStorage storage,
                                           Path outDir) {
        String name = ctxClass.getName().toLowerCase();
        if (!name.contains("context")) return null;

        Constructor<?>[] ctors = ctxClass.getConstructors();

        for (Constructor<?> c : ctors) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 3 && p[0] == House.class
                    && EventStorage.class.isAssignableFrom(p[1])
                    && p[2] == Path.class) {
                try { return c.newInstance(house, storage, outDir); } catch (Exception ignored) {}
            }
        }

        for (Constructor<?> c : ctors) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 2 && p[0] == House.class && EventStorage.class.isAssignableFrom(p[1])) {
                try { return c.newInstance(house, storage); } catch (Exception ignored) {}
            }
        }

        for (Constructor<?> c : ctors) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 2 && p[0] == House.class && p[1] == Path.class) {
                try { return c.newInstance(house, outDir); } catch (Exception ignored) {}
            }
        }

        for (Constructor<?> c : ctors) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 1 && p[0] == House.class) {
                try { return c.newInstance(house); } catch (Exception ignored) {}
            }
        }

        return null;
    }
}
