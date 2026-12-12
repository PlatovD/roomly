package io.github.platovd.roomly.web.api;

import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.web.http.ApiException;
import io.github.platovd.roomly.web.http.HttpSupport;
import io.github.platovd.roomly.web.http.JsonMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

public abstract class BaseApiServlet extends HttpServlet {

    @AutoInject
    protected JsonMapper json;

    protected static String path(HttpServletRequest request) {
        String path = request.getPathInfo();
        return path == null ? "" : path.replaceAll("^/+|/+$", "");
    }

    protected static UUID id(HttpServletRequest request) {
        String path = path(request);
        if (path.isEmpty() || path.contains("/")) {
            throw new ApiException(404, "NOT_FOUND", "Resource id is required");
        }
        return HttpSupport.uuid(path);
    }
}
