package io.github.platovd.roomly.orm.mapper;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.orm.annotation.Column;
import io.github.platovd.roomly.orm.annotation.Id;
import io.github.platovd.roomly.orm.annotation.Table;
import io.github.platovd.roomly.orm.model.EntityRecord;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@AutoCreate
public class ReflectionEntityMapper {

    public record EntityMeta<T>(
            Class<T> type,
            String tableName,
            String idColumn,
            Map<String, Field> columns
    ) {
    }

    private final Map<Class<?>, EntityMeta<?>> cache = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public <T> EntityMeta<T> metaOf(Class<T> clazz) {
        return (EntityMeta<T>) cache.computeIfAbsent(clazz, this::buildMeta);
    }

    public <T> EntityRecord toRecord(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        @SuppressWarnings("unchecked")
        EntityMeta<T> meta = (EntityMeta<T>) metaOf(entity.getClass());
        Map<String, Object> values = new LinkedHashMap<>();
        Object idVal = null;

        try {
            for (Map.Entry<String, Field> entry : meta.columns().entrySet()) {
                Object val = entry.getValue().get(entity);
                if (val instanceof Enum<?> e) {
                    val = e.name();
                }
                values.put(entry.getKey(), val);
                if (entry.getKey().equals(meta.idColumn())) {
                    idVal = val;
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Failed to read fields of " + entity.getClass().getName(), e);
        }

        return new EntityRecord(meta.tableName(), meta.idColumn(), idVal, values);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T> T fromRecord(EntityRecord record, Class<T> clazz) {
        EntityMeta<T> meta = metaOf(clazz);
        try {
            var constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            T instance = constructor.newInstance();
            for (var entry : meta.columns().entrySet()) {
                Object val = record.columns().get(entry.getKey());
                if (val != null) {
                    Field field = entry.getValue();
                    if (field.getType().isEnum() && val instanceof String str) {
                        val = Enum.valueOf((Class<Enum>) field.getType(), str);
                    }
                    field.set(instance, val);
                }
            }
            return instance;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to instantiate entity " + clazz.getName(), e);
        }
    }

    private <T> EntityMeta<T> buildMeta(Class<T> clazz) {
        Table table = clazz.getAnnotation(Table.class);
        if (table == null) {
            throw new IllegalArgumentException("Missing @Table annotation on " + clazz.getName());
        }

        String idColumn = null;
        Map<String, Field> cols = new LinkedHashMap<>();

        for (Class<?> current = clazz; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                Column colAnn = field.getAnnotation(Column.class);
                String colName = (colAnn != null && !colAnn.value().isBlank())
                        ? colAnn.value()
                        : toSnakeCase(field.getName());

                if (field.isAnnotationPresent(Id.class)) {
                    idColumn = colName;
                }
                cols.put(colName, field);
            }
        }

        if (idColumn == null) {
            throw new IllegalArgumentException("Missing @Id field in " + clazz.getName());
        }

        return new EntityMeta<>(clazz, table.value(), idColumn, Collections.unmodifiableMap(cols));
    }

    private static String toSnakeCase(String input) {
        return input.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }
}
