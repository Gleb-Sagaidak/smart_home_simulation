package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.actions.TvAction;
import cz.cvut.fel.omo.people.Person;

public class TV extends AbstractDevice {

    private int channel = 1;
    private int volume = 10;

    public TV(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.TV);
    }

    @Override
    public void perform(Action action, Person by) {
        if (action instanceof TvAction tvAction) {
            switch (tvAction) {
                case TURN_ON -> {
                    System.out.println(name + " is turning ON");
                    turnOn();
                }
                case TURN_OFF -> {
                    System.out.println(name + " is turning OFF");
                    turnOff();
                }
                case SET_CHANNEL -> {
                    channel++;
                    System.out.println(name + ": Channel set to " + channel);
                }
                case SET_VOLUME -> {
                    volume++;
                    System.out.println(name + ": Volume set to " + volume);
                }
            }
        } else {
            throw new IllegalArgumentException("Unsupported action for TV: " + action);
        }
    }
}