package io.github.platovd.roomly.writer;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.platovd.roomly.controller.core.Response;
import io.github.platovd.roomly.controller.core.ResponseWriter;

import java.util.List;

@AutoCreate
public class CliResponseWriter implements ResponseWriter {

    @Override
    public void write(Response response) {
        if (response.success()) {
            System.out.println(response.message());
            if (response.data() instanceof List<?> list) {
                if (list.isEmpty()) {
                    System.out.println("  (empty)");
                } else {
                    list.forEach(item -> System.out.println("  - " + item));
                }
            } else if (response.data() != null) {
                System.out.println("  " + response.data());
            }
        } else {
            System.err.println(response.message());
        }
    }
}
