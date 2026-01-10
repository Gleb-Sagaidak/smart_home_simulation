package cz.cvut.fel.omo.domain;

/**
 * Interface for any object that can be physically located within a {@link Room}.
 * (e.g., Devices, SportEquipment).
 */
public interface Placeable {
    void setRoom(Room room);
    Room getRoom();
}
