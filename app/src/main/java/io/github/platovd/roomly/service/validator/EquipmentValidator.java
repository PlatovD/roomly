package io.github.platovd.roomly.service.validator;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.domain.exception.ValidationException;
import io.github.platovd.roomly.domain.model.EquipmentStatus;

@AutoCreate
public class EquipmentValidator {

    public void validateCreate(String name, String inventoryNumber, EquipmentStatus status) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Equipment name must not be empty");
        }
        if (inventoryNumber == null || inventoryNumber.isBlank()) {
            throw new ValidationException("Inventory number must not be empty");
        }
        validateStatus(status);
    }

    public void validateStatus(EquipmentStatus status) {
        if (status == null) {
            throw new ValidationException("Equipment status must not be null");
        }
    }
}
