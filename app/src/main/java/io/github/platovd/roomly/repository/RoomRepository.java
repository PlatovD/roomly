package io.github.platovd.roomly.repository;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.domain.model.Room;
import io.github.platovd.roomly.orm.repository.AbstractOrmRepository;
import java.util.UUID;

@AutoCreate
public class RoomRepository extends AbstractOrmRepository<Room, UUID> {
    public RoomRepository() {
        super(Room.class);
    }
}
