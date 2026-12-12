package io.github.platovd.roomly.web.http;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.PlatovD.svarog.annotation.AutoCreate;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@AutoCreate
public class JsonMapper {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public <T> T read(HttpServletRequest request, Class<T> type) throws IOException {
        try {
            return mapper.readValue(request.getInputStream(), type);
        } catch (IOException e) {
            throw new ApiException(400, "BAD_REQUEST", "Invalid JSON body: " + e.getMessage());
        }
    }

    public void write(HttpServletResponse response, int status, Object data) throws IOException {
        writeBody(response, status, BaseDto.ok(data));
    }

    public void writeError(HttpServletResponse response, int status, String code, String message) throws IOException {
        writeBody(response, status, BaseDto.error(new ApiError(code, message)));
    }

    private void writeBody(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        mapper.writeValue(response.getOutputStream(), body);
    }
}
