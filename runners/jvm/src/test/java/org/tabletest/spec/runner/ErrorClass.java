package org.tabletest.spec.runner;

import org.tabletest.parser.TableTestParseException;

import java.util.Arrays;
import java.util.List;

/**
 * The error classes of the fixture format, and how a JVM parse error maps to one.
 */
enum ErrorClass {
    NO_ROWS("no-rows", "Table has no rows"),
    BLANK_HEADER("blank-header", "Header cell in column"),
    MALFORMED("malformed", "Failed to parse", "Cannot collect null values", "Must have an even number"),
    DUPLICATE_KEY("duplicate-key", "Duplicate key");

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

    /** The class of a JVM parse error, read from the start of its message. */
    static ErrorClass of(TableTestParseException error) {
        return Arrays.stream(values())
            .filter(errorClass -> errorClass.messagePrefixes.stream().anyMatch(error.getMessage()::startsWith))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "No fixture error class for the parse error: " + error.getMessage(), error));
    }
}
