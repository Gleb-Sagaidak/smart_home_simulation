package cz.cvut.fel.omo.reports.visitors;

import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.events.*;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.HouseVisitor;
import cz.cvut.fel.omo.reports.ReportType;

import java.util.*;

public final class EventsByDeviceVisitor implements HouseVisitor {

    private final EventStorage storage;

    private Room currentRoom;
    private final Map<Long, String> deviceLabels = new HashMap<>();
    private List<String> lines = List.of();

    public EventsByDeviceVisitor(EventStorage storage) {
        this.storage = Objects.requireNonNull(storage, "storage");
    }

    public ReportType getReportType() {
        return ReportType.EVENTS_BY_DEVICE;
    }

    public String getTitle() {
        return "Events by device";
    }

    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    @Override public void visit(Person person) {}
    @Override public void visit(House house) {}
    @Override public void visit(Floor floor) {}

    @Override
    public void visit(Room room) {
        currentRoom = room;
    }

    @Override
    public void visit(Device device) {
        String roomName = (currentRoom != null) ? currentRoom.getName() : "unknown";
        deviceLabels.put(device.getId(),
                "#" + device.getId() + " " + device.getName() + " (room: " + roomName + ")");
    }

    @Override
    public void finish() {
        // deviceId -> (eventType -> count)
        Map<Long, EnumMap<EventType, Integer>> counts = new HashMap<>();

        for (Event e : storage.getEvents()) {
            if (e.getSourceKind() != SourceKind.DEVICE) continue;

            long deviceId = e.getSourceId();
            counts.computeIfAbsent(deviceId, k -> new EnumMap<>(EventType.class))
                    .merge(e.getEventType(), 1, Integer::sum);
        }

        List<Long> deviceIds = new ArrayList<>(counts.keySet());
        deviceIds.sort(Comparator.naturalOrder());

        List<String> out = new ArrayList<>();
        out.add(getTitle() + ":");

        if (deviceIds.isEmpty()) {
            out.add("(no device events)");
            lines = out;
            return;
        }

        for (Long id : deviceIds) {
            out.add(deviceLabels.getOrDefault(id, "UNKNOWN DEVICE #" + id));
            EnumMap<EventType, Integer> byType = counts.get(id);

            for (EventType t : EventType.values()) {
                int c = byType.getOrDefault(t, 0);
                if (c > 0) out.add("  - " + t.name() + " -> " + c);
            }
        }

        lines = out;
    }
}
