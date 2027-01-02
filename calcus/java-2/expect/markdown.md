### Diff Summary

**3 files changed**: **-56** deletions, **+153** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/java/Makefile` | `338B` | -1 | +1 |
| `calcus/java/src/main/java/calcus/Main.java` | `10kB +2.7kB` | -46 | +134 |
| `calcus/java/src/test/java/calcus/CalcusTest.java` | `3.3kB +0.8kB` | -9 | +18 |

<details open>
<summary><b>calcus/java/Makefile</b> <code>(338B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(GRADLE) --offline unitTest
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 1 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Main.java</b> <code>(10kB +2.7kB: -46 +134)</code></summary>

```diff
@@ -4,10 +4,10 @@
 import java.util.List;
 import java.util.Locale;
 
 /**
- * Stage 1 command-line calculator supporting addition, subtraction, unary signs,
- * and canonical real formatting.
+ * Stage 2 command-line calculator with recursive-descent precedence,
+ * parentheses, modulo, and 1-based byte-column diagnostics.
  */
 public final class Main {
     private static final double ZERO_EPSILON = 1e-12;
     private static final int DEFAULT_PRECISION = 9;

@@ -17,18 +17,35 @@
     enum TokenKind {
         NUMBER,
         PLUS,
         MINUS,
+        STAR,
+        SLASH,
+        PERCENT,
+        LPAREN,
+        RPAREN,
         EOF
     }
 
-    record Token(TokenKind kind, double value) {}
+    record Token(TokenKind kind, int col, double value) {}
 
     static final class CalcException extends RuntimeException {
         private static final long serialVersionUID = 1L;
+        private final Integer col;
 
         CalcException(String message) {
+            this(message, null);
+        }
+
+        CalcException(String message, Integer col) {
             super(message);
+            this.col = col;
+        }
+
+        String format() {
+            return col != null
+                ? "error[col " + col + "]: " + getMessage()
+                : "error: " + getMessage();
         }
     }
 
     static List<Token> tokenize(String input) {

@@ -37,19 +54,25 @@
         int i = 0;
 
         while (i < n) {
             char ch = input.charAt(i);
+            int col = i + 1;
             if (ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r') {
                 i++;
                 continue;
             }
-            if (ch == '+') {
-                tokens.add(new Token(TokenKind.PLUS, 0.0));
-                i++;
-                continue;
-            }
-            if (ch == '-') {
-                tokens.add(new Token(TokenKind.MINUS, 0.0));
+            TokenKind single = switch (ch) {
+                case '+' -> TokenKind.PLUS;
+                case '-' -> TokenKind.MINUS;
+                case '*' -> TokenKind.STAR;
+                case '/' -> TokenKind.SLASH;
+                case '%' -> TokenKind.PERCENT;
+                case '(' -> TokenKind.LPAREN;
+                case ')' -> TokenKind.RPAREN;
+                default -> null;
+            };
+            if (single != null) {
+                tokens.add(new Token(single, col, 0.0));
                 i++;
                 continue;
             }
             if (Character.isDigit(ch) || ch == '.') {

@@ -64,9 +87,9 @@
                     }
                 }
                 int mantissaEnd = i;
                 if (mantissaEnd == start || (mantissaEnd == start + 1 && ch == '.')) {
-                    throw new CalcException("invalid number literal near '" + ch + "'");
+                    throw new CalcException("invalid number literal near '" + ch + "'", col);
                 }
                 if (i < n && (input.charAt(i) == 'e' || input.charAt(i) == 'E')) {
                     int expStart = i++;
                     if (i < n && (input.charAt(i) == '+' || input.charAt(i) == '-')) {

@@ -80,66 +103,131 @@
                         i = expStart;
                     }
                 }
                 String raw = input.substring(start, i);
-                tokens.add(new Token(TokenKind.NUMBER, Double.parseDouble(raw)));
+                tokens.add(new Token(TokenKind.NUMBER, col, Double.parseDouble(raw)));
                 continue;
             }
-            throw new CalcException("unexpected character '" + ch + "'");
+            throw new CalcException("unexpected character '" + ch + "'", col);
         }
 
-        tokens.add(new Token(TokenKind.EOF, 0.0));
+        tokens.add(new Token(TokenKind.EOF, n + 1, 0.0));
         return tokens;
     }
 
-    static double evaluate(String input) {
-        List<Token> tokens = tokenize(input);
-        int[] pos = {0};
-        double result = parseSignedNumber(tokens, pos);
+    private static final class Parser {
+        private final List<Token> tokens;
+        private int pos = 0;
 
-        while (true) {
-            TokenKind kind = tokens.get(pos[0]).kind();
-            if (kind == TokenKind.PLUS) {
-                pos[0]++;
-                result += parseSignedNumber(tokens, pos);
-            } else if (kind == TokenKind.MINUS) {
-                pos[0]++;
-                result -= parseSignedNumber(tokens, pos);
-            } else {
-                break;
+        Parser(List<Token> tokens) {
+            this.tokens = tokens;
+        }
+
+        private Token peek() {
+            return tokens.get(pos);
+        }
+
+        private Token advance() {
+            return tokens.get(pos++);
+        }
+
+        double parse() {
+            double value = parseExpr();
+            Token tok = peek();
+            if (tok.kind() != TokenKind.EOF) {
+                throw new CalcException("unexpected trailing token", tok.col());
             }
+            return value;
         }
 
-        if (tokens.get(pos[0]).kind() != TokenKind.EOF) {
-            throw new CalcException("unexpected trailing token");
+        private double parseExpr() {
+            double left = parseTerm();
+            while (true) {
+                TokenKind kind = peek().kind();
+                if (kind == TokenKind.PLUS) {
+                    advance();
+                    left += parseTerm();
+                } else if (kind == TokenKind.MINUS) {
+                    advance();
+                    left -= parseTerm();
+                } else {
+                    break;
+                }
+            }
+            return left;
         }
+
+        private double parseTerm() {
+            double left = parseUnary();
+            while (true) {
+                Token tok = peek();
+                if (tok.kind() == TokenKind.STAR) {
+                    advance();
+                    left *= parseUnary();
+                } else if (tok.kind() == TokenKind.SLASH) {
+                    advance();
+                    double right = parseUnary();
+                    if (right == 0.0) {
+                        throw new CalcException("division by zero", tok.col());
+                    }
+                    left /= right;
+                } else if (tok.kind() == TokenKind.PERCENT) {
+                    advance();
+                    double right = parseUnary();
+                    if (right == 0.0) {
+                        throw new CalcException("modulo by zero", tok.col());
+                    }
+                    left %= right;
+                } else {
+                    break;
+                }
+            }
+            return left;
+        }
+
+        private double parseUnary() {
+            Token tok = peek();
+            if (tok.kind() == TokenKind.PLUS) {
+                advance();
+                return parseUnary();
+            }
+            if (tok.kind() == TokenKind.MINUS) {
+                advance();
+                return -parseUnary();
+            }
+            return parsePrimary();
+        }
+
+        private double parsePrimary() {
+            Token tok = peek();
+            if (tok.kind() == TokenKind.NUMBER) {
+                advance();
+                return tok.value();
+            }
+            if (tok.kind() == TokenKind.LPAREN) {
+                Token open = advance();
+                double value = parseExpr();
+                if (peek().kind() != TokenKind.RPAREN) {
+                    throw new CalcException("expected closing ')'", open.col());
+                }
+                advance();
+                return value;
+            }
+            if (tok.kind() == TokenKind.EOF) {
+                throw new CalcException("unexpected end of expression", tok.col());
+            }
+            throw new CalcException("unexpected token", tok.col());
+        }
+    }
+
+    static double evaluate(String input) {
+        double result = new Parser(tokenize(input)).parse();
         if (!Double.isFinite(result)) {
             throw new CalcException("result is not finite");
         }
         return result;
     }
 
-    private static double parseSignedNumber(List<Token> tokens, int[] pos) {
-        double sign = 1.0;
-        while (true) {
-            TokenKind kind = tokens.get(pos[0]).kind();
-            if (kind == TokenKind.PLUS) {
-                pos[0]++;
-            } else if (kind == TokenKind.MINUS) {
-                sign = -sign;
-                pos[0]++;
-            } else {
-                break;
-            }
-        }
-        Token tok = tokens.get(pos[0]);
-        if (tok.kind() != TokenKind.NUMBER) {
-            throw new CalcException("expected number");
-        }
-        pos[0]++;
-        return sign * tok.value();
-    }
-
     static double snapZero(double value) {
         return Math.abs(value) < ZERO_EPSILON ? 0.0 : value;
     }
 

@@ -209,9 +297,9 @@
             double value = evaluate(expr);
             System.out.println(formatReal(value, DEFAULT_PRECISION));
             return 0;
         } catch (CalcException e) {
-            System.err.println("error: " + e.getMessage());
+            System.err.println(e.format());
             return 1;
         }
     }
 
```

</details>

<details open>
<summary><b>calcus/java/src/test/java/calcus/CalcusTest.java</b> <code>(3.3kB +0.8kB: -9 +18)</code></summary>

```diff
@@ -1,8 +1,8 @@
 package calcus;
 
 /**
- * Complementary unit tests for Stage 1 calcus (Java).
+ * Complementary unit tests for Stage 2 calcus (Java).
  */
 public final class CalcusTest {
     private static int passed = 0;
 

@@ -16,11 +16,12 @@
     private static void assertErr(Runnable fn, String needle, String label) {
         try {
             fn.run();
         } catch (Main.CalcException e) {
-            if (!e.getMessage().contains(needle)) {
+            String formatted = e.format();
+            if (!formatted.contains(needle)) {
                 throw new AssertionError(
-                    label + ": expected error containing '" + needle + "', got '" + e.getMessage() + "'"
+                    label + ": expected error containing '" + needle + "', got '" + formatted + "'"
                 );
             }
             passed++;
             return;

@@ -35,18 +36,26 @@
         assertEq("0", Main.formatReal(-1e-6, 4), "fixed rounding to -0");
         assertEq("1e12", Main.formatReal(1e12, 9), "scientific large");
         assertEq("2.5e-7", Main.formatReal(2.5e-7, 9), "scientific small");
         assertEq("10000000000", Main.formatReal(1e10, 0), "no decimal point");
-        assertErr(() -> Main.formatReal(Double.POSITIVE_INFINITY, 9), "not finite", "format INF");
-        assertErr(() -> Main.formatReal(Double.NaN, 9), "not finite", "format NaN");
+        assertErr(() -> Main.formatReal(Double.POSITIVE_INFINITY, 9), "error: result is not finite", "format INF");
+        assertErr(() -> Main.formatReal(Double.NaN, 9), "error: result is not finite", "format NaN");
 
         assertEq(3.5, Main.evaluate(" \t 1.25\r\n + 2.25 "), "whitespace");
         assertEq(1.5, Main.evaluate("1e0 + .5"), "exponent and leading dot");
         assertEq(-2.0, Main.evaluate("--2 - +4"), "stacked unary signs");
-        assertErr(() -> Main.evaluate("."), "invalid number literal", "lone dot");
-        assertErr(() -> Main.evaluate("1 2"), "unexpected trailing token", "trailing number");
-        assertErr(() -> Main.evaluate("1e309 + 1e309"), "not finite", "overflow");
-        assertErr(() -> Main.evaluate(""), "expected number", "empty expression");
+        assertEq(1.5, Main.evaluate("7.5 % 3"), "float modulo");
+        assertEq(14.0, Main.evaluate("2 + 3 * (1 + 3)"), "nested parens");
+
+        assertErr(() -> Main.evaluate("."), "error[col 1]: invalid number literal", "lone dot");
+        assertErr(() -> Main.evaluate("1 @"), "error[col 3]: unexpected character", "bad char span");
+        assertErr(() -> Main.evaluate("1 2"), "error[col 3]: unexpected trailing token", "trailing number");
+        assertErr(() -> Main.evaluate("(1 + 2"), "error[col 1]: expected closing ')'", "unclosed paren");
+        assertErr(() -> Main.evaluate("1 + * 2"), "error[col 5]: unexpected token", "unexpected op span");
+        assertErr(() -> Main.evaluate(""), "error[col 1]: unexpected end of expression", "empty expression");
+        assertErr(() -> Main.evaluate("10 / 0"), "error[col 4]: division by zero", "div zero span");
+        assertErr(() -> Main.evaluate("10 % 0"), "error[col 4]: modulo by zero", "mod zero span");
+        assertErr(() -> Main.evaluate("1e309 + 1e309"), "error: result is not finite", "overflow");
 
         assertEq(2, Main.run(new String[0]), "missing arg exits 2");
         assertEq(1, Main.run(new String[] {"1 + @"}), "invalid char exits 1");
         assertEq(0, Main.run(new String[] {"--", "-2 + 5"}), "double dash exits 0");
```

</details>
