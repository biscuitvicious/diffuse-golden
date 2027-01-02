@file:JvmName("Main")

package calcus

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt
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
 * Stage 3 AST representation.
 * /* Nested block comment verified by diffuse-syntax. */
 */
sealed interface Expr {
    val col: Int

    data class NumberLit(val value: Double, override val col: Int) : Expr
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
                Expr.NumberLit(tok.value, tok.col)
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

private fun requireFinite(v: Double, col: Int): Double {
    if (!v.isFinite()) throw CalcException("non-finite result", col)
    return v
}

private fun evalPower(l: Double, r: Double, col: Int): Double {
    if (l == 0.0 && r < 0.0) throw CalcException("zero raised to a negative power", col)
    if (l < 0.0 && r != floor(r)) throw CalcException("negative base with non-integer exponent", col)
    return l.pow(r)
}

private fun evalExpr(expr: Expr): Double = when (expr) {
    is Expr.NumberLit -> expr.value
    is Expr.ConstRef -> when (expr.name) {
        "pi" -> PI
        "e" -> E
        "tau" -> 2.0 * PI
        else -> throw CalcException("unknown identifier '${expr.name}'", expr.col)
    }
    is Expr.UnaryOp -> {
        val v = evalExpr(expr.operand)
        requireFinite(if (expr.op == TokenKind.MINUS) -v else v, expr.col)
    }
    is Expr.BinaryOp -> {
        val l = evalExpr(expr.left)
        val r = evalExpr(expr.right)
        val res = when (expr.op) {
            TokenKind.PLUS -> l + r
            TokenKind.MINUS -> l - r
            TokenKind.STAR -> l * r
            TokenKind.SLASH -> {
                if (r == 0.0) throw CalcException("division by zero", expr.col)
                l / r
            }
            TokenKind.PERCENT -> {
                if (r == 0.0) throw CalcException("modulo by zero", expr.col)
                l % r
            }
            TokenKind.CARET -> evalPower(l, r, expr.col)
            else -> error("unreachable")
        }
        requireFinite(res, expr.col)
    }
    is Expr.Call -> evalCall(expr)
}

private fun evalCall(call: Expr.Call): Double {
    val args = call.args.map(::evalExpr)
    val result = when (call.name) {
        "sqrt" -> {
            requireArity(call, 1)
            if (args[0] < 0.0) throw CalcException("sqrt domain error: negative input", call.col)
            sqrt(args[0])
        }
        "abs" -> {
            requireArity(call, 1)
            abs(args[0])
        }
        "floor" -> {
            requireArity(call, 1)
            floor(args[0])
        }
        "ceil" -> {
            requireArity(call, 1)
            ceil(args[0])
        }
        "round" -> {
            requireArity(call, 1)
            roundHalfAway(args[0])
        }
        "ln" -> {
            requireArity(call, 1)
            if (args[0] <= 0.0) throw CalcException("ln domain error: input must be > 0", call.col)
            ln(args[0])
        }
        "log10" -> {
            requireArity(call, 1)
            if (args[0] <= 0.0) throw CalcException("log10 domain error: input must be > 0", call.col)
            log10(args[0])
        }
        "exp" -> {
            requireArity(call, 1)
            exp(args[0])
        }
        "min" -> {
            requireArity(call, 2)
            min(args[0], args[1])
        }
        "max" -> {
            requireArity(call, 2)
            max(args[0], args[1])
        }
        "pow" -> {
            requireArity(call, 2)
            evalPower(args[0], args[1], call.col)
        }
        else -> throw CalcException("unknown function '${call.name}'", call.col)
    }
    return requireFinite(result, call.col)
}

/**
 * Evaluates a Stage 3 arithmetic expression string.
 *
 * @param expr Expression source text.
 * @return Finite double result.
 * @throws CalcException On lexical, syntax, arity, domain, or arithmetic error.
 */
fun evaluate(expr: String): Double = requireFinite(evalExpr(Parser(Lexer(expr).tokenize()).parseExpression()), 1)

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
