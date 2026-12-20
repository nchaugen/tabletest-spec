package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.Arrays;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.tabletest.spec.runner.FixtureCases.required;

/**
 * One report-read fixture case: the files of a run, and the pages or the error a reader must
 * give for them.
 */
record ReportReadFixture(String name, String rule, List<ReportFile> input, JsonNode expect) {

    /** What a fixture says a file is: a suite file, a table file, or a file that is neither. */
    enum FileKind {
        SUITE("suite"),
        TABLE("table"),
        OTHER("document");

        private final String field;

        FileKind(String field) {
            this.field = field;
        }

        String field() {
            return field;
        }
    }

    /** One file of a run: its path below the folder of the run, and its document. */
    record ReportFile(String path, FileKind kind, JsonNode document) {

        /** Reads one file: its document is under the key that names its kind. */
        static ReportFile parse(JsonNode node) {
            List<FileKind> kinds = Arrays.stream(FileKind.values())
                .filter(kind -> node.has(kind.field()))
                .toList();
            if (kinds.size() != 1) {
                throw new IllegalArgumentException(
                    "A file has one of 'suite', 'table' and 'document': " + node);
            }
            FileKind kind = kinds.getFirst();
            return new ReportFile(required(node, "path").asText(), kind, node.get(kind.field()));
        }
    }

    /** Reads every case of one fixture file, refusing a file that breaks the fixture format. */
    static List<ReportReadFixture> parseAll(JsonNode file) {
        return FixtureCases.readAll(file, ReportReadFixture::parse, ReportReadFixture::name);
    }

    /** Reads one case: `expect` is `{"pages": [...]}` or `{"error": "<class>"}`. */
    static ReportReadFixture parse(JsonNode node) {
        JsonNode expect = required(node, "expect");
        if (expect.has("pages") == expect.has("error")) {
            throw new IllegalArgumentException("A report-read fixture expects pages or an error: " + node);
        }
        return new ReportReadFixture(
            required(node, "name").asText(),
            required(node, "rule").asText(),
            StreamSupport.stream(required(node, "input").spliterator(), false).map(ReportFile::parse).toList(),
            expect
        );
    }

    /** True when a reader must refuse the run, so its files need not be valid documents. */
    boolean expectsError() {
        return expect.has("error");
    }
}
