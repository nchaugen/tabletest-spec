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
