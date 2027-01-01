### Diff Summary

**4 files changed**: **-158** deletions, **+370** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `javascript/Makefile` | `312B` | -1 | +1 |
| `javascript/README.md` | `455B +19B` | -3 | +3 |
| `javascript/calcus.js` | `21kB +5kB` | -126 | +335 |
| `javascript/calcus.test.js` | `4.1kB +418B` | -28 | +31 |

<details open>
<summary><b>javascript/Makefile</b> <code>(312B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(NODE) --test calcus.test.js
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>javascript/README.md</b> <code>(455B +19B: -3 +3)</code></summary>

```diff
@@ -4,11 +4,11 @@
 standard library (no TypeScript build step, no third-party dependencies).
 
 ## Current stage
 
-Stage 3 — explicit frozen AST, right-associative exponentiation (`^`),
-constants (`pi`, `e`, `tau`), and real-valued built-in functions with arity
-and domain validation.
+Stage 4 — `Complex` scalar type with ES2022 private `#re`/`#im` fields,
+imaginary literals (`3i`, `i`), complex extensions for `sqrt`/`exp`/`ln`/
+`log10`/`pow`, and `conj`/`re`/`im`/`arg`.
 
 ## Usage
 
 ```sh
```

</details>

<details open>
<summary><b>javascript/calcus.js</b> <code>(21kB +5kB: -126 +335)</code></summary>

```diff
@@ -1,11 +1,11 @@
 #!/usr/bin/env node
 /**
- * @file calcus — command-line arithmetic expression calculator (Stage 3).
+ * @file calcus — command-line scientific expression calculator (Stage 4).
  *
- * Introduces frozen AST node factories, right-associative exponentiation,
- * mathematical constants (`pi`, `e`, `tau`), and a `Map`-backed built-in
- * function dispatch table.
+ * Replaces scalar real evaluation with an immutable `Complex` value class
+ * backed by ES2022 private `#re`/`#im` fields, supporting imaginary literals
+ * (`3i`, `i`) and principal-branch complex operations.
  */
 
 import path from "node:path";
 import { fileURLToPath } from "node:url";

@@ -15,8 +15,9 @@
 
 /** Frozen token-kind enumeration for lexical analysis. */
 export const TokenKind = Object.freeze({
   NUMBER: "number",
+  IMAG: "imag",
   IDENT: "ident",
   PLUS: "plus",
   MINUS: "minus",
   STAR: "star",

@@ -68,8 +69,220 @@
       : `error: ${this.message}`;
   }
 }
 
+/**
+ * Eliminates `-0` and residual floating-point noise below `ZERO_SNAP`.
+ *
+ * @param {number} x
+ * @returns {number}
+ */
+export function snapZero(x) {
+  return Math.abs(x) < ZERO_SNAP ? 0 : x;
+}
+
+/**
+ * Ensures `value` is finite, otherwise throws a `CalcError`.
+ *
+ * @param {number} value
+ * @param {number | null} [col=null]
+ * @returns {number}
+ */
+export function requireFinite(value, col = null) {
+  if (!Number.isFinite(value)) {
+    throw new CalcError("non-finite result", col);
+  }
+  return value;
+}
+
+/**
+ * Rounds half away from zero (unlike `Math.round`, which rounds `-0.5` to `0`).
+ *
+ * @param {number} x
+ * @returns {number}
+ */
+function roundHalfAway(x) {
+  return x >= 0 ? Math.floor(x + 0.5) : Math.ceil(x - 0.5);
+}
+
+/**
+ * Immutable complex number using ES2022 private fields.
+ */
+export class Complex {
+  /** @type {number} */
+  #re;
+  /** @type {number} */
+  #im;
+
+  /**
+   * @param {number} re Real component.
+   * @param {number} [im=0] Imaginary component.
+   */
+  constructor(re, im = 0) {
+    this.#re = re;
+    this.#im = im;
+  }
+
+  /** @param {number} re */
+  static real(re) {
+    return new Complex(re, 0);
+  }
+
+  /** @param {number} im */
+  static imag(im) {
+    return new Complex(0, im);
+  }
+
+  /**
+   * Constructs a finite complex number, throwing on NaN/Infinity.
+   *
+   * @param {number} re
+   * @param {number} im
+   * @param {number | null} [col=null]
+   * @returns {Complex}
+   */
+  static from(re, im, col = null) {
+    const r = requireFinite(re, col);
+    const i = requireFinite(im, col);
+    return new Complex(r === 0 ? 0 : r, i === 0 ? 0 : i);
+  }
+
+  /** @returns {number} */
+  get re() {
+    return this.#re;
+  }
+
+  /** @returns {number} */
+  get im() {
+    return this.#im;
+  }
+
+  /** @returns {boolean} */
+  get isReal() {
+    return Math.abs(this.#im) < ZERO_SNAP;
+  }
+
+  /** @returns {number} */
+  get modulus() {
+    return Math.hypot(this.#re, this.#im);
+  }
+
+  /**
+   * Extracts the real component, throwing if the imaginary part is non-zero.
+   *
+   * @param {string} context
+   * @param {number | null} [col=null]
+   * @returns {number}
+   */
+  requireReal(context, col = null) {
+    if (!this.isReal) {
+      throw new CalcError(`${context} requires a real value`, col);
+    }
+    return this.#re;
+  }
+
+  /** @param {Complex} rhs @param {number | null} [col=null] */
+  add(rhs, col = null) {
+    return Complex.from(this.#re + rhs.#re, this.#im + rhs.#im, col);
+  }
+
+  /** @param {Complex} rhs @param {number | null} [col=null] */
+  sub(rhs, col = null) {
+    return Complex.from(this.#re - rhs.#re, this.#im - rhs.#im, col);
+  }
+
+  /** @param {Complex} rhs @param {number | null} [col=null] */
+  mul(rhs, col = null) {
+    return Complex.from(
+      this.#re * rhs.#re - this.#im * rhs.#im,
+      this.#re * rhs.#im + this.#im * rhs.#re,
+      col,
+    );
+  }
+
+  /** @param {Complex} rhs @param {number | null} [col=null] */
+  div(rhs, col = null) {
+    const denom = rhs.#re * rhs.#re + rhs.#im * rhs.#im;
+    if (denom === 0) {
+      throw new CalcError("division by zero", col);
+    }
+    return Complex.from(
+      (this.#re * rhs.#re + this.#im * rhs.#im) / denom,
+      (this.#im * rhs.#re - this.#re * rhs.#im) / denom,
+      col,
+    );
+  }
+
+  /** @param {number | null} [col=null] */
+  neg(col = null) {
+    return Complex.from(-this.#re, -this.#im, col);
+  }
+
+  /** @param {number | null} [col=null] */
+  conj(col = null) {
+    return Complex.from(this.#re, -this.#im, col);
+  }
+
+  /** @param {number | null} [col=null] */
+  arg(col = null) {
+    return requireFinite(Math.atan2(this.#im, this.#re), col);
+  }
+
+  /** @param {number | null} [col=null] */
+  sqrt(col = null) {
+    if (this.isReal && this.#re >= 0) {
+      return Complex.from(Math.sqrt(this.#re), 0, col);
+    }
+    const r = this.modulus;
+    const re = Math.sqrt(Math.max(0, (r + this.#re) / 2));
+    const imMag = Math.sqrt(Math.max(0, (r - this.#re) / 2));
+    return Complex.from(re, this.#im < 0 ? -imMag : imMag, col);
+  }
+
+  /** @param {number | null} [col=null] */
+  exp(col = null) {
+    const mag = Math.exp(this.#re);
+    return Complex.from(mag * Math.cos(this.#im), mag * Math.sin(this.#im), col);
+  }
+
+  /** @param {number | null} [col=null] */
+  ln(col = null) {
+    const r = this.modulus;
+    if (r === 0) {
+      throw new CalcError("ln domain error (argument is 0)", col);
+    }
+    return Complex.from(Math.log(r), Math.atan2(this.#im, this.#re), col);
+  }
+
+  /** @param {number | null} [col=null] */
+  log10(col = null) {
+    if (this.modulus === 0) {
+      throw new CalcError("log10 domain error (argument is 0)", col);
+    }
+    return this.ln(col).div(Complex.real(Math.LN10), col);
+  }
+
+  /** @param {Complex} exp @param {number | null} [col=null] */
+  pow(exp, col = null) {
+    if (this.modulus === 0) {
+      if (exp.isReal && exp.#re === 0) {
+        return Complex.real(1);
+      }
+      if (exp.#re < 0 || (exp.#re === 0 && !exp.isReal)) {
+        throw new CalcError("0 cannot be raised to this exponent", col);
+      }
+      return Complex.real(0);
+    }
+    if (this.isReal && exp.isReal && this.#re > 0) {
+      return Complex.from(this.#re ** exp.#re, 0, col);
+    }
+    if (this.isReal && exp.isReal && Number.isInteger(exp.#re)) {
+      return Complex.from(this.#re ** exp.#re, 0, col);
+    }
+    return this.ln(col).mul(exp, col).exp(col);
+  }
+}
+
 const WS_RE = /[ \t\n\r]+/y;
 const NUMBER_RE = /(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?/y;
 const IDENT_RE = /[A-Za-z_][A-Za-z0-9_]*/y;
 

@@ -104,14 +317,23 @@
 
     NUMBER_RE.lastIndex = index;
     const numMatch = NUMBER_RE.exec(source);
     if (numMatch) {
-      const text = numMatch[0];
+      let text = numMatch[0];
       const value = Number(text);
       if (!Number.isFinite(value)) {
         throw new CalcError("number literal out of range", col);
       }
       index = NUMBER_RE.lastIndex;
+      if (source[index] === "i") {
+        const next = source[index + 1];
+        if (next === undefined || !/[A-Za-z0-9_]/.test(next)) {
+          text += "i";
+          index += 1;
+          yield Object.freeze({ kind: TokenKind.IMAG, text, value, col });
+          continue;
+        }
+      }
       yield Object.freeze({ kind: TokenKind.NUMBER, text, value, col });
       continue;
     }
 

@@ -146,66 +368,8 @@
     col: byteColumn(source, source.length),
   });
 }
 
-/**
- * Eliminates `-0` and residual floating-point noise below `ZERO_SNAP`.
- *
- * @param {number} x
- * @returns {number}
- */
-export function snapZero(x) {
-  return Math.abs(x) < ZERO_SNAP ? 0 : x;
-}
-
-/**
- * Ensures `value` is finite, otherwise throws a `CalcError`.
- *
- * @param {number} value
- * @param {number | null} [col=null]
- * @returns {number}
- */
-export function requireFinite(value, col = null) {
-  if (!Number.isFinite(value)) {
-    throw new CalcError("non-finite result", col);
-  }
-  return value;
-}
-
-/**
- * Rounds half away from zero (unlike `Math.round`, which rounds `-0.5` to `0`).
- *
- * @param {number} x
- * @returns {number}
- */
-function roundHalfAway(x) {
-  return x >= 0 ? Math.floor(x + 0.5) : Math.ceil(x - 0.5);
-}
-
-/**
- * Raises real `base` to real `exp` with Stage 3 domain checks (`0^0 = 1`).
- *
- * @param {number} base
- * @param {number} exp
- * @param {number} col
- * @returns {number}
- */
-function powReal(base, exp, col) {
-  if (base === 0) {
-    if (exp === 0) {
-      return 1;
-    }
-    if (exp < 0) {
-      throw new CalcError("0 cannot be raised to a negative power", col);
-    }
-    return 0;
-  }
-  if (base < 0 && !Number.isInteger(exp)) {
-    throw new CalcError("negative base with non-integer exponent", col);
-  }
-  return requireFinite(base ** exp, col);
-}
-
 /**
  * Strips trailing zeros and an optional trailing decimal point.
  *
  * @param {string} s

@@ -245,11 +409,43 @@
   const digits = expStr.slice(eIdx + 2).replace(/^0+/, "") || "0";
   return `${mantissa}e${sign}${digits}`;
 }
 
+/**
+ * Formats a complex value according to calcus canonical rules.
+ *
+ * @param {Complex} value
+ * @param {number} [precision=DEFAULT_PRECISION]
+ * @returns {string}
+ */
+export function formatComplex(value, precision = DEFAULT_PRECISION) {
+  const re = snapZero(requireFinite(value.re));
+  const im = snapZero(requireFinite(value.im));
+
+  if (im === 0) {
+    return formatReal(re, precision);
+  }
+  if (re === 0) {
+    if (Math.abs(im - 1) < ZERO_SNAP) {
+      return "i";
+    }
+    if (Math.abs(im + 1) < ZERO_SNAP) {
+      return "-i";
+    }
+    return `${formatReal(im, precision)}i`;
+  }
+
+  const sign = im > 0 ? "+" : "-";
+  const absIm = Math.abs(im);
+  const mag =
+    Math.abs(absIm - 1) < ZERO_SNAP ? "i" : `${formatReal(absIm, precision)}i`;
+  return `${formatReal(re, precision)} ${sign} ${mag}`;
+}
+
 /** Frozen AST node constructors. */
 export const ast = Object.freeze({
   number: (value, col) => Object.freeze({ kind: "number", value, col }),
+  imag: (value, col) => Object.freeze({ kind: "imag", value, col }),
   ident: (name, col) => Object.freeze({ kind: "ident", name, col }),
   unary: (op, operand, col) => Object.freeze({ kind: "unary", op, operand, col }),
   binary: (op, left, right, col) =>
     Object.freeze({ kind: "binary", op, left, right, col }),

@@ -258,66 +454,76 @@
 });
 
 /** Built-in mathematical constants. */
 export const CONSTANTS = new Map([
-  ["pi", Math.PI],
-  ["e", Math.E],
-  ["tau", 2 * Math.PI],
+  ["pi", Complex.real(Math.PI)],
+  ["e", Complex.real(Math.E)],
+  ["tau", Complex.real(2 * Math.PI)],
+  ["i", Complex.imag(1)],
 ]);
 
-/** Built-in real-valued function dispatch table. */
+/** Built-in real/complex function dispatch table. */
 export const BUILTINS = new Map([
+  ["sqrt", { arity: 1, fn: ([z], col) => z.sqrt(col) }],
+  ["abs", { arity: 1, fn: ([z], col) => Complex.from(z.modulus, 0, col) }],
   [
-    "sqrt",
+    "floor",
     {
       arity: 1,
-      fn: ([x], col) => {
-        if (x < 0) {
-          throw new CalcError("sqrt of negative number", col);
-        }
-        return requireFinite(Math.sqrt(x), col);
-      },
-    },
-  ],
-  ["abs", { arity: 1, fn: ([x], col) => requireFinite(Math.abs(x), col) }],
-  ["floor", { arity: 1, fn: ([x], col) => requireFinite(Math.floor(x), col) }],
-  ["ceil", { arity: 1, fn: ([x], col) => requireFinite(Math.ceil(x), col) }],
-  ["round", { arity: 1, fn: ([x], col) => requireFinite(roundHalfAway(x), col) }],
-  [
-    "ln",
-    {
-      arity: 1,
-      fn: ([x], col) => {
-        if (x <= 0) {
-          throw new CalcError("ln domain error (expected > 0)", col);
-        }
-        return requireFinite(Math.log(x), col);
-      },
+      fn: ([z], col) => Complex.from(Math.floor(z.requireReal("floor", col)), 0, col),
     },
   ],
   [
-    "log10",
+    "ceil",
     {
       arity: 1,
-      fn: ([x], col) => {
-        if (x <= 0) {
-          throw new CalcError("log10 domain error (expected > 0)", col);
-        }
-        return requireFinite(Math.log10(x), col);
-      },
+      fn: ([z], col) => Complex.from(Math.ceil(z.requireReal("ceil", col)), 0, col),
     },
   ],
-  ["exp", { arity: 1, fn: ([x], col) => requireFinite(Math.exp(x), col) }],
-  ["min", { arity: 2, fn: ([a, b], col) => requireFinite(Math.min(a, b), col) }],
-  ["max", { arity: 2, fn: ([a, b], col) => requireFinite(Math.max(a, b), col) }],
-  ["pow", { arity: 2, fn: ([a, b], col) => powReal(a, b, col) }],
+  [
+    "round",
+    {
+      arity: 1,
+      fn: ([z], col) =>
+        Complex.from(roundHalfAway(z.requireReal("round", col)), 0, col),
+    },
+  ],
+  ["ln", { arity: 1, fn: ([z], col) => z.ln(col) }],
+  ["log10", { arity: 1, fn: ([z], col) => z.log10(col) }],
+  ["exp", { arity: 1, fn: ([z], col) => z.exp(col) }],
+  ["conj", { arity: 1, fn: ([z], col) => z.conj(col) }],
+  ["re", { arity: 1, fn: ([z], col) => Complex.from(z.re, 0, col) }],
+  ["im", { arity: 1, fn: ([z], col) => Complex.from(z.im, 0, col) }],
+  ["arg", { arity: 1, fn: ([z], col) => Complex.from(z.arg(col), 0, col) }],
+  [
+    "min",
+    {
+      arity: 2,
+      fn: ([a, b], col) =>
+        Complex.from(
+          Math.min(a.requireReal("min", col), b.requireReal("min", col)),
+          0,
+          col,
+        ),
+    },
+  ],
+  [
+    "max",
+    {
+      arity: 2,
+      fn: ([a, b], col) =>
+        Complex.from(
+          Math.max(a.requireReal("max", col), b.requireReal("max", col)),
+          0,
+          col,
+        ),
+    },
+  ],
+  ["pow", { arity: 2, fn: ([a, b], col) => a.pow(b, col) }],
 ]);
 
 /**
  * Recursive-descent AST parser with ES2022 private state.
- *
- * Precedence (lowest to highest): `+`/`-`, `*`/`/`/`%`, unary `+`/`-`,
- * right-associative `^`, primary (number, constant, call, grouping).
  */
 export class Parser {
   /** @type {ReadonlyArray<{ kind: string, text: string, value: number, col: number }>} */
   #tokens;

@@ -347,9 +553,8 @@
 
   /**
    * @param {string} kind
    * @param {string} message
-   * @returns {{ kind: string, text: string, value: number, col: number }}
    */
   #expect(kind, message) {
     const tok = this.#peek();
     if (tok.kind !== kind) {

@@ -426,8 +631,12 @@
     if (tok.kind === TokenKind.NUMBER) {
       this.#advance();
       return ast.number(tok.value, tok.col);
     }
+    if (tok.kind === TokenKind.IMAG) {
+      this.#advance();
+      return ast.imag(tok.value, tok.col);
+    }
     if (tok.kind === TokenKind.IDENT) {
       this.#advance();
       if (this.#peek().kind === TokenKind.LPAREN) {
         return this.#parseCall(tok);

@@ -446,10 +655,8 @@
     throw new CalcError("expected expression", tok.col);
   }
 
   /**
-   * Parses a function call argument list after consuming its identifier.
-   *
    * @param {{ text: string, col: number }} ident
    * @returns {Readonly<object>}
    */
   #parseCall(ident) {

@@ -467,49 +674,51 @@
   }
 }
 
 /**
- * Evaluates a Stage 3 AST node into a finite real number.
+ * Evaluates a Stage 4 AST node into a finite `Complex` value.
  *
  * @param {Readonly<object>} node
- * @returns {number}
+ * @returns {Complex}
  */
 export function evaluate(node) {
   switch (node.kind) {
     case "number":
-      return requireFinite(node.value, node.col);
+      return Complex.from(node.value, 0, node.col);
+    case "imag":
+      return Complex.from(0, node.value, node.col);
     case "ident": {
       if (!CONSTANTS.has(node.name)) {
         throw new CalcError(`unknown identifier '${node.name}'`, node.col);
       }
       return CONSTANTS.get(node.name);
     }
     case "unary": {
       const value = evaluate(node.operand);
-      return requireFinite(node.op === "-" ? -value : value, node.col);
+      return node.op === "-" ? value.neg(node.col) : value;
     }
     case "binary": {
       const lhs = evaluate(node.left);
       const rhs = evaluate(node.right);
       switch (node.op) {
         case "+":
-          return requireFinite(lhs + rhs, node.col);
+          return lhs.add(rhs, node.col);
         case "-":
-          return requireFinite(lhs - rhs, node.col);
+          return lhs.sub(rhs, node.col);
         case "*":
-          return requireFinite(lhs * rhs, node.col);
+          return lhs.mul(rhs, node.col);
         case "/":
-          if (rhs === 0) {
-            throw new CalcError("division by zero", node.col);
-          }
-          return requireFinite(lhs / rhs, node.col);
-        case "%":
-          if (rhs === 0) {
+          return lhs.div(rhs, node.col);
+        case "%": {
+          const a = lhs.requireReal("modulo", node.col);
+          const b = rhs.requireReal("modulo", node.col);
+          if (b === 0) {
             throw new CalcError("modulo by zero", node.col);
           }
-          return requireFinite(lhs % rhs, node.col);
+          return Complex.from(a % b, 0, node.col);
+        }
         case "^":
-          return powReal(lhs, rhs, node.col);
+          return lhs.pow(rhs, node.col);
         default:
           throw new CalcError(`unsupported operator '${node.op}'`, node.col);
       }
     }

@@ -532,12 +741,12 @@
   }
 }
 
 /**
- * Parses and evaluates a Stage 3 expression.
+ * Parses and evaluates a Stage 4 expression.
  *
- * @param {string} source Input expression string.
- * @returns {number}
+ * @param {string} source
+ * @returns {Complex}
  */
 export function evalExpression(source) {
   return evaluate(new Parser(tokenize(source)).parse());
 }

@@ -573,9 +782,9 @@
  * CLI entry point.
  *
  * @param {string[]} [argv=process.argv.slice(2)]
  * @param {{ stdout?: NodeJS.WritableStream, stderr?: NodeJS.WritableStream }} [io={}]
- * @returns {number} Exit status code (`0`, `1`, or `2`).
+ * @returns {number}
  */
 export function main(argv = process.argv.slice(2), io = {}) {
   const stdout = io.stdout ?? process.stdout;
   const stderr = io.stderr ?? process.stderr;

@@ -587,9 +796,9 @@
   }
 
   try {
     const value = evalExpression(parsed.expr);
-    stdout.write(`${formatReal(value)}\n`);
+    stdout.write(`${formatComplex(value)}\n`);
     return 0;
   } catch (err) {
     if (err instanceof CalcError) {
       stderr.write(`${err.format()}\n`);
```

</details>

<details open>
<summary><b>javascript/calcus.test.js</b> <code>(4.1kB +418B: -28 +31)</code></summary>

```diff
@@ -1,17 +1,19 @@
 /**
- * Complementary unit tests for calcus Stage 3 (uncovered internal branches).
+ * Complementary unit tests for calcus Stage 4 (uncovered internal branches).
  */
 
 import assert from "node:assert/strict";
 import { Writable } from "node:stream";
 import { describe, it } from "node:test";
 
 import {
   CalcError,
+  Complex,
   byteColumn,
   evalExpression,
   evaluate,
+  formatComplex,
   formatReal,
   main,
   requireFinite,
   snapZero,

@@ -44,43 +46,44 @@
     },
   };
 }
 
-describe("stage 3 AST, power, constants, and builtins", () => {
-  it("computes UTF-8 byte columns and lexical errors", () => {
-    assert.equal(byteColumn("1 + é", 4), 5);
-    assert.throws(() => [...tokenize("1e999")], /out of range/);
-    assert.throws(() => evalExpression("1 + é"), (e) => {
-      return e instanceof CalcError && e.col === 5;
-    });
+describe("stage 4 complex numbers and formatting", () => {
+  it("computes complex branch cuts, powers, and formatting edge cases", () => {
+    assert.equal(formatComplex(Complex.imag(1)), "i");
+    assert.equal(formatComplex(Complex.imag(-1)), "-i");
+    assert.equal(formatComplex(new Complex(1, -1)), "1 - i");
+    assert.equal(formatComplex(new Complex(3, 4)), "3 + 4i");
+    assert.equal(formatComplex(new Complex(0, 2.5)), "2.5i");
+    assert.equal(formatComplex(new Complex(2, 1e-13)), "2");
+    assert.equal(formatComplex(evalExpression("sqrt(-4)")), "2i");
+    assert.equal(formatComplex(evalExpression("sqrt(3 - 4i)")), "2 - i");
+    assert.equal(formatComplex(evalExpression("0^0")), "1");
+    assert.equal(formatComplex(evalExpression("0^3")), "0");
+    assert.equal(formatComplex(evalExpression("(-2)^3")), "-8");
+    assert.equal(formatComplex(evalExpression("round(-0.5)")), "-1");
   });
 
-  it("evaluates unary vs power precedence and round half away from zero", () => {
-    assert.equal(evalExpression("-2^2"), -4);
-    assert.equal(evalExpression("(-2)^2"), 4);
-    assert.equal(evalExpression("2^3^2"), 512);
-    assert.equal(evalExpression("0^0"), 1);
-    assert.equal(evalExpression("0^5"), 0);
-    assert.equal(evalExpression("round(-0.5)"), -1);
-    assert.equal(evalExpression("round(0.5)"), 1);
-    assert.equal(evalExpression("pow(-2, 3)"), -8);
-  });
-
-  it("validates arity, domain, identifiers, and malformed AST nodes", () => {
-    assert.throws(() => evalExpression("1 / 0"), /division by zero/);
+  it("enforces real-only and domain constraints", () => {
+    assert.throws(() => evalExpression("i % 2"), /requires a real value/);
+    assert.throws(() => evalExpression("floor(i)"), /requires a real value/);
+    assert.throws(() => evalExpression("min(1, i)"), /requires a real value/);
     assert.throws(() => evalExpression("5 % 0"), /modulo by zero/);
-    assert.throws(() => evalExpression("0^-2"), /negative power/);
-    assert.throws(() => evalExpression("(-2)^0.5"), /non-integer exponent/);
-    assert.throws(() => evalExpression("sqrt(-1)"), /negative number/);
+    assert.throws(() => evalExpression("1 / 0"), /division by zero/);
+    assert.throws(() => evalExpression("0^-1"), /raised to this exponent/);
+    assert.throws(() => evalExpression("0^i"), /raised to this exponent/);
     assert.throws(() => evalExpression("ln(0)"), /ln domain error/);
-    assert.throws(() => evalExpression("log10(-3)"), /log10 domain error/);
+    assert.throws(() => evalExpression("log10(0)"), /log10 domain error/);
     assert.throws(() => evalExpression("foo"), /unknown identifier/);
     assert.throws(() => evalExpression("bar(1)"), /unknown function/);
-    assert.throws(() => evalExpression("sqrt()"), /expects 1 argument/);
+    assert.throws(() => evalExpression("conj()"), /expects 1 argument/);
     assert.throws(() => evalExpression("()"), /empty parentheses/);
     assert.throws(() => evalExpression("min(1, 2"), /expected '\)'/);
     assert.throws(() => evalExpression("1 2"), /unexpected token/);
     assert.throws(() => evalExpression("+"), /expected expression/);
+    assert.throws(() => evalExpression("1 + é"), /unexpected character/);
+    assert.throws(() => [...tokenize("1e999")], /out of range/);
+    assert.throws(() => evaluate({ kind: "bogus", col: 1 }), /invalid AST/);
     assert.throws(
       () =>
         evaluate({
           kind: "binary",

@@ -90,12 +93,12 @@
           col: 2,
         }),
       /unsupported operator/,
     );
-    assert.throws(() => evaluate({ kind: "bogus", col: 1 }), /invalid AST/);
   });
 
-  it("formats numbers and handles CLI exit codes", () => {
+  it("handles real formatting helpers and CLI exit codes", () => {
+    assert.equal(byteColumn("1 + é", 4), 5);
     assert.equal(Object.is(snapZero(-0), 0), true);
     assert.equal(formatReal(1e12), "1e12");
     assert.equal(formatReal(2.5e-7), "2.5e-7");
     assert.equal(formatReal(-0.000001, 2), "0");

@@ -105,11 +108,11 @@
     assert.equal(main([], missing), 2);
     const unknown = captureIo();
     assert.equal(main(["--bogus"], unknown), 2);
     const ok = captureIo();
-    assert.equal(main(["tau", "/", "2"], ok), 0);
-    assert.equal(ok.out, "3.141592654\n");
+    assert.equal(main(["(1+i)*(1-i)"], ok), 0);
+    assert.equal(ok.out, "2\n");
     const bad = captureIo();
-    assert.equal(main(["sqrt(-1)"], bad), 1);
+    assert.equal(main(["ln(0)"], bad), 1);
     assert.match(bad.err, /error\[col 1\]/);
   });
 });
```

</details>
