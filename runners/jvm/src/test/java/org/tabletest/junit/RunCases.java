package org.tabletest.junit;

import org.junit.jupiter.params.provider.Arguments;
import org.tabletest.parser.KnownIssue;
import org.tabletest.parser.Table;
import org.tabletest.parser.TableParser;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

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
        return testCasesOf(testMethod, TableParser.parse(tableText))
            .map(testCase -> new RunCase(testCase.arguments(), testCase.knownIssue()))
            .toList();
    }

    /** The method of the runner is private: only its test cases tell which one has a known issue. */
    @SuppressWarnings("unchecked")
    private static Stream<TestCase> testCasesOf(Method testMethod, Table table) {
        try {
            Method testCasesOf =
                TableTestArgumentsProvider.class.getDeclaredMethod("testCasesOf", Method.class, Table.class);
            testCasesOf.setAccessible(true);
            return (Stream<TestCase>) testCasesOf.invoke(null, testMethod, table);
        } catch (InvocationTargetException error) {
            if (error.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            throw new IllegalStateException(error.getCause());
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("tabletest-junit gives its test cases in another way now", error);
        }
    }
}
