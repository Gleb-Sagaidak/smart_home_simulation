package cz.cvut.fel.omo.reports;

import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.events.EventStorage;
import cz.cvut.fel.omo.simulation.ActivityTracker;

import java.nio.file.Path;
import java.util.Objects;

public final class ReportContext {

    private final House house;
    private final EventStorage eventStorage;
    private final ActivityTracker activityTracker;
    private final Path outputDir;

    public ReportContext(House house, EventStorage eventStorage,ActivityTracker activityTracker, Path outputDir) {
        this.house = Objects.requireNonNull(house, "house");
        this.eventStorage = eventStorage;
        this.activityTracker = activityTracker;
        this.outputDir = Objects.requireNonNull(outputDir, "outputDir");
    }

    public ReportContext(House house, EventStorage eventStorage, Path outputDir) {
        this(house, eventStorage, null, outputDir);
    }
    public House getHouse() {
        return house;
    }

    public EventStorage getEventStorage() {
        return eventStorage;
    }

    public ActivityTracker getActivityTracker() {
        return activityTracker;
    }

    public Path getOutputDir() {
        return outputDir;
    }

    public static ReportContext defaultDir(House house, EventStorage eventStorage) {
        return new ReportContext(house, eventStorage, Path.of("reports"));
    }

    public static ReportContext defaultDir(House house, EventStorage eventStorage, ActivityTracker activityTracker) {
        return new ReportContext(house, eventStorage, activityTracker, Path.of("reports"));
    }
}
