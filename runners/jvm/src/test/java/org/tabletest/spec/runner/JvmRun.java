package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.params.provider.Arguments;
import org.tabletest.junit.RunCases;
import org.tabletest.junit.RunCases.RunCase;
import org.tabletest.junit.TableTestException;
import org.tabletest.parser.TableTestParseException;

import java.util.Arrays;
import java.util.List;

/**
 * Runs table text through the JVM runner for a test function with the given parameter kinds,
 * and gives the test cases or the error in the fixture format.
 */
final class JvmRun {
    private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

    private JvmRun() {
    }

    /** The cases result, or the error result, for the table text and the parameter kinds. */
    static JsonNode resultOf(String tableText, List<String> parameterKinds) {
        try {
            List<RunCase> cases = RunCases.of(Shapes.method(parameterKinds), tableText);
            ObjectNode result = JSON.objectNode();
            result.set("cases", cases.stream()
                .map(JvmRun::caseOf)
                .collect(JSON::arrayNode, ArrayNode::add, ArrayNode::addAll));
            return result;
        } catch (TableTestParseException | TableTestException error) {
            ObjectNode result = JSON.objectNode();
            result.put("error", ErrorClass.of(error).fixtureName());
            return result;
        }
    }

    private static JsonNode caseOf(RunCase runCase) {
        Arguments arguments = runCase.arguments();
        ObjectNode testCase = JSON.objectNode();
        if (arguments instanceof Arguments.ArgumentSet argumentSet) {
            testCase.put("name", argumentSet.getName());
        } else {
            testCase.putNull("name");
        }
        testCase.set("arguments", ValueTree.ofAll(Arrays.asList(arguments.get())));
        runCase.knownIssue().ifPresent(knownIssue ->
            testCase.putObject("knownIssue").put("reason", knownIssue.reason().orElse(null)));
        return testCase;
    }
}
