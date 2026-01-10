package cz.cvut.fel.omo.reports.visitors;


import cz.cvut.fel.omo.reports.HouseVisitor;
import cz.cvut.fel.omo.reports.ReportType;

import java.util.List;

/**
 * A visitor that also exposes report metadata/output.
 *
 * Keeping this interface small allows ReportService to work without
 * type-specific casting.
 */
public interface ReportVisitor extends HouseVisitor {

    ReportType getReportType();

    String getTitle();

    List<String> getLines();
}
