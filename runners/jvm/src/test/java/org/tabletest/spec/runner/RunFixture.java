package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * One run fixture case: the table text, the kinds of the test function's parameters, and the
 * test cases or the error the runner must give.
 */
record RunFixture(
    String name,
    String rule,
    List<String> input,
    List<String> parameters,
    JsonNode expect,
    Optional<String> source
) {

    /** Reads every case of one fixture file, refusing a file that breaks the fixture format. */
    static List<RunFixture> parseAll(JsonNode file) {
        if (!file.isArray()) {
            throw new IllegalArgumentException("A fixture file must hold a JSON array of cases");
        }
        List<RunFixture> cases = StreamSupport.stream(file.spliterator(), false)
            .map(RunFixture::parse)
            .toList();
        long distinctNames = cases.stream().map(RunFixture::name).distinct().count();
        if (distinctNames != cases.size()) {
            throw new IllegalArgumentException("Two cases in one fixture file have the same name");
        }
        return cases;
    }

    /** Reads one case. */
    static RunFixture parse(JsonNode node) {
        return new RunFixture(
            required(node, "name").asText(),
            required(node, "rule").asText(),
            texts(required(node, "input")),
            texts(required(node, "parameters")),
            required(node, "expect"),
            Optional.ofNullable(node.get("source")).map(JsonNode::asText)
        );
    }

    /** The table text: the input lines joined with a line feed. */
    String inputText() {
        return String.join("\n", input);
    }

    private static List<String> texts(JsonNode array) {
        return StreamSupport.stream(array.spliterator(), false).map(JsonNode::asText).toList();
    }

    private static JsonNode required(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            throw new IllegalArgumentException("A fixture case has no '" + field + "': " + node);
        }
        return value;
    }
}
