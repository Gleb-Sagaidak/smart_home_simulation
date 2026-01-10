package cz.cvut.fel.omo.domain;

import cz.cvut.fel.omo.reports.HouseVisitor;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a floor in the house containing multiple rooms.
 */
public class Floor implements Visitable {
    private final int level;
    private final List<Room> rooms = new ArrayList<>();

    /**
     * @param level the floor number (e.g., 0 for ground floor).
     */
    public Floor(int level) {
        this.level = level;
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    /**
     * @return a defensive copy of the rooms on this floor.
     */
    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    public int getLevel() {
        return level;
    }

    /**
     * Visits this floor and recursively visits all contained rooms.
     */
    @Override
    public void accept(HouseVisitor visitor) {
        visitor.visit(this);
        for (Room room : rooms) {
            room.accept(visitor);
        }
    }
}
