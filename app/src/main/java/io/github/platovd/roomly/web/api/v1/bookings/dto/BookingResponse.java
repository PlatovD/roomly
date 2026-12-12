package io.github.platovd.roomly.web.api.v1.bookings.dto;

import io.github.platovd.roomly.domain.model.Booking;
import io.github.platovd.roomly.domain.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID roomId,
        UUID userId,
        String title,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BookingStatus status
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getRoomId(),
                booking.getUserId(),
                booking.getTitle(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getStatus()
        );
    }
}
