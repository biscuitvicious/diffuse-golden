### Diff Summary

**3 files changed**: **-88** deletions, **+262** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/kotlin/Makefile` | `342B` | -1 | +1 |
| `calcus/kotlin/src/main/kotlin/calcus/Main.kt` | `19kB +4.5kB` | -53 | +192 |
| `calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt` | `6kB +2.1kB` | -34 | +69 |

<details open>
<summary><b>calcus/kotlin/Makefile</b> <code>(342B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(GRADLE) --offline unitTest
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Main.kt</b> <code>(19kB +4.5kB: -53 +192)</code></summary>

```diff
@@ -7,23 +7,27 @@
 import java.util.Locale
 import kotlin.math.E
 import kotlin.math.PI
 import kotlin.math.abs
+import kotlin.math.atan2
 import kotlin.math.ceil
+import kotlin.math.cos
 import kotlin.math.exp
 import kotlin.math.floor
+import kotlin.math.hypot
 import kotlin.math.ln
-import kotlin.math.log10
 import kotlin.math.max
 import kotlin.math.min
 import kotlin.math.pow
+import kotlin.math.sin
 import kotlin.math.sqrt
 import kotlin.system.exitProcess
 
 private const val ZERO_SNAP: Double = 1e-12
 private const val FIXED_MIN: Double = 1e-6
 private const val FIXED_MAX: Double = 1e12
 private const val DEFAULT_PRECISION: Int = 9
+private val LN_10: Double = ln(10.0)
 
 /**
  * Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
  */

@@ -31,10 +35,111 @@
     /** Formats this error according to the calcus CLI diagnostic contract. */
     fun format(): String = col?.let { "error[col $it]: $message" } ?: "error: $message"
 }
 
+/**
+ * Immutable complex number value with operator overloads and Smith division for numerical stability.
+ */
+data class Complex(val re: Double, val im: Double = 0.0) {
+    val isFinite: Boolean get() = re.isFinite() && im.isFinite()
+    val isReal: Boolean get() = abs(im) < ZERO_SNAP
+    val isZero: Boolean get() = re == 0.0 && im == 0.0
+
+    operator fun unaryPlus(): Complex = this
+    operator fun unaryMinus(): Complex = Complex(-re, -im)
+    operator fun plus(other: Complex): Complex = Complex(re + other.re, im + other.im)
+    operator fun minus(other: Complex): Complex = Complex(re - other.re, im - other.im)
+    operator fun times(other: Complex): Complex = Complex(
+        re * other.re - im * other.im,
+        re * other.im + im * other.re,
+    )
+
+    operator fun div(other: Complex): Complex {
+        val c = other.re
+        val d = other.im
+        if (abs(c) >= abs(d)) {
+            val r = d / c
+            val denom = c + d * r
+            return Complex((re + im * r) / denom, (im - re * r) / denom)
+        }
+        val r = c / d
+        val denom = d + c * r
+        return Complex((re * r + im) / denom, (im * r - re) / denom)
+    }
+
+    fun conj(): Complex = Complex(re, -im)
+    fun absVal(): Double = hypot(re, im)
+    fun arg(): Double = atan2(if (im == 0.0) 0.0 else im, if (re == 0.0) 0.0 else re)
+
+    fun requireReal(name: String, col: Int): Double {
+        if (abs(im) >= ZERO_SNAP) {
+            throw CalcException("$name requires real input", col)
+        }
+        return re
+    }
+
+    fun requireFinite(col: Int): Complex {
+        if (!isFinite) throw CalcException("non-finite result", col)
+        return this
+    }
+
+    companion object {
+        val ZERO = Complex(0.0, 0.0)
+        val ONE = Complex(1.0, 0.0)
+        val I = Complex(0.0, 1.0)
+
+        fun real(value: Double): Complex = Complex(value, 0.0)
+        fun imag(value: Double): Complex = Complex(0.0, value)
+    }
+}
+
+private fun Double.toComplex(): Complex = Complex.real(this)
+
+private fun Complex.sqrtPrincipal(): Complex {
+    if (im == 0.0 && re >= 0.0) {
+        return Complex.real(sqrt(re))
+    }
+    val mag = absVal()
+    val u = sqrt(max(0.0, (mag + re) / 2.0))
+    val vMag = sqrt(max(0.0, (mag - re) / 2.0))
+    val v = if (im < 0.0) -vMag else vMag
+    return Complex(u, v)
+}
+
+private fun Complex.expPrincipal(): Complex {
+    val mag = exp(re)
+    return Complex(mag * cos(im), mag * sin(im))
+}
+
+private fun Complex.lnPrincipal(col: Int): Complex {
+    if (isZero) throw CalcException("ln domain error: zero input", col)
+    return Complex(ln(absVal()), arg())
+}
+
+private fun Complex.log10Principal(col: Int): Complex {
+    if (isZero) throw CalcException("log10 domain error: zero input", col)
+    return lnPrincipal(col) / Complex.real(LN_10)
+}
+
+private fun Complex.powPrincipal(exponent: Complex, col: Int): Complex {
+    if (isZero) {
+        if (exponent.isZero) return Complex.ONE
+        if (exponent.isReal && exponent.re > 0.0) return Complex.ZERO
+        throw CalcException("zero raised to a non-positive or complex power", col)
+    }
+    if (isReal && exponent.isReal) {
+        val b = re
+        val e = exponent.re
+        if (b > 0.0 || e == floor(e)) {
+            return b.pow(e).toComplex()
+        }
+    }
+    return (exponent * lnPrincipal(col)).expPrincipal()
+}
+
 enum class TokenKind {
     NUMBER,
+    IMAG,
     IDENT,
     PLUS,
     MINUS,
     STAR,

@@ -54,15 +159,15 @@
     val col: Int,
 )
 
 /*
- * Stage 3 AST representation.
+ * Stage 4 AST representation.
  * /* Nested block comment verified by diffuse-syntax. */
  */
 sealed interface Expr {
     val col: Int
 
-    data class NumberLit(val value: Double, override val col: Int) : Expr
+    data class Literal(val value: Complex, override val col: Int) : Expr
     data class ConstRef(val name: String, override val col: Int) : Expr
     data class UnaryOp(val op: TokenKind, val operand: Expr, override val col: Int) : Expr
     data class BinaryOp(val op: TokenKind, val left: Expr, val right: Expr, override val col: Int) : Expr
     data class Call(val name: String, val args: List<Expr>, override val col: Int) : Expr

@@ -137,8 +242,14 @@
         val value = raw.toDoubleOrNull() ?: throw CalcException("invalid number literal", start + 1)
         if (!value.isFinite()) {
             throw CalcException("number literal out of range", start + 1)
         }
+        if (pos < bytes.size && bytes[pos] == 'i'.code.toByte() &&
+            (pos + 1 >= bytes.size || !bytes[pos + 1].isIdentPart())
+        ) {
+            pos++
+            return Token(TokenKind.IMAG, value = value, col = start + 1)
+        }
         return Token(TokenKind.NUMBER, value = value, col = start + 1)
     }
 
     private fun readIdent(): Token {

@@ -218,9 +329,13 @@
         val tok = peek()
         return when (tok.kind) {
             TokenKind.NUMBER -> {
                 advance()
-                Expr.NumberLit(tok.value, tok.col)
+                Expr.Literal(Complex.real(tok.value), tok.col)
+            }
+            TokenKind.IMAG -> {
+                advance()
+                Expr.Literal(Complex.imag(tok.value), tok.col)
             }
             TokenKind.IDENT -> {
                 val ident = advance()
                 if (peek().kind == TokenKind.LPAREN) {

@@ -277,30 +392,31 @@
         throw CalcException("${call.name}() expects $expected argument(s), got ${call.args.size}", call.col)
     }
 }
 
-private fun requireFinite(v: Double, col: Int): Double {
-    if (!v.isFinite()) throw CalcException("non-finite result", col)
-    return v
-}
+private val REAL_UNARY_OPS: Map<String, (Double) -> Double> = mapOf(
+    "floor" to ::floor,
+    "ceil" to ::ceil,
+    "round" to ::roundHalfAway,
+)
 
-private fun evalPower(l: Double, r: Double, col: Int): Double {
-    if (l == 0.0 && r < 0.0) throw CalcException("zero raised to a negative power", col)
-    if (l < 0.0 && r != floor(r)) throw CalcException("negative base with non-integer exponent", col)
-    return l.pow(r)
-}
+private val REAL_BINARY_OPS: Map<String, (Double, Double) -> Double> = mapOf(
+    "min" to ::min,
+    "max" to ::max,
+)
 
-private fun evalExpr(expr: Expr): Double = when (expr) {
-    is Expr.NumberLit -> expr.value
+private fun evalExpr(expr: Expr): Complex = when (expr) {
+    is Expr.Literal -> expr.value
     is Expr.ConstRef -> when (expr.name) {
-        "pi" -> PI
-        "e" -> E
-        "tau" -> 2.0 * PI
+        "pi" -> PI.toComplex()
+        "e" -> E.toComplex()
+        "tau" -> (2.0 * PI).toComplex()
+        "i" -> Complex.I
         else -> throw CalcException("unknown identifier '${expr.name}'", expr.col)
     }
     is Expr.UnaryOp -> {
         val v = evalExpr(expr.operand)
-        requireFinite(if (expr.op == TokenKind.MINUS) -v else v, expr.col)
+        (if (expr.op == TokenKind.MINUS) -v else +v).requireFinite(expr.col)
     }
     is Expr.BinaryOp -> {
         val l = evalExpr(expr.left)
         val r = evalExpr(expr.right)

@@ -308,86 +424,91 @@
             TokenKind.PLUS -> l + r
             TokenKind.MINUS -> l - r
             TokenKind.STAR -> l * r
             TokenKind.SLASH -> {
-                if (r == 0.0) throw CalcException("division by zero", expr.col)
+                if (r.isZero) throw CalcException("division by zero", expr.col)
                 l / r
             }
             TokenKind.PERCENT -> {
-                if (r == 0.0) throw CalcException("modulo by zero", expr.col)
-                l % r
+                val lv = l.requireReal("%", expr.col)
+                val rv = r.requireReal("%", expr.col)
+                if (rv == 0.0) throw CalcException("modulo by zero", expr.col)
+                Complex.real(lv % rv)
             }
-            TokenKind.CARET -> evalPower(l, r, expr.col)
+            TokenKind.CARET -> l.powPrincipal(r, expr.col)
             else -> error("unreachable")
         }
-        requireFinite(res, expr.col)
+        res.requireFinite(expr.col)
     }
     is Expr.Call -> evalCall(expr)
 }
 
-private fun evalCall(call: Expr.Call): Double {
+private fun evalCall(call: Expr.Call): Complex {
     val args = call.args.map(::evalExpr)
+    REAL_UNARY_OPS[call.name]?.let { fn ->
+        requireArity(call, 1)
+        return fn(args[0].requireReal(call.name, call.col)).toComplex().requireFinite(call.col)
+    }
+    REAL_BINARY_OPS[call.name]?.let { fn ->
+        requireArity(call, 2)
+        val a = args[0].requireReal(call.name, call.col)
+        val b = args[1].requireReal(call.name, call.col)
+        return fn(a, b).toComplex().requireFinite(call.col)
+    }
     val result = when (call.name) {
         "sqrt" -> {
             requireArity(call, 1)
-            if (args[0] < 0.0) throw CalcException("sqrt domain error: negative input", call.col)
-            sqrt(args[0])
+            args[0].sqrtPrincipal()
         }
         "abs" -> {
             requireArity(call, 1)
-            abs(args[0])
+            Complex.real(args[0].absVal())
         }
-        "floor" -> {
+        "arg" -> {
             requireArity(call, 1)
-            floor(args[0])
+            Complex.real(args[0].arg())
         }
-        "ceil" -> {
+        "re" -> {
             requireArity(call, 1)
-            ceil(args[0])
+            Complex.real(args[0].re)
         }
-        "round" -> {
+        "im" -> {
             requireArity(call, 1)
-            roundHalfAway(args[0])
+            Complex.real(args[0].im)
+        }
+        "conj" -> {
+            requireArity(call, 1)
+            args[0].conj()
         }
         "ln" -> {
             requireArity(call, 1)
-            if (args[0] <= 0.0) throw CalcException("ln domain error: input must be > 0", call.col)
-            ln(args[0])
+            args[0].lnPrincipal(call.col)
         }
         "log10" -> {
             requireArity(call, 1)
-            if (args[0] <= 0.0) throw CalcException("log10 domain error: input must be > 0", call.col)
-            log10(args[0])
+            args[0].log10Principal(call.col)
         }
         "exp" -> {
             requireArity(call, 1)
-            exp(args[0])
-        }
-        "min" -> {
-            requireArity(call, 2)
-            min(args[0], args[1])
-        }
-        "max" -> {
-            requireArity(call, 2)
-            max(args[0], args[1])
+            args[0].expPrincipal()
         }
         "pow" -> {
             requireArity(call, 2)
-            evalPower(args[0], args[1], call.col)
+            args[0].powPrincipal(args[1], call.col)
         }
         else -> throw CalcException("unknown function '${call.name}'", call.col)
     }
-    return requireFinite(result, call.col)
+    return result.requireFinite(call.col)
 }
 
 /**
- * Evaluates a Stage 3 arithmetic expression string.
+ * Evaluates a Stage 4 complex expression string.
  *
  * @param expr Expression source text.
- * @return Finite double result.
+ * @return Finite complex result.
  * @throws CalcException On lexical, syntax, arity, domain, or arithmetic error.
  */
-fun evaluate(expr: String): Double = requireFinite(evalExpr(Parser(Lexer(expr).tokenize()).parseExpression()), 1)
+fun evaluate(expr: String): Complex = evalExpr(Parser(Lexer(expr).tokenize()).parseExpression()).requireFinite(1)
 
 fun snapZero(x: Double): Double = if (abs(x) < ZERO_SNAP) 0.0 else x
 
 fun formatReal(raw: Double, precision: Int = DEFAULT_PRECISION): String {

@@ -417,17 +538,35 @@
         if (result == "-0e0") "0" else result
     }
 }
 
+fun formatComplex(raw: Complex, precision: Int = DEFAULT_PRECISION): String {
+    if (!raw.isFinite) {
+        throw CalcException("non-finite result")
+    }
+    val re = snapZero(raw.re)
+    val im = snapZero(raw.im)
+    if (im == 0.0) {
+        return formatReal(re, precision)
+    }
+    val imagMag = formatReal(abs(im), precision)
+    val imagPart = if (imagMag == "1") "i" else "${imagMag}i"
+    if (re == 0.0) {
+        return if (im < 0.0) "-$imagPart" else imagPart
+    }
+    val realPart = formatReal(re, precision)
+    return if (im < 0.0) "$realPart - $imagPart" else "$realPart + $imagPart"
+}
+
 fun main(args: Array<String>) {
     val exprArgs = if (args.firstOrNull() == "--") args.drop(1) else args.toList()
     if (exprArgs.isEmpty()) {
         System.err.println("usage: calcus [--] <EXPR>...")
         exitProcess(2)
     }
     val expr = exprArgs.joinToString(" ")
     try {
-        println(formatReal(evaluate(expr)))
+        println(formatComplex(evaluate(expr)))
     } catch (e: CalcException) {
         System.err.println(e.format())
         exitProcess(1)
     }
```

</details>

<details open>
<summary><b>calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt</b> <code>(6kB +2.1kB: -34 +69)</code></summary>

```diff
@@ -19,8 +19,15 @@
     }
     passed++
 }
 
+private fun assertComplexClose(expected: Complex, actual: Complex, label: String) {
+    if (abs(expected.re - actual.re) > 1e-9 || abs(expected.im - actual.im) > 1e-9) {
+        throw AssertionError("$label: expected $expected, got $actual")
+    }
+    passed++
+}
+
 private fun assertFails(expr: String, expectedSubstr: String, label: String) {
     try {
         val v = evaluate(expr)
         throw AssertionError("$label: expected failure for '$expr', got $v")

@@ -35,46 +42,74 @@
 
 fun main() {
     val mask = 0x0F_00 and 0b0000_1111_0000_0000
     assertEq("3840", mask.toString(), "numeric literals")
-    assertClose(3.0, evaluate("1 + 2"), "basic add")
-    assertClose(1.5, evaluate("3.5 - 2.0"), "decimal sub")
-    assertClose(3.0, evaluate("--3"), "double unary minus")
-    assertClose(5.0, evaluate("+2 + +3"), "unary plus")
-    assertClose(1.0, evaluate(".5 + .5"), "leading dot")
-    assertClose(150.0, evaluate("1e2 + 5E1"), "scientific add")
-    assertClose(14.0, evaluate("2 + 3 * 4"), "precedence")
-    assertClose(20.0, evaluate("(2 + 3) * 4"), "parens")
-    assertClose(2.5, evaluate("5 / 2"), "div")
-    assertClose(-1.0, evaluate("-7 % 3"), "neg mod")
-    assertClose(1.5, evaluate("7.5 % 3"), "float mod")
-    assertClose(512.0, evaluate("2^3^2"), "right-assoc power")
-    assertClose(-4.0, evaluate("-2^2"), "unary lower than power")
-    assertClose(4.0, evaluate("(-2)^2"), "grouped neg power")
-    assertClose(Math.PI, evaluate("pi"), "pi")
-    assertClose(Math.E, evaluate("e"), "e")
-    assertClose(2.0 * Math.PI, evaluate("tau"), "tau")
-    assertClose(3.0, evaluate("sqrt(9)"), "sqrt")
-    assertClose(5.0, evaluate("abs(-5)"), "abs")
-    assertClose(2.0, evaluate("floor(2.9)"), "floor")
-    assertClose(3.0, evaluate("ceil(2.1)"), "ceil")
-    assertClose(-2.0, evaluate("round(-1.5)"), "round half away")
-    assertClose(0.0, evaluate("ln(1)"), "ln")
-    assertClose(2.0, evaluate("log10(100)"), "log10")
-    assertClose(1.0, evaluate("exp(0)"), "exp")
-    assertClose(2.0, evaluate("min(5, 2)"), "min")
-    assertClose(5.0, evaluate("max(5, 2)"), "max")
-    assertClose(16.0, evaluate("pow(2, 4)"), "pow")
-    assertEq("0", formatReal(-0.0), "negative zero")
+    assertClose(3.0, evaluate("1 + 2").re, "basic add")
+    assertClose(1.5, evaluate("3.5 - 2.0").re, "decimal sub")
+    assertClose(3.0, evaluate("--3").re, "double unary minus")
+    assertClose(5.0, evaluate("+2 + +3").re, "unary plus")
+    assertClose(1.0, evaluate(".5 + .5").re, "leading dot")
+    assertClose(150.0, evaluate("1e2 + 5E1").re, "scientific add")
+    assertClose(14.0, evaluate("2 + 3 * 4").re, "precedence")
+    assertClose(20.0, evaluate("(2 + 3) * 4").re, "parens")
+    assertClose(2.5, evaluate("5 / 2").re, "div")
+    assertClose(-1.0, evaluate("-7 % 3").re, "neg mod")
+    assertClose(1.5, evaluate("7.5 % 3").re, "float mod")
+    assertClose(512.0, evaluate("2^3^2").re, "right-assoc power")
+    assertClose(-4.0, evaluate("-2^2").re, "unary lower than power")
+    assertClose(4.0, evaluate("(-2)^2").re, "grouped neg power")
+    assertClose(Math.PI, evaluate("pi").re, "pi")
+    assertClose(Math.E, evaluate("e").re, "e")
+    assertClose(2.0 * Math.PI, evaluate("tau").re, "tau")
+    assertClose(3.0, evaluate("sqrt(9)").re, "sqrt")
+    assertClose(5.0, evaluate("abs(-5)").re, "abs")
+    assertClose(2.0, evaluate("floor(2.9)").re, "floor")
+    assertClose(3.0, evaluate("ceil(2.1)").re, "ceil")
+    assertClose(-2.0, evaluate("round(-1.5)").re, "round half away")
+    assertClose(0.0, evaluate("ln(1)").re, "ln")
+    assertClose(2.0, evaluate("log10(100)").re, "log10")
+    assertClose(1.0, evaluate("exp(0)").re, "exp")
+    assertClose(2.0, evaluate("min(5, 2)").re, "min")
+    assertClose(5.0, evaluate("max(5, 2)").re, "max")
+    assertClose(16.0, evaluate("pow(2, 4)").re, "pow")
+
+    // Complex arithmetic and principal branch cuts.
+    assertComplexClose(Complex(-1.0, 0.0), evaluate("i * i"), "i squared")
+    assertComplexClose(Complex(11.0, 2.0), evaluate("(1 + 2i) * (3 - 4i)"), "complex mul")
+    assertComplexClose(Complex(0.0, 1.0), evaluate("sqrt(-1)"), "sqrt neg")
+    assertComplexClose(Complex(0.0, -1.0), evaluate("i ^ 3"), "i cubed")
+    assertComplexClose(Complex.ZERO, evaluate("e ^ (i * pi) + 1"), "euler identity")
+    assertComplexClose(Complex(3.0, -4.0), evaluate("conj(3 + 4i)"), "conj")
+    assertClose(3.0, evaluate("re(3 + 4i)").re, "re")
+    assertClose(4.0, evaluate("im(3 + 4i)").re, "im")
+    assertClose(5.0, evaluate("abs(3 + 4i)").re, "abs complex")
+    assertClose(Math.PI, evaluate("arg(-1)").re, "arg -1")
+    assertComplexClose(Complex(0.0, Math.PI), evaluate("ln(-1)"), "ln -1")
+    assertComplexClose(Complex(0.0, Math.PI / Math.log(10.0)), evaluate("log10(-1)"), "log10 -1")
+    assertComplexClose(Complex(0.0, 2.0), evaluate("4i / 2"), "smith div real-dominant")
+    assertComplexClose(Complex(2.0, 0.0), evaluate("4i / 2i"), "smith div imag-dominant")
+    assertComplexClose(Complex.ONE, evaluate("0 ^ 0"), "zero pow zero")
+    assertComplexClose(Complex.ZERO, evaluate("0 ^ 2"), "zero pow positive")
+
+    val builder: (Double) -> Complex = Complex::real
+    assertComplexClose(Complex(2.0, 0.0), builder(2.0), "callable reference")
+
+    assertEq("0", formatComplex(Complex(-0.0, -0.0)), "negative zero")
+    assertEq("i", formatComplex(Complex.I), "unit imag")
+    assertEq("-i", formatComplex(-Complex.I), "neg unit imag")
+    assertEq("1 - i", formatComplex(Complex(1.0, -1.0)), "one minus i")
+    assertEq("3 + 4i", formatComplex(Complex(3.0, 4.0)), "three plus 4i")
     assertEq("1e12", formatReal(1e12), "sci positive exp")
     assertEq("2.5e-7", formatReal(2.5e-7), "sci negative exp")
     assertEq("1.2346", formatReal(1.23456, 4), "fixed precision")
     assertEq("-0.000001", formatReal(-1e-6, 6), "fixed min boundary")
-    assertFails("sqrt(-1)", "negative input", "sqrt neg")
-    assertFails("ln(0)", "> 0", "ln zero")
-    assertFails("log10(-1)", "> 0", "log10 neg")
-    assertFails("0^-1", "negative power", "zero neg pow")
-    assertFails("(-2)^0.5", "non-integer exponent", "neg frac pow")
+
+    assertFails("ln(0)", "zero input", "ln zero")
+    assertFails("log10(0)", "zero input", "log10 zero")
+    assertFails("0^-1", "non-positive or complex power", "zero neg pow")
+    assertFails("(1 + i) % 2", "real input", "complex mod")
+    assertFails("floor(i)", "real input", "complex floor")
+    assertFails("min(i, 1)", "real input", "complex min")
     assertFails("min(1)", "expects 2 argument", "min arity")
     assertFails("foo", "unknown identifier", "unknown ident")
     assertFails("foo(1)", "unknown function", "unknown fn")
     assertFails("1 / 0", "division by zero", "div zero")
```

</details>
