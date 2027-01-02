package calcus

import kotlin.math.E
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

enum class AngleMode {
    RAD,
    DEG,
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

private fun evalExpr(expr: Expr, mode: AngleMode): Complex = when (expr) {
    is Expr.Literal -> expr.value
    is Expr.ConstRef -> when (expr.name) {
        "pi" -> PI.toComplex()
        "e" -> E.toComplex()
        "tau" -> (2.0 * PI).toComplex()
        "i" -> Complex.I
        else -> throw CalcException("unknown identifier '${expr.name}'", expr.col)
    }
    is Expr.UnaryOp -> {
        val v = evalExpr(expr.operand, mode)
        (if (expr.op == TokenKind.MINUS) -v else +v).requireFinite(expr.col)
    }
    is Expr.BinaryOp -> {
        val l = evalExpr(expr.left, mode)
        val r = evalExpr(expr.right, mode)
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
    is Expr.Call -> evalCall(expr, mode)
}

private fun evalCall(call: Expr.Call, mode: AngleMode): Complex {
    val args = call.args.map { evalExpr(it, mode) }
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
        "sin" -> {
            requireArity(call, 1)
            args[0].toRadiansIf(mode).sinPrincipal()
        }
        "cos" -> {
            requireArity(call, 1)
            args[0].toRadiansIf(mode).cosPrincipal()
        }
        "tan" -> {
            requireArity(call, 1)
            args[0].toRadiansIf(mode).tanPrincipal(call.col)
        }
        "asin" -> {
            requireArity(call, 1)
            args[0].asinPrincipal(call.col).fromRadiansIf(mode)
        }
        "acos" -> {
            requireArity(call, 1)
            args[0].acosPrincipal(call.col).fromRadiansIf(mode)
        }
        "atan" -> {
            requireArity(call, 1)
            args[0].atanPrincipal(call.col).fromRadiansIf(mode)
        }
        "atan2" -> {
            requireArity(call, 2)
            val y = args[0].requireReal("atan2", call.col)
            val x = args[1].requireReal("atan2", call.col)
            Complex.real(atan2(if (y == 0.0) 0.0 else y, if (x == 0.0) 0.0 else x).fromRadiansIf(mode))
        }
        "sinh" -> {
            requireArity(call, 1)
            args[0].sinhPrincipal()
        }
        "cosh" -> {
            requireArity(call, 1)
            args[0].coshPrincipal()
        }
        "tanh" -> {
            requireArity(call, 1)
            args[0].tanhPrincipal(call.col)
        }
        else -> throw CalcException("unknown function '${call.name}'", call.col)
    }
    return result.requireFinite(call.col)
}

/**
 * Evaluates a Stage 5 complex expression string.
 *
 * @param expr Expression source text.
 * @param mode Angle mode for trigonometric functions.
 * @return Finite complex result.
 * @throws CalcException On lexical, syntax, arity, domain, or arithmetic error.
 */
fun evaluate(expr: String, mode: AngleMode = AngleMode.RAD): Complex =
    evalExpr(Parser(Lexer(expr).tokenize()).parseExpression(), mode).requireFinite(1)
