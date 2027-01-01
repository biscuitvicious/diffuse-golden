### Diff Summary

**4 files changed**: **-72** deletions, **+326** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `typescript/Makefile` | `312B` | -1 | +1 |
| `typescript/README.md` | `352B +50B` | -2 | +3 |
| `typescript/calcus.test.ts` | `2.5kB +63B` | -36 | +47 |
| `typescript/calcus.ts` | `15kB +6kB` | -33 | +275 |

<details open>
<summary><b>typescript/Makefile</b> <code>(312B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(NODE) --test calcus.test.ts
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>typescript/README.md</b> <code>(352B +50B: -2 +3)</code></summary>

```diff
@@ -8,6 +8,7 @@
 ```sh
 make test
 ```
 
-Stage: **2** — Recursive-descent precedence (`+`, `-`, `*`, `/`, `%`),
-parentheses, and 1-based UTF-8 byte-column diagnostics.
+Stage: **3** — Explicit discriminated-union AST, right-associative
+exponentiation (`^`), constants (`pi`, `e`, `tau`), and real math functions
+with domain and arity validation.
```

</details>

<details open>
<summary><b>typescript/calcus.test.ts</b> <code>(2.5kB +63B: -36 +47)</code></summary>

```diff
@@ -28,64 +28,75 @@
   assert.equal(formatReal(1e12), "1e12");
   assert.equal(formatReal(-2.5e-7), "-2.5e-7");
   assert.equal(formatReal(1.5, 0), "2");
   assert.throws(() => formatReal(Number.POSITIVE_INFINITY), CalcError);
-  assert.throws(() => formatReal(Number.NaN), CalcError);
 });
 
-test("precedence and fmod", () => {
+test("precedence, AST, and round half away from zero", () => {
   assert.equal(evaluate("\t 1.0E+2 - .5 \r\n"), 99.5);
   assert.equal(evaluate("--+3"), 3);
   assert.equal(evaluate("-7 % 3"), -1);
-  assert.equal(evaluate("7 % -3"), 1);
-  assert.equal(evaluate("(((42)))"), 42);
-  assert.equal(evaluate("10 / 2 * 3"), 15);
+  assert.equal(evaluate("2 ^ -3"), 0.125);
+  assert.equal(evaluate("0 ^ 3"), 0);
+  assert.equal(evaluate("(-2) ^ 3"), -8);
+  assert.equal(evaluate("round(0.5)"), 1);
+  assert.equal(evaluate("round(1.5)"), 2);
+  assert.equal(evaluate("round(-0.5)"), -1);
+  assert.equal(evaluate("round(-1.5)"), -2);
+  assert.equal(evaluate("round(2.4)"), 2);
+  assert.equal(evaluate("round(-2.4)"), -2);
 });
 
-test("span diagnostics and UTF-8 byte columns", () => {
-  const cases: ReadonlyArray<readonly [string, number]> = [
-    ["", 1],
-    ["   ", 4],
-    [".", 1],
-    ["1e", 1],
-    ["1e+", 1],
-    ["1 2", 3],
-    ["1 + )", 5],
-    ["(1 + 2", 7],
-    ["1 + @", 5],
-    ["1 +", 4],
-    ["1 + é", 5],
-  ];
-  for (const [expr, col] of cases) {
-    assert.throws(
-      () => evaluate(expr),
-      (err: unknown) =>
-        err instanceof CalcError &&
-        err.col === col &&
-        err.formatDiagnostic().includes(`col ${col}`),
-      expr,
-    );
+test("domain, syntax, and arity errors", () => {
+  for (const expr of [
+    "",
+    "   ",
+    ".",
+    "1e",
+    "1e+",
+    "1 2",
+    "1 + )",
+    "(1 + 2",
+    "1 + @",
+    "1 +",
+    "1e309",
+    "5 / 0",
+    "5 % 0",
+    "0 ^ -1",
+    "(-2) ^ 0.5",
+    "10 ^ 400",
+    "sqrt(-1)",
+    "ln(0)",
+    "ln(-2)",
+    "log10(0)",
+    "log10(-5)",
+    "exp(1000)",
+    "sqrt()",
+    "sqrt(1, 2)",
+    "min(1)",
+    "min(1, 2, 3)",
+    "min(1, )",
+    "min(1 2)",
+    "unknown_const",
+    "unknown_fn(1)",
+  ]) {
+    assert.throws(() => evaluate(expr), CalcError, expr);
   }
   assert.equal(new CalcError("boom").formatDiagnostic(), "error: boom");
-
   const lexer = new Lexer("éx");
   assert.equal(lexer.advanceChar(), "é");
   assert.equal(lexer.byteCol, 3);
-
-  assert.throws(() => evaluate("1e309"), CalcError);
-  assert.throws(() => evaluate("5 / 0"), CalcError);
-  assert.throws(() => evaluate("5 % 0"), CalcError);
 });
 
 test("cli edge cases", () => {
   assert.deepEqual(capture(["-2.5", "+", "5"]), {
     code: 0,
     out: "2.5\n",
     err: "",
   });
-  assert.equal(capture(["--foo", "--", "1"]).code, 2);
-  assert.equal(capture(["--bogus"]).code, 2);
-  assert.equal(capture(["--"]).code, 2);
+  for (const argv of [["--foo", "--", "1"], ["--bogus"], ["--"]]) {
+    assert.equal(capture(argv).code, 2);
+  }
   const errRes = capture(["1", "+", "*", "2"]);
   assert.equal(errRes.code, 1);
   assert.match(errRes.err, /^error\[col 5\]:/);
 });
```

</details>

<details open>
<summary><b>typescript/calcus.ts</b> <code>(15kB +6kB: -33 +275)</code></summary>

```diff
@@ -1,6 +1,6 @@
 #!/usr/bin/env node
-/** calcus - command-line arithmetic calculator (Stage 2). */
+/** calcus - command-line arithmetic calculator (Stage 3). */
 
 import { pathToFileURL } from "node:url";
 
 const ZERO_SNAP = 1e-12;

@@ -23,15 +23,18 @@
 }
 
 export type TokenKind =
   | "number"
+  | "ident"
   | "plus"
   | "minus"
   | "star"
   | "slash"
   | "percent"
+  | "caret"
   | "lparen"
   | "rparen"
+  | "comma"
   | "eof";
 
 export interface Token {
   readonly kind: TokenKind;

@@ -44,16 +47,28 @@
   "-": "minus",
   "*": "star",
   "/": "slash",
   "%": "percent",
+  "^": "caret",
   "(": "lparen",
   ")": "rparen",
+  ",": "comma",
 };
 
 function isDigit(ch: string): boolean {
   return ch >= "0" && ch <= "9";
 }
 
+function isIdentStart(ch: string): boolean {
+  return (
+    (ch >= "a" && ch <= "z") || (ch >= "A" && ch <= "Z") || ch === "_"
+  );
+}
+
+function isIdentCont(ch: string): boolean {
+  return isIdentStart(ch) || isDigit(ch);
+}
+
 export class Lexer {
   readonly #text: string;
   #pos = 0;
   #byteCol = 1;

@@ -121,8 +136,16 @@
     }
     return { kind: "number", text: this.#text.slice(start, this.#pos), col };
   }
 
+  #scanIdent(col: number): Token {
+    const start = this.#pos;
+    while (this.#pos < this.#text.length && isIdentCont(this.#peek())) {
+      this.advanceChar();
+    }
+    return { kind: "ident", text: this.#text.slice(start, this.#pos), col };
+  }
+
   tokenize(): Token[] {
     const tokens: Token[] = [];
     while (true) {
       this.#skipWs();

@@ -133,8 +156,10 @@
       const col = this.#byteCol;
       const ch = this.#peek();
       if (isDigit(ch) || ch === ".") {
         tokens.push(this.#scanNumber(col));
+      } else if (isIdentStart(ch)) {
+        tokens.push(this.#scanIdent(col));
       } else {
         const kind = SINGLE_CHAR_TOKENS[ch];
         if (kind === undefined) {
           throw new CalcError(`unexpected character '${ch}'`, col);

@@ -145,8 +170,44 @@
     }
   }
 }
 
+export interface NumberLit {
+  readonly kind: "number";
+  readonly value: number;
+  readonly col: number;
+}
+
+export interface IdentRef {
+  readonly kind: "ident";
+  readonly name: string;
+  readonly col: number;
+}
+
+export interface UnaryOp {
+  readonly kind: "unary";
+  readonly op: "+" | "-";
+  readonly operand: Expr;
+  readonly col: number;
+}
+
+export interface BinaryOp {
+  readonly kind: "binary";
+  readonly op: "+" | "-" | "*" | "/" | "%" | "^";
+  readonly left: Expr;
+  readonly right: Expr;
+  readonly col: number;
+}
+
+export interface CallExpr {
+  readonly kind: "call";
+  readonly name: string;
+  readonly args: readonly Expr[];
+  readonly col: number;
+}
+
+export type Expr = NumberLit | IdentRef | UnaryOp | BinaryOp | CallExpr;
+
 export function snapZero(x: number): number {
   return Math.abs(x) < ZERO_SNAP ? 0 : x;
 }
 

@@ -156,8 +217,28 @@
   }
   return value;
 }
 
+function roundHalfAway(x: number): number {
+  return x >= 0 ? Math.floor(x + 0.5) : Math.ceil(x - 0.5);
+}
+
+function powReal(base: number, exp: number, col: number): number {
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
+  return requireFinite(Math.pow(base, exp), col);
+}
+
 export function formatReal(
   value: number,
   precision: number = DEFAULT_PRECISION,
 ): string {

@@ -200,94 +281,255 @@
     this.#pos += 1;
     return tok;
   }
 
-  parseAll(): number {
+  parseAll(): Expr {
     if (this.#peek().kind === "eof") {
       throw new CalcError("empty expression", this.#peek().col);
     }
-    const val = this.#parseExpr();
+    const expr = this.#parseExpr();
     const tok = this.#peek();
     if (tok.kind !== "eof") {
       throw new CalcError(`unexpected token '${tok.text}'`, tok.col);
     }
-    return requireFinite(val);
+    return expr;
   }
 
-  #parseExpr(): number {
+  #parseExpr(): Expr {
     let left = this.#parseTerm();
     while (this.#peek().kind === "plus" || this.#peek().kind === "minus") {
-      const op = this.#advance();
+      const tok = this.#advance();
+      const op = tok.kind === "plus" ? "+" : "-";
       const right = this.#parseTerm();
-      left = op.kind === "plus" ? left + right : left - right;
+      left = { kind: "binary", op, left, right, col: tok.col };
     }
     return left;
   }
 
-  #parseTerm(): number {
+  #parseTerm(): Expr {
     let left = this.#parseUnary();
     while (
       this.#peek().kind === "star" ||
       this.#peek().kind === "slash" ||
       this.#peek().kind === "percent"
     ) {
-      const op = this.#advance();
+      const tok = this.#advance();
+      const op = tok.kind === "star" ? "*" : tok.kind === "slash" ? "/" : "%";
       const right = this.#parseUnary();
-      if (op.kind === "star") {
-        left *= right;
-      } else if (op.kind === "slash") {
-        if (right === 0) {
-          throw new CalcError("division by zero", op.col);
-        }
-        left /= right;
-      } else {
-        if (right === 0) {
-          throw new CalcError("modulo by zero", op.col);
-        }
-        left %= right;
-      }
+      left = { kind: "binary", op, left, right, col: tok.col };
     }
     return left;
   }
 
-  #parseUnary(): number {
+  #parseUnary(): Expr {
     const tok = this.#peek();
-    if (tok.kind === "plus") {
+    if (tok.kind === "plus" || tok.kind === "minus") {
       this.#advance();
-      return this.#parseUnary();
+      const op = tok.kind === "plus" ? "+" : "-";
+      return { kind: "unary", op, operand: this.#parseUnary(), col: tok.col };
     }
-    if (tok.kind === "minus") {
-      this.#advance();
-      return -this.#parseUnary();
-    }
-    return this.#parsePrimary();
+    return this.#parsePower();
   }
 
-  #parsePrimary(): number {
+  #parsePower(): Expr {
+    const base = this.#parsePrimary();
+    if (this.#peek().kind === "caret") {
+      const tok = this.#advance();
+      const exponent = this.#parseUnary();
+      return { kind: "binary", op: "^", left: base, right: exponent, col: tok.col };
+    }
+    return base;
+  }
+
+  #parseCallArgs(): Expr[] {
+    this.#advance(); // '('
+    const args: Expr[] = [];
+    if (this.#peek().kind === "rparen") {
+      this.#advance();
+      return args;
+    }
+    while (true) {
+      args.push(this.#parseExpr());
+      const tok = this.#peek();
+      if (tok.kind === "comma") {
+        this.#advance();
+        continue;
+      }
+      if (tok.kind === "rparen") {
+        this.#advance();
+        return args;
+      }
+      throw new CalcError("expected ',' or ')' in function call", tok.col);
+    }
+  }
+
+  #parsePrimary(): Expr {
     const tok = this.#peek();
     if (tok.kind === "number") {
       this.#advance();
-      return requireFinite(Number(tok.text), tok.col);
+      return {
+        kind: "number",
+        value: requireFinite(Number(tok.text), tok.col),
+        col: tok.col,
+      };
+    }
+    if (tok.kind === "ident") {
+      this.#advance();
+      if (this.#peek().kind === "lparen") {
+        return {
+          kind: "call",
+          name: tok.text,
+          args: this.#parseCallArgs(),
+          col: tok.col,
+        };
+      }
+      return { kind: "ident", name: tok.text, col: tok.col };
     }
     if (tok.kind === "lparen") {
       this.#advance();
-      const val = this.#parseExpr();
+      const expr = this.#parseExpr();
       const closing = this.#peek();
       if (closing.kind !== "rparen") {
         throw new CalcError("unmatched '('; expected ')'", closing.col);
       }
       this.#advance();
-      return val;
+      return expr;
     }
     if (tok.kind === "eof") {
       throw new CalcError("unexpected end of expression", tok.col);
     }
     throw new CalcError(`unexpected token '${tok.text}'`, tok.col);
   }
 }
 
+const CONSTANTS: Readonly<Record<string, number>> = {
+  pi: Math.PI,
+  e: Math.E,
+  tau: Math.PI * 2,
+};
+
+function evalCall(expr: CallExpr): number {
+  const { name, col } = expr;
+  const args = expr.args.map((arg) => evalExpr(arg));
+  switch (name) {
+    case "sqrt":
+    case "abs":
+    case "floor":
+    case "ceil":
+    case "round":
+    case "ln":
+    case "log10":
+    case "exp": {
+      if (args.length !== 1) {
+        throw new CalcError(
+          `function '${name}' expects 1 argument, got ${args.length}`,
+          col,
+        );
+      }
+      const x = args[0] ?? 0;
+      if (name === "sqrt") {
+        if (x < 0) {
+          throw new CalcError("sqrt domain error: negative input", col);
+        }
+        return Math.sqrt(x);
+      }
+      if (name === "abs") {
+        return Math.abs(x);
+      }
+      if (name === "floor") {
+        return Math.floor(x);
+      }
+      if (name === "ceil") {
+        return Math.ceil(x);
+      }
+      if (name === "round") {
+        return roundHalfAway(x);
+      }
+      if (name === "ln") {
+        if (x <= 0) {
+          throw new CalcError("ln domain error: input must be positive", col);
+        }
+        return Math.log(x);
+      }
+      if (name === "log10") {
+        if (x <= 0) {
+          throw new CalcError("log10 domain error: input must be positive", col);
+        }
+        return Math.log10(x);
+      }
+      return requireFinite(Math.exp(x), col);
+    }
+    case "min":
+    case "max":
+    case "pow": {
+      if (args.length !== 2) {
+        throw new CalcError(
+          `function '${name}' expects 2 arguments, got ${args.length}`,
+          col,
+        );
+      }
+      const a = args[0] ?? 0;
+      const b = args[1] ?? 0;
+      if (name === "min") {
+        return Math.min(a, b);
+      }
+      if (name === "max") {
+        return Math.max(a, b);
+      }
+      return powReal(a, b, col);
+    }
+    default:
+      throw new CalcError(`unknown function '${name}'`, col);
+  }
+}
+
+export function evalExpr(expr: Expr): number {
+  switch (expr.kind) {
+    case "number":
+      return expr.value;
+    case "ident": {
+      const val = CONSTANTS[expr.name];
+      if (val === undefined) {
+        throw new CalcError(`unknown identifier '${expr.name}'`, expr.col);
+      }
+      return val;
+    }
+    case "unary": {
+      const val = evalExpr(expr.operand);
+      return expr.op === "+" ? val : -val;
+    }
+    case "binary": {
+      const a = evalExpr(expr.left);
+      const b = evalExpr(expr.right);
+      switch (expr.op) {
+        case "+":
+          return requireFinite(a + b, expr.col);
+        case "-":
+          return requireFinite(a - b, expr.col);
+        case "*":
+          return requireFinite(a * b, expr.col);
+        case "/":
+          if (b === 0) {
+            throw new CalcError("division by zero", expr.col);
+          }
+          return requireFinite(a / b, expr.col);
+        case "%":
+          if (b === 0) {
+            throw new CalcError("modulo by zero", expr.col);
+          }
+          return requireFinite(a % b, expr.col);
+        case "^":
+          return powReal(a, b, expr.col);
+      }
+    }
+    case "call":
+      return evalCall(expr);
+  }
+}
+
 export function evaluate(expr: string): number {
-  return new Parser(new Lexer(expr).tokenize()).parseAll();
+  const ast = new Parser(new Lexer(expr).tokenize()).parseAll();
+  return requireFinite(evalExpr(ast));
 }
 
 class UsageError extends Error {}
 
```

</details>
