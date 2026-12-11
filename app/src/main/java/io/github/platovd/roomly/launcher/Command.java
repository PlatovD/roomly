package io.github.platovd.roomly.launcher;

public interface Command {

    String name();

    void execute(String[] args);
}
