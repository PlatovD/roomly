package io.github.platovd.roomly.orm.engine;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.config.AppConfig;
import io.github.platovd.roomly.orm.model.EntityRecord;
import io.github.platovd.roomly.orm.query.Condition;
import io.github.platovd.roomly.orm.query.Operator;
import io.github.platovd.roomly.orm.query.QueryCriteria;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@AutoCreate
public class PostgresStorageEngine implements StorageEngine {

    private final Map<String, String> primaryKeys = new ConcurrentHashMap<>();

    @AutoInject
    private AppConfig config;

    @Override
    public EntityRecord save(EntityRecord record) {
        EntityRecord toStore = record;
        if (toStore.idValue() == null) {
            toStore = toStore.withId(UUID.randomUUID());
        }

        List<String> columns = new ArrayList<>(toStore.columns().keySet());
        String idColumn = toStore.idColumn();
        String columnList = columns.stream()
                .map(PostgresStorageEngine::quote)
                .collect(Collectors.joining(", "));
        String placeholders = columns.stream()
                .map(column -> "?")
                .collect(Collectors.joining(", "));
        String assignments = columns.stream()
                .filter(column -> !column.equals(idColumn))
                .map(column -> quote(column) + " = EXCLUDED." + quote(column))
                .collect(Collectors.joining(", "));

        String sql = "INSERT INTO " + quote(toStore.tableName())
                + " (" + columnList + ")"
                + " VALUES (" + placeholders + ")"
                + " ON CONFLICT (" + quote(toStore.idColumn()) + ") "
                + (assignments.isEmpty() ? "DO NOTHING" : "DO UPDATE SET " + assignments);

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < columns.size(); i++) {
                bind(statement, i + 1, toStore.columns().get(columns.get(i)));
            }
            statement.executeUpdate();
            return toStore;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save record into table '" + toStore.tableName() + "'", e);
        }
    }

    @Override
    public Optional<EntityRecord> findById(String tableName, Object id) {
        try (Connection connection = openConnection()) {
            String idColumn = idColumn(connection, tableName);
            String sql = "SELECT * FROM " + quote(tableName) + " WHERE " + quote(idColumn) + " = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bind(statement, 1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next()
                            ? Optional.of(toRecord(resultSet, tableName, idColumn))
                            : Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find record in table '" + tableName + "' by id=" + id, e);
        }
    }

    @Override
    public List<EntityRecord> findAll(String tableName) {
        try (Connection connection = openConnection()) {
            String idColumn = idColumn(connection, tableName);
            String sql = "SELECT * FROM " + quote(tableName);
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                List<EntityRecord> records = new ArrayList<>();
                while (resultSet.next()) {
                    records.add(toRecord(resultSet, tableName, idColumn));
                }
                return records;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to read table '" + tableName + "'", e);
        }
    }

    @Override
    public List<EntityRecord> findBy(String tableName, QueryCriteria criteria) {
        if (criteria.conditions().isEmpty()) {
            return findAll(tableName);
        }
        try (Connection connection = openConnection()) {
            String idColumn = idColumn(connection, tableName);
            List<Object> values = new ArrayList<>();
            String sql = "SELECT * FROM " + quote(tableName) + buildWhere(criteria, values);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (int i = 0; i < values.size(); i++) {
                    bind(statement, i + 1, values.get(i));
                }
                try (ResultSet resultSet = statement.executeQuery()) {
                    List<EntityRecord> records = new ArrayList<>();
                    while (resultSet.next()) {
                        records.add(toRecord(resultSet, tableName, idColumn));
                    }
                    return records;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to query table '" + tableName + "'", e);
        }
    }

    @Override
    public boolean deleteById(String tableName, Object id) {
        try (Connection connection = openConnection()) {
            String idColumn = idColumn(connection, tableName);
            String sql = "DELETE FROM " + quote(tableName) + " WHERE " + quote(idColumn) + " = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bind(statement, 1, id);
                return statement.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete record from table '" + tableName + "' by id=" + id, e);
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(config.jdbcUrl(), config.getDbUser(), config.getDbPassword());
    }

    private String idColumn(Connection connection, String tableName) {
        String cached = primaryKeys.get(tableName);
        if (cached != null) {
            return cached;
        }
        try {
            DatabaseMetaData metadata = connection.getMetaData();
            try (ResultSet keys = metadata.getPrimaryKeys(null, null, tableName)) {
                if (keys.next()) {
                    String column = keys.getString("COLUMN_NAME");
                    primaryKeys.put(tableName, column);
                    return column;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to resolve primary key of table '" + tableName + "'", e);
        }
        throw new IllegalStateException("Table '" + tableName + "' has no primary key");
    }

    private String buildWhere(QueryCriteria criteria, List<Object> values) {
        StringBuilder where = new StringBuilder(" WHERE ");
        for (int i = 0; i < criteria.conditions().size(); i++) {
            if (i > 0) {
                where.append(" AND ");
            }
            appendCondition(where, criteria.conditions().get(i), values);
        }
        return where.toString();
    }

    private void appendCondition(StringBuilder where, Condition condition, List<Object> values) {
        String column = quote(condition.column());
        if (condition.value() == null) {
            switch (condition.operator()) {
                case EQ -> where.append(column).append(" IS NULL");
                case NEQ -> where.append(column).append(" IS NOT NULL");
                default -> throw new IllegalArgumentException("Operator " + condition.operator()
                        + " requires a non-null value for column '" + condition.column() + "'");
            }
            return;
        }
        where.append(column).append(' ').append(sqlOperator(condition.operator())).append(" ?");
        values.add(condition.value());
    }

    private EntityRecord toRecord(ResultSet resultSet, String tableName, String idColumn) throws SQLException {
        ResultSetMetaData metadata = resultSet.getMetaData();
        Map<String, Object> columns = new LinkedHashMap<>();
        for (int i = 1; i <= metadata.getColumnCount(); i++) {
            columns.put(metadata.getColumnLabel(i), normalize(resultSet.getObject(i)));
        }
        return new EntityRecord(tableName, idColumn, columns.get(idColumn), columns);
    }

    private static Object normalize(Object value) {
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate();
        }
        if (value instanceof java.sql.Time time) {
            return time.toLocalTime();
        }
        return value;
    }

    private static void bind(PreparedStatement statement, int index, Object value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.OTHER);
            return;
        }
        if (value instanceof Enum<?> enumValue) {
            value = enumValue.name();
        }
        statement.setObject(index, value);
    }

    private static String sqlOperator(Operator operator) {
        return switch (operator) {
            case EQ -> "=";
            case NEQ -> "<>";
            case LT -> "<";
            case LTE -> "<=";
            case GT -> ">";
            case GTE -> ">=";
        };
    }

    private static String quote(String identifier) {
        return '"' + identifier.replace("\"", "\"\"") + '"';
    }
}
