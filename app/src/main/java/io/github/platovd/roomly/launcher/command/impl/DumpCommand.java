package io.github.platovd.roomly.launcher.command.impl;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.dump.DumpService;
import io.github.platovd.roomly.launcher.command.Command;

import java.nio.file.Path;

@AutoCreate
public class DumpCommand implements Command {

    private static final String EXPORT = "--dump-export";
    private static final String IMPORT = "--dump-import";

    @AutoInject
    private DumpService dumpService;

    @Override
    public String name() {
        return "--dump";
    }

    @Override
    public void execute(String[] args) {
        String command = args[0];

        if (command.equals(EXPORT) || command.startsWith(EXPORT + "=")) {
            String value = value(command, EXPORT, args, DumpService.DEFAULT_FILE);
            Path file = dumpService.export(Path.of(value.isBlank() ? DumpService.DEFAULT_FILE : value));
            System.out.println("[dump] Exported to " + file);
            return;
        }

        if (command.equals(IMPORT) || command.startsWith(IMPORT + "=")) {
            String value = value(command, IMPORT, args, null);
            Path file = Path.of(value);
            dumpService.importDump(file);
            System.out.println("[dump] Imported from " + file.toAbsolutePath());
            return;
        }

        throw new IllegalArgumentException("Usage: --dump-export[=path] | --dump-import=path");
    }

    private static String value(String command, String prefix, String[] args, String fallback) {
        if (command.startsWith(prefix + "=")) {
            return command.substring(prefix.length() + 1);
        }
        if (args.length > 1) {
            return args[1];
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalArgumentException("Path is required: " + prefix + "=<file>");
    }
}
