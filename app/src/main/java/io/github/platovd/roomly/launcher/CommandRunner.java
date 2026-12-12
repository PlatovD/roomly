package io.github.platovd.roomly.launcher;

import io.github.platovd.roomly.launcher.command.Command;
import java.util.List;

public final class CommandRunner {

    private final List<Command> commands;

    public CommandRunner(List<Command> commands) {
        this.commands = List.copyOf(commands);
    }

    public boolean run(String[] args) {
        if (args.length == 0 || args[0].isBlank()) {
            return false;
        }
        for (Command command : commands) {
            if (args[0].startsWith(command.name())) {
                command.execute(args);
                return true;
            }
        }
        return false;
    }
}
