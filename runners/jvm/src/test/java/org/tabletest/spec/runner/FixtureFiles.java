package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Finds the fixture files of the spec, one folder for each kind of fixture, and reads them.
 */
final class FixtureFiles {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private FixtureFiles() {
    }

    /** The fixture files of one folder in name order, failing when there are none, so that zero tests is never a pass. */
    static List<Path> in(String folder) {
        Path directory = Path.of(System.getProperty("fixtures.root", "../../fixtures")).resolve(folder);
        try (Stream<Path> files = Files.list(directory)) {
            List<Path> fixtures = files
                .filter(file -> file.getFileName().toString().endsWith(".json"))
                .sorted()
                .toList();
            if (fixtures.isEmpty()) {
                throw new IllegalStateException("No fixtures in " + directory.toAbsolutePath());
            }
            return fixtures;
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot list the fixtures in " + directory.toAbsolutePath(), error);
        }
    }

    /** The JSON content of one fixture file. */
    static JsonNode read(Path file) {
        try {
            return MAPPER.readTree(file.toFile());
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot read the fixture file " + file, error);
        }
    }
}
