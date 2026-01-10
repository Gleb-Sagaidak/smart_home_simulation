package cz.cvut.fel.omo.devices;

public class Fridge extends AbstractDevice {
    public Fridge(String name, ConsumptionProfile consumption) {
        super(name, consumption, true);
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
}