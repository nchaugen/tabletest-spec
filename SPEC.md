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

Not written yet.

## 3. Runner semantics

Not written yet. This chapter will cover what a test runner does with a parsed
table: value-set expansion, the scenario column, and expectation columns.
