package cz.cvut.fel.omo.reports.visitors;

import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.ReportType;
import cz.cvut.fel.omo.simulation.ActivityTracker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * ActivityAndUsageReport: counts how many times each person used each device.
 */
public final class ActivityAndUsageReportVisitor implements ReportVisitor {

    private final ActivityTracker tracker;

    private final List<Person> people = new ArrayList<>();
    private final Map<Long, String> deviceLabels = new HashMap<>();

    private Room currentRoom;
    private List<String> lines = List.of();

    public ActivityAndUsageReportVisitor(ActivityTracker tracker) {
        this.tracker = Objects.requireNonNull(tracker, "tracker");
    }

    @Override
    public ReportType getReportType() {
        return ReportType.ACTIVITY_AND_USAGE_REPORT;
    }

    @Override
    public String getTitle() {
        return "ActivityAndUsageReport";
    }

    @Override
    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    @Override
    public void visit(House house) {
        people.clear();
        deviceLabels.clear();
        currentRoom = null;
    }

    @Override public void visit(Floor floor) {}

    @Override
    public void visit(Room room) {
        currentRoom = room;
    }

    @Override
    public void visit(Person person) {
        people.add(person);
    }

    @Override
    public void visit(Device device) {
        String roomName = (currentRoom != null) ? currentRoom.getName() : "unknown";
        deviceLabels.put(device.getId(), "#" + device.getId() + " " + device.getName() + " [" + device.getKind() + "] (room: " + roomName + ")");
    }

    @Override
    public void finish() {
        List<String> out = new ArrayList<>();
        out.add(getTitle() + ":");

        if (people.isEmpty()) {
            out.add("(no people)");
            lines = out;
            return;
        }

        // stable ordering by name
        people.sort(Comparator.comparing(Person::getName, String.CASE_INSENSITIVE_ORDER));

        int totalDevices = deviceLabels.size();
        List<Long> allDeviceIds = new ArrayList<>(deviceLabels.keySet());
        allDeviceIds.sort(Comparator.naturalOrder());

        for (Person p : people) {
            out.add(p.getName() + " (" + p.getRole() + ")" + locationSuffix(p));

            Map<Long, Long> uses = tracker.getDeviceUses(p);

            long totalUses = 0;
            long differentDevicesUsed = 0;

            // Print only used devices (count > 0), sorted by count desc then id.
            List<Long> usedDeviceIds = new ArrayList<>();
            for (Long id : allDeviceIds) {
                long c = uses.getOrDefault(id, 0L);
                if (c > 0) usedDeviceIds.add(id);
            }

            usedDeviceIds.sort((a, b) -> {
                long ca = uses.getOrDefault(a, 0L);
                long cb = uses.getOrDefault(b, 0L);
                int cmp = Long.compare(cb, ca);
                if (cmp != 0) return cmp;
                return Long.compare(a, b);
            });

            if (usedDeviceIds.isEmpty()) {
                out.add("  (no device usage recorded)");
            } else {
                out.add("  Used devices:");
                for (Long id : usedDeviceIds) {
                    long c = uses.getOrDefault(id, 0L);
                    totalUses += c;
                    differentDevicesUsed++;
                    out.add("    - " + deviceLabels.getOrDefault(id, "UNKNOWN DEVICE #" + id) + " -> " + c);
                }
            }

            out.add("  Summary: total uses=" + totalUses + ", different devices used=" + differentDevicesUsed + "/" + totalDevices);
            out.add("");
        }

        lines = out;
    }

    private static String locationSuffix(Person p) {
        if (p.getRoom() == null) return "";
        return " (room: " + p.getRoom().getName() + ")";
    }
}