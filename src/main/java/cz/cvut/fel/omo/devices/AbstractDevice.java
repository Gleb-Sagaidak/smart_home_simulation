package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.events.EventListener;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.HouseVisitor;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public abstract class AbstractDevice implements Device {
    protected Room room;
    protected String name;
    protected long id;
    protected ConsumptionProfile consumption;
    protected boolean essential;
    protected Set<EventListener> listeners = new HashSet<>();
    protected DeviceState state;

    protected AbstractDevice(String name, ConsumptionProfile consumption, boolean essential) {
        this.id = generateId();
        this.name = Objects.requireNonNull(name);
        this.consumption = Objects.requireNonNull(consumption);
        this.essential = essential;
    }

    private static long idCounter = 0;

    private static synchronized long generateId() {
        return ++idCounter;
    }

    @Override
    public long getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public ConsumptionProfile getConsumptionProfile() { return consumption; }

    @Override
    public boolean hasContent() {
        return false;
    }

    @Override
    public void subscribe(EventListener listener) {
        listeners.add(listener);
    }

    @Override
    public DeviceState getState() { return state; }

    @Override
    public void setRoom(Room room) { this.room = room; }

    @Override
    public Room getRoom() { return room; }

    @Override
    public void accept(HouseVisitor visitor) {
        visitor.visit(this);
    }

    public void changeState(DeviceState newState) {
        this.state = newState;
        notifyListeners();
    }

    public void perform(Action a, Person by) {
    }

    protected void notifyListeners() {
    }
}