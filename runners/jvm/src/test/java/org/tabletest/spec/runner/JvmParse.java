package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.tabletest.parser.Row;
import org.tabletest.parser.Table;
import org.tabletest.parser.TableParser;
import org.tabletest.parser.TableTestParseException;

import java.util.stream.IntStream;

/**
 * Parses table text with the JVM parser and gives the result in the fixture format.
 */
final class JvmParse {
    private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

    private JvmParse() {
    }

    /** The table result, or the error result, for the table text. */
    static JsonNode resultOf(String tableText) {
        try {
            return tableResult(TableParser.parse(tableText));
        } catch (TableTestParseException error) {
            ObjectNode result = JSON.objectNode();
            result.put("error", ErrorClass.of(error).fixtureName());
            return result;
        }
    }

    private static JsonNode tableResult(Table table) {
        table.headers(); // the JVM refuses a blank header here, not in parse
        ObjectNode result = JSON.objectNode();
        result.set("headers", ValueTree.ofAll(table.header().values()));
        result.set("rows", table.rows().stream()
            .map(Row::values)
            .map(ValueTree::ofAll)
            .collect(JSON::arrayNode, (rows, row) -> rows.add(row), (left, right) -> left.addAll(right)));
        ArrayNode knownIssues = knownIssuesOf(table);
        if (!knownIssues.isEmpty()) {
            result.set("knownIssues", knownIssues);
        }
        return result;
    }

    private static ArrayNode knownIssuesOf(Table table) {
        return IntStream.range(0, table.rowCount())
            .boxed()
            .flatMap(index -> table.row(index).knownIssue().stream()
                .map(knownIssue -> JSON.objectNode()
                    .put("row", index + 1)
                    .put("reason", knownIssue.reason().orElse(null))))
            .collect(JSON::arrayNode, ArrayNode::add, ArrayNode::addAll);
    }
}
