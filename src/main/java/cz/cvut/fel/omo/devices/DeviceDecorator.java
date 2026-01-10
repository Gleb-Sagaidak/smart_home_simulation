package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.events.EventListener;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.HouseVisitor;

public abstract class DeviceDecorator implements Device {

    protected final Device decoratedDevice;

    public DeviceDecorator(Device decoratedDevice) {
        this.decoratedDevice = decoratedDevice;
    }

    @Override
    public void turnOn() {
        decoratedDevice.turnOn();
    }

    @Override
    public void turnOff() {
        decoratedDevice.turnOff();
    }

    @Override
    public void breakDevice() {
        decoratedDevice.breakDevice();
    }

    @Override
    public void repair(Person person) {
        decoratedDevice.repair(person);
    }

    @Override
    public double consume() {
        return decoratedDevice.consume();
    }

    @Override
    public long getId() { return decoratedDevice.getId(); }
    @Override
    public String getName() { return decoratedDevice.getName(); }

    @Override
    public DeviceKind getKind() { return decoratedDevice.getKind(); }
    @Override
    public boolean hasContent() { return decoratedDevice.hasContent(); }
    @Override
    public ConsumptionProfile getConsumptionProfile() { return decoratedDevice.getConsumptionProfile(); }
    @Override
    public DeviceState getState() { return decoratedDevice.getState(); }
    @Override
    public Room getRoom() { return decoratedDevice.getRoom(); }
    @Override
    public void setRoom(Room room) { decoratedDevice.setRoom(room); }
    @Override
    public void subscribe(EventListener listener) { decoratedDevice.subscribe(listener); }
    @Override
    public void accept(HouseVisitor visitor) { visitor.visit(this); }
    @Override
    public boolean isEssential() { return decoratedDevice.isEssential();}

    public Device getDecoratedDevice() {
        return decoratedDevice;
    }
    @Override
    public void perform(Action action, Person by) {
        decoratedDevice.perform(action, by);
    }
    @Override
    public double getTotalConsumption() {
        return decoratedDevice.getTotalConsumption();
    }
}