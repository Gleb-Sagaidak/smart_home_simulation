package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.actions.IrrigationSystemAction;
import cz.cvut.fel.omo.people.Person;

public class IrrigationSystem extends AbstractDevice {
    private int flow;
    public IrrigationSystem(String name, ConsumptionProfile consumption) {
        super(name, consumption, false, DeviceKind.IRRIGATION_SYSTEM);
        flow = 0;
    }

    @Override
    public void perform(Action action, Person by) {
        if (action instanceof IrrigationSystemAction a) {
            switch (a) {
                case TURN_ON -> turnOn();
                case TURN_OFF -> turnOff();
                case FLOW_UP -> flow++;
                case FLOW_DOWN -> flow = Math.max(0, flow - 1);
            }
            return;
        }
        performCommon(action, by);
    }
}