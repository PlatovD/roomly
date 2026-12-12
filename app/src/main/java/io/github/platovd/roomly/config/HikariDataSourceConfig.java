package io.github.platovd.roomly.config;

import com.zaxxer.hikari.HikariConfig;
import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;

import java.util.Map;

@AutoCreate
public class HikariDataSourceConfig {

    private static final Map<String, String> DATA_SOURCE_PROPERTIES = Map.of(
            "cachePrepStmts", "true",
            "prepStmtCacheSize", "250",
            "prepStmtCacheSqlLimit", "2048"
    );

    @AutoInject
    private AppConfig appConfig;

    public HikariConfig toHikariConfig() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(appConfig.jdbcUrl());
        hikariConfig.setUsername(appConfig.getDbUser());
        hikariConfig.setPassword(appConfig.getDbPassword());
        DATA_SOURCE_PROPERTIES.forEach(hikariConfig::addDataSourceProperty);
        return hikariConfig;
    }
}
