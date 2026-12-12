package io.github.platovd.roomly.hikari;

import com.zaxxer.hikari.HikariDataSource;
import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.PlatovD.svarog.annotation.BeforeDestroy;
import io.github.platovd.roomly.config.HikariDataSourceConfig;

import java.sql.Connection;
import java.sql.SQLException;

@AutoCreate
public class DataSource {

    @AutoInject
    private HikariDataSourceConfig hikariDataSourceConfig;

    private volatile HikariDataSource dataSource;

    public Connection getConnection() throws SQLException {
        return dataSource().getConnection();
    }

    @BeforeDestroy
    public void close() {
        HikariDataSource current = dataSource;
        if (current != null) {
            current.close();
        }
    }

    private HikariDataSource dataSource() {
        HikariDataSource current = dataSource;
        if (current == null) {
            synchronized (this) {
                current = dataSource;
                if (current == null) {
                    current = createDataSource();
                    dataSource = current;
                }
            }
        }
        return current;
    }

    private HikariDataSource createDataSource() {
        return new HikariDataSource(hikariDataSourceConfig.toHikariConfig());
    }
}
