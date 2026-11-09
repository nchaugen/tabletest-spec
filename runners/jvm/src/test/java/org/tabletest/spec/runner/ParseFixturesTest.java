package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs every parse fixture in the spec against the JVM parser: one container for each
 * fixture file, one test for each case.
 */
class ParseFixturesTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @TestFactory
    Stream<DynamicContainer> parseFixtures() {
        return fixtureFiles().stream().map(ParseFixturesTest::container);
    }

    private static DynamicContainer container(Path file) {
        return DynamicContainer.dynamicContainer(
            file.getFileName().toString(),
            ParseFixture.parseAll(read(file)).stream().map(ParseFixturesTest::test)
        );
    }

    private static DynamicTest test(ParseFixture fixture) {
        return DynamicTest.dynamicTest(fixture.name(), () -> assertEquals(
            fixture.expect().toPrettyString(),
            JvmParse.resultOf(fixture.inputText()).toPrettyString(),
            () -> "Rule '" + fixture.rule() + "', input " + fixture.input()
        ));
    }

    /** The fixture files, failing when there are none, so that zero tests is never a pass. */
    private static List<Path> fixtureFiles() {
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

    private static JsonNode read(Path file) {
        try {
            return MAPPER.readTree(file.toFile());
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot read the fixture file " + file, error);
        }
    }
}
