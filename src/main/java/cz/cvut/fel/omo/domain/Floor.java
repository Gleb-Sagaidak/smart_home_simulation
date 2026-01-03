package cz.cvut.fel.omo.domain;

import cz.cvut.fel.omo.reports.HouseVisitor;
import java.util.ArrayList;
import java.util.List;

public class Floor implements Visitable {
    private final int level;
    private final List<Room> rooms = new ArrayList<>();

    public Floor(int level) {
        this.level = level;
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    public int getLevel() {
        return level;
    }

    @Override
    public void accept(HouseVisitor visitor) {
        visitor.visit(this);
        for (Room room : rooms) {
            room.accept(visitor);
        }
    }
}
