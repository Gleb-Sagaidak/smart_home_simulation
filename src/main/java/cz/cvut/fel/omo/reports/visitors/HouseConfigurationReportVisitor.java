package cz.cvut.fel.omo.reports.visitors;


import cz.cvut.fel.omo.devices.ConsumptionProfile;
import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.ReportType;
import cz.cvut.fel.omo.reports.visitors.ReportVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * HouseConfigurationReport: prints configuration of the house in a hierarchy
 * (house -> floor -> room -> device, including household members).
 */
public final class HouseConfigurationReportVisitor implements ReportVisitor {

    private final List<String> out = new ArrayList<>();
    private List<String> lines = List.of();

    private Floor currentFloor;
    private Room currentRoom;

    private boolean printedMembersHeader;
    private boolean printedDevicesHeader;

    @Override
    public ReportType getReportType() {
        return ReportType.HOUSE_CONFIGURATION_REPORT;
    }

    @Override
    public String getTitle() {
        return "HouseConfigurationReport";
    }

    @Override
    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    @Override
    public void visit(House house) {
        out.clear();
        out.add(getTitle() + ":");
        out.add("House");
    }

    @Override
    public void visit(Floor floor) {
        currentFloor = floor;
        currentRoom = null;

        out.add("  Floor " + floor.getLevel() + " (rooms: " + floor.getRooms().size() + ")");
    }

    @Override
    public void visit(Room room) {
        currentRoom = room;
        printedMembersHeader = false;
        printedDevicesHeader = false;

        int peopleCount = room.getPeople().size();
        int deviceCount = room.getDevices().size();

        out.add("    Room \"" + room.getName() + "\" (" + room.getType() + ")"
                + " [people: " + peopleCount + ", devices: " + deviceCount + "]");
    }

    @Override
    public void visit(Person person) {
        if (currentRoom == null) return;

        if (!printedMembersHeader) {
            out.add("      Members:");
            printedMembersHeader = true;
        }

        out.add("        - " + person.getName() + " (" + person.getRole() + ")");
    }

    @Override
    public void visit(Device device) {
        if (currentRoom == null) return;

        if (!printedDevicesHeader) {
            out.add("      Devices:");
            printedDevicesHeader = true;
        }

        ConsumptionProfile p = device.getConsumptionProfile();

        String cfg = "#" + device.getId()
                + " " + device.getName()
                + " [" + device.getKind() + ", essential=" + device.isEssential() + "]"
                + " consumption=" + p.getType() + " " + fmt3(p.getPerTick()) + (p.getUnit().isBlank() ? "" : " " + p.getUnit()) + "/tick";

        out.add("        - " + cfg);

        if (device.getKind().name().equals("WINDOW")) {
            out.add("          - Blinds: (not modeled as a separate entity)");
        }
    }

    @Override
    public void finish() {
        if (out.size() <= 2) {
            out.add("  (empty house)");
        }

        lines = List.copyOf(out);
    }

    private static String fmt3(double v) {
        return String.format("%.3f", v);
    }
}
