package io.github.platovd.roomly.orm.engine;

import io.github.platovd.roomly.orm.model.EntityRecord;
import io.github.platovd.roomly.orm.query.QueryCriteria;

import java.util.List;
import java.util.Optional;

public interface StorageEngine {
    EntityRecord save(EntityRecord record);

    Optional<EntityRecord> findById(String tableName, Object id);

    List<EntityRecord> findAll(String tableName);

    List<EntityRecord> findBy(String tableName, QueryCriteria criteria);

    boolean deleteById(String tableName, Object id);
}
