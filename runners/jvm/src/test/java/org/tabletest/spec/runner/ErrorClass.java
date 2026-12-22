package org.tabletest.spec.runner;

import java.util.Arrays;
import java.util.List;

/**
 * The error classes of the fixture format, and how a JVM parse or run error maps to one.
 */
enum ErrorClass {
    NO_ROWS("no-rows", "Table has no rows"),
    BLANK_HEADER("blank-header", "Header cell in column"),
    MALFORMED("malformed", "Failed to parse", "Cannot collect null values", "Must have an even number"),
    DUPLICATE_KEY("duplicate-key", "Duplicate key"),
    MISPLACED_KNOWN_ISSUE("misplaced-known-issue", "`//"),
    COLUMN_COUNT("column-count", "There are fewer parameters"),
    ROW_WIDTH("row-width", "Data row"),
    EMPTY_VALUE_SET("empty-value-set", "Empty value set");

    private final String fixtureName;
    private final List<String> messagePrefixes;

    ErrorClass(String fixtureName, String... messagePrefixes) {
        this.fixtureName = fixtureName;
        this.messagePrefixes = List.of(messagePrefixes);
    }

    /** The name the fixture files use for this class. */
    String fixtureName() {
        return fixtureName;
    }

    /** The class of a JVM parse or run error, read from the start of its message. */
    static ErrorClass of(RuntimeException error) {
        return Arrays.stream(values())
            .filter(errorClass -> errorClass.messagePrefixes.stream().anyMatch(error.getMessage()::startsWith))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "No fixture error class for the error: " + error.getMessage(), error));
    }
}
