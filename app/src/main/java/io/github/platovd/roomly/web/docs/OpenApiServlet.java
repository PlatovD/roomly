package io.github.platovd.roomly.web.docs;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;

@AutoCreate
public class OpenApiServlet extends HttpServlet {

    private static final String SPEC_RESOURCE = "web/openapi.yaml";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(SPEC_RESOURCE)) {
            if (stream == null) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "OpenAPI spec not found");
                return;
            }
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/yaml");
            response.setCharacterEncoding("UTF-8");
            stream.transferTo(response.getOutputStream());
        }
    }
}
