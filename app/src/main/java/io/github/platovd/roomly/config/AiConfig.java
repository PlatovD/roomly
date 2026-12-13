package io.github.platovd.roomly.config;

import io.github.PlatovD.svarog.annotation.AutoCreate;

@AutoCreate
public class AiConfig {

    private final String apiUrl;
    private final String apiKey;
    private final String model;
    private final String accessPassword;
    private final boolean cookieSecure;
    private final int sessionTtlSeconds;
    private final int maxTokens;
    private final int timeoutSeconds;
    private final int dataLimitChars;
    private final int dataItemsLimit;

    public AiConfig() {
        this.apiUrl = env("AI_API_URL", "https://api.deepseek.com/chat/completions");
        this.apiKey = env("DEEPSEEK_API_KEY", "");
        this.model = env("AI_MODEL", "deepseek-flash");
        this.accessPassword = env("AI_ACCESS_PASSWORD", "");
        this.cookieSecure = parseBool(env("AI_COOKIE_SECURE", "false"));
        this.sessionTtlSeconds = parseInt(env("AI_SESSION_TTL_SECONDS", "28800"), 28800);
        this.maxTokens = parseInt(env("AI_MAX_TOKENS", "800"), 800);
        this.timeoutSeconds = parseInt(env("AI_TIMEOUT_SECONDS", "60"), 60);
        this.dataLimitChars = Math.max(200, parseInt(env("AI_DATA_LIMIT_CHARS", "6000"), 6000));
        this.dataItemsLimit = Math.max(1, parseInt(env("AI_DATA_ITEMS_LIMIT", "50"), 50));
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getModel() {
        return model;
    }

    public String getAccessPassword() {
        return accessPassword;
    }

    public boolean isCookieSecure() {
        return cookieSecure;
    }

    public int getSessionTtlSeconds() {
        return sessionTtlSeconds;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public int getDataLimitChars() {
        return dataLimitChars;
    }

    public int getDataItemsLimit() {
        return dataItemsLimit;
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static boolean parseBool(String value) {
        return "true".equalsIgnoreCase(value) || "1".equals(value) || "yes".equalsIgnoreCase(value);
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
