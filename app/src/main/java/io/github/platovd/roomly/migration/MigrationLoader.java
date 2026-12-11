package io.github.platovd.roomly.migration;

import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class MigrationLoader {

    private static final String DIRECTORY = "db/migration";
    private static final Pattern UP_FILE = Pattern.compile("^V(\\d+)__(.+)\\.sql$");
    private static final Pattern DOWN_FILE = Pattern.compile("^U(\\d+)__(.+)\\.sql$");

    public List<Migration> load() {
        Map<Long, String> upFiles = new TreeMap<>();
        Map<Long, String> downFiles = new TreeMap<>();

        for (String name : resourceNames()) {
            Matcher up = UP_FILE.matcher(name);
            if (up.matches()) {
                upFiles.put(Long.parseLong(up.group(1)), name);
                continue;
            }
            Matcher down = DOWN_FILE.matcher(name);
            if (down.matches()) {
                downFiles.put(Long.parseLong(down.group(1)), name);
            }
        }

        List<Migration> migrations = new ArrayList<>(upFiles.size());
        for (Map.Entry<Long, String> entry : upFiles.entrySet()) {
            String downFile = downFiles.get(entry.getKey());
            migrations.add(new Migration(
                    entry.getKey(),
                    description(entry.getValue()),
                    read(entry.getValue()),
                    downFile == null ? null : read(downFile)
            ));
        }
        return migrations;
    }

    private List<String> resourceNames() {
        Set<String> names = new TreeSet<>();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        if (classLoader == null) {
            classLoader = MigrationLoader.class.getClassLoader();
        }

        try {
            Enumeration<URL> resources = classLoader.getResources(DIRECTORY);
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                if ("file".equals(resource.getProtocol())) {
                    collectFromDirectory(resource, names);
                } else if ("jar".equals(resource.getProtocol())) {
                    collectFromJarUrl(resource, names);
                }
            }
            collectFromCodeSource(names);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to list migrations in " + DIRECTORY, e);
        }

        return new ArrayList<>(names);
    }

    private void collectFromDirectory(URL resource, Set<String> names) {
        try (Stream<Path> files = Files.list(Path.of(resource.toURI()))) {
            files.filter(Files::isRegularFile)
                    .map(file -> file.getFileName().toString())
                    .forEach(names::add);
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("Failed to read migrations from " + resource, e);
        }
    }

    private void collectFromJarUrl(URL resource, Set<String> names) {
        try {
            JarURLConnection connection = (JarURLConnection) resource.openConnection();
            try (JarFile jar = connection.getJarFile()) {
                collectFromJar(jar, names);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read migrations from " + resource, e);
        }
    }

    private void collectFromCodeSource(Set<String> names) {
        try {
            var codeSource = MigrationLoader.class.getProtectionDomain().getCodeSource();
            if (codeSource == null) {
                return;
            }
            Path path = Path.of(codeSource.getLocation().toURI());
            if (!Files.isDirectory(path)) {
                try (JarFile jar = new JarFile(path.toFile())) {
                    collectFromJar(jar, names);
                }
            }
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("Failed to read migrations from application code source", e);
        }
    }

    private void collectFromJar(JarFile jar, Set<String> names) {
        jar.stream()
                .map(JarEntry::getName)
                .filter(name -> name.startsWith(DIRECTORY + "/"))
                .map(name -> name.substring(DIRECTORY.length() + 1))
                .filter(name -> !name.isEmpty() && !name.contains("/"))
                .forEach(names::add);
    }

    private String read(String resourceName) {
        String resource = DIRECTORY + "/" + resourceName;
        try (InputStream stream = MigrationLoader.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IllegalStateException("Migration resource not found: " + resource);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read migration resource: " + resource, e);
        }
    }

    private static String description(String fileName) {
        Matcher matcher = UP_FILE.matcher(fileName);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid migration file name: " + fileName);
        }
        return matcher.group(2).replace('_', ' ');
    }
}
