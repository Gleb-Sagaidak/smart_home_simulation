package cz.cvut.fel.omo.devices.sports;

import cz.cvut.fel.omo.domain.Placeable;
import cz.cvut.fel.omo.people.Person;

public interface SportEquipment extends Placeable {
    long getId();
    String getName();
    boolean inUse();
    Person getCurrentUser();
    boolean tryUse(Person user);
    void release();
    long getUseCount();
}
