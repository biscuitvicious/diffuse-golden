@file:JvmName("CalcusTest")

package calcus

import kotlin.math.abs

private var passed = 0

private fun assertEq(expected: String, actual: String, label: String) {
    if (expected != actual) {
        throw AssertionError("$label: expected <$expected>, got <$actual>")
    }
    passed++
}

private fun assertClose(expected: Double, actual: Double, label: String) {
    if (abs(expected - actual) > 1e-9) {
        throw AssertionError("$label: expected $expected, got $actual")
    }
    passed++
}

private fun assertComplexClose(expected: Complex, actual: Complex, label: String) {
    if (abs(expected.re - actual.re) > 1e-9 || abs(expected.im - actual.im) > 1e-9) {
        throw AssertionError("$label: expected $expected, got $actual")
    }
    passed++
}

private fun assertFails(expr: String, expectedSubstr: String, label: String) {
    try {
        val v = evaluate(expr)
        throw AssertionError("$label: expected failure for '$expr', got $v")
    } catch (e: CalcException) {
        val msg = e.format()
        if (!msg.contains(expectedSubstr)) {
            throw AssertionError("$label: expected '$expectedSubstr' in '$msg'")
        }
        passed++
    }
}

private fun assertCliFails(args: Array<String>, expectedSubstr: String, label: String) {
    try {
        val cmd = Cli.parse(args)
        throw AssertionError("$label: expected CLI error, got $cmd")
    } catch (e: CliException) {
        val msg = e.message.orEmpty()
        if (!msg.contains(expectedSubstr)) {
            throw AssertionError("$label: expected '$expectedSubstr' in '$msg'")
        }
        passed++
    }
}

fun main() {
    val mask = 0x0F_00 and 0b0000_1111_0000_0000
    assertEq("3840", mask.toString(), "numeric literals")
    assertClose(3.0, evaluate("1 + 2").re, "basic add")
    assertClose(1.5, evaluate("3.5 - 2.0").re, "decimal sub")
    assertClose(3.0, evaluate("--3").re, "double unary minus")
    assertClose(5.0, evaluate("+2 + +3").re, "unary plus")
    assertClose(1.0, evaluate(".5 + .5").re, "leading dot")
    assertClose(150.0, evaluate("1e2 + 5E1").re, "scientific add")
    assertClose(14.0, evaluate("2 + 3 * 4").re, "precedence")
    assertClose(20.0, evaluate("(2 + 3) * 4").re, "parens")
    assertClose(2.5, evaluate("5 / 2").re, "div")
    assertClose(-1.0, evaluate("-7 % 3").re, "neg mod")
    assertClose(1.5, evaluate("7.5 % 3").re, "float mod")
    assertClose(512.0, evaluate("2^3^2").re, "right-assoc power")
    assertClose(-4.0, evaluate("-2^2").re, "unary lower than power")
    assertClose(4.0, evaluate("(-2)^2").re, "grouped neg power")
    assertClose(Math.PI, evaluate("pi").re, "pi")
    assertClose(Math.E, evaluate("e").re, "e")
    assertClose(2.0 * Math.PI, evaluate("tau").re, "tau")
    assertClose(3.0, evaluate("sqrt(9)").re, "sqrt")
    assertClose(5.0, evaluate("abs(-5)").re, "abs")
    assertClose(2.0, evaluate("floor(2.9)").re, "floor")
    assertClose(3.0, evaluate("ceil(2.1)").re, "ceil")
    assertClose(-2.0, evaluate("round(-1.5)").re, "round half away")
    assertClose(0.0, evaluate("ln(1)").re, "ln")
    assertClose(2.0, evaluate("log10(100)").re, "log10")
    assertClose(1.0, evaluate("exp(0)").re, "exp")
    assertClose(2.0, evaluate("min(5, 2)").re, "min")
    assertClose(5.0, evaluate("max(5, 2)").re, "max")
    assertClose(16.0, evaluate("pow(2, 4)").re, "pow")

    // Complex arithmetic and principal branch cuts.
    assertComplexClose(Complex(-1.0, 0.0), evaluate("i * i"), "i squared")
    assertComplexClose(Complex(11.0, 2.0), evaluate("(1 + 2i) * (3 - 4i)"), "complex mul")
    assertComplexClose(Complex(0.0, 1.0), evaluate("sqrt(-1)"), "sqrt neg")
    assertComplexClose(Complex(0.0, -1.0), evaluate("i ^ 3"), "i cubed")
    assertComplexClose(Complex.ZERO, evaluate("e ^ (i * pi) + 1"), "euler identity")
    assertComplexClose(Complex(3.0, -4.0), evaluate("conj(3 + 4i)"), "conj")
    assertClose(3.0, evaluate("re(3 + 4i)").re, "re")
    assertClose(4.0, evaluate("im(3 + 4i)").re, "im")
    assertClose(5.0, evaluate("abs(3 + 4i)").re, "abs complex")
    assertClose(Math.PI, evaluate("arg(-1)").re, "arg -1")
    assertComplexClose(Complex(0.0, Math.PI), evaluate("ln(-1)"), "ln -1")
    assertComplexClose(Complex(0.0, Math.PI / Math.log(10.0)), evaluate("log10(-1)"), "log10 -1")
    assertComplexClose(Complex(0.0, 2.0), evaluate("4i / 2"), "smith div real-dominant")
    assertComplexClose(Complex(2.0, 0.0), evaluate("4i / 2i"), "smith div imag-dominant")
    assertComplexClose(Complex.ONE, evaluate("0 ^ 0"), "zero pow zero")
    assertComplexClose(Complex.ZERO, evaluate("0 ^ 2"), "zero pow positive")

    // Trigonometry and hyperbolic functions.
    assertClose(0.0, evaluate("sin(pi)").re, "sin pi")
    assertClose(-1.0, evaluate("cos(pi)").re, "cos pi")
    assertClose(1.0, evaluate("tan(pi / 4)").re, "tan pi/4")
    assertClose(0.5, evaluate("sin(30)", AngleMode.DEG).re, "sin 30 deg")
    assertClose(30.0, evaluate("asin(0.5)", AngleMode.DEG).re, "asin 0.5 deg")
    assertClose(60.0, evaluate("acos(0.5)", AngleMode.DEG).re, "acos 0.5 deg")
    assertClose(45.0, evaluate("atan(1)", AngleMode.DEG).re, "atan 1 deg")
    assertClose(45.0, evaluate("atan2(1, 1)", AngleMode.DEG).re, "atan2 deg")
    assertClose(1.0, evaluate("cosh(1)^2 - sinh(1)^2").re, "hyperbolic identity")
    assertClose(Math.tanh(1.0), evaluate("tanh(1)").re, "tanh 1")

    val builder: (Double) -> Complex = Complex::real
    assertComplexClose(Complex(2.0, 0.0), builder(2.0), "callable reference")

    // Formatting and RFC 8259 JSON escaping.
    assertEq("0", formatComplex(Complex(-0.0, -0.0)), "negative zero")
    assertEq("i", formatComplex(Complex.I), "unit imag")
    assertEq("-i", formatComplex(-Complex.I), "neg unit imag")
    assertEq("1 - i", formatComplex(Complex(1.0, -1.0)), "one minus i")
    assertEq("3 + 4i", formatComplex(Complex(3.0, 4.0)), "three plus 4i")
    assertEq("1e12", formatReal(1e12), "sci positive exp")
    assertEq("2.5e-7", formatReal(2.5e-7), "sci negative exp")
    assertEq("1.2346", formatReal(1.23456, 4), "fixed precision")
    assertEq("-0.000001", formatReal(-1e-6, 6), "fixed min boundary")
    assertEq(
        """{"expr":"3 + 4i","real":3,"imag":4,"formatted":"3 + 4i"}""",
        formatJson("3 + 4i", Complex(3.0, 4.0)),
        "json complex",
    )
    assertEq("""a\"b\\c\nd\u0007""", escapeJson("a\"b\\c\nd\u0007"), "json escape")

    // CLI parsing.
    assertEq("Help", Cli.parse(arrayOf("--help")).let { it::class.simpleName.orEmpty() }, "cli help")
    assertEq("Version", Cli.parse(arrayOf("-V")).let { it::class.simpleName.orEmpty() }, "cli version")
    val evalCmd = Cli.parse(arrayOf("--deg", "--precision=4", "--json", "--", "-2 + 1")) as CliCommand.Eval
    assertEq("-2 + 1", evalCmd.expr, "cli expr")
    assertEq("DEG", evalCmd.angleMode.name, "cli deg")
    assertEq("4", evalCmd.precision.toString(), "cli precision")
    assertEq("true", evalCmd.json.toString(), "cli json")
    assertCliFails(arrayOf("--precision", "16", "1"), "out of range", "cli precision range")
    assertCliFails(arrayOf("--bogus", "1"), "unknown flag", "cli unknown flag")
    assertCliFails(emptyArray(), "missing expression", "cli missing expr")

    // Error cases.
    assertFails("ln(0)", "zero input", "ln zero")
    assertFails("log10(0)", "zero input", "log10 zero")
    assertFails("0^-1", "non-positive or complex power", "zero neg pow")
    assertFails("tan(pi / 2)", "pole", "tan pole")
    assertFails("atan(i)", "singularity", "atan i")
    assertFails("atan2(i, 1)", "real input", "atan2 complex")
    assertFails("(1 + i) % 2", "real input", "complex mod")
    assertFails("floor(i)", "real input", "complex floor")
    assertFails("min(i, 1)", "real input", "complex min")
    assertFails("min(1)", "expects 2 argument", "min arity")
    assertFails("foo", "unknown identifier", "unknown ident")
    assertFails("foo(1)", "unknown function", "unknown fn")
    assertFails("1 / 0", "division by zero", "div zero")
    assertFails("1 % 0", "modulo by zero", "mod zero")
    assertFails("(1 + 2", "unclosed", "unclosed paren")
    assertFails("min(1, 2", "unclosed", "unclosed call")
    assertFails(")", "unexpected ')'", "leading extra paren")
    assertFails("1 + 2)", "unexpected trailing token", "trailing extra paren")
    println("calcus kotlin unit tests: $passed passed")
}
