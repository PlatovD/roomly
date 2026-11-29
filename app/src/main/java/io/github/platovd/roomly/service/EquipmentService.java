package io.github.platovd.roomly.service;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.domain.exception.NotFoundException;
import io.github.platovd.roomly.domain.model.Equipment;
import io.github.platovd.roomly.domain.model.EquipmentStatus;
import io.github.platovd.roomly.orm.query.Operator;
import io.github.platovd.roomly.orm.query.QueryCriteria;
import io.github.platovd.roomly.repository.EquipmentRepository;
import io.github.platovd.roomly.repository.RoomRepository;
import io.github.platovd.roomly.service.validator.EquipmentValidator;

import java.util.List;
import java.util.UUID;

@AutoCreate
public class EquipmentService {

    @AutoInject
    private EquipmentRepository equipmentRepository;

    @AutoInject
    private RoomRepository roomRepository;

    @AutoInject
    private EquipmentValidator equipmentValidator;

    public Equipment create(String name, String inventoryNumber, UUID roomId, EquipmentStatus status) {
        equipmentValidator.validateCreate(name, inventoryNumber, status);
        if (roomId != null) {
            ensureRoomExists(roomId);
        }
        Equipment equipment = new Equipment(null, name.trim(), inventoryNumber.trim(), roomId, status);
        return equipmentRepository.save(equipment);
    }

    public Equipment getById(UUID id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Equipment with id=" + id + " not found"));
    }

    public List<Equipment> getAll() {
        return equipmentRepository.findAll();
    }

    public List<Equipment> getByRoomId(UUID roomId) {
        ensureRoomExists(roomId);
        return equipmentRepository.findBy(
                QueryCriteria.where("room_id", Operator.EQ, roomId)
        );
    }

    public Equipment assignToRoom(UUID equipmentId, UUID roomId) {
        Equipment equipment = getById(equipmentId);
        if (roomId != null) {
            ensureRoomExists(roomId);
        }
        equipment.assignToRoom(roomId);
        return equipmentRepository.save(equipment);
    }

    public Equipment changeStatus(UUID equipmentId, EquipmentStatus status) {
        equipmentValidator.validateStatus(status);
        Equipment equipment = getById(equipmentId);
        equipment.changeStatus(status);
        return equipmentRepository.save(equipment);
    }

    public void delete(UUID id) {
        if (!equipmentRepository.deleteById(id)) {
            throw new NotFoundException("Equipment with id=" + id + " not found");
        }
    }

    private void ensureRoomExists(UUID roomId) {
        roomRepository.findById(roomId)
                .orElseThrow(() -> new NotFoundException("Room with id=" + roomId + " not found"));
    }
}
