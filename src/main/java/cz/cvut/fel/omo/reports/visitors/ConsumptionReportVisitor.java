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
import java.util.Comparator;
import java.util.List;

/**
 * ConsumptionReport: consumption (water, gas, electricity ...) of individual devices.
 */
public final class ConsumptionReportVisitor implements ReportVisitor {

    private static final class Row {
        final long id;
        final String name;
        final String kind;
        final String roomName;
        final String consumptionType;
        final String unit;
        final double total;

        private Row(long id, String name, String kind, String roomName, String consumptionType, String unit, double total) {
            this.id = id;
            this.name = name;
            this.kind = kind;
            this.roomName = roomName;
            this.consumptionType = consumptionType;
            this.unit = unit;
            this.total = total;
        }
    }

    private Room currentRoom;
    private final List<Row> rows = new ArrayList<>();
    private List<String> lines = List.of();

    @Override
    public ReportType getReportType() {
        return ReportType.CONSUMPTION_REPORT;
    }

    @Override
    public String getTitle() {
        return "ConsumptionReport";
    }

    @Override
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
        ConsumptionProfile p = device.getConsumptionProfile();
        double total = device.getTotalConsumption();

        String roomName = (currentRoom != null) ? currentRoom.getName() : "unknown";

        rows.add(new Row(
                device.getId(),
                device.getName(),
                device.getKind().name(),
                roomName,
                p.getType().name(),
                p.getUnit(),
                total
        ));
    }

    @Override
    public void finish() {
        rows.sort(Comparator.comparingLong(r -> r.id));

        List<String> out = new ArrayList<>();
        out.add(getTitle() + ":");

        if (rows.isEmpty()) {
            out.add("(no devices)");
            lines = out;
            return;
        }

        for (Row r : rows) {
            out.add("#" + r.id + " " + r.name
                    + " [" + r.kind + "]"
                    + " (room: " + r.roomName + ") -> "
                    + r.consumptionType + ": " + fmt3(r.total) + (r.unit.isBlank() ? "" : " " + r.unit));
        }

        lines = out;
    }

    private static String fmt3(double v) {
        return String.format("%.3f", v);
    }
}