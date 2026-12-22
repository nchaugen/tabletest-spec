# TableTest format specification

This repository defines the TableTest table format independently of any
programming language, and the report format: the files that record a run of
the tables. It holds the specification text, the conformance fixtures that
every implementation must pass, and the JSON Schemas of the report files.

**Status:** draft 0.1.

## Layout

| Path | Content |
|---|---|
| `SPEC.md` | The specification: table structure, cell values, runner semantics, formatting and report files |
| `fixtures/parse/` | Parse fixtures: table text and the value tree it must parse to |
| `fixtures/run/` | Run fixtures: a table, the parameters, and the test cases it must give |
| `fixtures/format/` | Format fixtures: table text and its formatted form |
| `fixtures/slug/` | Slug fixtures: a name and the slug a report writer makes from it |
| `fixtures/report-write/` | Report-write fixtures: a table and its results, and the table document a writer must give |
| `fixtures/report-read/` | Report-read fixtures: the files of a run, and the pages a reader must find |
| `fixtures/README.md` | The fixture format |
| `schema/` | The JSON Schemas of the suite document and the table document |
| `runners/jvm/` | Runs the parse, run and format fixtures against the JVM implementation, and checks the report fixtures against the schemas |

## Implementations

- **JVM** — [tabletest](https://github.com/nchaugen/tabletest), the reference
  implementation.
- **Swift** — [tabletest-swift](https://github.com/nchaugen/tabletest-swift), for Swift
  Testing.

## Run the fixtures against the JVM parser

The runner uses the `tabletest-parser` and `tabletest-junit` versions in your local Maven
repository. Install them from the `tabletest` repo first (`mvn install`), then:

```sh
mvn -f runners/jvm/pom.xml test
```

Set `-Dtabletest.version=<version>` to test another parser version.

## License

Licensed under the [Apache License, Version 2.0](LICENSE), as the other TableTest products are.
