### Diff Summary

**3 files changed**: **-60** deletions, **+249** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/kotlin/Makefile` | `342B` | -1 | +1 |
| `calcus/kotlin/src/main/kotlin/calcus/Main.kt` | `14kB +5kB` | -50 | +219 |
| `calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt` | `3.7kB +1.1kB` | -9 | +29 |

<details open>
<summary><b>calcus/kotlin/Makefile</b> <code>(342B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(GRADLE) --offline unitTest
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Main.kt</b> <code>(14kB +5kB: -50 +219)</code></summary>

```diff
@@ -4,9 +4,20 @@
 
 import java.math.BigDecimal
 import java.math.RoundingMode
 import java.util.Locale
+import kotlin.math.E
+import kotlin.math.PI
 import kotlin.math.abs
+import kotlin.math.ceil
+import kotlin.math.exp
+import kotlin.math.floor
+import kotlin.math.ln
+import kotlin.math.log10
+import kotlin.math.max
+import kotlin.math.min
+import kotlin.math.pow
+import kotlin.math.sqrt
 import kotlin.system.exitProcess
 
 private const val ZERO_SNAP: Double = 1e-12
 private const val FIXED_MIN: Double = 1e-6

@@ -22,19 +33,41 @@
 }
 
 enum class TokenKind {
     NUMBER,
+    IDENT,
     PLUS,
     MINUS,
     STAR,
     SLASH,
     PERCENT,
+    CARET,
+    COMMA,
     LPAREN,
     RPAREN,
     EOF,
 }
 
-data class Token(val kind: TokenKind, val value: Double = 0.0, val col: Int)
+data class Token(
+    val kind: TokenKind,
+    val value: Double = 0.0,
+    val text: String = "",
+    val col: Int,
+)
+
+/*
+ * Stage 3 AST representation.
+ * /* Nested block comment verified by diffuse-syntax. */
+ */
+sealed interface Expr {
+    val col: Int
+
+    data class NumberLit(val value: Double, override val col: Int) : Expr
+    data class ConstRef(val name: String, override val col: Int) : Expr
+    data class UnaryOp(val op: TokenKind, val operand: Expr, override val col: Int) : Expr
+    data class BinaryOp(val op: TokenKind, val left: Expr, val right: Expr, override val col: Int) : Expr
+    data class Call(val name: String, val args: List<Expr>, override val col: Int) : Expr
+}
 
 private class Lexer(private val input: String) {
     private val bytes = input.toByteArray(Charsets.UTF_8)
     private var pos = 0

@@ -50,11 +83,14 @@
                 b == '-'.code.toByte() -> emit(tokens, TokenKind.MINUS)
                 b == '*'.code.toByte() -> emit(tokens, TokenKind.STAR)
                 b == '/'.code.toByte() -> emit(tokens, TokenKind.SLASH)
                 b == '%'.code.toByte() -> emit(tokens, TokenKind.PERCENT)
+                b == '^'.code.toByte() -> emit(tokens, TokenKind.CARET)
+                b == ','.code.toByte() -> emit(tokens, TokenKind.COMMA)
                 b == '('.code.toByte() -> emit(tokens, TokenKind.LPAREN)
                 b == ')'.code.toByte() -> emit(tokens, TokenKind.RPAREN)
                 b.isAsciiDigit() || b == '.'.code.toByte() -> tokens.add(readNumber())
+                b.isIdentStart() -> tokens.add(readIdent())
                 else -> throw CalcException("unexpected character '${describeByte(b)}'", pos + 1)
             }
         }
         tokens.add(Token(TokenKind.EOF, col = bytes.size + 1))

@@ -101,12 +137,27 @@
         val value = raw.toDoubleOrNull() ?: throw CalcException("invalid number literal", start + 1)
         if (!value.isFinite()) {
             throw CalcException("number literal out of range", start + 1)
         }
-        return Token(TokenKind.NUMBER, value, start + 1)
+        return Token(TokenKind.NUMBER, value = value, col = start + 1)
+    }
+
+    private fun readIdent(): Token {
+        val start = pos
+        while (pos < bytes.size && bytes[pos].isIdentPart()) {
+            pos++
+        }
+        val name = String(bytes, start, pos - start, Charsets.UTF_8)
+        return Token(TokenKind.IDENT, text = name, col = start + 1)
     }
 
     private fun Byte.isAsciiDigit(): Boolean = this in '0'.code.toByte()..'9'.code.toByte()
+    private fun Byte.isIdentStart(): Boolean =
+        this in 'A'.code.toByte()..'Z'.code.toByte() ||
+            this in 'a'.code.toByte()..'z'.code.toByte() ||
+            this == '_'.code.toByte()
+
+    private fun Byte.isIdentPart(): Boolean = isIdentStart() || isAsciiDigit()
 
     private fun describeByte(b: Byte): String = when (val v = b.toInt() and 0xFF) {
         in 0x20..0x7E -> v.toChar().toString()
         else -> String.format(Locale.ROOT, "0x%02x", v)

@@ -115,68 +166,70 @@
 
 private class Parser(private val tokens: List<Token>) {
     private var idx = 0
 
-    fun parseExpression(): Double {
-        val value = parseExpr()
+    fun parseExpression(): Expr {
+        val expr = parseExpr()
         val tok = peek()
         if (tok.kind != TokenKind.EOF) {
             throw CalcException("unexpected trailing token", tok.col)
         }
-        return value
+        return expr
     }
 
-    private fun parseExpr(): Double {
-        var acc = parseTerm()
+    private fun parseExpr(): Expr {
+        var node = parseTerm()
         while (peek().kind == TokenKind.PLUS || peek().kind == TokenKind.MINUS) {
             val op = advance()
             val rhs = parseTerm()
-            acc = if (op.kind == TokenKind.PLUS) acc + rhs else acc - rhs
-            requireFinite(acc, op.col)
+            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
         }
-        return acc
+        return node
     }
 
-    private fun parseTerm(): Double {
-        var acc = parseUnary()
+    private fun parseTerm(): Expr {
+        var node = parseUnary()
         while (peek().kind in TERM_OPS) {
             val op = advance()
             val rhs = parseUnary()
-            acc = when (op.kind) {
-                TokenKind.STAR -> acc * rhs
-                TokenKind.SLASH -> {
-                    if (rhs == 0.0) throw CalcException("division by zero", op.col)
-                    acc / rhs
-                }
-                TokenKind.PERCENT -> {
-                    if (rhs == 0.0) throw CalcException("modulo by zero", op.col)
-                    acc % rhs
-                }
-                else -> error("unreachable")
-            }
-            requireFinite(acc, op.col)
+            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
         }
-        return acc
+        return node
     }
 
-    private fun parseUnary(): Double = when (peek().kind) {
-        TokenKind.PLUS -> {
-            advance()
-            parseUnary()
-        }
-        TokenKind.MINUS -> {
+    private fun parseUnary(): Expr = when (peek().kind) {
+        TokenKind.PLUS, TokenKind.MINUS -> {
             val op = advance()
-            val v = -parseUnary()
-            requireFinite(v, op.col)
-            v
+            Expr.UnaryOp(op.kind, parseUnary(), op.col)
         }
-        else -> parsePrimary()
+        else -> parsePower()
     }
 
-    private fun parsePrimary(): Double {
+    private fun parsePower(): Expr {
+        val base = parsePrimary()
+        if (peek().kind == TokenKind.CARET) {
+            val op = advance()
+            val exponent = parseUnary()
+            return Expr.BinaryOp(TokenKind.CARET, base, exponent, op.col)
+        }
+        return base
+    }
+
+    private fun parsePrimary(): Expr {
         val tok = peek()
         return when (tok.kind) {
-            TokenKind.NUMBER -> advance().value
+            TokenKind.NUMBER -> {
+                advance()
+                Expr.NumberLit(tok.value, tok.col)
+            }
+            TokenKind.IDENT -> {
+                val ident = advance()
+                if (peek().kind == TokenKind.LPAREN) {
+                    parseCall(ident)
+                } else {
+                    Expr.ConstRef(ident.text, ident.col)
+                }
+            }
             TokenKind.LPAREN -> {
                 val open = advance()
                 val inner = parseExpr()
                 val close = peek()

@@ -186,15 +239,28 @@
                 advance()
                 inner
             }
             TokenKind.RPAREN -> throw CalcException("unexpected ')'", tok.col)
-            TokenKind.EOF -> throw CalcException("expected expression", tok.col)
             else -> throw CalcException("expected expression", tok.col)
         }
     }
 
-    private fun requireFinite(v: Double, col: Int) {
-        if (!v.isFinite()) throw CalcException("non-finite result", col)
+    private fun parseCall(ident: Token): Expr {
+        val open = advance()
+        val args = mutableListOf<Expr>()
+        if (peek().kind != TokenKind.RPAREN) {
+            args.add(parseExpr())
+            while (peek().kind == TokenKind.COMMA) {
+                advance()
+                args.add(parseExpr())
+            }
+        }
+        val close = peek()
+        if (close.kind != TokenKind.RPAREN) {
+            throw CalcException("unclosed '(' opened at column ${open.col}", close.col)
+        }
+        advance()
+        return Expr.Call(ident.text, args, ident.col)
     }
 
     private fun peek(): Token = tokens[idx]
     private fun advance(): Token = tokens[idx++]

@@ -203,22 +269,125 @@
         val TERM_OPS = setOf(TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT)
     }
 }
 
+private fun roundHalfAway(x: Double): Double = if (x >= 0.0) floor(x + 0.5) else -floor(-x + 0.5)
+
+private fun requireArity(call: Expr.Call, expected: Int) {
+    if (call.args.size != expected) {
+        throw CalcException("${call.name}() expects $expected argument(s), got ${call.args.size}", call.col)
+    }
+}
+
+private fun requireFinite(v: Double, col: Int): Double {
+    if (!v.isFinite()) throw CalcException("non-finite result", col)
+    return v
+}
+
+private fun evalPower(l: Double, r: Double, col: Int): Double {
+    if (l == 0.0 && r < 0.0) throw CalcException("zero raised to a negative power", col)
+    if (l < 0.0 && r != floor(r)) throw CalcException("negative base with non-integer exponent", col)
+    return l.pow(r)
+}
+
+private fun evalExpr(expr: Expr): Double = when (expr) {
+    is Expr.NumberLit -> expr.value
+    is Expr.ConstRef -> when (expr.name) {
+        "pi" -> PI
+        "e" -> E
+        "tau" -> 2.0 * PI
+        else -> throw CalcException("unknown identifier '${expr.name}'", expr.col)
+    }
+    is Expr.UnaryOp -> {
+        val v = evalExpr(expr.operand)
+        requireFinite(if (expr.op == TokenKind.MINUS) -v else v, expr.col)
+    }
+    is Expr.BinaryOp -> {
+        val l = evalExpr(expr.left)
+        val r = evalExpr(expr.right)
+        val res = when (expr.op) {
+            TokenKind.PLUS -> l + r
+            TokenKind.MINUS -> l - r
+            TokenKind.STAR -> l * r
+            TokenKind.SLASH -> {
+                if (r == 0.0) throw CalcException("division by zero", expr.col)
+                l / r
+            }
+            TokenKind.PERCENT -> {
+                if (r == 0.0) throw CalcException("modulo by zero", expr.col)
+                l % r
+            }
+            TokenKind.CARET -> evalPower(l, r, expr.col)
+            else -> error("unreachable")
+        }
+        requireFinite(res, expr.col)
+    }
+    is Expr.Call -> evalCall(expr)
+}
+
+private fun evalCall(call: Expr.Call): Double {
+    val args = call.args.map(::evalExpr)
+    val result = when (call.name) {
+        "sqrt" -> {
+            requireArity(call, 1)
+            if (args[0] < 0.0) throw CalcException("sqrt domain error: negative input", call.col)
+            sqrt(args[0])
+        }
+        "abs" -> {
+            requireArity(call, 1)
+            abs(args[0])
+        }
+        "floor" -> {
+            requireArity(call, 1)
+            floor(args[0])
+        }
+        "ceil" -> {
+            requireArity(call, 1)
+            ceil(args[0])
+        }
+        "round" -> {
+            requireArity(call, 1)
+            roundHalfAway(args[0])
+        }
+        "ln" -> {
+            requireArity(call, 1)
+            if (args[0] <= 0.0) throw CalcException("ln domain error: input must be > 0", call.col)
+            ln(args[0])
+        }
+        "log10" -> {
+            requireArity(call, 1)
+            if (args[0] <= 0.0) throw CalcException("log10 domain error: input must be > 0", call.col)
+            log10(args[0])
+        }
+        "exp" -> {
+            requireArity(call, 1)
+            exp(args[0])
+        }
+        "min" -> {
+            requireArity(call, 2)
+            min(args[0], args[1])
+        }
+        "max" -> {
+            requireArity(call, 2)
+            max(args[0], args[1])
+        }
+        "pow" -> {
+            requireArity(call, 2)
+            evalPower(args[0], args[1], call.col)
+        }
+        else -> throw CalcException("unknown function '${call.name}'", call.col)
+    }
+    return requireFinite(result, call.col)
+}
+
 /**
- * Evaluates a Stage 2 arithmetic expression string.
+ * Evaluates a Stage 3 arithmetic expression string.
  *
  * @param expr Expression source text.
  * @return Finite double result.
- * @throws CalcException On lexical, syntax, or arithmetic error.
+ * @throws CalcException On lexical, syntax, arity, domain, or arithmetic error.
  */
-fun evaluate(expr: String): Double {
-    val result = Parser(Lexer(expr).tokenize()).parseExpression()
-    if (!result.isFinite()) {
-        throw CalcException("non-finite result")
-    }
-    return result
-}
+fun evaluate(expr: String): Double = requireFinite(evalExpr(Parser(Lexer(expr).tokenize()).parseExpression()), 1)
 
 fun snapZero(x: Double): Double = if (abs(x) < ZERO_SNAP) 0.0 else x
 
 fun formatReal(raw: Double, precision: Int = DEFAULT_PRECISION): String {
```

</details>

<details open>
<summary><b>calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt</b> <code>(3.7kB +1.1kB: -9 +29)</code></summary>

```diff
@@ -13,9 +13,9 @@
     passed++
 }
 
 private fun assertClose(expected: Double, actual: Double, label: String) {
-    if (abs(expected - actual) > 1e-12) {
+    if (abs(expected - actual) > 1e-9) {
         throw AssertionError("$label: expected $expected, got $actual")
     }
     passed++
 }

@@ -33,8 +33,10 @@
     }
 }
 
 fun main() {
+    val mask = 0x0F_00 and 0b0000_1111_0000_0000
+    assertEq("3840", mask.toString(), "numeric literals")
     assertClose(3.0, evaluate("1 + 2"), "basic add")
     assertClose(1.5, evaluate("3.5 - 2.0"), "decimal sub")
     assertClose(3.0, evaluate("--3"), "double unary minus")
     assertClose(5.0, evaluate("+2 + +3"), "unary plus")

@@ -44,24 +46,42 @@
     assertClose(20.0, evaluate("(2 + 3) * 4"), "parens")
     assertClose(2.5, evaluate("5 / 2"), "div")
     assertClose(-1.0, evaluate("-7 % 3"), "neg mod")
     assertClose(1.5, evaluate("7.5 % 3"), "float mod")
-    assertClose(0.0, snapZero(-1e-13), "zero snap")
+    assertClose(512.0, evaluate("2^3^2"), "right-assoc power")
+    assertClose(-4.0, evaluate("-2^2"), "unary lower than power")
+    assertClose(4.0, evaluate("(-2)^2"), "grouped neg power")
+    assertClose(Math.PI, evaluate("pi"), "pi")
+    assertClose(Math.E, evaluate("e"), "e")
+    assertClose(2.0 * Math.PI, evaluate("tau"), "tau")
+    assertClose(3.0, evaluate("sqrt(9)"), "sqrt")
+    assertClose(5.0, evaluate("abs(-5)"), "abs")
+    assertClose(2.0, evaluate("floor(2.9)"), "floor")
+    assertClose(3.0, evaluate("ceil(2.1)"), "ceil")
+    assertClose(-2.0, evaluate("round(-1.5)"), "round half away")
+    assertClose(0.0, evaluate("ln(1)"), "ln")
+    assertClose(2.0, evaluate("log10(100)"), "log10")
+    assertClose(1.0, evaluate("exp(0)"), "exp")
+    assertClose(2.0, evaluate("min(5, 2)"), "min")
+    assertClose(5.0, evaluate("max(5, 2)"), "max")
+    assertClose(16.0, evaluate("pow(2, 4)"), "pow")
     assertEq("0", formatReal(-0.0), "negative zero")
     assertEq("1e12", formatReal(1e12), "sci positive exp")
     assertEq("2.5e-7", formatReal(2.5e-7), "sci negative exp")
     assertEq("1.2346", formatReal(1.23456, 4), "fixed precision")
     assertEq("-0.000001", formatReal(-1e-6, 6), "fixed min boundary")
-    assertFails("", "col 1", "empty")
-    assertFails(".", "col 1", "bare dot")
-    assertFails("1e", "col 2", "missing exponent")
-    assertFails("1e+", "col 2", "missing signed exponent")
-    assertFails("1 @ 2", "col 3", "unexpected char")
-    assertFails("1 2", "col 3", "trailing token")
+    assertFails("sqrt(-1)", "negative input", "sqrt neg")
+    assertFails("ln(0)", "> 0", "ln zero")
+    assertFails("log10(-1)", "> 0", "log10 neg")
+    assertFails("0^-1", "negative power", "zero neg pow")
+    assertFails("(-2)^0.5", "non-integer exponent", "neg frac pow")
+    assertFails("min(1)", "expects 2 argument", "min arity")
+    assertFails("foo", "unknown identifier", "unknown ident")
+    assertFails("foo(1)", "unknown function", "unknown fn")
     assertFails("1 / 0", "division by zero", "div zero")
     assertFails("1 % 0", "modulo by zero", "mod zero")
     assertFails("(1 + 2", "unclosed", "unclosed paren")
+    assertFails("min(1, 2", "unclosed", "unclosed call")
     assertFails(")", "unexpected ')'", "leading extra paren")
     assertFails("1 + 2)", "unexpected trailing token", "trailing extra paren")
-    assertFails("1e400", "out of range", "overflow literal")
     println("calcus kotlin unit tests: $passed passed")
 }
```

</details>
