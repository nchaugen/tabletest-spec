package org.tabletest.spec.runner;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The rule anchors of SPEC.md: the names that a fixture case gives in its {@code rule} field.
 */
final class SpecRules {
    private static final Pattern ANCHOR = Pattern.compile("<a id=\"([^\"]+)\"></a>");

    private SpecRules() {
    }

    /** The rule anchors of the spec file that the build names. */
    static Set<String> ofSpec() {
        Path spec = Path.of(System.getProperty("spec.file", "../../SPEC.md"));
        try {
            return anchorsIn(Files.readString(spec));
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot read the spec " + spec.toAbsolutePath(), error);
        }
    }

    /** The rule anchors in a spec text, in name order. */
    static Set<String> anchorsIn(String specText) {
        Matcher anchors = ANCHOR.matcher(specText);
        return anchors.results()
            .map(anchor -> anchor.group(1))
            .collect(TreeSet::new, Set::add, Set::addAll);
    }
}
