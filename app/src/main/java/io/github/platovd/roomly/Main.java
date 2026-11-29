package io.github.platovd.roomly;

import io.github.PlatovD.svarog.core.Container;
import io.github.platovd.roomly.config.AppConfig;
import io.github.platovd.roomly.ui.cli.CliRunner;

public class Main {

    public static void main(String[] args) {
        try (Container container = Container.create()) {
            AppConfig config = container.getBean(AppConfig.class);
            config.printSummary();

            switch (config.getUiMode().toLowerCase()) {
                case "cli" -> container.getBean(CliRunner.class).run();
                default -> {
                    System.out.println("[warn] Unknown UI_MODE='" + config.getUiMode() + "', fallback to 'cli'.");
                    container.getBean(CliRunner.class).run();
                }
            }
        }
    }
}
