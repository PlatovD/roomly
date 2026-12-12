package io.github.platovd.roomly.web.api.v1.bookings.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookingRequest(
        UUID roomId,
        UUID userId,
        String title,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
