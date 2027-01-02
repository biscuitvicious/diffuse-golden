@file:JvmName("Main")

package calcus

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.system.exitProcess

private const val ZERO_SNAP: Double = 1e-12
private const val FIXED_MIN: Double = 1e-6
private const val FIXED_MAX: Double = 1e12
private const val DEFAULT_PRECISION: Int = 9
private val LN_10: Double = ln(10.0)

/**
 * Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
 */
class CalcException(message: String, val col: Int? = null) : RuntimeException(message) {
    /** Formats this error according to the calcus CLI diagnostic contract. */
    fun format(): String = col?.let { "error[col $it]: $message" } ?: "error: $message"
}

/**
 * Immutable complex number value with operator overloads and Smith division for numerical stability.
 */
data class Complex(val re: Double, val im: Double = 0.0) {
    val isFinite: Boolean get() = re.isFinite() && im.isFinite()
    val isReal: Boolean get() = abs(im) < ZERO_SNAP
    val isZero: Boolean get() = re == 0.0 && im == 0.0

    operator fun unaryPlus(): Complex = this
    operator fun unaryMinus(): Complex = Complex(-re, -im)
    operator fun plus(other: Complex): Complex = Complex(re + other.re, im + other.im)
    operator fun minus(other: Complex): Complex = Complex(re - other.re, im - other.im)
    operator fun times(other: Complex): Complex = Complex(
        re * other.re - im * other.im,
        re * other.im + im * other.re,
    )

    operator fun div(other: Complex): Complex {
        val c = other.re
        val d = other.im
        if (abs(c) >= abs(d)) {
            val r = d / c
            val denom = c + d * r
            return Complex((re + im * r) / denom, (im - re * r) / denom)
        }
        val r = c / d
        val denom = d + c * r
        return Complex((re * r + im) / denom, (im * r - re) / denom)
    }

    fun conj(): Complex = Complex(re, -im)
    fun absVal(): Double = hypot(re, im)
    fun arg(): Double = atan2(if (im == 0.0) 0.0 else im, if (re == 0.0) 0.0 else re)

    fun requireReal(name: String, col: Int): Double {
        if (abs(im) >= ZERO_SNAP) {
            throw CalcException("$name requires real input", col)
        }
        return re
    }

    fun requireFinite(col: Int): Complex {
        if (!isFinite) throw CalcException("non-finite result", col)
        return this
    }

    companion object {
        val ZERO = Complex(0.0, 0.0)
        val ONE = Complex(1.0, 0.0)
        val I = Complex(0.0, 1.0)

        fun real(value: Double): Complex = Complex(value, 0.0)
        fun imag(value: Double): Complex = Complex(0.0, value)
    }
}

private fun Double.toComplex(): Complex = Complex.real(this)

private fun Complex.sqrtPrincipal(): Complex {
    if (im == 0.0 && re >= 0.0) {
        return Complex.real(sqrt(re))
    }
    val mag = absVal()
    val u = sqrt(max(0.0, (mag + re) / 2.0))
    val vMag = sqrt(max(0.0, (mag - re) / 2.0))
    val v = if (im < 0.0) -vMag else vMag
    return Complex(u, v)
}

private fun Complex.expPrincipal(): Complex {
    val mag = exp(re)
    return Complex(mag * cos(im), mag * sin(im))
}

private fun Complex.lnPrincipal(col: Int): Complex {
    if (isZero) throw CalcException("ln domain error: zero input", col)
    return Complex(ln(absVal()), arg())
}

private fun Complex.log10Principal(col: Int): Complex {
    if (isZero) throw CalcException("log10 domain error: zero input", col)
    return lnPrincipal(col) / Complex.real(LN_10)
}

private fun Complex.powPrincipal(exponent: Complex, col: Int): Complex {
    if (isZero) {
        if (exponent.isZero) return Complex.ONE
        if (exponent.isReal && exponent.re > 0.0) return Complex.ZERO
        throw CalcException("zero raised to a non-positive or complex power", col)
    }
    if (isReal && exponent.isReal) {
        val b = re
        val e = exponent.re
        if (b > 0.0 || e == floor(e)) {
            return b.pow(e).toComplex()
        }
    }
    return (exponent * lnPrincipal(col)).expPrincipal()
}

enum class TokenKind {
    NUMBER,
    IMAG,
    IDENT,
    PLUS,
    MINUS,
    STAR,
    SLASH,
    PERCENT,
    CARET,
    COMMA,
    LPAREN,
    RPAREN,
    EOF,
}

data class Token(
    val kind: TokenKind,
    val value: Double = 0.0,
    val text: String = "",
    val col: Int,
)

/*
 * Stage 4 AST representation.
 * /* Nested block comment verified by diffuse-syntax. */
 */
sealed interface Expr {
    val col: Int

    data class Literal(val value: Complex, override val col: Int) : Expr
    data class ConstRef(val name: String, override val col: Int) : Expr
    data class UnaryOp(val op: TokenKind, val operand: Expr, override val col: Int) : Expr
    data class BinaryOp(val op: TokenKind, val left: Expr, val right: Expr, override val col: Int) : Expr
    data class Call(val name: String, val args: List<Expr>, override val col: Int) : Expr
}

private class Lexer(private val input: String) {
    private val bytes = input.toByteArray(Charsets.UTF_8)
    private var pos = 0

    fun tokenize(): List<Token> {
        val tokens = mutableListOf<Token>()
        while (pos < bytes.size) {
            val b = bytes[pos]
            when {
                b == ' '.code.toByte() || b == '\t'.code.toByte() ||
                    b == '\n'.code.toByte() || b == '\r'.code.toByte() -> pos++
                b == '+'.code.toByte() -> emit(tokens, TokenKind.PLUS)
                b == '-'.code.toByte() -> emit(tokens, TokenKind.MINUS)
                b == '*'.code.toByte() -> emit(tokens, TokenKind.STAR)
                b == '/'.code.toByte() -> emit(tokens, TokenKind.SLASH)
                b == '%'.code.toByte() -> emit(tokens, TokenKind.PERCENT)
                b == '^'.code.toByte() -> emit(tokens, TokenKind.CARET)
                b == ','.code.toByte() -> emit(tokens, TokenKind.COMMA)
                b == '('.code.toByte() -> emit(tokens, TokenKind.LPAREN)
                b == ')'.code.toByte() -> emit(tokens, TokenKind.RPAREN)
                b.isAsciiDigit() || b == '.'.code.toByte() -> tokens.add(readNumber())
                b.isIdentStart() -> tokens.add(readIdent())
                else -> throw CalcException("unexpected character '${describeByte(b)}'", pos + 1)
            }
        }
        tokens.add(Token(TokenKind.EOF, col = bytes.size + 1))
        return tokens
    }

    private fun emit(tokens: MutableList<Token>, kind: TokenKind) {
        tokens.add(Token(kind, col = pos + 1))
        pos++
    }

    private fun readNumber(): Token {
        val start = pos
        var sawDigit = false
        while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
            sawDigit = true
            pos++
        }
        if (pos < bytes.size && bytes[pos] == '.'.code.toByte()) {
            pos++
            while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
                sawDigit = true
                pos++
            }
        }
        if (!sawDigit) {
            throw CalcException("invalid number literal", start + 1)
        }
        if (pos < bytes.size && (bytes[pos] == 'e'.code.toByte() || bytes[pos] == 'E'.code.toByte())) {
            val expStart = pos
            pos++
            if (pos < bytes.size && (bytes[pos] == '+'.code.toByte() || bytes[pos] == '-'.code.toByte())) {
                pos++
            }
            val digitsStart = pos
            while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
                pos++
            }
            if (pos == digitsStart) {
                throw CalcException("invalid exponent in number literal", expStart + 1)
            }
        }
        val raw = String(bytes, start, pos - start, Charsets.UTF_8)
        val value = raw.toDoubleOrNull() ?: throw CalcException("invalid number literal", start + 1)
        if (!value.isFinite()) {
            throw CalcException("number literal out of range", start + 1)
        }
        if (pos < bytes.size && bytes[pos] == 'i'.code.toByte() &&
            (pos + 1 >= bytes.size || !bytes[pos + 1].isIdentPart())
        ) {
            pos++
            return Token(TokenKind.IMAG, value = value, col = start + 1)
        }
        return Token(TokenKind.NUMBER, value = value, col = start + 1)
    }

    private fun readIdent(): Token {
        val start = pos
        while (pos < bytes.size && bytes[pos].isIdentPart()) {
            pos++
        }
        val name = String(bytes, start, pos - start, Charsets.UTF_8)
        return Token(TokenKind.IDENT, text = name, col = start + 1)
    }

    private fun Byte.isAsciiDigit(): Boolean = this in '0'.code.toByte()..'9'.code.toByte()
    private fun Byte.isIdentStart(): Boolean =
        this in 'A'.code.toByte()..'Z'.code.toByte() ||
            this in 'a'.code.toByte()..'z'.code.toByte() ||
            this == '_'.code.toByte()

    private fun Byte.isIdentPart(): Boolean = isIdentStart() || isAsciiDigit()

    private fun describeByte(b: Byte): String = when (val v = b.toInt() and 0xFF) {
        in 0x20..0x7E -> v.toChar().toString()
        else -> String.format(Locale.ROOT, "0x%02x", v)
    }
}

private class Parser(private val tokens: List<Token>) {
    private var idx = 0

    fun parseExpression(): Expr {
        val expr = parseExpr()
        val tok = peek()
        if (tok.kind != TokenKind.EOF) {
            throw CalcException("unexpected trailing token", tok.col)
        }
        return expr
    }

    private fun parseExpr(): Expr {
        var node = parseTerm()
        while (peek().kind == TokenKind.PLUS || peek().kind == TokenKind.MINUS) {
            val op = advance()
            val rhs = parseTerm()
            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
        }
        return node
    }

    private fun parseTerm(): Expr {
        var node = parseUnary()
        while (peek().kind in TERM_OPS) {
            val op = advance()
            val rhs = parseUnary()
            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
        }
        return node
    }

    private fun parseUnary(): Expr = when (peek().kind) {
        TokenKind.PLUS, TokenKind.MINUS -> {
            val op = advance()
            Expr.UnaryOp(op.kind, parseUnary(), op.col)
        }
        else -> parsePower()
    }

    private fun parsePower(): Expr {
        val base = parsePrimary()
        if (peek().kind == TokenKind.CARET) {
            val op = advance()
            val exponent = parseUnary()
            return Expr.BinaryOp(TokenKind.CARET, base, exponent, op.col)
        }
        return base
    }

    private fun parsePrimary(): Expr {
        val tok = peek()
        return when (tok.kind) {
            TokenKind.NUMBER -> {
                advance()
                Expr.Literal(Complex.real(tok.value), tok.col)
            }
            TokenKind.IMAG -> {
                advance()
                Expr.Literal(Complex.imag(tok.value), tok.col)
            }
            TokenKind.IDENT -> {
                val ident = advance()
                if (peek().kind == TokenKind.LPAREN) {
                    parseCall(ident)
                } else {
                    Expr.ConstRef(ident.text, ident.col)
                }
            }
            TokenKind.LPAREN -> {
                val open = advance()
                val inner = parseExpr()
                val close = peek()
                if (close.kind != TokenKind.RPAREN) {
                    throw CalcException("unclosed '(' opened at column ${open.col}", close.col)
                }
                advance()
                inner
            }
            TokenKind.RPAREN -> throw CalcException("unexpected ')'", tok.col)
            else -> throw CalcException("expected expression", tok.col)
        }
    }

    private fun parseCall(ident: Token): Expr {
        val open = advance()
        val args = mutableListOf<Expr>()
        if (peek().kind != TokenKind.RPAREN) {
            args.add(parseExpr())
            while (peek().kind == TokenKind.COMMA) {
                advance()
                args.add(parseExpr())
            }
        }
        val close = peek()
        if (close.kind != TokenKind.RPAREN) {
            throw CalcException("unclosed '(' opened at column ${open.col}", close.col)
        }
        advance()
        return Expr.Call(ident.text, args, ident.col)
    }

    private fun peek(): Token = tokens[idx]
    private fun advance(): Token = tokens[idx++]

    private companion object {
        val TERM_OPS = setOf(TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT)
    }
}

private fun roundHalfAway(x: Double): Double = if (x >= 0.0) floor(x + 0.5) else -floor(-x + 0.5)

private fun requireArity(call: Expr.Call, expected: Int) {
    if (call.args.size != expected) {
        throw CalcException("${call.name}() expects $expected argument(s), got ${call.args.size}", call.col)
    }
}

private val REAL_UNARY_OPS: Map<String, (Double) -> Double> = mapOf(
    "floor" to ::floor,
    "ceil" to ::ceil,
    "round" to ::roundHalfAway,
)

private val REAL_BINARY_OPS: Map<String, (Double, Double) -> Double> = mapOf(
    "min" to ::min,
    "max" to ::max,
)

private fun evalExpr(expr: Expr): Complex = when (expr) {
    is Expr.Literal -> expr.value
    is Expr.ConstRef -> when (expr.name) {
        "pi" -> PI.toComplex()
        "e" -> E.toComplex()
        "tau" -> (2.0 * PI).toComplex()
        "i" -> Complex.I
        else -> throw CalcException("unknown identifier '${expr.name}'", expr.col)
    }
    is Expr.UnaryOp -> {
        val v = evalExpr(expr.operand)
        (if (expr.op == TokenKind.MINUS) -v else +v).requireFinite(expr.col)
    }
    is Expr.BinaryOp -> {
        val l = evalExpr(expr.left)
        val r = evalExpr(expr.right)
        val res = when (expr.op) {
            TokenKind.PLUS -> l + r
            TokenKind.MINUS -> l - r
            TokenKind.STAR -> l * r
            TokenKind.SLASH -> {
                if (r.isZero) throw CalcException("division by zero", expr.col)
                l / r
            }
            TokenKind.PERCENT -> {
                val lv = l.requireReal("%", expr.col)
                val rv = r.requireReal("%", expr.col)
                if (rv == 0.0) throw CalcException("modulo by zero", expr.col)
                Complex.real(lv % rv)
            }
            TokenKind.CARET -> l.powPrincipal(r, expr.col)
            else -> error("unreachable")
        }
        res.requireFinite(expr.col)
    }
    is Expr.Call -> evalCall(expr)
}

private fun evalCall(call: Expr.Call): Complex {
    val args = call.args.map(::evalExpr)
    REAL_UNARY_OPS[call.name]?.let { fn ->
        requireArity(call, 1)
        return fn(args[0].requireReal(call.name, call.col)).toComplex().requireFinite(call.col)
    }
    REAL_BINARY_OPS[call.name]?.let { fn ->
        requireArity(call, 2)
        val a = args[0].requireReal(call.name, call.col)
        val b = args[1].requireReal(call.name, call.col)
        return fn(a, b).toComplex().requireFinite(call.col)
    }
    val result = when (call.name) {
        "sqrt" -> {
            requireArity(call, 1)
            args[0].sqrtPrincipal()
        }
        "abs" -> {
            requireArity(call, 1)
            Complex.real(args[0].absVal())
        }
        "arg" -> {
            requireArity(call, 1)
            Complex.real(args[0].arg())
        }
        "re" -> {
            requireArity(call, 1)
            Complex.real(args[0].re)
        }
        "im" -> {
            requireArity(call, 1)
            Complex.real(args[0].im)
        }
        "conj" -> {
            requireArity(call, 1)
            args[0].conj()
        }
        "ln" -> {
            requireArity(call, 1)
            args[0].lnPrincipal(call.col)
        }
        "log10" -> {
            requireArity(call, 1)
            args[0].log10Principal(call.col)
        }
        "exp" -> {
            requireArity(call, 1)
            args[0].expPrincipal()
        }
        "pow" -> {
            requireArity(call, 2)
            args[0].powPrincipal(args[1], call.col)
        }
        else -> throw CalcException("unknown function '${call.name}'", call.col)
    }
    return result.requireFinite(call.col)
}

/**
 * Evaluates a Stage 4 complex expression string.
 *
 * @param expr Expression source text.
 * @return Finite complex result.
 * @throws CalcException On lexical, syntax, arity, domain, or arithmetic error.
 */
fun evaluate(expr: String): Complex = evalExpr(Parser(Lexer(expr).tokenize()).parseExpression()).requireFinite(1)

fun snapZero(x: Double): Double = if (abs(x) < ZERO_SNAP) 0.0 else x

fun formatReal(raw: Double, precision: Int = DEFAULT_PRECISION): String {
    if (!raw.isFinite()) {
        throw CalcException("non-finite result")
    }
    val x = snapZero(raw)
    if (x == 0.0) {
        return "0"
    }
    val mag = abs(x)
    return if (mag >= FIXED_MIN && mag < FIXED_MAX) {
        val bd = BigDecimal.valueOf(x).setScale(precision, RoundingMode.HALF_UP).stripTrailingZeros()
        val s = bd.toPlainString()
        if (s == "-0") "0" else s
    } else {
        val formatted = String.format(Locale.ROOT, "%.${precision}e", x)
        val eIdx = formatted.indexOf('e')
        var mantissa = formatted.substring(0, eIdx)
        if ('.' in mantissa) {
            mantissa = mantissa.trimEnd('0').trimEnd('.')
        }
        val expRaw = formatted.substring(eIdx + 1)
        val expSign = if (expRaw.startsWith("-")) "-" else ""
        val expDigits = expRaw.removePrefix("+").removePrefix("-").trimStart('0').ifEmpty { "0" }
        val result = "${mantissa}e$expSign$expDigits"
        if (result == "-0e0") "0" else result
    }
}

fun formatComplex(raw: Complex, precision: Int = DEFAULT_PRECISION): String {
    if (!raw.isFinite) {
        throw CalcException("non-finite result")
    }
    val re = snapZero(raw.re)
    val im = snapZero(raw.im)
    if (im == 0.0) {
        return formatReal(re, precision)
    }
    val imagMag = formatReal(abs(im), precision)
    val imagPart = if (imagMag == "1") "i" else "${imagMag}i"
    if (re == 0.0) {
        return if (im < 0.0) "-$imagPart" else imagPart
    }
    val realPart = formatReal(re, precision)
    return if (im < 0.0) "$realPart - $imagPart" else "$realPart + $imagPart"
}

fun main(args: Array<String>) {
    val exprArgs = if (args.firstOrNull() == "--") args.drop(1) else args.toList()
    if (exprArgs.isEmpty()) {
        System.err.println("usage: calcus [--] <EXPR>...")
        exitProcess(2)
    }
    val expr = exprArgs.joinToString(" ")
    try {
        println(formatComplex(evaluate(expr)))
    } catch (e: CalcException) {
        System.err.println(e.format())
        exitProcess(1)
    }
}
