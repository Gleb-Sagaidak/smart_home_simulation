package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.actions.VacuumCleanerAction;
import cz.cvut.fel.omo.devices.states.IdleState;
import cz.cvut.fel.omo.people.Person;

public class VacuumCleaner extends AbstractDevice {
    public VacuumCleaner(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.TV);
        this.state = new IdleState();
    }

    @Override
    public void perform(Action action, Person by) {
        if (action instanceof VacuumCleanerAction a) {
            switch (a) {
                case TURN_ON -> turnOn();
                case TURN_OFF -> turnOff();
                case START_CLEANING ->   turnOn();
                case DOCK ->  turnOff();
            }
            return;
        }
        performCommon(action, by);
    }
}