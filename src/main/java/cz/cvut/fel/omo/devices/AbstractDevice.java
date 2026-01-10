package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.states.IdleState;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.events.Event;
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
    protected DeviceState state = new IdleState();
    protected double totalConsumption = 0;
    protected boolean poweredOn = false;

    private static long idCounter = 0;

    protected AbstractDevice(String name, ConsumptionProfile consumption, boolean essential) {
        this.id = generateId();
        this.name = Objects.requireNonNull(name);
        this.consumption = Objects.requireNonNull(consumption);
        this.essential = essential;
    }

    private static synchronized long generateId() {
        return ++idCounter;
    }

    public void turnOn() {
        poweredOn = true;
        if (state != null) state.turnOn(this);
    }

    public void turnOff() {
        if (state != null) state.turnOff(this);
        if (state instanceof cz.cvut.fel.omo.devices.states.IdleState) {
            poweredOn = false;
        }
    }

    public void breakDevice() {
        if (state != null) state.breakDevice(this);
    }

    public void repair(Person person) {
        if (state != null) state.repair(this);
    }

    public double consume() {
        if (!poweredOn) return 0.0;
        double c = state != null ? state.consume(this) : consumption.getPerTick();
        totalConsumption += c;
        return c;
    }
    @Override
    public double getTotalConsumption() {
        return totalConsumption;
    }

    public void emitEvent(Event event) {
        for (EventListener listener : listeners) {
            listener.onEvent(event);
        }
    }

    @Override
    public boolean isEssential() {return essential;}

    @Override
    public long getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public ConsumptionProfile getConsumptionProfile() { return consumption; }

    @Override
    public boolean hasContent() { return false; }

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
        if (a instanceof DeviceAction deviceAction) {
            switch (deviceAction) {
                case TURN_ON -> {
                    System.out.println(getName() + " receiving TURN_ON command.");
                    turnOn();
                }
                case TURN_OFF -> {
                    System.out.println(getName() + " receiving TURN_OFF command.");
                    turnOff();
                }
                case BREAK_DEVICE -> {
                    System.out.println(getName() + " is breaking down!");
                    breakDevice();
                }
                case REPAIR -> {
                    System.out.println(getName() + " repair requested by " + (by != null ? by.getName() : "System"));
                    repair(by);
                }
                case CONSUME -> {
                    System.out.println(getName() + ": generic consume action triggered (no effect in base device).");
                }
            }
        }
    }

    protected void notifyListeners() {
    }
}