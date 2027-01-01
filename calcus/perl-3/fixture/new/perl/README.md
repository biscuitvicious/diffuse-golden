# calcus — Perl implementation

Standard-library-only Perl 5.40 implementation of `calcus` following `../SPEC.md`.

## Files

- `calcus.pl` — Single-file Stage 3 implementation.
- `t/calcus.t` — Zero-dependency TAP-compliant unit tests.
- `Makefile` — Verification targets (`lint`, `unit`, `acceptance`, `test`).

## Current stage

Stage 3 — explicit AST (`Calcus::AST`), right-associative `^`, constants
(`pi`, `e`, `tau`), and real-valued built-in function dispatch table with arity
and domain validation.

## Running tests

```sh
make test
```
