package io.github.platovd.roomly.web.api.v1.equipment;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.domain.model.Equipment;
import io.github.platovd.roomly.service.EquipmentService;
import io.github.platovd.roomly.web.api.BaseApiServlet;
import io.github.platovd.roomly.web.api.v1.equipment.dto.AssignEquipmentRequest;
import io.github.platovd.roomly.web.api.v1.equipment.dto.EquipmentRequest;
import io.github.platovd.roomly.web.api.v1.equipment.dto.EquipmentResponse;
import io.github.platovd.roomly.web.http.HttpSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@AutoCreate
@WebServlet(urlPatterns = {"/api/v1/equipment", "/api/v1/equipment/*"})
public class EquipmentServlet extends BaseApiServlet {

    @AutoInject
    private EquipmentService equipmentService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = path(request);
        if (path.isEmpty()) {
            List<EquipmentResponse> items = equipmentService.getAll().stream()
                    .map(EquipmentResponse::from)
                    .toList();
            json.write(response, 200, items);
            return;
        }

        String[] parts = path.split("/");
        if (parts.length == 2 && "by-room".equals(parts[0])) {
            UUID roomId = HttpSupport.uuid(parts[1]);
            List<EquipmentResponse> items = equipmentService.getByRoomId(roomId).stream()
                    .map(EquipmentResponse::from)
                    .toList();
            json.write(response, 200, items);
            return;
        }

        throw HttpSupport.notFound("Unknown equipment path");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = path(request);
        if (path.isEmpty()) {
            EquipmentRequest body = json.read(request, EquipmentRequest.class);
            Equipment created = equipmentService.create(
                    body.name(), body.inventoryNumber(), body.roomId(), body.status()
            );
            json.write(response, 201, EquipmentResponse.from(created));
            return;
        }

        String[] parts = path.split("/");
        if (parts.length == 2 && "assign".equals(parts[1])) {
            UUID id = HttpSupport.uuid(parts[0]);
            AssignEquipmentRequest body = json.read(request, AssignEquipmentRequest.class);
            Equipment updated = equipmentService.assignToRoom(id, body.roomId());
            json.write(response, 200, EquipmentResponse.from(updated));
            return;
        }

        throw HttpSupport.notFound("Unknown equipment path");
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) {
        throw HttpSupport.methodNotAllowed("PUT", "GET", "POST", "DELETE");
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        UUID id = id(request);
        equipmentService.delete(id);
        response.setStatus(204);
    }
}
