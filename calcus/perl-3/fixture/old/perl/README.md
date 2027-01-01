# calcus — Perl implementation

Standard-library-only Perl 5.40 implementation of `calcus` following `../SPEC.md`.

## Files

- `calcus.pl` — Single-file Stage 2 implementation.
- `t/calcus.t` — Zero-dependency TAP-compliant unit tests.
- `Makefile` — Verification targets (`lint`, `unit`, `acceptance`, `test`).

## Current stage

Stage 2 — `*`, `/`, `%` (`POSIX::fmod`), parenthesized grouping, recursive-descent
precedence layers (`Calcus::Parser`), and 1-based byte-column span diagnostics
(`Calcus::Error`).

## Running tests

```sh
make test
```
