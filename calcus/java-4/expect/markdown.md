### Diff Summary

**3 files changed**: **-92** deletions, **+281** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/java/Makefile` | `338B` | -1 | +1 |
| `calcus/java/src/main/java/calcus/Main.java` | `22kB +6kB` | -78 | +253 |
| `calcus/java/src/test/java/calcus/CalcusTest.java` | `6kB +1.5kB` | -13 | +27 |

<details open>
<summary><b>calcus/java/Makefile</b> <code>(338B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(GRADLE) --offline unitTest
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Main.java</b> <code>(22kB +6kB: -78 +253)</code></summary>

```diff
@@ -4,19 +4,21 @@
 import java.util.List;
 import java.util.Locale;
 
 /**
- * Stage 3 command-line calculator introducing an explicit sealed AST,
- * right-associative exponentiation, mathematical constants, and real builtins.
+ * Stage 4 command-line calculator replacing scalar doubles with an immutable
+ * {@link Complex} value model supporting imaginary literals and branch cuts.
  */
 public final class Main {
     private static final double ZERO_EPSILON = 1e-12;
     private static final int DEFAULT_PRECISION = 9;
+    private static final double LN_10 = Math.log(10.0);
 
     private Main() {}
 
     enum TokenKind {
         NUMBER,
+        IMAGINARY,
         IDENT,
         PLUS,
         MINUS,
         STAR,

@@ -30,11 +32,153 @@
     }
 
     record Token(TokenKind kind, int col, String lexeme, double value) {}
 
+    private static double normalizeZero(double value) {
+        return value == 0.0 ? 0.0 : value;
+    }
+
+    /**
+     * Immutable IEEE-754 binary64 complex number with principal branch ops.
+     */
+    record Complex(double re, double im) {
+        static Complex real(double re) {
+            return new Complex(normalizeZero(re), 0.0);
+        }
+
+        static Complex imag(double im) {
+            return new Complex(0.0, normalizeZero(im));
+        }
+
+        Complex add(Complex other) {
+            return new Complex(re + other.re, im + other.im);
+        }
+
+        Complex sub(Complex other) {
+            return new Complex(re - other.re, im - other.im);
+        }
+
+        Complex neg() {
+            return new Complex(-re, -im);
+        }
+
+        Complex mul(Complex other) {
+            return new Complex(re * other.re - im * other.im, re * other.im + im * other.re);
+        }
+
+        /** Overflow-safe complex division using Smith's scaling formula. */
+        Complex div(Complex other, int col) {
+            if (other.re == 0.0 && other.im == 0.0) {
+                throw new CalcException("division by zero", col);
+            }
+            double a = re;
+            double b = im;
+            double c = other.re;
+            double d = other.im;
+            if (Math.abs(c) >= Math.abs(d)) {
+                double r = d / c;
+                double den = c + d * r;
+                return new Complex((a + b * r) / den, (b - a * r) / den);
+            }
+            double r = c / d;
+            double den = d + c * r;
+            return new Complex((a * r + b) / den, (b * r - a) / den);
+        }
+
+        Complex conj() {
+            return new Complex(re, -im);
+        }
+
+        double modulus() {
+            return Math.hypot(re, im);
+        }
+
+        double arg() {
+            return Math.atan2(normalizeZero(im), normalizeZero(re));
+        }
+
+        boolean isFinite() {
+            return Double.isFinite(re) && Double.isFinite(im);
+        }
+
+        boolean isReal() {
+            return Math.abs(im) < ZERO_EPSILON;
+        }
+
+        double requireReal(String context, int col) {
+            if (!isReal()) {
+                throw new CalcException(context + " requires real operand(s)", col);
+            }
+            return normalizeZero(re);
+        }
+
+        Complex sqrt() {
+            double r0 = normalizeZero(re);
+            double i0 = normalizeZero(im);
+            if (r0 == 0.0 && i0 == 0.0) {
+                return real(0.0);
+            }
+            double r = Math.hypot(r0, i0);
+            if (r0 >= 0.0) {
+                double u = Math.sqrt((r + r0) * 0.5);
+                return new Complex(u, normalizeZero(i0 / (2.0 * u)));
+            }
+            double v = Math.sqrt((r - r0) * 0.5);
+            if (i0 < 0.0) {
+                v = -v;
+            }
+            return new Complex(Math.abs(i0 / (2.0 * v)), v);
+        }
+
+        Complex exp() {
+            double scale = Math.exp(re);
+            return new Complex(scale * Math.cos(im), scale * Math.sin(im));
+        }
+
+        Complex ln(int col) {
+            double r0 = normalizeZero(re);
+            double i0 = normalizeZero(im);
+            double r = Math.hypot(r0, i0);
+            if (r == 0.0) {
+                throw new CalcException("ln domain error: logarithm of zero", col);
+            }
+            return new Complex(Math.log(r), Math.atan2(i0, r0));
+        }
+
+        Complex log10(int col) {
+            Complex l = ln(col);
+            return new Complex(l.re / LN_10, l.im / LN_10);
+        }
+
+        Complex pow(Complex exp, int col) {
+            boolean baseZero = re == 0.0 && im == 0.0;
+            boolean expZero = exp.re == 0.0 && exp.im == 0.0;
+            if (baseZero) {
+                if (expZero) {
+                    return real(1.0);
+                }
+                if (exp.re < 0.0 || (exp.re == 0.0 && exp.im != 0.0)) {
+                    throw new CalcException(
+                        "pow domain error: zero raised to non-positive or imaginary power",
+                        col
+                    );
+                }
+                return real(0.0);
+            }
+            if (isReal() && exp.isReal()) {
+                double b = normalizeZero(re);
+                double e = normalizeZero(exp.re);
+                if (b > 0.0 || Math.floor(e) == e) {
+                    return real(Math.pow(b, e));
+                }
+            }
+            return ln(col).mul(exp).exp();
+        }
+    }
+
     sealed interface Expr permits NumberExpr, ConstExpr, UnaryExpr, BinaryExpr, CallExpr {}
 
-    record NumberExpr(double value) implements Expr {}
+    record NumberExpr(Complex value) implements Expr {}
 
     record ConstExpr(String name, int col) implements Expr {}
 
     record UnaryExpr(char op, Expr operand, int col) implements Expr {}

@@ -120,9 +264,17 @@
                         i = expStart;
                     }
                 }
                 String raw = input.substring(start, i);
-                tokens.add(new Token(TokenKind.NUMBER, col, raw, Double.parseDouble(raw)));
+                boolean isImag = i < n
+                    && input.charAt(i) == 'i'
+                    && (i + 1 >= n || !(Character.isLetterOrDigit(input.charAt(i + 1)) || input.charAt(i + 1) == '_'));
+                if (isImag) {
+                    tokens.add(new Token(TokenKind.IMAGINARY, col, raw + "i", Double.parseDouble(raw)));
+                    i++;
+                } else {
+                    tokens.add(new Token(TokenKind.NUMBER, col, raw, Double.parseDouble(raw)));
+                }
                 continue;
             }
             if (Character.isLetter(ch) || ch == '_') {
                 int start = i++;

@@ -206,9 +358,13 @@
         private Expr parsePrimary() {
             Token tok = peek();
             if (tok.kind() == TokenKind.NUMBER) {
                 advance();
-                return new NumberExpr(tok.value());
+                return new NumberExpr(Complex.real(tok.value()));
+            }
+            if (tok.kind() == TokenKind.IMAGINARY) {
+                advance();
+                return new NumberExpr(Complex.imag(tok.value()));
             }
             if (tok.kind() == TokenKind.IDENT) {
                 advance();
                 if (peek().kind() == TokenKind.LPAREN) {

@@ -249,148 +405,143 @@
         }
     }
 
     /**
-     * Evaluate an AST node to a real IEEE-754 value.
+     * Evaluate an AST node to a complex IEEE-754 value.
      *
      * @param node Parsed expression node.
-     * @return Real evaluation result.
+     * @return Complex evaluation result.
      */
-    static double evalNode(Expr node) {
+    static Complex evalNode(Expr node) {
         return switch (node) {
             case NumberExpr n -> n.value();
             case ConstExpr c -> switch (c.name()) {
-                case "pi" -> Math.PI;
-                case "e" -> Math.E;
-                case "tau" -> Math.PI * 2.0;
+                case "pi" -> Complex.real(Math.PI);
+                case "e" -> Complex.real(Math.E);
+                case "tau" -> Complex.real(Math.PI * 2.0);
+                case "i" -> Complex.imag(1.0);
                 default -> throw new CalcException("unknown identifier '" + c.name() + "'", c.col());
             };
-            case UnaryExpr u -> u.op() == '-' ? -evalNode(u.operand()) : evalNode(u.operand());
+            case UnaryExpr u -> u.op() == '-' ? evalNode(u.operand()).neg() : evalNode(u.operand());
             case BinaryExpr b -> evalBinary(b);
             case CallExpr call -> evalCall(call);
         };
     }
 
-    private static double evalBinary(BinaryExpr b) {
-        double left = evalNode(b.left());
-        double right = evalNode(b.right());
+    private static Complex evalBinary(BinaryExpr b) {
+        Complex left = evalNode(b.left());
+        Complex right = evalNode(b.right());
         return switch (b.op()) {
-            case '+' -> left + right;
-            case '-' -> left - right;
-            case '*' -> left * right;
-            case '/' -> {
-                if (right == 0.0) {
-                    throw new CalcException("division by zero", b.col());
-                }
-                yield left / right;
-            }
+            case '+' -> left.add(right);
+            case '-' -> left.sub(right);
+            case '*' -> left.mul(right);
+            case '/' -> left.div(right, b.col());
             case '%' -> {
-                if (right == 0.0) {
+                double l = left.requireReal("operator '%'", b.col());
+                double r = right.requireReal("operator '%'", b.col());
+                if (r == 0.0) {
                     throw new CalcException("modulo by zero", b.col());
                 }
-                yield left % right;
+                yield Complex.real(l % r);
             }
-            case '^' -> realPow(left, right, b.col());
+            case '^' -> left.pow(right, b.col());
             default -> throw new CalcException("unknown operator '" + b.op() + "'", b.col());
         };
     }
 
-    private static double evalCall(CallExpr call) {
-        List<Double> args = new ArrayList<>(call.args().size());
+    private static Complex evalCall(CallExpr call) {
+        List<Complex> args = new ArrayList<>(call.args().size());
         for (Expr arg : call.args()) {
             args.add(evalNode(arg));
         }
         return switch (call.name()) {
             case "sqrt" -> {
                 requireArity(call, args, 1);
-                double x = args.get(0);
-                if (x < 0.0) {
-                    throw new CalcException("sqrt domain error: negative input", call.col());
-                }
-                yield Math.sqrt(x);
+                yield args.get(0).sqrt();
             }
             case "abs" -> {
                 requireArity(call, args, 1);
-                yield Math.abs(args.get(0));
+                yield Complex.real(args.get(0).modulus());
             }
-            case "floor" -> {
+            case "conj" -> {
                 requireArity(call, args, 1);
-                yield Math.floor(args.get(0));
+                yield args.get(0).conj();
             }
-            case "ceil" -> {
+            case "re" -> {
                 requireArity(call, args, 1);
-                yield Math.ceil(args.get(0));
+                yield Complex.real(args.get(0).re());
             }
-            case "round" -> {
+            case "im" -> {
                 requireArity(call, args, 1);
-                double x = args.get(0);
-                yield Math.copySign(Math.floor(Math.abs(x) + 0.5), x);
+                yield Complex.real(args.get(0).im());
             }
-            case "ln" -> {
+            case "arg" -> {
                 requireArity(call, args, 1);
-                double x = args.get(0);
-                if (x <= 0.0) {
-                    throw new CalcException("ln domain error: input must be positive", call.col());
-                }
-                yield Math.log(x);
-            }
-            case "log10" -> {
-                requireArity(call, args, 1);
-                double x = args.get(0);
-                if (x <= 0.0) {
-                    throw new CalcException("log10 domain error: input must be positive", call.col());
-                }
-                yield Math.log10(x);
+                yield Complex.real(args.get(0).arg());
             }
             case "exp" -> {
                 requireArity(call, args, 1);
-                yield Math.exp(args.get(0));
+                yield args.get(0).exp();
+            }
+            case "ln" -> {
+                requireArity(call, args, 1);
+                yield args.get(0).ln(call.col());
+            }
+            case "log10" -> {
+                requireArity(call, args, 1);
+                yield args.get(0).log10(call.col());
+            }
+            case "floor" -> {
+                requireArity(call, args, 1);
+                yield Complex.real(Math.floor(args.get(0).requireReal("floor", call.col())));
+            }
+            case "ceil" -> {
+                requireArity(call, args, 1);
+                yield Complex.real(Math.ceil(args.get(0).requireReal("ceil", call.col())));
+            }
+            case "round" -> {
+                requireArity(call, args, 1);
+                double x = args.get(0).requireReal("round", call.col());
+                yield Complex.real(Math.copySign(Math.floor(Math.abs(x) + 0.5), x));
             }
             case "min" -> {
                 requireArity(call, args, 2);
-                yield Math.min(args.get(0), args.get(1));
+                yield Complex.real(Math.min(
+                    args.get(0).requireReal("min", call.col()),
+                    args.get(1).requireReal("min", call.col())
+                ));
             }
             case "max" -> {
                 requireArity(call, args, 2);
-                yield Math.max(args.get(0), args.get(1));
+                yield Complex.real(Math.max(
+                    args.get(0).requireReal("max", call.col()),
+                    args.get(1).requireReal("max", call.col())
+                ));
             }
             case "pow" -> {
                 requireArity(call, args, 2);
-                yield realPow(args.get(0), args.get(1), call.col());
+                yield args.get(0).pow(args.get(1), call.col());
             }
             default -> throw new CalcException(
                 "unknown function '" + call.name() + "' (called with " + args.size() + " arg(s))",
                 call.col()
             );
         };
     }
 
-    private static void requireArity(CallExpr call, List<Double> args, int expected) {
+    private static void requireArity(CallExpr call, List<Complex> args, int expected) {
         if (args.size() != expected) {
             throw new CalcException(
                 "function '" + call.name() + "' expects " + expected + " argument(s)",
                 call.col()
             );
         }
     }
 
-    private static double realPow(double base, double exp, int col) {
-        if (base == 0.0 && exp == 0.0) {
-            return 1.0;
-        }
-        if (base == 0.0 && exp < 0.0) {
-            throw new CalcException("pow domain error: zero to negative power", col);
-        }
-        if (base < 0.0 && Math.floor(exp) != exp) {
-            throw new CalcException("pow domain error: negative base with non-integer exponent", col);
-        }
-        return Math.pow(base, exp);
-    }
-
-    static double evaluate(String input) {
+    static Complex evaluate(String input) {
         Expr ast = new Parser(tokenize(input)).parse();
-        double result = evalNode(ast);
-        if (!Double.isFinite(result)) {
+        Complex result = evalNode(ast);
+        if (!result.isFinite()) {
             throw new CalcException("result is not finite");
         }
         return result;
     }

@@ -445,8 +596,32 @@
         exp = nz == exp.length() ? "0" : exp.substring(nz);
         return mantissa + "e" + sign + exp;
     }
 
+    static String formatComplex(Complex value, int precision) {
+        if (!value.isFinite()) {
+            throw new CalcException("result is not finite");
+        }
+        double re = snapZero(value.re());
+        double im = snapZero(value.im());
+        if (im == 0.0) {
+            return formatReal(re, precision);
+        }
+        if (re == 0.0) {
+            if (Math.abs(im - 1.0) < ZERO_EPSILON) {
+                return "i";
+            }
+            if (Math.abs(im + 1.0) < ZERO_EPSILON) {
+                return "-i";
+            }
+            return formatReal(im, precision) + "i";
+        }
+        String sign = im > 0.0 ? "+" : "-";
+        double absIm = Math.abs(im);
+        String mag = Math.abs(absIm - 1.0) < ZERO_EPSILON ? "i" : formatReal(absIm, precision) + "i";
+        return formatReal(re, precision) + " " + sign + " " + mag;
+    }
+
     static int run(String[] args) {
         List<String> exprParts = new ArrayList<>();
         boolean endOfOptions = false;
         for (String arg : args) {

@@ -461,10 +636,10 @@
             return 2;
         }
         String expr = String.join(" ", exprParts);
         try {
-            double value = evaluate(expr);
-            System.out.println(formatReal(value, DEFAULT_PRECISION));
+            Complex value = evaluate(expr);
+            System.out.println(formatComplex(value, DEFAULT_PRECISION));
             return 0;
         } catch (CalcException e) {
             System.err.println(e.format());
             return 1;
```

</details>

<details open>
<summary><b>calcus/java/src/test/java/calcus/CalcusTest.java</b> <code>(6kB +1.5kB: -13 +27)</code></summary>

```diff
@@ -1,8 +1,8 @@
 package calcus;
 
 /**
- * Complementary unit tests for Stage 3 calcus (Java).
+ * Complementary unit tests for Stage 4 calcus (Java).
  */
 public final class CalcusTest {
     private static int passed = 0;
 

@@ -38,17 +38,26 @@
         assertEq("2.5e-7", Main.formatReal(2.5e-7, 9), "scientific small");
         assertEq("10000000000", Main.formatReal(1e10, 0), "no decimal point");
         assertErr(() -> Main.formatReal(Double.POSITIVE_INFINITY, 9), "error: result is not finite", "format INF");
         assertErr(() -> Main.formatReal(Double.NaN, 9), "error: result is not finite", "format NaN");
+        assertErr(() -> Main.formatComplex(new Main.Complex(1.0, Double.POSITIVE_INFINITY), 9), "error: result is not finite", "format complex INF");
 
-        assertEq(3.5, Main.evaluate(" \t 1.25\r\n + 2.25 "), "whitespace");
-        assertEq(1.5, Main.evaluate("1e0 + .5"), "exponent and leading dot");
-        assertEq(-2.0, Main.evaluate("--2 - +4"), "stacked unary signs");
-        assertEq(1.5, Main.evaluate("7.5 % 3"), "float modulo");
-        assertEq(0.125, Main.evaluate("2 ^ -3"), "signed exponent");
-        assertEq(-8.0, Main.evaluate("(-2) ^ 3"), "negative base integer exp");
-        assertEq(0.0, Main.evaluate("log10(1)"), "log10(1)");
-        assertEq(1.0, Main.evaluate("exp(0)"), "exp(0)");
+        assertEq("i", Main.formatComplex(Main.Complex.imag(1.0), 9), "unit imag");
+        assertEq("-i", Main.formatComplex(Main.Complex.imag(-1.0), 9), "neg unit imag");
+        assertEq("2.5i", Main.formatComplex(Main.Complex.imag(2.5), 9), "scaled imag");
+        assertEq("1 + i", Main.formatComplex(new Main.Complex(1.0, 1.0), 9), "mixed +i");
+        assertEq("1 - 3i", Main.formatComplex(new Main.Complex(1.0, -3.0), 9), "mixed -3i");
+        assertEq("0.2 + 0.4i", Main.formatComplex(Main.evaluate("1 / (1 - 2i)"), 9), "smith div |c|<|d|");
+        assertEq("0.3 - 0.1i", Main.formatComplex(Main.evaluate("1 / (3 + i)"), 9), "smith div |c|>=|d|");
+        assertEq("0", Main.formatComplex(Main.evaluate("sqrt(0)"), 9), "sqrt(0)");
+        assertEq("1 - 2i", Main.formatComplex(Main.evaluate("sqrt(-3 - 4i)"), 9), "sqrt lower half-plane");
+        assertEq("2i", Main.formatComplex(Main.evaluate("sqrt(-4)"), 9), "sqrt(-4)");
+        assertEq("0", Main.formatComplex(Main.evaluate("0 ^ 3"), 9), "0^3");
+        assertEq("0.207879576", Main.formatComplex(Main.evaluate("i ^ i"), 9), "i^i");
+        assertEq("0", Main.formatComplex(Main.evaluate("log10(1)"), 9), "log10(1)");
+        assertEq("1", Main.formatComplex(Main.evaluate("exp(0)"), 9), "exp(0)");
+        assertEq("1.5", Main.formatComplex(Main.evaluate("7.5 % 3"), 9), "float modulo");
+        assertEq("1", Main.formatComplex(Main.evaluate("im(1 + 2.5e0i) - 1.5"), 9), "scientific imag literal");
 
         assertErr(() -> Main.evaluate("."), "error[col 1]: invalid number literal", "lone dot");
         assertErr(() -> Main.evaluate("1 @"), "error[col 3]: unexpected character", "bad char span");
         assertErr(() -> Main.evaluate("1 2"), "error[col 3]: unexpected trailing token", "trailing number");

@@ -58,13 +67,18 @@
         assertErr(() -> Main.evaluate(""), "error[col 1]: unexpected end of expression", "empty expression");
         assertErr(() -> Main.evaluate("10 / 0"), "error[col 4]: division by zero", "div zero span");
         assertErr(() -> Main.evaluate("10 % 0"), "error[col 4]: modulo by zero", "mod zero span");
         assertErr(() -> Main.evaluate("foo"), "error[col 1]: unknown identifier 'foo'", "unknown constant");
-        assertErr(() -> Main.evaluate("sqrt()"), "expects 1 argument", "zero-arg call");
         assertErr(() -> Main.evaluate("sqrt(1, 2)"), "expects 1 argument", "unary arity");
-        assertErr(() -> Main.evaluate("log10(0)"), "log10 domain error", "log10 zero");
-        assertErr(() -> Main.evaluate("0 ^ -1"), "zero to negative power", "zero neg pow");
-        assertErr(() -> Main.evaluate("(-2) ^ 0.5"), "negative base with non-integer exponent", "neg frac pow");
+        assertErr(() -> Main.evaluate("min(1)"), "expects 2 argument", "binary arity");
+        assertErr(() -> Main.evaluate("ln(0)"), "logarithm of zero", "ln(0)");
+        assertErr(() -> Main.evaluate("log10(0)"), "logarithm of zero", "log10(0)");
+        assertErr(() -> Main.evaluate("0 ^ -1"), "zero raised to non-positive", "0^-1");
+        assertErr(() -> Main.evaluate("0 ^ i"), "zero raised to non-positive or imaginary", "0^i");
+        assertErr(() -> Main.evaluate("ceil(i)"), "ceil requires real operand", "ceil(i)");
+        assertErr(() -> Main.evaluate("round(i)"), "round requires real operand", "round(i)");
+        assertErr(() -> Main.evaluate("min(i, 1)"), "min requires real operand", "min(i,1)");
+        assertErr(() -> Main.evaluate("max(1, i)"), "max requires real operand", "max(1,i)");
         assertErr(() -> Main.evaluate("1e309 + 1e309"), "error: result is not finite", "overflow");
 
         assertEq(2, Main.run(new String[0]), "missing arg exits 2");
         assertEq(1, Main.run(new String[] {"1 + @"}), "invalid char exits 1");
```

</details>
