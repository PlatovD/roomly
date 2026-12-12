package io.github.platovd.roomly.web.server;

import io.github.PlatovD.svarog.annotation.AutoCreate;
import io.github.PlatovD.svarog.annotation.AutoInject;
import io.github.platovd.roomly.config.AppConfig;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@AutoCreate
public class WebServer {

    @AutoInject
    private AppConfig config;

    @AutoInject
    private WebServerConfig webServerConfig;

    public void start() {
        Tomcat tomcat = new Tomcat();
        Path baseDir = createTempDirectory("roomly-tomcat-");
        tomcat.setBaseDir(baseDir.toString());
        tomcat.setPort(config.getAppPort());
        tomcat.getConnector();

        Context context = tomcat.addContext("", baseDir.toString());
        webServerConfig.configure(context);

        try {
            tomcat.start();
            System.out.println("[web] Tomcat started on port " + config.getAppPort());
            tomcat.getServer().await();
        } catch (LifecycleException e) {
            throw new IllegalStateException("Failed to start Tomcat", e);
        }
    }

    private static Path createTempDirectory(String prefix) {
        try {
            return Files.createTempDirectory(prefix);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create Tomcat base directory", e);
        }
    }
}
