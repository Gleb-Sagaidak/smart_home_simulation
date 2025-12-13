package cz.cvut.fel.omo.reports;

import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.Floor;


public interface HouseVisitor {
    void visit(Person person);
    void visit(House house);
    void visit(Floor floor);
    void visit(Room room);
    void visit(Device device);
    default void finish() {}
}
