### Diff Summary

**3 files changed**: **-19** deletions, **+85** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/kotlin/Makefile` | `342B +30B` | -4 | +4 |
| `calcus/kotlin/src/main/kotlin/calcus/Main.kt` | `9kB +1.9kB` | -15 | +71 |
| `calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt` | `2.6kB +0.6kB` | -0 | +10 |

<details open>
<summary><b>calcus/kotlin/Makefile</b> <code>(342B +30B: -4 +4)</code></summary>

```diff
@@ -6,16 +6,16 @@
 
 all: build
 
 build:
-	$(GRADLE) installDist testClasses
+	$(GRADLE) --offline installDist testClasses
 
 unit:
-	$(GRADLE) unitTest
+	$(GRADLE) --offline unitTest
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 1 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
-	$(GRADLE) clean
+	$(GRADLE) --offline clean
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Main.kt</b> <code>(9kB +1.9kB: -15 +71)</code></summary>

```diff
@@ -24,8 +24,13 @@
 enum class TokenKind {
     NUMBER,
     PLUS,
     MINUS,
+    STAR,
+    SLASH,
+    PERCENT,
+    LPAREN,
+    RPAREN,
     EOF,
 }
 
 data class Token(val kind: TokenKind, val value: Double = 0.0, val col: Int)

@@ -40,24 +45,28 @@
             val b = bytes[pos]
             when {
                 b == ' '.code.toByte() || b == '\t'.code.toByte() ||
                     b == '\n'.code.toByte() || b == '\r'.code.toByte() -> pos++
-                b == '+'.code.toByte() -> {
-                    tokens.add(Token(TokenKind.PLUS, col = pos + 1))
-                    pos++
-                }
-                b == '-'.code.toByte() -> {
-                    tokens.add(Token(TokenKind.MINUS, col = pos + 1))
-                    pos++
-                }
+                b == '+'.code.toByte() -> emit(tokens, TokenKind.PLUS)
+                b == '-'.code.toByte() -> emit(tokens, TokenKind.MINUS)
+                b == '*'.code.toByte() -> emit(tokens, TokenKind.STAR)
+                b == '/'.code.toByte() -> emit(tokens, TokenKind.SLASH)
+                b == '%'.code.toByte() -> emit(tokens, TokenKind.PERCENT)
+                b == '('.code.toByte() -> emit(tokens, TokenKind.LPAREN)
+                b == ')'.code.toByte() -> emit(tokens, TokenKind.RPAREN)
                 b.isAsciiDigit() || b == '.'.code.toByte() -> tokens.add(readNumber())
                 else -> throw CalcException("unexpected character '${describeByte(b)}'", pos + 1)
             }
         }
         tokens.add(Token(TokenKind.EOF, col = bytes.size + 1))
         return tokens
     }
 
+    private fun emit(tokens: MutableList<Token>, kind: TokenKind) {
+        tokens.add(Token(kind, col = pos + 1))
+        pos++
+    }
+
     private fun readNumber(): Token {
         val start = pos
         var sawDigit = false
         while (pos < bytes.size && bytes[pos].isAsciiDigit()) {

@@ -116,16 +125,36 @@
         return value
     }
 
     private fun parseExpr(): Double {
-        var acc = parseUnary()
+        var acc = parseTerm()
         while (peek().kind == TokenKind.PLUS || peek().kind == TokenKind.MINUS) {
             val op = advance()
-            val rhs = parseUnary()
+            val rhs = parseTerm()
             acc = if (op.kind == TokenKind.PLUS) acc + rhs else acc - rhs
-            if (!acc.isFinite()) {
-                throw CalcException("non-finite result", op.col)
+            requireFinite(acc, op.col)
+        }
+        return acc
+    }
+
+    private fun parseTerm(): Double {
+        var acc = parseUnary()
+        while (peek().kind in TERM_OPS) {
+            val op = advance()
+            val rhs = parseUnary()
+            acc = when (op.kind) {
+                TokenKind.STAR -> acc * rhs
+                TokenKind.SLASH -> {
+                    if (rhs == 0.0) throw CalcException("division by zero", op.col)
+                    acc / rhs
+                }
+                TokenKind.PERCENT -> {
+                    if (rhs == 0.0) throw CalcException("modulo by zero", op.col)
+                    acc % rhs
+                }
+                else -> error("unreachable")
             }
+            requireFinite(acc, op.col)
         }
         return acc
     }
 

@@ -136,21 +165,48 @@
         }
         TokenKind.MINUS -> {
             val op = advance()
             val v = -parseUnary()
-            if (!v.isFinite()) throw CalcException("non-finite result", op.col)
+            requireFinite(v, op.col)
             v
         }
-        TokenKind.NUMBER -> advance().value
-        TokenKind.EOF -> throw CalcException("expected expression", peek().col)
+        else -> parsePrimary()
+    }
+
+    private fun parsePrimary(): Double {
+        val tok = peek()
+        return when (tok.kind) {
+            TokenKind.NUMBER -> advance().value
+            TokenKind.LPAREN -> {
+                val open = advance()
+                val inner = parseExpr()
+                val close = peek()
+                if (close.kind != TokenKind.RPAREN) {
+                    throw CalcException("unclosed '(' opened at column ${open.col}", close.col)
+                }
+                advance()
+                inner
+            }
+            TokenKind.RPAREN -> throw CalcException("unexpected ')'", tok.col)
+            TokenKind.EOF -> throw CalcException("expected expression", tok.col)
+            else -> throw CalcException("expected expression", tok.col)
+        }
+    }
+
+    private fun requireFinite(v: Double, col: Int) {
+        if (!v.isFinite()) throw CalcException("non-finite result", col)
     }
 
     private fun peek(): Token = tokens[idx]
     private fun advance(): Token = tokens[idx++]
+
+    private companion object {
+        val TERM_OPS = setOf(TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT)
+    }
 }
 
 /**
- * Evaluates a Stage 1 arithmetic expression string.
+ * Evaluates a Stage 2 arithmetic expression string.
  *
  * @param expr Expression source text.
  * @return Finite double result.
  * @throws CalcException On lexical, syntax, or arithmetic error.
```

</details>

<details open>
<summary><b>calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt</b> <code>(2.6kB +0.6kB: -0 +10)</code></summary>

```diff
@@ -39,8 +39,13 @@
     assertClose(3.0, evaluate("--3"), "double unary minus")
     assertClose(5.0, evaluate("+2 + +3"), "unary plus")
     assertClose(1.0, evaluate(".5 + .5"), "leading dot")
     assertClose(150.0, evaluate("1e2 + 5E1"), "scientific add")
+    assertClose(14.0, evaluate("2 + 3 * 4"), "precedence")
+    assertClose(20.0, evaluate("(2 + 3) * 4"), "parens")
+    assertClose(2.5, evaluate("5 / 2"), "div")
+    assertClose(-1.0, evaluate("-7 % 3"), "neg mod")
+    assertClose(1.5, evaluate("7.5 % 3"), "float mod")
     assertClose(0.0, snapZero(-1e-13), "zero snap")
     assertEq("0", formatReal(-0.0), "negative zero")
     assertEq("1e12", formatReal(1e12), "sci positive exp")
     assertEq("2.5e-7", formatReal(2.5e-7), "sci negative exp")

@@ -51,7 +56,12 @@
     assertFails("1e", "col 2", "missing exponent")
     assertFails("1e+", "col 2", "missing signed exponent")
     assertFails("1 @ 2", "col 3", "unexpected char")
     assertFails("1 2", "col 3", "trailing token")
+    assertFails("1 / 0", "division by zero", "div zero")
+    assertFails("1 % 0", "modulo by zero", "mod zero")
+    assertFails("(1 + 2", "unclosed", "unclosed paren")
+    assertFails(")", "unexpected ')'", "leading extra paren")
+    assertFails("1 + 2)", "unexpected trailing token", "trailing extra paren")
     assertFails("1e400", "out of range", "overflow literal")
     println("calcus kotlin unit tests: $passed passed")
 }
```

</details>
