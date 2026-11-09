# TableTest format specification

This repository defines the TableTest table format independently of any
programming language. It holds the specification text and the conformance
fixtures that every implementation must pass.

**Status:** draft 0.1.

## Layout

| Path | Content |
|---|---|
| `SPEC.md` | The specification: table structure, cell values, runner semantics and formatting |
| `fixtures/parse/` | Parse fixtures: table text and the value tree it must parse to |
| `fixtures/run/` | Run fixtures: a table, the parameters, and the test cases it must give |
| `fixtures/format/` | Format fixtures: table text and its formatted form |
| `fixtures/README.md` | The fixture format |
| `runners/jvm/` | Runs the fixtures against the JVM implementation |

## Implementations

- **JVM** — [tabletest](https://github.com/nchaugen/tabletest), the reference
  implementation.
- **Swift** — [tabletest-swift](https://github.com/nchaugen/tabletest-swift), for Swift
  Testing.

## Run the fixtures against the JVM parser

The runner uses the `tabletest-parser` version in your local Maven repository.
Install it from the `tabletest` repo first (`mvn install -pl tabletest-parser`),
then:

```sh
mvn -f runners/jvm/pom.xml test
```

Set `-Dtabletest.version=<version>` to test another parser version.

## License

Licensed under the [Apache License, Version 2.0](LICENSE), as the other TableTest products are.
