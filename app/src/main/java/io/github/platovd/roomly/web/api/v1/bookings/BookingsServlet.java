package io.github.platovd.roomly.web.api.v1.bookings;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.domain.model.Booking;
import io.github.platovd.roomly.service.BookingService;
import io.github.platovd.roomly.web.api.BaseApiServlet;
import io.github.platovd.roomly.web.api.v1.bookings.dto.BookingRequest;
import io.github.platovd.roomly.web.api.v1.bookings.dto.BookingResponse;
import io.github.platovd.roomly.web.api.v1.bookings.dto.RescheduleBookingRequest;
import io.github.platovd.roomly.web.http.HttpSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@AutoCreate
@WebServlet(urlPatterns = {"/api/v1/bookings", "/api/v1/bookings/*"})
public class BookingsServlet extends BaseApiServlet {

    @AutoInject
    private BookingService bookingService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = path(request);
        if (path.isEmpty()) {
            List<BookingResponse> bookings = bookingService.getAll().stream()
                    .map(BookingResponse::from)
                    .toList();
            json.write(response, 200, bookings);
            return;
        }

        if ("schedule".equals(path)) {
            UUID roomId = HttpSupport.uuid(HttpSupport.requiredQuery(request, "roomId"));
            List<BookingResponse> schedule = bookingService.getScheduleForRoom(roomId).stream()
                    .map(BookingResponse::from)
                    .toList();
            json.write(response, 200, schedule);
            return;
        }

        throw HttpSupport.notFound("Booking lookup by id is not supported");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = path(request);
        if (path.isEmpty()) {
            BookingRequest body = json.read(request, BookingRequest.class);
            Booking created = bookingService.book(
                    body.roomId(), body.userId(), body.title(), body.startTime(), body.endTime()
            );
            json.write(response, 201, BookingResponse.from(created));
            return;
        }

        String[] parts = path.split("/");
        if (parts.length == 2 && "cancel".equals(parts[1])) {
            UUID id = HttpSupport.uuid(parts[0]);
            Booking cancelled = bookingService.cancel(id);
            json.write(response, 200, BookingResponse.from(cancelled));
            return;
        }

        throw HttpSupport.notFound("Unknown bookings path");
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UUID id = id(request);
        RescheduleBookingRequest body = json.read(request, RescheduleBookingRequest.class);
        Booking updated = bookingService.reschedule(id, body.startTime(), body.endTime());
        json.write(response, 200, BookingResponse.from(updated));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        UUID id = id(request);
        bookingService.delete(id);
        response.setStatus(204);
    }
}
