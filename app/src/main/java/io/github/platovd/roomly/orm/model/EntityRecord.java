package io.github.platovd.roomly.orm.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record EntityRecord(
        String tableName,
        String idColumn,
        Object idValue,
        Map<String, Object> columns
) {
    public EntityRecord {
        columns = Collections.unmodifiableMap(new LinkedHashMap<>(columns));
    }

    public EntityRecord withId(Object newId) {
        Map<String, Object> updated = new LinkedHashMap<>(columns);
        updated.put(idColumn, newId);
        return new EntityRecord(tableName, idColumn, newId, updated);
    }
}
