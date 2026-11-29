package io.github.platovd.roomly.controller;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.controller.core.EntitySelector;
import io.github.platovd.roomly.controller.core.Request;
import io.github.platovd.roomly.controller.core.Response;
import io.github.platovd.roomly.domain.model.Booking;
import io.github.platovd.roomly.service.BookingService;
import io.github.platovd.roomly.service.RoomService;
import io.github.platovd.roomly.service.UserService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@AutoCreate
public class BookingController {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @AutoInject
    private BookingService bookingService;

    @AutoInject
    private RoomService roomService;

    @AutoInject
    private UserService userService;

    @AutoInject
    private EntitySelector selector;

    public Response book(Request req) {
        UUID roomId = selectRoomId(req);
        UUID userId = selectUserId(req);
        String title = req.param("title", "Meeting title");
        LocalDateTime start = LocalDateTime.parse(req.param("start", "Start time (yyyy-MM-dd HH:mm)"), FORMATTER);
        LocalDateTime end = LocalDateTime.parse(req.param("end", "End time (yyyy-MM-dd HH:mm)"), FORMATTER);

        Booking created = bookingService.book(roomId, userId, title, start, end);
        return Response.ok("Booking confirmed (id=" + created.getId() + ")", created);
    }

    public Response list(Request req) {
        List<Booking> bookings = bookingService.getAll();
        return Response.ok("Total bookings: " + bookings.size(), bookings);
    }

    public Response scheduleByRoom(Request req) {
        UUID roomId = selectRoomId(req);
        List<Booking> schedule = bookingService.getScheduleForRoom(roomId);
        return Response.ok("Schedule entries: " + schedule.size(), schedule);
    }

    public Response reschedule(Request req) {
        UUID bookingId = selectBookingId(req);
        LocalDateTime newStart = LocalDateTime.parse(req.param("start", "New start time (yyyy-MM-dd HH:mm)"), FORMATTER);
        LocalDateTime newEnd = LocalDateTime.parse(req.param("end", "New end time (yyyy-MM-dd HH:mm)"), FORMATTER);

        Booking updated = bookingService.reschedule(bookingId, newStart, newEnd);
        return Response.ok("Booking rescheduled", updated);
    }

    public Response cancel(Request req) {
        UUID bookingId = selectBookingId(req);
        Booking cancelled = bookingService.cancel(bookingId);
        return Response.ok("Booking cancelled", cancelled);
    }

    public Response delete(Request req) {
        UUID bookingId = selectBookingId(req);
        bookingService.delete(bookingId);
        return Response.ok("Booking deleted");
    }

    private UUID selectBookingId(Request req) {
        return selector.selectId(
                req, "id", "Booking",
                bookingService::getAll,
                b -> b.getTitle() + " [" + b.getStartTime() + " -> " + b.getEndTime() + "] (" + b.getStatus() + ")"
        );
    }

    private UUID selectRoomId(Request req) {
        return selector.selectId(
                req, "roomId", "Room",
                roomService::getAll,
                r -> r.getName() + " (floor " + r.getFloor() + ", cap " + r.getCapacity() + ")"
        );
    }

    private UUID selectUserId(Request req) {
        return selector.selectId(
                req, "userId", "User",
                userService::getAll,
                u -> u.getFullName() + " <" + u.getEmail() + ">"
        );
    }
}

