package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

import static org.tabletest.spec.runner.FixtureCases.required;

/**
 * One slug fixture case: a name, and the slug a writer must make from it.
 */
record SlugFixture(String name, String rule, String input, String expect) {

    /** Reads every case of one fixture file, refusing a file that breaks the fixture format. */
    static List<SlugFixture> parseAll(JsonNode file) {
        return FixtureCases.readAll(file, SlugFixture::parse, SlugFixture::name);
    }

    /** Reads one case: `input` and `expect` are strings. */
    static SlugFixture parse(JsonNode node) {
        JsonNode input = required(node, "input");
        JsonNode expect = required(node, "expect");
        if (!input.isTextual() || !expect.isTextual()) {
            throw new IllegalArgumentException("A slug fixture has a string as input and as expect: " + node);
        }
        return new SlugFixture(
            required(node, "name").asText(),
            required(node, "rule").asText(),
            input.asText(),
            expect.asText()
        );
    }
}
