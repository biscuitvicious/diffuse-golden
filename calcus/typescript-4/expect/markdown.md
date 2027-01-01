### Diff Summary

**4 files changed**: **-116** deletions, **+308** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `typescript/Makefile` | `312B` | -1 | +1 |
| `typescript/README.md` | `415B +63B` | -3 | +4 |
| `typescript/calcus.test.ts` | `3.6kB +1.1kB` | -25 | +48 |
| `typescript/calcus.ts` | `19kB +4.9kB` | -87 | +255 |

<details open>
<summary><b>typescript/Makefile</b> <code>(312B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(NODE) --test calcus.test.ts
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>typescript/README.md</b> <code>(415B +63B: -3 +4)</code></summary>

```diff
@@ -8,7 +8,8 @@
 ```sh
 make test
 ```
 
-Stage: **3** — Explicit discriminated-union AST, right-associative
-exponentiation (`^`), constants (`pi`, `e`, `tau`), and real math functions
-with domain and arity validation.
+Stage: **4** — Full `Complex` value model with Smith's scaled division,
+imaginary literals, principal-branch complex elementary functions (`sqrt`,
+`abs`, `exp`, `ln`, `log10`, `^`), `conj`/`re`/`im`/`arg`, and canonical complex
+formatting.
```

</details>

<details open>
<summary><b>typescript/calcus.test.ts</b> <code>(3.6kB +1.1kB: -25 +48)</code></summary>

```diff
@@ -1,8 +1,16 @@
 import assert from "node:assert/strict";
 import { test } from "node:test";
 
-import { CalcError, Lexer, evaluate, formatReal, main } from "./calcus.ts";
+import {
+  CalcError,
+  Complex,
+  Lexer,
+  evaluate,
+  formatComplex,
+  formatReal,
+  main,
+} from "./calcus.ts";
 
 function capture(argv: readonly string[]): {
   code: number;
   out: string;

@@ -20,61 +28,76 @@
   });
   return { code, out, err };
 }
 
-test("formatReal boundaries", () => {
-  assert.equal(formatReal(-0), "0");
-  assert.equal(formatReal(5e-13), "0");
+test("formatComplex branches", () => {
+  assert.equal(formatComplex(new Complex(-0, -0)), "0");
+  assert.equal(formatComplex(new Complex(5e-13, -5e-13)), "0");
+  assert.equal(formatComplex(new Complex(0, 1)), "i");
+  assert.equal(formatComplex(new Complex(0, -1)), "-i");
+  assert.equal(formatComplex(new Complex(0, 2.5)), "2.5i");
+  assert.equal(formatComplex(new Complex(0, -2.5)), "-2.5i");
+  assert.equal(formatComplex(new Complex(1, 1)), "1 + i");
+  assert.equal(formatComplex(new Complex(1, -1)), "1 - i");
+  assert.equal(formatComplex(new Complex(3, -4)), "3 - 4i");
   assert.equal(formatReal(1e-6), "0.000001");
   assert.equal(formatReal(1e12), "1e12");
   assert.equal(formatReal(-2.5e-7), "-2.5e-7");
   assert.equal(formatReal(1.5, 0), "2");
   assert.throws(() => formatReal(Number.POSITIVE_INFINITY), CalcError);
+  assert.throws(() => formatComplex(new Complex(Number.NaN, 0)), CalcError);
 });
 
-test("precedence, AST, and round half away from zero", () => {
-  assert.equal(evaluate("\t 1.0E+2 - .5 \r\n"), 99.5);
-  assert.equal(evaluate("--+3"), 3);
-  assert.equal(evaluate("-7 % 3"), -1);
-  assert.equal(evaluate("2 ^ -3"), 0.125);
-  assert.equal(evaluate("0 ^ 3"), 0);
-  assert.equal(evaluate("(-2) ^ 3"), -8);
-  assert.equal(evaluate("round(0.5)"), 1);
-  assert.equal(evaluate("round(1.5)"), 2);
-  assert.equal(evaluate("round(-0.5)"), -1);
-  assert.equal(evaluate("round(-1.5)"), -2);
-  assert.equal(evaluate("round(2.4)"), 2);
-  assert.equal(evaluate("round(-2.4)"), -2);
+test("complex math and branch cuts", () => {
+  assert.equal(formatComplex(evaluate("(1 + 2i) / (1 - i)")), "-0.5 + 1.5i");
+  assert.equal(formatComplex(evaluate("(3 + 4i) / 2i")), "2 - 1.5i");
+  assert.equal(formatComplex(evaluate("sqrt(-1)")), "i");
+  assert.equal(formatComplex(evaluate("sqrt(4)")), "2");
+  assert.equal(formatComplex(evaluate("sqrt(-2i)")), "1 - i");
+  assert.equal(formatComplex(evaluate("arg(-1)")), "3.141592654");
+  assert.equal(formatComplex(evaluate("ln(-1)")), "3.141592654i");
+  assert.equal(formatComplex(evaluate("log10(100)")), "2");
+  assert.equal(formatComplex(evaluate("0 ^ 2")), "0");
+  assert.equal(formatComplex(evaluate("(-2) ^ 3")), "-8");
+  assert.equal(formatComplex(evaluate("(-2) ^ 0.5")), "1.414213562i");
+  assert.equal(formatComplex(evaluate("round(-1.5)")), "-2");
+  assert.equal(formatComplex(evaluate("round(1.5)")), "2");
+  assert.equal(formatComplex(evaluate("-7 % 3")), "-1");
+  assert.equal(formatComplex(evaluate("2.5i + .5i")), "3i");
+  assert.equal(formatComplex(evaluate("1e2i")), "100i");
+  assert.equal(formatComplex(evaluate("\t 1.0E+2 - .5 \r\n")), "99.5");
+  assert.equal(formatComplex(evaluate("--+3")), "3");
 });
 
-test("domain, syntax, and arity errors", () => {
+test("complex and syntax errors", () => {
   for (const expr of [
     "",
     "   ",
     ".",
     "1e",
     "1e+",
+    "1info",
     "1 2",
     "1 + )",
     "(1 + 2",
     "1 + @",
     "1 +",
     "1e309",
-    "5 / 0",
+    "1e309i",
+    "5 / (0 + 0i)",
     "5 % 0",
     "0 ^ -1",
-    "(-2) ^ 0.5",
+    "0 ^ i",
     "10 ^ 400",
-    "sqrt(-1)",
     "ln(0)",
-    "ln(-2)",
     "log10(0)",
-    "log10(-5)",
     "exp(1000)",
+    "ceil(i)",
+    "round(i)",
+    "min(i, 1)",
+    "max(1, i)",
     "sqrt()",
-    "sqrt(1, 2)",
     "min(1)",
-    "min(1, 2, 3)",
     "min(1, )",
     "min(1 2)",
     "unknown_const",
     "unknown_fn(1)",
```

</details>

<details open>
<summary><b>typescript/calcus.ts</b> <code>(19kB +4.9kB: -87 +255)</code></summary>

```diff
@@ -1,6 +1,6 @@
 #!/usr/bin/env node
-/** calcus - command-line arithmetic calculator (Stage 3). */
+/** calcus - command-line arithmetic calculator (Stage 4). */
 
 import { pathToFileURL } from "node:url";
 
 const ZERO_SNAP = 1e-12;

@@ -21,10 +21,108 @@
       : `error: ${this.message}`;
   }
 }
 
+export function clearNegZero(x: number): number {
+  return x === 0 ? 0 : x;
+}
+
+export function snapZero(x: number): number {
+  return Math.abs(x) < ZERO_SNAP ? 0 : x;
+}
+
+export class Complex {
+  readonly re: number;
+  readonly im: number;
+
+  constructor(re: number, im: number = 0) {
+    this.re = clearNegZero(re);
+    this.im = clearNegZero(im);
+  }
+
+  static real(x: number): Complex {
+    return new Complex(x, 0);
+  }
+
+  static imag(y: number): Complex {
+    return new Complex(0, y);
+  }
+
+  get isReal(): boolean {
+    return Math.abs(this.im) < ZERO_SNAP;
+  }
+
+  snapped(): Complex {
+    return new Complex(snapZero(this.re), snapZero(this.im));
+  }
+
+  pos(): Complex {
+    return new Complex(this.re, this.im);
+  }
+
+  neg(): Complex {
+    return new Complex(-this.re, -this.im);
+  }
+
+  conj(): Complex {
+    return new Complex(this.re, -this.im);
+  }
+
+  add(other: Complex): Complex {
+    return new Complex(this.re + other.re, this.im + other.im);
+  }
+
+  sub(other: Complex): Complex {
+    return new Complex(this.re - other.re, this.im - other.im);
+  }
+
+  mul(other: Complex): Complex {
+    return new Complex(
+      this.re * other.re - this.im * other.im,
+      this.re * other.im + this.im * other.re,
+    );
+  }
+
+  /** Smith's scaled complex division to avoid intermediate overflow. */
+  div(other: Complex): Complex {
+    if (other.re === 0 && other.im === 0) {
+      throw new RangeError("division by zero");
+    }
+    if (Math.abs(other.re) >= Math.abs(other.im)) {
+      const r = other.im / other.re;
+      const denom = other.re + other.im * r;
+      return new Complex(
+        (this.re + this.im * r) / denom,
+        (this.im - this.re * r) / denom,
+      );
+    }
+    const r = other.re / other.im;
+    const denom = other.im + other.re * r;
+    return new Complex(
+      (this.re * r + this.im) / denom,
+      (this.im * r - this.re) / denom,
+    );
+  }
+}
+
+function requireFinite(value: Complex, col?: number): Complex {
+  if (!Number.isFinite(value.re) || !Number.isFinite(value.im)) {
+    throw new CalcError("non-finite result", col);
+  }
+  return value;
+}
+
+function requireReal(value: Complex, opName: string, col?: number): number {
+  requireFinite(value, col);
+  if (!value.isReal) {
+    throw new CalcError(`${opName} requires a real value`, col);
+  }
+  return clearNegZero(value.re);
+}
+
 export type TokenKind =
   | "number"
+  | "imag"
   | "ident"
   | "plus"
   | "minus"
   | "star"

@@ -133,8 +231,16 @@
       if (!this.#scanDigits()) {
         throw new CalcError("invalid exponent in number literal", col);
       }
     }
+    if (this.#peek() === "i") {
+      const next = this.#text[this.#pos + 1] ?? "";
+      if (next === "" || !isIdentCont(next)) {
+        const numText = this.#text.slice(start, this.#pos);
+        this.advanceChar();
+        return { kind: "imag", text: numText, col };
+      }
+    }
     return { kind: "number", text: this.#text.slice(start, this.#pos), col };
   }
 
   #scanIdent(col: number): Token {

@@ -176,8 +282,14 @@
   readonly value: number;
   readonly col: number;
 }
 
+export interface ImagLit {
+  readonly kind: "imag";
+  readonly value: number;
+  readonly col: number;
+}
+
 export interface IdentRef {
   readonly kind: "ident";
   readonly name: string;
   readonly col: number;

@@ -204,46 +316,82 @@
   readonly args: readonly Expr[];
   readonly col: number;
 }
 
-export type Expr = NumberLit | IdentRef | UnaryOp | BinaryOp | CallExpr;
-
-export function snapZero(x: number): number {
-  return Math.abs(x) < ZERO_SNAP ? 0 : x;
-}
-
-function requireFinite(value: number, col?: number): number {
-  if (!Number.isFinite(value)) {
-    throw new CalcError("non-finite result", col);
-  }
-  return value;
-}
+export type Expr =
+  | NumberLit
+  | ImagLit
+  | IdentRef
+  | UnaryOp
+  | BinaryOp
+  | CallExpr;
 
 function roundHalfAway(x: number): number {
   return x >= 0 ? Math.floor(x + 0.5) : Math.ceil(x - 0.5);
 }
 
-function powReal(base: number, exp: number, col: number): number {
-  if (base === 0) {
-    if (exp === 0) {
-      return 1;
-    }
-    if (exp < 0) {
-      throw new CalcError("0 cannot be raised to a negative power", col);
-    }
-    return 0;
+function sqrtComplex(z: Complex, col: number): Complex {
+  if (z.isReal && z.re >= 0) {
+    return Complex.real(Math.sqrt(z.re));
   }
-  if (base < 0 && !Number.isInteger(exp)) {
-    throw new CalcError("negative base with non-integer exponent", col);
+  const r = Math.hypot(z.re, z.im);
+  const re = Math.sqrt(Math.max(0, (r + z.re) / 2));
+  const imMag = Math.sqrt(Math.max(0, (r - z.re) / 2));
+  const im = z.im < 0 ? -imMag : imMag;
+  return requireFinite(new Complex(re, im), col);
+}
+
+function expComplex(z: Complex, col: number): Complex {
+  const mag = Math.exp(z.re);
+  return requireFinite(
+    new Complex(mag * Math.cos(z.im), mag * Math.sin(z.im)),
+    col,
+  );
+}
+
+function lnComplex(z: Complex, col: number): Complex {
+  if (z.re === 0 && z.im === 0) {
+    throw new CalcError("ln domain error: input cannot be zero", col);
   }
-  return requireFinite(Math.pow(base, exp), col);
+  return requireFinite(
+    new Complex(Math.log(Math.hypot(z.re, z.im)), Math.atan2(z.im, z.re)),
+    col,
+  );
+}
+
+function log10Complex(z: Complex, col: number): Complex {
+  if (z.re === 0 && z.im === 0) {
+    throw new CalcError("log10 domain error: input cannot be zero", col);
+  }
+  return requireFinite(lnComplex(z, col).div(Complex.real(Math.LN10)), col);
+}
+
+function powComplex(base: Complex, exp: Complex, col: number): Complex {
+  if (base.re === 0 && base.im === 0) {
+    if (exp.re === 0 && exp.im === 0) {
+      return Complex.real(1);
+    }
+    if (exp.re < 0 || (exp.re === 0 && exp.im !== 0)) {
+      throw new CalcError(
+        "0 cannot be raised to a negative or imaginary power",
+        col,
+      );
+    }
+    return Complex.real(0);
+  }
+  if (base.isReal && exp.isReal && (base.re > 0 || Number.isInteger(exp.re))) {
+    return requireFinite(Complex.real(Math.pow(base.re, exp.re)), col);
+  }
+  return expComplex(exp.mul(lnComplex(base, col)), col);
 }
 
 export function formatReal(
   value: number,
   precision: number = DEFAULT_PRECISION,
 ): string {
-  requireFinite(value);
+  if (!Number.isFinite(value)) {
+    throw new CalcError("non-finite result");
+  }
   const x = snapZero(value);
   if (x === 0) {
     return "0";
   }

@@ -263,8 +411,32 @@
   const digits = rawExp.slice(1).replace(/^0+/, "") || "0";
   return `${mantissa}e${sign}${digits}`;
 }
 
+export function formatComplex(
+  value: Complex,
+  precision: number = DEFAULT_PRECISION,
+): string {
+  requireFinite(value);
+  const z = value.snapped();
+  if (z.im === 0) {
+    return formatReal(z.re, precision);
+  }
+  if (z.re === 0) {
+    if (Math.abs(z.im - 1) < ZERO_SNAP) {
+      return "i";
+    }
+    if (Math.abs(z.im + 1) < ZERO_SNAP) {
+      return "-i";
+    }
+    return `${formatReal(z.im, precision)}i`;
+  }
+  const sign = z.im > 0 ? "+" : "-";
+  const aim = Math.abs(z.im);
+  const mag = Math.abs(aim - 1) < ZERO_SNAP ? "i" : `${formatReal(aim, precision)}i`;
+  return `${formatReal(z.re, precision)} ${sign} ${mag}`;
+}
+
 class Parser {
   readonly #tokens: readonly Token[];
   #pos = 0;
 

@@ -363,15 +535,15 @@
   }
 
   #parsePrimary(): Expr {
     const tok = this.#peek();
-    if (tok.kind === "number") {
+    if (tok.kind === "number" || tok.kind === "imag") {
       this.#advance();
-      return {
-        kind: "number",
-        value: requireFinite(Number(tok.text), tok.col),
-        col: tok.col,
-      };
+      const value = Number(tok.text);
+      if (!Number.isFinite(value)) {
+        throw new CalcError(`non-finite ${tok.kind} literal`, tok.col);
+      }
+      return { kind: tok.kind, value, col: tok.col };
     }
     if (tok.kind === "ident") {
       this.#advance();
       if (this.#peek().kind === "lparen") {

@@ -400,15 +572,16 @@
     throw new CalcError(`unexpected token '${tok.text}'`, tok.col);
   }
 }
 
-const CONSTANTS: Readonly<Record<string, number>> = {
-  pi: Math.PI,
-  e: Math.E,
-  tau: Math.PI * 2,
+const CONSTANTS: Readonly<Record<string, Complex>> = {
+  pi: Complex.real(Math.PI),
+  e: Complex.real(Math.E),
+  tau: Complex.real(Math.PI * 2),
+  i: Complex.imag(1),
 };
 
-function evalCall(expr: CallExpr): number {
+function evalCall(expr: CallExpr): Complex {
   const { name, col } = expr;
   const args = expr.args.map((arg) => evalExpr(arg));
   switch (name) {
     case "sqrt":

@@ -417,47 +590,32 @@
     case "ceil":
     case "round":
     case "ln":
     case "log10":
-    case "exp": {
+    case "exp":
+    case "conj":
+    case "re":
+    case "im":
+    case "arg": {
       if (args.length !== 1) {
         throw new CalcError(
           `function '${name}' expects 1 argument, got ${args.length}`,
           col,
         );
       }
-      const x = args[0] ?? 0;
-      if (name === "sqrt") {
-        if (x < 0) {
-          throw new CalcError("sqrt domain error: negative input", col);
-        }
-        return Math.sqrt(x);
-      }
-      if (name === "abs") {
-        return Math.abs(x);
-      }
-      if (name === "floor") {
-        return Math.floor(x);
-      }
-      if (name === "ceil") {
-        return Math.ceil(x);
-      }
-      if (name === "round") {
-        return roundHalfAway(x);
-      }
-      if (name === "ln") {
-        if (x <= 0) {
-          throw new CalcError("ln domain error: input must be positive", col);
-        }
-        return Math.log(x);
-      }
-      if (name === "log10") {
-        if (x <= 0) {
-          throw new CalcError("log10 domain error: input must be positive", col);
-        }
-        return Math.log10(x);
-      }
-      return requireFinite(Math.exp(x), col);
+      const z = args[0] ?? Complex.real(0);
+      if (name === "sqrt") return sqrtComplex(z, col);
+      if (name === "abs") return Complex.real(Math.hypot(z.re, z.im));
+      if (name === "floor") return Complex.real(Math.floor(requireReal(z, name, col)));
+      if (name === "ceil") return Complex.real(Math.ceil(requireReal(z, name, col)));
+      if (name === "round") return Complex.real(roundHalfAway(requireReal(z, name, col)));
+      if (name === "ln") return lnComplex(z, col);
+      if (name === "log10") return log10Complex(z, col);
+      if (name === "exp") return expComplex(z, col);
+      if (name === "conj") return z.conj();
+      if (name === "re") return Complex.real(z.re);
+      if (name === "im") return Complex.real(z.im);
+      return Complex.real(Math.atan2(z.im, z.re));
     }
     case "min":
     case "max":
     case "pow": {

@@ -466,27 +624,33 @@
           `function '${name}' expects 2 arguments, got ${args.length}`,
           col,
         );
       }
-      const a = args[0] ?? 0;
-      const b = args[1] ?? 0;
+      const a = args[0] ?? Complex.real(0);
+      const b = args[1] ?? Complex.real(0);
       if (name === "min") {
-        return Math.min(a, b);
+        return Complex.real(
+          Math.min(requireReal(a, name, col), requireReal(b, name, col)),
+        );
       }
       if (name === "max") {
-        return Math.max(a, b);
+        return Complex.real(
+          Math.max(requireReal(a, name, col), requireReal(b, name, col)),
+        );
       }
-      return powReal(a, b, col);
+      return powComplex(a, b, col);
     }
     default:
       throw new CalcError(`unknown function '${name}'`, col);
   }
 }
 
-export function evalExpr(expr: Expr): number {
+export function evalExpr(expr: Expr): Complex {
   switch (expr.kind) {
     case "number":
-      return expr.value;
+      return Complex.real(expr.value);
+    case "imag":
+      return Complex.imag(expr.value);
     case "ident": {
       const val = CONSTANTS[expr.name];
       if (val === undefined) {
         throw new CalcError(`unknown identifier '${expr.name}'`, expr.col);

@@ -494,40 +658,44 @@
       return val;
     }
     case "unary": {
       const val = evalExpr(expr.operand);
-      return expr.op === "+" ? val : -val;
+      return expr.op === "+" ? val.pos() : val.neg();
     }
     case "binary": {
       const a = evalExpr(expr.left);
       const b = evalExpr(expr.right);
       switch (expr.op) {
         case "+":
-          return requireFinite(a + b, expr.col);
+          return requireFinite(a.add(b), expr.col);
         case "-":
-          return requireFinite(a - b, expr.col);
+          return requireFinite(a.sub(b), expr.col);
         case "*":
-          return requireFinite(a * b, expr.col);
+          return requireFinite(a.mul(b), expr.col);
         case "/":
-          if (b === 0) {
+          try {
+            return requireFinite(a.div(b), expr.col);
+          } catch {
             throw new CalcError("division by zero", expr.col);
           }
-          return requireFinite(a / b, expr.col);
-        case "%":
-          if (b === 0) {
+        case "%": {
+          const ra = requireReal(a, "%", expr.col);
+          const rb = requireReal(b, "%", expr.col);
+          if (rb === 0) {
             throw new CalcError("modulo by zero", expr.col);
           }
-          return requireFinite(a % b, expr.col);
+          return requireFinite(Complex.real(ra % rb), expr.col);
+        }
         case "^":
-          return powReal(a, b, expr.col);
+          return powComplex(a, b, expr.col);
       }
     }
     case "call":
       return evalCall(expr);
   }
 }
 
-export function evaluate(expr: string): number {
+export function evaluate(expr: string): Complex {
   const ast = new Parser(new Lexer(expr).tokenize()).parseAll();
   return requireFinite(evalExpr(ast));
 }
 

@@ -581,9 +749,9 @@
     streams.stderr("usage: calcus [--] <expr>...\n");
     return 2;
   }
   try {
-    streams.stdout(`${formatReal(evaluate(expr))}\n`);
+    streams.stdout(`${formatComplex(evaluate(expr))}\n`);
     return 0;
   } catch (err) {
     if (err instanceof CalcError) {
       streams.stderr(`${err.formatDiagnostic()}\n`);
```

</details>
