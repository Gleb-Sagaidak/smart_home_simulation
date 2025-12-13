package cz.cvut.fel.omo.people;

import cz.cvut.fel.omo.domain.Placeable;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.Visitable;

import java.util.Objects;
import java.util.UUID;

public class Person implements Placeable{
    private final UUID id;
    private final String name;
    private Room room;

    public Person(UUID id, String name) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
    }

    @Override
    public void setRoom(Room room) {
        this.room = room;
    }

    @Override
    public Room getRoom() {
        return room;
    }
}
