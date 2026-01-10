package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.actions.WindowAction;
import cz.cvut.fel.omo.people.Person;

public class Window extends AbstractDevice {
    public Window(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.WINDOW);
    }
    @Override
    public void perform(Action action, Person by) {
        if (action instanceof WindowAction a) {
            switch (a) {
                case OPEN -> turnOn();   // as open
                case CLOSE -> turnOff(); //as closed
            }
            return;
        }
        performCommon(action, by);
    }
}