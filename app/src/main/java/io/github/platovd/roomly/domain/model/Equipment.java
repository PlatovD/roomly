package io.github.platovd.roomly.domain.model;

import io.github.platovd.roomly.orm.annotation.Table;
import java.util.UUID;

@Table("Equipment")
public class Equipment extends BaseEntity {

    private String name;
    private String inventoryNumber;
    private UUID roomId;
    private EquipmentStatus status;

    protected Equipment() {

    }

    public Equipment(UUID id, String name, String inventoryNumber, UUID roomId, EquipmentStatus status) {
        super(id);
        this.name = name;
        this.inventoryNumber = inventoryNumber;
        this.roomId = roomId;
        this.status = status;
    }

    public void assignToRoom(UUID roomId) {
        this.roomId = roomId;
    }

    public void changeStatus(EquipmentStatus status) {
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public UUID getRoomId() {
        return roomId;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Equipment{" +
                "name='" + name + '\'' +
                ", inventoryNumber='" + inventoryNumber + '\'' +
                ", roomId=" + roomId +
                ", status=" + status +
                '}';
    }
}