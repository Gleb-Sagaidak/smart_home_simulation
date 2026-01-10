package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.actions.ThermostatAction;
import cz.cvut.fel.omo.people.Person;

public class Thermostat extends AbstractDevice {
    private int temperature;
    public Thermostat(String name, ConsumptionProfile consumption) {
        super(name, consumption, true, DeviceKind.THERMOSTAT);
        temperature = 23;
    }

    @Override
    public void perform(Action action, Person by) {
        if (action instanceof ThermostatAction a) {
            switch (a) {
                case TURN_ON -> turnOn();
                case TURN_OFF -> turnOff();
                case TEMP_UP -> temperature++;
                case TEMP_DOWN -> temperature--;
            }
            return;
        }
        performCommon(action, by);
    }
}