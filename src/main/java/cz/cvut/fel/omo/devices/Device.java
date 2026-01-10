package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.events.EventListener;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.HouseVisitor;

public interface Device {
    long getId();

    String getName();
    DeviceKind getKind();
    default void perform(Action action, Person by) {
        throw new UnsupportedOperationException(
                "perform(Action, Person) is not supported by " + getClass().getName()
        );
    }

    boolean hasContent();

    ConsumptionProfile getConsumptionProfile();

    DeviceState getState();

    Room getRoom();
    void setRoom(Room room);

    double getTotalConsumption();

    void turnOn();
    void turnOff();
    void breakDevice();
    void repair(Person person);
    double consume();

    void subscribe(EventListener listener);
    void accept(HouseVisitor visitor);

    boolean isEssential();
}