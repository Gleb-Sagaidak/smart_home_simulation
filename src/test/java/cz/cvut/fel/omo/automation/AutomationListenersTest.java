package cz.cvut.fel.omo.automation;

import cz.cvut.fel.omo.devices.ConsumptionProfile;
import cz.cvut.fel.omo.devices.ConsumptionType;
import cz.cvut.fel.omo.devices.Fridge;
import cz.cvut.fel.omo.devices.Window;
import cz.cvut.fel.omo.domain.Floor;
import cz.cvut.fel.omo.domain.House;
import cz.cvut.fel.omo.domain.Room;
import cz.cvut.fel.omo.domain.RoomType;
import cz.cvut.fel.omo.events.Event;
import cz.cvut.fel.omo.events.EventBus;
import cz.cvut.fel.omo.events.EventSource;
import cz.cvut.fel.omo.events.EventType;
import cz.cvut.fel.omo.events.Priority;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AutomationListenersTest {

    private static final ConsumptionProfile CP =
            new ConsumptionProfile(ConsumptionType.ELECTRICITY, "kWh", 1.0);

    @Test
    void windAlert_closes_eachWindow_once() {
        House house = houseWithDevices(
                new SpyWindow("w1"),
                new SpyWindow("w2")
        );

        EventBus bus = new EventBus();
        WindAutoCloser listener = new WindAutoCloser(house);

        bus.subscribe(listener);

        bus.publish(Event.create(EventType.WIND_ALERT, EventSource.system(0), Priority.HIGH));

        SpyWindow w1 = (SpyWindow) house.getFloors().get(0).getRooms().get(0).getDevices().get(0);
        SpyWindow w2 = (SpyWindow) house.getFloors().get(0).getRooms().get(0).getDevices().get(1);

        assertEquals(1, w1.turnOffCalls);
        assertEquals(1, w2.turnOffCalls);
    }

    @Test
    void windAutoCloser_subscription_is_idempotent_sameInstance() {
        House house = houseWithDevices(new SpyWindow("w1"));

        EventBus bus = new EventBus();
        WindAutoCloser listener = new WindAutoCloser(house);

        bus.subscribe(listener);
        bus.subscribe(listener);

        bus.publish(Event.create(EventType.WIND_ALERT, EventSource.system(0), Priority.HIGH));

        SpyWindow w1 = (SpyWindow) house.getFloors().get(0).getRooms().get(0).getDevices().get(0);
        assertEquals(1, w1.turnOffCalls);
    }

    @Test
    void fridgeEmpty_restocks_eachFridge_once_and_subscription_idempotent() {
        SpyFridge f1 = new SpyFridge("f1");
        SpyFridge f2 = new SpyFridge("f2");
        House house = houseWithDevices(f1, f2);

        EventBus bus = new EventBus();
        RestockListener listener = new RestockListener(house, 5);

        bus.subscribe(listener);
        bus.subscribe(listener);

        bus.publish(Event.create(EventType.FRIDGE_EMPTY, EventSource.system(0), Priority.NORMAL));

        assertEquals(1, f1.restockCalls);
        assertEquals(1, f2.restockCalls);
    }

    private static House houseWithDevices(Object... devices) {
        House house = new House();
        Floor floor = new Floor(0);
        house.addFloor(floor);

        Room room = new Room("kitchen", RoomType.KITCHEN, floor);
        floor.addRoom(room);

        for (Object d : devices) {
            room.addDevice((cz.cvut.fel.omo.devices.Device) d);
        }
        return house;
    }

    private static final class SpyWindow extends Window {
        int turnOffCalls = 0;

        SpyWindow(String name) {
            super(name, CP);
        }

        @Override
        public void turnOff() {
            turnOffCalls++;
            super.turnOff();
        }
    }

    private static final class SpyFridge extends Fridge {
        int restockCalls = 0;

        SpyFridge(String name) {
            super(name, CP);
        }

        @Override
        public void restock(int amount) {
            restockCalls++;
            super.restock(amount);
        }
    }
}
