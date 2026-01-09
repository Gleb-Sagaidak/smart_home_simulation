package cz.cvut.fel.omo.reports.visitors;

import cz.cvut.fel.omo.devices.ConsumptionProfile;
import cz.cvut.fel.omo.devices.ConsumptionType;
import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.HouseVisitor;
import cz.cvut.fel.omo.reports.ReportType;

import java.util.*;

public final class ConsumptionByRoomVisitor implements HouseVisitor {

    private String currentRoomLabel;

    private final Map<String, EnumMap<ConsumptionType, Double>> sums = new TreeMap<>();
    private final Map<String, EnumMap<ConsumptionType, String>> units = new TreeMap<>();

    private List<String> lines = List.of();

    public ReportType getReportType() {
        return ReportType.CONSUMPTION_BY_ROOM;
    }

    public String getTitle() {
        return "Consumption by room";
    }

    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    @Override public void visit(Person person) {}
    @Override public void visit(House house) {}
    @Override public void visit(Floor floor) {}

    @Override
    public void visit(Room room) {
        currentRoomLabel = room.getFloor().getLevel() + ":" + room.getName() + " (" + room.getType() + ")";
        sums.putIfAbsent(currentRoomLabel, new EnumMap<>(ConsumptionType.class));
        units.putIfAbsent(currentRoomLabel, new EnumMap<>(ConsumptionType.class));
    }

    @Override
    public void visit(Device device) {
        if (currentRoomLabel == null) return;

        ConsumptionProfile p = device.getConsumptionProfile();
        double c = device.getTotalConsumption();

        sums.get(currentRoomLabel).merge(p.getType(), c, Double::sum);
        units.get(currentRoomLabel).putIfAbsent(p.getType(), p.getUnit());
    }

    @Override
    public void finish() {
        List<String> out = new ArrayList<>();
        out.add(getTitle() + ":");

        if (sums.isEmpty()) {
            out.add("(no rooms/devices)");
            lines = out;
            return;
        }

        for (var roomEntry : sums.entrySet()) {
            String room = roomEntry.getKey();
            EnumMap<ConsumptionType, Double> byType = roomEntry.getValue();
            EnumMap<ConsumptionType, String> unitByType = units.get(room);

            if (byType.isEmpty()) {
                out.add(room + " -> (no devices)");
                continue;
            }

            for (ConsumptionType t : ConsumptionType.values()) {
                Double val = byType.get(t);
                if (val == null) continue;
                String unit = unitByType.getOrDefault(t, "");
                out.add(room + " -> " + t + ": " + fmt3(val) + (unit.isBlank() ? "" : " " + unit));
            }
        }

        lines = out;
    }

    private static String fmt3(double v) {
        return String.format("%.3f", v);
    }
}

