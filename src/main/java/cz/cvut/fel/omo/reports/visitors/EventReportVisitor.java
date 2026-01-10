package cz.cvut.fel.omo.reports.visitors;

import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.events.*;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.ReportType;
import cz.cvut.fel.omo.reports.visitors.ReportVisitor;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * EventReport: list of events grouped by type, source and target entity (who handled the event).
 */
public final class EventReportVisitor implements ReportVisitor {

    private static final DateTimeFormatter TS = DateTimeFormatter.ISO_INSTANT.withZone(ZoneOffset.UTC);

    private final EventStorage storage;

    private Room currentRoom;
    private final Map<Long, String> deviceLabels = new HashMap<>();
    private List<String> lines = List.of();

    public EventReportVisitor(EventStorage storage) {
        this.storage = Objects.requireNonNull(storage, "storage");
    }

    @Override
    public ReportType getReportType() {
        return ReportType.EVENT_REPORT;
    }

    @Override
    public String getTitle() {
        return "EventReport";
    }

    @Override
    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    @Override public void visit(Person person) {}

    @Override
    public void visit(House house) {
        deviceLabels.clear();
        currentRoom = null;
    }

    @Override public void visit(Floor floor) {}

    @Override
    public void visit(Room room) {
        currentRoom = room;
    }

    @Override
    public void visit(Device device) {
        String roomName = (currentRoom != null) ? currentRoom.getName() : "unknown";
        deviceLabels.put(device.getId(), "#" + device.getId() + " " + device.getName() + " [" + device.getKind() + "] (room: " + roomName + ")");
    }

    @Override
    public void finish() {
        List<Event> events = new ArrayList<>(storage.getEvents());
        events.sort(Comparator.comparing(Event::getCreatedAt).thenComparing(Event::getId));

        // type -> sourceLabel -> targetLabel -> events
        Map<EventType, Map<String, Map<String, List<Event>>>> grouped = new java.util.EnumMap<>(EventType.class);

        for (Event e : events) {
            String source = sourceLabel(e);
            String target = targetLabel(e);

            grouped
                    .computeIfAbsent(e.getEventType(), k -> new java.util.LinkedHashMap<>())
                    .computeIfAbsent(source, k -> new java.util.LinkedHashMap<>())
                    .computeIfAbsent(target, k -> new ArrayList<>())
                    .add(e);
        }

        List<String> out = new ArrayList<>();
        out.add(getTitle() + ":");
        out.add("Total events: " + events.size());
        out.add("");

        if (events.isEmpty()) {
            out.add("(no events)");
            lines = out;
            return;
        }

        for (EventType t : EventType.values()) {
            Map<String, Map<String, List<Event>>> byType = grouped.get(t);
            if (byType == null || byType.isEmpty()) continue;

            out.add(t.name());

            for (var srcEntry : byType.entrySet()) {
                String src = srcEntry.getKey();
                out.add("  Source: " + src);

                Map<String, List<Event>> byTarget = srcEntry.getValue();
                for (var targetEntry : byTarget.entrySet()) {
                    String target = targetEntry.getKey();
                    out.add("    Target: " + target);

                    for (Event e : targetEntry.getValue()) {
                        out.add("      - #" + e.getId()
                                + " at " + TS.format(e.getCreatedAt())
                                + " (priority=" + e.getPriority() + ")");
                    }
                }
            }

            out.add("");
        }

        lines = out;
    }

    private String sourceLabel(Event e) {
        if (e.getSourceKind() == SourceKind.DEVICE) {
            return deviceLabels.getOrDefault(e.getSourceId(), "DEVICE#" + e.getSourceId());
        }
        if (e.getSourceKind() == SourceKind.SYSTEM) {
            return "SYSTEM#" + e.getSourceId();
        }
        if (e.getSourceKind() == SourceKind.PERSON) {
            return "PERSON#" + e.getSourceId();
        }
        return e.getSourceKind() + "#" + e.getSourceId();
    }

    /**
     * This project models automated handlers (listeners) but does not persist
     * handler identity together with the event.
     *
     * For the report we map known event types to the automation that handles them.
     */
    private static String targetLabel(Event e) {
        return switch (e.getEventType()) {
            case WIND_ALERT -> "Automation: WindAutoCloser";
            case POWER_OUTAGE -> "Automation: PowerOutageShutdown";
            case FRIDGE_EMPTY -> "Automation: RestockListener";
            default -> "UNHANDLED";
        };
    }
}
