package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.actions.DishwasherAction;
import cz.cvut.fel.omo.people.Person;

public class Dishwasher extends AbstractDevice {
    private boolean running;
    public Dishwasher(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.DISH_WASHER);
    }
    @Override
    public void perform(Action action, Person by) {
        if (action instanceof DishwasherAction a) {
            switch (a) {
                case TURN_ON -> {
                    turnOn();
                }
                case TURN_OFF -> {
                    running = false;
                    turnOff();
                }
                case START_PROGRAM -> {
                    if (!poweredOn) turnOn();
                    running = true;
                    System.out.println(name + ": program started");
                }
                case STOP_PROGRAM -> {
                    running = false;
                    System.out.println(name + ": program stopped");
                }
            }
            return;
        }
        performCommon(action, by);
    }

}