package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.actions.AirPurifierAction;
import cz.cvut.fel.omo.people.Person;


public class AirPurifier extends AbstractDevice {
    private int fanSpeed;
    public AirPurifier(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.AIR_PURIFIER);
        fanSpeed = 0;
    }
    @Override
    public void perform(Action action, Person by) {
        if (action instanceof AirPurifierAction a) {
            switch (a) {
                case TURN_ON -> turnOn();
                case TURN_OFF -> turnOff();
                case FAN_UP -> fanSpeed++;
                case FAN_DOWN -> fanSpeed = Math.max(0, fanSpeed - 1);
            }
            return;
        }
        performCommon(action, by);
    }
}