package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.StreamSupport;

import static org.tabletest.spec.runner.FixtureCases.required;
import static org.tabletest.spec.runner.FixtureCases.texts;

/**
 * One report-write fixture case: a table, the parameters and declared roles of its test
 * function, the outcome of each test case, and the table document a writer must give.
 */
record ReportWriteFixture(
    String name,
    String rule,
    List<String> input,
    List<String> parameters,
    Optional<List<List<String>>> roles,
    Optional<List<Result>> results,
    JsonNode expect
) {

    /**
     * The outcome of one test case: the name the runner gives it, and how it ended. The failure has
     * the texts of the two values that the assertion compared, where it states them.
     */
    record Result(String name, String outcome, Optional<String> message, Optional<Compared> failure) {
        private static final Set<String> OUTCOMES = Set.of("passed", "failed", "known-issue", "skipped");

        static Result parse(JsonNode node) {
            String outcome = required(node, "outcome").asText();
            if (!OUTCOMES.contains(outcome)) {
                throw new IllegalArgumentException("Unknown outcome '" + outcome + "': " + node);
            }
            return new Result(
                required(node, "name").asText(),
                outcome,
                Optional.ofNullable(node.get("message")).map(JsonNode::asText),
                node.has("expected") || node.has("actual") ? Optional.of(Compared.parse(node)) : Optional.empty()
            );
        }
    }

    /** The two values that a failed assertion compared, each a text or JSON null. */
    record Compared(JsonNode expected, JsonNode actual) {
        static Compared parse(JsonNode node) {
            if (!node.has("expected") || !node.has("actual")) {
                throw new IllegalArgumentException("A result has both 'expected' and 'actual', or neither: " + node);
            }
            return new Compared(node.get("expected"), node.get("actual"));
        }
    }

    /** Reads every case of one fixture file, refusing a file that breaks the fixture format. */
    static List<ReportWriteFixture> parseAll(JsonNode file) {
        return FixtureCases.readAll(file, ReportWriteFixture::parse, ReportWriteFixture::name);
    }

    /** Reads one case: `roles` has one list for each parameter, and `results` one entry for each test case. */
    static ReportWriteFixture parse(JsonNode node) {
        List<String> parameters = texts(required(node, "parameters"));
        Optional<List<List<String>>> roles = Optional.ofNullable(node.get("roles"))
            .map(lists -> StreamSupport.stream(lists.spliterator(), false).map(FixtureCases::texts).toList());
        if (roles.isPresent() && roles.get().size() != parameters.size()) {
            throw new IllegalArgumentException("'roles' has one list for each parameter: " + node);
        }
        return new ReportWriteFixture(
            required(node, "name").asText(),
            required(node, "rule").asText(),
            texts(required(node, "input")),
            parameters,
            roles,
            Optional.ofNullable(node.get("results"))
                .map(results -> StreamSupport.stream(results.spliterator(), false).map(Result::parse).toList()),
            required(node, "expect")
        );
    }

    /** The table text: the input lines joined with a line feed. */
    String inputText() {
        return String.join("\n", input);
    }
}
