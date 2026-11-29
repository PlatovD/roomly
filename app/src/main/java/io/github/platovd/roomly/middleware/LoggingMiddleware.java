package io.github.platovd.roomly.middleware;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.controller.core.Handler;
import io.github.platovd.roomly.controller.core.Middleware;
import io.github.platovd.roomly.controller.core.Request;
import io.github.platovd.roomly.controller.core.Response;

@AutoCreate
public class LoggingMiddleware implements Middleware {

    @Override
    public Response apply(Request request, Handler next) {
        long start = System.currentTimeMillis();
        Response response = next.handle(request);
        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("[audit] path='%s' status=%s (%d ms)%n",
                request.path(), response.success() ? "OK" : "FAIL", elapsed);
        return response;
    }
}

