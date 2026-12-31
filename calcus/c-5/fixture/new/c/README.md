# calcus (C11)

Modular C11 standard-library implementation of `calcus` following `../SPEC.md`.

## Layout

- `src/calcus.h` — Public API, options, error codes, and complex type.
- `src/complex_math.{h,c}` — Complex arithmetic, elementary, trig, and hyperbolic math.
- `src/lexer.{h,c}` — Tokenizer with 1-based byte-column spans and imaginary literals.
- `src/parser.{h,c}` — Recursive-descent AST builder and cleanup.
- `src/eval.c` — Built-in function dispatch table and AST evaluator.
- `src/format.c` — Canonical real, complex, and RFC-8259 JSON formatting.
- `src/main.c` — CLI option parser (`--deg`, `--precision`, `--json`, `--help`, `--version`).

## Build and test

```sh
make
make test
```

Stage: **5** — Complete specification with modular architecture.
