package io.github.platovd.roomly.web.server;

import jakarta.servlet.ServletContainerInitializer;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRegistration;
import jakarta.servlet.http.HttpServlet;

import java.util.List;
import java.util.Set;

public final class WebServletInitializer implements ServletContainerInitializer {

    private final List<ServletDefinition> definitions;

    public WebServletInitializer(List<ServletDefinition> definitions) {
        this.definitions = List.copyOf(definitions);
    }

    @Override
    public void onStartup(Set<Class<?>> classes, ServletContext context) throws ServletException {
        for (ServletDefinition definition : definitions) {
            ServletRegistration.Dynamic registration = context.addServlet(definition.name(), definition.servlet());
            if (registration == null) {
                throw new ServletException("Servlet '" + definition.name() + "' is already registered");
            }
            registration.addMapping(definition.patterns());
        }
    }

    public record ServletDefinition(String name, HttpServlet servlet, String... patterns) {
    }
}
