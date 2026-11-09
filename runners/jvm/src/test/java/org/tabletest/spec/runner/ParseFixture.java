package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * One parse fixture case: the table text and the result the parser must give for it.
 */
record ParseFixture(String name, String rule, List<String> input, JsonNode expect, Optional<String> source) {

    /** Reads every case of one fixture file, refusing a file that breaks the fixture format. */
    static List<ParseFixture> parseAll(JsonNode file) {
        if (!file.isArray()) {
            throw new IllegalArgumentException("A fixture file must hold a JSON array of cases");
        }
        List<ParseFixture> cases = StreamSupport.stream(file.spliterator(), false)
            .map(ParseFixture::parse)
            .toList();
        long distinctNames = cases.stream().map(ParseFixture::name).distinct().count();
        if (distinctNames != cases.size()) {
            throw new IllegalArgumentException("Two cases in one fixture file have the same name");
        }
        return cases;
    }

    /** Reads one case. */
    static ParseFixture parse(JsonNode node) {
        return new ParseFixture(
            required(node, "name").asText(),
            required(node, "rule").asText(),
            StreamSupport.stream(required(node, "input").spliterator(), false)
                .map(JsonNode::asText)
                .toList(),
            required(node, "expect"),
            Optional.ofNullable(node.get("source")).map(JsonNode::asText)
        );
    }

    /** The table text: the input lines joined with a line feed. */
    String inputText() {
        return String.join("\n", input);
    }

    private static JsonNode required(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            throw new IllegalArgumentException("A fixture case has no '" + field + "': " + node);
        }
        return value;
    }
}
