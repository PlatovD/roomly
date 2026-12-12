package io.github.platovd.roomly.web.http;

import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

public final class HttpSupport {

    private HttpSupport() {
    }

    public static UUID uuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new ApiException(400, "BAD_REQUEST", "Invalid UUID: " + value);
        }
    }

    public static String requiredQuery(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            throw new ApiException(400, "BAD_REQUEST", "Missing required query parameter: " + name);
        }
        return value;
    }

    public static ApiException notFound(String message) {
        return new ApiException(404, "NOT_FOUND", message);
    }

    public static ApiException methodNotAllowed(String method, String... allowed) {
        return new ApiException(405, "METHOD_NOT_ALLOWED",
                "Method " + method + " is not allowed. Allowed: " + String.join(", ", allowed));
    }
}
