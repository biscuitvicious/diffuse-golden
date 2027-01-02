@file:JvmName("Main")

package calcus

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs
import kotlin.system.exitProcess

private const val ZERO_SNAP: Double = 1e-12
private const val FIXED_MIN: Double = 1e-6
private const val FIXED_MAX: Double = 1e12
private const val DEFAULT_PRECISION: Int = 9

/**
 * Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
 */
class CalcException(message: String, val col: Int? = null) : RuntimeException(message) {
    /** Formats this error according to the calcus CLI diagnostic contract. */
    fun format(): String = col?.let { "error[col $it]: $message" } ?: "error: $message"
}

enum class TokenKind {
    NUMBER,
    PLUS,
    MINUS,
    STAR,
    SLASH,
    PERCENT,
    LPAREN,
    RPAREN,
    EOF,
}

data class Token(val kind: TokenKind, val value: Double = 0.0, val col: Int)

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
                b == '('.code.toByte() -> emit(tokens, TokenKind.LPAREN)
                b == ')'.code.toByte() -> emit(tokens, TokenKind.RPAREN)
                b.isAsciiDigit() || b == '.'.code.toByte() -> tokens.add(readNumber())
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
        return Token(TokenKind.NUMBER, value, start + 1)
    }

    private fun Byte.isAsciiDigit(): Boolean = this in '0'.code.toByte()..'9'.code.toByte()

    private fun describeByte(b: Byte): String = when (val v = b.toInt() and 0xFF) {
        in 0x20..0x7E -> v.toChar().toString()
        else -> String.format(Locale.ROOT, "0x%02x", v)
    }
}

private class Parser(private val tokens: List<Token>) {
    private var idx = 0

    fun parseExpression(): Double {
        val value = parseExpr()
        val tok = peek()
        if (tok.kind != TokenKind.EOF) {
            throw CalcException("unexpected trailing token", tok.col)
        }
        return value
    }

    private fun parseExpr(): Double {
        var acc = parseTerm()
        while (peek().kind == TokenKind.PLUS || peek().kind == TokenKind.MINUS) {
            val op = advance()
            val rhs = parseTerm()
            acc = if (op.kind == TokenKind.PLUS) acc + rhs else acc - rhs
            requireFinite(acc, op.col)
        }
        return acc
    }

    private fun parseTerm(): Double {
        var acc = parseUnary()
        while (peek().kind in TERM_OPS) {
            val op = advance()
            val rhs = parseUnary()
            acc = when (op.kind) {
                TokenKind.STAR -> acc * rhs
                TokenKind.SLASH -> {
                    if (rhs == 0.0) throw CalcException("division by zero", op.col)
                    acc / rhs
                }
                TokenKind.PERCENT -> {
                    if (rhs == 0.0) throw CalcException("modulo by zero", op.col)
                    acc % rhs
                }
                else -> error("unreachable")
            }
            requireFinite(acc, op.col)
        }
        return acc
    }

    private fun parseUnary(): Double = when (peek().kind) {
        TokenKind.PLUS -> {
            advance()
            parseUnary()
        }
        TokenKind.MINUS -> {
            val op = advance()
            val v = -parseUnary()
            requireFinite(v, op.col)
            v
        }
        else -> parsePrimary()
    }

    private fun parsePrimary(): Double {
        val tok = peek()
        return when (tok.kind) {
            TokenKind.NUMBER -> advance().value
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
            TokenKind.EOF -> throw CalcException("expected expression", tok.col)
            else -> throw CalcException("expected expression", tok.col)
        }
    }

    private fun requireFinite(v: Double, col: Int) {
        if (!v.isFinite()) throw CalcException("non-finite result", col)
    }

    private fun peek(): Token = tokens[idx]
    private fun advance(): Token = tokens[idx++]

    private companion object {
        val TERM_OPS = setOf(TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT)
    }
}

/**
 * Evaluates a Stage 2 arithmetic expression string.
 *
 * @param expr Expression source text.
 * @return Finite double result.
 * @throws CalcException On lexical, syntax, or arithmetic error.
 */
fun evaluate(expr: String): Double {
    val result = Parser(Lexer(expr).tokenize()).parseExpression()
    if (!result.isFinite()) {
        throw CalcException("non-finite result")
    }
    return result
}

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

fun main(args: Array<String>) {
    val exprArgs = if (args.firstOrNull() == "--") args.drop(1) else args.toList()
    if (exprArgs.isEmpty()) {
        System.err.println("usage: calcus [--] <EXPR>...")
        exitProcess(2)
    }
    val expr = exprArgs.joinToString(" ")
    try {
        println(formatReal(evaluate(expr)))
    } catch (e: CalcException) {
        System.err.println(e.format())
        exitProcess(1)
    }
}
