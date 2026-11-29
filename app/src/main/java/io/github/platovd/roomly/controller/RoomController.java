package io.github.platovd.roomly.controller;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.controller.core.EntitySelector;
import io.github.platovd.roomly.controller.core.Request;
import io.github.platovd.roomly.controller.core.Response;
import io.github.platovd.roomly.domain.model.Room;
import io.github.platovd.roomly.service.RoomService;

import java.util.List;
import java.util.UUID;

@AutoCreate
public class RoomController {

    @AutoInject
    private RoomService roomService;

    @AutoInject
    private EntitySelector selector;

    public Response create(Request req) {
        String name = req.param("name", "Room name");
        int capacity = Integer.parseInt(req.param("capacity", "Capacity"));
        int floor = Integer.parseInt(req.param("floor", "Floor"));
        Room created = roomService.create(name, capacity, floor);
        return Response.ok("Room created (id=" + created.getId() + ")", created);
    }

    public Response list(Request req) {
        List<Room> rooms = roomService.getAll();
        return Response.ok("Total rooms: " + rooms.size(), rooms);
    }

    public Response getById(Request req) {
        UUID id = selectRoomId(req);
        return Response.ok("Room found", roomService.getById(id));
    }

    public Response update(Request req) {
        UUID id = selectRoomId(req);
        String name = req.param("name", "New room name");
        int capacity = Integer.parseInt(req.param("capacity", "New capacity"));
        int floor = Integer.parseInt(req.param("floor", "New floor"));
        Room updated = roomService.update(id, name, capacity, floor);
        return Response.ok("Room updated", updated);
    }

    public Response delete(Request req) {
        UUID id = selectRoomId(req);
        roomService.delete(id);
        return Response.ok("Room deleted");
    }

    private UUID selectRoomId(Request req) {
        return selector.selectId(
                req, "id", "Room",
                roomService::getAll,
                r -> r.getName() + " (floor " + r.getFloor() + ", cap " + r.getCapacity() + ")"
        );
    }
}
