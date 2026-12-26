# The TableTest format

**Version:** 0.2.0

TableTest is a format for tables of test data in plain text. A test framework reads
a table and runs one test for each data row. This document defines the format
independently of any programming language, so that every implementation reads a
table the same way. It also defines the files that record a run of the tables, so
that one report tool serves every implementation.

The fixtures in `fixtures/` are part of this specification. Each rule below has an
anchor, and each fixture names the anchor of the rule it proves. When the text and
a fixture disagree, the disagreement is a bug in the specification.

## Contents

1. [Table structure](#1-table-structure)
2. [Cell values](#2-cell-values)
3. [Runner semantics](#3-runner-semantics)
4. [Formatting](#4-formatting)
5. [Report files](#5-report-files)

## Terms

- **Whitespace** is every character from U+0000 to U+0020: space, tab, line feed,
  carriage return, form feed, and the other control characters. No-break space
  (U+00A0) and the other Unicode space characters are not whitespace.
- **Null** is the absence of a value. A blank cell holds null.
- An implementation **refuses** an input when it gives an error and no table. The
  error classes are in [`fixtures/README.md`](fixtures/README.md).

## 1. Table structure

<a id="lines"></a>
### 1.1 Lines

The input divides into lines at each line feed. Each line is a blank line, a
comment line, or a row.

A carriage return does not end a line. Before a line feed it is whitespace, so
input with CRLF line endings gives the same table as input with LF line endings.

<a id="blank-and-comment-lines"></a>
### 1.2 Blank lines and comment lines

A line that holds only whitespace, or nothing, is a blank line. A line whose first
characters after any whitespace are `//` is a comment line. Blank lines and comment
lines are not rows, and they can occur anywhere in the input. A comment line has no
meaning, unless it marks a known issue ([1.9](#known-issue-markers)).

`//` starts a comment only at the start of a line. Anywhere else, `//` is text in a
cell. A quoted `'//'` at the start of a line is a value, not a comment.

<a id="header-and-data-rows"></a>
### 1.3 Header row and data rows

The first row is the header row. Every row after it is a data row. A table can have
no data rows.

<a id="no-rows"></a>
### 1.4 Input with no rows

An implementation refuses an input that has no row (`no-rows`). The input is then
empty, or it holds only blank lines and comment lines.

<a id="header-cells"></a>
### 1.5 Header cells

Each header cell names a column. A header cell holds a value like any other cell
(chapter 2), so quotes around a header are removed. An implementation refuses a
table that has a blank header cell (`blank-header`).

<a id="cells"></a>
### 1.6 Cells

A row divides into cells at each `|` that is not inside quotes. A `|` inside a
list, a set, or a map is not protected: it divides the row, and the row then does
not parse (see [1.7](#malformed-rows)). To put `|` in a value, quote the value.

Whitespace around a `|` is not part of a cell. A cell that holds only whitespace,
or nothing, is blank and holds null. A row that starts with `|` has a blank first
cell. A row that ends with `|` has a blank last cell. Two `|` with only whitespace
between them make a blank cell.

<a id="malformed-rows"></a>
### 1.7 Rows that do not parse

An implementation refuses a table that has a row that does not parse (`malformed`).
The error names the row as written, so that the reader can find it in a table of
many rows.

<a id="cell-count"></a>
### 1.8 Cell count

The parse does not compare the number of cells in a data row with the number of
header cells. A runner decides what a difference means (chapter 3).

<a id="known-issue-markers"></a>
### 1.9 Known-issue markers

A comment line is a **known-issue marker** when its text after `//` and any whitespace is
`@known-issue`, followed by `:`, by whitespace, or by the end of the line. Any other comment
line, such as `// @known-issues` or `// see @known-issue`, is an ordinary comment.

The rest of the line is the **reason**, without a `:` directly after the word, and without
the whitespace at its start and end. The reason is optional, and so is the `:`.

A marker marks the data row on the next line. The parse gives the marker and its reason
with the row, and a runner decides what it means ([3.9](#known-issues)):

```
Scenario         | Value | Rounded?
Below the middle | 12    | 10
// @known-issue: a five rounds down
In the middle    | 15    | 20
```

An implementation refuses a marker when the next line is not a data row
(`misplaced-known-issue`): it is the header row, a blank line, or a comment line, or there
is no next line.

## 2. Cell values

A cell holds one value. A value is one of these:

- a **string**;
- **null**;
- a **list**: an ordered sequence of values;
- a **set**: an ordered sequence of values with no duplicates;
- a **map**: an ordered sequence of key and value pairs, with string keys and no
  duplicate keys.

The values in a list, a set, or a map are its **elements**. An element can be a
list, a set, or a map, to any depth. The parse gives every element in the order of
the source.

The parse does not convert text to numbers, dates, or any other type. `1`, `3.14`,
and `true` are strings. A runner converts a string when it knows the type it needs
(chapter 3).

<a id="unquoted-values"></a>
### 2.1 Unquoted strings

A cell that is not quoted, not blank, and not a list, a set, or a map holds a
string. The string is the text of the cell without the whitespace at its start and
its end. Whitespace inside the text stays. Quote characters that are not at the
start of the cell are ordinary text: `a'b"c` is the string `a'b"c`.

To keep whitespace at the start or the end of a string, quote the string. This
applies also to a control character, such as a vertical tab (U+000B).

<a id="quoted-values"></a>
### 2.2 Quoted strings

A cell that starts with `'` or `"`, and has the same quote character again later,
holds a quoted string. The string is the text between the two quotes, with all of
its whitespace. Only whitespace can follow the closing quote in the cell. A quoted
string can hold `|`, `[`, `{`, and the other quote character.

There is no escape character. A quoted string cannot hold its own quote character.
To put `'` in a value, quote the value with `"`, and the other way round.

<a id="blank-and-empty-values"></a>
### 2.3 Blank and empty values

A blank cell holds null. `''` and `""` hold the empty string. Null and the empty
string are different values.

<a id="unmatched-quotes"></a>
### 2.4 Unmatched quotes

A cell that starts with a quote that has no closing quote is an unquoted string,
and the quote is part of it: `'abc` is the string `'abc`. A cell that has a
complete quoted string followed by more text is refused (`malformed`): `'''` is
the empty string `''` followed by `'`.

<a id="lists"></a>
### 2.5 Lists

`[` and `]` around elements separated by `,` make a list. `[]` is the empty list.
Whitespace around an element is not part of it. A list cannot have a blank element:
`[a,]` and `[a, , b]` are refused (`malformed`).

<a id="sets"></a>
### 2.6 Sets

`{` and `}` around elements separated by `,` make a set. `{}` is the empty set. A
set keeps the first occurrence of each element and drops the later duplicates. Two
elements are duplicates when they are equal values, whatever their quoting:
`{a, "a"}` is a set of one element. The order of a set is the order of first
occurrence.

Two values are equal when they are of the same kind and these conditions are true:

- two strings have the same sequence of Unicode code points;
- two lists have equal elements in the same order;
- two sets have equal elements, in any order;
- two maps have the same keys, each with an equal value, in any order.

A string is never equal to a list, a set, or a map: `{"[a]", [a]}` is a set of two
elements. The parse does not normalise Unicode: `é` (U+00E9) and `e` followed by
U+0301 are two different strings, as elements and as map keys.

<a id="maps"></a>
### 2.7 Maps

`[` and `]` around pairs separated by `,` make a map. A pair is a key, `:`, and a
value. `[:]` is the empty map. A value in a map can be any value except null.

<a id="elements"></a>
### 2.8 Elements

An element is a string, a list, a set, or a map. An element cannot be null.
Whitespace around an element is not part of it. The first character of an element
decides its form:

- `[` or `{` starts a list, a set, or a map.
- `'` or `"` starts a quoted string. The string must have a closing quote, and only
  whitespace can follow it. An element with an unmatched quote at its start is
  refused (`malformed`), although a cell with one is a string
  ([2.4](#unmatched-quotes)).
- Any other character starts an unquoted string. An unquoted element cannot start
  with `,`, `:`, `|`, `]`, or `}`.

An unquoted element ends before the first `,`, `:`, `|`, `]`, or `}`. Inside it, `[`,
`{`, `'`, and `"` are ordinary text: `[a{b]` is a list that holds the string `a{b`.
After an element, the next character that is not whitespace must be `,` or the end of
the list, set, or map. Otherwise the cell is refused (`malformed`).

<a id="map-keys"></a>
### 2.9 Map keys

A key is a string, quoted or unquoted. A quoted key can be the empty string and can
hold `,`, `:`, and whitespace.

An unquoted key cannot start with `,`, `:`, `|`, `[`, `]`, `{`, `}`, `'`, or `"`. It
ends before the first `,`, `:`, `|`, `[`, or `]`. Inside it, `{`, `}`, `'`, and `"`
are ordinary text. A key is different from an element in two characters: a key can
hold `}`, and it cannot hold `[`.

<a id="duplicate-keys"></a>
### 2.10 Duplicate keys

A map cannot have the same key twice. A quoted and an unquoted spelling of the
same key are the same key. An implementation refuses a map with a duplicate key
(`duplicate-key`), whatever the values of the two pairs are.

<a id="brackets-and-braces"></a>
### 2.11 Values that start with a bracket or a brace

A cell that starts with `[` or `{` must hold a complete list, set, or map, with
nothing after it but whitespace. Otherwise the cell is refused (`malformed`). A
value that holds `[`, `]`, `{`, or `}` anywhere else is a string: `a[]`, `]`, and
`}` are strings. To make a string that starts with `[` or `{`, quote it.

<a id="unwritable-values"></a>
### 2.12 Values a cell cannot hold

A string must be quoted when one of these conditions is true:

- it holds `|`;
- it starts with `[` or `{`;
- it has whitespace at its start or its end;
- it is the empty string;
- it starts with `'` or `"`, and holds the same quote character again later;
- it starts with `//`, and it is the first cell of a row;
- it is an element or a map key, and it starts with `'` or `"`;
- it is an element, and it holds `,`, `:`, `]`, or `}`;
- it is a map key, and it starts with `{` or `}`, or holds `,`, `:`, `[`, or `]`.

A string that must be quoted and holds both `'` and `"` cannot be written in a cell,
because there is no escape character ([2.2](#quoted-values)). This is a defined
limit of the format. The fixtures test such values directly, because a fixture is
JSON and not a cell.

## 3. Runner semantics

A test runner reads a parsed table and calls a test function once for each test case.
This chapter states what every runner does with the table. The fixtures for it are in
[`fixtures/run/`](fixtures/README.md#run-fixtures). How a string converts to the type of
a parameter is the runner's choice (chapter 2).

<a id="columns-and-parameters"></a>
### 3.1 Columns and parameters

The columns map to the parameters of the test function in order. When the table has as
many columns as the function has parameters, every column maps to a parameter. When the
table has one more column, the first column is the **scenario column**: it names the row
and maps to no parameter.

A runner refuses a table that has two or more columns more than parameters
(`column-count`). A runner that supplies some parameters itself, such as JUnit with its
parameter resolvers, can accept a table with fewer columns than parameters.

<a id="row-width"></a>
### 3.2 Row width

Every data row has as many cells as the header row. A runner refuses a table with a row
of another width (`row-width`). It checks the column count first, and then the rows.

<a id="null-arguments"></a>
### 3.3 Null arguments

A blank cell holds null ([2.3](#blank-and-empty-values)). The runner passes null as the
absent value of the parameter's type. When the type has no absent value, the runner
reports an error for that test case.

<a id="scenario-names"></a>
### 3.4 Scenario names

The scenario cell of a row names the test cases of the row. The name is the text of the
cell. When a case comes from value sets ([3.5](#value-sets)), the name continues with a
space and, in parentheses, `header = element` for each expanded column, in column order,
separated by `, `: `Divisible by 4 (Year = 2004)`. An element that is a string is
written as its text, without quotes.

These names are the runner's choice:

- the name of a case in a table with no scenario column;
- the name for a scenario cell that is blank, or that holds a list, a set, or a map;
- how an expanded element that is a list, a set, or a map is written;
- a suffix that makes each name unique, when two cases of a table have the same name.

<a id="value-sets"></a>
### 3.5 Value sets

A set cell in the column of a parameter that does not take a set
([3.6](#set-parameters)) is a **value set**. The runner makes one test case for each
element, and passes the element in place of the set.

- When a row has several value sets, the runner makes one case for each combination. The
  elements of the first column change slowest.
- The elements come in the order of the set (2.6), so a repeated element gives one case.
- The cases of a row come before the cases of the next row.
- Only the cell itself expands. A set inside a list, a set, or a map stays a set.
- The scenario column never expands.

<a id="set-parameters"></a>
### 3.6 Parameters that take a set

A parameter takes a set when its type can hold a set: in Java, a type that `Set` is
assignable to; in Swift, a `SetAlgebra` type or the parsed value type. The runner passes
a set cell in such a column whole, and makes no extra cases. The empty set `{}` is a
valid argument for such a parameter.

<a id="empty-value-sets"></a>
### 3.7 Empty value sets

A value set with no elements would give its row no test case. A runner refuses it
(`empty-value-set`), and the error names the column. To pass null, use a blank cell.

<a id="expectation-columns"></a>
### 3.8 Expectation columns

A header that ends with `?` marks a column of expected results, by convention. The mark
is for the reader and for reports. The runner treats the column like any other column.

<a id="known-issues"></a>
### 3.9 Known issues

A marker ([1.9](#known-issue-markers)) states that its row fails because of a fault that is
known. The runner runs the row. The marker covers each test case of the row, and each case
has its own result:

| The case | The result |
|---|---|
| Fails | A known issue. It does not fail the run |
| Passes | A failure, so that the marker goes when the fault is fixed |
| Is skipped | Skipped |
| Has a cell that does not convert to the type of its parameter | A failure, because the test did not run |

The error for a case that passes says that its row has a marker. When the row has a value
set ([3.5](#value-sets)), the error also says to move the passing values to a row of their
own.

How a runner shows a known issue is its choice. A test framework with no result for an
expected failure can show the case as skipped. A failure outside the call of the test
function, such as in a teardown, can stay a failure.

## 4. Formatting

A formatter rewrites a table so that its columns line up. This chapter states what every
formatter does with table text. A test runner does not need it. The fixtures for it are in
[`fixtures/format/`](fixtures/README.md#format-fixtures). How a formatter finds a table in a
source file, and how it indents the table there, is the formatter's choice.

<a id="whitespace-only"></a>
### 4.1 A formatter changes only whitespace

A formatter changes only whitespace in rows: at the start and the end of a row, around `|`,
and around the elements, keys, `,` and `:` of a list, a set, or a map. It does not add,
remove, or reorder any other character. Whitespace inside a string stays, quoted or not. So
the input and the output are equal when every whitespace character is removed from both.

<a id="unformattable-input"></a>
### 4.2 Input that a formatter does not change

A formatter returns the input unchanged, byte for byte, when the input does not parse
(chapters 1 and 2), or when a data row has another number of cells than the header row
([3.2](#row-width)). A formatter does not fail on such input, so that formatting never
stops a build.

<a id="row-layout"></a>
### 4.3 Row layout

Every row starts at the start of its line and has no whitespace at its end. A row is its
cells, separated by `|`. Each cell after the first has one space before its text. Each cell
before the last ends with spaces up to the width of its column ([4.4](#column-width)), and
then one more space. The last cell has no spaces after its text. So a blank last cell leaves
the row ending in `|`, and a table of one column has no padding.

<a id="column-width"></a>
### 4.4 Column width

The width of a column is the display width ([4.8](#display-width)) of its widest cell, the
header cell included. A cell's width is the width of its text as [4.5](#cell-text) prints
it. Comment lines and blank lines take no part.

<a id="cell-text"></a>
### 4.5 Cell text

A formatter prints each cell as it is written, with these changes to whitespace only:

- A blank cell prints as nothing.
- A string prints as written, with its quotes.
- A list prints as `[`, its elements separated by `, `, and `]`. A set prints the same way
  with `{` and `}`. A map prints its pairs as `key: value`, separated by `, `, inside `[`
  and `]`. There is no space just inside a bracket or a brace.
- `[]`, `{}`, and `[:]` print as written.
- Each element prints by these rules, to any depth, in the order written. A set keeps an
  element that it holds twice, because the formatter does not remove text
  ([4.1](#whitespace-only)).

<a id="kept-lines"></a>
### 4.6 Comment lines and blank lines

A formatter keeps each comment line and each blank line at its position, byte for byte,
with its whitespace.

<a id="line-endings"></a>
### 4.7 Line endings

The output has the same lines as the input, and each line keeps its ending: a line feed, a
carriage return and a line feed, or none for the last line. So input with CRLF line
endings gives output with CRLF line endings, and a final line feed stays.

<a id="display-width"></a>
### 4.8 Display width

The display width of a text is the number of columns it takes in a terminal. A formatter
measures it by Unicode data, one grapheme cluster at a time (Unicode Standard Annex #29,
extended grapheme clusters). A grapheme cluster is what a reader sees as one character,
such as `é` written as `e` and a combining accent, or a flag written as two regional
indicators. A cluster measures:

- 2 when a code point in it has East Asian Width W (wide) or F (fullwidth), or the property
  `Emoji_Presentation`, or when U+FE0F (emoji presentation selector) follows a code point in
  it;
- 0 when every code point in it is a control character (Cc), a format character (Cf), a
  combining mark (Mn or Me), or a Hangul vowel or final consonant that joins a syllable
  (Hangul_Syllable_Type V or T);
- 1 otherwise.

The width of a text is the sum of the widths of its clusters. So `你好` measures 4, `é`
measures 1 in both forms, `☀` measures 1, `☀️` measures 2, and `🇳🇴` and `👨‍👩‍👧` measure 2 each.
An implementation uses the Unicode data of its platform. The fixtures use only characters
whose properties are the same in Unicode 13.0 and later.

## 5. Report files

A **writer** records one run of the tables of a test suite as a set of YAML files. A
**reader** makes a report from the files. The test runner of a language has its own writer,
and one reader serves them all, so the files are the only contract between the two. This
chapter states what the files hold. The JSON Schemas in [`schema/`](schema/) state the shape
of each file, and the fixtures are in
[`fixtures/report-write/`](fixtures/README.md#report-write-fixtures),
[`fixtures/report-read/`](fixtures/README.md#report-read-fixtures) and
[`fixtures/slug/`](fixtures/README.md#slug-fixtures). How a report looks is the reader's
choice.

A **suite** is the unit that holds test functions: a test class in Java, a suite type in
Swift. A **document** is the content of one file.

<a id="report-files"></a>
### 5.1 Files

A run has one folder for each suite. The folder holds one **suite file** and one **table
file** for each table of the suite. The name of each file is `TABLETEST-`, the slug of the
suite or the table ([5.11](#slugs)), and `.yaml`. A file is YAML 1.2 in UTF-8, in block
style or flow style.

A reader finds the suite files below the folder it is given. It finds a table file only
through its suite file ([5.2](#suite-document)). So a reader ignores a table file that no
suite file names, and a suite entry whose file does not exist. A writer chooses the names
and the nesting of the folders; they carry no meaning.

<a id="suite-document"></a>
### 5.2 The suite document

| Key | Required | Content |
|---|---|---|
| `formatVersion` | no | The version of the format ([5.10](#format-version)) |
| `className` | yes | The identity of the suite: its qualified name, with `.` between the parts |
| `slug` | yes | The slug of the suite |
| `title` | no | The name a report shows for the suite |
| `description` | no | Text about the suite |
| `tableTests` | yes | One entry for each table of the suite. The order of the list carries no meaning; `position` states the order of the tables |

An entry of `tableTests` has these keys:

| Key | Required | Content |
|---|---|---|
| `path` | yes | The path of the table file, relative to the folder of the suite file |
| `slug` | yes | The slug of the table |
| `methodName` | no | The name of the test function |
| `title` | no | The name a report shows for the table |
| `variant` | no | What tells apart the tables of one test function, when it has more than one |
| `position` | no | The place of the table among the tables of the suite, a whole number from 1 |

The parts of `className` before the last `.` place the suite in a report: a package in Java,
a module and its folders in Swift. The last part names the suite. A `$` in the last part
separates a nested suite from the suite that holds it.

The identity of a table is `className`, `#`, and `methodName`. It stays the same when a title
changes. Two tables of one suite with the same `methodName` have different `variant` values.

`position` gives the order in which the source code of the suite holds the tables: the table
with the lower number comes first. The numbers of a suite are different, and there can be
gaps between them. A writer that does not know the order of the source leaves the key out of
every entry of the suite. The order of tables with no `position` is the reader's choice.

A reader ignores a document that lacks one of the required keys of a suite document. Such a
file is not a suite file.

<a id="table-document"></a>
### 5.3 The table document

| Key | Required | Content |
|---|---|---|
| `formatVersion` | no | The version of the format ([5.10](#format-version)) |
| `methodName` | no | The name of the test function |
| `slug` | no | The slug of the table |
| `title` | no | The name a report shows for the table |
| `description` | no | Text about the table |
| `headers` | yes | The cells of the header row ([5.4](#report-cells)) |
| `rows` | yes | The data rows in table order. Each row is the list of its cells |
| `rowResults` | no | The results of the test cases ([5.8](#row-results)). An absent key equals an empty list |

The table document holds the table as the parser reads it (chapters 1 and 2): every header
cell and every data row, with no row left out and no row added. A row that expands into
several test cases ([3.5](#value-sets)) is still one row.

<a id="report-cells"></a>
### 5.4 Cells

A cell has a `value` and `roles`. `roles` is a list of role names
([5.6](#column-roles), [5.7](#presentation-roles), [5.9](#result-roles)). An absent `roles`
equals an empty list. The order of the roles carries no meaning.

<a id="report-cell-values"></a>
### 5.5 Cell values

The `value` of a cell is the value that the parser reads from the cell (chapter 2). It is not
the text of the cell, so it has no quotes, and it is not the value that the runner converts
it to. YAML holds it in this way:

| Value | YAML |
|---|---|
| A string | A string scalar. A writer quotes it, so that `1`, `true` and `null` stay strings |
| Null | `null` |
| A list | A sequence of values |
| A set | `!!set`: a mapping with the elements as keys and null values, in the order of the set |
| A map | A mapping of string keys to values, in the order written |

<a id="column-roles"></a>
### 5.6 Column roles

A column role says what a column is for. The header cell of the column and every data cell
of the column have the role.

| Role | The column |
|---|---|
| `scenario` | The scenario column ([3.1](#columns-and-parameters)) |
| `expectation` | A column of expected results ([3.8](#expectation-columns)) |

A cell also has the role `value-set` when it is a value set ([3.5](#value-sets)). This role
belongs to the cell, not to the column, and a header cell never has it.

<a id="presentation-roles"></a>
### 5.7 Presentation roles

A presentation role asks a reader to show the values of a column in another way than table
notation. A test declares it for a column; how it does so is the writer's choice. The header
cell and every data cell of the column have the role. The role does not change the value.

| Role | The value of each cell | What it asks for |
|---|---|---|
| `lines` | A list of strings | One block of text, one line for each string |
| `named-lines` | A map from a name to a list of strings | One block of text for each name |
| `tree` | A list or a map, nested to any depth | A tree: each level below its parent |
| `numbered` | As `lines` or `named-lines` | Line numbers. Only together with `lines` or `named-lines` |

How each role looks is the reader's choice. A reader that does not support a role shows the
cell in table notation. So does a reader that finds another value in the cell than the role
goes with, for example null.

A test can declare a role that this chapter does not define. Such a role is a name in lower
case with `-` between its words. The names `scenario`, `expectation`, `value-set`, `passed`,
`failed`, `known-issue`, `skipped`, `lines`, `named-lines`, `tree` and `numbered` have the
meanings of this chapter, and a test cannot declare another meaning for them.

<a id="row-results"></a>
### 5.8 Row results

`rowResults` holds one result for each test case that the run reports, in the order the
runner made the cases ([3.5](#value-sets)).

| Key | Required | Content |
|---|---|---|
| `rowIndex` | yes | The position of the case in the run of its table, from 1. It is unique in the document. It is not the number of a data row |
| `passed` | yes | `true` when the case passed, `false` otherwise |
| `status` | no | `passed`, `failed`, `known-issue` or `skipped`. When absent, the status is `passed` or `failed` as `passed` says |
| `displayName` | yes | The name that the test runner shows for the case |
| `errorMessage` | no | The message of the failure, the reason of the known issue, or the reason of the skip |
| `expected` | no | The value that the failed assertion expected, as text, or null |
| `actual` | no | The value that the failed assertion got, as text, or null |
| `expectedColumn` | no | The position, from 1, of the column whose cell holds the value that the failed assertion expected |
| `actualValue` | no | The value that the code gave in place of that cell, as a cell value ([5.5](#report-cell-values)) |

A case is **skipped** when the runner did not run it to its end and reports no failure: a
disabled test, or a test that a condition stops. A skipped case has `passed: false` and
`status: skipped`.

A case has a **known issue** when it failed, its row ([3.9](#known-issues)) or its test
states that failure as known, and the runner reports no other failure of the case. Such a
case has `passed: false` and `status: known-issue`. When the known issue has no reason,
`errorMessage` can hold the message of the failure.

A writer does not write a `status` that disagrees with `passed`.

`expected` and `actual` are the two values that the assertion compared, when the failure
states them apart from its message. A result has both keys or neither, and only a case that
failed or has a known issue has them. Each is the text that the assertion library gives for
the value, so the same value can have another text in another library: `a` or `"a"`. A value
that is null is null, not the text `null`.

`expectedColumn` and `actualValue` say which cell the failure is about. `expectedColumn` is the
position of a column in `headers`, from 1, and the scenario column counts. The assertion
expected the value that the test case has in that column, and `actualValue` is the value that
the code gave in its place. A result has both keys or neither, and only together with
`expected` and `actual`.

`actualValue` is a cell value, not the text of the assertion library. The writer writes the
value as a cell of the table would hold it: a string has no quotes, and a collection is a list,
a set or a map. A value that is null is null. Where the writer cannot write the value in this
way, `actualValue` is the text of the value.

A writer writes the two keys only when it knows the column. An assertion can compare a part of
a value, or a value that no column has, and its result then has neither key. The mark of an
expectation column ([3.8](#expectation-columns)) is a convention, so the column that a failure
is about need not have the role `expectation`.

A reader takes the result for a column from these two keys alone. It does not find the column
from `expected`, and it does not compare `actual` with a cell: the two are text for a person,
and each assertion library writes a value in its own way.

A reader takes the status of a table from its row results, not from the result roles
([5.9](#result-roles)). The status is the first of these that applies: `failed` when a
result failed, `known-issue` when a result has a known issue, `skipped` when a result was
skipped, `passed` when the table has a result, and `none` when it has no result. The status
of a suite follows the same order over the results of all its tables.

`displayName` is text for a person. Each runner has its own form ([3.4](#scenario-names)),
and a reader does not take it apart.

<a id="result-roles"></a>
### 5.9 Result roles

A result role states the result of a data row. Every cell of the row has it, and no header
cell has it. A row has at most one result role, the first of these that applies:

| Role | The row |
|---|---|
| `failed` | A test case of the row failed |
| `known-issue` | A test case of the row has a known issue |
| `skipped` | A test case of the row was skipped |
| `passed` | Every test case of the row passed |

A row with no result has no result role.

<a id="format-version"></a>
### 5.10 The format version

`formatVersion` is an integer. This chapter defines version 1. A document without the key
has version 1.

A new optional key or a new role does not change the version, because a reader ignores what
it does not know ([5.12](#unknown-content)). A change that an existing reader would read
wrongly gives a new version. A reader refuses a run that has a document with a version it
does not support (`unsupported-version`), so that it never shows a wrong report.

<a id="slugs"></a>
### 5.11 Slugs

A slug names a suite or a table in a file name and in the address of a report page. The
slugs of the tables of one suite differ from each other. A writer makes a slug from a name
of its choice, such as a title or the name of the test function, by these steps. So the
same name gives the same address from every writer.

1. **Separate the words.** In a name with a space, each `_` becomes a space. In a name with
   no space and a `_`, each `_` becomes `-`. In any other name, put `-` before each
   upper-case letter that follows a lower-case letter or a digit, and before each upper-case
   letter that follows an upper-case letter and has a lower-case letter after it:
   `parsesXMLInput` gives `parses-XML-Input`.
2. **Fold to ASCII.** Apply Unicode normalisation form NFKD and make the text lower case.
   Then write `ß` as `ss`, `æ` as `ae`, `œ` as `oe`, `ø` as `o`, `ł` as `l`, `đ` and `ð` as
   `d`, `ħ` as `h`, `ı` as `i`, `ŧ` as `t`, and `þ` as `th`. Remove every character that is
   not ASCII. Replace each run of characters other than `a` to `z`, `0` to `9` and `_` with
   one `-`, and remove `-` from the start and the end.
3. **Keep the script of the name** when step 2 removed a letter (Unicode category L), or
   when its result has no letter. So a slug never loses a letter of the name: `HTTP запрос`
   gives `http-запрос`, not `http`. Take the words of step 1 again, make them lower case,
   and apply normalisation form NFKC. Then make the text lower case and apply NFKC once
   more, because a symbol such as `™` becomes upper-case letters. Replace each run of
   characters that are not letters, marks, numbers (Unicode categories L, M and N) or `_`
   with one `-`, and remove `-` from the start and the end.
4. **Take a hash** when the result of step 3 is empty: `unnamed-` and eight hexadecimal
   digits in lower case. The digits are the hash of the name as a 32-bit integer: start at
   0, and for each UTF-16 code unit of the name multiply by 31 and add the code unit,
   without overflow checks.

The empty name gives the empty slug; a writer does not use it. When two names of one suite
give the same slug, the writer makes them differ. How it does so is its choice.

<a id="unknown-content"></a>
### 5.12 What a reader ignores

A reader ignores a key that this chapter does not define, in a document, in a `tableTests`
entry, in a cell and in a row result. A reader ignores a role that it does not know: it shows
the cell as if the role were absent. So a writer can add a key or a role, and an existing
reader still makes its report.
