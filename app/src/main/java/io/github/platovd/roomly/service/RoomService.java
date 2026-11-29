package io.github.platovd.roomly.service;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.domain.exception.NotFoundException;
import io.github.platovd.roomly.domain.model.Room;
import io.github.platovd.roomly.repository.RoomRepository;
import io.github.platovd.roomly.service.validator.RoomValidator;

import java.util.List;
import java.util.UUID;

@AutoCreate
public class RoomService {

    @AutoInject
    private RoomRepository roomRepository;

    @AutoInject
    private RoomValidator roomValidator;

    public Room create(String name, int capacity, int floor) {
        roomValidator.validate(name, capacity, floor);
        Room room = new Room(null, name.trim(), capacity, floor);
        return roomRepository.save(room);
    }

    public Room getById(UUID id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room with id=" + id + " not found"));
    }

    public List<Room> getAll() {
        return roomRepository.findAll();
    }

    public Room update(UUID id, String name, int capacity, int floor) {
        roomValidator.validate(name, capacity, floor);
        Room existing = getById(id);
        existing.setName(name.trim());
        existing.setCapacity(capacity);
        existing.setFloor(floor);
        return roomRepository.save(existing);
    }

    public void delete(UUID id) {
        if (!roomRepository.deleteById(id)) {
            throw new NotFoundException("Room with id=" + id + " not found");
        }
    }
}
