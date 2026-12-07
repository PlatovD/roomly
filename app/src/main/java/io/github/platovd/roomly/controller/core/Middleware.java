package io.github.platovd.roomly.controller.core;

@FunctionalInterface
public interface Middleware {
        Response apply(Request request, Handler next);
}
