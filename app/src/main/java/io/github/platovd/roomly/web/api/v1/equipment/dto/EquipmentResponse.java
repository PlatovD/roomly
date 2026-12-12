package io.github.platovd.roomly.web.api.v1.equipment.dto;

import io.github.platovd.roomly.domain.model.Equipment;
import io.github.platovd.roomly.domain.model.EquipmentStatus;

import java.util.UUID;

public record EquipmentResponse(
        UUID id,
        String name,
        String inventoryNumber,
        UUID roomId,
        EquipmentStatus status
) {
    public static EquipmentResponse from(Equipment equipment) {
        return new EquipmentResponse(
                equipment.getId(),
                equipment.getName(),
                equipment.getInventoryNumber(),
                equipment.getRoomId(),
                equipment.getStatus()
        );
    }
}
