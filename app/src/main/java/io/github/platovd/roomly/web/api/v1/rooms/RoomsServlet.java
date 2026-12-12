package io.github.platovd.roomly.web.api.v1.rooms;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.domain.model.Room;
import io.github.platovd.roomly.service.RoomService;
import io.github.platovd.roomly.web.api.BaseApiServlet;
import io.github.platovd.roomly.web.api.v1.rooms.dto.RoomRequest;
import io.github.platovd.roomly.web.api.v1.rooms.dto.RoomResponse;
import io.github.platovd.roomly.web.http.HttpSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@AutoCreate
@WebServlet(urlPatterns = {"/api/v1/rooms", "/api/v1/rooms/*"})
public class RoomsServlet extends BaseApiServlet {

    @AutoInject
    private RoomService roomService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = path(request);
        if (path.isEmpty()) {
            List<RoomResponse> rooms = roomService.getAll().stream().map(RoomResponse::from).toList();
            json.write(response, 200, rooms);
            return;
        }
        UUID id = HttpSupport.uuid(path);
        json.write(response, 200, RoomResponse.from(roomService.getById(id)));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!path(request).isEmpty()) {
            throw HttpSupport.methodNotAllowed("POST", "GET", "PUT", "DELETE");
        }
        RoomRequest body = json.read(request, RoomRequest.class);
        Room created = roomService.create(body.name(), body.capacity(), body.floor());
        json.write(response, 201, RoomResponse.from(created));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UUID id = id(request);
        RoomRequest body = json.read(request, RoomRequest.class);
        Room updated = roomService.update(id, body.name(), body.capacity(), body.floor());
        json.write(response, 200, RoomResponse.from(updated));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        UUID id = id(request);
        roomService.delete(id);
        response.setStatus(204);
    }
}
