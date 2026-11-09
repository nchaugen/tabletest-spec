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
