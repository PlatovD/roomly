package io.github.platovd.roomly.web.error;

public record WebError(int status, String code, String message) {
}
