package io.github.platovd.roomly.web.api.v1.users;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.domain.model.User;
import io.github.platovd.roomly.service.UserService;
import io.github.platovd.roomly.web.api.BaseApiServlet;
import io.github.platovd.roomly.web.api.v1.users.dto.UserRequest;
import io.github.platovd.roomly.web.api.v1.users.dto.UserResponse;
import io.github.platovd.roomly.web.http.HttpSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@AutoCreate
@WebServlet(urlPatterns = {"/api/v1/users", "/api/v1/users/*"})
public class UsersServlet extends BaseApiServlet {

    @AutoInject
    private UserService userService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = path(request);
        if (path.isEmpty()) {
            List<UserResponse> users = userService.getAll().stream().map(UserResponse::from).toList();
            json.write(response, 200, users);
            return;
        }
        UUID id = HttpSupport.uuid(path);
        json.write(response, 200, UserResponse.from(userService.getById(id)));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!path(request).isEmpty()) {
            throw HttpSupport.methodNotAllowed("POST", "GET", "PUT", "DELETE");
        }
        UserRequest body = json.read(request, UserRequest.class);
        User created = userService.create(body.fullName(), body.email(), body.department());
        json.write(response, 201, UserResponse.from(created));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UUID id = id(request);
        UserRequest body = json.read(request, UserRequest.class);
        User updated = userService.update(id, body.fullName(), body.email(), body.department());
        json.write(response, 200, UserResponse.from(updated));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        UUID id = id(request);
        userService.delete(id);
        response.setStatus(204);
    }
}
