package io.github.platovd.roomly.controller.core;

@FunctionalInterface
public interface Handler {
    Response handle(Request request);
}
