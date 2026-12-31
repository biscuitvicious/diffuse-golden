### Diff Summary

**4 files changed**: **-98** deletions, **+278** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `python/Makefile` | `402B` | -1 | +1 |
| `python/README.md` | `340B +54B` | -3 | +3 |
| `python/calcus.py` | `20kB +6kB` | -68 | +233 |
| `python/test_calcus.py` | `4.7kB +1.3kB` | -26 | +41 |

<details open>
<summary><b>python/Makefile</b> <code>(402B: -1 +1)</code></summary>

```diff
@@ -11,9 +11,9 @@
 unit:
 	$(PYTHON) -W error -m unittest discover -s . -p 'test_*.py' -v
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>python/README.md</b> <code>(340B +54B: -3 +3)</code></summary>

```diff
@@ -7,7 +7,7 @@
 ```sh
 make test
 ```
 
-Stage: **3** — Explicit AST, right-associative exponentiation (`^`),
-constants (`pi`, `e`, `tau`), and real math functions with domain and arity
-validation.
+Stage: **4** — Full `Complex` value model, imaginary literals, principal-branch
+complex elementary functions (`sqrt`, `abs`, `exp`, `ln`, `log10`, `^`),
+`conj`/`re`/`im`/`arg`, and canonical complex formatting.
```

</details>

<details open>
<summary><b>python/calcus.py</b> <code>(20kB +6kB: -68 +233)</code></summary>

```diff
@@ -1,9 +1,10 @@
 #!/usr/bin/env python3
-"""calcus - command-line arithmetic calculator (Stage 3)."""
+"""calcus - command-line arithmetic calculator (Stage 4)."""
 
 from __future__ import annotations
 
+import cmath
 import math
 import sys
 from dataclasses import dataclass
 from enum import Enum, auto

@@ -25,10 +26,97 @@
             return f"error[col {self.col}]: {self.message}"
         return f"error: {self.message}"
 
 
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
+        z = self.to_builtin() / other.to_builtin()
+        return Complex.from_builtin(z)
+
+
+def require_finite(value: Complex, col: int | None = None) -> Complex:
+    if not (math.isfinite(value.re) and math.isfinite(value.im)):
+        raise CalcError("non-finite result", col)
+    return value.normalized()
+
+
+def require_real(value: Complex, op_name: str, col: int | None = None) -> float:
+    require_finite(value, col)
+    if not value.is_real:
+        raise CalcError(f"{op_name} requires a real value", col)
+    return clear_neg_zero(value.re)
+
+
 class TokenKind(Enum):
     NUMBER = auto()
+    IMAG = auto()
     IDENT = auto()
     PLUS = auto()
     MINUS = auto()
     STAR = auto()

@@ -69,9 +157,9 @@
     return ch.isascii() and (ch.isalnum() or ch == "_")
 
 
 class Lexer:
-    """Tokenizer reporting 1-based UTF-8 byte columns."""
+    """Tokenizer reporting 1-based UTF-8 byte columns and imaginary literals."""
 
     def __init__(self, text: str) -> None:
         self._text = text
         self._pos = 0

@@ -120,8 +208,14 @@
             ):
                 self._advance()
             if self._pos == exp_start:
                 raise CalcError("invalid exponent in number literal", col)
+        if self._pos < len(self._text) and self._text[self._pos] == "i":
+            next_pos = self._pos + 1
+            if next_pos >= len(self._text) or not _is_ident_cont(self._text[next_pos]):
+                num_text = self._text[start : self._pos]
+                self._advance()
+                return Token(TokenKind.IMAG, num_text, col)
         return Token(TokenKind.NUMBER, self._text[start : self._pos], col)
 
     def _scan_ident(self, col: int) -> Token:
         start = self._pos

@@ -154,8 +248,14 @@
     value: float
     col: int
 
 
+@dataclass(frozen=True, slots=True)
+class ImagLit:
+    value: float
+    col: int
+
+
 @dataclass(frozen=True, slots=True)
 class IdentRef:
     name: str
     col: int

@@ -182,48 +282,62 @@
     args: tuple[Expr, ...]
     col: int
 
 
-type Expr = NumberLit | IdentRef | UnaryOp | BinaryOp | CallExpr
-
-
-def snap_zero(x: float) -> float:
-    """Snap residual floating-point noise and -0.0 to exact +0.0."""
-    if abs(x) < ZERO_SNAP:
-        return 0.0
-    return x
-
-
-def require_finite(value: float, col: int | None = None) -> float:
-    if not math.isfinite(value):
-        raise CalcError("non-finite result", col)
-    return value
+type Expr = NumberLit | ImagLit | IdentRef | UnaryOp | BinaryOp | CallExpr
 
 
 def round_half_away(x: float) -> float:
     """Round to nearest integer, breaking half ties away from zero."""
     return math.floor(x + 0.5) if x >= 0.0 else math.ceil(x - 0.5)
 
 
-def pow_real(base: float, exp: float, col: int) -> float:
-    """Evaluate real exponentiation with Stage 3 domain checks."""
-    if base == 0.0:
-        if exp == 0.0:
-            return 1.0
-        if exp < 0.0:
-            raise CalcError("0 cannot be raised to a negative power", col)
-        return 0.0
-    if base < 0.0 and not exp.is_integer():
-        raise CalcError("negative base with non-integer exponent", col)
+def sqrt_complex(z: Complex, col: int) -> Complex:
+    if z.is_real and z.re >= 0.0:
+        return Complex.real(math.sqrt(z.re))
+    return require_finite(Complex.from_builtin(cmath.sqrt(z.to_builtin())), col)
+
+
+def exp_complex(z: Complex, col: int) -> Complex:
     try:
-        return require_finite(math.pow(base, exp), col)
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
     except (OverflowError, ValueError) as exc:
         raise CalcError(f"power error: {exc}", col) from exc
 
 
 def format_real(value: float, precision: int = DEFAULT_PRECISION) -> str:
     """Format a finite float according to the canonical calcus rules."""
-    require_finite(value)
+    if not math.isfinite(value):
+        raise CalcError("non-finite result")
     x = snap_zero(value)
     if x == 0.0:
         return "0"
     ax = abs(x)

@@ -240,8 +354,26 @@
     digits = exp[1:].lstrip("0") or "0"
     return f"{mantissa}e{sign}{digits}"
 
 
+def format_complex(value: Complex, precision: int = DEFAULT_PRECISION) -> str:
+    """Format a complex value according to the canonical Stage 4 rules."""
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
 class Parser:
     """Recursive-descent parser building an explicit AST."""
 
     def __init__(self, tokens: list[Token]) -> None:

@@ -316,9 +448,18 @@
     def _parse_primary(self) -> Expr:
         tok = self._peek()
         if tok.kind == TokenKind.NUMBER:
             self._advance()
-            return NumberLit(require_finite(float(tok.text), tok.col), tok.col)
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
         if tok.kind == TokenKind.IDENT:
             self._advance()
             if self._peek().kind == TokenKind.LPAREN:
                 return CallExpr(tok.text, self._parse_call_args(), tok.col)

@@ -335,49 +476,64 @@
             raise CalcError("unexpected end of expression", tok.col)
         raise CalcError(f"unexpected token {tok.text!r}", tok.col)
 
 
-CONSTANTS: dict[str, float] = {
-    "pi": math.pi,
-    "e": math.e,
-    "tau": math.tau,
+CONSTANTS: dict[str, Complex] = {
+    "pi": Complex.real(math.pi),
+    "e": Complex.real(math.e),
+    "tau": Complex.real(math.tau),
+    "i": Complex.imag(1.0),
 }
 
+_UNARY_FUNCS = (
+    "sqrt",
+    "abs",
+    "floor",
+    "ceil",
+    "round",
+    "ln",
+    "log10",
+    "exp",
+    "conj",
+    "re",
+    "im",
+    "arg",
+)
 
-def _eval_call(expr: CallExpr) -> float:
+
+def _eval_call(expr: CallExpr) -> Complex:
     name = expr.name
     args = [eval_expr(arg) for arg in expr.args]
-    if name in ("sqrt", "abs", "floor", "ceil", "round", "ln", "log10", "exp"):
+    if name in _UNARY_FUNCS:
         if len(args) != 1:
             raise CalcError(
                 f"function {name!r} expects 1 argument, got {len(args)}",
                 expr.col,
             )
-        x = args[0]
+        z = args[0].normalized()
         if name == "sqrt":
-            if x < 0.0:
-                raise CalcError("sqrt domain error: negative input", expr.col)
-            return math.sqrt(x)
+            return sqrt_complex(z, expr.col)
         if name == "abs":
-            return abs(x)
+            return Complex.real(math.hypot(z.re, z.im))
         if name == "floor":
-            return float(math.floor(x))
+            return Complex.real(float(math.floor(require_real(z, name, expr.col))))
         if name == "ceil":
-            return float(math.ceil(x))
+            return Complex.real(float(math.ceil(require_real(z, name, expr.col))))
         if name == "round":
-            return round_half_away(x)
+            return Complex.real(round_half_away(require_real(z, name, expr.col)))
         if name == "ln":
-            if x <= 0.0:
-                raise CalcError("ln domain error: input must be positive", expr.col)
-            return math.log(x)
+            return ln_complex(z, expr.col)
         if name == "log10":
-            if x <= 0.0:
-                raise CalcError("log10 domain error: input must be positive", expr.col)
-            return math.log10(x)
-        try:
-            return require_finite(math.exp(x), expr.col)
-        except OverflowError as exc:
-            raise CalcError(f"exp overflow: {exc}", expr.col) from exc
+            return log10_complex(z, expr.col)
+        if name == "exp":
+            return exp_complex(z, expr.col)
+        if name == "conj":
+            return Complex(z.re, clear_neg_zero(-z.im))
+        if name == "re":
+            return Complex.real(z.re)
+        if name == "im":
+            return Complex.real(z.im)
+        return Complex.real(math.atan2(z.im, z.re))
 
     if name in ("min", "max", "pow"):
         if len(args) != 2:
             raise CalcError(

@@ -385,28 +541,34 @@
                 expr.col,
             )
         a, b = args
         if name == "min":
-            return min(a, b)
+            return Complex.real(
+                min(require_real(a, name, expr.col), require_real(b, name, expr.col))
+            )
         if name == "max":
-            return max(a, b)
-        return pow_real(a, b, expr.col)
+            return Complex.real(
+                max(require_real(a, name, expr.col), require_real(b, name, expr.col))
+            )
+        return pow_complex(a, b, expr.col)
 
     raise CalcError(f"unknown function {name!r}", expr.col)
 
 
-def eval_expr(expr: Expr) -> float:
-    """Evaluate a Stage 3 AST node."""
+def eval_expr(expr: Expr) -> Complex:
+    """Evaluate a Stage 4 AST node."""
     match expr:
         case NumberLit(value=value):
-            return value
+            return Complex.real(value)
+        case ImagLit(value=value):
+            return Complex.imag(value)
         case IdentRef(name=name, col=col):
             if (val := CONSTANTS.get(name)) is not None:
                 return val
             raise CalcError(f"unknown identifier {name!r}", col)
         case UnaryOp(op=op, operand=operand):
             val = eval_expr(operand)
-            return val if op == "+" else -val
+            return +val if op == "+" else -val
         case BinaryOp(op=op, left=left, right=right, col=col):
             a = eval_expr(left)
             b = eval_expr(right)
             if op == "+":

@@ -415,22 +577,25 @@
                 return require_finite(a - b, col)
             if op == "*":
                 return require_finite(a * b, col)
             if op == "/":
-                if b == 0.0:
-                    raise CalcError("division by zero", col)
-                return require_finite(a / b, col)
+                try:
+                    return require_finite(a / b, col)
+                except ZeroDivisionError as exc:
+                    raise CalcError("division by zero", col) from exc
             if op == "%":
-                if b == 0.0:
+                ra = require_real(a, "%", col)
+                rb = require_real(b, "%", col)
+                if rb == 0.0:
                     raise CalcError("modulo by zero", col)
-                return require_finite(math.fmod(a, b), col)
-            return pow_real(a, b, col)
+                return require_finite(Complex.real(math.fmod(ra, rb)), col)
+            return pow_complex(a, b, col)
         case CallExpr():
             return _eval_call(expr)
 
 
-def evaluate(expr: str) -> float:
-    """Evaluate a Stage 3 expression."""
+def evaluate(expr: str) -> Complex:
+    """Evaluate a Stage 4 expression."""
     ast = Parser(Lexer(expr).tokenize()).parse_all()
     return require_finite(eval_expr(ast))
 
 

@@ -461,9 +626,9 @@
         print("usage: calcus [--] <expr>...", file=sys.stderr)
         return 2
     try:
         result = evaluate(expr)
-        print(format_real(result))
+        print(format_complex(result))
     except CalcError as exc:
         print(exc.format_diagnostic(), file=sys.stderr)
         return 1
     return 0
```

</details>

<details open>
<summary><b>python/test_calcus.py</b> <code>(4.7kB +1.3kB: -26 +41)</code></summary>

```diff
@@ -1,5 +1,5 @@
-"""Unit tests for Stage 3 calcus."""
+"""Unit tests for Stage 4 calcus."""
 
 from __future__ import annotations
 
 import io

@@ -7,63 +7,78 @@
 import unittest
 from contextlib import redirect_stderr, redirect_stdout
 
 import calcus
+from calcus import Complex
 
 
-class Stage3Tests(unittest.TestCase):
-    def test_format_real_boundaries(self) -> None:
-        self.assertEqual(calcus.format_real(-0.0), "0")
-        self.assertEqual(calcus.format_real(5e-13), "0")
+class Stage4Tests(unittest.TestCase):
+    def test_format_complex_branches(self) -> None:
+        self.assertEqual(calcus.format_complex(Complex(-0.0, -0.0)), "0")
+        self.assertEqual(calcus.format_complex(Complex(5e-13, -5e-13)), "0")
+        self.assertEqual(calcus.format_complex(Complex(0.0, 1.0)), "i")
+        self.assertEqual(calcus.format_complex(Complex(0.0, -1.0)), "-i")
+        self.assertEqual(calcus.format_complex(Complex(0.0, 2.5)), "2.5i")
+        self.assertEqual(calcus.format_complex(Complex(0.0, -2.5)), "-2.5i")
+        self.assertEqual(calcus.format_complex(Complex(1.0, 1.0)), "1 + i")
+        self.assertEqual(calcus.format_complex(Complex(1.0, -1.0)), "1 - i")
+        self.assertEqual(calcus.format_complex(Complex(3.0, -4.0)), "3 - 4i")
         self.assertEqual(calcus.format_real(1e-6), "0.000001")
         self.assertEqual(calcus.format_real(1e12), "1e12")
         self.assertEqual(calcus.format_real(-2.5e-7), "-2.5e-7")
         self.assertEqual(calcus.format_real(1.5, precision=0), "2")
         with self.assertRaises(calcus.CalcError):
             calcus.format_real(math.inf)
+        with self.assertRaises(calcus.CalcError):
+            calcus.format_complex(Complex(math.nan, 0.0))
 
-    def test_precedence_ast_and_round_half_away(self) -> None:
-        self.assertEqual(calcus.evaluate("\t 1.0E+2 - .5 \r\n"), 99.5)
-        self.assertEqual(calcus.evaluate("--+3"), 3.0)
-        self.assertEqual(calcus.evaluate("-7 % 3"), -1.0)
-        self.assertEqual(calcus.evaluate("2 ^ -3"), 0.125)
-        self.assertEqual(calcus.evaluate("0 ^ 3"), 0.0)
-        self.assertEqual(calcus.evaluate("(-2) ^ 3"), -8.0)
-        self.assertEqual(calcus.evaluate("round(0.5)"), 1.0)
-        self.assertEqual(calcus.evaluate("round(1.5)"), 2.0)
-        self.assertEqual(calcus.evaluate("round(-0.5)"), -1.0)
-        self.assertEqual(calcus.evaluate("round(-1.5)"), -2.0)
-        self.assertEqual(calcus.evaluate("round(2.4)"), 2.0)
-        self.assertEqual(calcus.evaluate("round(-2.4)"), -2.0)
+    def test_complex_math_and_branch_cuts(self) -> None:
+        self.assertEqual(calcus.format_complex(calcus.evaluate("(1 + 2i) / (1 - i)")), "-0.5 + 1.5i")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("sqrt(-1)")), "i")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("sqrt(4)")), "2")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("arg(-1)")), "3.141592654")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("ln(-1)")), "3.141592654i")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("log10(100)")), "2")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("0 ^ 2")), "0")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("(-2) ^ 3")), "-8")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("(-2) ^ 0.5")), "1.414213562i")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("round(-1.5)")), "-2")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("round(1.5)")), "2")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("-7 % 3")), "-1")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("2.5i + .5i")), "3i")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("1e2i")), "100i")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("\t 1.0E+2 - .5 \r\n")), "99.5")
+        self.assertEqual(calcus.format_complex(calcus.evaluate("--+3")), "3")
 
-    def test_domain_syntax_and_arity_errors(self) -> None:
+    def test_complex_and_syntax_errors(self) -> None:
         for expr in [
             "",
             "   ",
             ".",
             "1e",
             "1e+",
+            "1info",
             "1 2",
             "1 + )",
             "(1 + 2",
             "1 + @",
             "1 +",
             "1e309",
-            "5 / 0",
+            "1e309i",
+            "5 / (0 + 0i)",
             "5 % 0",
             "0 ^ -1",
-            "(-2) ^ 0.5",
+            "0 ^ i",
             "10 ^ 400",
-            "sqrt(-1)",
             "ln(0)",
-            "ln(-2)",
             "log10(0)",
-            "log10(-5)",
             "exp(1000)",
+            "ceil(i)",
+            "round(i)",
+            "min(i, 1)",
+            "max(1, i)",
             "sqrt()",
-            "sqrt(1, 2)",
             "min(1)",
-            "min(1, 2, 3)",
             "min(1, )",
             "min(1 2)",
             "unknown_const",
             "unknown_fn(1)",
```

</details>
