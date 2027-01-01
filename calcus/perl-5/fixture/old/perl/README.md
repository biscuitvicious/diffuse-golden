# calcus — Perl implementation

Standard-library-only Perl 5.40 implementation of `calcus` following `../SPEC.md`.

## Files

- `calcus.pl` — Single-file Stage 4 implementation.
- `t/calcus.t` — Zero-dependency TAP-compliant unit tests.
- `Makefile` — Verification targets (`lint`, `unit`, `acceptance`, `test`).

## Current stage

Stage 4 — `Calcus::Complex` value type with `-0` normalization and Smith's
scaled division, imaginary literals (`3i`, `i`), complex `sqrt`/`abs`/`exp`/`ln`/
`log10`/`pow`, and `conj`/`re`/`im`/`arg`.

## Running tests

```sh
make test
```
