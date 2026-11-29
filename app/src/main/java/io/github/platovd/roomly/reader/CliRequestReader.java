package io.github.platovd.roomly.reader;

import io.github.platovd.roomly.controller.core.Request;
import io.github.platovd.roomly.controller.core.RequestReader;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class CliRequestReader implements RequestReader {
    private final Scanner scanner;

    public CliRequestReader(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public Optional<Request> read() {
        System.out.print("\nroomly> ");
        if (!scanner.hasNextLine()) {
            return Optional.empty();
        }
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) {
            return Optional.of(new Request("", Map.of(), null));
        }

        String[] tokens = raw.split("\\s+");
        String path = tokens[0];
        Map<String, String> params = new HashMap<>();

        for (int i = 1; i < tokens.length; i++) {
            int eq = tokens[i].indexOf('=');
            if (eq > 0) {
                params.put(tokens[i].substring(0, eq), tokens[i].substring(eq + 1));
            }
        }

        return Optional.of(new Request(path, params, label -> {
            System.out.print(label + ": ");
            return scanner.nextLine().trim();
        }));
    }
}
