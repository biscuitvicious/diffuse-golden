# calcus (Go)

Modular standard-library Go implementation of `calcus` following `../SPEC.md`.

## Layout

- `cmd/calcus/main.go` — CLI flag parser (`--deg`, `--precision`, `--json`, `--help`, `--version`) and exit-code routing.
- `internal/calc/calc.go` — Public `Options`, `CalcError`, `Evaluate`, and `FormatResult`.
- `internal/calc/lexer.go` — Tokenizer with 1-based byte-column spans and imaginary literals.
- `internal/calc/parser.go` — Recursive-descent AST builder.
- `internal/calc/math.go` — Complex arithmetic, elementary, trigonometric, and hyperbolic math.
- `internal/calc/eval.go` — Built-in function dispatch table and AST evaluator.
- `internal/calc/format.go` — Canonical real, complex, and RFC-8259 JSON formatting.

## Build and test

```sh
make
make test
```

Stage: **5** — Complete specification with modular architecture.
