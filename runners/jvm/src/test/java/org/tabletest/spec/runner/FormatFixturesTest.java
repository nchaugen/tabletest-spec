package org.tabletest.spec.runner;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.tabletest.formatter.config.Config;
import org.tabletest.formatter.core.TableTestFormatter;

import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs every format fixture in the spec against the JVM formatter, as the formatter runs on
 * a `.table` file: no indentation. Each case also checks SPEC 4.1, that formatting changes
 * only whitespace.
 */
class FormatFixturesTest {

    private static final TableTestFormatter FORMATTER = new TableTestFormatter();

    @TestFactory
    Stream<DynamicContainer> formatFixtures() {
        return FixtureFiles.in("format").stream().map(FormatFixturesTest::container);
    }

    private static DynamicContainer container(Path file) {
        return DynamicContainer.dynamicContainer(
            file.getFileName().toString(),
            FormatFixture.parseAll(FixtureFiles.read(file)).stream().map(FormatFixturesTest::test)
        );
    }

    private static DynamicTest test(FormatFixture fixture) {
        return DynamicTest.dynamicTest(fixture.name(), () -> {
            String formatted = FORMATTER.format(fixture.inputText(), "", Config.NO_INDENT);
            MarkerSupport.check(fixture.input(), () -> assertAll(
                () -> assertEquals(fixture.expectedText(), formatted,
                    () -> "Rule '" + fixture.rule() + "', input " + fixture.input()),
                () -> assertEquals(withoutWhitespace(fixture.inputText()), withoutWhitespace(formatted),
                    "SPEC 4.1: formatting changed more than whitespace")
            ));
        });
    }

    /** The text with every character from U+0000 to U+0020 removed (SPEC "Terms"). */
    private static String withoutWhitespace(String text) {
        return text.codePoints()
            .filter(codePoint -> codePoint > 0x20)
            .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
            .toString();
    }
}
