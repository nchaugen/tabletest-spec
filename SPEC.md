# The TableTest format

**Version:** draft 0.1 · **Status:** not published

TableTest is a format for tables of test data in plain text. A test framework reads
a table and runs one test for each data row. This document defines the format
independently of any programming language, so that every implementation reads a
table the same way.

The fixtures in `fixtures/` are part of this specification. Each rule below has an
anchor, and each fixture names the anchor of the rule it proves. When the text and
a fixture disagree, the disagreement is a bug in the specification.

## Contents

1. [Table structure](#1-table-structure)
2. [Cell values](#2-cell-values)
3. [Runner semantics](#3-runner-semantics)
4. [Formatting](#4-formatting)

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
lines are not rows, and they can occur anywhere in the input.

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
