package cz.cvut.fel.omo.domain;

import cz.cvut.fel.omo.reports.HouseVisitor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The root entity of the Smart Home hierarchy.
 * Contains floors and acts as the entry point for visitors and iterators.
 */
public class House implements Visitable, Iterable<Visitable> {
    private final List<Floor> floors = new ArrayList<>();

    public void addFloor(Floor floor) {
        floors.add(floor);
    }

    /**
     * @return a defensive copy of the floors list.
     */
    public List<Floor> getFloors() {
        return new ArrayList<>(floors);
    }

    /**
     * Visits the house, recursively visits all floors, and triggers {@code visitor.finish()}.
     */
    @Override
    public void accept(HouseVisitor visitor) {
        visitor.visit(this);
        for (Floor floor : floors) {
            floor.accept(visitor);
        }
        visitor.finish();
    }

    /**
     * @return a custom iterator to traverse the house structure (floors, rooms, devices).
     */
    @Override
    public Iterator<Visitable> iterator() {
        return new HouseIterator(this);
    }
}
