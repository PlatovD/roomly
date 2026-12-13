package io.github.platovd.roomly.ai;

import io.github.PlatovD.svarog.annotation.AutoCreate;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@AutoCreate
public class AssistantContext {

    private static final String RESOURCE = "ai/assistant-context.md";

    private final String context = load();

    public String systemPrompt() {
        return """
                Ты — встроенный ассистент учебного проекта Roomly.
                Отвечай по-русски, кратко и по делу. Опирайся только на контекст ниже.
                Если данных не хватает, честно скажи об этом и предложи, что уточнить.
                Не придумывай новые эндпоинты, поля или команды.
                Если вопрос касается текущих комнат, пользователей, оборудования или броней,
                используй актуальный срез данных БД, который идёт ниже.

                """ + context + "\n\nСегодня: " + LocalDate.now() + ".";
    }

    private String load() {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Assistant context not found: " + RESOURCE);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read assistant context: " + RESOURCE, e);
        }
    }
}
