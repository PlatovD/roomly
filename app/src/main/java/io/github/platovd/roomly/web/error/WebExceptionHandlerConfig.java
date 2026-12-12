package io.github.platovd.roomly.web.error;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.web.error.handler.impl.ApiExceptionHandler;
import io.github.platovd.roomly.web.error.handler.impl.BadRequestExceptionHandler;
import io.github.platovd.roomly.web.error.handler.impl.BookingConflictExceptionHandler;
import io.github.platovd.roomly.web.error.handler.impl.NotFoundExceptionHandler;
import io.github.platovd.roomly.web.error.handler.impl.UnhandledExceptionHandler;
import io.github.platovd.roomly.web.error.handler.impl.ValidationExceptionHandler;

import io.github.platovd.roomly.web.error.handler.WebExceptionHandler;
import java.util.List;

@AutoCreate
public class WebExceptionHandlerConfig {

    private final List<WebExceptionHandler> handlers = List.of(
            new ApiExceptionHandler(),
            new BookingConflictExceptionHandler(),
            new NotFoundExceptionHandler(),
            new ValidationExceptionHandler(),
            new BadRequestExceptionHandler(),
            new UnhandledExceptionHandler()
    );

    public List<WebExceptionHandler> getHandlers() {
        return handlers;
    }
}
