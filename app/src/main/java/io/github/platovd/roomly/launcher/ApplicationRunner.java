package io.github.platovd.roomly.launcher;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.config.AppConfig;
import io.github.platovd.roomly.launcher.command.impl.DumpCommand;
import io.github.platovd.roomly.launcher.command.impl.MigrationCommand;
import io.github.platovd.roomly.migration.MigrationRunner;
import io.github.platovd.roomly.ui.cli.CliRunner;
import io.github.platovd.roomly.web.server.WebServer;

import java.util.List;

@AutoCreate
public class ApplicationRunner {

    @AutoInject
    private AppConfig config;

    @AutoInject
    private MigrationRunner migrationRunner;

    @AutoInject
    private MigrationCommand migrationCommand;

    @AutoInject
    private DumpCommand dumpCommand;

    @AutoInject
    private CliRunner cliRunner;

    @AutoInject
    private WebServer webServer;

    public void run(String[] args) {
        config.printSummary();

        CommandRunner commandRunner = new CommandRunner(List.of(migrationCommand, dumpCommand));
        if (commandRunner.run(args)) {
            return;
        }

        migrationRunner.migrateIfEnabled();
        runUi();
    }

    private void runUi() {
        switch (config.getUiMode().toLowerCase()) {
            case "cli" -> cliRunner.run();
            case "web" -> webServer.start();
            default -> {
                System.out.println("[warn] Unknown UI_MODE='" + config.getUiMode() + "', fallback to 'cli'.");
                cliRunner.run();
            }
        }
    }
}
