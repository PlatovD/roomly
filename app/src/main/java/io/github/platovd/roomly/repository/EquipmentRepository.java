package io.github.platovd.roomly.repository;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.domain.model.Equipment;
import io.github.platovd.roomly.orm.repository.AbstractOrmRepository;
import java.util.UUID;

@AutoCreate
public class EquipmentRepository extends AbstractOrmRepository<Equipment, UUID> {
    public EquipmentRepository() {
        super(Equipment.class);
    }
}
