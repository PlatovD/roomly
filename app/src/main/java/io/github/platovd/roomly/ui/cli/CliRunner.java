package io.github.platovd.roomly.ui.cli;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.controller.core.Request;
import io.github.platovd.roomly.controller.core.RequestReader;
import io.github.platovd.roomly.controller.core.Response;
import io.github.platovd.roomly.controller.core.ResponseWriter;
import io.github.platovd.roomly.reader.CliRequestReader;
import io.github.platovd.roomly.router.RouterConfig;

import java.util.Optional;
import java.util.Scanner;

@AutoCreate
public class CliRunner {

    @AutoInject
    private RouterConfig routerConfig;

    @AutoInject
    private ResponseWriter responseWriter;

    public void run() {
        printBanner();

        try (Scanner scanner = new Scanner(System.in)) {
            RequestReader reader = new CliRequestReader(scanner);

            boolean running = true;
            while (running) {
                Optional<Request> optRequest = reader.read();
                if (optRequest.isEmpty()) {
                    break;
                }

                Request request = optRequest.get();
                if (request.path().isBlank()) {
                    continue;
                }
                if ("exit".equalsIgnoreCase(request.path())) {
                    System.out.println("Bye!");
                    running = false;
                    continue;
                }

                Response response = routerConfig.entryPoint().handle(request);
                responseWriter.write(response);
            }
        }
    }

    private void printBanner() {
        System.out.println("""
                +----------------------------------------------------------+
                
                |  ____   ___   ___  __  __ _  __   __                     |
                | |  _ \\ / _ \\ / _ \\|  \\/  | | \\ \\ / /                     |
                | | |_) | | | | | | | |\\/| | |  \\ V /                      |
                | |  _ <| |_| | |_| | |  | | |___| |                       |
                | |_| \\_\\\\___/ \\___/|_|  |_|_____|_|                       |
                |                                                          |
                |  Workspace & Meeting Scheduling CLI                      |
                |  Type 'help' to see available routes or 'exit' to quit.  |
                +----------------------------------------------------------+
                """);
    }
}
