package cz.cvut.fel.omo.people;

import cz.cvut.fel.omo.domain.Placeable;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.Visitable;
import cz.cvut.fel.omo.reports.HouseVisitor;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a human inhabitant of the smart home.
 * Each person has a unique ID, a specific {@link Role}, and current location (Room).
 */
public class Person implements Placeable, Visitable {
    private final UUID id;
    private final String name;
    private Room room;
    private final Role role;

    /**
     * @param id unique identifier.
     * @param name display name of the person.
     * @param role family role (determines permissions).
     */
    public Person(UUID id, String name, Role role) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.role = Objects.requireNonNull(role);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }
    public Role getRole() { return role; }

    @Override
    public void setRoom(Room room) {
        this.room = room;
    }

    @Override
    public Room getRoom() {
        return room;
    }

    /**
     * Accepts a visitor for reporting purposes.
     */
    @Override
    public void accept(HouseVisitor visitor) {
        visitor.visit(this);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
