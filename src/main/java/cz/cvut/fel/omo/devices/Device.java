package cz.cvut.fel.omo.devices;

import cz.cvut.fel.omo.domain.Placeable;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.Visitable;
import cz.cvut.fel.omo.reports.HouseVisitor;

public class Device implements Visitable, Placeable {
    @Override
    public void setRoom(Room room) {

    }

    @Override
    public Room getRoom() {
        return null;
    }

    @Override
    public void accept(HouseVisitor visitor) {
        visitor.visit(this);
    }
}