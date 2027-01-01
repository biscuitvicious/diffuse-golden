# calcus (JavaScript)

Idiomatic modern ES module implementation of `calcus` using only the Node.js
standard library (no TypeScript build step, no third-party dependencies).

## Current stage

Stage 3 — explicit frozen AST, right-associative exponentiation (`^`),
constants (`pi`, `e`, `tau`), and real-valued built-in functions with arity
and domain validation.

## Usage

```sh
./calcus.js "2 + 3"
./calcus.js -- -2+5
make test
```
