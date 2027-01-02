### Diff Summary

**13 files changed**: **-561** deletions, **+873** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `README.md` | `2.7kB +12B` | -1 | +1 |
| `calcus/kotlin/Makefile` | `342B` | -1 | +1 |
| `calcus/kotlin/src/main/kotlin/calcus/Main.kt` | `0.8kB −18kB` | -559 | +17 |
| `calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt` | `8kB +2.4kB` | -0 | +48 |
| `calcus/kotlin/src/main/kotlin/calcus/CalcException.kt` | `added, +0.5kB` | -0 | +14 |
| `calcus/kotlin/src/main/kotlin/calcus/Cli.kt` | `added, +3.2kB` | -0 | +93 |
| `calcus/kotlin/src/main/kotlin/calcus/Complex.kt` | `added, +6kB` | -0 | +175 |
| `calcus/kotlin/src/main/kotlin/calcus/Evaluator.kt` | `added, +6kB` | -0 | +182 |
| `calcus/kotlin/src/main/kotlin/calcus/Expr.kt` | `added, +0.6kB` | -0 | +15 |
| `calcus/kotlin/src/main/kotlin/calcus/Formatter.kt` | `added, +2.9kB` | -0 | +87 |
| `calcus/kotlin/src/main/kotlin/calcus/Lexer.kt` | `added, +4.1kB` | -0 | +105 |
| `calcus/kotlin/src/main/kotlin/calcus/Parser.kt` | `added, +3.4kB` | -0 | +111 |
| `calcus/kotlin/src/main/kotlin/calcus/Token.kt` | `added, +304B` | -0 | +24 |

<details open>
<summary><b>README.md</b> <code>(2.7kB +12B: -1 +1)</code></summary>

```diff
@@ -5,9 +5,9 @@
 ## Subprojects
 
 | Directory | Domain | Stack |
 | :--- | :--- | :--- |
-| `calcus/` | Command-line arithmetic expression calculator | C11, C++20, Go, Python 3.12, TypeScript, JavaScript, Perl v5.40, PHP 8.3, Java 25 |
+| `calcus/` | Command-line arithmetic expression calculator | C11, C++20, Go, Python 3.12, TypeScript, JavaScript, Perl v5.40, PHP 8.3, Java 25, Kotlin 2.4 |
 | `web/meridian/` | **Meridian Observatory** static skywatching almanac | HTML5, CSS3, XML (SVG, Atom 1.0, Sitemap) |
 | `web/solstice/html/` | **Solstice** single-page solar clock & daylight calculator | HTML5 with inline CSS, JS, JSON, ES module, event handlers, and SVG assets |
 | `web/solstice/astro/` | **Solar Dial Islands** multi-framework clock dial | Astro, Vue 3, Svelte 5, Markdown (YAML/TOML frontmatter), YAML |
 | `web/solstice/scss/` | **Solstice Stylesheets** preprocessor showcase | SCSS, Less, HTML5 |
```

</details>

<details open>
<summary><b>calcus/kotlin/Makefile</b> <code>(342B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(GRADLE) --offline unitTest
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 5 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Main.kt</b> <code>(0.8kB −18kB: -559 +17)</code></summary>

```diff
@@ -1,573 +1,31 @@
 @file:JvmName("Main")
 
 package calcus
 
-import java.math.BigDecimal
-import java.math.RoundingMode
-import java.util.Locale
-import kotlin.math.E
-import kotlin.math.PI
-import kotlin.math.abs
-import kotlin.math.atan2
-import kotlin.math.ceil
-import kotlin.math.cos
-import kotlin.math.exp
-import kotlin.math.floor
-import kotlin.math.hypot
-import kotlin.math.ln
-import kotlin.math.max
-import kotlin.math.min
-import kotlin.math.pow
-import kotlin.math.sin
-import kotlin.math.sqrt
 import kotlin.system.exitProcess
 
-private const val ZERO_SNAP: Double = 1e-12
-private const val FIXED_MIN: Double = 1e-6
-private const val FIXED_MAX: Double = 1e12
-private const val DEFAULT_PRECISION: Int = 9
-private val LN_10: Double = ln(10.0)
-
-/**
- * Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
- */
-class CalcException(message: String, val col: Int? = null) : RuntimeException(message) {
-    /** Formats this error according to the calcus CLI diagnostic contract. */
-    fun format(): String = col?.let { "error[col $it]: $message" } ?: "error: $message"
-}
-
-/**
- * Immutable complex number value with operator overloads and Smith division for numerical stability.
- */
-data class Complex(val re: Double, val im: Double = 0.0) {
-    val isFinite: Boolean get() = re.isFinite() && im.isFinite()
-    val isReal: Boolean get() = abs(im) < ZERO_SNAP
-    val isZero: Boolean get() = re == 0.0 && im == 0.0
-
-    operator fun unaryPlus(): Complex = this
-    operator fun unaryMinus(): Complex = Complex(-re, -im)
-    operator fun plus(other: Complex): Complex = Complex(re + other.re, im + other.im)
-    operator fun minus(other: Complex): Complex = Complex(re - other.re, im - other.im)
-    operator fun times(other: Complex): Complex = Complex(
-        re * other.re - im * other.im,
-        re * other.im + im * other.re,
-    )
-
-    operator fun div(other: Complex): Complex {
-        val c = other.re
-        val d = other.im
-        if (abs(c) >= abs(d)) {
-            val r = d / c
-            val denom = c + d * r
-            return Complex((re + im * r) / denom, (im - re * r) / denom)
-        }
-        val r = c / d
-        val denom = d + c * r
-        return Complex((re * r + im) / denom, (im * r - re) / denom)
-    }
-
-    fun conj(): Complex = Complex(re, -im)
-    fun absVal(): Double = hypot(re, im)
-    fun arg(): Double = atan2(if (im == 0.0) 0.0 else im, if (re == 0.0) 0.0 else re)
-
-    fun requireReal(name: String, col: Int): Double {
-        if (abs(im) >= ZERO_SNAP) {
-            throw CalcException("$name requires real input", col)
-        }
-        return re
-    }
-
-    fun requireFinite(col: Int): Complex {
-        if (!isFinite) throw CalcException("non-finite result", col)
-        return this
-    }
-
-    companion object {
-        val ZERO = Complex(0.0, 0.0)
-        val ONE = Complex(1.0, 0.0)
-        val I = Complex(0.0, 1.0)
-
-        fun real(value: Double): Complex = Complex(value, 0.0)
-        fun imag(value: Double): Complex = Complex(0.0, value)
-    }
-}
-
-private fun Double.toComplex(): Complex = Complex.real(this)
-
-private fun Complex.sqrtPrincipal(): Complex {
-    if (im == 0.0 && re >= 0.0) {
-        return Complex.real(sqrt(re))
-    }
-    val mag = absVal()
-    val u = sqrt(max(0.0, (mag + re) / 2.0))
-    val vMag = sqrt(max(0.0, (mag - re) / 2.0))
-    val v = if (im < 0.0) -vMag else vMag
-    return Complex(u, v)
-}
-
-private fun Complex.expPrincipal(): Complex {
-    val mag = exp(re)
-    return Complex(mag * cos(im), mag * sin(im))
-}
-
-private fun Complex.lnPrincipal(col: Int): Complex {
-    if (isZero) throw CalcException("ln domain error: zero input", col)
-    return Complex(ln(absVal()), arg())
-}
-
-private fun Complex.log10Principal(col: Int): Complex {
-    if (isZero) throw CalcException("log10 domain error: zero input", col)
-    return lnPrincipal(col) / Complex.real(LN_10)
-}
-
-private fun Complex.powPrincipal(exponent: Complex, col: Int): Complex {
-    if (isZero) {
-        if (exponent.isZero) return Complex.ONE
-        if (exponent.isReal && exponent.re > 0.0) return Complex.ZERO
-        throw CalcException("zero raised to a non-positive or complex power", col)
-    }
-    if (isReal && exponent.isReal) {
-        val b = re
-        val e = exponent.re
-        if (b > 0.0 || e == floor(e)) {
-            return b.pow(e).toComplex()
-        }
-    }
-    return (exponent * lnPrincipal(col)).expPrincipal()
-}
-
-enum class TokenKind {
-    NUMBER,
-    IMAG,
-    IDENT,
-    PLUS,
-    MINUS,
-    STAR,
-    SLASH,
-    PERCENT,
-    CARET,
-    COMMA,
-    LPAREN,
-    RPAREN,
-    EOF,
-}
-
-data class Token(
-    val kind: TokenKind,
-    val value: Double = 0.0,
-    val text: String = "",
-    val col: Int,
-)
-
-/*
- * Stage 4 AST representation.
- * /* Nested block comment verified by diffuse-syntax. */
- */
-sealed interface Expr {
-    val col: Int
-
-    data class Literal(val value: Complex, override val col: Int) : Expr
-    data class ConstRef(val name: String, override val col: Int) : Expr
-    data class UnaryOp(val op: TokenKind, val operand: Expr, override val col: Int) : Expr
-    data class BinaryOp(val op: TokenKind, val left: Expr, val right: Expr, override val col: Int) : Expr
-    data class Call(val name: String, val args: List<Expr>, override val col: Int) : Expr
-}
-
-private class Lexer(private val input: String) {
-    private val bytes = input.toByteArray(Charsets.UTF_8)
-    private var pos = 0
-
-    fun tokenize(): List<Token> {
-        val tokens = mutableListOf<Token>()
-        while (pos < bytes.size) {
-            val b = bytes[pos]
-            when {
-                b == ' '.code.toByte() || b == '\t'.code.toByte() ||
-                    b == '\n'.code.toByte() || b == '\r'.code.toByte() -> pos++
-                b == '+'.code.toByte() -> emit(tokens, TokenKind.PLUS)
-                b == '-'.code.toByte() -> emit(tokens, TokenKind.MINUS)
-                b == '*'.code.toByte() -> emit(tokens, TokenKind.STAR)
-                b == '/'.code.toByte() -> emit(tokens, TokenKind.SLASH)
-                b == '%'.code.toByte() -> emit(tokens, TokenKind.PERCENT)
-                b == '^'.code.toByte() -> emit(tokens, TokenKind.CARET)
-                b == ','.code.toByte() -> emit(tokens, TokenKind.COMMA)
-                b == '('.code.toByte() -> emit(tokens, TokenKind.LPAREN)
-                b == ')'.code.toByte() -> emit(tokens, TokenKind.RPAREN)
-                b.isAsciiDigit() || b == '.'.code.toByte() -> tokens.add(readNumber())
-                b.isIdentStart() -> tokens.add(readIdent())
-                else -> throw CalcException("unexpected character '${describeByte(b)}'", pos + 1)
-            }
-        }
-        tokens.add(Token(TokenKind.EOF, col = bytes.size + 1))
-        return tokens
-    }
-
-    private fun emit(tokens: MutableList<Token>, kind: TokenKind) {
-        tokens.add(Token(kind, col = pos + 1))
-        pos++
-    }
-
-    private fun readNumber(): Token {
-        val start = pos
-        var sawDigit = false
-        while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
-            sawDigit = true
-            pos++
-        }
-        if (pos < bytes.size && bytes[pos] == '.'.code.toByte()) {
-            pos++
-            while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
-                sawDigit = true
-                pos++
-            }
-        }
-        if (!sawDigit) {
-            throw CalcException("invalid number literal", start + 1)
-        }
-        if (pos < bytes.size && (bytes[pos] == 'e'.code.toByte() || bytes[pos] == 'E'.code.toByte())) {
-            val expStart = pos
-            pos++
-            if (pos < bytes.size && (bytes[pos] == '+'.code.toByte() || bytes[pos] == '-'.code.toByte())) {
-                pos++
-            }
-            val digitsStart = pos
-            while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
-                pos++
-            }
-            if (pos == digitsStart) {
-                throw CalcException("invalid exponent in number literal", expStart + 1)
-            }
-        }
-        val raw = String(bytes, start, pos - start, Charsets.UTF_8)
-        val value = raw.toDoubleOrNull() ?: throw CalcException("invalid number literal", start + 1)
-        if (!value.isFinite()) {
-            throw CalcException("number literal out of range", start + 1)
-        }
-        if (pos < bytes.size && bytes[pos] == 'i'.code.toByte() &&
-            (pos + 1 >= bytes.size || !bytes[pos + 1].isIdentPart())
-        ) {
-            pos++
-            return Token(TokenKind.IMAG, value = value, col = start + 1)
-        }
-        return Token(TokenKind.NUMBER, value = value, col = start + 1)
-    }
-
-    private fun readIdent(): Token {
-        val start = pos
-        while (pos < bytes.size && bytes[pos].isIdentPart()) {
-            pos++
-        }
-        val name = String(bytes, start, pos - start, Charsets.UTF_8)
-        return Token(TokenKind.IDENT, text = name, col = start + 1)
-    }
-
-    private fun Byte.isAsciiDigit(): Boolean = this in '0'.code.toByte()..'9'.code.toByte()
-    private fun Byte.isIdentStart(): Boolean =
-        this in 'A'.code.toByte()..'Z'.code.toByte() ||
-            this in 'a'.code.toByte()..'z'.code.toByte() ||
-            this == '_'.code.toByte()
-
-    private fun Byte.isIdentPart(): Boolean = isIdentStart() || isAsciiDigit()
-
-    private fun describeByte(b: Byte): String = when (val v = b.toInt() and 0xFF) {
-        in 0x20..0x7E -> v.toChar().toString()
-        else -> String.format(Locale.ROOT, "0x%02x", v)
-    }
-}
-
-private class Parser(private val tokens: List<Token>) {
-    private var idx = 0
-
-    fun parseExpression(): Expr {
-        val expr = parseExpr()
-        val tok = peek()
-        if (tok.kind != TokenKind.EOF) {
-            throw CalcException("unexpected trailing token", tok.col)
-        }
-        return expr
-    }
-
-    private fun parseExpr(): Expr {
-        var node = parseTerm()
-        while (peek().kind == TokenKind.PLUS || peek().kind == TokenKind.MINUS) {
-            val op = advance()
-            val rhs = parseTerm()
-            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
-        }
-        return node
-    }
-
-    private fun parseTerm(): Expr {
-        var node = parseUnary()
-        while (peek().kind in TERM_OPS) {
-            val op = advance()
-            val rhs = parseUnary()
-            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
-        }
-        return node
-    }
-
-    private fun parseUnary(): Expr = when (peek().kind) {
-        TokenKind.PLUS, TokenKind.MINUS -> {
-            val op = advance()
-            Expr.UnaryOp(op.kind, parseUnary(), op.col)
-        }
-        else -> parsePower()
-    }
-
-    private fun parsePower(): Expr {
-        val base = parsePrimary()
-        if (peek().kind == TokenKind.CARET) {
-            val op = advance()
-            val exponent = parseUnary()
-            return Expr.BinaryOp(TokenKind.CARET, base, exponent, op.col)
-        }
-        return base
-    }
-
-    private fun parsePrimary(): Expr {
-        val tok = peek()
-        return when (tok.kind) {
-            TokenKind.NUMBER -> {
-                advance()
-                Expr.Literal(Complex.real(tok.value), tok.col)
-            }
-            TokenKind.IMAG -> {
-                advance()
-                Expr.Literal(Complex.imag(tok.value), tok.col)
-            }
-            TokenKind.IDENT -> {
-                val ident = advance()
-                if (peek().kind == TokenKind.LPAREN) {
-                    parseCall(ident)
-                } else {
-                    Expr.ConstRef(ident.text, ident.col)
-                }
-            }
-            TokenKind.LPAREN -> {
-                val open = advance()
-                val inner = parseExpr()
-                val close = peek()
-                if (close.kind != TokenKind.RPAREN) {
-                    throw CalcException("unclosed '(' opened at column ${open.col}", close.col)
-                }
-                advance()
-                inner
-            }
-            TokenKind.RPAREN -> throw CalcException("unexpected ')'", tok.col)
-            else -> throw CalcException("expected expression", tok.col)
-        }
-    }
-
-    private fun parseCall(ident: Token): Expr {
-        val open = advance()
-        val args = mutableListOf<Expr>()
-        if (peek().kind != TokenKind.RPAREN) {
-            args.add(parseExpr())
-            while (peek().kind == TokenKind.COMMA) {
-                advance()
-                args.add(parseExpr())
-            }
-        }
-        val close = peek()
-        if (close.kind != TokenKind.RPAREN) {
-            throw CalcException("unclosed '(' opened at column ${open.col}", close.col)
-        }
-        advance()
-        return Expr.Call(ident.text, args, ident.col)
-    }
-
-    private fun peek(): Token = tokens[idx]
-    private fun advance(): Token = tokens[idx++]
-
-    private companion object {
-        val TERM_OPS = setOf(TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT)
-    }
-}
-
-private fun roundHalfAway(x: Double): Double = if (x >= 0.0) floor(x + 0.5) else -floor(-x + 0.5)
-
-private fun requireArity(call: Expr.Call, expected: Int) {
-    if (call.args.size != expected) {
-        throw CalcException("${call.name}() expects $expected argument(s), got ${call.args.size}", call.col)
-    }
-}
-
-private val REAL_UNARY_OPS: Map<String, (Double) -> Double> = mapOf(
-    "floor" to ::floor,
-    "ceil" to ::ceil,
-    "round" to ::roundHalfAway,
-)
-
-private val REAL_BINARY_OPS: Map<String, (Double, Double) -> Double> = mapOf(
-    "min" to ::min,
-    "max" to ::max,
-)
-
-private fun evalExpr(expr: Expr): Complex = when (expr) {
-    is Expr.Literal -> expr.value
-    is Expr.ConstRef -> when (expr.name) {
-        "pi" -> PI.toComplex()
-        "e" -> E.toComplex()
-        "tau" -> (2.0 * PI).toComplex()
-        "i" -> Complex.I
-        else -> throw CalcException("unknown identifier '${expr.name}'", expr.col)
-    }
-    is Expr.UnaryOp -> {
-        val v = evalExpr(expr.operand)
-        (if (expr.op == TokenKind.MINUS) -v else +v).requireFinite(expr.col)
-    }
-    is Expr.BinaryOp -> {
-        val l = evalExpr(expr.left)
-        val r = evalExpr(expr.right)
-        val res = when (expr.op) {
-            TokenKind.PLUS -> l + r
-            TokenKind.MINUS -> l - r
-            TokenKind.STAR -> l * r
-            TokenKind.SLASH -> {
-                if (r.isZero) throw CalcException("division by zero", expr.col)
-                l / r
-            }
-            TokenKind.PERCENT -> {
-                val lv = l.requireReal("%", expr.col)
-                val rv = r.requireReal("%", expr.col)
-                if (rv == 0.0) throw CalcException("modulo by zero", expr.col)
-                Complex.real(lv % rv)
-            }
-            TokenKind.CARET -> l.powPrincipal(r, expr.col)
-            else -> error("unreachable")
-        }
-        res.requireFinite(expr.col)
-    }
-    is Expr.Call -> evalCall(expr)
-}
-
-private fun evalCall(call: Expr.Call): Complex {
-    val args = call.args.map(::evalExpr)
-    REAL_UNARY_OPS[call.name]?.let { fn ->
-        requireArity(call, 1)
-        return fn(args[0].requireReal(call.name, call.col)).toComplex().requireFinite(call.col)
-    }
-    REAL_BINARY_OPS[call.name]?.let { fn ->
-        requireArity(call, 2)
-        val a = args[0].requireReal(call.name, call.col)
-        val b = args[1].requireReal(call.name, call.col)
-        return fn(a, b).toComplex().requireFinite(call.col)
-    }
-    val result = when (call.name) {
-        "sqrt" -> {
-            requireArity(call, 1)
-            args[0].sqrtPrincipal()
-        }
-        "abs" -> {
-            requireArity(call, 1)
-            Complex.real(args[0].absVal())
-        }
-        "arg" -> {
-            requireArity(call, 1)
-            Complex.real(args[0].arg())
-        }
-        "re" -> {
-            requireArity(call, 1)
-            Complex.real(args[0].re)
-        }
-        "im" -> {
-            requireArity(call, 1)
-            Complex.real(args[0].im)
-        }
-        "conj" -> {
-            requireArity(call, 1)
-            args[0].conj()
-        }
-        "ln" -> {
-            requireArity(call, 1)
-            args[0].lnPrincipal(call.col)
-        }
-        "log10" -> {
-            requireArity(call, 1)
-            args[0].log10Principal(call.col)
-        }
-        "exp" -> {
-            requireArity(call, 1)
-            args[0].expPrincipal()
-        }
-        "pow" -> {
-            requireArity(call, 2)
-            args[0].powPrincipal(args[1], call.col)
-        }
-        else -> throw CalcException("unknown function '${call.name}'", call.col)
-    }
-    return result.requireFinite(call.col)
-}
-
-/**
- * Evaluates a Stage 4 complex expression string.
- *
- * @param expr Expression source text.
- * @return Finite complex result.
- * @throws CalcException On lexical, syntax, arity, domain, or arithmetic error.
- */
-fun evaluate(expr: String): Complex = evalExpr(Parser(Lexer(expr).tokenize()).parseExpression()).requireFinite(1)
-
-fun snapZero(x: Double): Double = if (abs(x) < ZERO_SNAP) 0.0 else x
-
-fun formatReal(raw: Double, precision: Int = DEFAULT_PRECISION): String {
-    if (!raw.isFinite()) {
-        throw CalcException("non-finite result")
-    }
-    val x = snapZero(raw)
-    if (x == 0.0) {
-        return "0"
-    }
-    val mag = abs(x)
-    return if (mag >= FIXED_MIN && mag < FIXED_MAX) {
-        val bd = BigDecimal.valueOf(x).setScale(precision, RoundingMode.HALF_UP).stripTrailingZeros()
-        val s = bd.toPlainString()
-        if (s == "-0") "0" else s
-    } else {
-        val formatted = String.format(Locale.ROOT, "%.${precision}e", x)
-        val eIdx = formatted.indexOf('e')
-        var mantissa = formatted.substring(0, eIdx)
-        if ('.' in mantissa) {
-            mantissa = mantissa.trimEnd('0').trimEnd('.')
-        }
-        val expRaw = formatted.substring(eIdx + 1)
-        val expSign = if (expRaw.startsWith("-")) "-" else ""
-        val expDigits = expRaw.removePrefix("+").removePrefix("-").trimStart('0').ifEmpty { "0" }
-        val result = "${mantissa}e$expSign$expDigits"
-        if (result == "-0e0") "0" else result
-    }
-}
-
-fun formatComplex(raw: Complex, precision: Int = DEFAULT_PRECISION): String {
-    if (!raw.isFinite) {
-        throw CalcException("non-finite result")
-    }
-    val re = snapZero(raw.re)
-    val im = snapZero(raw.im)
-    if (im == 0.0) {
-        return formatReal(re, precision)
-    }
-    val imagMag = formatReal(abs(im), precision)
-    val imagPart = if (imagMag == "1") "i" else "${imagMag}i"
-    if (re == 0.0) {
-        return if (im < 0.0) "-$imagPart" else imagPart
-    }
-    val realPart = formatReal(re, precision)
-    return if (im < 0.0) "$realPart - $imagPart" else "$realPart + $imagPart"
-}
-
 fun main(args: Array<String>) {
-    val exprArgs = if (args.firstOrNull() == "--") args.drop(1) else args.toList()
-    if (exprArgs.isEmpty()) {
-        System.err.println("usage: calcus [--] <EXPR>...")
+    val cmd = try {
+        Cli.parse(args)
+    } catch (e: CliException) {
+        System.err.println("error: ${e.message}")
         exitProcess(2)
     }
-    val expr = exprArgs.joinToString(" ")
-    try {
-        println(formatComplex(evaluate(expr)))
-    } catch (e: CalcException) {
-        System.err.println(e.format())
-        exitProcess(1)
+
+    when (cmd) {
+        CliCommand.Help -> println(Cli.HELP_TEXT)
+        CliCommand.Version -> println("calcus $VERSION")
+        is CliCommand.Eval -> try {
+            val value = evaluate(cmd.expr, cmd.angleMode)
+            val output = if (cmd.json) {
+                formatJson(cmd.expr, value, cmd.precision)
+            } else {
+                formatComplex(value, cmd.precision)
+            }
+            println(output)
+        } catch (e: CalcException) {
+            System.err.println(e.format())
+            exitProcess(1)
+        }
     }
 }
```

</details>

<details open>
<summary><b>calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt</b> <code>(8kB +2.4kB: -0 +48)</code></summary>

```diff
@@ -39,8 +39,21 @@
         passed++
     }
 }
 
+private fun assertCliFails(args: Array<String>, expectedSubstr: String, label: String) {
+    try {
+        val cmd = Cli.parse(args)
+        throw AssertionError("$label: expected CLI error, got $cmd")
+    } catch (e: CliException) {
+        val msg = e.message.orEmpty()
+        if (!msg.contains(expectedSubstr)) {
+            throw AssertionError("$label: expected '$expectedSubstr' in '$msg'")
+        }
+        passed++
+    }
+}
+
 fun main() {
     val mask = 0x0F_00 and 0b0000_1111_0000_0000
     assertEq("3840", mask.toString(), "numeric literals")
     assertClose(3.0, evaluate("1 + 2").re, "basic add")

@@ -89,11 +102,24 @@
     assertComplexClose(Complex(2.0, 0.0), evaluate("4i / 2i"), "smith div imag-dominant")
     assertComplexClose(Complex.ONE, evaluate("0 ^ 0"), "zero pow zero")
     assertComplexClose(Complex.ZERO, evaluate("0 ^ 2"), "zero pow positive")
 
+    // Trigonometry and hyperbolic functions.
+    assertClose(0.0, evaluate("sin(pi)").re, "sin pi")
+    assertClose(-1.0, evaluate("cos(pi)").re, "cos pi")
+    assertClose(1.0, evaluate("tan(pi / 4)").re, "tan pi/4")
+    assertClose(0.5, evaluate("sin(30)", AngleMode.DEG).re, "sin 30 deg")
+    assertClose(30.0, evaluate("asin(0.5)", AngleMode.DEG).re, "asin 0.5 deg")
+    assertClose(60.0, evaluate("acos(0.5)", AngleMode.DEG).re, "acos 0.5 deg")
+    assertClose(45.0, evaluate("atan(1)", AngleMode.DEG).re, "atan 1 deg")
+    assertClose(45.0, evaluate("atan2(1, 1)", AngleMode.DEG).re, "atan2 deg")
+    assertClose(1.0, evaluate("cosh(1)^2 - sinh(1)^2").re, "hyperbolic identity")
+    assertClose(Math.tanh(1.0), evaluate("tanh(1)").re, "tanh 1")
+
     val builder: (Double) -> Complex = Complex::real
     assertComplexClose(Complex(2.0, 0.0), builder(2.0), "callable reference")
 
+    // Formatting and RFC 8259 JSON escaping.
     assertEq("0", formatComplex(Complex(-0.0, -0.0)), "negative zero")
     assertEq("i", formatComplex(Complex.I), "unit imag")
     assertEq("-i", formatComplex(-Complex.I), "neg unit imag")
     assertEq("1 - i", formatComplex(Complex(1.0, -1.0)), "one minus i")

@@ -101,12 +127,34 @@
     assertEq("1e12", formatReal(1e12), "sci positive exp")
     assertEq("2.5e-7", formatReal(2.5e-7), "sci negative exp")
     assertEq("1.2346", formatReal(1.23456, 4), "fixed precision")
     assertEq("-0.000001", formatReal(-1e-6, 6), "fixed min boundary")
+    assertEq(
+        """{"expr":"3 + 4i","real":3,"imag":4,"formatted":"3 + 4i"}""",
+        formatJson("3 + 4i", Complex(3.0, 4.0)),
+        "json complex",
+    )
+    assertEq("""a\"b\\c\nd\u0007""", escapeJson("a\"b\\c\nd\u0007"), "json escape")
 
+    // CLI parsing.
+    assertEq("Help", Cli.parse(arrayOf("--help")).let { it::class.simpleName.orEmpty() }, "cli help")
+    assertEq("Version", Cli.parse(arrayOf("-V")).let { it::class.simpleName.orEmpty() }, "cli version")
+    val evalCmd = Cli.parse(arrayOf("--deg", "--precision=4", "--json", "--", "-2 + 1")) as CliCommand.Eval
+    assertEq("-2 + 1", evalCmd.expr, "cli expr")
+    assertEq("DEG", evalCmd.angleMode.name, "cli deg")
+    assertEq("4", evalCmd.precision.toString(), "cli precision")
+    assertEq("true", evalCmd.json.toString(), "cli json")
+    assertCliFails(arrayOf("--precision", "16", "1"), "out of range", "cli precision range")
+    assertCliFails(arrayOf("--bogus", "1"), "unknown flag", "cli unknown flag")
+    assertCliFails(emptyArray(), "missing expression", "cli missing expr")
+
+    // Error cases.
     assertFails("ln(0)", "zero input", "ln zero")
     assertFails("log10(0)", "zero input", "log10 zero")
     assertFails("0^-1", "non-positive or complex power", "zero neg pow")
+    assertFails("tan(pi / 2)", "pole", "tan pole")
+    assertFails("atan(i)", "singularity", "atan i")
+    assertFails("atan2(i, 1)", "real input", "atan2 complex")
     assertFails("(1 + i) % 2", "real input", "complex mod")
     assertFails("floor(i)", "real input", "complex floor")
     assertFails("min(i, 1)", "real input", "complex min")
     assertFails("min(1)", "expects 2 argument", "min arity")
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/CalcException.kt</b> <code>(added, +0.5kB: -0 +14)</code></summary>

```diff
@@ -1,0 +1,14 @@
+package calcus
+
+/**
+ * Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
+ */
+class CalcException(message: String, @get:JvmName("column") val col: Int? = null) : RuntimeException(message) {
+    /** Formats this error according to the calcus CLI diagnostic contract. */
+    fun format(): String = col?.let { "error[col $it]: $message" } ?: "error: $message"
+}
+
+/**
+ * Signals a command-line usage or flag validation error (exit code 2).
+ */
+class CliException(message: String) : RuntimeException(message)
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Cli.kt</b> <code>(added, +3.2kB: -0 +93)</code></summary>

```diff
@@ -1,0 +1,93 @@
+package calcus
+
+const val VERSION: String = "0.5.0"
+const val MIN_PRECISION: Int = 0
+const val MAX_PRECISION: Int = 15
+
+sealed interface CliCommand {
+    data object Help : CliCommand
+    data object Version : CliCommand
+    data class Eval(
+        val expr: String,
+        val angleMode: AngleMode,
+        val precision: Int,
+        val json: Boolean,
+    ) : CliCommand
+}
+
+object Cli {
+    val HELP_TEXT: String = """
+        calcus $VERSION — command-line complex arithmetic calculator
+
+        USAGE:
+            calcus [OPTIONS] [--] <EXPR>...
+
+        OPTIONS:
+            --deg                Use degrees for trigonometric functions
+            --rad                Use radians for trigonometric functions (default)
+            --precision <N>      Fractional precision in $MIN_PRECISION..$MAX_PRECISION (default $DEFAULT_PRECISION)
+            --json               Emit RFC-8259 JSON result object
+            -h, --help           Show this help text and exit
+            -V, --version        Show version information and exit
+    """.trimIndent()
+
+    @JvmStatic
+    fun parse(args: Array<String>): CliCommand {
+        var angleMode = AngleMode.RAD
+        var precision = DEFAULT_PRECISION
+        var json = false
+        var endOfFlags = false
+        val exprParts = mutableListOf<String>()
+
+        var i = 0
+        while (i < args.size) {
+            val arg = args[i]
+            if (endOfFlags) {
+                exprParts.add(arg)
+                i++
+                continue
+            }
+            when {
+                arg == "--" -> endOfFlags = true
+                arg == "-h" || arg == "--help" -> return CliCommand.Help
+                arg == "-V" || arg == "--version" -> return CliCommand.Version
+                arg == "--deg" -> angleMode = AngleMode.DEG
+                arg == "--rad" -> angleMode = AngleMode.RAD
+                arg == "--json" -> json = true
+                arg == "--precision" -> {
+                    if (i + 1 >= args.size) {
+                        throw CliException("missing value for --precision")
+                    }
+                    precision = parsePrecision(args[++i])
+                }
+                arg.startsWith("--precision=") -> {
+                    precision = parsePrecision(arg.removePrefix("--precision="))
+                }
+                arg.startsWith("-") && arg.length > 1 -> {
+                    throw CliException("unknown flag '$arg'")
+                }
+                else -> exprParts.add(arg)
+            }
+            i++
+        }
+
+        if (exprParts.isEmpty()) {
+            throw CliException("missing expression; run 'calcus --help' for usage")
+        }
+        return CliCommand.Eval(
+            expr = exprParts.joinToString(" "),
+            angleMode = angleMode,
+            precision = precision,
+            json = json,
+        )
+    }
+
+    private fun parsePrecision(raw: String): Int {
+        val value = raw.toIntOrNull()
+            ?: throw CliException("invalid precision '$raw' (expected integer in $MIN_PRECISION..$MAX_PRECISION)")
+        if (value !in MIN_PRECISION..MAX_PRECISION) {
+            throw CliException("precision $value out of range ($MIN_PRECISION..$MAX_PRECISION)")
+        }
+        return value
+    }
+}
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Complex.kt</b> <code>(added, +6kB: -0 +175)</code></summary>

```diff
@@ -1,0 +1,175 @@
+package calcus
+
+import kotlin.math.PI
+import kotlin.math.abs
+import kotlin.math.atan2
+import kotlin.math.cos
+import kotlin.math.cosh
+import kotlin.math.exp
+import kotlin.math.floor
+import kotlin.math.hypot
+import kotlin.math.ln
+import kotlin.math.max
+import kotlin.math.pow
+import kotlin.math.sin
+import kotlin.math.sinh
+import kotlin.math.sqrt
+
+const val ZERO_SNAP: Double = 1e-12
+private val LN_10: Double = ln(10.0)
+private const val DEG_TO_RAD: Double = PI / 180.0
+private const val RAD_TO_DEG: Double = 180.0 / PI
+
+/**
+ * Immutable complex number value with operator overloads and Smith division for numerical stability.
+ */
+data class Complex(
+    @get:JvmName("realPart") val re: Double,
+    @get:JvmName("imagPart") val im: Double = 0.0,
+) {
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
+        @JvmStatic
+        fun real(value: Double): Complex = Complex(value, 0.0)
+
+        @JvmStatic
+        fun imag(value: Double): Complex = Complex(0.0, value)
+    }
+}
+
+fun Double.toComplex(): Complex = Complex.real(this)
+
+fun Complex.sqrtPrincipal(): Complex {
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
+fun Complex.expPrincipal(): Complex {
+    val mag = exp(re)
+    return Complex(mag * cos(im), mag * sin(im))
+}
+
+fun Complex.lnPrincipal(col: Int): Complex {
+    if (isZero) throw CalcException("ln domain error: zero input", col)
+    return Complex(ln(absVal()), arg())
+}
+
+fun Complex.log10Principal(col: Int): Complex {
+    if (isZero) throw CalcException("log10 domain error: zero input", col)
+    return lnPrincipal(col) / Complex.real(LN_10)
+}
+
+fun Complex.powPrincipal(exponent: Complex, col: Int): Complex {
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
+fun Complex.sinPrincipal(): Complex = Complex(sin(re) * cosh(im), cos(re) * sinh(im))
+
+fun Complex.cosPrincipal(): Complex = Complex(cos(re) * cosh(im), -sin(re) * sinh(im))
+
+fun Complex.tanPrincipal(col: Int): Complex {
+    val denom = cosPrincipal()
+    if (abs(denom.re) < ZERO_SNAP && abs(denom.im) < ZERO_SNAP) {
+        throw CalcException("tan domain error: pole", col)
+    }
+    return sinPrincipal() / denom
+}
+
+fun Complex.sinhPrincipal(): Complex = Complex(sinh(re) * cos(im), cosh(re) * sin(im))
+
+fun Complex.coshPrincipal(): Complex = Complex(cosh(re) * cos(im), sinh(re) * sin(im))
+
+fun Complex.tanhPrincipal(col: Int): Complex {
+    val denom = coshPrincipal()
+    if (abs(denom.re) < ZERO_SNAP && abs(denom.im) < ZERO_SNAP) {
+        throw CalcException("tanh domain error: pole", col)
+    }
+    return sinhPrincipal() / denom
+}
+
+fun Complex.asinPrincipal(col: Int): Complex {
+    val inside = (Complex.ONE - this * this).sqrtPrincipal()
+    return -Complex.I * (Complex.I * this + inside).lnPrincipal(col)
+}
+
+fun Complex.acosPrincipal(col: Int): Complex = Complex.real(PI / 2.0) - asinPrincipal(col)
+
+fun Complex.atanPrincipal(col: Int): Complex {
+    val denom = Complex.I - this
+    if (denom.isZero || (Complex.I + this).isZero) {
+        throw CalcException("atan domain error: singularity at +-i", col)
+    }
+    return (Complex.I / Complex.real(2.0)) * ((Complex.I + this) / denom).lnPrincipal(col)
+}
+
+fun Complex.toRadiansIf(mode: AngleMode): Complex =
+    if (mode == AngleMode.DEG) this * Complex.real(DEG_TO_RAD) else this
+
+fun Complex.fromRadiansIf(mode: AngleMode): Complex =
+    if (mode == AngleMode.DEG) this * Complex.real(RAD_TO_DEG) else this
+
+fun Double.fromRadiansIf(mode: AngleMode): Double =
+    if (mode == AngleMode.DEG) this * RAD_TO_DEG else this
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Evaluator.kt</b> <code>(added, +6kB: -0 +182)</code></summary>

```diff
@@ -1,0 +1,182 @@
+package calcus
+
+import kotlin.math.E
+import kotlin.math.PI
+import kotlin.math.atan2
+import kotlin.math.ceil
+import kotlin.math.floor
+import kotlin.math.max
+import kotlin.math.min
+
+enum class AngleMode {
+    RAD,
+    DEG,
+}
+
+private fun roundHalfAway(x: Double): Double = if (x >= 0.0) floor(x + 0.5) else -floor(-x + 0.5)
+
+private fun requireArity(call: Expr.Call, expected: Int) {
+    if (call.args.size != expected) {
+        throw CalcException("${call.name}() expects $expected argument(s), got ${call.args.size}", call.col)
+    }
+}
+
+private val REAL_UNARY_OPS: Map<String, (Double) -> Double> = mapOf(
+    "floor" to ::floor,
+    "ceil" to ::ceil,
+    "round" to ::roundHalfAway,
+)
+
+private val REAL_BINARY_OPS: Map<String, (Double, Double) -> Double> = mapOf(
+    "min" to ::min,
+    "max" to ::max,
+)
+
+private fun evalExpr(expr: Expr, mode: AngleMode): Complex = when (expr) {
+    is Expr.Literal -> expr.value
+    is Expr.ConstRef -> when (expr.name) {
+        "pi" -> PI.toComplex()
+        "e" -> E.toComplex()
+        "tau" -> (2.0 * PI).toComplex()
+        "i" -> Complex.I
+        else -> throw CalcException("unknown identifier '${expr.name}'", expr.col)
+    }
+    is Expr.UnaryOp -> {
+        val v = evalExpr(expr.operand, mode)
+        (if (expr.op == TokenKind.MINUS) -v else +v).requireFinite(expr.col)
+    }
+    is Expr.BinaryOp -> {
+        val l = evalExpr(expr.left, mode)
+        val r = evalExpr(expr.right, mode)
+        val res = when (expr.op) {
+            TokenKind.PLUS -> l + r
+            TokenKind.MINUS -> l - r
+            TokenKind.STAR -> l * r
+            TokenKind.SLASH -> {
+                if (r.isZero) throw CalcException("division by zero", expr.col)
+                l / r
+            }
+            TokenKind.PERCENT -> {
+                val lv = l.requireReal("%", expr.col)
+                val rv = r.requireReal("%", expr.col)
+                if (rv == 0.0) throw CalcException("modulo by zero", expr.col)
+                Complex.real(lv % rv)
+            }
+            TokenKind.CARET -> l.powPrincipal(r, expr.col)
+            else -> error("unreachable")
+        }
+        res.requireFinite(expr.col)
+    }
+    is Expr.Call -> evalCall(expr, mode)
+}
+
+private fun evalCall(call: Expr.Call, mode: AngleMode): Complex {
+    val args = call.args.map { evalExpr(it, mode) }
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
+    val result = when (call.name) {
+        "sqrt" -> {
+            requireArity(call, 1)
+            args[0].sqrtPrincipal()
+        }
+        "abs" -> {
+            requireArity(call, 1)
+            Complex.real(args[0].absVal())
+        }
+        "arg" -> {
+            requireArity(call, 1)
+            Complex.real(args[0].arg())
+        }
+        "re" -> {
+            requireArity(call, 1)
+            Complex.real(args[0].re)
+        }
+        "im" -> {
+            requireArity(call, 1)
+            Complex.real(args[0].im)
+        }
+        "conj" -> {
+            requireArity(call, 1)
+            args[0].conj()
+        }
+        "ln" -> {
+            requireArity(call, 1)
+            args[0].lnPrincipal(call.col)
+        }
+        "log10" -> {
+            requireArity(call, 1)
+            args[0].log10Principal(call.col)
+        }
+        "exp" -> {
+            requireArity(call, 1)
+            args[0].expPrincipal()
+        }
+        "pow" -> {
+            requireArity(call, 2)
+            args[0].powPrincipal(args[1], call.col)
+        }
+        "sin" -> {
+            requireArity(call, 1)
+            args[0].toRadiansIf(mode).sinPrincipal()
+        }
+        "cos" -> {
+            requireArity(call, 1)
+            args[0].toRadiansIf(mode).cosPrincipal()
+        }
+        "tan" -> {
+            requireArity(call, 1)
+            args[0].toRadiansIf(mode).tanPrincipal(call.col)
+        }
+        "asin" -> {
+            requireArity(call, 1)
+            args[0].asinPrincipal(call.col).fromRadiansIf(mode)
+        }
+        "acos" -> {
+            requireArity(call, 1)
+            args[0].acosPrincipal(call.col).fromRadiansIf(mode)
+        }
+        "atan" -> {
+            requireArity(call, 1)
+            args[0].atanPrincipal(call.col).fromRadiansIf(mode)
+        }
+        "atan2" -> {
+            requireArity(call, 2)
+            val y = args[0].requireReal("atan2", call.col)
+            val x = args[1].requireReal("atan2", call.col)
+            Complex.real(atan2(if (y == 0.0) 0.0 else y, if (x == 0.0) 0.0 else x).fromRadiansIf(mode))
+        }
+        "sinh" -> {
+            requireArity(call, 1)
+            args[0].sinhPrincipal()
+        }
+        "cosh" -> {
+            requireArity(call, 1)
+            args[0].coshPrincipal()
+        }
+        "tanh" -> {
+            requireArity(call, 1)
+            args[0].tanhPrincipal(call.col)
+        }
+        else -> throw CalcException("unknown function '${call.name}'", call.col)
+    }
+    return result.requireFinite(call.col)
+}
+
+/**
+ * Evaluates a Stage 5 complex expression string.
+ *
+ * @param expr Expression source text.
+ * @param mode Angle mode for trigonometric functions.
+ * @return Finite complex result.
+ * @throws CalcException On lexical, syntax, arity, domain, or arithmetic error.
+ */
+fun evaluate(expr: String, mode: AngleMode = AngleMode.RAD): Complex =
+    evalExpr(Parser(Lexer(expr).tokenize()).parseExpression(), mode).requireFinite(1)
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Expr.kt</b> <code>(added, +0.6kB: -0 +15)</code></summary>

```diff
@@ -1,0 +1,15 @@
+package calcus
+
+/*
+ * Stage 5 AST representation.
+ * /* Nested block comment verified by diffuse-syntax. */
+ */
+sealed interface Expr {
+    val col: Int
+
+    data class Literal(val value: Complex, override val col: Int) : Expr
+    data class ConstRef(val name: String, override val col: Int) : Expr
+    data class UnaryOp(val op: TokenKind, val operand: Expr, override val col: Int) : Expr
+    data class BinaryOp(val op: TokenKind, val left: Expr, val right: Expr, override val col: Int) : Expr
+    data class Call(val name: String, val args: List<Expr>, override val col: Int) : Expr
+}
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Formatter.kt</b> <code>(added, +2.9kB: -0 +87)</code></summary>

```diff
@@ -1,0 +1,87 @@
+package calcus
+
+import java.math.BigDecimal
+import java.math.RoundingMode
+import java.util.Locale
+import kotlin.math.abs
+
+private const val FIXED_MIN: Double = 1e-6
+private const val FIXED_MAX: Double = 1e12
+const val DEFAULT_PRECISION: Int = 9
+
+fun snapZero(x: Double): Double = if (abs(x) < ZERO_SNAP) 0.0 else x
+
+fun formatReal(raw: Double, precision: Int = DEFAULT_PRECISION): String {
+    if (!raw.isFinite()) {
+        throw CalcException("non-finite result")
+    }
+    val x = snapZero(raw)
+    if (x == 0.0) {
+        return "0"
+    }
+    val mag = abs(x)
+    return if (mag >= FIXED_MIN && mag < FIXED_MAX) {
+        val bd = BigDecimal.valueOf(x).setScale(precision, RoundingMode.HALF_UP).stripTrailingZeros()
+        val s = bd.toPlainString()
+        if (s == "-0") "0" else s
+    } else {
+        val formatted = String.format(Locale.ROOT, "%.${precision}e", x)
+        val eIdx = formatted.indexOf('e')
+        var mantissa = formatted.substring(0, eIdx)
+        if ('.' in mantissa) {
+            mantissa = mantissa.trimEnd('0').trimEnd('.')
+        }
+        val expRaw = formatted.substring(eIdx + 1)
+        val expSign = if (expRaw.startsWith("-")) "-" else ""
+        val expDigits = expRaw.removePrefix("+").removePrefix("-").trimStart('0').ifEmpty { "0" }
+        val result = "${mantissa}e$expSign$expDigits"
+        if (result == "-0e0") "0" else result
+    }
+}
+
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
+/**
+ * Escapes a string according to RFC 8259 Section 7.
+ */
+fun escapeJson(value: String): String = buildString(value.length + 2) {
+    for (ch in value) {
+        when (ch) {
+            '"' -> append("\\\"")
+            '\\' -> append("\\\\")
+            '\b' -> append("\\b")
+            '\u000c' -> append("\\f")
+            '\n' -> append("\\n")
+            '\r' -> append("\\r")
+            '\t' -> append("\\t")
+            else -> if (ch.code < 0x20) {
+                append(String.format(Locale.ROOT, "\\u%04x", ch.code))
+            } else {
+                append(ch)
+            }
+        }
+    }
+}
+
+fun formatJson(expr: String, value: Complex, precision: Int = DEFAULT_PRECISION): String {
+    val realJson = formatReal(snapZero(value.re), precision)
+    val imagJson = formatReal(snapZero(value.im), precision)
+    val formatted = formatComplex(value, precision)
+    return """{"expr":"${escapeJson(expr)}","real":$realJson,"imag":$imagJson,"formatted":"${escapeJson(formatted)}"}"""
+}
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Lexer.kt</b> <code>(added, +4.1kB: -0 +105)</code></summary>

```diff
@@ -1,0 +1,105 @@
+package calcus
+
+import java.util.Locale
+
+class Lexer(private val input: String) {
+    private val bytes = input.toByteArray(Charsets.UTF_8)
+    private var pos = 0
+
+    fun tokenize(): List<Token> {
+        val tokens = mutableListOf<Token>()
+        while (pos < bytes.size) {
+            val b = bytes[pos]
+            when {
+                b == ' '.code.toByte() || b == '\t'.code.toByte() ||
+                    b == '\n'.code.toByte() || b == '\r'.code.toByte() -> pos++
+                b == '+'.code.toByte() -> emit(tokens, TokenKind.PLUS)
+                b == '-'.code.toByte() -> emit(tokens, TokenKind.MINUS)
+                b == '*'.code.toByte() -> emit(tokens, TokenKind.STAR)
+                b == '/'.code.toByte() -> emit(tokens, TokenKind.SLASH)
+                b == '%'.code.toByte() -> emit(tokens, TokenKind.PERCENT)
+                b == '^'.code.toByte() -> emit(tokens, TokenKind.CARET)
+                b == ','.code.toByte() -> emit(tokens, TokenKind.COMMA)
+                b == '('.code.toByte() -> emit(tokens, TokenKind.LPAREN)
+                b == ')'.code.toByte() -> emit(tokens, TokenKind.RPAREN)
+                b.isAsciiDigit() || b == '.'.code.toByte() -> tokens.add(readNumber())
+                b.isIdentStart() -> tokens.add(readIdent())
+                else -> throw CalcException("unexpected character '${describeByte(b)}'", pos + 1)
+            }
+        }
+        tokens.add(Token(TokenKind.EOF, col = bytes.size + 1))
+        return tokens
+    }
+
+    private fun emit(tokens: MutableList<Token>, kind: TokenKind) {
+        tokens.add(Token(kind, col = pos + 1))
+        pos++
+    }
+
+    private fun readNumber(): Token {
+        val start = pos
+        var sawDigit = false
+        while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
+            sawDigit = true
+            pos++
+        }
+        if (pos < bytes.size && bytes[pos] == '.'.code.toByte()) {
+            pos++
+            while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
+                sawDigit = true
+                pos++
+            }
+        }
+        if (!sawDigit) {
+            throw CalcException("invalid number literal", start + 1)
+        }
+        if (pos < bytes.size && (bytes[pos] == 'e'.code.toByte() || bytes[pos] == 'E'.code.toByte())) {
+            val expStart = pos
+            pos++
+            if (pos < bytes.size && (bytes[pos] == '+'.code.toByte() || bytes[pos] == '-'.code.toByte())) {
+                pos++
+            }
+            val digitsStart = pos
+            while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
+                pos++
+            }
+            if (pos == digitsStart) {
+                throw CalcException("invalid exponent in number literal", expStart + 1)
+            }
+        }
+        val raw = String(bytes, start, pos - start, Charsets.UTF_8)
+        val value = raw.toDoubleOrNull() ?: throw CalcException("invalid number literal", start + 1)
+        if (!value.isFinite()) {
+            throw CalcException("number literal out of range", start + 1)
+        }
+        if (pos < bytes.size && bytes[pos] == 'i'.code.toByte() &&
+            (pos + 1 >= bytes.size || !bytes[pos + 1].isIdentPart())
+        ) {
+            pos++
+            return Token(TokenKind.IMAG, value = value, col = start + 1)
+        }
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
+    }
+
+    private fun Byte.isAsciiDigit(): Boolean = this in '0'.code.toByte()..'9'.code.toByte()
+    private fun Byte.isIdentStart(): Boolean =
+        this in 'A'.code.toByte()..'Z'.code.toByte() ||
+            this in 'a'.code.toByte()..'z'.code.toByte() ||
+            this == '_'.code.toByte()
+
+    private fun Byte.isIdentPart(): Boolean = isIdentStart() || isAsciiDigit()
+
+    private fun describeByte(b: Byte): String = when (val v = b.toInt() and 0xFF) {
+        in 0x20..0x7E -> v.toChar().toString()
+        else -> String.format(Locale.ROOT, "0x%02x", v)
+    }
+}
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Parser.kt</b> <code>(added, +3.4kB: -0 +111)</code></summary>

```diff
@@ -1,0 +1,111 @@
+package calcus
+
+class Parser(private val tokens: List<Token>) {
+    private var idx = 0
+
+    fun parseExpression(): Expr {
+        val expr = parseExpr()
+        val tok = peek()
+        if (tok.kind != TokenKind.EOF) {
+            throw CalcException("unexpected trailing token", tok.col)
+        }
+        return expr
+    }
+
+    private fun parseExpr(): Expr {
+        var node = parseTerm()
+        while (peek().kind == TokenKind.PLUS || peek().kind == TokenKind.MINUS) {
+            val op = advance()
+            val rhs = parseTerm()
+            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
+        }
+        return node
+    }
+
+    private fun parseTerm(): Expr {
+        var node = parseUnary()
+        while (peek().kind in TERM_OPS) {
+            val op = advance()
+            val rhs = parseUnary()
+            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
+        }
+        return node
+    }
+
+    private fun parseUnary(): Expr = when (peek().kind) {
+        TokenKind.PLUS, TokenKind.MINUS -> {
+            val op = advance()
+            Expr.UnaryOp(op.kind, parseUnary(), op.col)
+        }
+        else -> parsePower()
+    }
+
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
+        val tok = peek()
+        return when (tok.kind) {
+            TokenKind.NUMBER -> {
+                advance()
+                Expr.Literal(Complex.real(tok.value), tok.col)
+            }
+            TokenKind.IMAG -> {
+                advance()
+                Expr.Literal(Complex.imag(tok.value), tok.col)
+            }
+            TokenKind.IDENT -> {
+                val ident = advance()
+                if (peek().kind == TokenKind.LPAREN) {
+                    parseCall(ident)
+                } else {
+                    Expr.ConstRef(ident.text, ident.col)
+                }
+            }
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
+            else -> throw CalcException("expected expression", tok.col)
+        }
+    }
+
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
+    }
+
+    private fun peek(): Token = tokens[idx]
+    private fun advance(): Token = tokens[idx++]
+
+    private companion object {
+        val TERM_OPS = setOf(TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT)
+    }
+}
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Token.kt</b> <code>(added, +304B: -0 +24)</code></summary>

```diff
@@ -1,0 +1,24 @@
+package calcus
+
+enum class TokenKind {
+    NUMBER,
+    IMAG,
+    IDENT,
+    PLUS,
+    MINUS,
+    STAR,
+    SLASH,
+    PERCENT,
+    CARET,
+    COMMA,
+    LPAREN,
+    RPAREN,
+    EOF,
+}
+
+data class Token(
+    val kind: TokenKind,
+    val value: Double = 0.0,
+    val text: String = "",
+    val col: Int,
+)
```

</details>
