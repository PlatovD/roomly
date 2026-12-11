package io.github.platovd.roomly;

import io.github.PlatovD.svarog.core.Container;
import io.github.platovd.roomly.launcher.ApplicationRunner;

public class Main {

    public static void main(String[] args) {
        try (Container container = Container.create()) {
            container.getBean(ApplicationRunner.class).run(args);
        }
    }
}
