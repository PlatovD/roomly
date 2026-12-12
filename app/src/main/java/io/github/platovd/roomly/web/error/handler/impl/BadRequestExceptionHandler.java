package io.github.platovd.roomly.web.error.handler.impl;

import io.github.platovd.roomly.web.error.WebError;

import io.github.platovd.roomly.web.error.handler.WebExceptionHandler;
import java.time.format.DateTimeParseException;

public class BadRequestExceptionHandler implements WebExceptionHandler {

    @Override
    public boolean supports(Throwable exception) {
        return exception instanceof IllegalArgumentException || exception instanceof DateTimeParseException;
    }

    @Override
    public WebError handle(Throwable exception) {
        return new WebError(400, "BAD_REQUEST", exception.getMessage());
    }
}
