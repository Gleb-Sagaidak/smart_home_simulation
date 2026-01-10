package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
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
    protected Documentation documentation;
    protected double totalConsumption = 0;
    protected boolean poweredOn = false;

    private static long idCounter = 0;
    private final DeviceKind kind;

    protected AbstractDevice(String name, ConsumptionProfile consumption, boolean essential, DeviceKind kind) {
        this.id = generateId();
        this.name = Objects.requireNonNull(name);
        this.consumption = Objects.requireNonNull(consumption);
        this.essential = essential;
        this.documentation = new Documentation("Manual for " + name);
        this.kind = kind;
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
    public DeviceKind getKind() {
        return kind;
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

    @Override
    public abstract void perform(Action action, Person by);

    protected void performCommon(Action action, Person by) {
        if (action instanceof Enum<?> e) {
            switch (e.name()) {
                case "BREAK_DEVICE" -> breakDevice();
                case "REPAIR" -> repair(by);
                case "CONSUME" -> consume();
                default -> throw new IllegalArgumentException(
                        "Unsupported action " + e.name() + " for " + getKind()
                );
            }
            return;
        }

        throw new IllegalArgumentException(
                "Unsupported action type: " + action.getClass().getName()
        );
    }

    protected void notifyListeners() {
    }
}