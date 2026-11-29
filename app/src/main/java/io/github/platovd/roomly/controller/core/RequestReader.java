package io.github.platovd.roomly.controller.core;

import java.util.Optional;

public interface RequestReader {
    Optional<Request> read();
}
