package io.github.platovd.roomly.controller;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.controller.core.EntitySelector;
import io.github.platovd.roomly.controller.core.Request;
import io.github.platovd.roomly.controller.core.Response;
import io.github.platovd.roomly.domain.model.User;
import io.github.platovd.roomly.service.UserService;

import java.util.List;
import java.util.UUID;

@AutoCreate
public class UserController {

    @AutoInject
    private UserService userService;

    @AutoInject
    private EntitySelector selector;

    public Response create(Request req) {
        String fullName = req.param("name", "Full name");
        String email = req.param("email", "Email");
        String department = req.param("department", "Department");
        User created = userService.create(fullName, email, department);
        return Response.ok("User created (id=" + created.getId() + ")", created);
    }

    public Response list(Request req) {
        List<User> users = userService.getAll();
        return Response.ok("Total users: " + users.size(), users);
    }

    public Response getById(Request req) {
        UUID id = selectUserId(req);
        return Response.ok("User found", userService.getById(id));
    }

    public Response update(Request req) {
        UUID id = selectUserId(req);
        String fullName = req.param("name", "New full name");
        String email = req.param("email", "New email");
        String department = req.param("department", "New department");
        User updated = userService.update(id, fullName, email, department);
        return Response.ok("User updated", updated);
    }

    public Response delete(Request req) {
        UUID id = selectUserId(req);
        userService.delete(id);
        return Response.ok("User deleted");
    }

    private UUID selectUserId(Request req) {
        return selector.selectId(
                req, "id", "User",
                userService::getAll,
                u -> u.getFullName() + " <" + u.getEmail() + ">"
        );
    }
}
