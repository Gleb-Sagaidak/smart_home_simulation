package cz.cvut.fel.omo.reports.visitors;

import cz.cvut.fel.omo.devices.ConsumptionProfile;
import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.HouseVisitor;
import cz.cvut.fel.omo.reports.ReportType;

import java.util.*;

public final class ConsumptionByDeviceVisitor implements HouseVisitor {

    private Room currentRoom;
    private final List<Row> rows = new ArrayList<>();
    private List<String> lines = List.of();

    public ReportType getReportType() {
        return ReportType.CONSUMPTION_BY_DEVICE;
    }

    public String getTitle() {
        return "Consumption by device";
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
        ConsumptionProfile p = device.getConsumptionProfile();
        double c = device.getTotalConsumption();
        String roomName = (currentRoom != null) ? currentRoom.getName() : "unknown";

        rows.add(new Row(device.getId(), device.getName(), roomName, p.getType().name(), p.getUnit(), c));
    }

    @Override
    public void finish() {
        rows.sort(Comparator.comparingLong(Row::id));

        List<String> out = new ArrayList<>();
        out.add(getTitle() + ":");

        if (rows.isEmpty()) {
            out.add("(no devices)");
            lines = out;
            return;
        }

        for (Row r : rows) {
            out.add("#" + r.id + " " + r.name
                    + " (room: " + r.roomName + ") -> "
                    + r.type + ": " + fmt3(r.value) + (r.unit.isBlank() ? "" : " " + r.unit));
        }
        lines = out;
    }

    private record Row(long id, String name, String roomName, String type, String unit, double value) {}

    private static String fmt3(double v) {
        return String.format("%.3f", v);
    }
}
