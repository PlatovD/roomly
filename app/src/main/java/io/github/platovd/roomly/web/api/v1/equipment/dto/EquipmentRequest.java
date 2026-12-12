package io.github.platovd.roomly.web.api.v1.equipment.dto;

import io.github.platovd.roomly.domain.model.EquipmentStatus;

import java.util.UUID;

public record EquipmentRequest(
        String name,
        String inventoryNumber,
        UUID roomId,
        EquipmentStatus status
) {
}
