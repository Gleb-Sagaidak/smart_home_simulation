package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;

/**
 * Standard device actions that can be performed on devices.
 * Replaces magic strings like "TURN_ON", "TURN_OFF", etc.
 */
public enum DeviceAction implements Action {
    TURN_ON,
    TURN_OFF,
    BREAK_DEVICE,
    REPAIR,
    CONSUME;
}