package io.github.platovd.roomly.orm.engine;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.orm.model.EntityRecord;
import io.github.platovd.roomly.orm.query.Condition;
import io.github.platovd.roomly.orm.query.Operator;
import io.github.platovd.roomly.orm.query.QueryCriteria;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@AutoCreate
public class InMemoryStorageEngine implements StorageEngine {
    private final Map<String, Map<Object, EntityRecord>> tables = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> sequences = new ConcurrentHashMap<>();

    @Override
    public EntityRecord save(EntityRecord record) {
        Map<Object, EntityRecord> table = tables.computeIfAbsent(record.tableName(), k -> new ConcurrentHashMap<>());
        EntityRecord toStore = record;

        if (toStore.idValue() == null) {
            long nextId = sequences.computeIfAbsent(record.tableName(), k -> new AtomicLong(0)).incrementAndGet();
            toStore = toStore.withId(nextId);
        }

        table.put(toStore.idValue(), toStore);
        return toStore;
    }

    @Override
    public Optional<EntityRecord> findById(String tableName, Object id) {
        Map<Object, EntityRecord> table = tables.get(tableName);
        return table == null ? Optional.empty() : Optional.ofNullable(table.get(id));
    }

    @Override
    public List<EntityRecord> findAll(String tableName) {
        Map<Object, EntityRecord> table = tables.get(tableName);
        return table == null ? List.of() : new ArrayList<>(table.values());
    }

    @Override
    public List<EntityRecord> findBy(String tableName, QueryCriteria criteria) {
        return findAll(tableName).stream()
                .filter(record -> matchesAll(record, criteria))
                .toList();
    }

    @Override
    public boolean deleteById(String tableName, Object id) {
        Map<Object, EntityRecord> table = tables.get(tableName);
        return table != null && table.remove(id) != null;
    }

    private boolean matchesAll(EntityRecord record, QueryCriteria criteria) {
        for (Condition cond : criteria.conditions()) {
            Object actual = record.columns().get(cond.column());
            if (!matches(actual, cond)) {
                return false;
            }
        }
        return true;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private boolean matches(Object actual, Condition cond) {
        Object expected = cond.value();
        if (actual == null || expected == null) {
            return cond.operator() == Operator.EQ && Objects.equals(actual, expected);
        }
        if (expected instanceof Enum<?> e) {
            expected = e.name();
        }
        return switch (cond.operator()) {
            case EQ -> Objects.equals(actual, expected);
            case NEQ -> !Objects.equals(actual, expected);
            case LT -> ((Comparable) actual).compareTo(expected) < 0;
            case LTE -> ((Comparable) actual).compareTo(expected) <= 0;
            case GT -> ((Comparable) actual).compareTo(expected) > 0;
            case GTE -> ((Comparable) actual).compareTo(expected) >= 0;
        };
    }
}
