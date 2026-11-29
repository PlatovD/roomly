package io.github.platovd.roomly.service.validator;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.domain.exception.ValidationException;

import java.util.regex.Pattern;

@AutoCreate
public class UserValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public void validate(String fullName, String email, String department) {
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("User full name must not be empty");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Invalid email format: " + email);
        }
        if (department != null && department.isBlank()) {
            throw new ValidationException("Department must not be blank if provided");
        }
    }
}
