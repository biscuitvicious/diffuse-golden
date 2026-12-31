# calcus (Python)

Modular standard-library Python 3 implementation of `calcus` following `../SPEC.md`.

## Layout

- `calcus.py` — Thin executable entry point delegating to `calcus.cli.main`.
- `calcus/cli.py` — CLI flag parser (`--deg`, `--precision`, `--json`, `--help`, `--version`) and exit-code routing.
- `calcus/errors.py` — `CalcError` diagnostic formatter with optional 1-based UTF-8 byte columns.
- `calcus/value.py` — Immutable `Complex` value class and negative-zero/zero-snap normalization.
- `calcus/lexer.py` — Tokenizer with 1-based UTF-8 byte-column spans and imaginary literals.
- `calcus/ast_nodes.py` — Frozen dataclass AST nodes.
- `calcus/parser.py` — Recursive-descent AST builder.
- `calcus/math_ops.py` — Complex arithmetic, elementary, trigonometric, and hyperbolic math.
- `calcus/evaluator.py` — Built-in function dispatch table and AST evaluator.
- `calcus/formatter.py` — Canonical real, complex, and RFC-8259 JSON formatting.
- `tests/test_calcus.py` — Complementary `unittest` suite.

## Test

```sh
make test
```

Stage: **5** — Complete specification with modular package architecture.
