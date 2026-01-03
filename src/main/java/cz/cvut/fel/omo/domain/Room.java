package cz.cvut.fel.omo.domain;

import cz.cvut.fel.omo.devices.Device;
import cz.cvut.fel.omo.people.Person;
import cz.cvut.fel.omo.reports.HouseVisitor;

import java.util.ArrayList;
import java.util.List;

public class Room implements Visitable {
    private final String name;
    private final RoomType type;
    private final Floor floor;
    private final List<Device> devices = new ArrayList<>();
    private final List<Person> people = new ArrayList<>();

    public Room(String name, RoomType type, Floor floor) {
        this.name = name;
        this.type = type;
        this.floor = floor;
    }

    public void addDevice(Device device) {
        devices.add(device);
        device.setRoom(this);
    }

    public void addPerson(Person person) {
        people.add(person);
        person.setRoom(this);
    }

    public String getName() {
        return name;
    }

    public RoomType getType() {
        return type;
    }

    public Floor getFloor() {
        return floor;
    }

    public List<Device> getDevices() {
        return new ArrayList<>(devices);
    }

    public List<Person> getPeople() {
        return new ArrayList<>(people);
    }

    @Override
    public void accept(HouseVisitor visitor) {
        visitor.visit(this);
        for (Person person : people) {
            person.accept(visitor);
        }
        for (Device device : devices) {
            device.accept(visitor);
        }
    }
}
