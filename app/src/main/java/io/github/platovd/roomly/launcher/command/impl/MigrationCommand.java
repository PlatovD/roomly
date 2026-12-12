package io.github.platovd.roomly.launcher.command.impl;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.launcher.command.Command;
import io.github.platovd.roomly.migration.MigrationRunner;

@AutoCreate
public class MigrationCommand implements Command {

    @AutoInject
    private MigrationRunner migrationRunner;

    @Override
    public String name() {
        return "--migrate";
    }

    @Override
    public void execute(String[] args) {
        migrationRunner.run(args);
    }
}
