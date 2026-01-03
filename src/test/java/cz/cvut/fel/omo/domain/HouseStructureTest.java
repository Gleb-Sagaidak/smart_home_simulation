package cz.cvut.fel.omo.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HouseStructureTest {

    @Test
    void testHouseHierarchy() {
        House house = new House();
        Floor f1 = new Floor(1);
        Room r1 = new Room("Kitchen", RoomType.KITCHEN, f1);

        f1.addRoom(r1);
        house.addFloor(f1);

        assertEquals(1, house.getFloors().size());
        assertEquals(1, house.getFloors().get(0).getRooms().size());
        assertEquals("Kitchen", house.getFloors().get(0).getRooms().get(0).getName());
    }

    @Test
    void testIterator() {
        House house = new House();
        Floor f1 = new Floor(1);
        Room r1 = new Room("K1", RoomType.KITCHEN, f1);
        Room r2 = new Room("K2", RoomType.KITCHEN, f1);

        f1.addRoom(r1);
        f1.addRoom(r2);
        house.addFloor(f1);

        int count = 0;
        for (Visitable v : house) {
            count++;
        }

        // House(1) + Floor(1) + Rooms(2) = 4
        assertEquals(4, count);
    }
}