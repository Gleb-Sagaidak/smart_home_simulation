package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.events.EventListener;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.HouseVisitor;

public interface Device {
    long getId();

    String getName();
    DeviceKind getKind();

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