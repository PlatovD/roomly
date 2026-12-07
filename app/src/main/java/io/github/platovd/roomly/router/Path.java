package io.github.platovd.roomly.router;

import io.github.platovd.roomly.controller.core.Handler;
import java.util.List;

public record Path(
        String route,
        Handler handler,
        String description
) {
    public static Path of(String route, Handler handler, String description) {
        return new Path(normalize(route), handler, description);
    }

    public static Path of(String route, Handler handler) {
        return of(route, handler, "");
    }

    public static List<Path> group(String prefix, List<Path> children) {
        String cleanPrefix = normalize(prefix);
        return children.stream()
                .map(child -> new Path(
                        cleanPrefix + "/" + normalize(child.route()),
                        child.handler(),
                        child.description()
                ))
                .toList();
    }

    private static String normalize(String raw) {
        return raw.replaceAll("^/+|/+$", "").toLowerCase();
    }
}
