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

fun main() {
    val mask = 0x0F_00 and 0b0000_1111_0000_0000
    assertEq("3840", mask.toString(), "numeric literals")
    assertClose(3.0, evaluate("1 + 2"), "basic add")
    assertClose(1.5, evaluate("3.5 - 2.0"), "decimal sub")
    assertClose(3.0, evaluate("--3"), "double unary minus")
    assertClose(5.0, evaluate("+2 + +3"), "unary plus")
    assertClose(1.0, evaluate(".5 + .5"), "leading dot")
    assertClose(150.0, evaluate("1e2 + 5E1"), "scientific add")
    assertClose(14.0, evaluate("2 + 3 * 4"), "precedence")
    assertClose(20.0, evaluate("(2 + 3) * 4"), "parens")
    assertClose(2.5, evaluate("5 / 2"), "div")
    assertClose(-1.0, evaluate("-7 % 3"), "neg mod")
    assertClose(1.5, evaluate("7.5 % 3"), "float mod")
    assertClose(512.0, evaluate("2^3^2"), "right-assoc power")
    assertClose(-4.0, evaluate("-2^2"), "unary lower than power")
    assertClose(4.0, evaluate("(-2)^2"), "grouped neg power")
    assertClose(Math.PI, evaluate("pi"), "pi")
    assertClose(Math.E, evaluate("e"), "e")
    assertClose(2.0 * Math.PI, evaluate("tau"), "tau")
    assertClose(3.0, evaluate("sqrt(9)"), "sqrt")
    assertClose(5.0, evaluate("abs(-5)"), "abs")
    assertClose(2.0, evaluate("floor(2.9)"), "floor")
    assertClose(3.0, evaluate("ceil(2.1)"), "ceil")
    assertClose(-2.0, evaluate("round(-1.5)"), "round half away")
    assertClose(0.0, evaluate("ln(1)"), "ln")
    assertClose(2.0, evaluate("log10(100)"), "log10")
    assertClose(1.0, evaluate("exp(0)"), "exp")
    assertClose(2.0, evaluate("min(5, 2)"), "min")
    assertClose(5.0, evaluate("max(5, 2)"), "max")
    assertClose(16.0, evaluate("pow(2, 4)"), "pow")
    assertEq("0", formatReal(-0.0), "negative zero")
    assertEq("1e12", formatReal(1e12), "sci positive exp")
    assertEq("2.5e-7", formatReal(2.5e-7), "sci negative exp")
    assertEq("1.2346", formatReal(1.23456, 4), "fixed precision")
    assertEq("-0.000001", formatReal(-1e-6, 6), "fixed min boundary")
    assertFails("sqrt(-1)", "negative input", "sqrt neg")
    assertFails("ln(0)", "> 0", "ln zero")
    assertFails("log10(-1)", "> 0", "log10 neg")
    assertFails("0^-1", "negative power", "zero neg pow")
    assertFails("(-2)^0.5", "non-integer exponent", "neg frac pow")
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
