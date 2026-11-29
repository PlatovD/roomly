package io.github.platovd.roomly.domain.exception;

public class BookingConflictException extends DomainException {
    public BookingConflictException(String message) {
        super(message);
    }
}