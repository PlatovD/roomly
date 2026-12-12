package io.github.platovd.roomly.web.api.v1.rooms.dto;

public record RoomRequest(
        String name,
        int capacity,
        int floor
) {
}
