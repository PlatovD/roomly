package io.github.platovd.roomly.service.validator;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.domain.exception.BookingConflictException;
import io.github.platovd.roomly.domain.exception.ValidationException;
import io.github.platovd.roomly.domain.model.Booking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@AutoCreate
public class BookingValidator {

    public void validateCreate(String title, LocalDateTime startTime, LocalDateTime endTime) {
        if (title == null || title.isBlank()) {
            throw new ValidationException("Meeting title must not be empty");
        }
        validateTimeRange(startTime, endTime);
    }

    public void validateTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new ValidationException("Start time and end time must not be null");
        }
        if (!startTime.isBefore(endTime)) {
            throw new ValidationException("Start time must be strictly before end time");
        }
    }

    public void validateNoOverlap(UUID roomId, LocalDateTime start, LocalDateTime end,
                                  List<Booking> candidateOverlaps, UUID excludeBookingId) {
        boolean hasConflict = candidateOverlaps.stream()
                .anyMatch(b -> !b.getId().equals(excludeBookingId));

        if (hasConflict) {
            throw new BookingConflictException(
                    "Time slot [" + start + " - " + end + "] is already occupied for room id=" + roomId
            );
        }
    }
}
