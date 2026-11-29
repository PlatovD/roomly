package io.github.platovd.roomly.router;

import io.github.platovd.roomly.controller.core.Handler;
import io.github.platovd.roomly.controller.core.Request;
import io.github.platovd.roomly.controller.core.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class Dispatcher implements Handler {
    private final Map<String, Path> routeTable = new LinkedHashMap<>();

    public Dispatcher register(Path path) {
        routeTable.put(path.route(), path);
        return this;
    }

    public Dispatcher registerAll(List<Path> paths) {
        paths.forEach(this::register);
        return this;
    }

    @Override
    public Response handle(Request request) {
        String normalized = request.path().replaceAll("^/+|/+$", "").toLowerCase();
        Path matched = routeTable.get(normalized);
        if (matched == null) {
            return Response.error("Unknown path: '" + request.path() + "'. Type 'help' to see routes.");
        }
        return matched.handler().handle(request);
    }

    public String describeRoutes() {
        return routeTable.values().stream()
                .map(p -> String.format("  %-22s %s", p.route(), p.description()))
                .collect(Collectors.joining("\n"));
    }
}
