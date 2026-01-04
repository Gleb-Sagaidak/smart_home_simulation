package cz.cvut.fel.omo.reports;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReportWriter {

    private ReportWriter() {}

    public static Path writeTxt(Report report, Path outputDir) throws IOException {
        Files.createDirectories(outputDir);

        Path out = outputDir.resolve(report.getFileName());

        String text = report.getTitle() + System.lineSeparator()
                + report.renderBody() + System.lineSeparator();

        Files.writeString(out, text, StandardCharsets.UTF_8);
        return out;
    }
}
