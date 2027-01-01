# calcus (JavaScript)

Idiomatic modern ES module implementation of `calcus` using only the Node.js
standard library (no TypeScript build step, no third-party dependencies).

## Current stage

Stage 4 — `Complex` scalar type with ES2022 private `#re`/`#im` fields,
imaginary literals (`3i`, `i`), complex extensions for `sqrt`/`exp`/`ln`/
`log10`/`pow`, and `conj`/`re`/`im`/`arg`.

## Usage

```sh
./calcus.js "2 + 3"
./calcus.js -- -2+5
make test
```
