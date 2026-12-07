package io.github.platovd.roomly.controller;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.controller.core.EntitySelector;
import io.github.platovd.roomly.controller.core.Request;
import io.github.platovd.roomly.controller.core.Response;
import io.github.platovd.roomly.domain.model.Equipment;
import io.github.platovd.roomly.domain.model.EquipmentStatus;
import io.github.platovd.roomly.service.EquipmentService;
import io.github.platovd.roomly.service.RoomService;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@AutoCreate
public class EquipmentController {

    @AutoInject
    private EquipmentService equipmentService;

    @AutoInject
    private RoomService roomService;

    @AutoInject
    private EntitySelector selector;

    public Response create(Request req) {
        String name = req.param("name", "Equipment name");
        String invNumber = req.param("inventoryNumber", "Inventory number");
        UUID roomId = selectOptionalRoomId(req, "Room");
        EquipmentStatus status = EquipmentStatus.valueOf(
                req.param("status", "Status " + Arrays.toString(EquipmentStatus.values())).toUpperCase()
        );
        Equipment created = equipmentService.create(name, invNumber, roomId, status);
        return Response.ok("Equipment created (id=" + created.getId() + ")", created);
    }

    public Response list(Request req) {
        List<Equipment> items = equipmentService.getAll();
        return Response.ok("Total equipment: " + items.size(), items);
    }

    public Response listByRoom(Request req) {
        UUID roomId = selectRoomId(req);
        List<Equipment> items = equipmentService.getByRoomId(roomId);
        return Response.ok("Equipment in room: " + items.size(), items);
    }

    public Response assignToRoom(Request req) {
        UUID eqId = selectEquipmentId(req);
        UUID roomId = selectOptionalRoomId(req, "Target Room");
        Equipment updated = equipmentService.assignToRoom(eqId, roomId);
        return Response.ok("Equipment room assignment updated", updated);
    }

    public Response delete(Request req) {
        UUID id = selectEquipmentId(req);
        equipmentService.delete(id);
        return Response.ok("Equipment deleted");
    }

    private UUID selectEquipmentId(Request req) {
        return selector.selectId(
                req, "id", "Equipment",
                equipmentService::getAll,
                e -> e.getName() + " [" + e.getInventoryNumber() + "]"
        );
    }

    private UUID selectRoomId(Request req) {
        return selector.selectId(
                req, "roomId", "Room",
                roomService::getAll,
                r -> r.getName() + " (floor " + r.getFloor() + ")"
        );
    }

    private UUID selectOptionalRoomId(Request req, String title) {
        return selector.selectOptionalId(
                req, "roomId", title,
                roomService::getAll,
                r -> r.getName() + " (floor " + r.getFloor() + ")"
        );
    }
}
