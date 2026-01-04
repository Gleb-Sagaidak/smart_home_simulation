package cz.cvut.fel.omo.devices.sports;

import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.people.Person;

import java.util.Random;
import java.util.random.RandomGenerator;

public class AbstractSportEquipment implements SportEquipment {
    private final Long id;
    private final String name;

    private Room room;
    private Person currentUser;
    private long useCount = 0;

    protected AbstractSportEquipment(long id, String name) {
        this.id = id;
        this.name = name;
    }
    protected AbstractSportEquipment(String name) {
        this(RandomGenerator.getDefault().nextLong(1, Long.MAX_VALUE), name);
    }
    @Override
    public long getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean inUse() {
        return currentUser != null;
    }

    @Override
    public Person getCurrentUser() {
        return currentUser;
    }

    @Override
    public boolean tryUse(Person user) {
        if (currentUser != null) {
            return false;
        }
        currentUser = user;
        useCount++;
        return true;
    }

    @Override
    public void release() {
        currentUser = null;
    }

    @Override
    public long getUseCount() {
        return useCount;
    }

    @Override
    public void setRoom(Room room) {
        this.room = room;
    }

    @Override
    public Room getRoom() {
        return room;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", name='" + name + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AbstractSportEquipment that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
