package cz.cvut.fel.omo.reports;

import java.util.List;
import java.util.Objects;

public interface Report {

    ReportType getType();
    String getTitle();
    List<String> getLines();

    default String getFileName() {
        return getType().name().toLowerCase() + ".txt";
    }

    default String renderBody() {
        List<String> lines = Objects.requireNonNull(getLines(), "getLines()");
        return String.join(System.lineSeparator(), lines);
    }
}
