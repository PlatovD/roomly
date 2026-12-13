package io.github.platovd.roomly.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.config.AiConfig;
import io.github.platovd.roomly.web.http.ApiException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@AutoCreate
public class DeepSeekClient {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int LOG_BODY_LIMIT = 500;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @AutoInject
    private AiConfig config;

    public String chat(String systemPrompt, String question) {
        if (config.getApiKey().isBlank()) {
            throw new ApiException(503, "AI_NOT_CONFIGURED", "DEEPSEEK_API_KEY is not configured");
        }

        ObjectNode body = MAPPER.createObjectNode();
        body.put("model", config.getModel());
        body.put("temperature", 0.2);
        body.put("max_tokens", config.getMaxTokens());
        body.put("stream", false);

        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system").put("content", systemPrompt);
        messages.addObject().put("role", "user").put("content", question);

        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(URI.create(config.getApiUrl()))
                    .timeout(Duration.ofSeconds(config.getTimeoutSeconds()))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + config.getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body)))
                    .build();
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[ai] Failed to build DeepSeek request: " + describe(e));
            e.printStackTrace(System.err);
            throw new ApiException(502, "AI_UPSTREAM_ERROR",
                    "Failed to build DeepSeek request: " + describe(e));
        }

        long startedAt = System.nanoTime();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            long elapsedMs = (System.nanoTime() - startedAt) / 1_000_000;
            String responseBody = abbreviate(response.body());

            if (response.statusCode() != 200) {
                System.err.println("[ai] DeepSeek HTTP " + response.statusCode()
                        + " in " + elapsedMs + " ms, body=" + responseBody);
                throw new ApiException(502, "AI_UPSTREAM_ERROR",
                        "DeepSeek returned HTTP " + response.statusCode() + ": " + responseBody);
            }

            JsonNode root = MAPPER.readTree(response.body());
            String answer = root.path("choices").path(0).path("message").path("content").asText("").trim();
            if (answer.isEmpty()) {
                System.err.println("[ai] DeepSeek returned empty answer in " + elapsedMs
                        + " ms, body=" + responseBody);
                throw new ApiException(502, "AI_UPSTREAM_ERROR", "DeepSeek returned an empty answer");
            }

            System.err.println("[ai] DeepSeek answered in " + elapsedMs + " ms");
            return answer;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("[ai] DeepSeek request interrupted: " + describe(e));
            throw new ApiException(502, "AI_UPSTREAM_ERROR", "DeepSeek request was interrupted");
        } catch (IOException e) {
            System.err.println("[ai] DeepSeek I/O failure: " + describe(e));
            e.printStackTrace(System.err);
            throw new ApiException(502, "AI_UPSTREAM_ERROR",
                    "Failed to call DeepSeek: " + describe(e));
        }
    }

    private static String describe(Throwable exception) {
        String message = exception.getMessage();
        return exception.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    private static String abbreviate(String body) {
        if (body == null) {
            return "<empty>";
        }
        String compact = body.replaceAll("\\s+", " ").trim();
        return compact.length() <= LOG_BODY_LIMIT
                ? compact
                : compact.substring(0, LOG_BODY_LIMIT) + "…";
    }
}
