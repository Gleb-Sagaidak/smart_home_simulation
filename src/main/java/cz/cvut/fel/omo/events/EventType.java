package cz.cvut.fel.omo.events;

/**
 * Enumerates all possible types of events that can occur in the smart home simulation.
 */
public enum EventType {
    WIND_ALERT, POWER_OUTAGE, FRIDGE_EMPTY,
    BAD_AIR_QUALITY, DEVICE_STUCK, CYCLE_COMPLETED,
    TEMPERATURE_WARNING,DEVICE_ERROR, LOW_BATTERY, WINDOW_OPENED
}
