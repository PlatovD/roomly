package io.github.platovd.roomly.domain.model;

import io.github.platovd.roomly.orm.annotation.Table;
import java.util.UUID;

@Table("Room")
public class Room extends BaseEntity {

    private String name;
    private int capacity;
    private int floor;

    protected Room() {

    }

    public Room(UUID id, String name, int capacity, int floor) {
        super(id);
        this.name = name;
        this.capacity = capacity;
        this.floor = floor;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    @Override
    public String toString() {
        return "Room{" +
                "name='" + name + '\'' +
                ", capacity=" + capacity +
                ", floor=" + floor +
                '}';
    }
}
