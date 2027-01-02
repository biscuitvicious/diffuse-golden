### Diff Summary

**8 files changed**: **-0** deletions, **+344** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/kotlin/.gitignore` | `added, +25B` | -0 | +3 |
| `calcus/kotlin/Makefile` | `added, +312B` | -0 | +21 |
| `calcus/kotlin/README.md` | `added, +230B` | -0 | +16 |
| `calcus/kotlin/build.gradle.kts` | `added, +0.6kB` | -0 | +33 |
| `calcus/kotlin/calcus` | `added, +126B` | -0 | +4 |
| `calcus/kotlin/settings.gradle.kts` | `added, +28B` | -0 | +1 |
| `calcus/kotlin/src/main/kotlin/calcus/Main.kt` | `added, +7kB` | -0 | +209 |
| `calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt` | `added, +2kB` | -0 | +57 |

<details open>
<summary><b>calcus/kotlin/.gitignore</b> <code>(added, +25B: -0 +3)</code></summary>

```diff
@@ -1,0 +1,3 @@
+build/
+.gradle/
+.kotlin/
```

</details>

<details open>
<summary><b>calcus/kotlin/Makefile</b> <code>(added, +312B: -0 +21)</code></summary>

```diff
@@ -1,0 +1,21 @@
+GRADLE ?= gradle
+PYTHON ?= python3
+SCRIPT := ./calcus
+
+.PHONY: all build unit acceptance test clean
+
+all: build
+
+build:
+	$(GRADLE) installDist testClasses
+
+unit:
+	$(GRADLE) unitTest
+
+acceptance: build
+	$(PYTHON) ../harness/run_acceptance.py --stage 1 -- $(SCRIPT)
+
+test: unit acceptance
+
+clean:
+	$(GRADLE) clean
```

</details>

<details open>
<summary><b>calcus/kotlin/README.md</b> <code>(added, +230B: -0 +16)</code></summary>

```diff
@@ -1,0 +1,16 @@
+# calcus (Kotlin)
+
+Zero-dependency Kotlin implementation of the `calcus` expression calculator built with Gradle Kotlin DSL.
+
+## Requirements
+
+- OpenJDK 25+
+- Gradle 9.9+
+
+## Usage
+
+```sh
+make build
+./calcus "1 + 2"
+make test
+```
```

</details>

<details open>
<summary><b>calcus/kotlin/build.gradle.kts</b> <code>(added, +0.6kB: -0 +33)</code></summary>

```diff
@@ -1,0 +1,33 @@
+plugins {
+    kotlin("jvm") version "2.4.21"
+    application
+}
+
+group = "calcus"
+version = "1.0.0"
+
+repositories {
+    mavenCentral()
+}
+
+kotlin {
+    jvmToolchain(25)
+    compilerOptions {
+        allWarningsAsErrors.set(true)
+    }
+}
+
+application {
+    mainClass.set("calcus.Main")
+}
+
+val unitTest = tasks.register<JavaExec>("unitTest") {
+    group = "verification"
+    description = "Runs the zero-dependency calcus unit test suite."
+    classpath = sourceSets["test"].runtimeClasspath
+    mainClass.set("calcus.CalcusTest")
+}
+
+tasks.named("check") {
+    dependsOn(unitTest)
+}
```

</details>

<details open>
<summary><b>calcus/kotlin/calcus</b> <code>(added, +126B: -0 +4)</code></summary>

```diff
@@ -1,0 +1,4 @@
+#!/usr/bin/env sh
+set -eu
+DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
+exec "$DIR/build/install/calcus/bin/calcus" "$@"
```

</details>

<details open>
<summary><b>calcus/kotlin/settings.gradle.kts</b> <code>(added, +28B: -0 +1)</code></summary>

```diff
@@ -1,0 +1,1 @@
+rootProject.name = "calcus"
```

</details>

<details open>
<summary><b>calcus/kotlin/src/main/kotlin/calcus/Main.kt</b> <code>(added, +7kB: -0 +209)</code></summary>

```diff
@@ -1,0 +1,209 @@
+@file:JvmName("Main")
+
+package calcus
+
+import java.math.BigDecimal
+import java.math.RoundingMode
+import java.util.Locale
+import kotlin.math.abs
+import kotlin.system.exitProcess
+
+private const val ZERO_SNAP: Double = 1e-12
+private const val FIXED_MIN: Double = 1e-6
+private const val FIXED_MAX: Double = 1e12
+private const val DEFAULT_PRECISION: Int = 9
+
+/**
+ * Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
+ */
+class CalcException(message: String, val col: Int? = null) : RuntimeException(message) {
+    /** Formats this error according to the calcus CLI diagnostic contract. */
+    fun format(): String = col?.let { "error[col $it]: $message" } ?: "error: $message"
+}
+
+enum class TokenKind {
+    NUMBER,
+    PLUS,
+    MINUS,
+    EOF,
+}
+
+data class Token(val kind: TokenKind, val value: Double = 0.0, val col: Int)
+
+private class Lexer(private val input: String) {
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
+                b == '+'.code.toByte() -> {
+                    tokens.add(Token(TokenKind.PLUS, col = pos + 1))
+                    pos++
+                }
+                b == '-'.code.toByte() -> {
+                    tokens.add(Token(TokenKind.MINUS, col = pos + 1))
+                    pos++
+                }
+                b.isAsciiDigit() || b == '.'.code.toByte() -> tokens.add(readNumber())
+                else -> throw CalcException("unexpected character '${describeByte(b)}'", pos + 1)
+            }
+        }
+        tokens.add(Token(TokenKind.EOF, col = bytes.size + 1))
+        return tokens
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
+        return Token(TokenKind.NUMBER, value, start + 1)
+    }
+
+    private fun Byte.isAsciiDigit(): Boolean = this in '0'.code.toByte()..'9'.code.toByte()
+
+    private fun describeByte(b: Byte): String = when (val v = b.toInt() and 0xFF) {
+        in 0x20..0x7E -> v.toChar().toString()
+        else -> String.format(Locale.ROOT, "0x%02x", v)
+    }
+}
+
+private class Parser(private val tokens: List<Token>) {
+    private var idx = 0
+
+    fun parseExpression(): Double {
+        val value = parseExpr()
+        val tok = peek()
+        if (tok.kind != TokenKind.EOF) {
+            throw CalcException("unexpected trailing token", tok.col)
+        }
+        return value
+    }
+
+    private fun parseExpr(): Double {
+        var acc = parseUnary()
+        while (peek().kind == TokenKind.PLUS || peek().kind == TokenKind.MINUS) {
+            val op = advance()
+            val rhs = parseUnary()
+            acc = if (op.kind == TokenKind.PLUS) acc + rhs else acc - rhs
+            if (!acc.isFinite()) {
+                throw CalcException("non-finite result", op.col)
+            }
+        }
+        return acc
+    }
+
+    private fun parseUnary(): Double = when (peek().kind) {
+        TokenKind.PLUS -> {
+            advance()
+            parseUnary()
+        }
+        TokenKind.MINUS -> {
+            val op = advance()
+            val v = -parseUnary()
+            if (!v.isFinite()) throw CalcException("non-finite result", op.col)
+            v
+        }
+        TokenKind.NUMBER -> advance().value
+        TokenKind.EOF -> throw CalcException("expected expression", peek().col)
+    }
+
+    private fun peek(): Token = tokens[idx]
+    private fun advance(): Token = tokens[idx++]
+}
+
+/**
+ * Evaluates a Stage 1 arithmetic expression string.
+ *
+ * @param expr Expression source text.
+ * @return Finite double result.
+ * @throws CalcException On lexical, syntax, or arithmetic error.
+ */
+fun evaluate(expr: String): Double {
+    val result = Parser(Lexer(expr).tokenize()).parseExpression()
+    if (!result.isFinite()) {
+        throw CalcException("non-finite result")
+    }
+    return result
+}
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
+fun main(args: Array<String>) {
+    val exprArgs = if (args.firstOrNull() == "--") args.drop(1) else args.toList()
+    if (exprArgs.isEmpty()) {
+        System.err.println("usage: calcus [--] <EXPR>...")
+        exitProcess(2)
+    }
+    val expr = exprArgs.joinToString(" ")
+    try {
+        println(formatReal(evaluate(expr)))
+    } catch (e: CalcException) {
+        System.err.println(e.format())
+        exitProcess(1)
+    }
+}
```

</details>

<details open>
<summary><b>calcus/kotlin/src/test/kotlin/calcus/CalcusTest.kt</b> <code>(added, +2kB: -0 +57)</code></summary>

```diff
@@ -1,0 +1,57 @@
+@file:JvmName("CalcusTest")
+
+package calcus
+
+import kotlin.math.abs
+
+private var passed = 0
+
+private fun assertEq(expected: String, actual: String, label: String) {
+    if (expected != actual) {
+        throw AssertionError("$label: expected <$expected>, got <$actual>")
+    }
+    passed++
+}
+
+private fun assertClose(expected: Double, actual: Double, label: String) {
+    if (abs(expected - actual) > 1e-12) {
+        throw AssertionError("$label: expected $expected, got $actual")
+    }
+    passed++
+}
+
+private fun assertFails(expr: String, expectedSubstr: String, label: String) {
+    try {
+        val v = evaluate(expr)
+        throw AssertionError("$label: expected failure for '$expr', got $v")
+    } catch (e: CalcException) {
+        val msg = e.format()
+        if (!msg.contains(expectedSubstr)) {
+            throw AssertionError("$label: expected '$expectedSubstr' in '$msg'")
+        }
+        passed++
+    }
+}
+
+fun main() {
+    assertClose(3.0, evaluate("1 + 2"), "basic add")
+    assertClose(1.5, evaluate("3.5 - 2.0"), "decimal sub")
+    assertClose(3.0, evaluate("--3"), "double unary minus")
+    assertClose(5.0, evaluate("+2 + +3"), "unary plus")
+    assertClose(1.0, evaluate(".5 + .5"), "leading dot")
+    assertClose(150.0, evaluate("1e2 + 5E1"), "scientific add")
+    assertClose(0.0, snapZero(-1e-13), "zero snap")
+    assertEq("0", formatReal(-0.0), "negative zero")
+    assertEq("1e12", formatReal(1e12), "sci positive exp")
+    assertEq("2.5e-7", formatReal(2.5e-7), "sci negative exp")
+    assertEq("1.2346", formatReal(1.23456, 4), "fixed precision")
+    assertEq("-0.000001", formatReal(-1e-6, 6), "fixed min boundary")
+    assertFails("", "col 1", "empty")
+    assertFails(".", "col 1", "bare dot")
+    assertFails("1e", "col 2", "missing exponent")
+    assertFails("1e+", "col 2", "missing signed exponent")
+    assertFails("1 @ 2", "col 3", "unexpected char")
+    assertFails("1 2", "col 3", "trailing token")
+    assertFails("1e400", "out of range", "overflow literal")
+    println("calcus kotlin unit tests: $passed passed")
+}
```

</details>
