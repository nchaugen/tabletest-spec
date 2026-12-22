package org.tabletest.spec.runner;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.function.Executable;

import java.util.List;

/**
 * Knows that the JVM implementation does not read known-issue markers yet (SPEC 1.9), so a
 * fixture with a marker that gives another result is skipped, not failed. Delete this class
 * when tabletest reads markers.
 */
final class MarkerSupport {

    private MarkerSupport() {
    }

    /** Checks a fixture, and skips it when it has a marker and the check fails. */
    static void check(List<String> input, Executable assertion) throws Throwable {
        try {
            assertion.execute();
        } catch (AssertionError mismatch) {
            Assumptions.assumeFalse(hasMarker(input), "The JVM does not read known-issue markers yet");
            throw mismatch;
        }
    }

    private static boolean hasMarker(List<String> input) {
        return input.stream().anyMatch(line -> line.contains("@known-issue"));
    }
}
