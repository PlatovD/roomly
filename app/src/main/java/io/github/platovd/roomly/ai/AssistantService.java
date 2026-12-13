package io.github.platovd.roomly.ai;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.web.http.ApiException;

@AutoCreate
public class AssistantService {

    private static final int MAX_QUESTION_LENGTH = 2000;

    @AutoInject
    private DeepSeekClient deepSeekClient;

    @AutoInject
    private AssistantContext context;

    @AutoInject
    private AssistantDataContext dataContext;

    public String ask(String question) {
        if (question == null || question.isBlank()) {
            throw new ApiException(400, "BAD_REQUEST", "Question must not be empty");
        }
        if (question.length() > MAX_QUESTION_LENGTH) {
            throw new ApiException(400, "BAD_REQUEST", "Question is too long");
        }
        String systemPrompt = context.systemPrompt() + "\n\n" + dataContext.snapshot();
        return deepSeekClient.chat(systemPrompt, question.trim());
    }
}
