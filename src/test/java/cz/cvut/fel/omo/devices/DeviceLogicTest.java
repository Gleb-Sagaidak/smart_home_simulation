package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.TvAction;
import cz.cvut.fel.omo.devices.states.CleaningState;
import cz.cvut.fel.omo.devices.states.DockingState;
import cz.cvut.fel.omo.devices.states.IdleState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeviceLogicTest {

    @Test
    void testVacuumCleanerCycle() {
        ConsumptionProfile profile = new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 0.5);
        VacuumCleaner vacuum = new VacuumCleaner("Robo-Cleaner", profile);

        assertTrue(vacuum.getState() instanceof IdleState,
                "Vacuum should start in IdleState");

        vacuum.turnOn();
        assertTrue(vacuum.getState() instanceof CleaningState,
                "Vacuum should be CLEANING after turnOn()");

        assertEquals(0.5, vacuum.consume(), 0.001);

        vacuum.turnOff();
        assertTrue(vacuum.getState() instanceof DockingState,
                "Vacuum should go to DOCKING state after turnOff()");

        assertEquals(0.25, vacuum.consume(), 0.001);

        vacuum.turnOff();
        assertTrue(vacuum.getState() instanceof IdleState,
                "Vacuum should be back to IDLE after docking is finished");
    }

    @Test
    void testTvActions() {
        ConsumptionProfile profile = new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 0.1);
        TV tv = new TV("Living Room TV", profile);

        assertTrue(tv.getState() instanceof IdleState);

        tv.perform(TvAction.TURN_ON, null);
        tv.perform(TvAction.SET_CHANNEL, null);
        tv.perform(TvAction.SET_VOLUME, null);

        assertTrue(tv.getState() instanceof IdleState);
    }

    @Test
    void testDecoratorsWithVacuum() {
        ConsumptionProfile profile = new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 1.0);
        VacuumCleaner vacuum = new VacuumCleaner("Decorated Vacuum", profile);

        Device decoratedVacuum = new MeteringDecorator(new LoggingDecorator(vacuum));

        decoratedVacuum.turnOn();

        assertTrue(vacuum.getState() instanceof CleaningState,
                "Decorator should pass turnOn call to the real device");

        double consumption = decoratedVacuum.consume();
        assertEquals(1.0, consumption, 0.001);
    }

    @Test
    void testBreakDeviceBehavior() {
        ConsumptionProfile profile = new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 0.5);
        VacuumCleaner vacuum = new VacuumCleaner("Robo-Broken", profile);

        vacuum.turnOn();

        vacuum.breakDevice();

        assertTrue(vacuum.getState() instanceof IdleState,
                "Vacuum should stop (Idle) if broken during cleaning");
    }
}