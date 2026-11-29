package io.github.platovd.roomly.service.validator;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.domain.exception.ValidationException;

@AutoCreate
public class RoomValidator {

    public void validate(String name, int capacity, int floor) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Room name must not be empty");
        }
        if (capacity <= 0) {
            throw new ValidationException("Room capacity must be greater than 0");
        }
        if (floor < -5 || floor > 200) {
            throw new ValidationException("Room floor is out of valid range");
        }
    }
}
