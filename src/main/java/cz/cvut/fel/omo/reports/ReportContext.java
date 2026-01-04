package cz.cvut.fel.omo.reports;

import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.events.EventStorage;

import java.nio.file.Path;
import java.util.Objects;

public final class ReportContext {

    private final House house;
    private final EventStorage eventStorage; // может быть null для не-event отчетов
    private final Path outputDir;

    public ReportContext(House house, EventStorage eventStorage, Path outputDir) {
        this.house = Objects.requireNonNull(house, "house");
        this.eventStorage = eventStorage;
        this.outputDir = Objects.requireNonNull(outputDir, "outputDir");
    }

    public House getHouse() {
        return house;
    }

    public EventStorage getEventStorage() {
        return eventStorage;
    }

    public Path getOutputDir() {
        return outputDir;
    }

    public static ReportContext defaultDir(House house, EventStorage eventStorage) {
        return new ReportContext(house, eventStorage, Path.of("reports"));
    }
}
