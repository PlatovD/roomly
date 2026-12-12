package io.github.platovd.roomly.orm.engine;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.PlatovD.svarog.annotation.Primary;
import io.github.platovd.roomly.config.AppConfig;
import io.github.platovd.roomly.orm.model.EntityRecord;
import io.github.platovd.roomly.orm.query.QueryCriteria;

import java.util.List;
import java.util.Optional;

@AutoCreate
@Primary
public class StorageEngineRouter implements StorageEngine {

    @AutoInject
    private AppConfig config;

    @AutoInject
    private InMemoryStorageEngine inMemoryStorageEngine;

    @AutoInject
    private PostgresStorageEngine postgresStorageEngine;

    private StorageEngine delegate;

    @Override
    public EntityRecord save(EntityRecord record) {
        return delegate().save(record);
    }

    @Override
    public Optional<EntityRecord> findById(String tableName, Object id) {
        return delegate().findById(tableName, id);
    }

    @Override
    public List<EntityRecord> findAll(String tableName) {
        return delegate().findAll(tableName);
    }

    @Override
    public List<EntityRecord> findBy(String tableName, QueryCriteria criteria) {
        return delegate().findBy(tableName, criteria);
    }

    @Override
    public boolean deleteById(String tableName, Object id) {
        return delegate().deleteById(tableName, id);
    }

    private StorageEngine delegate() {
        if (delegate == null) {
            delegate = switch (config.getStorageType()) {
                case "postgres", "postgresql" -> postgresStorageEngine;
                case "memory" -> inMemoryStorageEngine;
                default -> throw new IllegalStateException("Unsupported STORAGE_TYPE='" + config.getStorageType()
                        + "'. Use 'memory' or 'postgres'.");
            };
        }
        return delegate;
    }
}
