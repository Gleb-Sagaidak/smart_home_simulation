package cz.cvut.fel.omo.reports;

public enum ReportType {
    HOUSE_CONFIGURATION_REPORT("HouseConfigurationReport.txt"),
    EVENT_REPORT("EventReport.txt"),
    ACTIVITY_AND_USAGE_REPORT("ActivityAndUsageReport.txt"),
    CONSUMPTION_REPORT("ConsumptionReport.txt");

    private final String fileName;

    ReportType(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}
