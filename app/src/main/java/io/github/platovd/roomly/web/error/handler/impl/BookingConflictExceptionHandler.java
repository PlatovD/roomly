package io.github.platovd.roomly.web.error.handler.impl;

import io.github.platovd.roomly.domain.exception.BookingConflictException;
import io.github.platovd.roomly.web.error.WebError;
import io.github.platovd.roomly.web.error.handler.WebExceptionHandler;

public class BookingConflictExceptionHandler implements WebExceptionHandler {

    @Override
    public boolean supports(Throwable exception) {
        return exception instanceof BookingConflictException;
    }

    @Override
    public WebError handle(Throwable exception) {
        return new WebError(409, "BOOKING_CONFLICT", exception.getMessage());
    }
}
