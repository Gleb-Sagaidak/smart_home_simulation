package cz.cvut.fel.omo;

import cz.cvut.fel.omo.api.SmartHomeAPI;
import cz.cvut.fel.omo.config.DemoConfigLoader;
import cz.cvut.fel.omo.simulation.ActivityTracker;
import cz.cvut.fel.omo.simulation.SimulationEngine;

import java.io.IOException;

/**
 * Entry point for the Smart Home simulation.
 * <p>
 * Bootstraps the system by loading the default configuration, running a 24-hour
 * simulation cycle, and generating final reports in the "reports" directory.
 * </p>
 */
public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("Smart Home Simulation starting....");
        SmartHomeAPI api = DemoConfigLoader.loadDefault();
        ActivityTracker tracker = new ActivityTracker();

        SimulationEngine engine = new SimulationEngine(api, tracker);

        engine.runOneDay();

        System.out.println("Events logged: " + api.getEventCount());
        api.generateAllReports(tracker, java.nio.file.Path.of("reports"));
    }
}