package cz.cvut.fel.omo.reports;

import cz.cvut.fel.omo.events.EventStorage;
import cz.cvut.fel.omo.reports.visitors.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public final class ReportService {
    private record BasicReport(ReportType type, String title, List<String> lines) implements Report {
        @Override public ReportType getType() { return type; }
        @Override public String getTitle() { return title; }
        @Override public List<String> getLines() { return lines; }
    }

    public Path generate(ReportType type, ReportContext context) throws IOException {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(context, "context");

        HouseVisitor visitor = createVisitor(type, context.getEventStorage());

        context.getHouse().accept(visitor); 

        Report report = buildReport(type, visitor);

        return ReportWriter.writeTxt(report, context.getOutputDir());
    }

    private HouseVisitor createVisitor(ReportType type, EventStorage storage) {
        if (type == ReportType.CONSUMPTION_BY_ROOM) {
            return new ConsumptionByRoomVisitor();
        }
        if (type == ReportType.CONSUMPTION_BY_DEVICE) {
            return new ConsumptionByDeviceVisitor();
        }
        if (type == ReportType.EVENTS_BY_DEVICE) {
            Objects.requireNonNull(storage, "EventStorage is required for EVENTS_BY_DEVICE");
            return new EventsByDeviceVisitor(storage);
        }
        if (type == ReportType.EVENTS_BY_PRIORITY) {
            Objects.requireNonNull(storage, "EventStorage is required for EVENTS_BY_PRIORITY");
            return new EventsByPriorityVisitor(storage);
        }

        throw new IllegalArgumentException("Unsupported report type: " + type);
    }

    private Report buildReport(ReportType type, HouseVisitor visitor) {
        if (type == ReportType.CONSUMPTION_BY_ROOM) {
            ConsumptionByRoomVisitor v = (ConsumptionByRoomVisitor) visitor;
            return new BasicReport(type, v.getTitle(), List.copyOf(v.getLines()));
        }
        if (type == ReportType.CONSUMPTION_BY_DEVICE) {
            ConsumptionByDeviceVisitor v = (ConsumptionByDeviceVisitor) visitor;
            return new BasicReport(type, v.getTitle(), List.copyOf(v.getLines()));
        }
        if (type == ReportType.EVENTS_BY_DEVICE) {
            EventsByDeviceVisitor v = (EventsByDeviceVisitor) visitor;
            return new BasicReport(type, v.getTitle(), List.copyOf(v.getLines()));
        }
        if (type == ReportType.EVENTS_BY_PRIORITY) {
            EventsByPriorityVisitor v = (EventsByPriorityVisitor) visitor;
            return new BasicReport(type, v.getTitle(), List.copyOf(v.getLines()));
        }

        throw new IllegalArgumentException("Unsupported report type: " + type);
    }
}
