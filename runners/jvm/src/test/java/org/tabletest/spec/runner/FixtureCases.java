package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.function.Function;
import java.util.stream.StreamSupport;

/**
 * Reads the cases of a fixture file, and refuses a file that breaks the fixture format.
 */
final class FixtureCases {

    private FixtureCases() {
    }

    /** Every case of one fixture file: a JSON array of cases with a different name each. */
    static <T> List<T> readAll(JsonNode file, Function<JsonNode, T> parse, Function<T, String> name) {
        if (!file.isArray()) {
            throw new IllegalArgumentException("A fixture file must hold a JSON array of cases");
        }
        List<T> cases = StreamSupport.stream(file.spliterator(), false).map(parse).toList();
        long distinctNames = cases.stream().map(name).distinct().count();
        if (distinctNames != cases.size()) {
            throw new IllegalArgumentException("Two cases in one fixture file have the same name");
        }
        return cases;
    }

    /** The value of a field that every case must have. */
    static JsonNode required(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            throw new IllegalArgumentException("A fixture case has no '" + field + "': " + node);
        }
        return value;
    }

    /** The texts of a JSON array of strings. */
    static List<String> texts(JsonNode array) {
        return StreamSupport.stream(array.spliterator(), false).map(JsonNode::asText).toList();
    }
}
