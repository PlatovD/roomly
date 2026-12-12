package io.github.platovd.roomly.web.api.v1.users.dto;

public record UserRequest(
        String fullName,
        String email,
        String department
) {
}
