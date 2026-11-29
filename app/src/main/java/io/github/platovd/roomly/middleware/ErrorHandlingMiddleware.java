package io.github.platovd.roomly.middleware;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.controller.core.Handler;
import io.github.platovd.roomly.controller.core.Middleware;
import io.github.platovd.roomly.controller.core.Request;
import io.github.platovd.roomly.controller.core.Response;
import io.github.platovd.roomly.domain.exception.DomainException;

import java.time.format.DateTimeParseException;

@AutoCreate
public class ErrorHandlingMiddleware implements Middleware {

    @Override
    public Response apply(Request request, Handler next) {
        try {
            return next.handle(request);
        } catch (DomainException e) {
            return Response.error("[Business Error] " + e.getMessage());
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return Response.error("[Input Error] Invalid parameter format: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Response.error("[System Error] Unexpected failure: " + e.getMessage());
        }
    }

}
