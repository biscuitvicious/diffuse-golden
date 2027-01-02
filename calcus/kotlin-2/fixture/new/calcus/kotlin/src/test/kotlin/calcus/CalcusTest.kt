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
    if (abs(expected - actual) > 1e-12) {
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
    assertClose(0.0, snapZero(-1e-13), "zero snap")
    assertEq("0", formatReal(-0.0), "negative zero")
    assertEq("1e12", formatReal(1e12), "sci positive exp")
    assertEq("2.5e-7", formatReal(2.5e-7), "sci negative exp")
    assertEq("1.2346", formatReal(1.23456, 4), "fixed precision")
    assertEq("-0.000001", formatReal(-1e-6, 6), "fixed min boundary")
    assertFails("", "col 1", "empty")
    assertFails(".", "col 1", "bare dot")
    assertFails("1e", "col 2", "missing exponent")
    assertFails("1e+", "col 2", "missing signed exponent")
    assertFails("1 @ 2", "col 3", "unexpected char")
    assertFails("1 2", "col 3", "trailing token")
    assertFails("1 / 0", "division by zero", "div zero")
    assertFails("1 % 0", "modulo by zero", "mod zero")
    assertFails("(1 + 2", "unclosed", "unclosed paren")
    assertFails(")", "unexpected ')'", "leading extra paren")
    assertFails("1 + 2)", "unexpected trailing token", "trailing extra paren")
    assertFails("1e400", "out of range", "overflow literal")
    println("calcus kotlin unit tests: $passed passed")
}
