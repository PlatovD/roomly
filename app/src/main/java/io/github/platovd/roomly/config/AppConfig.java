package io.github.platovd.roomly.config;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import java.util.Objects;

@AutoCreate
public class AppConfig {

    private final String composeProjectName;
    private final boolean postgresEnabled;
    private final boolean frontEnabled;
    private final boolean dozzleEnabled;

    private final String appMode;
    private final String storageType;
    private final String uiMode;
    private final String javaOpts;

    private final int appPort;
    private final int frontPort;
    private final int dozzlePort;

    private final String dbHost;
    private final int dbPort;
    private final String dbName;
    private final String dbUser;
    private final String dbPassword;

    public AppConfig() {
        this.composeProjectName = envOrDefault("COMPOSE_PROJECT_NAME", "booking_cli_mem");
        this.postgresEnabled = parseBool(envOrDefault("ENABLE_POSTGRES", "false"));
        this.frontEnabled = parseBool(envOrDefault("ENABLE_FRONT", "false"));
        this.dozzleEnabled = parseBool(envOrDefault("ENABLE_DOZZLE", "false"));

        this.appMode = envOrDefault("APP_MODE", "cli").toLowerCase();
        this.storageType = envOrDefault("STORAGE_TYPE", "memory").toLowerCase();
        this.uiMode = envOrDefault("UI_MODE", "cli").toLowerCase();
        this.javaOpts = envOrDefault("JAVA_OPTS", "");

        this.appPort = parseInt(envOrDefault("APP_PORT", "8081"), 8081);
        this.frontPort = parseInt(envOrDefault("FRONT_PORT", "8080"), 8080);
        this.dozzlePort = parseInt(envOrDefault("DOZZLE_PORT", "8888"), 8888);

        this.dbHost = envOrDefault("DB_HOST", "postgres");
        this.dbPort = parseInt(envOrDefault("DB_PORT", envOrDefault("POSTGRES_PORT", "5432")), 5432);
        this.dbName = envOrDefault("DB_NAME", envOrDefault("POSTGRES_DB", "roomly"));
        this.dbUser = envOrDefault("DB_USER", envOrDefault("POSTGRES_USER", "roomly"));
        this.dbPassword = envOrDefault("DB_PASSWORD", envOrDefault("POSTGRES_PASSWORD", ""));
    }

    private static String envOrDefault(String key, String defaultValue) {
        String val = System.getenv(key);
        return (val == null || val.isBlank()) ? defaultValue : val.trim();
    }

    private static boolean parseBool(String value) {
        return "true".equalsIgnoreCase(value)
                || "1".equals(value)
                || "yes".equalsIgnoreCase(value)
                || "on".equalsIgnoreCase(value);
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public String getComposeProjectName() {
        return composeProjectName;
    }

    public boolean isPostgresEnabled() {
        return postgresEnabled;
    }

    public boolean isFrontEnabled() {
        return frontEnabled;
    }

    public boolean isDozzleEnabled() {
        return dozzleEnabled;
    }

    public String getAppMode() {
        return appMode;
    }

    public String getStorageType() {
        return storageType;
    }

    public String getUiMode() {
        return uiMode;
    }

    public String getJavaOpts() {
        return javaOpts;
    }

    public int getAppPort() {
        return appPort;
    }

    public int getFrontPort() {
        return frontPort;
    }

    public int getDozzlePort() {
        return dozzlePort;
    }

    public String getDbHost() {
        return dbHost;
    }

    public int getDbPort() {
        return dbPort;
    }

    public String getDbName() {
        return dbName;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public String jdbcUrl() {
        return "jdbc:postgresql://" + dbHost + ":" + dbPort + "/" + dbName;
    }

    public void printSummary() {
        System.out.println("Roomly Config");
        System.out.println("project=" + composeProjectName
                + ", appMode=" + appMode
                + ", storageType=" + storageType
                + ", uiMode=" + uiMode);
        System.out.println("features: postgres=" + postgresEnabled
                + ", front=" + frontEnabled
                + ", dozzle=" + dozzleEnabled);
        System.out.println("ports: app=" + appPort
                + ", front=" + frontPort
                + ", dozzle=" + dozzleEnabled + " (" + dozzlePort + ")");
        if (postgresEnabled || "postgres".equals(storageType)) {
            System.out.println("db: " + Objects.toString(jdbcUrl(), "") + " (user=" + dbUser + ")");
        }
    }
}
