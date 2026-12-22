package org.tabletest.junit;

import org.junit.jupiter.params.provider.Arguments;
import org.tabletest.parser.KnownIssue;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

/**
 * Gives the fixture runner the test cases of a table with their known issues. It is in the package
 * of the JVM runner, because tabletest-junit does not publish the known issue of a case.
 */
public final class RunCases {

    private RunCases() {
    }

    /** One test case: its arguments, and the known issue that its row states. */
    public record RunCase(Arguments arguments, Optional<KnownIssue> knownIssue) {
    }

    /** The test cases of a table for a test method, in the order the runner makes them. */
    public static List<RunCase> of(Method testMethod, String tableText) {
        return TableTestArgumentsProvider.testCasesOf(testMethod, tableText)
            .map(testCase -> new RunCase(testCase.arguments(), testCase.knownIssue()))
            .toList();
    }
}
