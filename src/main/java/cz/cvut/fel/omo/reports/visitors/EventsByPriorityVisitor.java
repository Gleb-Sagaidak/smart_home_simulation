package cz.cvut.fel.omo.reports.visitors;

import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.events.Event;
import cz.cvut.fel.omo.events.EventStorage;
import cz.cvut.fel.omo.events.Priority;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.HouseVisitor;
import cz.cvut.fel.omo.reports.ReportType;

import java.util.*;

public final class EventsByPriorityVisitor implements HouseVisitor {

    private final EventStorage storage;
    private List<String> lines = List.of();

    public EventsByPriorityVisitor(EventStorage storage) {
        this.storage = Objects.requireNonNull(storage, "storage");
    }

    public ReportType getReportType() {
        return ReportType.EVENTS_BY_PRIORITY;
    }

    public String getTitle() {
        return "Events by priority";
    }

    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    @Override public void visit(Person person) {}
    @Override public void visit(House house) {}
    @Override public void visit(Floor floor) {}
    @Override public void visit(Room room) {}
    @Override public void visit(Device device) {}

    @Override
    public void finish() {
        Map<Priority, Integer> counts = new EnumMap<>(Priority.class);
        for (Priority p : Priority.values()) counts.put(p, 0);

        for (Event e : storage.getEvents()) {
            counts.merge(e.getPriority(), 1, Integer::sum);
        }

        List<String> out = new ArrayList<>();
        out.add(getTitle() + ":");
        for (Priority p : Priority.values()) {
            out.add(p.name() + " -> " + counts.getOrDefault(p, 0));
        }
        lines = out;
    }
}
