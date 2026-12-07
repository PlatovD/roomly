package io.github.platovd.roomly.orm.repository;

import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.orm.engine.StorageEngine;
import io.github.platovd.roomly.orm.mapper.ReflectionEntityMapper;
import io.github.platovd.roomly.orm.model.EntityRecord;
import io.github.platovd.roomly.orm.query.QueryCriteria;

import java.util.List;
import java.util.Optional;

public abstract class AbstractOrmRepository<T, ID> {

    @AutoInject
    protected ReflectionEntityMapper mapper;

    @AutoInject
    protected StorageEngine engine;

    private final Class<T> entityClass;

    protected AbstractOrmRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    private String tableName() {
        return mapper.metaOf(entityClass).tableName();
    }

    public T save(T entity) {
        EntityRecord saved = engine.save(mapper.toRecord(entity));
        return mapper.fromRecord(saved, entityClass);
    }

    public Optional<T> findById(ID id) {
        return engine.findById(tableName(), id)
                .map(rec -> mapper.fromRecord(rec, entityClass));
    }

    public List<T> findAll() {
        return engine.findAll(tableName()).stream()
                .map(rec -> mapper.fromRecord(rec, entityClass))
                .toList();
    }

    public List<T> findBy(QueryCriteria criteria) {
        return engine.findBy(tableName(), criteria).stream()
                .map(rec -> mapper.fromRecord(rec, entityClass))
                .toList();
    }

    public boolean deleteById(ID id) {
        return engine.deleteById(tableName(), id);
    }
}
