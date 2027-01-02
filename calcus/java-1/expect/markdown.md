### Diff Summary

**8 files changed**: **-0** deletions, **+354** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/java/.gitignore` | `added, +16B` | -0 | +2 |
| `calcus/java/Makefile` | `added, +338B` | -0 | +21 |
| `calcus/java/README.md` | `added, +225B` | -0 | +16 |
| `calcus/java/build.gradle.kts` | `added, +0.6kB` | -0 | +33 |
| `calcus/java/calcus` | `added, +139B` | -0 | +4 |
| `calcus/java/settings.gradle.kts` | `added, +33B` | -0 | +1 |
| `calcus/java/src/main/java/calcus/Main.java` | `added, +7kB` | -0 | +221 |
| `calcus/java/src/test/java/calcus/CalcusTest.java` | `added, +2.5kB` | -0 | +56 |

<details open>
<summary><b>calcus/java/.gitignore</b> <code>(added, +16B: -0 +2)</code></summary>

```diff
@@ -1,0 +1,2 @@
+build/
+.gradle/
```

</details>

<details open>
<summary><b>calcus/java/Makefile</b> <code>(added, +338B: -0 +21)</code></summary>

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
+	$(GRADLE) --offline classes testClasses
+
+unit:
+	$(GRADLE) --offline unitTest
+
+acceptance: build
+	$(PYTHON) ../harness/run_acceptance.py --stage 1 -- $(SCRIPT)
+
+test: unit acceptance
+
+clean:
+	$(GRADLE) --offline clean
```

</details>

<details open>
<summary><b>calcus/java/README.md</b> <code>(added, +225B: -0 +16)</code></summary>

```diff
@@ -1,0 +1,16 @@
+# calcus (Java)
+
+Pure Java 25 LTS implementation of `calcus` built with Gradle Kotlin DSL and zero external runtime dependencies.
+
+## Usage
+
+```sh
+./calcus "1 + 2"
+./calcus -- -5 + 8
+```
+
+## Verification
+
+```sh
+make test
+```
```

</details>

<details open>
<summary><b>calcus/java/build.gradle.kts</b> <code>(added, +0.6kB: -0 +33)</code></summary>

```diff
@@ -1,0 +1,33 @@
+plugins {
+    java
+    application
+}
+
+group = "calcus"
+version = "1.0.0"
+
+java {
+    toolchain {
+        languageVersion.set(JavaLanguageVersion.of(25))
+    }
+}
+
+application {
+    mainClass.set("calcus.Main")
+}
+
+tasks.withType<JavaCompile>().configureEach {
+    options.encoding = "UTF-8"
+    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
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
<summary><b>calcus/java/calcus</b> <code>(added, +139B: -0 +4)</code></summary>

```diff
@@ -1,0 +1,4 @@
+#!/usr/bin/env sh
+set -eu
+DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
+exec java -cp "$DIR/build/classes/java/main" calcus.Main "$@"
```

</details>

<details open>
<summary><b>calcus/java/settings.gradle.kts</b> <code>(added, +33B: -0 +1)</code></summary>

```diff
@@ -1,0 +1,1 @@
+rootProject.name = "calcus-java"
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Main.java</b> <code>(added, +7kB: -0 +221)</code></summary>

```diff
@@ -1,0 +1,221 @@
+package calcus;
+
+import java.util.ArrayList;
+import java.util.List;
+import java.util.Locale;
+
+/**
+ * Stage 1 command-line calculator supporting addition, subtraction, unary signs,
+ * and canonical real formatting.
+ */
+public final class Main {
+    private static final double ZERO_EPSILON = 1e-12;
+    private static final int DEFAULT_PRECISION = 9;
+
+    private Main() {}
+
+    enum TokenKind {
+        NUMBER,
+        PLUS,
+        MINUS,
+        EOF
+    }
+
+    record Token(TokenKind kind, double value) {}
+
+    static final class CalcException extends RuntimeException {
+        private static final long serialVersionUID = 1L;
+
+        CalcException(String message) {
+            super(message);
+        }
+    }
+
+    static List<Token> tokenize(String input) {
+        List<Token> tokens = new ArrayList<>();
+        int n = input.length();
+        int i = 0;
+
+        while (i < n) {
+            char ch = input.charAt(i);
+            if (ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r') {
+                i++;
+                continue;
+            }
+            if (ch == '+') {
+                tokens.add(new Token(TokenKind.PLUS, 0.0));
+                i++;
+                continue;
+            }
+            if (ch == '-') {
+                tokens.add(new Token(TokenKind.MINUS, 0.0));
+                i++;
+                continue;
+            }
+            if (Character.isDigit(ch) || ch == '.') {
+                int start = i;
+                while (i < n && Character.isDigit(input.charAt(i))) {
+                    i++;
+                }
+                if (i < n && input.charAt(i) == '.') {
+                    i++;
+                    while (i < n && Character.isDigit(input.charAt(i))) {
+                        i++;
+                    }
+                }
+                int mantissaEnd = i;
+                if (mantissaEnd == start || (mantissaEnd == start + 1 && ch == '.')) {
+                    throw new CalcException("invalid number literal near '" + ch + "'");
+                }
+                if (i < n && (input.charAt(i) == 'e' || input.charAt(i) == 'E')) {
+                    int expStart = i++;
+                    if (i < n && (input.charAt(i) == '+' || input.charAt(i) == '-')) {
+                        i++;
+                    }
+                    int digitsStart = i;
+                    while (i < n && Character.isDigit(input.charAt(i))) {
+                        i++;
+                    }
+                    if (i == digitsStart) {
+                        i = expStart;
+                    }
+                }
+                String raw = input.substring(start, i);
+                tokens.add(new Token(TokenKind.NUMBER, Double.parseDouble(raw)));
+                continue;
+            }
+            throw new CalcException("unexpected character '" + ch + "'");
+        }
+
+        tokens.add(new Token(TokenKind.EOF, 0.0));
+        return tokens;
+    }
+
+    static double evaluate(String input) {
+        List<Token> tokens = tokenize(input);
+        int[] pos = {0};
+        double result = parseSignedNumber(tokens, pos);
+
+        while (true) {
+            TokenKind kind = tokens.get(pos[0]).kind();
+            if (kind == TokenKind.PLUS) {
+                pos[0]++;
+                result += parseSignedNumber(tokens, pos);
+            } else if (kind == TokenKind.MINUS) {
+                pos[0]++;
+                result -= parseSignedNumber(tokens, pos);
+            } else {
+                break;
+            }
+        }
+
+        if (tokens.get(pos[0]).kind() != TokenKind.EOF) {
+            throw new CalcException("unexpected trailing token");
+        }
+        if (!Double.isFinite(result)) {
+            throw new CalcException("result is not finite");
+        }
+        return result;
+    }
+
+    private static double parseSignedNumber(List<Token> tokens, int[] pos) {
+        double sign = 1.0;
+        while (true) {
+            TokenKind kind = tokens.get(pos[0]).kind();
+            if (kind == TokenKind.PLUS) {
+                pos[0]++;
+            } else if (kind == TokenKind.MINUS) {
+                sign = -sign;
+                pos[0]++;
+            } else {
+                break;
+            }
+        }
+        Token tok = tokens.get(pos[0]);
+        if (tok.kind() != TokenKind.NUMBER) {
+            throw new CalcException("expected number");
+        }
+        pos[0]++;
+        return sign * tok.value();
+    }
+
+    static double snapZero(double value) {
+        return Math.abs(value) < ZERO_EPSILON ? 0.0 : value;
+    }
+
+    private static String trimFraction(String text) {
+        int dot = text.indexOf('.');
+        if (dot < 0) {
+            return text;
+        }
+        int end = text.length();
+        while (end > dot + 1 && text.charAt(end - 1) == '0') {
+            end--;
+        }
+        if (end == dot + 1) {
+            end = dot;
+        }
+        return text.substring(0, end);
+    }
+
+    static String formatReal(double value, int precision) {
+        if (!Double.isFinite(value)) {
+            throw new CalcException("result is not finite");
+        }
+        double snapped = snapZero(value);
+        if (snapped == 0.0) {
+            return "0";
+        }
+        double abs = Math.abs(snapped);
+        if (abs >= 1e-6 && abs < 1e12) {
+            String out = trimFraction(String.format(Locale.ROOT, "%." + precision + "f", snapped));
+            return (out.equals("-0") || out.isEmpty()) ? "0" : out;
+        }
+        String sci = String.format(Locale.ROOT, "%." + precision + "e", snapped);
+        int eIdx = sci.indexOf('e');
+        String mantissa = trimFraction(sci.substring(0, eIdx));
+        String exp = sci.substring(eIdx + 1);
+        String sign = "";
+        if (exp.startsWith("-")) {
+            sign = "-";
+            exp = exp.substring(1);
+        } else if (exp.startsWith("+")) {
+            exp = exp.substring(1);
+        }
+        int nz = 0;
+        while (nz < exp.length() && exp.charAt(nz) == '0') {
+            nz++;
+        }
+        exp = nz == exp.length() ? "0" : exp.substring(nz);
+        return mantissa + "e" + sign + exp;
+    }
+
+    static int run(String[] args) {
+        List<String> exprParts = new ArrayList<>();
+        boolean endOfOptions = false;
+        for (String arg : args) {
+            if (!endOfOptions && arg.equals("--")) {
+                endOfOptions = true;
+                continue;
+            }
+            exprParts.add(arg);
+        }
+        if (exprParts.isEmpty()) {
+            System.err.println("usage: calcus [--] <EXPR>...");
+            return 2;
+        }
+        String expr = String.join(" ", exprParts);
+        try {
+            double value = evaluate(expr);
+            System.out.println(formatReal(value, DEFAULT_PRECISION));
+            return 0;
+        } catch (CalcException e) {
+            System.err.println("error: " + e.getMessage());
+            return 1;
+        }
+    }
+
+    public static void main(String[] args) {
+        System.exit(run(args));
+    }
+}
```

</details>

<details open>
<summary><b>calcus/java/src/test/java/calcus/CalcusTest.java</b> <code>(added, +2.5kB: -0 +56)</code></summary>

```diff
@@ -1,0 +1,56 @@
+package calcus;
+
+/**
+ * Complementary unit tests for Stage 1 calcus (Java).
+ */
+public final class CalcusTest {
+    private static int passed = 0;
+
+    private static void assertEq(Object expected, Object actual, String label) {
+        if (!expected.equals(actual)) {
+            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
+        }
+        passed++;
+    }
+
+    private static void assertErr(Runnable fn, String needle, String label) {
+        try {
+            fn.run();
+        } catch (Main.CalcException e) {
+            if (!e.getMessage().contains(needle)) {
+                throw new AssertionError(
+                    label + ": expected error containing '" + needle + "', got '" + e.getMessage() + "'"
+                );
+            }
+            passed++;
+            return;
+        }
+        throw new AssertionError(label + ": expected CalcException containing '" + needle + "'");
+    }
+
+    public static void main(String[] args) {
+        assertEq("0", Main.formatReal(0.0, 9), "exact zero");
+        assertEq("0", Main.formatReal(-0.0, 9), "negative zero");
+        assertEq("0", Main.formatReal(5e-13, 9), "snap small positive");
+        assertEq("0", Main.formatReal(-1e-6, 4), "fixed rounding to -0");
+        assertEq("1e12", Main.formatReal(1e12, 9), "scientific large");
+        assertEq("2.5e-7", Main.formatReal(2.5e-7, 9), "scientific small");
+        assertEq("10000000000", Main.formatReal(1e10, 0), "no decimal point");
+        assertErr(() -> Main.formatReal(Double.POSITIVE_INFINITY, 9), "not finite", "format INF");
+        assertErr(() -> Main.formatReal(Double.NaN, 9), "not finite", "format NaN");
+
+        assertEq(3.5, Main.evaluate(" \t 1.25\r\n + 2.25 "), "whitespace");
+        assertEq(1.5, Main.evaluate("1e0 + .5"), "exponent and leading dot");
+        assertEq(-2.0, Main.evaluate("--2 - +4"), "stacked unary signs");
+        assertErr(() -> Main.evaluate("."), "invalid number literal", "lone dot");
+        assertErr(() -> Main.evaluate("1 2"), "unexpected trailing token", "trailing number");
+        assertErr(() -> Main.evaluate("1e309 + 1e309"), "not finite", "overflow");
+        assertErr(() -> Main.evaluate(""), "expected number", "empty expression");
+
+        assertEq(2, Main.run(new String[0]), "missing arg exits 2");
+        assertEq(1, Main.run(new String[] {"1 + @"}), "invalid char exits 1");
+        assertEq(0, Main.run(new String[] {"--", "-2 + 5"}), "double dash exits 0");
+
+        System.out.println("ok (" + passed + " assertions)");
+    }
+}
```

</details>
