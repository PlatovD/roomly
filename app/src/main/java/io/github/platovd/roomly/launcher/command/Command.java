package io.github.platovd.roomly.launcher.command;

public interface Command {

    String name();

    void execute(String[] args);
}
