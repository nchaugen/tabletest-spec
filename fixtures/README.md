# Fixture format

A fixture is one input and the result an implementation must give for it.
Fixtures are JSON, not TableTest tables: a table cell cannot hold every value
the grammar must be tested with (see `SPEC.md`, "Values a cell cannot hold").

## Parse fixtures

`fixtures/parse/` has one file for each section of `SPEC.md`. Each file is a JSON
array of cases. A case has these fields:

| Field | Required | Content |
|---|---|---|
| `name` | yes | What the case shows, unique in its file |
| `rule` | yes | The `SPEC.md` anchor of the rule the case proves |
| `input` | yes | The lines of the table text, as an array of strings. Join them with `\n` to get the input |
| `expect` | yes | The parse result (a table) or an error, see below |
| `source` | no | Where the case came from, for example a JVM test method |

```json
{
  "name": "Two data rows",
  "rule": "header-and-data-rows",
  "source": "TableStructureTest#shouldParseHeaderRowFollowedByDataRows",
  "input": ["a | b", "1 | 2", "3 | 4"],
  "expect": { "headers": ["a", "b"], "rows": [["1", "2"], ["3", "4"]] }
}
```

### A table result

`{"headers": [ … ], "rows": [[ … ], …]}`. `headers` holds the value of each
header cell. `rows` holds one array for each data row, with the value of each
cell. Every value is a value tree.

`knownIssues` holds one entry for each data row with a known-issue marker, in row order. It
is absent when the table has no marker. An entry has the number of the data row, from 1, and
the reason, or `null` when the marker has none:
`"knownIssues": [{"row": 2, "reason": "a five rounds down"}]`.

A parse fixture states the result with the quotes removed: `'abc'` and `abc` both
parse to `"abc"`. Quote preservation is a matter for the formatter fixtures.

### A value tree

| Value | JSON |
|---|---|
| A string | A JSON string: `"abc"` |
| Null (a blank cell) | `null` |
| A list | `{"list": [ … ]}` |
| A set | `{"set": [ … ]}`, in the order of first occurrence, with no duplicates |
| A map | `{"map": [[key, value], …]}`, in the order written. A key is a string |

A map is an array of pairs, not a JSON object, because JSON parsers do not all
keep the order of object members.

### An error result

`{"error": "<class>"}`. The class is one of these:

| Class | When |
|---|---|
| `no-rows` | The input has no row: it is empty, blank, or only comments |
| `blank-header` | A header cell is blank |
| `malformed` | A row does not parse, for example an unclosed list |
| `duplicate-key` | A map has the same key twice |
| `misplaced-known-issue` | The line after a known-issue marker is not a data row |

An implementation chooses its own error message. The fixtures check only the
class.

## Run fixtures

`fixtures/run/` holds the fixtures of `SPEC.md` chapter 3: what a test runner does with a
parsed table. A run fixture gives a table and the parameters of a test function. It
states the test cases that the runner makes, or the error it gives. A case has the
fields of a parse fixture, and one more:

| Field | Required | Content |
|---|---|---|
| `parameters` | yes | The kind of each parameter of the test function, in order: `value` or `set` |

A `value` parameter does not take a set, so a set cell in its column expands. A `set`
parameter takes a set, so it receives the set cell whole. A fixture writes every cell
of a `value` column as a string, a blank, or a set of strings, because the JVM runner
gives a `value` parameter the type `String`.

```json
{
  "name": "Two value sets",
  "rule": "value-sets",
  "input": ["Scenario | x | y", "Sums | {1, 2} | {3, 4}"],
  "parameters": ["value", "value"],
  "expect": { "cases": [
    { "name": "Sums (x = 1, y = 3)", "arguments": ["1", "3"] },
    { "name": "Sums (x = 1, y = 4)", "arguments": ["1", "4"] },
    { "name": "Sums (x = 2, y = 3)", "arguments": ["2", "3"] },
    { "name": "Sums (x = 2, y = 4)", "arguments": ["2", "4"] }
  ] }
}
```

### A cases result

`{"cases": [ … ]}` holds one entry for each test case, in the order the runner makes
them. An entry has these fields:

| Field | Content |
|---|---|
| `name` | The display name of the case, or `null` where `SPEC.md` leaves the name to the runner |
| `arguments` | The value tree of each argument, in parameter order |
| `knownIssue` | `{"reason": …}` when the row of the case has a known-issue marker, with `null` for a marker with no reason. Absent when the row has no marker |

A run fixture does not state what the runner makes of a marked case that fails or passes
(`SPEC.md` 3.9). Each implementation tests that itself.

### Run error classes

A run fixture can also expect a parse error class, or one of these:

| Class | When |
|---|---|
| `column-count` | The table has two or more columns more than the function has parameters |
| `row-width` | A data row has another number of cells than the header row |
| `empty-value-set` | A value set in the column of a `value` parameter has no elements |

## Format fixtures

`fixtures/format/` holds the fixtures of `SPEC.md` chapter 4: what a formatter does with
table text. A format fixture has the fields of a parse fixture, with another `expect`:

```json
{
  "name": "Pads each column to its widest cell",
  "rule": "column-width",
  "source": "TableTestFormatterTest#shouldFormatTableWithColumnAlignment",
  "input": ["name|age", "Alice|30", "Bob|25", ""],
  "expect": { "output": ["name  | age", "Alice | 30", "Bob   | 25", ""] }
}
```

`input` and `output` are lines. Join them with `\n` to get the text, so a final `""` is a
final line feed. A line that ends with a carriage return holds it as `\r`.

| `expect` | Meaning |
|---|---|
| `{"output": [ … ]}` | The formatter gives these lines |
| `"unchanged"` | The formatter gives the input back, byte for byte (`SPEC.md` 4.2) |

A runner also checks `SPEC.md` 4.1 on every format fixture: the input and the output are
equal when every whitespace character is removed from both.

## Slug fixtures

`fixtures/slug/` holds the fixtures of `SPEC.md` 5.11: the slug that a report writer makes
from a name. A slug fixture has the fields of a parse fixture, but `input` is the name as
one string, and `expect` is the slug as one string.

```json
{ "name": "Camel case", "rule": "slugs", "input": "knowsALeapYear", "expect": "knows-a-leap-year" }
```

## A report document

The report fixtures state a document of `SPEC.md` chapter 5 as JSON, not as YAML, so that the
YAML style of a writer does not matter. The JSON has the keys of the document. The `value`
of a cell is a value tree (see "A value tree" above), because JSON has no set and does not
keep the order of a map.

```json
{
  "headers": [{"value": "Years", "roles": []}, {"value": "Leap?", "roles": ["expectation"]}],
  "rows": [[{"value": {"set": ["2004", "2008"]}, "roles": ["value-set", "passed"]},
            {"value": "true", "roles": ["expectation", "passed"]}]],
  "rowResults": [
    {"rowIndex": 1, "passed": true, "status": "passed", "displayName": "2004, true"},
    {"rowIndex": 2, "passed": true, "status": "passed", "displayName": "2008, true"}
  ]
}
```

`schema/report-suite.schema.json` and `schema/report-table.schema.json` state the shape of
this JSON. A writer checks its own files with them after it reads each file into this form.

To compare two documents, apply the rules of `SPEC.md` first:

- an absent `roles` equals `[]`, and an absent `rowResults` equals `[]`;
- the order of the roles of a cell carries no meaning;
- an absent `status` equals `passed` or `failed`, as `passed` says.

## Report-write fixtures

`fixtures/report-write/` holds the fixtures for a writer: a table and the outcome of its
test cases, and the table document that the writer must give. A case has the fields of a
run fixture, and these:

| Field | Required | Content |
|---|---|---|
| `roles` | no | The roles that the test declares for each parameter, in parameter order: one array for each parameter. Absent when the test declares none |
| `results` | no | The outcome of each test case, in the order the runner makes the cases. Absent when the table did not run |
| `expect` | yes | The table document: `headers`, `rows` and `rowResults` |

An entry of `results` has these fields:

| Field | Required | Content |
|---|---|---|
| `name` | yes | The name that the test runner shows for the case. The writer takes it as given; the fixture does not test how a runner names a case |
| `outcome` | yes | `passed`, `failed`, `known-issue` or `skipped` |
| `message` | no | The message of the failure, the reason of the known issue, or the reason of the skip |
| `expected`, `actual` | no | The two values that the failed assertion compared, each a text or null. A result has both or neither |
| `expectedColumn`, `actualValue` | no | The position of the column that the failure is about, from 1, and the value that the code gave in its place, as a value tree. A result has both or neither, and only with `expected` and `actual`. The writer takes them as given; the fixture does not test how a writer finds the column |

```json
{
  "name": "A header that ends with a question mark is an expectation column",
  "rule": "column-roles",
  "input": ["Year | Leap?", "2004 | true"],
  "parameters": ["value", "value"],
  "results": [{"name": "2004, true", "outcome": "passed"}],
  "expect": {
    "headers": [{"value": "Year", "roles": []}, {"value": "Leap?", "roles": ["expectation"]}],
    "rows": [[{"value": "2004", "roles": ["passed"]}, {"value": "true", "roles": ["expectation", "passed"]}]],
    "rowResults": [{"rowIndex": 1, "passed": true, "status": "passed", "displayName": "2004, true"}]
  }
}
```

`expect` holds only the keys that come from the table and its results. The fixture does not
state `methodName`, `slug`, `title` or `description`: they come from the test function, and a
writer gives them in its own way. `expect` always writes `roles`, `rowResults` and `status`
in full.

## Report-read fixtures

`fixtures/report-read/` holds the fixtures for a reader: the files of a run, and what the
reader must find in them. A case has the fields of a parse fixture, with these differences:

| Field | Content |
|---|---|
| `input` | The files of the run: an array of files |
| `expect` | The pages, or an error |

A file has a `path`, relative to the folder that the reader is given, and its document
under one of these keys:

| Key | The file is |
|---|---|
| `suite` | A suite file. The document is valid by `schema/report-suite.schema.json` |
| `table` | A table file. The document is valid by `schema/report-table.schema.json` |
| `document` | A file that is neither, which a reader must ignore |

When the fixture expects an error, the documents of its files need not be valid.

```json
{
  "name": "A table file is found through its suite file",
  "rule": "report-files",
  "input": [
    {"path": "year-test/TABLETEST-year-test.yaml", "suite": {
      "className": "org.example.YearTest", "slug": "year-test", "title": "Years",
      "tableTests": [{"path": "TABLETEST-knows-a-leap-year.yaml", "methodName": "knowsALeapYear", "slug": "knows-a-leap-year"}]}},
    {"path": "year-test/TABLETEST-knows-a-leap-year.yaml", "table": {
      "methodName": "knowsALeapYear", "slug": "knows-a-leap-year", "title": "Knows a leap year",
      "headers": [{"value": "Year", "roles": []}], "rows": [[{"value": "2004", "roles": []}]],
      "rowResults": [{"rowIndex": 1, "passed": true, "status": "passed", "displayName": "Case 1"}]}}
  ],
  "expect": {"pages": [
    {"kind": "suite", "id": "org.example.YearTest", "title": "Years", "status": "passed"},
    {"kind": "table", "id": "org.example.YearTest#knowsALeapYear", "title": "Knows a leap year", "status": "passed"}
  ]}
}
```

### A pages result

`{"pages": [ … ]}` holds one entry for each suite and each table that the reader finds. The
order of the entries carries no meaning. A reader can make more pages, such as a page for
each folder; the fixtures do not state them. An entry has these fields:

| Field | Content |
|---|---|
| `kind` | `suite` or `table` |
| `id` | The identity: `className` for a suite, `className#methodName` for a table, or `null` for a table with no `methodName` |
| `title` | The title, or `null` where the document has none and the title is the reader's choice |
| `status` | `passed`, `failed`, `known-issue`, `skipped` or `none` (`SPEC.md` 5.8) |
| `variant` | The `variant` of the table. Absent when the entry has none |

### Report error classes

| Class | When |
|---|---|
| `unsupported-version` | A document has a `formatVersion` that the reader does not support |
