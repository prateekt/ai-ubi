package com.aiubi.simulation;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Loads scenario definitions from JSON files.
 */
public class ScenarioLoader {

    private final ObjectMapper mapper = new ObjectMapper();

    public Scenario load(Path path) throws IOException {
        return mapper.readValue(Files.readString(path), Scenario.class);
    }

    public Scenario loadFromClasspath(String resourcePath) throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            return mapper.readValue(is, Scenario.class);
        }
    }

    public List<Scenario> loadAllFromDirectory(Path directory) throws IOException {
        List<Scenario> scenarios = new ArrayList<>();
        if (!Files.isDirectory(directory)) {
            return scenarios;
        }
        try (Stream<Path> paths = Files.list(directory)) {
            paths.filter(p -> p.toString().endsWith(".json"))
                    .sorted()
                    .forEach(p -> {
                        try {
                            scenarios.add(load(p));
                        } catch (IOException e) {
                            throw new RuntimeException("Failed to load scenario: " + p, e);
                        }
                    });
        }
        return scenarios;
    }

    public void save(Scenario scenario, Path path) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), scenario);
    }
}
