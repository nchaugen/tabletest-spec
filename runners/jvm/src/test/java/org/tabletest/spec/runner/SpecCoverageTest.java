package org.tabletest.spec.runner;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks that the fixtures and the rule anchors of SPEC.md match: every fixture proves a rule
 * that exists, and every rule has at least one fixture.
 */
class SpecCoverageTest {

    @Test
    void shouldNameAnExistingRuleInEveryFixture() {
        Set<String> unknownRules = new TreeSet<>(fixtureRules());
        unknownRules.removeAll(SpecRules.ofSpec());

        assertEquals(Set.of(), unknownRules, "Fixture rules with no anchor in SPEC.md");
    }

    @Test
    void shouldProveEveryRuleWithAFixture() {
        Set<String> unprovenRules = new TreeSet<>(SpecRules.ofSpec());
        unprovenRules.removeAll(fixtureRules());

        assertEquals(Set.of(), unprovenRules, "SPEC.md rules with no fixture");
    }

    private static Set<String> fixtureRules() {
        Stream<String> parseRules = FixtureFiles.in("parse").stream()
            .flatMap(file -> ParseFixture.parseAll(FixtureFiles.read(file)).stream())
            .map(ParseFixture::rule);
        Stream<String> runRules = FixtureFiles.in("run").stream()
            .flatMap(file -> RunFixture.parseAll(FixtureFiles.read(file)).stream())
            .map(RunFixture::rule);
        Stream<String> formatRules = FixtureFiles.in("format").stream()
            .flatMap(file -> FormatFixture.parseAll(FixtureFiles.read(file)).stream())
            .map(FormatFixture::rule);
        Stream<String> slugRules = FixtureFiles.in("slug").stream()
            .flatMap(file -> SlugFixture.parseAll(FixtureFiles.read(file)).stream())
            .map(SlugFixture::rule);
        Stream<String> reportWriteRules = FixtureFiles.in("report-write").stream()
            .flatMap(file -> ReportWriteFixture.parseAll(FixtureFiles.read(file)).stream())
            .map(ReportWriteFixture::rule);
        Stream<String> reportReadRules = FixtureFiles.in("report-read").stream()
            .flatMap(file -> ReportReadFixture.parseAll(FixtureFiles.read(file)).stream())
            .map(ReportReadFixture::rule);
        return Stream.of(parseRules, runRules, formatRules, slugRules, reportWriteRules, reportReadRules)
            .flatMap(rules -> rules)
            .collect(Collectors.toSet());
    }
}
