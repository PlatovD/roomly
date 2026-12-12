package io.github.platovd.roomly.web.error.handler.impl;

import io.github.platovd.roomly.domain.exception.ValidationException;
import io.github.platovd.roomly.web.error.WebError;
import io.github.platovd.roomly.web.error.handler.WebExceptionHandler;

public class ValidationExceptionHandler implements WebExceptionHandler {

    @Override
    public boolean supports(Throwable exception) {
        return exception instanceof ValidationException;
    }

    @Override
    public WebError handle(Throwable exception) {
        return new WebError(400, "VALIDATION_ERROR", exception.getMessage());
    }
}
