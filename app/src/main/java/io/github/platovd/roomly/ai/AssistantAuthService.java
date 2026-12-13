package io.github.platovd.roomly.ai;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.config.AiConfig;
import io.github.platovd.roomly.web.http.ApiException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@AutoCreate
public class AssistantAuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final Map<String, Instant> sessions = new ConcurrentHashMap<>();

    @AutoInject
    private AiConfig config;

    public String login(String password) {
        String expected = config.getAccessPassword();
        if (expected.isBlank()) {
            throw new ApiException(503, "AI_NOT_CONFIGURED", "AI_ACCESS_PASSWORD is not configured");
        }

        byte[] actualBytes = password == null ? new byte[0] : password.getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), actualBytes)) {
            throw new ApiException(401, "UNAUTHORIZED", "Invalid AI password");
        }

        Instant now = Instant.now();
        sessions.entrySet().removeIf(entry -> entry.getValue().isBefore(now));

        String token = newToken();
        sessions.put(token, now.plusSeconds(config.getSessionTtlSeconds()));
        return token;
    }

    public boolean isValid(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        Instant expiresAt = sessions.get(token);
        if (expiresAt == null) {
            return false;
        }
        if (expiresAt.isBefore(Instant.now())) {
            sessions.remove(token);
            return false;
        }
        return true;
    }

    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
