package cz.cvut.fel.omo.domain;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Stack;

public class HouseIterator implements Iterator<Visitable> {
    private final Stack<Visitable> stack = new Stack<>();

    public HouseIterator(House house) {
        if (house != null) {
            this.stack.push(house);
        }
    }

    @Override
    public boolean hasNext() {
        return !stack.isEmpty();
    }

    @Override
    public Visitable next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }

        Visitable current = stack.pop();

        if (current instanceof House) {
            House house = (House) current;
            List<Floor> floors = house.getFloors();
            for (int i = floors.size() - 1; i >= 0; i--) {
                stack.push(floors.get(i));
            }
        }
        else if (current instanceof Floor) {
            Floor floor = (Floor) current;
            List<Room> rooms = floor.getRooms();
            for (int i = rooms.size() - 1; i >= 0; i--) {
                stack.push(rooms.get(i));
            }
        }
        return current;
    }
}