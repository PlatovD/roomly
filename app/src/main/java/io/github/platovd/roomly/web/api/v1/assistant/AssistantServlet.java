package io.github.platovd.roomly.web.api.v1.assistant;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.ai.AssistantAuthService;
import io.github.platovd.roomly.ai.AssistantService;
import io.github.platovd.roomly.config.AiConfig;
import io.github.platovd.roomly.web.api.BaseApiServlet;
import io.github.platovd.roomly.web.api.v1.assistant.dto.AskRequest;
import io.github.platovd.roomly.web.api.v1.assistant.dto.AssistantAnswer;
import io.github.platovd.roomly.web.api.v1.assistant.dto.AssistantStatus;
import io.github.platovd.roomly.web.api.v1.assistant.dto.LoginRequest;
import io.github.platovd.roomly.web.http.ApiException;
import io.github.platovd.roomly.web.http.HttpSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@AutoCreate
@WebServlet(urlPatterns = {"/api/v1/assistant", "/api/v1/assistant/*"})
public class AssistantServlet extends BaseApiServlet {

    private static final String COOKIE_NAME = "roomly_ai_session";
    private static final String COOKIE_PATH = "/api/v1/assistant";

    @AutoInject
    private AssistantService assistantService;

    @AutoInject
    private AssistantAuthService authService;

    @AutoInject
    private AiConfig aiConfig;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if ("status".equals(path(request))) {
            json.write(response, 200, new AssistantStatus(authService.isValid(sessionToken(request))));
            return;
        }
        throw HttpSupport.methodNotAllowed("GET", "POST");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        switch (path(request)) {
            case "login" -> login(request, response);
            case "ask" -> ask(request, response);
            case "logout" -> logout(request, response);
            default -> throw HttpSupport.notFound("Unknown assistant path");
        }
    }

    private void login(HttpServletRequest request, HttpServletResponse response) throws IOException {
        LoginRequest body = json.read(request, LoginRequest.class);
        String token = authService.login(body.password());
        setSessionCookie(response, token);
        json.write(response, 200, new AssistantStatus(true));
    }

    private void ask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String token = sessionToken(request);
        if (!authService.isValid(token)) {
            throw new ApiException(401, "UNAUTHORIZED", "AI session is not valid");
        }

        AskRequest body = json.read(request, AskRequest.class);
        json.write(response, 200, new AssistantAnswer(assistantService.ask(body.question())));
    }

    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        authService.logout(sessionToken(request));
        clearSessionCookie(response);
        json.write(response, 200, new AssistantStatus(false));
    }

    private String sessionToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private void setSessionCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(COOKIE_NAME, token);
        cookie.setHttpOnly(true);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(aiConfig.getSessionTtlSeconds());
        cookie.setSecure(aiConfig.isCookieSecure());
        cookie.setAttribute("SameSite", "Strict");
        response.addCookie(cookie);
    }

    private void clearSessionCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(COOKIE_NAME, "");
        cookie.setHttpOnly(true);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(0);
        cookie.setSecure(aiConfig.isCookieSecure());
        cookie.setAttribute("SameSite", "Strict");
        response.addCookie(cookie);
    }
}
