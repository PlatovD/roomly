package io.github.platovd.roomly.web.server;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.web.api.v1.assistant.AssistantServlet;
import io.github.platovd.roomly.web.api.v1.bookings.BookingsServlet;
import io.github.platovd.roomly.web.api.v1.equipment.EquipmentServlet;
import io.github.platovd.roomly.web.api.v1.rooms.RoomsServlet;
import io.github.platovd.roomly.web.api.v1.users.UsersServlet;
import io.github.platovd.roomly.web.docs.OpenApiServlet;
import io.github.platovd.roomly.web.docs.SwaggerUiServlet;
import io.github.platovd.roomly.web.monitoring.HealthServlet;
import io.github.platovd.roomly.web.error.WebExceptionHandlerConfig;
import io.github.platovd.roomly.web.filter.ErrorHandlingFilter;
import io.github.platovd.roomly.web.filter.LoggingFilter;
import io.github.platovd.roomly.web.http.JsonMapper;
import io.github.platovd.roomly.web.server.WebServletInitializer.ServletDefinition;
import jakarta.servlet.Filter;
import org.apache.catalina.Context;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;

import java.util.List;
import java.util.Set;

@AutoCreate
public class WebServerConfig {

    private static final String API_V1 = "/api/v1";

    @AutoInject
    private JsonMapper jsonMapper;

    @AutoInject
    private WebExceptionHandlerConfig exceptionHandlerConfig;

    @AutoInject
    private UsersServlet usersServlet;

    @AutoInject
    private RoomsServlet roomsServlet;

    @AutoInject
    private EquipmentServlet equipmentServlet;

    @AutoInject
    private BookingsServlet bookingsServlet;

    @AutoInject
    private AssistantServlet assistantServlet;

    @AutoInject
    private OpenApiServlet openApiServlet;

    @AutoInject
    private SwaggerUiServlet swaggerUiServlet;

    public void configure(Context context) {
        List<ServletDefinition> servlets = List.of(
                new ServletDefinition("health", new HealthServlet(), "/health"),
                new ServletDefinition("users", usersServlet, API_V1 + "/users", API_V1 + "/users/*"),
                new ServletDefinition("rooms", roomsServlet, API_V1 + "/rooms", API_V1 + "/rooms/*"),
                new ServletDefinition("equipment", equipmentServlet, API_V1 + "/equipment", API_V1 + "/equipment/*"),
                new ServletDefinition("bookings", bookingsServlet, API_V1 + "/bookings", API_V1 + "/bookings/*"),
                new ServletDefinition("assistant", assistantServlet, API_V1 + "/assistant", API_V1 + "/assistant/*"),
                new ServletDefinition("openapi", openApiServlet, API_V1 + "/openapi.yaml"),
                new ServletDefinition("docs", swaggerUiServlet, "/docs", "/docs/*")
        );
        context.addServletContainerInitializer(new WebServletInitializer(servlets), Set.of());

        addFilter(context, "logging", new LoggingFilter());
        addFilter(context, "errors", new ErrorHandlingFilter(jsonMapper, exceptionHandlerConfig.getHandlers()));
    }

    private static void addFilter(Context context, String name, Filter filter) {
        FilterDef definition = new FilterDef();
        definition.setFilterName(name);
        definition.setFilter(filter);
        context.addFilterDef(definition);

        FilterMap mapping = new FilterMap();
        mapping.setFilterName(name);
        mapping.addURLPattern("/*");
        context.addFilterMap(mapping);
    }
}
