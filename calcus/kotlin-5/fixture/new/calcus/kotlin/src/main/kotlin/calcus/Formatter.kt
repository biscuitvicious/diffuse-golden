package calcus

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs

private const val FIXED_MIN: Double = 1e-6
private const val FIXED_MAX: Double = 1e12
const val DEFAULT_PRECISION: Int = 9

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

/**
 * Escapes a string according to RFC 8259 Section 7.
 */
fun escapeJson(value: String): String = buildString(value.length + 2) {
    for (ch in value) {
        when (ch) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\b' -> append("\\b")
            '\u000c' -> append("\\f")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (ch.code < 0x20) {
                append(String.format(Locale.ROOT, "\\u%04x", ch.code))
            } else {
                append(ch)
            }
        }
    }
}

fun formatJson(expr: String, value: Complex, precision: Int = DEFAULT_PRECISION): String {
    val realJson = formatReal(snapZero(value.re), precision)
    val imagJson = formatReal(snapZero(value.im), precision)
    val formatted = formatComplex(value, precision)
    return """{"expr":"${escapeJson(expr)}","real":$realJson,"imag":$imagJson,"formatted":"${escapeJson(formatted)}"}"""
}
