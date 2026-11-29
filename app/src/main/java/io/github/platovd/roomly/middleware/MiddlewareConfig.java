package io.github.platovd.roomly.middleware;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.controller.core.Handler;
import io.github.platovd.roomly.controller.core.MiddlewarePipeline;

@AutoCreate
public class MiddlewareConfig {

    @AutoInject
    private ErrorHandlingMiddleware errorHandlingMiddleware;

    @AutoInject
    private LoggingMiddleware loggingMiddleware;

    public Handler wrap(Handler target) {
        return new MiddlewarePipeline()
                .use(errorHandlingMiddleware)
                .use(loggingMiddleware)
                .build(target);
    }
}
