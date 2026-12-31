### Diff Summary

**16 files changed**: **-756** deletions, **+1084** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `python/Makefile` | `414B +12B` | -3 | +3 |
| `python/README.md` | `1.1kB +0.8kB` | -4 | +16 |
| `python/calcus.py` | `150B −20kB` | -633 | +2 |
| `python/calcus/__init__.py` | `added, +416B` | -0 | +19 |
| `python/calcus/ast_nodes.py` | `added, +0.8kB` | -0 | +48 |
| `python/calcus/cli.py` | `added, +3.3kB` | -0 | +103 |
| `python/calcus/errors.py` | `added, +0.6kB` | -0 | +18 |
| `python/calcus/evaluator.py` | `added, +6kB` | -0 | +158 |
| `python/calcus/formatter.py` | `added, +2.2kB` | -0 | +64 |
| `python/calcus/lexer.py` | `added, +3.9kB` | -0 | +130 |
| `python/calcus/math_ops.py` | `added, +4.4kB` | -0 | +129 |
| `python/calcus/parser.py` | `added, +4kB` | -0 | +114 |
| `python/calcus/value.py` | `added, +2.9kB` | -0 | +97 |
| `python/test_calcus.py` | `deleted, −4.7kB` | -116 | +0 |
| `python/tests/__init__.py` | `added, +37B` | -0 | +1 |
| `python/tests/test_calcus.py` | `added, +7kB` | -0 | +182 |

<details open>
<summary><b>python/Makefile</b> <code>(414B +12B: -3 +3)</code></summary>

```diff
@@ -5,15 +5,15 @@
 
 all: lint
 
 lint:
-	$(PYTHON) -W error -m py_compile calcus.py test_calcus.py
+	$(PYTHON) -W error -m py_compile calcus.py calcus/*.py tests/*.py
 
 unit:
-	$(PYTHON) -W error -m unittest discover -s . -p 'test_*.py' -v
+	$(PYTHON) -W error -m unittest discover -s tests -p 'test_*.py' -v
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 5 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>python/README.md</b> <code>(1.1kB +0.8kB: -4 +16)</code></summary>

```diff
@@ -1,13 +1,25 @@
 # calcus (Python)
 
-Standard-library Python 3 implementation of `calcus` following `../SPEC.md`.
+Modular standard-library Python 3 implementation of `calcus` following `../SPEC.md`.
+
+## Layout
+
+- `calcus.py` — Thin executable entry point delegating to `calcus.cli.main`.
+- `calcus/cli.py` — CLI flag parser (`--deg`, `--precision`, `--json`, `--help`, `--version`) and exit-code routing.
+- `calcus/errors.py` — `CalcError` diagnostic formatter with optional 1-based UTF-8 byte columns.
+- `calcus/value.py` — Immutable `Complex` value class and negative-zero/zero-snap normalization.
+- `calcus/lexer.py` — Tokenizer with 1-based UTF-8 byte-column spans and imaginary literals.
+- `calcus/ast_nodes.py` — Frozen dataclass AST nodes.
+- `calcus/parser.py` — Recursive-descent AST builder.
+- `calcus/math_ops.py` — Complex arithmetic, elementary, trigonometric, and hyperbolic math.
+- `calcus/evaluator.py` — Built-in function dispatch table and AST evaluator.
+- `calcus/formatter.py` — Canonical real, complex, and RFC-8259 JSON formatting.
+- `tests/test_calcus.py` — Complementary `unittest` suite.
 
 ## Test
 
 ```sh
 make test
 ```
 
-Stage: **4** — Full `Complex` value model, imaginary literals, principal-branch
-complex elementary functions (`sqrt`, `abs`, `exp`, `ln`, `log10`, `^`),
-`conj`/`re`/`im`/`arg`, and canonical complex formatting.
+Stage: **5** — Complete specification with modular package architecture.
```

</details>

<details open>
<summary><b>python/calcus.py</b> <code>(150B −20kB: -633 +2)</code></summary>

```diff
@@ -1,638 +1,7 @@
 #!/usr/bin/env python3
-"""calcus - command-line arithmetic calculator (Stage 4)."""
-
-from __future__ import annotations
-
-import cmath
-import math
-import sys
-from dataclasses import dataclass
-from enum import Enum, auto
-
-ZERO_SNAP = 1e-12
-DEFAULT_PRECISION = 9
-
-
-class CalcError(Exception):
-    """Lexical, syntax, or runtime evaluation error."""
-
-    def __init__(self, message: str, col: int | None = None) -> None:
-        super().__init__(message)
-        self.message = message
-        self.col = col
-
-    def format_diagnostic(self) -> str:
-        if self.col is not None:
-            return f"error[col {self.col}]: {self.message}"
-        return f"error: {self.message}"
-
-
-def clear_neg_zero(x: float) -> float:
-    """Normalize -0.0 to +0.0 without altering small non-zero values."""
-    return 0.0 if x == 0.0 else x
-
-
-def snap_zero(x: float) -> float:
-    """Snap residual floating-point noise and -0.0 to exact +0.0."""
-    return 0.0 if abs(x) < ZERO_SNAP else x
-
-
-@dataclass(frozen=True, slots=True)
-class Complex:
-    """Immutable IEEE-754 complex value with branch-cut normalization."""
-
-    re: float
-    im: float = 0.0
-
-    @classmethod
-    def real(cls, x: float) -> Complex:
-        return cls(clear_neg_zero(x), 0.0)
-
-    @classmethod
-    def imag(cls, y: float) -> Complex:
-        return cls(0.0, clear_neg_zero(y))
-
-    @classmethod
-    def from_builtin(cls, z: complex) -> Complex:
-        return cls(clear_neg_zero(z.real), clear_neg_zero(z.imag))
-
-    @property
-    def is_real(self) -> bool:
-        return abs(self.im) < ZERO_SNAP
-
-    def normalized(self) -> Complex:
-        return Complex(clear_neg_zero(self.re), clear_neg_zero(self.im))
-
-    def snapped(self) -> Complex:
-        return Complex(snap_zero(self.re), snap_zero(self.im))
-
-    def to_builtin(self) -> complex:
-        n = self.normalized()
-        return complex(n.re, n.im)
-
-    def __pos__(self) -> Complex:
-        return self.normalized()
-
-    def __neg__(self) -> Complex:
-        return Complex(clear_neg_zero(-self.re), clear_neg_zero(-self.im))
-
-    def __add__(self, other: Complex) -> Complex:
-        return Complex(
-            clear_neg_zero(self.re + other.re),
-            clear_neg_zero(self.im + other.im),
-        )
-
-    def __sub__(self, other: Complex) -> Complex:
-        return Complex(
-            clear_neg_zero(self.re - other.re),
-            clear_neg_zero(self.im - other.im),
-        )
-
-    def __mul__(self, other: Complex) -> Complex:
-        re = self.re * other.re - self.im * other.im
-        im = self.re * other.im + self.im * other.re
-        return Complex(clear_neg_zero(re), clear_neg_zero(im))
-
-    def __truediv__(self, other: Complex) -> Complex:
-        if other.re == 0.0 and other.im == 0.0:
-            raise ZeroDivisionError("division by zero")
-        z = self.to_builtin() / other.to_builtin()
-        return Complex.from_builtin(z)
-
-
-def require_finite(value: Complex, col: int | None = None) -> Complex:
-    if not (math.isfinite(value.re) and math.isfinite(value.im)):
-        raise CalcError("non-finite result", col)
-    return value.normalized()
-
-
-def require_real(value: Complex, op_name: str, col: int | None = None) -> float:
-    require_finite(value, col)
-    if not value.is_real:
-        raise CalcError(f"{op_name} requires a real value", col)
-    return clear_neg_zero(value.re)
-
-
-class TokenKind(Enum):
-    NUMBER = auto()
-    IMAG = auto()
-    IDENT = auto()
-    PLUS = auto()
-    MINUS = auto()
-    STAR = auto()
-    SLASH = auto()
-    PERCENT = auto()
-    CARET = auto()
-    LPAREN = auto()
-    RPAREN = auto()
-    COMMA = auto()
-    EOF = auto()
-
-
-@dataclass(frozen=True, slots=True)
-class Token:
-    kind: TokenKind
-    text: str
-    col: int
-
-
-_SINGLE_CHAR_TOKENS = {
-    "+": TokenKind.PLUS,
-    "-": TokenKind.MINUS,
-    "*": TokenKind.STAR,
-    "/": TokenKind.SLASH,
-    "%": TokenKind.PERCENT,
-    "^": TokenKind.CARET,
-    "(": TokenKind.LPAREN,
-    ")": TokenKind.RPAREN,
-    ",": TokenKind.COMMA,
-}
-
-
-def _is_ident_start(ch: str) -> bool:
-    return ch.isascii() and (ch.isalpha() or ch == "_")
-
-
-def _is_ident_cont(ch: str) -> bool:
-    return ch.isascii() and (ch.isalnum() or ch == "_")
-
-
-class Lexer:
-    """Tokenizer reporting 1-based UTF-8 byte columns and imaginary literals."""
-
-    def __init__(self, text: str) -> None:
-        self._text = text
-        self._pos = 0
-        self._byte_col = 1
-
-    def _advance(self) -> str:
-        ch = self._text[self._pos]
-        self._pos += 1
-        self._byte_col += len(ch.encode("utf-8"))
-        return ch
-
-    def _skip_ws(self) -> None:
-        while self._pos < len(self._text) and self._text[self._pos] in " \t\n\r":
-            self._advance()
-
-    def _scan_number(self, col: int) -> Token:
-        start = self._pos
-        saw_digits = False
-        while (
-            self._pos < len(self._text)
-            and self._text[self._pos].isascii()
-            and self._text[self._pos].isdigit()
-        ):
-            saw_digits = True
-            self._advance()
-        if self._pos < len(self._text) and self._text[self._pos] == ".":
-            self._advance()
-            while (
-                self._pos < len(self._text)
-                and self._text[self._pos].isascii()
-                and self._text[self._pos].isdigit()
-            ):
-                saw_digits = True
-                self._advance()
-        if not saw_digits:
-            raise CalcError("invalid number literal", col)
-        if self._pos < len(self._text) and self._text[self._pos] in "eE":
-            self._advance()
-            if self._pos < len(self._text) and self._text[self._pos] in "+-":
-                self._advance()
-            exp_start = self._pos
-            while (
-                self._pos < len(self._text)
-                and self._text[self._pos].isascii()
-                and self._text[self._pos].isdigit()
-            ):
-                self._advance()
-            if self._pos == exp_start:
-                raise CalcError("invalid exponent in number literal", col)
-        if self._pos < len(self._text) and self._text[self._pos] == "i":
-            next_pos = self._pos + 1
-            if next_pos >= len(self._text) or not _is_ident_cont(self._text[next_pos]):
-                num_text = self._text[start : self._pos]
-                self._advance()
-                return Token(TokenKind.IMAG, num_text, col)
-        return Token(TokenKind.NUMBER, self._text[start : self._pos], col)
-
-    def _scan_ident(self, col: int) -> Token:
-        start = self._pos
-        while self._pos < len(self._text) and _is_ident_cont(self._text[self._pos]):
-            self._advance()
-        return Token(TokenKind.IDENT, self._text[start : self._pos], col)
-
-    def tokenize(self) -> list[Token]:
-        tokens: list[Token] = []
-        while True:
-            self._skip_ws()
-            if self._pos >= len(self._text):
-                tokens.append(Token(TokenKind.EOF, "", self._byte_col))
-                return tokens
-            col = self._byte_col
-            ch = self._text[self._pos]
-            if (ch.isascii() and ch.isdigit()) or ch == ".":
-                tokens.append(self._scan_number(col))
-            elif _is_ident_start(ch):
-                tokens.append(self._scan_ident(col))
-            elif (kind := _SINGLE_CHAR_TOKENS.get(ch)) is not None:
-                self._advance()
-                tokens.append(Token(kind, ch, col))
-            else:
-                raise CalcError(f"unexpected character {ch!r}", col)
-
-
-@dataclass(frozen=True, slots=True)
-class NumberLit:
-    value: float
-    col: int
-
-
-@dataclass(frozen=True, slots=True)
-class ImagLit:
-    value: float
-    col: int
-
-
-@dataclass(frozen=True, slots=True)
-class IdentRef:
-    name: str
-    col: int
-
-
-@dataclass(frozen=True, slots=True)
-class UnaryOp:
-    op: str
-    operand: Expr
-    col: int
-
-
-@dataclass(frozen=True, slots=True)
-class BinaryOp:
-    op: str
-    left: Expr
-    right: Expr
-    col: int
-
-
-@dataclass(frozen=True, slots=True)
-class CallExpr:
-    name: str
-    args: tuple[Expr, ...]
-    col: int
-
-
-type Expr = NumberLit | ImagLit | IdentRef | UnaryOp | BinaryOp | CallExpr
-
-
-def round_half_away(x: float) -> float:
-    """Round to nearest integer, breaking half ties away from zero."""
-    return math.floor(x + 0.5) if x >= 0.0 else math.ceil(x - 0.5)
-
-
-def sqrt_complex(z: Complex, col: int) -> Complex:
-    if z.is_real and z.re >= 0.0:
-        return Complex.real(math.sqrt(z.re))
-    return require_finite(Complex.from_builtin(cmath.sqrt(z.to_builtin())), col)
-
-
-def exp_complex(z: Complex, col: int) -> Complex:
-    try:
-        return require_finite(Complex.from_builtin(cmath.exp(z.to_builtin())), col)
-    except OverflowError as exc:
-        raise CalcError(f"exp overflow: {exc}", col) from exc
-
-
-def ln_complex(z: Complex, col: int) -> Complex:
-    if z.re == 0.0 and z.im == 0.0:
-        raise CalcError("ln domain error: input cannot be zero", col)
-    return require_finite(Complex.from_builtin(cmath.log(z.to_builtin())), col)
-
-
-def log10_complex(z: Complex, col: int) -> Complex:
-    if z.re == 0.0 and z.im == 0.0:
-        raise CalcError("log10 domain error: input cannot be zero", col)
-    return require_finite(ln_complex(z, col) / Complex.real(math.log(10.0)), col)
-
-
-def pow_complex(base: Complex, exp: Complex, col: int) -> Complex:
-    if base.re == 0.0 and base.im == 0.0:
-        if exp.re == 0.0 and exp.im == 0.0:
-            return Complex.real(1.0)
-        if exp.re < 0.0 or (exp.re == 0.0 and exp.im != 0.0):
-            raise CalcError("0 cannot be raised to a negative or imaginary power", col)
-        return Complex.real(0.0)
-    try:
-        if base.is_real and exp.is_real:
-            if base.re > 0.0 or exp.re.is_integer():
-                return require_finite(Complex.real(math.pow(base.re, exp.re)), col)
-        z = cmath.exp(exp.to_builtin() * cmath.log(base.to_builtin()))
-        return require_finite(Complex.from_builtin(z), col)
-    except (OverflowError, ValueError) as exc:
-        raise CalcError(f"power error: {exc}", col) from exc
-
-
-def format_real(value: float, precision: int = DEFAULT_PRECISION) -> str:
-    """Format a finite float according to the canonical calcus rules."""
-    if not math.isfinite(value):
-        raise CalcError("non-finite result")
-    x = snap_zero(value)
-    if x == 0.0:
-        return "0"
-    ax = abs(x)
-    if 1e-6 <= ax < 1e12:
-        text = f"{x:.{precision}f}"
-        if "." in text:
-            text = text.rstrip("0").rstrip(".")
-        return "0" if text == "-0" else text
-    text = f"{x:.{precision}e}"
-    mantissa, exp = text.split("e")
-    if "." in mantissa:
-        mantissa = mantissa.rstrip("0").rstrip(".")
-    sign = "-" if exp.startswith("-") else ""
-    digits = exp[1:].lstrip("0") or "0"
-    return f"{mantissa}e{sign}{digits}"
-
-
-def format_complex(value: Complex, precision: int = DEFAULT_PRECISION) -> str:
-    """Format a complex value according to the canonical Stage 4 rules."""
-    require_finite(value)
-    z = value.snapped()
-    if z.im == 0.0:
-        return format_real(z.re, precision)
-    if z.re == 0.0:
-        if abs(z.im - 1.0) < ZERO_SNAP:
-            return "i"
-        if abs(z.im + 1.0) < ZERO_SNAP:
-            return "-i"
-        return f"{format_real(z.im, precision)}i"
-    sign = "+" if z.im > 0.0 else "-"
-    aim = abs(z.im)
-    mag = "i" if abs(aim - 1.0) < ZERO_SNAP else f"{format_real(aim, precision)}i"
-    return f"{format_real(z.re, precision)} {sign} {mag}"
-
-
-class Parser:
-    """Recursive-descent parser building an explicit AST."""
-
-    def __init__(self, tokens: list[Token]) -> None:
-        self._tokens = tokens
-        self._pos = 0
-
-    def _peek(self) -> Token:
-        return self._tokens[self._pos]
-
-    def _advance(self) -> Token:
-        tok = self._tokens[self._pos]
-        self._pos += 1
-        return tok
-
-    def parse_all(self) -> Expr:
-        if self._peek().kind == TokenKind.EOF:
-            raise CalcError("empty expression", self._peek().col)
-        expr = self._parse_expr()
-        tok = self._peek()
-        if tok.kind != TokenKind.EOF:
-            raise CalcError(f"unexpected token {tok.text!r}", tok.col)
-        return expr
-
-    def _parse_expr(self) -> Expr:
-        left = self._parse_term()
-        while self._peek().kind in (TokenKind.PLUS, TokenKind.MINUS):
-            op = self._advance()
-            right = self._parse_term()
-            left = BinaryOp(op.text, left, right, op.col)
-        return left
-
-    def _parse_term(self) -> Expr:
-        left = self._parse_unary()
-        while self._peek().kind in (TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT):
-            op = self._advance()
-            right = self._parse_unary()
-            left = BinaryOp(op.text, left, right, op.col)
-        return left
-
-    def _parse_unary(self) -> Expr:
-        tok = self._peek()
-        if tok.kind in (TokenKind.PLUS, TokenKind.MINUS):
-            self._advance()
-            return UnaryOp(tok.text, self._parse_unary(), tok.col)
-        return self._parse_power()
-
-    def _parse_power(self) -> Expr:
-        base = self._parse_primary()
-        if self._peek().kind == TokenKind.CARET:
-            op = self._advance()
-            exponent = self._parse_unary()
-            return BinaryOp(op.text, base, exponent, op.col)
-        return base
-
-    def _parse_call_args(self) -> tuple[Expr, ...]:
-        self._advance()  # '('
-        args: list[Expr] = []
-        if self._peek().kind == TokenKind.RPAREN:
-            self._advance()
-            return ()
-        while True:
-            args.append(self._parse_expr())
-            tok = self._peek()
-            if tok.kind == TokenKind.COMMA:
-                self._advance()
-                continue
-            if tok.kind == TokenKind.RPAREN:
-                self._advance()
-                return tuple(args)
-            raise CalcError("expected ',' or ')' in function call", tok.col)
-
-    def _parse_primary(self) -> Expr:
-        tok = self._peek()
-        if tok.kind == TokenKind.NUMBER:
-            self._advance()
-            val = float(tok.text)
-            if not math.isfinite(val):
-                raise CalcError("non-finite number literal", tok.col)
-            return NumberLit(val, tok.col)
-        if tok.kind == TokenKind.IMAG:
-            self._advance()
-            val = float(tok.text)
-            if not math.isfinite(val):
-                raise CalcError("non-finite imaginary literal", tok.col)
-            return ImagLit(val, tok.col)
-        if tok.kind == TokenKind.IDENT:
-            self._advance()
-            if self._peek().kind == TokenKind.LPAREN:
-                return CallExpr(tok.text, self._parse_call_args(), tok.col)
-            return IdentRef(tok.text, tok.col)
-        if tok.kind == TokenKind.LPAREN:
-            self._advance()
-            expr = self._parse_expr()
-            closing = self._peek()
-            if closing.kind != TokenKind.RPAREN:
-                raise CalcError("unmatched '('; expected ')'", closing.col)
-            self._advance()
-            return expr
-        if tok.kind == TokenKind.EOF:
-            raise CalcError("unexpected end of expression", tok.col)
-        raise CalcError(f"unexpected token {tok.text!r}", tok.col)
-
-
-CONSTANTS: dict[str, Complex] = {
-    "pi": Complex.real(math.pi),
-    "e": Complex.real(math.e),
-    "tau": Complex.real(math.tau),
-    "i": Complex.imag(1.0),
-}
-
-_UNARY_FUNCS = (
-    "sqrt",
-    "abs",
-    "floor",
-    "ceil",
-    "round",
-    "ln",
-    "log10",
-    "exp",
-    "conj",
-    "re",
-    "im",
-    "arg",
-)
-
-
-def _eval_call(expr: CallExpr) -> Complex:
-    name = expr.name
-    args = [eval_expr(arg) for arg in expr.args]
-    if name in _UNARY_FUNCS:
-        if len(args) != 1:
-            raise CalcError(
-                f"function {name!r} expects 1 argument, got {len(args)}",
-                expr.col,
-            )
-        z = args[0].normalized()
-        if name == "sqrt":
-            return sqrt_complex(z, expr.col)
-        if name == "abs":
-            return Complex.real(math.hypot(z.re, z.im))
-        if name == "floor":
-            return Complex.real(float(math.floor(require_real(z, name, expr.col))))
-        if name == "ceil":
-            return Complex.real(float(math.ceil(require_real(z, name, expr.col))))
-        if name == "round":
-            return Complex.real(round_half_away(require_real(z, name, expr.col)))
-        if name == "ln":
-            return ln_complex(z, expr.col)
-        if name == "log10":
-            return log10_complex(z, expr.col)
-        if name == "exp":
-            return exp_complex(z, expr.col)
-        if name == "conj":
-            return Complex(z.re, clear_neg_zero(-z.im))
-        if name == "re":
-            return Complex.real(z.re)
-        if name == "im":
-            return Complex.real(z.im)
-        return Complex.real(math.atan2(z.im, z.re))
-
-    if name in ("min", "max", "pow"):
-        if len(args) != 2:
-            raise CalcError(
-                f"function {name!r} expects 2 arguments, got {len(args)}",
-                expr.col,
-            )
-        a, b = args
-        if name == "min":
-            return Complex.real(
-                min(require_real(a, name, expr.col), require_real(b, name, expr.col))
-            )
-        if name == "max":
-            return Complex.real(
-                max(require_real(a, name, expr.col), require_real(b, name, expr.col))
-            )
-        return pow_complex(a, b, expr.col)
-
-    raise CalcError(f"unknown function {name!r}", expr.col)
-
-
-def eval_expr(expr: Expr) -> Complex:
-    """Evaluate a Stage 4 AST node."""
-    match expr:
-        case NumberLit(value=value):
-            return Complex.real(value)
-        case ImagLit(value=value):
-            return Complex.imag(value)
-        case IdentRef(name=name, col=col):
-            if (val := CONSTANTS.get(name)) is not None:
-                return val
-            raise CalcError(f"unknown identifier {name!r}", col)
-        case UnaryOp(op=op, operand=operand):
-            val = eval_expr(operand)
-            return +val if op == "+" else -val
-        case BinaryOp(op=op, left=left, right=right, col=col):
-            a = eval_expr(left)
-            b = eval_expr(right)
-            if op == "+":
-                return require_finite(a + b, col)
-            if op == "-":
-                return require_finite(a - b, col)
-            if op == "*":
-                return require_finite(a * b, col)
-            if op == "/":
-                try:
-                    return require_finite(a / b, col)
-                except ZeroDivisionError as exc:
-                    raise CalcError("division by zero", col) from exc
-            if op == "%":
-                ra = require_real(a, "%", col)
-                rb = require_real(b, "%", col)
-                if rb == 0.0:
-                    raise CalcError("modulo by zero", col)
-                return require_finite(Complex.real(math.fmod(ra, rb)), col)
-            return pow_complex(a, b, col)
-        case CallExpr():
-            return _eval_call(expr)
-
-
-def evaluate(expr: str) -> Complex:
-    """Evaluate a Stage 4 expression."""
-    ast = Parser(Lexer(expr).tokenize()).parse_all()
-    return require_finite(eval_expr(ast))
-
-
-def _extract_expr(argv: list[str]) -> str | None:
-    if "--" in argv:
-        sep = argv.index("--")
-        if sep > 0:
-            raise SystemExit(f"error: unknown option {argv[0]!r}")
-        parts = argv[sep + 1 :]
-    else:
-        for arg in argv:
-            if arg.startswith("-") and len(arg) > 1 and arg[1] not in "0123456789.":
-                raise SystemExit(f"error: unknown option {arg!r}")
-        parts = argv
-    if not parts:
-        return None
-    return " ".join(parts)
-
-
-def main(argv: list[str] | None = None) -> int:
-    args = sys.argv[1:] if argv is None else argv
-    try:
-        expr = _extract_expr(args)
-    except SystemExit as exc:
-        print(exc, file=sys.stderr)
-        return 2
-    if expr is None:
-        print("usage: calcus [--] <expr>...", file=sys.stderr)
-        return 2
-    try:
-        result = evaluate(expr)
-        print(format_complex(result))
-    except CalcError as exc:
-        print(exc.format_diagnostic(), file=sys.stderr)
-        return 1
-    return 0
+"""Executable entry point for calcus."""
 
+from calcus.cli import main
 
 if __name__ == "__main__":
     raise SystemExit(main())
```

</details>

<details open>
<summary><b>python/calcus/__init__.py</b> <code>(added, +416B: -0 +19)</code></summary>

```diff
@@ -1,0 +1,19 @@
+"""calcus - standard-library arithmetic and scientific expression calculator."""
+
+from .errors import CalcError
+from .evaluator import Options, evaluate
+from .formatter import format_complex, format_json, format_real
+from .value import Complex
+
+VERSION = "0.1.0"
+
+__all__ = [
+    "CalcError",
+    "Complex",
+    "Options",
+    "VERSION",
+    "evaluate",
+    "format_complex",
+    "format_json",
+    "format_real",
+]
```

</details>

<details open>
<summary><b>python/calcus/ast_nodes.py</b> <code>(added, +0.8kB: -0 +48)</code></summary>

```diff
@@ -1,0 +1,48 @@
+"""Immutable AST node definitions for parsed calcus expressions."""
+
+from __future__ import annotations
+
+from dataclasses import dataclass
+
+
+@dataclass(frozen=True, slots=True)
+class NumberLit:
+    value: float
+    col: int
+
+
+@dataclass(frozen=True, slots=True)
+class ImagLit:
+    value: float
+    col: int
+
+
+@dataclass(frozen=True, slots=True)
+class IdentRef:
+    name: str
+    col: int
+
+
+@dataclass(frozen=True, slots=True)
+class UnaryOp:
+    op: str
+    operand: Expr
+    col: int
+
+
+@dataclass(frozen=True, slots=True)
+class BinaryOp:
+    op: str
+    left: Expr
+    right: Expr
+    col: int
+
+
+@dataclass(frozen=True, slots=True)
+class CallExpr:
+    name: str
+    args: tuple[Expr, ...]
+    col: int
+
+
+type Expr = NumberLit | ImagLit | IdentRef | UnaryOp | BinaryOp | CallExpr
```

</details>

<details open>
<summary><b>python/calcus/cli.py</b> <code>(added, +3.3kB: -0 +103)</code></summary>

```diff
@@ -1,0 +1,103 @@
+"""Command-line interface and exit-code routing for calcus."""
+
+from __future__ import annotations
+
+import sys
+
+from . import VERSION
+from .errors import CalcError
+from .evaluator import Options, evaluate
+from .formatter import DEFAULT_PRECISION, format_complex, format_json
+
+USAGE = """\
+usage: calcus [OPTIONS] [--] <EXPR>...
+
+options:
+  --deg              Use degrees for real trig inputs and inverse/arg outputs
+  --precision <N>    Decimal precision in 0..=15 (default 9)
+  --json             Emit a single-line JSON object
+  --help, -h         Print this help text and exit
+  --version, -V      Print version information and exit"""
+
+
+def _parse_precision(raw: str) -> int:
+    try:
+        value = int(raw, 10)
+    except ValueError as exc:
+        raise ValueError(f"invalid precision {raw!r}: expected integer 0..=15") from exc
+    if not 0 <= value <= 15:
+        raise ValueError(f"precision {value} out of range: expected 0..=15")
+    return value
+
+
+def parse_cli_args(argv: list[str]) -> tuple[Options, str | None, str | None]:
+    """Parse CLI arguments.
+
+    Returns `(options, expr_or_none, immediate_stdout_message)`. Raises
+    `ValueError` for CLI usage errors (exit code 2).
+    """
+    deg = False
+    precision = DEFAULT_PRECISION
+    json_output = False
+    parts: list[str] = []
+    i = 0
+    while i < len(argv):
+        arg = argv[i]
+        if arg == "--":
+            parts.extend(argv[i + 1 :])
+            break
+        if arg in ("--help", "-h"):
+            return Options(deg, precision, json_output), None, USAGE
+        if arg in ("--version", "-V"):
+            return Options(deg, precision, json_output), None, f"calcus {VERSION}"
+        if arg == "--deg":
+            deg = True
+        elif arg == "--json":
+            json_output = True
+        elif arg == "--precision":
+            if i + 1 >= len(argv):
+                raise ValueError("missing value for --precision")
+            i += 1
+            precision = _parse_precision(argv[i])
+        elif arg.startswith("--precision="):
+            precision = _parse_precision(arg.split("=", 1)[1])
+        elif arg.startswith("-") and len(arg) > 1 and arg[1] not in "0123456789.":
+            raise ValueError(f"unknown option {arg!r}")
+        else:
+            parts.append(arg)
+        i += 1
+
+    options = Options(deg=deg, precision=precision, json_output=json_output)
+    if not parts:
+        return options, None, None
+    return options, " ".join(parts), None
+
+
+def run(argv: list[str]) -> int:
+    """Execute calcus for `argv` and return its process exit code."""
+    try:
+        options, expr, message = parse_cli_args(argv)
+    except ValueError as exc:
+        print(f"error: {exc}", file=sys.stderr)
+        return 2
+    if message is not None:
+        print(message)
+        return 0
+    if expr is None:
+        print(USAGE, file=sys.stderr)
+        return 2
+    try:
+        result = evaluate(expr, options)
+        if options.json_output:
+            print(format_json(expr, result, options.precision))
+        else:
+            print(format_complex(result, options.precision))
+    except CalcError as exc:
+        print(exc.format_diagnostic(), file=sys.stderr)
+        return 1
+    return 0
+
+
+def main(argv: list[str] | None = None) -> int:
+    """Process entry point."""
+    return run(sys.argv[1:] if argv is None else argv)
```

</details>

<details open>
<summary><b>python/calcus/errors.py</b> <code>(added, +0.6kB: -0 +18)</code></summary>

```diff
@@ -1,0 +1,18 @@
+"""Diagnostic error type with optional 1-based UTF-8 byte column."""
+
+from __future__ import annotations
+
+
+class CalcError(Exception):
+    """Lexical, syntax, or runtime evaluation error."""
+
+    def __init__(self, message: str, col: int | None = None) -> None:
+        super().__init__(message)
+        self.message = message
+        self.col = col
+
+    def format_diagnostic(self) -> str:
+        """Render the canonical single-line stderr diagnostic."""
+        if self.col is not None:
+            return f"error[col {self.col}]: {self.message}"
+        return f"error: {self.message}"
```

</details>

<details open>
<summary><b>python/calcus/evaluator.py</b> <code>(added, +6kB: -0 +158)</code></summary>

```diff
@@ -1,0 +1,158 @@
+"""AST evaluator and built-in function dispatch table."""
+
+from __future__ import annotations
+
+import math
+from dataclasses import dataclass
+from typing import Callable
+
+from .ast_nodes import BinaryOp, CallExpr, Expr, IdentRef, ImagLit, NumberLit, UnaryOp
+from .errors import CalcError
+from .lexer import Lexer
+from .math_ops import (
+    acos_complex,
+    arg_complex,
+    asin_complex,
+    atan2_real,
+    atan_complex,
+    cos_complex,
+    cosh_complex,
+    exp_complex,
+    ln_complex,
+    log10_complex,
+    pow_complex,
+    round_half_away,
+    sin_complex,
+    sinh_complex,
+    sqrt_complex,
+    tan_complex,
+    tanh_complex,
+)
+from .parser import Parser
+from .value import Complex, clear_neg_zero, require_finite, require_real
+
+type BuiltinFn = Callable[[list[Complex], Options, int], Complex]
+
+
+@dataclass(frozen=True, slots=True)
+class Options:
+    """Evaluation and formatting options supplied by the caller or CLI."""
+
+    deg: bool = False
+    precision: int = 9
+    json_output: bool = False
+
+
+@dataclass(frozen=True, slots=True)
+class BuiltinSpec:
+    """Arity metadata and implementation callback for a built-in function."""
+
+    arity: int
+    func: BuiltinFn
+
+
+CONSTANTS: dict[str, Complex] = {
+    "pi": Complex.real(math.pi),
+    "e": Complex.real(math.e),
+    "tau": Complex.real(math.tau),
+    "i": Complex.imag(1.0),
+}
+
+BUILTINS: dict[str, BuiltinSpec] = {
+    "sqrt": BuiltinSpec(1, lambda a, _o, c: sqrt_complex(a[0], c)),
+    "abs": BuiltinSpec(1, lambda a, _o, _c: Complex.real(math.hypot(a[0].re, a[0].im))),
+    "floor": BuiltinSpec(
+        1, lambda a, _o, c: Complex.real(float(math.floor(require_real(a[0], "floor", c))))
+    ),
+    "ceil": BuiltinSpec(
+        1, lambda a, _o, c: Complex.real(float(math.ceil(require_real(a[0], "ceil", c))))
+    ),
+    "round": BuiltinSpec(
+        1, lambda a, _o, c: Complex.real(round_half_away(require_real(a[0], "round", c)))
+    ),
+    "ln": BuiltinSpec(1, lambda a, _o, c: ln_complex(a[0], c)),
+    "log10": BuiltinSpec(1, lambda a, _o, c: log10_complex(a[0], c)),
+    "exp": BuiltinSpec(1, lambda a, _o, c: exp_complex(a[0], c)),
+    "conj": BuiltinSpec(1, lambda a, _o, _c: Complex(a[0].re, clear_neg_zero(-a[0].im))),
+    "re": BuiltinSpec(1, lambda a, _o, _c: Complex.real(a[0].re)),
+    "im": BuiltinSpec(1, lambda a, _o, _c: Complex.real(a[0].im)),
+    "arg": BuiltinSpec(1, lambda a, o, _c: arg_complex(a[0], o.deg)),
+    "sin": BuiltinSpec(1, lambda a, o, c: sin_complex(a[0], o.deg, c)),
+    "cos": BuiltinSpec(1, lambda a, o, c: cos_complex(a[0], o.deg, c)),
+    "tan": BuiltinSpec(1, lambda a, o, c: tan_complex(a[0], o.deg, c)),
+    "asin": BuiltinSpec(1, lambda a, o, c: asin_complex(a[0], o.deg, c)),
+    "acos": BuiltinSpec(1, lambda a, o, c: acos_complex(a[0], o.deg, c)),
+    "atan": BuiltinSpec(1, lambda a, o, c: atan_complex(a[0], o.deg, c)),
+    "sinh": BuiltinSpec(1, lambda a, _o, c: sinh_complex(a[0], c)),
+    "cosh": BuiltinSpec(1, lambda a, _o, c: cosh_complex(a[0], c)),
+    "tanh": BuiltinSpec(1, lambda a, _o, c: tanh_complex(a[0], c)),
+    "min": BuiltinSpec(
+        2,
+        lambda a, _o, c: Complex.real(
+            min(require_real(a[0], "min", c), require_real(a[1], "min", c))
+        ),
+    ),
+    "max": BuiltinSpec(
+        2,
+        lambda a, _o, c: Complex.real(
+            max(require_real(a[0], "max", c), require_real(a[1], "max", c))
+        ),
+    ),
+    "pow": BuiltinSpec(2, lambda a, _o, c: pow_complex(a[0], a[1], c)),
+    "atan2": BuiltinSpec(2, lambda a, o, c: atan2_real(a[0], a[1], o.deg, c)),
+}
+
+
+def eval_expr(expr: Expr, options: Options) -> Complex:
+    """Evaluate a parsed AST node under `options`."""
+    match expr:
+        case NumberLit(value=value):
+            return Complex.real(value)
+        case ImagLit(value=value):
+            return Complex.imag(value)
+        case IdentRef(name=name, col=col):
+            if (val := CONSTANTS.get(name)) is not None:
+                return val
+            raise CalcError(f"unknown identifier {name!r}", col)
+        case UnaryOp(op=op, operand=operand):
+            val = eval_expr(operand, options)
+            return +val if op == "+" else -val
+        case BinaryOp(op=op, left=left, right=right, col=col):
+            a = eval_expr(left, options)
+            b = eval_expr(right, options)
+            if op == "+":
+                return require_finite(a + b, col)
+            if op == "-":
+                return require_finite(a - b, col)
+            if op == "*":
+                return require_finite(a * b, col)
+            if op == "/":
+                try:
+                    return require_finite(a / b, col)
+                except ZeroDivisionError as exc:
+                    raise CalcError("division by zero", col) from exc
+            if op == "%":
+                ra = require_real(a, "%", col)
+                rb = require_real(b, "%", col)
+                if rb == 0.0:
+                    raise CalcError("modulo by zero", col)
+                return require_finite(Complex.real(math.fmod(ra, rb)), col)
+            return pow_complex(a, b, col)
+        case CallExpr(name=name, args=raw_args, col=col):
+            spec = BUILTINS.get(name)
+            if spec is None:
+                raise CalcError(f"unknown function {name!r}", col)
+            if len(raw_args) != spec.arity:
+                noun = "argument" if spec.arity == 1 else "arguments"
+                raise CalcError(
+                    f"function {name!r} expects {spec.arity} {noun}, got {len(raw_args)}",
+                    col,
+                )
+            args = [eval_expr(arg, options).normalized() for arg in raw_args]
+            return spec.func(args, options, col)
+
+
+def evaluate(expr_text: str, options: Options = Options()) -> Complex:
+    """Lex, parse, and evaluate `expr_text` under `options`."""
+    ast = Parser(Lexer(expr_text).tokenize()).parse_all()
+    return require_finite(eval_expr(ast, options))
```

</details>

<details open>
<summary><b>python/calcus/formatter.py</b> <code>(added, +2.2kB: -0 +64)</code></summary>

```diff
@@ -1,0 +1,64 @@
+"""Canonical real, complex, and RFC-8259 JSON formatting."""
+
+from __future__ import annotations
+
+import json
+import math
+
+from .errors import CalcError
+from .value import ZERO_SNAP, Complex, require_finite, snap_zero
+
+DEFAULT_PRECISION = 9
+
+
+def format_real(value: float, precision: int = DEFAULT_PRECISION) -> str:
+    """Format a finite float according to the canonical calcus rules."""
+    if not math.isfinite(value):
+        raise CalcError("non-finite result")
+    x = snap_zero(value)
+    if x == 0.0:
+        return "0"
+    ax = abs(x)
+    if 1e-6 <= ax < 1e12:
+        text = f"{x:.{precision}f}"
+        if "." in text:
+            text = text.rstrip("0").rstrip(".")
+        return "0" if text == "-0" else text
+    text = f"{x:.{precision}e}"
+    mantissa, exp = text.split("e")
+    if "." in mantissa:
+        mantissa = mantissa.rstrip("0").rstrip(".")
+    sign = "-" if exp.startswith("-") else ""
+    digits = exp[1:].lstrip("0") or "0"
+    return f"{mantissa}e{sign}{digits}"
+
+
+def format_complex(value: Complex, precision: int = DEFAULT_PRECISION) -> str:
+    """Format a complex value according to the canonical calcus rules."""
+    require_finite(value)
+    z = value.snapped()
+    if z.im == 0.0:
+        return format_real(z.re, precision)
+    if z.re == 0.0:
+        if abs(z.im - 1.0) < ZERO_SNAP:
+            return "i"
+        if abs(z.im + 1.0) < ZERO_SNAP:
+            return "-i"
+        return f"{format_real(z.im, precision)}i"
+    sign = "+" if z.im > 0.0 else "-"
+    aim = abs(z.im)
+    mag = "i" if abs(aim - 1.0) < ZERO_SNAP else f"{format_real(aim, precision)}i"
+    return f"{format_real(z.re, precision)} {sign} {mag}"
+
+
+def format_json(expr: str, value: Complex, precision: int = DEFAULT_PRECISION) -> str:
+    """Format an evaluation result as a compact single-line JSON object."""
+    z = require_finite(value).snapped()
+    escaped_expr = json.dumps(expr, ensure_ascii=False)
+    real_num = format_real(z.re, precision)
+    imag_num = format_real(z.im, precision)
+    escaped_fmt = json.dumps(format_complex(z, precision), ensure_ascii=False)
+    return (
+        f'{{"expr":{escaped_expr},"real":{real_num},'
+        f'"imag":{imag_num},"formatted":{escaped_fmt}}}'
+    )
```

</details>

<details open>
<summary><b>python/calcus/lexer.py</b> <code>(added, +3.9kB: -0 +130)</code></summary>

```diff
@@ -1,0 +1,130 @@
+"""Tokenizer with 1-based UTF-8 byte columns and imaginary literals."""
+
+from __future__ import annotations
+
+from dataclasses import dataclass
+from enum import Enum, auto
+
+from .errors import CalcError
+
+
+class TokenKind(Enum):
+    NUMBER = auto()
+    IMAG = auto()
+    IDENT = auto()
+    PLUS = auto()
+    MINUS = auto()
+    STAR = auto()
+    SLASH = auto()
+    PERCENT = auto()
+    CARET = auto()
+    LPAREN = auto()
+    RPAREN = auto()
+    COMMA = auto()
+    EOF = auto()
+
+
+@dataclass(frozen=True, slots=True)
+class Token:
+    kind: TokenKind
+    text: str
+    col: int
+
+
+_SINGLE_CHAR_TOKENS = {
+    "+": TokenKind.PLUS,
+    "-": TokenKind.MINUS,
+    "*": TokenKind.STAR,
+    "/": TokenKind.SLASH,
+    "%": TokenKind.PERCENT,
+    "^": TokenKind.CARET,
+    "(": TokenKind.LPAREN,
+    ")": TokenKind.RPAREN,
+    ",": TokenKind.COMMA,
+}
+
+
+def _is_ident_start(ch: str) -> bool:
+    return ch.isascii() and (ch.isalpha() or ch == "_")
+
+
+def _is_ident_cont(ch: str) -> bool:
+    return ch.isascii() and (ch.isalnum() or ch == "_")
+
+
+class Lexer:
+    """Stream-free expression lexer producing a token list ending in EOF."""
+
+    def __init__(self, text: str) -> None:
+        self._text = text
+        self._pos = 0
+        self._byte_col = 1
+
+    def _advance(self) -> str:
+        ch = self._text[self._pos]
+        self._pos += 1
+        self._byte_col += len(ch.encode("utf-8"))
+        return ch
+
+    def _skip_ws(self) -> None:
+        while self._pos < len(self._text) and self._text[self._pos] in " \t\n\r":
+            self._advance()
+
+    def _scan_digits(self) -> bool:
+        saw = False
+        while (
+            self._pos < len(self._text)
+            and self._text[self._pos].isascii()
+            and self._text[self._pos].isdigit()
+        ):
+            saw = True
+            self._advance()
+        return saw
+
+    def _scan_number(self, col: int) -> Token:
+        start = self._pos
+        saw_digits = self._scan_digits()
+        if self._pos < len(self._text) and self._text[self._pos] == ".":
+            self._advance()
+            saw_digits = self._scan_digits() or saw_digits
+        if not saw_digits:
+            raise CalcError("invalid number literal", col)
+        if self._pos < len(self._text) and self._text[self._pos] in "eE":
+            self._advance()
+            if self._pos < len(self._text) and self._text[self._pos] in "+-":
+                self._advance()
+            if not self._scan_digits():
+                raise CalcError("invalid exponent in number literal", col)
+        if self._pos < len(self._text) and self._text[self._pos] == "i":
+            next_pos = self._pos + 1
+            if next_pos >= len(self._text) or not _is_ident_cont(self._text[next_pos]):
+                num_text = self._text[start : self._pos]
+                self._advance()
+                return Token(TokenKind.IMAG, num_text, col)
+        return Token(TokenKind.NUMBER, self._text[start : self._pos], col)
+
+    def _scan_ident(self, col: int) -> Token:
+        start = self._pos
+        while self._pos < len(self._text) and _is_ident_cont(self._text[self._pos]):
+            self._advance()
+        return Token(TokenKind.IDENT, self._text[start : self._pos], col)
+
+    def tokenize(self) -> list[Token]:
+        """Tokenize the full expression string."""
+        tokens: list[Token] = []
+        while True:
+            self._skip_ws()
+            if self._pos >= len(self._text):
+                tokens.append(Token(TokenKind.EOF, "", self._byte_col))
+                return tokens
+            col = self._byte_col
+            ch = self._text[self._pos]
+            if (ch.isascii() and ch.isdigit()) or ch == ".":
+                tokens.append(self._scan_number(col))
+            elif _is_ident_start(ch):
+                tokens.append(self._scan_ident(col))
+            elif (kind := _SINGLE_CHAR_TOKENS.get(ch)) is not None:
+                self._advance()
+                tokens.append(Token(kind, ch, col))
+            else:
+                raise CalcError(f"unexpected character {ch!r}", col)
```

</details>

<details open>
<summary><b>python/calcus/math_ops.py</b> <code>(added, +4.4kB: -0 +129)</code></summary>

```diff
@@ -1,0 +1,129 @@
+"""Real and complex elementary, trigonometric, and hyperbolic operations."""
+
+from __future__ import annotations
+
+import cmath
+import math
+from typing import Callable
+
+from .errors import CalcError
+from .value import Complex, require_finite, require_real
+
+_DEG_TO_RAD = math.pi / 180.0
+_RAD_TO_DEG = 180.0 / math.pi
+
+
+def round_half_away(x: float) -> float:
+    """Round to nearest integer, breaking half ties away from zero."""
+    return math.floor(x + 0.5) if x >= 0.0 else math.ceil(x - 0.5)
+
+
+def sqrt_complex(z: Complex, col: int) -> Complex:
+    if z.is_real and z.re >= 0.0:
+        return Complex.real(math.sqrt(z.re))
+    return require_finite(Complex.from_builtin(cmath.sqrt(z.to_builtin())), col)
+
+
+def exp_complex(z: Complex, col: int) -> Complex:
+    try:
+        return require_finite(Complex.from_builtin(cmath.exp(z.to_builtin())), col)
+    except OverflowError as exc:
+        raise CalcError(f"exp overflow: {exc}", col) from exc
+
+
+def ln_complex(z: Complex, col: int) -> Complex:
+    if z.re == 0.0 and z.im == 0.0:
+        raise CalcError("ln domain error: input cannot be zero", col)
+    return require_finite(Complex.from_builtin(cmath.log(z.to_builtin())), col)
+
+
+def log10_complex(z: Complex, col: int) -> Complex:
+    if z.re == 0.0 and z.im == 0.0:
+        raise CalcError("log10 domain error: input cannot be zero", col)
+    return require_finite(ln_complex(z, col) / Complex.real(math.log(10.0)), col)
+
+
+def pow_complex(base: Complex, exp: Complex, col: int) -> Complex:
+    if base.re == 0.0 and base.im == 0.0:
+        if exp.re == 0.0 and exp.im == 0.0:
+            return Complex.real(1.0)
+        if exp.re < 0.0 or (exp.re == 0.0 and exp.im != 0.0):
+            raise CalcError("0 cannot be raised to a negative or imaginary power", col)
+        return Complex.real(0.0)
+    try:
+        if base.is_real and exp.is_real:
+            if base.re > 0.0 or exp.re.is_integer():
+                return require_finite(Complex.real(math.pow(base.re, exp.re)), col)
+        z = cmath.exp(exp.to_builtin() * cmath.log(base.to_builtin()))
+        return require_finite(Complex.from_builtin(z), col)
+    except (OverflowError, ValueError) as exc:
+        raise CalcError(f"power error: {exc}", col) from exc
+
+
+def arg_complex(z: Complex, deg: bool) -> Complex:
+    angle = math.atan2(z.im, z.re)
+    return Complex.real(angle * _RAD_TO_DEG if deg else angle)
+
+
+def _apply_unary_cmath(
+    name: str,
+    func: Callable[[complex], complex],
+    z: Complex,
+    col: int,
+) -> Complex:
+    try:
+        return require_finite(Complex.from_builtin(func(z.to_builtin())), col)
+    except (OverflowError, ValueError, ZeroDivisionError) as exc:
+        raise CalcError(f"{name} domain error: {exc}", col) from exc
+
+
+def sin_complex(z: Complex, deg: bool, col: int) -> Complex:
+    arg = Complex.real(z.re * _DEG_TO_RAD) if deg and z.is_real else z
+    return _apply_unary_cmath("sin", cmath.sin, arg, col)
+
+
+def cos_complex(z: Complex, deg: bool, col: int) -> Complex:
+    arg = Complex.real(z.re * _DEG_TO_RAD) if deg and z.is_real else z
+    return _apply_unary_cmath("cos", cmath.cos, arg, col)
+
+
+def tan_complex(z: Complex, deg: bool, col: int) -> Complex:
+    arg = Complex.real(z.re * _DEG_TO_RAD) if deg and z.is_real else z
+    return _apply_unary_cmath("tan", cmath.tan, arg, col)
+
+
+def _scale_inverse_trig(result: Complex, deg: bool) -> Complex:
+    if deg and result.is_real:
+        return Complex.real(result.re * _RAD_TO_DEG)
+    return result
+
+
+def asin_complex(z: Complex, deg: bool, col: int) -> Complex:
+    return _scale_inverse_trig(_apply_unary_cmath("asin", cmath.asin, z, col), deg)
+
+
+def acos_complex(z: Complex, deg: bool, col: int) -> Complex:
+    return _scale_inverse_trig(_apply_unary_cmath("acos", cmath.acos, z, col), deg)
+
+
+def atan_complex(z: Complex, deg: bool, col: int) -> Complex:
+    return _scale_inverse_trig(_apply_unary_cmath("atan", cmath.atan, z, col), deg)
+
+
+def atan2_real(y: Complex, x: Complex, deg: bool, col: int) -> Complex:
+    ry = require_real(y, "atan2", col)
+    rx = require_real(x, "atan2", col)
+    angle = math.atan2(ry, rx)
+    return Complex.real(angle * _RAD_TO_DEG if deg else angle)
+
+
+def sinh_complex(z: Complex, col: int) -> Complex:
+    return _apply_unary_cmath("sinh", cmath.sinh, z, col)
+
+
+def cosh_complex(z: Complex, col: int) -> Complex:
+    return _apply_unary_cmath("cosh", cmath.cosh, z, col)
+
+
+def tanh_complex(z: Complex, col: int) -> Complex:
+    return _apply_unary_cmath("tanh", cmath.tanh, z, col)
```

</details>

<details open>
<summary><b>python/calcus/parser.py</b> <code>(added, +4kB: -0 +114)</code></summary>

```diff
@@ -1,0 +1,114 @@
+"""Recursive-descent parser producing an explicit calcus AST."""
+
+from __future__ import annotations
+
+import math
+
+from .ast_nodes import BinaryOp, CallExpr, Expr, IdentRef, ImagLit, NumberLit, UnaryOp
+from .errors import CalcError
+from .lexer import Token, TokenKind
+
+
+class Parser:
+    """Parse a token stream with standard calcus operator precedence."""
+
+    def __init__(self, tokens: list[Token]) -> None:
+        self._tokens = tokens
+        self._pos = 0
+
+    def _peek(self) -> Token:
+        return self._tokens[self._pos]
+
+    def _advance(self) -> Token:
+        tok = self._tokens[self._pos]
+        self._pos += 1
+        return tok
+
+    def parse_all(self) -> Expr:
+        """Parse the complete token stream or raise CalcError."""
+        if self._peek().kind == TokenKind.EOF:
+            raise CalcError("empty expression", self._peek().col)
+        expr = self._parse_expr()
+        tok = self._peek()
+        if tok.kind != TokenKind.EOF:
+            raise CalcError(f"unexpected token {tok.text!r}", tok.col)
+        return expr
+
+    def _parse_expr(self) -> Expr:
+        left = self._parse_term()
+        while self._peek().kind in (TokenKind.PLUS, TokenKind.MINUS):
+            op = self._advance()
+            right = self._parse_term()
+            left = BinaryOp(op.text, left, right, op.col)
+        return left
+
+    def _parse_term(self) -> Expr:
+        left = self._parse_unary()
+        while self._peek().kind in (TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT):
+            op = self._advance()
+            right = self._parse_unary()
+            left = BinaryOp(op.text, left, right, op.col)
+        return left
+
+    def _parse_unary(self) -> Expr:
+        tok = self._peek()
+        if tok.kind in (TokenKind.PLUS, TokenKind.MINUS):
+            self._advance()
+            return UnaryOp(tok.text, self._parse_unary(), tok.col)
+        return self._parse_power()
+
+    def _parse_power(self) -> Expr:
+        base = self._parse_primary()
+        if self._peek().kind == TokenKind.CARET:
+            op = self._advance()
+            exponent = self._parse_unary()
+            return BinaryOp(op.text, base, exponent, op.col)
+        return base
+
+    def _parse_call_args(self) -> tuple[Expr, ...]:
+        self._advance()  # '('
+        args: list[Expr] = []
+        if self._peek().kind == TokenKind.RPAREN:
+            self._advance()
+            return ()
+        while True:
+            args.append(self._parse_expr())
+            tok = self._peek()
+            if tok.kind == TokenKind.COMMA:
+                self._advance()
+                continue
+            if tok.kind == TokenKind.RPAREN:
+                self._advance()
+                return tuple(args)
+            raise CalcError("expected ',' or ')' in function call", tok.col)
+
+    def _parse_primary(self) -> Expr:
+        tok = self._peek()
+        if tok.kind == TokenKind.NUMBER:
+            self._advance()
+            val = float(tok.text)
+            if not math.isfinite(val):
+                raise CalcError("non-finite number literal", tok.col)
+            return NumberLit(val, tok.col)
+        if tok.kind == TokenKind.IMAG:
+            self._advance()
+            val = float(tok.text)
+            if not math.isfinite(val):
+                raise CalcError("non-finite imaginary literal", tok.col)
+            return ImagLit(val, tok.col)
+        if tok.kind == TokenKind.IDENT:
+            self._advance()
+            if self._peek().kind == TokenKind.LPAREN:
+                return CallExpr(tok.text, self._parse_call_args(), tok.col)
+            return IdentRef(tok.text, tok.col)
+        if tok.kind == TokenKind.LPAREN:
+            self._advance()
+            expr = self._parse_expr()
+            closing = self._peek()
+            if closing.kind != TokenKind.RPAREN:
+                raise CalcError("unmatched '('; expected ')'", closing.col)
+            self._advance()
+            return expr
+        if tok.kind == TokenKind.EOF:
+            raise CalcError("unexpected end of expression", tok.col)
+        raise CalcError(f"unexpected token {tok.text!r}", tok.col)
```

</details>

<details open>
<summary><b>python/calcus/value.py</b> <code>(added, +2.9kB: -0 +97)</code></summary>

```diff
@@ -1,0 +1,97 @@
+"""Complex value representation and floating-point normalization helpers."""
+
+from __future__ import annotations
+
+import math
+from dataclasses import dataclass
+
+from .errors import CalcError
+
+ZERO_SNAP = 1e-12
+
+
+def clear_neg_zero(x: float) -> float:
+    """Normalize -0.0 to +0.0 without altering small non-zero values."""
+    return 0.0 if x == 0.0 else x
+
+
+def snap_zero(x: float) -> float:
+    """Snap residual floating-point noise and -0.0 to exact +0.0."""
+    return 0.0 if abs(x) < ZERO_SNAP else x
+
+
+@dataclass(frozen=True, slots=True)
+class Complex:
+    """Immutable IEEE-754 complex value with branch-cut normalization."""
+
+    re: float
+    im: float = 0.0
+
+    @classmethod
+    def real(cls, x: float) -> Complex:
+        return cls(clear_neg_zero(x), 0.0)
+
+    @classmethod
+    def imag(cls, y: float) -> Complex:
+        return cls(0.0, clear_neg_zero(y))
+
+    @classmethod
+    def from_builtin(cls, z: complex) -> Complex:
+        return cls(clear_neg_zero(z.real), clear_neg_zero(z.imag))
+
+    @property
+    def is_real(self) -> bool:
+        return abs(self.im) < ZERO_SNAP
+
+    def normalized(self) -> Complex:
+        return Complex(clear_neg_zero(self.re), clear_neg_zero(self.im))
+
+    def snapped(self) -> Complex:
+        return Complex(snap_zero(self.re), snap_zero(self.im))
+
+    def to_builtin(self) -> complex:
+        n = self.normalized()
+        return complex(n.re, n.im)
+
+    def __pos__(self) -> Complex:
+        return self.normalized()
+
+    def __neg__(self) -> Complex:
+        return Complex(clear_neg_zero(-self.re), clear_neg_zero(-self.im))
+
+    def __add__(self, other: Complex) -> Complex:
+        return Complex(
+            clear_neg_zero(self.re + other.re),
+            clear_neg_zero(self.im + other.im),
+        )
+
+    def __sub__(self, other: Complex) -> Complex:
+        return Complex(
+            clear_neg_zero(self.re - other.re),
+            clear_neg_zero(self.im - other.im),
+        )
+
+    def __mul__(self, other: Complex) -> Complex:
+        re = self.re * other.re - self.im * other.im
+        im = self.re * other.im + self.im * other.re
+        return Complex(clear_neg_zero(re), clear_neg_zero(im))
+
+    def __truediv__(self, other: Complex) -> Complex:
+        if other.re == 0.0 and other.im == 0.0:
+            raise ZeroDivisionError("division by zero")
+        return Complex.from_builtin(self.to_builtin() / other.to_builtin())
+
+
+def require_finite(value: Complex, col: int | None = None) -> Complex:
+    """Validate that both components are finite and clear negative zeros."""
+    if not (math.isfinite(value.re) and math.isfinite(value.im)):
+        raise CalcError("non-finite result", col)
+    return value.normalized()
+
+
+def require_real(value: Complex, op_name: str, col: int | None = None) -> float:
+    """Validate that `value` is finite and effectively real."""
+    require_finite(value, col)
+    if not value.is_real:
+        raise CalcError(f"{op_name} requires a real value", col)
+    return clear_neg_zero(value.re)
```

</details>

<details open>
<summary><b>python/test_calcus.py</b> <code>(deleted, −4.7kB: -116 +0)</code></summary>

```diff
@@ -1,116 +1,0 @@
-"""Unit tests for Stage 4 calcus."""
-
-from __future__ import annotations
-
-import io
-import math
-import unittest
-from contextlib import redirect_stderr, redirect_stdout
-
-import calcus
-from calcus import Complex
-
-
-class Stage4Tests(unittest.TestCase):
-    def test_format_complex_branches(self) -> None:
-        self.assertEqual(calcus.format_complex(Complex(-0.0, -0.0)), "0")
-        self.assertEqual(calcus.format_complex(Complex(5e-13, -5e-13)), "0")
-        self.assertEqual(calcus.format_complex(Complex(0.0, 1.0)), "i")
-        self.assertEqual(calcus.format_complex(Complex(0.0, -1.0)), "-i")
-        self.assertEqual(calcus.format_complex(Complex(0.0, 2.5)), "2.5i")
-        self.assertEqual(calcus.format_complex(Complex(0.0, -2.5)), "-2.5i")
-        self.assertEqual(calcus.format_complex(Complex(1.0, 1.0)), "1 + i")
-        self.assertEqual(calcus.format_complex(Complex(1.0, -1.0)), "1 - i")
-        self.assertEqual(calcus.format_complex(Complex(3.0, -4.0)), "3 - 4i")
-        self.assertEqual(calcus.format_real(1e-6), "0.000001")
-        self.assertEqual(calcus.format_real(1e12), "1e12")
-        self.assertEqual(calcus.format_real(-2.5e-7), "-2.5e-7")
-        self.assertEqual(calcus.format_real(1.5, precision=0), "2")
-        with self.assertRaises(calcus.CalcError):
-            calcus.format_real(math.inf)
-        with self.assertRaises(calcus.CalcError):
-            calcus.format_complex(Complex(math.nan, 0.0))
-
-    def test_complex_math_and_branch_cuts(self) -> None:
-        self.assertEqual(calcus.format_complex(calcus.evaluate("(1 + 2i) / (1 - i)")), "-0.5 + 1.5i")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("sqrt(-1)")), "i")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("sqrt(4)")), "2")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("arg(-1)")), "3.141592654")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("ln(-1)")), "3.141592654i")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("log10(100)")), "2")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("0 ^ 2")), "0")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("(-2) ^ 3")), "-8")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("(-2) ^ 0.5")), "1.414213562i")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("round(-1.5)")), "-2")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("round(1.5)")), "2")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("-7 % 3")), "-1")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("2.5i + .5i")), "3i")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("1e2i")), "100i")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("\t 1.0E+2 - .5 \r\n")), "99.5")
-        self.assertEqual(calcus.format_complex(calcus.evaluate("--+3")), "3")
-
-    def test_complex_and_syntax_errors(self) -> None:
-        for expr in [
-            "",
-            "   ",
-            ".",
-            "1e",
-            "1e+",
-            "1info",
-            "1 2",
-            "1 + )",
-            "(1 + 2",
-            "1 + @",
-            "1 +",
-            "1e309",
-            "1e309i",
-            "5 / (0 + 0i)",
-            "5 % 0",
-            "0 ^ -1",
-            "0 ^ i",
-            "10 ^ 400",
-            "ln(0)",
-            "log10(0)",
-            "exp(1000)",
-            "ceil(i)",
-            "round(i)",
-            "min(i, 1)",
-            "max(1, i)",
-            "sqrt()",
-            "min(1)",
-            "min(1, )",
-            "min(1 2)",
-            "unknown_const",
-            "unknown_fn(1)",
-        ]:
-            with self.subTest(expr=expr):
-                with self.assertRaises(calcus.CalcError):
-                    calcus.evaluate(expr)
-
-        err = calcus.CalcError("boom")
-        self.assertEqual(err.format_diagnostic(), "error: boom")
-        lexer = calcus.Lexer("éx")
-        self.assertEqual(lexer._advance(), "é")
-        self.assertEqual(lexer._byte_col, 3)
-
-    def test_cli_edge_cases(self) -> None:
-        out, err = io.StringIO(), io.StringIO()
-        with redirect_stdout(out), redirect_stderr(err):
-            code = calcus.main(["-2.5", "+", "5"])
-        self.assertEqual(code, 0)
-        self.assertEqual(out.getvalue(), "2.5\n")
-
-        for argv in [["--foo", "--", "1"], ["--bogus"], ["--"]]:
-            out, err = io.StringIO(), io.StringIO()
-            with redirect_stdout(out), redirect_stderr(err):
-                self.assertEqual(calcus.main(argv), 2)
-
-        out, err = io.StringIO(), io.StringIO()
-        with redirect_stdout(out), redirect_stderr(err):
-            code = calcus.main(["1", "+", "*", "2"])
-        self.assertEqual(code, 1)
-        self.assertIn("error[col 5]:", err.getvalue())
-
-
-if __name__ == "__main__":
-    unittest.main()
```

</details>

<details open>
<summary><b>python/tests/__init__.py</b> <code>(added, +37B: -0 +1)</code></summary>

```diff
@@ -1,0 +1,1 @@
+"""Unit tests for Stage 5 calcus."""
```

</details>

<details open>
<summary><b>python/tests/test_calcus.py</b> <code>(added, +7kB: -0 +182)</code></summary>

```diff
@@ -1,0 +1,182 @@
+"""Complementary unit tests for Stage 5 modular calcus."""
+
+from __future__ import annotations
+
+import io
+import json
+import math
+import unittest
+from contextlib import redirect_stderr, redirect_stdout
+
+from calcus import CalcError, Complex, Options, VERSION, evaluate, format_complex, format_json, format_real
+from calcus.cli import main, parse_cli_args
+from calcus.lexer import Lexer
+
+
+class Stage5Tests(unittest.TestCase):
+    def test_format_real_and_complex_branches(self) -> None:
+        self.assertEqual(format_complex(Complex(-0.0, -0.0)), "0")
+        self.assertEqual(format_complex(Complex(5e-13, -5e-13)), "0")
+        self.assertEqual(format_complex(Complex(0.0, 1.0)), "i")
+        self.assertEqual(format_complex(Complex(0.0, -1.0)), "-i")
+        self.assertEqual(format_complex(Complex(0.0, 2.5)), "2.5i")
+        self.assertEqual(format_complex(Complex(0.0, -2.5)), "-2.5i")
+        self.assertEqual(format_complex(Complex(1.0, 1.0)), "1 + i")
+        self.assertEqual(format_complex(Complex(1.0, -1.0)), "1 - i")
+        self.assertEqual(format_complex(Complex(3.0, -4.0)), "3 - 4i")
+        self.assertEqual(format_real(1e-6), "0.000001")
+        self.assertEqual(format_real(1e12), "1e12")
+        self.assertEqual(format_real(-2.5e-7), "-2.5e-7")
+        self.assertEqual(format_real(1.5, precision=0), "2")
+        self.assertEqual(format_real(math.pi, precision=15), "3.141592653589793")
+        with self.assertRaises(CalcError):
+            format_real(math.inf)
+        with self.assertRaises(CalcError):
+            format_complex(Complex(math.nan, 0.0))
+
+    def test_json_formatting_and_escaping(self) -> None:
+        raw_expr = '1 + "2"\\\n\t'
+        line = format_json(raw_expr, Complex(-0.0, 3.0), precision=9)
+        self.assertEqual(
+            line,
+            '{"expr":"1 + \\"2\\"\\\\\\n\\t","real":0,"imag":3,"formatted":"3i"}',
+        )
+        parsed = json.loads(line)
+        self.assertEqual(parsed["expr"], raw_expr)
+        self.assertEqual(parsed["real"], 0)
+        self.assertEqual(parsed["imag"], 3)
+        self.assertEqual(parsed["formatted"], "3i")
+
+    def test_complex_elementary_and_branch_cuts(self) -> None:
+        self.assertEqual(format_complex(evaluate("(1 + 2i) / (1 - i)")), "-0.5 + 1.5i")
+        self.assertEqual(format_complex(evaluate("sqrt(-1)")), "i")
+        self.assertEqual(format_complex(evaluate("sqrt(4)")), "2")
+        self.assertEqual(format_complex(evaluate("arg(-1)")), "3.141592654")
+        self.assertEqual(format_complex(evaluate("ln(-1)")), "3.141592654i")
+        self.assertEqual(format_complex(evaluate("log10(100)")), "2")
+        self.assertEqual(format_complex(evaluate("0 ^ 2")), "0")
+        self.assertEqual(format_complex(evaluate("(-2) ^ 3")), "-8")
+        self.assertEqual(format_complex(evaluate("(-2) ^ 0.5")), "1.414213562i")
+        self.assertEqual(format_complex(evaluate("round(-1.5)")), "-2")
+        self.assertEqual(format_complex(evaluate("round(1.5)")), "2")
+        self.assertEqual(format_complex(evaluate("ceil(2.1)")), "3")
+        self.assertEqual(format_complex(evaluate("floor(2.9)")), "2")
+        self.assertEqual(format_complex(evaluate("-7 % 3")), "-1")
+        self.assertEqual(format_complex(evaluate("2.5i + .5i")), "3i")
+        self.assertEqual(format_complex(evaluate("1e2i")), "100i")
+        self.assertEqual(format_complex(evaluate("\t 1.0E+2 - .5 \r\n")), "99.5")
+        self.assertEqual(format_complex(evaluate("--+3")), "3")
+
+    def test_trig_hyperbolic_and_deg_mode(self) -> None:
+        deg = Options(deg=True)
+        self.assertEqual(format_complex(evaluate("sin(90)", deg)), "1")
+        self.assertEqual(format_complex(evaluate("cos(60)", deg)), "0.5")
+        self.assertEqual(format_complex(evaluate("tan(45)", deg)), "1")
+        self.assertEqual(format_complex(evaluate("asin(1)", deg)), "90")
+        self.assertEqual(format_complex(evaluate("acos(0.5)", deg)), "60")
+        self.assertEqual(format_complex(evaluate("atan(1)", deg)), "45")
+        self.assertEqual(format_complex(evaluate("arg(i)", deg)), "90")
+        self.assertEqual(format_complex(evaluate("atan2(0, -1)", deg)), "180")
+        # Complex inputs bypass degree scaling.
+        self.assertEqual(format_complex(evaluate("sin(i)", deg)), "1.175201194i")
+        self.assertEqual(format_complex(evaluate("cos(i)", deg)), "1.543080635")
+        self.assertEqual(format_complex(evaluate("tan(i)", deg)), "0.761594156i")
+        self.assertEqual(format_complex(evaluate("asin(2)", deg)), "1.570796327 + 1.316957897i")
+        self.assertEqual(format_complex(evaluate("acos(2)", deg)), "-1.316957897i")
+        self.assertEqual(format_complex(evaluate("atan(2i)", deg)), "1.570796327 + 0.549306144i")
+        self.assertEqual(format_complex(evaluate("tanh(0)")), "0")
+
+    def test_errors_and_lexer_utf8_col(self) -> None:
+        for expr in [
+            "",
+            "   ",
+            ".",
+            "1e",
+            "1e+",
+            "1info",
+            "1 2",
+            "1 + )",
+            "(1 + 2",
+            "1 + @",
+            "1 +",
+            "1e309",
+            "1e309i",
+            "5 / (0 + 0i)",
+            "5 % 0",
+            "0 ^ -1",
+            "0 ^ i",
+            "10 ^ 400",
+            "ln(0)",
+            "log10(0)",
+            "exp(1000)",
+            "sinh(1000)",
+            "cosh(1000)",
+            "atan(i)",
+            "ceil(i)",
+            "round(i)",
+            "min(i, 1)",
+            "max(1, i)",
+            "atan2(1, i)",
+            "sqrt()",
+            "min(1)",
+            "min(1, )",
+            "min(1 2)",
+            "unknown_const",
+            "unknown_fn(1)",
+        ]:
+            with self.subTest(expr=expr):
+                with self.assertRaises(CalcError):
+                    evaluate(expr)
+
+        self.assertEqual(CalcError("boom").format_diagnostic(), "error: boom")
+        lexer = Lexer("éx")
+        self.assertEqual(lexer._advance(), "é")
+        self.assertEqual(lexer._byte_col, 3)
+
+    def test_cli_flags_and_errors(self) -> None:
+        opts, expr, msg = parse_cli_args(["--precision=4", "--deg", "--json", "--", "-2+5"])
+        self.assertEqual(opts, Options(deg=True, precision=4, json_output=True))
+        self.assertEqual(expr, "-2+5")
+        self.assertIsNone(msg)
+
+        for flag in ("--help", "-h"):
+            out = io.StringIO()
+            with redirect_stdout(out):
+                self.assertEqual(main([flag]), 0)
+            self.assertIn("usage: calcus", out.getvalue())
+
+        for flag in ("--version", "-V"):
+            out = io.StringIO()
+            with redirect_stdout(out):
+                self.assertEqual(main([flag]), 0)
+            self.assertEqual(out.getvalue().strip(), f"calcus {VERSION}")
+
+        for argv in [
+            [],
+            ["--"],
+            ["--precision"],
+            ["--precision", "-1", "1"],
+            ["--precision", "16", "1"],
+            ["--precision", "abc", "1"],
+            ["--precision=99", "1"],
+            ["--bogus", "1"],
+        ]:
+            with self.subTest(argv=argv):
+                err = io.StringIO()
+                with redirect_stderr(err):
+                    self.assertEqual(main(argv), 2)
+                self.assertTrue(err.getvalue().strip())
+
+        err = io.StringIO()
+        with redirect_stderr(err):
+            self.assertEqual(main(["1", "+", "*", "2"]), 1)
+        self.assertIn("error[col 5]:", err.getvalue())
+
+        out = io.StringIO()
+        with redirect_stdout(out):
+            self.assertEqual(main(["--precision", "0", "3.6"]), 0)
+        self.assertEqual(out.getvalue(), "4\n")
+
+
+if __name__ == "__main__":
+    unittest.main()
```

</details>
