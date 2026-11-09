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
 * Finds the parse fixture files of the spec and reads their cases.
 */
final class FixtureFiles {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private FixtureFiles() {
    }

    /** The fixture files in name order, failing when there are none, so that zero tests is never a pass. */
    static List<Path> all() {
        Path directory = Path.of(System.getProperty("fixtures.dir", "../../fixtures/parse"));
        try (Stream<Path> files = Files.list(directory)) {
            List<Path> fixtures = files
                .filter(file -> file.getFileName().toString().endsWith(".json"))
                .sorted()
                .toList();
            if (fixtures.isEmpty()) {
                throw new IllegalStateException("No parse fixtures in " + directory.toAbsolutePath());
            }
            return fixtures;
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot list the parse fixtures in " + directory.toAbsolutePath(), error);
        }
    }

    /** Every case of one fixture file. */
    static List<ParseFixture> casesOf(Path file) {
        return ParseFixture.parseAll(read(file));
    }

    private static JsonNode read(Path file) {
        try {
            return MAPPER.readTree(file.toFile());
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot read the fixture file " + file, error);
        }
    }
}
