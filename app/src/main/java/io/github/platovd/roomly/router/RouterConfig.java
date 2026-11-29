package io.github.platovd.roomly.router;

import java.util.List;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.controller.BookingController;
import io.github.platovd.roomly.controller.EquipmentController;
import io.github.platovd.roomly.controller.RoomController;
import io.github.platovd.roomly.controller.UserController;
import io.github.platovd.roomly.controller.core.Handler;
import io.github.platovd.roomly.controller.core.Response;
import io.github.platovd.roomly.middleware.MiddlewareConfig;

@AutoCreate
public class RouterConfig {

    @AutoInject
    private MiddlewareConfig middlewareConfig;

    @AutoInject
    private RoomController roomController;

    @AutoInject
    private UserController userController;

    @AutoInject
    private EquipmentController equipmentController;

    @AutoInject
    private BookingController bookingController;

    private Handler pipelineHandler;

    public Handler entryPoint() {
        if (pipelineHandler == null) {
            Dispatcher dispatcher = new Dispatcher();

            dispatcher
                    .register(Path.of("help", req -> Response.ok("Available paths:\n" + dispatcher.describeRoutes()), "Show all routes"))
                    .registerAll(Path.group("rooms", List.of(
                            Path.of("create", roomController::create, "Create meeting room"),
                            Path.of("list", roomController::list, "List all rooms"),
                            Path.of("get", roomController::getById, "Get room by UUID"),
                            Path.of("update", roomController::update, "Update room"),
                            Path.of("delete", roomController::delete, "Delete room")
                    )))
                    .registerAll(Path.group("users", List.of(
                            Path.of("create", userController::create, "Create user"),
                            Path.of("list", userController::list, "List all users"),
                            Path.of("get", userController::getById, "Get user by UUID"),
                            Path.of("update", userController::update, "Update user"),
                            Path.of("delete", userController::delete, "Delete user")
                    )))
                    .registerAll(Path.group("equipment", List.of(
                            Path.of("create", equipmentController::create, "Add equipment"),
                            Path.of("list", equipmentController::list, "List all equipment"),
                            Path.of("by-room", equipmentController::listByRoom, "List room equipment"),
                            Path.of("assign", equipmentController::assignToRoom, "Assign equipment to room"),
                            Path.of("delete", equipmentController::delete, "Delete equipment")
                    )))
                    .registerAll(Path.group("bookings", List.of(
                            Path.of("create", bookingController::book, "Book a room"),
                            Path.of("list", bookingController::list, "List all bookings"),
                            Path.of("schedule", bookingController::scheduleByRoom, "Room schedule"),
                            Path.of("reschedule", bookingController::reschedule, "Reschedule booking"),
                            Path.of("cancel", bookingController::cancel, "Cancel booking"),
                            Path.of("delete", bookingController::delete, "Delete booking")
                    )));

            pipelineHandler = middlewareConfig.wrap(dispatcher);
        }
        return pipelineHandler;
    }
}

