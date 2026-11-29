package io.github.platovd.roomly.controller.core;

import java.util.Collections;
import java.util.Map;
import java.util.function.Function;

public record Request(
        String path,
        Map<String, String> params,
        Function<String, String> fallbackPrompt
) {
    public Request {
        params = params == null ? Map.of() : Collections.unmodifiableMap(params);
    }

    public String param(String name, String promptLabel) {
        if (params.containsKey(name)) {
            return params.get(name);
        }
        if (fallbackPrompt != null) {
            return fallbackPrompt.apply(promptLabel);
        }
        throw new IllegalArgumentException("Missing required parameter: " + name);
    }
}
