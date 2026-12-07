package io.github.platovd.roomly.repository;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.domain.model.User;
import io.github.platovd.roomly.orm.repository.AbstractOrmRepository;
import java.util.UUID;

@AutoCreate
public class UserRepository extends AbstractOrmRepository<User, UUID> {
    public UserRepository() {
        super(User.class);
    }
}
