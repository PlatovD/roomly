package io.github.platovd.roomly.domain.model;

import io.github.platovd.roomly.orm.annotation.Id;
import java.util.Objects;
import java.util.UUID;

public abstract class BaseEntity implements Identifiable {
    @Id
    private final UUID id;

    protected BaseEntity() {
        this.id = UUID.randomUUID();
    }

    protected BaseEntity(UUID id) {
        this.id = (id != null) ? id : UUID.randomUUID();
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEntity that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}