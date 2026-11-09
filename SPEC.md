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
3. [Runner semantics](#3-runner-semantics) — not written yet

## Terms

- **Whitespace** is one of these characters: space (U+0020), tab (U+0009), line
  feed (U+000A), carriage return (U+000D), and form feed (U+000C).
- **Null** is the absence of a value. A blank cell holds null.
- An implementation **refuses** an input when it gives an error and no table. The
  error classes are in [`fixtures/README.md`](fixtures/README.md).

## 1. Table structure

<a id="lines"></a>
### 1.1 Lines

The input divides into lines at each line feed. Each line is a blank line, a
comment line, or a row.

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

<a id="maps"></a>
### 2.7 Maps

`[` and `]` around pairs separated by `,` make a map. A pair is a key, `:`, and a
value. `[:]` is the empty map. A value in a map can be any value except null.

<a id="map-keys"></a>
### 2.8 Map keys

A key is a string, quoted or unquoted. A quoted key can be the empty string and can
hold `,`, `:`, and whitespace.

<a id="duplicate-keys"></a>
### 2.9 Duplicate keys

A map cannot have the same key twice. A quoted and an unquoted spelling of the
same key are the same key. An implementation refuses a map with a duplicate key
(`duplicate-key`), whatever the values of the two pairs are.

<a id="brackets-and-braces"></a>
### 2.10 Values that start with a bracket or a brace

A cell that starts with `[` or `{` must hold a complete list, set, or map, with
nothing after it but whitespace. Otherwise the cell is refused (`malformed`). A
value that holds `[`, `]`, `{`, or `}` anywhere else is a string: `a[]`, `]`, and
`}` are strings. To make a string that starts with `[` or `{`, quote it.

## 3. Runner semantics

Not written yet. This chapter will cover what a test runner does with a parsed
table: value-set expansion, the scenario column, and expectation columns.
