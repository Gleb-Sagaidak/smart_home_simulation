package cz.cvut.fel.omo.simulation;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.devices.sports.SportEquipment;
import cz.cvut.fel.omo.people.Person;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;


public final class ActivityTracker {

    private final Map<UUID, String> personNames = new HashMap<>();
    private final Map<Long, String> deviceNames = new HashMap<>();
    private final Map<Long, String> equipmentNames = new HashMap<>();


    private final Map<UUID, Map<Long, Long>> deviceUsesByPerson = new HashMap<>();

    private final Map<UUID, Map<Long, Map<String, Long>>> deviceActionUsesByPerson = new HashMap<>();

    private final Map<UUID, Map<Long, Long>> sportUsesByPerson = new HashMap<>();


    public void recordDeviceUse(Person person, Device device) {
        UUID personId = rememberPerson(person);
        long deviceId = rememberDevice(device);

        deviceUsesByPerson
                .computeIfAbsent(personId, k -> new HashMap<>())
                .merge(deviceId, 1L, Long::sum);
    }

    public void recordDeviceAction(Person person, Device device, String actionKey) {
        Objects.requireNonNull(actionKey, "actionKey");
        UUID personId = rememberPerson(person);
        long deviceId = rememberDevice(device);

        recordDeviceUse(person, device);

        deviceActionUsesByPerson
                .computeIfAbsent(personId, k -> new HashMap<>())
                .computeIfAbsent(deviceId, k -> new HashMap<>())
                .merge(actionKey.trim(), 1L, Long::sum);
    }

    public void recordDeviceAction(Person person, Device device, Action action) {
        Objects.requireNonNull(action, "action");
        String key = (action instanceof Enum<?> e) ? e.name() : action.getClass().getSimpleName();
        recordDeviceAction(person, device, key);
    }

    public void recordSportUse(Person person, SportEquipment equipment) {
        UUID personId = rememberPerson(person);
        Long eqpId = rememberEquipment(equipment);

        sportUsesByPerson
                .computeIfAbsent(personId, k -> new HashMap<>())
                .merge(eqpId, 1L, Long::sum);
    }


    public Map<Long, Long> getDeviceUses(Person person) {
        UUID pid = rememberPerson(person);
        return unmodifiableCopy(deviceUsesByPerson.getOrDefault(pid, Map.of()));
    }

    public Map<Long, Map<String, Long>> getDeviceActionUses(Person person) {
        UUID pid = rememberPerson(person);
        Map<Long, Map<String, Long>> src = deviceActionUsesByPerson.getOrDefault(pid, Map.of());

        Map<Long, Map<String, Long>> copy = new HashMap<>();
        for (var e : src.entrySet()) {
            copy.put(e.getKey(), unmodifiableCopy(e.getValue()));
        }
        return Collections.unmodifiableMap(copy);
    }

    public Map<Long, Long> getSportUses(Person person) {
        UUID pid = rememberPerson(person);
        return unmodifiableCopy(sportUsesByPerson.getOrDefault(pid, Map.of()));
    }

    public long getTotalActivities(Person person) {
        long devices = getDeviceUses(person).values().stream().mapToLong(Long::longValue).sum();
        long sports = getSportUses(person).values().stream().mapToLong(Long::longValue).sum();
        return devices + sports;
    }

    public Map<UUID, String> getPersonNames() {
        return Collections.unmodifiableMap(new HashMap<>(personNames));
    }

    public Map<Long, String> getDeviceNames() {
        return Collections.unmodifiableMap(new HashMap<>(deviceNames));
    }

    public Map<Long, String> getEquipmentNames() {
        return Collections.unmodifiableMap(new HashMap<>(equipmentNames));
    }


    private UUID rememberPerson(Person person) {
        Objects.requireNonNull(person, "person");
        UUID id = person.getId();
        personNames.putIfAbsent(id, person.getName());
        return id;
    }

    private long rememberDevice(Device device) {
        Objects.requireNonNull(device, "device");
        long id = device.getId();
        deviceNames.putIfAbsent(id, device.getName());
        return id;
    }

    private Long rememberEquipment(SportEquipment equipment) {
        Objects.requireNonNull(equipment, "equipment");
        Long id = equipment.getId();
        equipmentNames.putIfAbsent(id, equipment.getName());
        return id;
    }

    private static <K, V> Map<K, V> unmodifiableCopy(Map<K, V> src) {
        return Collections.unmodifiableMap(new HashMap<>(src));
    }
}
