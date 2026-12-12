package io.github.platovd.roomly.web.api.v1.users.dto;

import io.github.platovd.roomly.domain.model.User;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        String department
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getDepartment());
    }
}
