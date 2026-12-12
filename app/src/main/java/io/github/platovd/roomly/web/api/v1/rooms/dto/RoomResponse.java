package io.github.platovd.roomly.web.api.v1.rooms.dto;

import io.github.platovd.roomly.domain.model.Room;

import java.util.UUID;

public record RoomResponse(
        UUID id,
        String name,
        int capacity,
        int floor
) {
    public static RoomResponse from(Room room) {
        return new RoomResponse(room.getId(), room.getName(), room.getCapacity(), room.getFloor());
    }
}
