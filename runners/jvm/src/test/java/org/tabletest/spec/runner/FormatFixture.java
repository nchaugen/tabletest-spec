package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * One format fixture case: the table text, and the text a formatter must give for it, or
 * the input itself when the formatter must leave it unchanged.
 */
record FormatFixture(String name, String rule, List<String> input, Optional<List<String>> output, Optional<String> source) {

    /** Reads every case of one fixture file, refusing a file that breaks the fixture format. */
    static List<FormatFixture> parseAll(JsonNode file) {
        if (!file.isArray()) {
            throw new IllegalArgumentException("A fixture file must hold a JSON array of cases");
        }
        List<FormatFixture> cases = StreamSupport.stream(file.spliterator(), false)
            .map(FormatFixture::parse)
            .toList();
        long distinctNames = cases.stream().map(FormatFixture::name).distinct().count();
        if (distinctNames != cases.size()) {
            throw new IllegalArgumentException("Two cases in one fixture file have the same name");
        }
        return cases;
    }

    /** Reads one case: `expect` is `{"output": [lines]}` or `"unchanged"`. */
    static FormatFixture parse(JsonNode node) {
        JsonNode expect = required(node, "expect");
        Optional<List<String>> output;
        if (expect.isTextual() && expect.asText().equals("unchanged")) {
            output = Optional.empty();
        } else if (expect.has("output")) {
            output = Optional.of(lines(expect.get("output")));
        } else {
            throw new IllegalArgumentException("A format fixture expects an output or \"unchanged\": " + node);
        }
        return new FormatFixture(
            required(node, "name").asText(),
            required(node, "rule").asText(),
            lines(required(node, "input")),
            output,
            Optional.ofNullable(node.get("source")).map(JsonNode::asText)
        );
    }

    /** The table text: the input lines joined with a line feed. */
    String inputText() {
        return String.join("\n", input);
    }

    /** The text the formatter must give: the output lines, or the input when it stays unchanged. */
    String expectedText() {
        return output.map(lines -> String.join("\n", lines)).orElseGet(this::inputText);
    }

    private static List<String> lines(JsonNode array) {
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
