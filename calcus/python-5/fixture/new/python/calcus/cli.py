"""Command-line interface and exit-code routing for calcus."""

from __future__ import annotations

import sys

from . import VERSION
from .errors import CalcError
from .evaluator import Options, evaluate
from .formatter import DEFAULT_PRECISION, format_complex, format_json

USAGE = """\
usage: calcus [OPTIONS] [--] <EXPR>...

options:
  --deg              Use degrees for real trig inputs and inverse/arg outputs
  --precision <N>    Decimal precision in 0..=15 (default 9)
  --json             Emit a single-line JSON object
  --help, -h         Print this help text and exit
  --version, -V      Print version information and exit"""


def _parse_precision(raw: str) -> int:
    try:
        value = int(raw, 10)
    except ValueError as exc:
        raise ValueError(f"invalid precision {raw!r}: expected integer 0..=15") from exc
    if not 0 <= value <= 15:
        raise ValueError(f"precision {value} out of range: expected 0..=15")
    return value


def parse_cli_args(argv: list[str]) -> tuple[Options, str | None, str | None]:
    """Parse CLI arguments.

    Returns `(options, expr_or_none, immediate_stdout_message)`. Raises
    `ValueError` for CLI usage errors (exit code 2).
    """
    deg = False
    precision = DEFAULT_PRECISION
    json_output = False
    parts: list[str] = []
    i = 0
    while i < len(argv):
        arg = argv[i]
        if arg == "--":
            parts.extend(argv[i + 1 :])
            break
        if arg in ("--help", "-h"):
            return Options(deg, precision, json_output), None, USAGE
        if arg in ("--version", "-V"):
            return Options(deg, precision, json_output), None, f"calcus {VERSION}"
        if arg == "--deg":
            deg = True
        elif arg == "--json":
            json_output = True
        elif arg == "--precision":
            if i + 1 >= len(argv):
                raise ValueError("missing value for --precision")
            i += 1
            precision = _parse_precision(argv[i])
        elif arg.startswith("--precision="):
            precision = _parse_precision(arg.split("=", 1)[1])
        elif arg.startswith("-") and len(arg) > 1 and arg[1] not in "0123456789.":
            raise ValueError(f"unknown option {arg!r}")
        else:
            parts.append(arg)
        i += 1

    options = Options(deg=deg, precision=precision, json_output=json_output)
    if not parts:
        return options, None, None
    return options, " ".join(parts), None


def run(argv: list[str]) -> int:
    """Execute calcus for `argv` and return its process exit code."""
    try:
        options, expr, message = parse_cli_args(argv)
    except ValueError as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 2
    if message is not None:
        print(message)
        return 0
    if expr is None:
        print(USAGE, file=sys.stderr)
        return 2
    try:
        result = evaluate(expr, options)
        if options.json_output:
            print(format_json(expr, result, options.precision))
        else:
            print(format_complex(result, options.precision))
    except CalcError as exc:
        print(exc.format_diagnostic(), file=sys.stderr)
        return 1
    return 0


def main(argv: list[str] | None = None) -> int:
    """Process entry point."""
    return run(sys.argv[1:] if argv is None else argv)
