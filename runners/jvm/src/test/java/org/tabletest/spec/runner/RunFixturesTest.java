package org.tabletest.spec.runner;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs every run fixture in the spec against the JVM runner: one container for each fixture
 * file, one test for each case.
 */
class RunFixturesTest {

    @TestFactory
    Stream<DynamicContainer> runFixtures() {
        return FixtureFiles.in("run").stream().map(RunFixturesTest::container);
    }

    private static DynamicContainer container(Path file) {
        return DynamicContainer.dynamicContainer(
            file.getFileName().toString(),
            RunFixture.parseAll(FixtureFiles.read(file)).stream().map(RunFixturesTest::test)
        );
    }

    private static DynamicTest test(RunFixture fixture) {
        return DynamicTest.dynamicTest(fixture.name(), () -> MarkerSupport.check(fixture.input(), () -> assertEquals(
            fixture.expect().toPrettyString(),
            JvmRun.resultOf(fixture.inputText(), fixture.parameters()).toPrettyString(),
            () -> "Rule '" + fixture.rule() + "', parameters " + fixture.parameters() + ", input " + fixture.input()
        )));
    }
}
