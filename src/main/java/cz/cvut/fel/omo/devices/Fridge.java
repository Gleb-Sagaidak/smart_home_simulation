package cz.cvut.fel.omo.devices;

public class Fridge extends AbstractDevice {
    public Fridge(String name, ConsumptionProfile consumption) {
        super(name, consumption, true, DeviceKind.FRIDGE);
    }

    private int stock = 0;

    @Override
    public boolean hasContent() {
        return stock > 0;
    }

    public void restock(int amount) {
        if (amount <= 0) return;
        stock += amount;
    }

    public void takeFood(int amount) {
        if (amount <= 0) return;
        stock = Math.max(0, stock - amount);
    }

    public int getStock() {
        return stock;
    }
}