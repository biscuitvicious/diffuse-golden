"""AST evaluator and built-in function dispatch table."""

from __future__ import annotations

import math
from dataclasses import dataclass
from typing import Callable

from .ast_nodes import BinaryOp, CallExpr, Expr, IdentRef, ImagLit, NumberLit, UnaryOp
from .errors import CalcError
from .lexer import Lexer
from .math_ops import (
    acos_complex,
    arg_complex,
    asin_complex,
    atan2_real,
    atan_complex,
    cos_complex,
    cosh_complex,
    exp_complex,
    ln_complex,
    log10_complex,
    pow_complex,
    round_half_away,
    sin_complex,
    sinh_complex,
    sqrt_complex,
    tan_complex,
    tanh_complex,
)
from .parser import Parser
from .value import Complex, clear_neg_zero, require_finite, require_real

type BuiltinFn = Callable[[list[Complex], Options, int], Complex]


@dataclass(frozen=True, slots=True)
class Options:
    """Evaluation and formatting options supplied by the caller or CLI."""

    deg: bool = False
    precision: int = 9
    json_output: bool = False


@dataclass(frozen=True, slots=True)
class BuiltinSpec:
    """Arity metadata and implementation callback for a built-in function."""

    arity: int
    func: BuiltinFn


CONSTANTS: dict[str, Complex] = {
    "pi": Complex.real(math.pi),
    "e": Complex.real(math.e),
    "tau": Complex.real(math.tau),
    "i": Complex.imag(1.0),
}

BUILTINS: dict[str, BuiltinSpec] = {
    "sqrt": BuiltinSpec(1, lambda a, _o, c: sqrt_complex(a[0], c)),
    "abs": BuiltinSpec(1, lambda a, _o, _c: Complex.real(math.hypot(a[0].re, a[0].im))),
    "floor": BuiltinSpec(
        1, lambda a, _o, c: Complex.real(float(math.floor(require_real(a[0], "floor", c))))
    ),
    "ceil": BuiltinSpec(
        1, lambda a, _o, c: Complex.real(float(math.ceil(require_real(a[0], "ceil", c))))
    ),
    "round": BuiltinSpec(
        1, lambda a, _o, c: Complex.real(round_half_away(require_real(a[0], "round", c)))
    ),
    "ln": BuiltinSpec(1, lambda a, _o, c: ln_complex(a[0], c)),
    "log10": BuiltinSpec(1, lambda a, _o, c: log10_complex(a[0], c)),
    "exp": BuiltinSpec(1, lambda a, _o, c: exp_complex(a[0], c)),
    "conj": BuiltinSpec(1, lambda a, _o, _c: Complex(a[0].re, clear_neg_zero(-a[0].im))),
    "re": BuiltinSpec(1, lambda a, _o, _c: Complex.real(a[0].re)),
    "im": BuiltinSpec(1, lambda a, _o, _c: Complex.real(a[0].im)),
    "arg": BuiltinSpec(1, lambda a, o, _c: arg_complex(a[0], o.deg)),
    "sin": BuiltinSpec(1, lambda a, o, c: sin_complex(a[0], o.deg, c)),
    "cos": BuiltinSpec(1, lambda a, o, c: cos_complex(a[0], o.deg, c)),
    "tan": BuiltinSpec(1, lambda a, o, c: tan_complex(a[0], o.deg, c)),
    "asin": BuiltinSpec(1, lambda a, o, c: asin_complex(a[0], o.deg, c)),
    "acos": BuiltinSpec(1, lambda a, o, c: acos_complex(a[0], o.deg, c)),
    "atan": BuiltinSpec(1, lambda a, o, c: atan_complex(a[0], o.deg, c)),
    "sinh": BuiltinSpec(1, lambda a, _o, c: sinh_complex(a[0], c)),
    "cosh": BuiltinSpec(1, lambda a, _o, c: cosh_complex(a[0], c)),
    "tanh": BuiltinSpec(1, lambda a, _o, c: tanh_complex(a[0], c)),
    "min": BuiltinSpec(
        2,
        lambda a, _o, c: Complex.real(
            min(require_real(a[0], "min", c), require_real(a[1], "min", c))
        ),
    ),
    "max": BuiltinSpec(
        2,
        lambda a, _o, c: Complex.real(
            max(require_real(a[0], "max", c), require_real(a[1], "max", c))
        ),
    ),
    "pow": BuiltinSpec(2, lambda a, _o, c: pow_complex(a[0], a[1], c)),
    "atan2": BuiltinSpec(2, lambda a, o, c: atan2_real(a[0], a[1], o.deg, c)),
}


def eval_expr(expr: Expr, options: Options) -> Complex:
    """Evaluate a parsed AST node under `options`."""
    match expr:
        case NumberLit(value=value):
            return Complex.real(value)
        case ImagLit(value=value):
            return Complex.imag(value)
        case IdentRef(name=name, col=col):
            if (val := CONSTANTS.get(name)) is not None:
                return val
            raise CalcError(f"unknown identifier {name!r}", col)
        case UnaryOp(op=op, operand=operand):
            val = eval_expr(operand, options)
            return +val if op == "+" else -val
        case BinaryOp(op=op, left=left, right=right, col=col):
            a = eval_expr(left, options)
            b = eval_expr(right, options)
            if op == "+":
                return require_finite(a + b, col)
            if op == "-":
                return require_finite(a - b, col)
            if op == "*":
                return require_finite(a * b, col)
            if op == "/":
                try:
                    return require_finite(a / b, col)
                except ZeroDivisionError as exc:
                    raise CalcError("division by zero", col) from exc
            if op == "%":
                ra = require_real(a, "%", col)
                rb = require_real(b, "%", col)
                if rb == 0.0:
                    raise CalcError("modulo by zero", col)
                return require_finite(Complex.real(math.fmod(ra, rb)), col)
            return pow_complex(a, b, col)
        case CallExpr(name=name, args=raw_args, col=col):
            spec = BUILTINS.get(name)
            if spec is None:
                raise CalcError(f"unknown function {name!r}", col)
            if len(raw_args) != spec.arity:
                noun = "argument" if spec.arity == 1 else "arguments"
                raise CalcError(
                    f"function {name!r} expects {spec.arity} {noun}, got {len(raw_args)}",
                    col,
                )
            args = [eval_expr(arg, options).normalized() for arg in raw_args]
            return spec.func(args, options, col)


def evaluate(expr_text: str, options: Options = Options()) -> Complex:
    """Lex, parse, and evaluate `expr_text` under `options`."""
    ast = Parser(Lexer(expr_text).tokenize()).parse_all()
    return require_finite(eval_expr(ast, options))
