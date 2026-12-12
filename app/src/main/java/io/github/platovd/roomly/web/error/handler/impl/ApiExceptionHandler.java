package io.github.platovd.roomly.web.error.handler.impl;

import io.github.platovd.roomly.web.error.WebError;
import io.github.platovd.roomly.web.error.handler.WebExceptionHandler;
import io.github.platovd.roomly.web.http.ApiException;

public class ApiExceptionHandler implements WebExceptionHandler {

    @Override
    public boolean supports(Throwable exception) {
        return exception instanceof ApiException;
    }

    @Override
    public WebError handle(Throwable exception) {
        ApiException apiException = (ApiException) exception;
        return new WebError(apiException.getStatus(), apiException.getCode(), apiException.getMessage());
    }
}
