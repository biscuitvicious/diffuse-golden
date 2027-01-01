# calcus — Perl implementation

Standard-library-only Perl 5.40 implementation of `calcus` following `../SPEC.md`.

## Layout

- `calcus.pl` — Thin executable entry point delegating to `Calcus::CLI::run`.
- `lib/Calcus/Error.pm` — `Calcus::Error` exception type and numeric guards.
- `lib/Calcus/Complex.pm` — `Calcus::Complex` arithmetic, trig, and hyperbolic functions.
- `lib/Calcus/Lexer.pm` — Sticky-regex (`\G`) tokenizer with 1-based UTF-8 byte columns.
- `lib/Calcus/Parser.pm` — Recursive-descent AST builder.
- `lib/Calcus/Eval.pm` — Constant and built-in dispatch tables and AST evaluator.
- `lib/Calcus/Format.pm` — Canonical real, complex, and RFC-8259 JSON formatters.
- `lib/Calcus/CLI.pm` — CLI flag parser (`--deg`, `--precision`, `--json`, `--help`, `--version`).
- `t/calcus.t` — Zero-dependency TAP-compliant unit tests.
- `Makefile` — Verification targets (`lint`, `unit`, `acceptance`, `test`).

## Current stage

Stage 5 — Complete specification with modular `lib/Calcus/*.pm` layout and POD
documentation.

## Running tests

```sh
make test
```
