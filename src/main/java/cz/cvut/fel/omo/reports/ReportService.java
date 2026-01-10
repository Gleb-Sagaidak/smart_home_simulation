package cz.cvut.fel.omo.reports;

import cz.cvut.fel.omo.events.EventStorage;
import cz.cvut.fel.omo.reports.visitors.*;
import cz.cvut.fel.omo.simulation.ActivityTracker;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public final class ReportService {

    private static final class BasicReport implements Report {
        private final ReportType type;
        private final String title;
        private final List<String> lines;

        private BasicReport(ReportType type, String title, List<String> lines) {
            this.type = Objects.requireNonNull(type, "type");
            this.title = Objects.requireNonNull(title, "title");
            this.lines = Objects.requireNonNull(lines, "lines");
        }

        @Override
        public ReportType getType() {
            return type;
        }

        @Override
        public String getTitle() {
            return title;
        }

        @Override
        public List<String> getLines() {
            return lines;
        }
    }

    public Path generate(ReportType type, ReportContext context) throws IOException {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(context, "context");

        ReportVisitor visitor = createVisitor(type, context);

        context.getHouse().accept(visitor);

        Report report = new BasicReport(type, visitor.getTitle(), List.copyOf(visitor.getLines()));

        return ReportWriter.writeTxt(report, context.getOutputDir());
    }

    private ReportVisitor createVisitor(ReportType type, ReportContext context) {
        EventStorage storage = context.getEventStorage();
        ActivityTracker tracker = context.getActivityTracker();

        return switch (type) {
            case HOUSE_CONFIGURATION_REPORT -> new HouseConfigurationReportVisitor();
            case EVENT_REPORT -> {
                Objects.requireNonNull(storage, "EventStorage is required for EVENT_REPORT");
                yield new EventReportVisitor(storage);
            }
            case ACTIVITY_AND_USAGE_REPORT -> {
                Objects.requireNonNull(tracker, "ActivityTracker is required for ACTIVITY_AND_USAGE_REPORT");
                yield new ActivityAndUsageReportVisitor(tracker);
            }
            case CONSUMPTION_REPORT -> new ConsumptionReportVisitor();
        };
    }
}
