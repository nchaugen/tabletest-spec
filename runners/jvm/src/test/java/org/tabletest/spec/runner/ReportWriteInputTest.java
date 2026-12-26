package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks each report-write fixture against the JVM parser and runner: the cell values of the
 * expected document are the parse of the table (SPEC 5.5), the row results state the results of
 * the fixture (SPEC 5.8), and the fixture has one result for each test case of the run. The writers run the fixtures in their own repositories.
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
                    rowResultsOf(fixture.results().orElse(List.of())),
                    expect.get("rowResults"),
                    "One row result for each result, with its name, its outcome, its message and its values"),
                () -> assertEquals(
                    List.of(),
                    columnsOutsideTheTable(fixture.results().orElse(List.of()), expect.get("headers").size()),
                    "The column of a failure is a column of the table"),
                () -> fixture.results().ifPresent(results -> assertEquals(
                    JvmRun.resultOf(fixture.inputText(), fixture.parameters()).get("cases").size(),
                    results.size(),
                    "One result for each test case of the run"))
            );
        });
    }

    /** The row results that SPEC 5.8 gives for the results of a run, in run order. */
    private static ArrayNode rowResultsOf(List<ReportWriteFixture.Result> results) {
        return IntStream.range(0, results.size())
            .mapToObj(index -> rowResultOf(index + 1, results.get(index)))
            .collect(JSON::arrayNode, ArrayNode::add, ArrayNode::addAll);
    }

    private static ObjectNode rowResultOf(int position, ReportWriteFixture.Result result) {
        ObjectNode rowResult = JSON.objectNode();
        rowResult.put("rowIndex", position);
        rowResult.put("passed", result.outcome().equals("passed"));
        rowResult.put("status", result.outcome());
        rowResult.put("displayName", result.name());
        result.message().ifPresent(message -> rowResult.put("errorMessage", message));
        result.failure().ifPresent(compared -> {
            rowResult.set("expected", compared.expected());
            rowResult.set("actual", compared.actual());
            compared.cell().ifPresent(cell -> {
                rowResult.set("expectedColumn", cell.expectedColumn());
                rowResult.set("actualValue", cell.actualValue());
            });
        });
        return rowResult;
    }

    private static List<Integer> columnsOutsideTheTable(List<ReportWriteFixture.Result> results, int columns) {
        return results.stream()
            .flatMap(result -> result.failure().flatMap(ReportWriteFixture.Compared::cell).stream())
            .map(cell -> cell.expectedColumn().asInt())
            .filter(column -> column < 1 || column > columns)
            .toList();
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
