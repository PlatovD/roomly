package io.github.platovd.roomly.repository;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.domain.model.Booking;
import io.github.platovd.roomly.orm.repository.AbstractOrmRepository;
import java.util.UUID;

@AutoCreate
public class BookingRepository extends AbstractOrmRepository<Booking, UUID> {
    public BookingRepository() {
        super(Booking.class);
    }
}
