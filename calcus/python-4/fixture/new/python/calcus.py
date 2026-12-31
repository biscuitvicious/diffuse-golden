#!/usr/bin/env python3
"""calcus - command-line arithmetic calculator (Stage 4)."""

from __future__ import annotations

import cmath
import math
import sys
from dataclasses import dataclass
from enum import Enum, auto

ZERO_SNAP = 1e-12
DEFAULT_PRECISION = 9


class CalcError(Exception):
    """Lexical, syntax, or runtime evaluation error."""

    def __init__(self, message: str, col: int | None = None) -> None:
        super().__init__(message)
        self.message = message
        self.col = col

    def format_diagnostic(self) -> str:
        if self.col is not None:
            return f"error[col {self.col}]: {self.message}"
        return f"error: {self.message}"


def clear_neg_zero(x: float) -> float:
    """Normalize -0.0 to +0.0 without altering small non-zero values."""
    return 0.0 if x == 0.0 else x


def snap_zero(x: float) -> float:
    """Snap residual floating-point noise and -0.0 to exact +0.0."""
    return 0.0 if abs(x) < ZERO_SNAP else x


@dataclass(frozen=True, slots=True)
class Complex:
    """Immutable IEEE-754 complex value with branch-cut normalization."""

    re: float
    im: float = 0.0

    @classmethod
    def real(cls, x: float) -> Complex:
        return cls(clear_neg_zero(x), 0.0)

    @classmethod
    def imag(cls, y: float) -> Complex:
        return cls(0.0, clear_neg_zero(y))

    @classmethod
    def from_builtin(cls, z: complex) -> Complex:
        return cls(clear_neg_zero(z.real), clear_neg_zero(z.imag))

    @property
    def is_real(self) -> bool:
        return abs(self.im) < ZERO_SNAP

    def normalized(self) -> Complex:
        return Complex(clear_neg_zero(self.re), clear_neg_zero(self.im))

    def snapped(self) -> Complex:
        return Complex(snap_zero(self.re), snap_zero(self.im))

    def to_builtin(self) -> complex:
        n = self.normalized()
        return complex(n.re, n.im)

    def __pos__(self) -> Complex:
        return self.normalized()

    def __neg__(self) -> Complex:
        return Complex(clear_neg_zero(-self.re), clear_neg_zero(-self.im))

    def __add__(self, other: Complex) -> Complex:
        return Complex(
            clear_neg_zero(self.re + other.re),
            clear_neg_zero(self.im + other.im),
        )

    def __sub__(self, other: Complex) -> Complex:
        return Complex(
            clear_neg_zero(self.re - other.re),
            clear_neg_zero(self.im - other.im),
        )

    def __mul__(self, other: Complex) -> Complex:
        re = self.re * other.re - self.im * other.im
        im = self.re * other.im + self.im * other.re
        return Complex(clear_neg_zero(re), clear_neg_zero(im))

    def __truediv__(self, other: Complex) -> Complex:
        if other.re == 0.0 and other.im == 0.0:
            raise ZeroDivisionError("division by zero")
        z = self.to_builtin() / other.to_builtin()
        return Complex.from_builtin(z)


def require_finite(value: Complex, col: int | None = None) -> Complex:
    if not (math.isfinite(value.re) and math.isfinite(value.im)):
        raise CalcError("non-finite result", col)
    return value.normalized()


def require_real(value: Complex, op_name: str, col: int | None = None) -> float:
    require_finite(value, col)
    if not value.is_real:
        raise CalcError(f"{op_name} requires a real value", col)
    return clear_neg_zero(value.re)


class TokenKind(Enum):
    NUMBER = auto()
    IMAG = auto()
    IDENT = auto()
    PLUS = auto()
    MINUS = auto()
    STAR = auto()
    SLASH = auto()
    PERCENT = auto()
    CARET = auto()
    LPAREN = auto()
    RPAREN = auto()
    COMMA = auto()
    EOF = auto()


@dataclass(frozen=True, slots=True)
class Token:
    kind: TokenKind
    text: str
    col: int


_SINGLE_CHAR_TOKENS = {
    "+": TokenKind.PLUS,
    "-": TokenKind.MINUS,
    "*": TokenKind.STAR,
    "/": TokenKind.SLASH,
    "%": TokenKind.PERCENT,
    "^": TokenKind.CARET,
    "(": TokenKind.LPAREN,
    ")": TokenKind.RPAREN,
    ",": TokenKind.COMMA,
}


def _is_ident_start(ch: str) -> bool:
    return ch.isascii() and (ch.isalpha() or ch == "_")


def _is_ident_cont(ch: str) -> bool:
    return ch.isascii() and (ch.isalnum() or ch == "_")


class Lexer:
    """Tokenizer reporting 1-based UTF-8 byte columns and imaginary literals."""

    def __init__(self, text: str) -> None:
        self._text = text
        self._pos = 0
        self._byte_col = 1

    def _advance(self) -> str:
        ch = self._text[self._pos]
        self._pos += 1
        self._byte_col += len(ch.encode("utf-8"))
        return ch

    def _skip_ws(self) -> None:
        while self._pos < len(self._text) and self._text[self._pos] in " \t\n\r":
            self._advance()

    def _scan_number(self, col: int) -> Token:
        start = self._pos
        saw_digits = False
        while (
            self._pos < len(self._text)
            and self._text[self._pos].isascii()
            and self._text[self._pos].isdigit()
        ):
            saw_digits = True
            self._advance()
        if self._pos < len(self._text) and self._text[self._pos] == ".":
            self._advance()
            while (
                self._pos < len(self._text)
                and self._text[self._pos].isascii()
                and self._text[self._pos].isdigit()
            ):
                saw_digits = True
                self._advance()
        if not saw_digits:
            raise CalcError("invalid number literal", col)
        if self._pos < len(self._text) and self._text[self._pos] in "eE":
            self._advance()
            if self._pos < len(self._text) and self._text[self._pos] in "+-":
                self._advance()
            exp_start = self._pos
            while (
                self._pos < len(self._text)
                and self._text[self._pos].isascii()
                and self._text[self._pos].isdigit()
            ):
                self._advance()
            if self._pos == exp_start:
                raise CalcError("invalid exponent in number literal", col)
        if self._pos < len(self._text) and self._text[self._pos] == "i":
            next_pos = self._pos + 1
            if next_pos >= len(self._text) or not _is_ident_cont(self._text[next_pos]):
                num_text = self._text[start : self._pos]
                self._advance()
                return Token(TokenKind.IMAG, num_text, col)
        return Token(TokenKind.NUMBER, self._text[start : self._pos], col)

    def _scan_ident(self, col: int) -> Token:
        start = self._pos
        while self._pos < len(self._text) and _is_ident_cont(self._text[self._pos]):
            self._advance()
        return Token(TokenKind.IDENT, self._text[start : self._pos], col)

    def tokenize(self) -> list[Token]:
        tokens: list[Token] = []
        while True:
            self._skip_ws()
            if self._pos >= len(self._text):
                tokens.append(Token(TokenKind.EOF, "", self._byte_col))
                return tokens
            col = self._byte_col
            ch = self._text[self._pos]
            if (ch.isascii() and ch.isdigit()) or ch == ".":
                tokens.append(self._scan_number(col))
            elif _is_ident_start(ch):
                tokens.append(self._scan_ident(col))
            elif (kind := _SINGLE_CHAR_TOKENS.get(ch)) is not None:
                self._advance()
                tokens.append(Token(kind, ch, col))
            else:
                raise CalcError(f"unexpected character {ch!r}", col)


@dataclass(frozen=True, slots=True)
class NumberLit:
    value: float
    col: int


@dataclass(frozen=True, slots=True)
class ImagLit:
    value: float
    col: int


@dataclass(frozen=True, slots=True)
class IdentRef:
    name: str
    col: int


@dataclass(frozen=True, slots=True)
class UnaryOp:
    op: str
    operand: Expr
    col: int


@dataclass(frozen=True, slots=True)
class BinaryOp:
    op: str
    left: Expr
    right: Expr
    col: int


@dataclass(frozen=True, slots=True)
class CallExpr:
    name: str
    args: tuple[Expr, ...]
    col: int


type Expr = NumberLit | ImagLit | IdentRef | UnaryOp | BinaryOp | CallExpr


def round_half_away(x: float) -> float:
    """Round to nearest integer, breaking half ties away from zero."""
    return math.floor(x + 0.5) if x >= 0.0 else math.ceil(x - 0.5)


def sqrt_complex(z: Complex, col: int) -> Complex:
    if z.is_real and z.re >= 0.0:
        return Complex.real(math.sqrt(z.re))
    return require_finite(Complex.from_builtin(cmath.sqrt(z.to_builtin())), col)


def exp_complex(z: Complex, col: int) -> Complex:
    try:
        return require_finite(Complex.from_builtin(cmath.exp(z.to_builtin())), col)
    except OverflowError as exc:
        raise CalcError(f"exp overflow: {exc}", col) from exc


def ln_complex(z: Complex, col: int) -> Complex:
    if z.re == 0.0 and z.im == 0.0:
        raise CalcError("ln domain error: input cannot be zero", col)
    return require_finite(Complex.from_builtin(cmath.log(z.to_builtin())), col)


def log10_complex(z: Complex, col: int) -> Complex:
    if z.re == 0.0 and z.im == 0.0:
        raise CalcError("log10 domain error: input cannot be zero", col)
    return require_finite(ln_complex(z, col) / Complex.real(math.log(10.0)), col)


def pow_complex(base: Complex, exp: Complex, col: int) -> Complex:
    if base.re == 0.0 and base.im == 0.0:
        if exp.re == 0.0 and exp.im == 0.0:
            return Complex.real(1.0)
        if exp.re < 0.0 or (exp.re == 0.0 and exp.im != 0.0):
            raise CalcError("0 cannot be raised to a negative or imaginary power", col)
        return Complex.real(0.0)
    try:
        if base.is_real and exp.is_real:
            if base.re > 0.0 or exp.re.is_integer():
                return require_finite(Complex.real(math.pow(base.re, exp.re)), col)
        z = cmath.exp(exp.to_builtin() * cmath.log(base.to_builtin()))
        return require_finite(Complex.from_builtin(z), col)
    except (OverflowError, ValueError) as exc:
        raise CalcError(f"power error: {exc}", col) from exc


def format_real(value: float, precision: int = DEFAULT_PRECISION) -> str:
    """Format a finite float according to the canonical calcus rules."""
    if not math.isfinite(value):
        raise CalcError("non-finite result")
    x = snap_zero(value)
    if x == 0.0:
        return "0"
    ax = abs(x)
    if 1e-6 <= ax < 1e12:
        text = f"{x:.{precision}f}"
        if "." in text:
            text = text.rstrip("0").rstrip(".")
        return "0" if text == "-0" else text
    text = f"{x:.{precision}e}"
    mantissa, exp = text.split("e")
    if "." in mantissa:
        mantissa = mantissa.rstrip("0").rstrip(".")
    sign = "-" if exp.startswith("-") else ""
    digits = exp[1:].lstrip("0") or "0"
    return f"{mantissa}e{sign}{digits}"


def format_complex(value: Complex, precision: int = DEFAULT_PRECISION) -> str:
    """Format a complex value according to the canonical Stage 4 rules."""
    require_finite(value)
    z = value.snapped()
    if z.im == 0.0:
        return format_real(z.re, precision)
    if z.re == 0.0:
        if abs(z.im - 1.0) < ZERO_SNAP:
            return "i"
        if abs(z.im + 1.0) < ZERO_SNAP:
            return "-i"
        return f"{format_real(z.im, precision)}i"
    sign = "+" if z.im > 0.0 else "-"
    aim = abs(z.im)
    mag = "i" if abs(aim - 1.0) < ZERO_SNAP else f"{format_real(aim, precision)}i"
    return f"{format_real(z.re, precision)} {sign} {mag}"


class Parser:
    """Recursive-descent parser building an explicit AST."""

    def __init__(self, tokens: list[Token]) -> None:
        self._tokens = tokens
        self._pos = 0

    def _peek(self) -> Token:
        return self._tokens[self._pos]

    def _advance(self) -> Token:
        tok = self._tokens[self._pos]
        self._pos += 1
        return tok

    def parse_all(self) -> Expr:
        if self._peek().kind == TokenKind.EOF:
            raise CalcError("empty expression", self._peek().col)
        expr = self._parse_expr()
        tok = self._peek()
        if tok.kind != TokenKind.EOF:
            raise CalcError(f"unexpected token {tok.text!r}", tok.col)
        return expr

    def _parse_expr(self) -> Expr:
        left = self._parse_term()
        while self._peek().kind in (TokenKind.PLUS, TokenKind.MINUS):
            op = self._advance()
            right = self._parse_term()
            left = BinaryOp(op.text, left, right, op.col)
        return left

    def _parse_term(self) -> Expr:
        left = self._parse_unary()
        while self._peek().kind in (TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT):
            op = self._advance()
            right = self._parse_unary()
            left = BinaryOp(op.text, left, right, op.col)
        return left

    def _parse_unary(self) -> Expr:
        tok = self._peek()
        if tok.kind in (TokenKind.PLUS, TokenKind.MINUS):
            self._advance()
            return UnaryOp(tok.text, self._parse_unary(), tok.col)
        return self._parse_power()

    def _parse_power(self) -> Expr:
        base = self._parse_primary()
        if self._peek().kind == TokenKind.CARET:
            op = self._advance()
            exponent = self._parse_unary()
            return BinaryOp(op.text, base, exponent, op.col)
        return base

    def _parse_call_args(self) -> tuple[Expr, ...]:
        self._advance()  # '('
        args: list[Expr] = []
        if self._peek().kind == TokenKind.RPAREN:
            self._advance()
            return ()
        while True:
            args.append(self._parse_expr())
            tok = self._peek()
            if tok.kind == TokenKind.COMMA:
                self._advance()
                continue
            if tok.kind == TokenKind.RPAREN:
                self._advance()
                return tuple(args)
            raise CalcError("expected ',' or ')' in function call", tok.col)

    def _parse_primary(self) -> Expr:
        tok = self._peek()
        if tok.kind == TokenKind.NUMBER:
            self._advance()
            val = float(tok.text)
            if not math.isfinite(val):
                raise CalcError("non-finite number literal", tok.col)
            return NumberLit(val, tok.col)
        if tok.kind == TokenKind.IMAG:
            self._advance()
            val = float(tok.text)
            if not math.isfinite(val):
                raise CalcError("non-finite imaginary literal", tok.col)
            return ImagLit(val, tok.col)
        if tok.kind == TokenKind.IDENT:
            self._advance()
            if self._peek().kind == TokenKind.LPAREN:
                return CallExpr(tok.text, self._parse_call_args(), tok.col)
            return IdentRef(tok.text, tok.col)
        if tok.kind == TokenKind.LPAREN:
            self._advance()
            expr = self._parse_expr()
            closing = self._peek()
            if closing.kind != TokenKind.RPAREN:
                raise CalcError("unmatched '('; expected ')'", closing.col)
            self._advance()
            return expr
        if tok.kind == TokenKind.EOF:
            raise CalcError("unexpected end of expression", tok.col)
        raise CalcError(f"unexpected token {tok.text!r}", tok.col)


CONSTANTS: dict[str, Complex] = {
    "pi": Complex.real(math.pi),
    "e": Complex.real(math.e),
    "tau": Complex.real(math.tau),
    "i": Complex.imag(1.0),
}

_UNARY_FUNCS = (
    "sqrt",
    "abs",
    "floor",
    "ceil",
    "round",
    "ln",
    "log10",
    "exp",
    "conj",
    "re",
    "im",
    "arg",
)


def _eval_call(expr: CallExpr) -> Complex:
    name = expr.name
    args = [eval_expr(arg) for arg in expr.args]
    if name in _UNARY_FUNCS:
        if len(args) != 1:
            raise CalcError(
                f"function {name!r} expects 1 argument, got {len(args)}",
                expr.col,
            )
        z = args[0].normalized()
        if name == "sqrt":
            return sqrt_complex(z, expr.col)
        if name == "abs":
            return Complex.real(math.hypot(z.re, z.im))
        if name == "floor":
            return Complex.real(float(math.floor(require_real(z, name, expr.col))))
        if name == "ceil":
            return Complex.real(float(math.ceil(require_real(z, name, expr.col))))
        if name == "round":
            return Complex.real(round_half_away(require_real(z, name, expr.col)))
        if name == "ln":
            return ln_complex(z, expr.col)
        if name == "log10":
            return log10_complex(z, expr.col)
        if name == "exp":
            return exp_complex(z, expr.col)
        if name == "conj":
            return Complex(z.re, clear_neg_zero(-z.im))
        if name == "re":
            return Complex.real(z.re)
        if name == "im":
            return Complex.real(z.im)
        return Complex.real(math.atan2(z.im, z.re))

    if name in ("min", "max", "pow"):
        if len(args) != 2:
            raise CalcError(
                f"function {name!r} expects 2 arguments, got {len(args)}",
                expr.col,
            )
        a, b = args
        if name == "min":
            return Complex.real(
                min(require_real(a, name, expr.col), require_real(b, name, expr.col))
            )
        if name == "max":
            return Complex.real(
                max(require_real(a, name, expr.col), require_real(b, name, expr.col))
            )
        return pow_complex(a, b, expr.col)

    raise CalcError(f"unknown function {name!r}", expr.col)


def eval_expr(expr: Expr) -> Complex:
    """Evaluate a Stage 4 AST node."""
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
            val = eval_expr(operand)
            return +val if op == "+" else -val
        case BinaryOp(op=op, left=left, right=right, col=col):
            a = eval_expr(left)
            b = eval_expr(right)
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
        case CallExpr():
            return _eval_call(expr)


def evaluate(expr: str) -> Complex:
    """Evaluate a Stage 4 expression."""
    ast = Parser(Lexer(expr).tokenize()).parse_all()
    return require_finite(eval_expr(ast))


def _extract_expr(argv: list[str]) -> str | None:
    if "--" in argv:
        sep = argv.index("--")
        if sep > 0:
            raise SystemExit(f"error: unknown option {argv[0]!r}")
        parts = argv[sep + 1 :]
    else:
        for arg in argv:
            if arg.startswith("-") and len(arg) > 1 and arg[1] not in "0123456789.":
                raise SystemExit(f"error: unknown option {arg!r}")
        parts = argv
    if not parts:
        return None
    return " ".join(parts)


def main(argv: list[str] | None = None) -> int:
    args = sys.argv[1:] if argv is None else argv
    try:
        expr = _extract_expr(args)
    except SystemExit as exc:
        print(exc, file=sys.stderr)
        return 2
    if expr is None:
        print("usage: calcus [--] <expr>...", file=sys.stderr)
        return 2
    try:
        result = evaluate(expr)
        print(format_complex(result))
    except CalcError as exc:
        print(exc.format_diagnostic(), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
