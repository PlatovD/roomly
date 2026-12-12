package io.github.platovd.roomly.web.error.handler;

import io.github.platovd.roomly.web.error.WebError;

public interface WebExceptionHandler {

    boolean supports(Throwable exception);

    WebError handle(Throwable exception);
}
