package org.tabletest.spec.runner;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Checks the report fixtures against the JSON Schemas of the report format: every table
 * document that a writer must give, and every suite file and table file that a reader must
 * read. So the schemas and the fixtures state one shape.
 */
class ReportSchemaTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    @TestFactory
    Stream<DynamicContainer> documentsAWriterMustGive() {
        return FixtureFiles.in("report-write").stream().map(file -> DynamicContainer.dynamicContainer(
            file.getFileName().toString(),
            ReportWriteFixture.parseAll(FixtureFiles.read(file)).stream().map(fixture -> DynamicTest.dynamicTest(
                fixture.name(),
                () -> assertEquals(List.of(), ReportSchemas.tableProblems(fixture.expect()))
            ))
        ));
    }

    @TestFactory
    Stream<DynamicContainer> filesAReaderMustRead() {
        return FixtureFiles.in("report-read").stream().map(ReportSchemaTest::readContainer);
    }

    @Test
    void shouldRefuseARowResultWhoseStatusDisagreesWithPassed() throws Exception {
        JsonNode document = JSON.readTree("""
            {"headers": [{"value": "a"}], "rows": [],
             "rowResults": [{"rowIndex": 1, "passed": true, "status": "skipped", "displayName": "a"}]}
            """);

        assertNotEquals(List.of(), ReportSchemas.tableProblems(document));
    }

    @Test
    void shouldRefuseAnActualValueWithoutTheExpectedValue() throws Exception {
        JsonNode document = JSON.readTree("""
            {"headers": [{"value": "a"}], "rows": [],
             "rowResults": [{"rowIndex": 1, "passed": false, "displayName": "a", "actual": "1"}]}
            """);

        assertNotEquals(List.of(), ReportSchemas.tableProblems(document));
    }

    @Test
    void shouldRefuseTheValuesOfAFailureOnAPassedCase() throws Exception {
        JsonNode document = JSON.readTree("""
            {"headers": [{"value": "a"}], "rows": [],
             "rowResults": [{"rowIndex": 1, "passed": true, "displayName": "a", "expected": "1", "actual": "2"}]}
            """);

        assertNotEquals(List.of(), ReportSchemas.tableProblems(document));
    }

    @Test
    void shouldRefuseAnExpectedValueThatIsNotText() throws Exception {
        JsonNode document = JSON.readTree("""
            {"headers": [{"value": "a"}], "rows": [],
             "rowResults": [{"rowIndex": 1, "passed": false, "displayName": "a", "expected": 1, "actual": "2"}]}
            """);

        assertNotEquals(List.of(), ReportSchemas.tableProblems(document));
    }

    @Test
    void shouldRefuseTheColumnOfAFailureWithoutTheValueThatTheCodeGave() throws Exception {
        JsonNode document = JSON.readTree("""
            {"headers": [{"value": "a"}], "rows": [],
             "rowResults": [{"rowIndex": 1, "passed": false, "displayName": "a", "expected": "1", "actual": "2",
                             "expectedColumn": 1}]}
            """);

        assertNotEquals(List.of(), ReportSchemas.tableProblems(document));
    }

    @Test
    void shouldRefuseTheColumnOfAFailureWithoutTheValuesOfTheFailure() throws Exception {
        JsonNode document = JSON.readTree("""
            {"headers": [{"value": "a"}], "rows": [],
             "rowResults": [{"rowIndex": 1, "passed": false, "displayName": "a", "expectedColumn": 1, "actualValue": "2"}]}
            """);

        assertNotEquals(List.of(), ReportSchemas.tableProblems(document));
    }

    @Test
    void shouldRefuseAColumnBeforeTheFirstColumn() throws Exception {
        JsonNode document = JSON.readTree("""
            {"headers": [{"value": "a"}], "rows": [],
             "rowResults": [{"rowIndex": 1, "passed": false, "displayName": "a", "expected": "1", "actual": "2",
                             "expectedColumn": 0, "actualValue": "2"}]}
            """);

        assertNotEquals(List.of(), ReportSchemas.tableProblems(document));
    }

    @Test
    void shouldTakeNullAsTheValueThatTheCodeGave() throws Exception {
        JsonNode document = JSON.readTree("""
            {"headers": [{"value": "a"}], "rows": [],
             "rowResults": [{"rowIndex": 1, "passed": false, "displayName": "a", "expected": "1", "actual": null,
                             "expectedColumn": 1, "actualValue": null}]}
            """);

        assertEquals(List.of(), ReportSchemas.tableProblems(document));
    }

    @Test
    void shouldRefuseACellValueThatIsNotAValueTree() throws Exception {
        JsonNode document = JSON.readTree("""
            {"headers": [{"value": 1}], "rows": []}
            """);

        assertNotEquals(List.of(), ReportSchemas.tableProblems(document));
    }

    @Test
    void shouldRefuseASuiteDocumentWithoutItsTables() throws Exception {
        JsonNode document = JSON.readTree("""
            {"className": "org.example.YearTest", "slug": "year-test"}
            """);

        assertNotEquals(List.of(), ReportSchemas.suiteProblems(document));
    }

    @Test
    void shouldRefuseAPositionBelowOne() throws Exception {
        assertNotEquals(List.of(), ReportSchemas.suiteProblems(suiteWithTableAt("0")));
    }

    @Test
    void shouldRefuseAPositionThatIsNotAWholeNumber() throws Exception {
        assertNotEquals(List.of(), ReportSchemas.suiteProblems(suiteWithTableAt("\"first\"")));
    }

    private static JsonNode suiteWithTableAt(String position) throws Exception {
        return JSON.readTree("""
            {"className": "org.example.YearTest", "slug": "year-test",
             "tableTests": [{"path": "TABLETEST-a.yaml", "slug": "a", "position": %s}]}
            """.formatted(position));
    }

    private static DynamicContainer readContainer(Path file) {
        return DynamicContainer.dynamicContainer(
            file.getFileName().toString(),
            ReportReadFixture.parseAll(FixtureFiles.read(file)).stream()
                .filter(fixture -> !fixture.expectsError())
                .map(fixture -> DynamicTest.dynamicTest(
                    fixture.name(),
                    () -> assertEquals(List.of(), problemsIn(fixture))
                ))
        );
    }

    private static List<String> problemsIn(ReportReadFixture fixture) {
        return fixture.input().stream()
            .flatMap(file -> problemsOf(file).stream().map(problem -> file.path() + ": " + problem))
            .toList();
    }

    private static List<String> problemsOf(ReportReadFixture.ReportFile file) {
        return switch (file.kind()) {
            case SUITE -> ReportSchemas.suiteProblems(file.document());
            case TABLE -> ReportSchemas.tableProblems(file.document());
            case OTHER -> List.of();
        };
    }
}
