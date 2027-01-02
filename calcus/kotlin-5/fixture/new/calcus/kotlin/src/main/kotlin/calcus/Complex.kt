package calcus

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt

const val ZERO_SNAP: Double = 1e-12
private val LN_10: Double = ln(10.0)
private const val DEG_TO_RAD: Double = PI / 180.0
private const val RAD_TO_DEG: Double = 180.0 / PI

/**
 * Immutable complex number value with operator overloads and Smith division for numerical stability.
 */
data class Complex(
    @get:JvmName("realPart") val re: Double,
    @get:JvmName("imagPart") val im: Double = 0.0,
) {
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

        @JvmStatic
        fun real(value: Double): Complex = Complex(value, 0.0)

        @JvmStatic
        fun imag(value: Double): Complex = Complex(0.0, value)
    }
}

fun Double.toComplex(): Complex = Complex.real(this)

fun Complex.sqrtPrincipal(): Complex {
    if (im == 0.0 && re >= 0.0) {
        return Complex.real(sqrt(re))
    }
    val mag = absVal()
    val u = sqrt(max(0.0, (mag + re) / 2.0))
    val vMag = sqrt(max(0.0, (mag - re) / 2.0))
    val v = if (im < 0.0) -vMag else vMag
    return Complex(u, v)
}

fun Complex.expPrincipal(): Complex {
    val mag = exp(re)
    return Complex(mag * cos(im), mag * sin(im))
}

fun Complex.lnPrincipal(col: Int): Complex {
    if (isZero) throw CalcException("ln domain error: zero input", col)
    return Complex(ln(absVal()), arg())
}

fun Complex.log10Principal(col: Int): Complex {
    if (isZero) throw CalcException("log10 domain error: zero input", col)
    return lnPrincipal(col) / Complex.real(LN_10)
}

fun Complex.powPrincipal(exponent: Complex, col: Int): Complex {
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

fun Complex.sinPrincipal(): Complex = Complex(sin(re) * cosh(im), cos(re) * sinh(im))

fun Complex.cosPrincipal(): Complex = Complex(cos(re) * cosh(im), -sin(re) * sinh(im))

fun Complex.tanPrincipal(col: Int): Complex {
    val denom = cosPrincipal()
    if (abs(denom.re) < ZERO_SNAP && abs(denom.im) < ZERO_SNAP) {
        throw CalcException("tan domain error: pole", col)
    }
    return sinPrincipal() / denom
}

fun Complex.sinhPrincipal(): Complex = Complex(sinh(re) * cos(im), cosh(re) * sin(im))

fun Complex.coshPrincipal(): Complex = Complex(cosh(re) * cos(im), sinh(re) * sin(im))

fun Complex.tanhPrincipal(col: Int): Complex {
    val denom = coshPrincipal()
    if (abs(denom.re) < ZERO_SNAP && abs(denom.im) < ZERO_SNAP) {
        throw CalcException("tanh domain error: pole", col)
    }
    return sinhPrincipal() / denom
}

fun Complex.asinPrincipal(col: Int): Complex {
    val inside = (Complex.ONE - this * this).sqrtPrincipal()
    return -Complex.I * (Complex.I * this + inside).lnPrincipal(col)
}

fun Complex.acosPrincipal(col: Int): Complex = Complex.real(PI / 2.0) - asinPrincipal(col)

fun Complex.atanPrincipal(col: Int): Complex {
    val denom = Complex.I - this
    if (denom.isZero || (Complex.I + this).isZero) {
        throw CalcException("atan domain error: singularity at +-i", col)
    }
    return (Complex.I / Complex.real(2.0)) * ((Complex.I + this) / denom).lnPrincipal(col)
}

fun Complex.toRadiansIf(mode: AngleMode): Complex =
    if (mode == AngleMode.DEG) this * Complex.real(DEG_TO_RAD) else this

fun Complex.fromRadiansIf(mode: AngleMode): Complex =
    if (mode == AngleMode.DEG) this * Complex.real(RAD_TO_DEG) else this

fun Double.fromRadiansIf(mode: AngleMode): Double =
    if (mode == AngleMode.DEG) this * RAD_TO_DEG else this
