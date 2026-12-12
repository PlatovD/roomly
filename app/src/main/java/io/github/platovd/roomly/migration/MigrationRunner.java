package io.github.platovd.roomly.migration;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.config.AppConfig;
import io.github.platovd.roomly.hikari.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@AutoCreate
public class MigrationRunner {

    private static final String HISTORY_TABLE = "schema_migrations";
    private static final String HISTORY_TABLE_DDL = "CREATE TABLE IF NOT EXISTS " + HISTORY_TABLE + " ("
            + "version bigint PRIMARY KEY, "
            + "description text NOT NULL, "
            + "applied_at timestamp NOT NULL DEFAULT now())";

    @AutoInject
    private AppConfig config;

    @AutoInject
    private DataSource dataSource;

    private final MigrationLoader loader = new MigrationLoader();

    public void run(String[] args) {
        if (!isPostgresStorage()) {
            throw new IllegalStateException("Migrations require STORAGE_TYPE=postgres, current: '"
                    + config.getStorageType() + "'");
        }
        String command = args[0];
        switch (command) {
            case "--migrate" -> migrate();
            case "--migrate-status" -> status();
            default -> {
                String prefix = "--migrate-down=";
                if (command.startsWith(prefix)) {
                    rollbackTo(Long.parseLong(command.substring(prefix.length())));
                } else {
                    throw new IllegalArgumentException("Unknown migration command: " + command
                            + ". Available: --migrate, --migrate-status, --migrate-down=<version>");
                }
            }
        }
    }

    public void migrateIfEnabled() {
        if (isPostgresStorage()) {
            migrate();
        }
    }

    public void migrate() {
        List<Migration> migrations = loader.load();
        try (Connection connection = openConnection()) {
            ensureHistoryTable(connection);
            Set<Long> applied = appliedVersions(connection);

            List<Migration> pending = migrations.stream()
                    .filter(migration -> !applied.contains(migration.version()))
                    .toList();
            if (pending.isEmpty()) {
                System.out.println("[migrations] Database is up to date (" + applied.size() + " applied).");
                return;
            }

            for (Migration migration : pending) {
                apply(connection, migration);
                System.out.println("[migrations] Applied V" + migration.version() + " " + migration.description());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to apply database migrations", e);
        }
    }

    public void rollbackTo(long targetVersion) {
        if (targetVersion < 0) {
            throw new IllegalArgumentException("Target migration version must be >= 0");
        }
        List<Migration> migrations = loader.load();
        try (Connection connection = openConnection()) {
            ensureHistoryTable(connection);
            Set<Long> applied = appliedVersions(connection);

            List<Migration> toRollback = migrations.stream()
                    .filter(migration -> migration.version() > targetVersion && applied.contains(migration.version()))
                    .sorted(Comparator.comparingLong(Migration::version).reversed())
                    .toList();
            if (toRollback.isEmpty()) {
                System.out.println("[migrations] Nothing to roll back to version " + targetVersion + ".");
                return;
            }

            for (Migration migration : toRollback) {
                if (!migration.hasDownScript()) {
                    throw new IllegalStateException("Migration V" + migration.version()
                            + " has no rollback script (expected U" + migration.version() + "__...sql)");
                }
                rollback(connection, migration);
                System.out.println("[migrations] Rolled back V" + migration.version() + " " + migration.description());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to roll back database migrations", e);
        }
    }

    public void status() {
        List<Migration> migrations = loader.load();
        try (Connection connection = openConnection()) {
            ensureHistoryTable(connection);
            Map<Long, LocalDateTime> applied = appliedMigrations(connection);

            System.out.println("[migrations] Applied:");
            if (applied.isEmpty()) {
                System.out.println("  (none)");
            } else {
                for (Migration migration : migrations) {
                    LocalDateTime appliedAt = applied.get(migration.version());
                    if (appliedAt != null) {
                        System.out.println("  V" + migration.version() + " " + migration.description()
                                + " (" + appliedAt + ")");
                    }
                }
            }

            System.out.println("[migrations] Pending:");
            List<Migration> pending = migrations.stream()
                    .filter(migration -> !applied.containsKey(migration.version()))
                    .toList();
            if (pending.isEmpty()) {
                System.out.println("  (none)");
            } else {
                for (Migration migration : pending) {
                    System.out.println("  V" + migration.version() + " " + migration.description());
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to read database migration status", e);
        }
    }

    private void apply(Connection connection, Migration migration) throws SQLException {
        connection.setAutoCommit(false);
        try {
            executeScript(connection, migration.upScript());
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO " + HISTORY_TABLE + " (version, description) VALUES (?, ?)")) {
                statement.setLong(1, migration.version());
                statement.setString(2, migration.description());
                statement.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private void rollback(Connection connection, Migration migration) throws SQLException {
        connection.setAutoCommit(false);
        try {
            executeScript(connection, migration.downScript());
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM " + HISTORY_TABLE + " WHERE version = ?")) {
                statement.setLong(1, migration.version());
                statement.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private void executeScript(Connection connection, String script) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String rawSql : script.split(";")) {
                String sql = rawSql.trim();
                if (!sql.isEmpty()) {
                    statement.execute(sql);
                }
            }
        }
    }

    private void ensureHistoryTable(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(HISTORY_TABLE_DDL);
        }
    }

    private Set<Long> appliedVersions(Connection connection) throws SQLException {
        Set<Long> versions = new LinkedHashSet<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT version FROM " + HISTORY_TABLE + " ORDER BY version")) {
            while (resultSet.next()) {
                versions.add(resultSet.getLong("version"));
            }
        }
        return versions;
    }

    private Map<Long, LocalDateTime> appliedMigrations(Connection connection) throws SQLException {
        Map<Long, LocalDateTime> applied = new LinkedHashMap<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT version, applied_at FROM " + HISTORY_TABLE + " ORDER BY version")) {
            while (resultSet.next()) {
                applied.put(
                        resultSet.getLong("version"),
                        resultSet.getTimestamp("applied_at").toLocalDateTime()
                );
            }
        }
        return applied;
    }

    private Connection openConnection() throws SQLException {
        return dataSource.getConnection();
    }

    private boolean isPostgresStorage() {
        String storageType = config.getStorageType();
        return "postgres".equals(storageType) || "postgresql".equals(storageType);
    }
}
