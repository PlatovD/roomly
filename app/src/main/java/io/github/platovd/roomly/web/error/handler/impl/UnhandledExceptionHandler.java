package io.github.platovd.roomly.web.error.handler.impl;

import io.github.platovd.roomly.web.error.WebError;
import io.github.platovd.roomly.web.error.handler.WebExceptionHandler;

public class UnhandledExceptionHandler implements WebExceptionHandler {

    @Override
    public boolean supports(Throwable exception) {
        return true;
    }

    @Override
    public WebError handle(Throwable exception) {
        exception.printStackTrace();
        return new WebError(500, "INTERNAL_ERROR", "Unexpected server error");
    }
}
