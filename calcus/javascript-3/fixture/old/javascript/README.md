# calcus (JavaScript)

Idiomatic modern ES module implementation of `calcus` using only the Node.js
standard library (no TypeScript build step, no third-party dependencies).

## Current stage

Stage 2 — operator precedence (`*`, `/`, `%`), parenthesized grouping, and
recursive-descent `Parser` with 1-based UTF-8 byte-column span diagnostics.

## Usage

```sh
./calcus.js "2 + 3"
./calcus.js -- -2+5
make test
```
