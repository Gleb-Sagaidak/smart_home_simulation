package cz.cvut.fel.omo.domain;

import cz.cvut.fel.omo.reports.HouseVisitor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class House implements Visitable, Iterable<Visitable> {
    private final List<Floor> floors = new ArrayList<>();

    public void addFloor(Floor floor) {
        floors.add(floor);
    }

    public List<Floor> getFloors() {
        return new ArrayList<>(floors);
    }

    @Override
    public void accept(HouseVisitor visitor) {
        visitor.visit(this);
        for (Floor floor : floors) {
            floor.accept(visitor);
        }
        visitor.finish();
    }

    @Override
    public Iterator<Visitable> iterator() {
        return new HouseIterator(this);
    }
}
