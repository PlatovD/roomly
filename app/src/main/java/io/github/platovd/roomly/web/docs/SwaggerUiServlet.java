package io.github.platovd.roomly.web.docs;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;

@AutoCreate
public class SwaggerUiServlet extends HttpServlet {

    private static final String WEBJAR_BASE = "META-INF/resources/webjars/swagger-ui/5.36.0/";

    private static final String INDEX_HTML = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <title>Roomly API</title>
              <link rel="stylesheet" href="/docs/swagger-ui.css">
            </head>
            <body>
            <div id="swagger-ui"></div>
            <script src="/docs/swagger-ui-bundle.js"></script>
            <script src="/docs/swagger-ui-standalone-preset.js"></script>
            <script>
              window.onload = function () {
                window.ui = SwaggerUIBundle({
                  url: "/api/v1/openapi.yaml",
                  dom_id: "#swagger-ui",
                  deepLinking: true,
                  presets: [SwaggerUIBundle.presets.apis, SwaggerUIStandalonePreset],
                  layout: "StandaloneLayout"
                });
              };
            </script>
            </body>
            </html>
            """;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        String asset = path == null || path.isBlank() || "/".equals(path) ? "index.html" : path.substring(1);

        if ("index.html".equals(asset)) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("text/html");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(INDEX_HTML);
            return;
        }

        if (asset.contains("..") || asset.startsWith("/")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(WEBJAR_BASE + asset)) {
            if (stream == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType(contentType(asset));
            stream.transferTo(response.getOutputStream());
        }
    }

    private static String contentType(String asset) {
        if (asset.endsWith(".css")) {
            return "text/css";
        }
        if (asset.endsWith(".js")) {
            return "application/javascript";
        }
        if (asset.endsWith(".png")) {
            return "image/png";
        }
        if (asset.endsWith(".html")) {
            return "text/html";
        }
        return "application/octet-stream";
    }
}
