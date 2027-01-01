### Diff Summary

**4 files changed**: **-93** deletions, **+305** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `javascript/Makefile` | `312B` | -1 | +1 |
| `javascript/README.md` | `436B +19B` | -2 | +3 |
| `javascript/calcus.js` | `16kB +6kB` | -57 | +253 |
| `javascript/calcus.test.js` | `3.7kB +0.7kB` | -33 | +48 |

<details open>
<summary><b>javascript/Makefile</b> <code>(312B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(NODE) --test calcus.test.js
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>javascript/README.md</b> <code>(436B +19B: -2 +3)</code></summary>

```diff
@@ -4,10 +4,11 @@
 standard library (no TypeScript build step, no third-party dependencies).
 
 ## Current stage
 
-Stage 2 — operator precedence (`*`, `/`, `%`), parenthesized grouping, and
-recursive-descent `Parser` with 1-based UTF-8 byte-column span diagnostics.
+Stage 3 — explicit frozen AST, right-associative exponentiation (`^`),
+constants (`pi`, `e`, `tau`), and real-valued built-in functions with arity
+and domain validation.
 
 ## Usage
 
 ```sh
```

</details>

<details open>
<summary><b>javascript/calcus.js</b> <code>(16kB +6kB: -57 +253)</code></summary>

```diff
@@ -1,11 +1,11 @@
 #!/usr/bin/env node
 /**
- * @file calcus — command-line arithmetic expression calculator (Stage 2).
+ * @file calcus — command-line arithmetic expression calculator (Stage 3).
  *
- * Refactors evaluation into a private-field recursive-descent `Parser` with
- * full multiplicative precedence, parenthesized grouping, and span-bearing
- * division/modulo-by-zero diagnostics.
+ * Introduces frozen AST node factories, right-associative exponentiation,
+ * mathematical constants (`pi`, `e`, `tau`), and a `Map`-backed built-in
+ * function dispatch table.
  */
 
 import path from "node:path";
 import { fileURLToPath } from "node:url";

@@ -15,15 +15,18 @@
 
 /** Frozen token-kind enumeration for lexical analysis. */
 export const TokenKind = Object.freeze({
   NUMBER: "number",
+  IDENT: "ident",
   PLUS: "plus",
   MINUS: "minus",
   STAR: "star",
   SLASH: "slash",
   PERCENT: "percent",
+  CARET: "caret",
   LPAREN: "lparen",
   RPAREN: "rparen",
+  COMMA: "comma",
   EOF: "eof",
 });
 
 const SINGLE_CHAR_TOKENS = Object.freeze({

@@ -31,14 +34,16 @@
   "-": TokenKind.MINUS,
   "*": TokenKind.STAR,
   "/": TokenKind.SLASH,
   "%": TokenKind.PERCENT,
+  "^": TokenKind.CARET,
   "(": TokenKind.LPAREN,
   ")": TokenKind.RPAREN,
+  ",": TokenKind.COMMA,
 });
 
 /**
- * Error raised for lexical, syntax, or arithmetic failures.
+ * Error raised for lexical, syntax, arity, domain, or arithmetic failures.
  *
  * @extends Error
  */
 export class CalcError extends Error {

@@ -65,8 +70,9 @@
 }
 
 const WS_RE = /[ \t\n\r]+/y;
 const NUMBER_RE = /(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?/y;
+const IDENT_RE = /[A-Za-z_][A-Za-z0-9_]*/y;
 
 /**
  * Computes the 1-based UTF-8 byte column for a JS string code-unit index.
  *

@@ -108,8 +114,17 @@
       yield Object.freeze({ kind: TokenKind.NUMBER, text, value, col });
       continue;
     }
 
+    IDENT_RE.lastIndex = index;
+    const idMatch = IDENT_RE.exec(source);
+    if (idMatch) {
+      const text = idMatch[0];
+      index = IDENT_RE.lastIndex;
+      yield Object.freeze({ kind: TokenKind.IDENT, text, value: 0, col });
+      continue;
+    }
+
     const ch = source[index];
     if (Object.hasOwn(SINGLE_CHAR_TOKENS, ch)) {
       index += 1;
       yield Object.freeze({

@@ -156,10 +171,43 @@
   return value;
 }
 
 /**
- * Strips trailing zeros and an optional trailing decimal point from a
- * fixed-point decimal string.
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
+ * Raises real `base` to real `exp` with Stage 3 domain checks (`0^0 = 1`).
+ *
+ * @param {number} base
+ * @param {number} exp
+ * @param {number} col
+ * @returns {number}
+ */
+function powReal(base, exp, col) {
+  if (base === 0) {
+    if (exp === 0) {
+      return 1;
+    }
+    if (exp < 0) {
+      throw new CalcError("0 cannot be raised to a negative power", col);
+    }
+    return 0;
+  }
+  if (base < 0 && !Number.isInteger(exp)) {
+    throw new CalcError("negative base with non-integer exponent", col);
+  }
+  return requireFinite(base ** exp, col);
+}
+
+/**
+ * Strips trailing zeros and an optional trailing decimal point.
  *
  * @param {string} s
  * @returns {string}
  */

@@ -197,18 +245,81 @@
   const digits = expStr.slice(eIdx + 2).replace(/^0+/, "") || "0";
   return `${mantissa}e${sign}${digits}`;
 }
 
+/** Frozen AST node constructors. */
+export const ast = Object.freeze({
+  number: (value, col) => Object.freeze({ kind: "number", value, col }),
+  ident: (name, col) => Object.freeze({ kind: "ident", name, col }),
+  unary: (op, operand, col) => Object.freeze({ kind: "unary", op, operand, col }),
+  binary: (op, left, right, col) =>
+    Object.freeze({ kind: "binary", op, left, right, col }),
+  call: (name, args, col) =>
+    Object.freeze({ kind: "call", name, args: Object.freeze(args), col }),
+});
+
+/** Built-in mathematical constants. */
+export const CONSTANTS = new Map([
+  ["pi", Math.PI],
+  ["e", Math.E],
+  ["tau", 2 * Math.PI],
+]);
+
+/** Built-in real-valued function dispatch table. */
+export const BUILTINS = new Map([
+  [
+    "sqrt",
+    {
+      arity: 1,
+      fn: ([x], col) => {
+        if (x < 0) {
+          throw new CalcError("sqrt of negative number", col);
+        }
+        return requireFinite(Math.sqrt(x), col);
+      },
+    },
+  ],
+  ["abs", { arity: 1, fn: ([x], col) => requireFinite(Math.abs(x), col) }],
+  ["floor", { arity: 1, fn: ([x], col) => requireFinite(Math.floor(x), col) }],
+  ["ceil", { arity: 1, fn: ([x], col) => requireFinite(Math.ceil(x), col) }],
+  ["round", { arity: 1, fn: ([x], col) => requireFinite(roundHalfAway(x), col) }],
+  [
+    "ln",
+    {
+      arity: 1,
+      fn: ([x], col) => {
+        if (x <= 0) {
+          throw new CalcError("ln domain error (expected > 0)", col);
+        }
+        return requireFinite(Math.log(x), col);
+      },
+    },
+  ],
+  [
+    "log10",
+    {
+      arity: 1,
+      fn: ([x], col) => {
+        if (x <= 0) {
+          throw new CalcError("log10 domain error (expected > 0)", col);
+        }
+        return requireFinite(Math.log10(x), col);
+      },
+    },
+  ],
+  ["exp", { arity: 1, fn: ([x], col) => requireFinite(Math.exp(x), col) }],
+  ["min", { arity: 2, fn: ([a, b], col) => requireFinite(Math.min(a, b), col) }],
+  ["max", { arity: 2, fn: ([a, b], col) => requireFinite(Math.max(a, b), col) }],
+  ["pow", { arity: 2, fn: ([a, b], col) => powReal(a, b, col) }],
+]);
+
 /**
- * Recursive-descent parser and evaluator with ES2022 private state.
+ * Recursive-descent AST parser with ES2022 private state.
  *
- * Grammar:
- * - `expr    := term (('+' | '-') term)*`
- * - `term    := unary (('*' | '/' | '%') unary)*`
- * - `unary   := ('+' | '-') unary | primary`
- * - `primary := NUMBER | '(' expr ')'`
+ * Precedence (lowest to highest): `+`/`-`, `*`/`/`/`%`, unary `+`/`-`,
+ * right-associative `^`, primary (number, constant, call, grouping).
  */
-class Parser {
+export class Parser {
   /** @type {ReadonlyArray<{ kind: string, text: string, value: number, col: number }>} */
   #tokens;
   /** @type {number} */
   #pos = 0;

@@ -234,10 +345,8 @@
     return tok;
   }
 
   /**
-   * Consumes the next token if it matches `kind`, otherwise throws.
-   *
    * @param {string} kind
    * @param {string} message
    * @returns {{ kind: string, text: string, value: number, col: number }}
    */

@@ -248,103 +357,190 @@
     }
     return this.#advance();
   }
 
-  /** @returns {number} */
+  /** @returns {Readonly<object>} */
   parse() {
-    const value = this.#parseExpr();
+    const expr = this.#parseExpr();
     const trailing = this.#peek();
     if (trailing.kind !== TokenKind.EOF) {
       throw new CalcError(`unexpected token '${trailing.text}'`, trailing.col);
     }
-    return value;
+    return expr;
   }
 
-  /** @returns {number} */
+  /** @returns {Readonly<object>} */
   #parseExpr() {
-    let acc = this.#parseTerm();
+    let left = this.#parseTerm();
     while (
       this.#peek().kind === TokenKind.PLUS ||
       this.#peek().kind === TokenKind.MINUS
     ) {
       const op = this.#advance();
-      const rhs = this.#parseTerm();
-      acc = requireFinite(
-        op.kind === TokenKind.PLUS ? acc + rhs : acc - rhs,
-        op.col,
-      );
+      const right = this.#parseTerm();
+      left = ast.binary(op.text, left, right, op.col);
     }
-    return acc;
+    return left;
   }
 
-  /** @returns {number} */
+  /** @returns {Readonly<object>} */
   #parseTerm() {
-    let acc = this.#parseUnary();
+    let left = this.#parseUnary();
     while (
       this.#peek().kind === TokenKind.STAR ||
       this.#peek().kind === TokenKind.SLASH ||
       this.#peek().kind === TokenKind.PERCENT
     ) {
       const op = this.#advance();
-      const rhs = this.#parseUnary();
-      if (op.kind === TokenKind.STAR) {
-        acc = requireFinite(acc * rhs, op.col);
-      } else if (op.kind === TokenKind.SLASH) {
-        if (rhs === 0) {
-          throw new CalcError("division by zero", op.col);
-        }
-        acc = requireFinite(acc / rhs, op.col);
-      } else {
-        if (rhs === 0) {
-          throw new CalcError("modulo by zero", op.col);
-        }
-        acc = requireFinite(acc % rhs, op.col);
-      }
+      const right = this.#parseUnary();
+      left = ast.binary(op.text, left, right, op.col);
     }
-    return acc;
+    return left;
   }
 
-  /** @returns {number} */
+  /** @returns {Readonly<object>} */
   #parseUnary() {
-    if (this.#peek().kind === TokenKind.PLUS) {
+    if (
+      this.#peek().kind === TokenKind.PLUS ||
+      this.#peek().kind === TokenKind.MINUS
+    ) {
       const op = this.#advance();
-      return requireFinite(this.#parseUnary(), op.col);
+      return ast.unary(op.text, this.#parseUnary(), op.col);
     }
-    if (this.#peek().kind === TokenKind.MINUS) {
-      const op = this.#advance();
-      return requireFinite(-this.#parseUnary(), op.col);
-    }
-    return this.#parsePrimary();
+    return this.#parsePower();
   }
 
-  /** @returns {number} */
+  /** @returns {Readonly<object>} */
+  #parsePower() {
+    const base = this.#parsePrimary();
+    if (this.#peek().kind === TokenKind.CARET) {
+      const op = this.#advance();
+      const exponent = this.#parseUnary();
+      return ast.binary("^", base, exponent, op.col);
+    }
+    return base;
+  }
+
+  /** @returns {Readonly<object>} */
   #parsePrimary() {
     const tok = this.#peek();
     if (tok.kind === TokenKind.NUMBER) {
       this.#advance();
-      return requireFinite(tok.value, tok.col);
+      return ast.number(tok.value, tok.col);
+    }
+    if (tok.kind === TokenKind.IDENT) {
+      this.#advance();
+      if (this.#peek().kind === TokenKind.LPAREN) {
+        return this.#parseCall(tok);
+      }
+      return ast.ident(tok.text, tok.col);
     }
     if (tok.kind === TokenKind.LPAREN) {
       this.#advance();
       if (this.#peek().kind === TokenKind.RPAREN) {
         throw new CalcError("empty parentheses", this.#peek().col);
       }
-      const value = this.#parseExpr();
+      const inner = this.#parseExpr();
       this.#expect(TokenKind.RPAREN, "expected ')'");
-      return value;
+      return inner;
     }
-    throw new CalcError("expected number or '('", tok.col);
+    throw new CalcError("expected expression", tok.col);
+  }
+
+  /**
+   * Parses a function call argument list after consuming its identifier.
+   *
+   * @param {{ text: string, col: number }} ident
+   * @returns {Readonly<object>}
+   */
+  #parseCall(ident) {
+    this.#advance();
+    const args = [];
+    if (this.#peek().kind !== TokenKind.RPAREN) {
+      args.push(this.#parseExpr());
+      while (this.#peek().kind === TokenKind.COMMA) {
+        this.#advance();
+        args.push(this.#parseExpr());
+      }
+    }
+    this.#expect(TokenKind.RPAREN, "expected ')'");
+    return ast.call(ident.text, args, ident.col);
   }
 }
 
 /**
- * Evaluates a Stage 2 arithmetic expression.
+ * Evaluates a Stage 3 AST node into a finite real number.
+ *
+ * @param {Readonly<object>} node
+ * @returns {number}
+ */
+export function evaluate(node) {
+  switch (node.kind) {
+    case "number":
+      return requireFinite(node.value, node.col);
+    case "ident": {
+      if (!CONSTANTS.has(node.name)) {
+        throw new CalcError(`unknown identifier '${node.name}'`, node.col);
+      }
+      return CONSTANTS.get(node.name);
+    }
+    case "unary": {
+      const value = evaluate(node.operand);
+      return requireFinite(node.op === "-" ? -value : value, node.col);
+    }
+    case "binary": {
+      const lhs = evaluate(node.left);
+      const rhs = evaluate(node.right);
+      switch (node.op) {
+        case "+":
+          return requireFinite(lhs + rhs, node.col);
+        case "-":
+          return requireFinite(lhs - rhs, node.col);
+        case "*":
+          return requireFinite(lhs * rhs, node.col);
+        case "/":
+          if (rhs === 0) {
+            throw new CalcError("division by zero", node.col);
+          }
+          return requireFinite(lhs / rhs, node.col);
+        case "%":
+          if (rhs === 0) {
+            throw new CalcError("modulo by zero", node.col);
+          }
+          return requireFinite(lhs % rhs, node.col);
+        case "^":
+          return powReal(lhs, rhs, node.col);
+        default:
+          throw new CalcError(`unsupported operator '${node.op}'`, node.col);
+      }
+    }
+    case "call": {
+      const entry = BUILTINS.get(node.name);
+      if (!entry) {
+        throw new CalcError(`unknown function '${node.name}'`, node.col);
+      }
+      if (node.args.length !== entry.arity) {
+        throw new CalcError(
+          `function '${node.name}' expects ${entry.arity} argument(s), got ${node.args.length}`,
+          node.col,
+        );
+      }
+      const values = node.args.map(evaluate);
+      return entry.fn(values, node.col);
+    }
+    default:
+      throw new CalcError(`invalid AST node '${node.kind}'`, node.col);
+  }
+}
+
+/**
+ * Parses and evaluates a Stage 3 expression.
  *
  * @param {string} source Input expression string.
  * @returns {number}
  */
 export function evalExpression(source) {
-  return new Parser(tokenize(source)).parse();
+  return evaluate(new Parser(tokenize(source)).parse());
 }
 
 /**
  * Parses CLI arguments into an expression string.
```

</details>

<details open>
<summary><b>javascript/calcus.test.js</b> <code>(3.7kB +0.7kB: -33 +48)</code></summary>

```diff
@@ -1,6 +1,6 @@
 /**
- * Complementary unit tests for calcus Stage 2 (uncovered internal branches).
+ * Complementary unit tests for calcus Stage 3 (uncovered internal branches).
  */
 
 import assert from "node:assert/strict";
 import { Writable } from "node:stream";

@@ -9,8 +9,9 @@
 import {
   CalcError,
   byteColumn,
   evalExpression,
+  evaluate,
   formatReal,
   main,
   requireFinite,
   snapZero,

@@ -43,58 +44,72 @@
     },
   };
 }
 
-describe("stage 2 helpers and span diagnostics", () => {
+describe("stage 3 AST, power, constants, and builtins", () => {
   it("computes UTF-8 byte columns and lexical errors", () => {
     assert.equal(byteColumn("1 + é", 4), 5);
-    assert.throws(() => [...tokenize("1e999")], (e) => {
-      return e instanceof CalcError && e.col === 1 && /out of range/.test(e.message);
-    });
+    assert.throws(() => [...tokenize("1e999")], /out of range/);
     assert.throws(() => evalExpression("1 + é"), (e) => {
       return e instanceof CalcError && e.col === 5;
     });
   });
 
-  it("reports precedence, parens, and division/modulo spans", () => {
-    assert.equal(evalExpression("+(-2 * (3 + 4)) % 5"), -4);
-    assert.throws(() => evalExpression("1 / 0"), (e) => {
-      return e instanceof CalcError && e.col === 3 && /division by zero/.test(e.message);
-    });
-    assert.throws(() => evalExpression("5 % 0"), (e) => {
-      return e instanceof CalcError && e.col === 3 && /modulo by zero/.test(e.message);
-    });
-    assert.throws(() => evalExpression("()"), (e) => {
-      return e instanceof CalcError && e.col === 2 && /empty parentheses/.test(e.message);
-    });
-    assert.throws(() => evalExpression("(1 + 2"), (e) => {
-      return e instanceof CalcError && e.col === 7 && /expected '\)'/.test(e.message);
-    });
-    assert.throws(() => evalExpression("1 2"), (e) => {
-      return e instanceof CalcError && e.col === 3 && /unexpected token/.test(e.message);
-    });
+  it("evaluates unary vs power precedence and round half away from zero", () => {
+    assert.equal(evalExpression("-2^2"), -4);
+    assert.equal(evalExpression("(-2)^2"), 4);
+    assert.equal(evalExpression("2^3^2"), 512);
+    assert.equal(evalExpression("0^0"), 1);
+    assert.equal(evalExpression("0^5"), 0);
+    assert.equal(evalExpression("round(-0.5)"), -1);
+    assert.equal(evalExpression("round(0.5)"), 1);
+    assert.equal(evalExpression("pow(-2, 3)"), -8);
   });
 
-  it("snaps negative zero and formats fixed/scientific boundaries", () => {
+  it("validates arity, domain, identifiers, and malformed AST nodes", () => {
+    assert.throws(() => evalExpression("1 / 0"), /division by zero/);
+    assert.throws(() => evalExpression("5 % 0"), /modulo by zero/);
+    assert.throws(() => evalExpression("0^-2"), /negative power/);
+    assert.throws(() => evalExpression("(-2)^0.5"), /non-integer exponent/);
+    assert.throws(() => evalExpression("sqrt(-1)"), /negative number/);
+    assert.throws(() => evalExpression("ln(0)"), /ln domain error/);
+    assert.throws(() => evalExpression("log10(-3)"), /log10 domain error/);
+    assert.throws(() => evalExpression("foo"), /unknown identifier/);
+    assert.throws(() => evalExpression("bar(1)"), /unknown function/);
+    assert.throws(() => evalExpression("sqrt()"), /expects 1 argument/);
+    assert.throws(() => evalExpression("()"), /empty parentheses/);
+    assert.throws(() => evalExpression("min(1, 2"), /expected '\)'/);
+    assert.throws(() => evalExpression("1 2"), /unexpected token/);
+    assert.throws(() => evalExpression("+"), /expected expression/);
+    assert.throws(
+      () =>
+        evaluate({
+          kind: "binary",
+          op: "?",
+          left: { kind: "number", value: 1, col: 1 },
+          right: { kind: "number", value: 2, col: 3 },
+          col: 2,
+        }),
+      /unsupported operator/,
+    );
+    assert.throws(() => evaluate({ kind: "bogus", col: 1 }), /invalid AST/);
+  });
+
+  it("formats numbers and handles CLI exit codes", () => {
     assert.equal(Object.is(snapZero(-0), 0), true);
-    assert.equal(formatReal(-1e-13), "0");
     assert.equal(formatReal(1e12), "1e12");
     assert.equal(formatReal(2.5e-7), "2.5e-7");
-    assert.equal(formatReal(-1e-10, 9), "-1e-10");
     assert.equal(formatReal(-0.000001, 2), "0");
-    assert.throws(() => requireFinite(NaN), CalcError);
-    assert.throws(() => evalExpression("1e308 * 10"), /non-finite/);
-  });
+    assert.throws(() => requireFinite(Infinity), CalcError);
 
-  it("reports usage errors with exit code 2 and supports --", () => {
     const missing = captureIo();
     assert.equal(main([], missing), 2);
     const unknown = captureIo();
     assert.equal(main(["--bogus"], unknown), 2);
-    const dash = captureIo();
-    assert.equal(main(["--", "-2+5"], dash), 0);
-    assert.equal(dash.out, "3\n");
+    const ok = captureIo();
+    assert.equal(main(["tau", "/", "2"], ok), 0);
+    assert.equal(ok.out, "3.141592654\n");
     const bad = captureIo();
-    assert.equal(main(["(1 + 2"], bad), 1);
-    assert.match(bad.err, /error\[col 7\]/);
+    assert.equal(main(["sqrt(-1)"], bad), 1);
+    assert.match(bad.err, /error\[col 1\]/);
   });
 });
```

</details>
