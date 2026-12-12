package io.github.platovd.roomly.web.api.v1.bookings.dto;

import java.time.LocalDateTime;

public record RescheduleBookingRequest(
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
