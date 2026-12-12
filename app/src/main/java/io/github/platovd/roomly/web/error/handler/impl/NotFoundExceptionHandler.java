package io.github.platovd.roomly.web.error.handler.impl;

import io.github.platovd.roomly.domain.exception.NotFoundException;
import io.github.platovd.roomly.web.error.WebError;
import io.github.platovd.roomly.web.error.handler.WebExceptionHandler;

public class NotFoundExceptionHandler implements WebExceptionHandler {

    @Override
    public boolean supports(Throwable exception) {
        return exception instanceof NotFoundException;
    }

    @Override
    public WebError handle(Throwable exception) {
        return new WebError(404, "NOT_FOUND", exception.getMessage());
    }
}
