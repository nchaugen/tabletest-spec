package org.tabletest.spec.runner;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs every parse fixture in the spec against the JVM parser: one container for each
 * fixture file, one test for each case.
 */
class ParseFixturesTest {

    @TestFactory
    Stream<DynamicContainer> parseFixtures() {
        return FixtureFiles.in("parse").stream().map(ParseFixturesTest::container);
    }

    private static DynamicContainer container(Path file) {
        return DynamicContainer.dynamicContainer(
            file.getFileName().toString(),
            ParseFixture.parseAll(FixtureFiles.read(file)).stream().map(ParseFixturesTest::test)
        );
    }

    private static DynamicTest test(ParseFixture fixture) {
        return DynamicTest.dynamicTest(fixture.name(), () -> MarkerSupport.check(fixture.input(), () -> assertEquals(
            fixture.expect().toPrettyString(),
            JvmParse.resultOf(fixture.inputText()).toPrettyString(),
            () -> "Rule '" + fixture.rule() + "', input " + fixture.input()
        )));
    }
}
