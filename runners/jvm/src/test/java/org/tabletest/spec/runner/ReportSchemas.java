package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.nio.file.Path;
import java.util.List;

/**
 * The JSON Schemas of the report format, and what each says is wrong with a document.
 */
final class ReportSchemas {
    private static final JsonSchemaFactory FACTORY = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
    private static final JsonSchema SUITE = schema("report-suite.schema.json");
    private static final JsonSchema TABLE = schema("report-table.schema.json");

    private ReportSchemas() {
    }

    /** What the suite schema says is wrong with the document; empty when it is valid. */
    static List<String> suiteProblems(JsonNode document) {
        return problems(SUITE, document);
    }

    /** What the table schema says is wrong with the document; empty when it is valid. */
    static List<String> tableProblems(JsonNode document) {
        return problems(TABLE, document);
    }

    private static List<String> problems(JsonSchema schema, JsonNode document) {
        return schema.validate(document).stream().map(ValidationMessage::getMessage).sorted().toList();
    }

    private static JsonSchema schema(String fileName) {
        Path file = Path.of(System.getProperty("schema.root", "../../schema")).resolve(fileName);
        return FACTORY.getSchema(FixtureFiles.read(file));
    }
}
