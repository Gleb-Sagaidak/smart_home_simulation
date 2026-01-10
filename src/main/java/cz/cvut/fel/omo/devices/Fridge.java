package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.actions.FridgeAction;
import cz.cvut.fel.omo.people.Person;

public class Fridge extends AbstractDevice {
    public Fridge(String name, ConsumptionProfile consumption) {
        super(name, consumption, true, DeviceKind.FRIDGE);
    }

    private int stock = 0;

    @Override
    public boolean hasContent() {
        return stock > 0;
    }

    /**
     * Adds food to the fridge.
     *
     * @param amount the amount to add (must be positive)
     * @throws IllegalArgumentException if amount is negative
     */
    public void restock(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Restock amount cannot be negative: " + amount);
        }

        if (amount == 0) return;
        stock += amount;
    }

    /**
     * Removes food from the fridge.
     *
     * @param amount the amount to take (must be positive)
     * @throws IllegalArgumentException if amount is negative
     */
    public void takeFood(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Take amount cannot be negative: " + amount);
        }
        if (amount == 0) return;
        stock = Math.max(0, stock - amount);
    }

    public int getStock() {
        return stock;
    }

    @Override
    public void perform(Action action, Person by) {
        if (action instanceof FridgeAction a) {
            switch (a) {
                case TURN_ON -> turnOn();
                case TURN_OFF -> turnOff();
                case CONSUME -> takeFood(1);
                case RESTOCK -> restock(3);
            }
            return;
        }
        performCommon(action, by);
    }
}