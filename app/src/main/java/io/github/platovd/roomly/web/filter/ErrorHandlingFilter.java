package io.github.platovd.roomly.web.filter;

import io.github.platovd.roomly.web.error.WebError;
import io.github.platovd.roomly.web.error.handler.WebExceptionHandler;
import io.github.platovd.roomly.web.http.JsonMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

public class ErrorHandlingFilter implements Filter {

    private final JsonMapper json;
    private final List<WebExceptionHandler> handlers;

    public ErrorHandlingFilter(JsonMapper json, List<WebExceptionHandler> handlers) {
        this.json = json;
        this.handlers = List.copyOf(handlers);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException {
        try {
            chain.doFilter(request, response);
        } catch (Exception e) {
            write(response, resolve(e));
        }
    }

    private WebError resolve(Exception exception) {
        Throwable candidate = unwrap(exception);
        return handlers.stream()
                .filter(handler -> handler.supports(candidate))
                .findFirst()
                .map(handler -> handler.handle(candidate))
                .orElse(new WebError(500, "INTERNAL_ERROR", "Unexpected server error"));
    }

    private Throwable unwrap(Exception exception) {
        if (exception instanceof ServletException servletException) {
            Throwable rootCause = servletException.getRootCause();
            if (rootCause != null) {
                return rootCause;
            }
        }
        return exception;
    }

    private void write(ServletResponse response, WebError error) throws IOException {
        if (!(response instanceof HttpServletResponse httpResponse) || httpResponse.isCommitted()) {
            return;
        }
        httpResponse.resetBuffer();
        json.writeError(httpResponse, error.status(), error.code(), error.message());
    }
}
