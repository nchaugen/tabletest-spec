package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.nio.file.Path;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks each report-write fixture against the JVM parser and runner: the cell values of the
 * expected document are the parse of the table (SPEC 5.5), and the fixture has one result for
 * each test case of the run (SPEC 5.8). The writers run the fixtures in their own repositories.
 */
class ReportWriteInputTest {
    private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

    @TestFactory
    Stream<DynamicContainer> reportWriteFixtures() {
        return FixtureFiles.in("report-write").stream().map(ReportWriteInputTest::container);
    }

    private static DynamicContainer container(Path file) {
        return DynamicContainer.dynamicContainer(
            file.getFileName().toString(),
            ReportWriteFixture.parseAll(FixtureFiles.read(file)).stream().map(ReportWriteInputTest::test)
        );
    }

    private static DynamicTest test(ReportWriteFixture fixture) {
        return DynamicTest.dynamicTest(fixture.name(), () -> {
            JsonNode parsed = JvmParse.resultOf(fixture.inputText());
            JsonNode expect = fixture.expect();
            assertAll(
                () -> assertEquals(parsed.get("headers"), values(expect.get("headers")), "The header values"),
                () -> assertEquals(parsed.get("rows"), rowValues(expect.get("rows")), "The row values"),
                () -> assertEquals(
                    fixture.results().map(results -> results.size()).orElse(0),
                    expect.get("rowResults").size(),
                    "One row result for each result"),
                () -> fixture.results().ifPresent(results -> assertEquals(
                    JvmRun.resultOf(fixture.inputText(), fixture.parameters()).get("cases").size(),
                    results.size(),
                    "One result for each test case of the run"))
            );
        });
    }

    private static ArrayNode rowValues(JsonNode rows) {
        return StreamSupport.stream(rows.spliterator(), false)
            .map(ReportWriteInputTest::values)
            .collect(JSON::arrayNode, ArrayNode::add, ArrayNode::addAll);
    }

    private static ArrayNode values(JsonNode cells) {
        return StreamSupport.stream(cells.spliterator(), false)
            .map(cell -> cell.get("value"))
            .collect(JSON::arrayNode, ArrayNode::add, ArrayNode::addAll);
    }
}
