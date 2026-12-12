package io.github.platovd.roomly.dump;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.config.AppConfig;
import io.github.platovd.roomly.hikari.DataSource;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@AutoCreate
public class DumpService {

    public static final String DEFAULT_FILE = "dumps/roomly-dump.sql";

    private static final List<String> TABLES = List.of("Room", "User", "Equipment", "Booking");

    @AutoInject
    private DataSource dataSource;

    @AutoInject
    private AppConfig config;

    public Path export(Path file) {
        requirePostgres();
        try {
            Path absolute = file.toAbsolutePath();
            Files.createDirectories(absolute.getParent());
            try (Connection connection = dataSource.getConnection();
                 BufferedWriter writer = Files.newBufferedWriter(absolute, StandardCharsets.UTF_8)) {
                writer.write("-- Roomly data dump\n");
                for (String table : TABLES.reversed()) {
                    writer.write("DELETE FROM " + quote(table) + ";\n");
                }
                for (String table : TABLES) {
                    writeRows(connection, writer, table);
                }
            }
            return absolute;
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Failed to export dump to " + file, e);
        }
    }

    public void importDump(Path file) {
        requirePostgres();
        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Dump file not found: " + file);
        }
        try {
            String script = Files.readString(file, StandardCharsets.UTF_8);
            try (Connection connection = dataSource.getConnection()) {
                connection.setAutoCommit(false);
                try (Statement statement = connection.createStatement()) {
                    statement.execute(script);
                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                } finally {
                    connection.setAutoCommit(true);
                }
            }
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Failed to import dump from " + file, e);
        }
    }

    private void writeRows(Connection connection, BufferedWriter writer, String table) throws SQLException, IOException {
        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT * FROM " + quote(table))) {
            ResultSetMetaData meta = rows.getMetaData();
            int columns = meta.getColumnCount();

            while (rows.next()) {
                StringBuilder sql = new StringBuilder("INSERT INTO ")
                        .append(quote(table))
                        .append(" (");

                for (int i = 1; i <= columns; i++) {
                    if (i > 1) {
                        sql.append(", ");
                    }
                    sql.append(quote(meta.getColumnLabel(i)));
                }

                sql.append(") VALUES (");
                for (int i = 1; i <= columns; i++) {
                    if (i > 1) {
                        sql.append(", ");
                    }
                    sql.append(literal(rows.getObject(i)));
                }
                sql.append(");\n");
                writer.write(sql.toString());
            }
        }
    }

    private static String literal(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        if (value instanceof Timestamp timestamp) {
            return "'" + timestamp.toLocalDateTime().toString().replace('T', ' ') + "'";
        }
        return "'" + value.toString().replace("'", "''") + "'";
    }

    private static String quote(String identifier) {
        return '"' + identifier.replace("\"", "\"\"") + '"';
    }

    private void requirePostgres() {
        String storageType = config.getStorageType();
        if (!"postgres".equals(storageType) && !"postgresql".equals(storageType)) {
            throw new IllegalStateException("Dumps require STORAGE_TYPE=postgres");
        }
    }
}
