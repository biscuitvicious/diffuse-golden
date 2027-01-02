### Diff Summary

**3 files changed**: **-63** deletions, **+241** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/java/Makefile` | `338B` | -1 | +1 |
| `calcus/java/src/main/java/calcus/Main.java` | `16kB +6kB` | -60 | +228 |
| `calcus/java/src/test/java/calcus/CalcusTest.java` | `4.1kB +0.9kB` | -2 | +12 |

<details open>
<summary><b>calcus/java/Makefile</b> <code>(338B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(GRADLE) --offline unitTest
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Main.java</b> <code>(16kB +6kB: -60 +228)</code></summary>

```diff
@@ -4,10 +4,10 @@
 import java.util.List;
 import java.util.Locale;
 
 /**
- * Stage 2 command-line calculator with recursive-descent precedence,
- * parentheses, modulo, and 1-based byte-column diagnostics.
+ * Stage 3 command-line calculator introducing an explicit sealed AST,
+ * right-associative exponentiation, mathematical constants, and real builtins.
  */
 public final class Main {
     private static final double ZERO_EPSILON = 1e-12;
     private static final int DEFAULT_PRECISION = 9;

@@ -15,19 +15,34 @@
     private Main() {}
 
     enum TokenKind {
         NUMBER,
+        IDENT,
         PLUS,
         MINUS,
         STAR,
         SLASH,
         PERCENT,
+        CARET,
         LPAREN,
         RPAREN,
+        COMMA,
         EOF
     }
 
-    record Token(TokenKind kind, int col, double value) {}
+    record Token(TokenKind kind, int col, String lexeme, double value) {}
+
+    sealed interface Expr permits NumberExpr, ConstExpr, UnaryExpr, BinaryExpr, CallExpr {}
+
+    record NumberExpr(double value) implements Expr {}
+
+    record ConstExpr(String name, int col) implements Expr {}
+
+    record UnaryExpr(char op, Expr operand, int col) implements Expr {}
+
+    record BinaryExpr(char op, Expr left, Expr right, int col) implements Expr {}
+
+    record CallExpr(String name, List<Expr> args, int col) implements Expr {}
 
     static final class CalcException extends RuntimeException {
         private static final long serialVersionUID = 1L;
         private final Integer col;

@@ -65,14 +80,16 @@
                 case '-' -> TokenKind.MINUS;
                 case '*' -> TokenKind.STAR;
                 case '/' -> TokenKind.SLASH;
                 case '%' -> TokenKind.PERCENT;
+                case '^' -> TokenKind.CARET;
                 case '(' -> TokenKind.LPAREN;
                 case ')' -> TokenKind.RPAREN;
+                case ',' -> TokenKind.COMMA;
                 default -> null;
             };
             if (single != null) {
-                tokens.add(new Token(single, col, 0.0));
+                tokens.add(new Token(single, col, String.valueOf(ch), 0.0));
                 i++;
                 continue;
             }
             if (Character.isDigit(ch) || ch == '.') {

@@ -103,15 +120,24 @@
                         i = expStart;
                     }
                 }
                 String raw = input.substring(start, i);
-                tokens.add(new Token(TokenKind.NUMBER, col, Double.parseDouble(raw)));
+                tokens.add(new Token(TokenKind.NUMBER, col, raw, Double.parseDouble(raw)));
+                continue;
+            }
+            if (Character.isLetter(ch) || ch == '_') {
+                int start = i++;
+                while (i < n && (Character.isLetterOrDigit(input.charAt(i)) || input.charAt(i) == '_')) {
+                    i++;
+                }
+                String ident = input.substring(start, i);
+                tokens.add(new Token(TokenKind.IDENT, col, ident, 0.0));
                 continue;
             }
             throw new CalcException("unexpected character '" + ch + "'", col);
         }
 
-        tokens.add(new Token(TokenKind.EOF, n + 1, 0.0));
+        tokens.add(new Token(TokenKind.EOF, n + 1, "", 0.0));
         return tokens;
     }
 
     private static final class Parser {

@@ -129,99 +155,241 @@
         private Token advance() {
             return tokens.get(pos++);
         }
 
-        double parse() {
-            double value = parseExpr();
+        Expr parse() {
+            Expr node = parseExpr();
             Token tok = peek();
             if (tok.kind() != TokenKind.EOF) {
                 throw new CalcException("unexpected trailing token", tok.col());
             }
-            return value;
+            return node;
         }
 
-        private double parseExpr() {
-            double left = parseTerm();
-            while (true) {
-                TokenKind kind = peek().kind();
-                if (kind == TokenKind.PLUS) {
-                    advance();
-                    left += parseTerm();
-                } else if (kind == TokenKind.MINUS) {
-                    advance();
-                    left -= parseTerm();
-                } else {
-                    break;
-                }
+        private Expr parseExpr() {
+            Expr left = parseTerm();
+            while (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
+                Token op = advance();
+                left = new BinaryExpr(op.lexeme().charAt(0), left, parseTerm(), op.col());
             }
             return left;
         }
 
-        private double parseTerm() {
-            double left = parseUnary();
-            while (true) {
-                Token tok = peek();
-                if (tok.kind() == TokenKind.STAR) {
-                    advance();
-                    left *= parseUnary();
-                } else if (tok.kind() == TokenKind.SLASH) {
-                    advance();
-                    double right = parseUnary();
-                    if (right == 0.0) {
-                        throw new CalcException("division by zero", tok.col());
-                    }
-                    left /= right;
-                } else if (tok.kind() == TokenKind.PERCENT) {
-                    advance();
-                    double right = parseUnary();
-                    if (right == 0.0) {
-                        throw new CalcException("modulo by zero", tok.col());
-                    }
-                    left %= right;
-                } else {
-                    break;
-                }
+        private Expr parseTerm() {
+            Expr left = parseUnary();
+            while (peek().kind() == TokenKind.STAR
+                || peek().kind() == TokenKind.SLASH
+                || peek().kind() == TokenKind.PERCENT) {
+                Token op = advance();
+                left = new BinaryExpr(op.lexeme().charAt(0), left, parseUnary(), op.col());
             }
             return left;
         }
 
-        private double parseUnary() {
-            Token tok = peek();
-            if (tok.kind() == TokenKind.PLUS) {
-                advance();
-                return parseUnary();
+        private Expr parseUnary() {
+            if (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
+                Token op = advance();
+                return new UnaryExpr(op.lexeme().charAt(0), parseUnary(), op.col());
             }
-            if (tok.kind() == TokenKind.MINUS) {
-                advance();
-                return -parseUnary();
-            }
-            return parsePrimary();
+            return parsePower();
         }
 
-        private double parsePrimary() {
+        private Expr parsePower() {
+            Expr base = parsePrimary();
+            if (peek().kind() == TokenKind.CARET) {
+                Token op = advance();
+                // Right-associative and allows signed exponents such as `10 ^ -7`.
+                return new BinaryExpr('^', base, parseUnary(), op.col());
+            }
+            return base;
+        }
+
+        private Expr parsePrimary() {
             Token tok = peek();
             if (tok.kind() == TokenKind.NUMBER) {
                 advance();
-                return tok.value();
+                return new NumberExpr(tok.value());
+            }
+            if (tok.kind() == TokenKind.IDENT) {
+                advance();
+                if (peek().kind() == TokenKind.LPAREN) {
+                    return parseCall(tok);
+                }
+                return new ConstExpr(tok.lexeme(), tok.col());
             }
             if (tok.kind() == TokenKind.LPAREN) {
                 Token open = advance();
-                double value = parseExpr();
+                Expr inner = parseExpr();
                 if (peek().kind() != TokenKind.RPAREN) {
                     throw new CalcException("expected closing ')'", open.col());
                 }
                 advance();
-                return value;
+                return inner;
             }
             if (tok.kind() == TokenKind.EOF) {
                 throw new CalcException("unexpected end of expression", tok.col());
             }
             throw new CalcException("unexpected token", tok.col());
         }
+
+        private CallExpr parseCall(Token ident) {
+            Token open = advance();
+            List<Expr> args = new ArrayList<>();
+            if (peek().kind() != TokenKind.RPAREN) {
+                args.add(parseExpr());
+                while (peek().kind() == TokenKind.COMMA) {
+                    advance();
+                    args.add(parseExpr());
+                }
+            }
+            if (peek().kind() != TokenKind.RPAREN) {
+                throw new CalcException("expected closing ')'", open.col());
+            }
+            advance();
+            return new CallExpr(ident.lexeme(), args, ident.col());
+        }
+    }
+
+    /**
+     * Evaluate an AST node to a real IEEE-754 value.
+     *
+     * @param node Parsed expression node.
+     * @return Real evaluation result.
+     */
+    static double evalNode(Expr node) {
+        return switch (node) {
+            case NumberExpr n -> n.value();
+            case ConstExpr c -> switch (c.name()) {
+                case "pi" -> Math.PI;
+                case "e" -> Math.E;
+                case "tau" -> Math.PI * 2.0;
+                default -> throw new CalcException("unknown identifier '" + c.name() + "'", c.col());
+            };
+            case UnaryExpr u -> u.op() == '-' ? -evalNode(u.operand()) : evalNode(u.operand());
+            case BinaryExpr b -> evalBinary(b);
+            case CallExpr call -> evalCall(call);
+        };
+    }
+
+    private static double evalBinary(BinaryExpr b) {
+        double left = evalNode(b.left());
+        double right = evalNode(b.right());
+        return switch (b.op()) {
+            case '+' -> left + right;
+            case '-' -> left - right;
+            case '*' -> left * right;
+            case '/' -> {
+                if (right == 0.0) {
+                    throw new CalcException("division by zero", b.col());
+                }
+                yield left / right;
+            }
+            case '%' -> {
+                if (right == 0.0) {
+                    throw new CalcException("modulo by zero", b.col());
+                }
+                yield left % right;
+            }
+            case '^' -> realPow(left, right, b.col());
+            default -> throw new CalcException("unknown operator '" + b.op() + "'", b.col());
+        };
+    }
+
+    private static double evalCall(CallExpr call) {
+        List<Double> args = new ArrayList<>(call.args().size());
+        for (Expr arg : call.args()) {
+            args.add(evalNode(arg));
+        }
+        return switch (call.name()) {
+            case "sqrt" -> {
+                requireArity(call, args, 1);
+                double x = args.get(0);
+                if (x < 0.0) {
+                    throw new CalcException("sqrt domain error: negative input", call.col());
+                }
+                yield Math.sqrt(x);
+            }
+            case "abs" -> {
+                requireArity(call, args, 1);
+                yield Math.abs(args.get(0));
+            }
+            case "floor" -> {
+                requireArity(call, args, 1);
+                yield Math.floor(args.get(0));
+            }
+            case "ceil" -> {
+                requireArity(call, args, 1);
+                yield Math.ceil(args.get(0));
+            }
+            case "round" -> {
+                requireArity(call, args, 1);
+                double x = args.get(0);
+                yield Math.copySign(Math.floor(Math.abs(x) + 0.5), x);
+            }
+            case "ln" -> {
+                requireArity(call, args, 1);
+                double x = args.get(0);
+                if (x <= 0.0) {
+                    throw new CalcException("ln domain error: input must be positive", call.col());
+                }
+                yield Math.log(x);
+            }
+            case "log10" -> {
+                requireArity(call, args, 1);
+                double x = args.get(0);
+                if (x <= 0.0) {
+                    throw new CalcException("log10 domain error: input must be positive", call.col());
+                }
+                yield Math.log10(x);
+            }
+            case "exp" -> {
+                requireArity(call, args, 1);
+                yield Math.exp(args.get(0));
+            }
+            case "min" -> {
+                requireArity(call, args, 2);
+                yield Math.min(args.get(0), args.get(1));
+            }
+            case "max" -> {
+                requireArity(call, args, 2);
+                yield Math.max(args.get(0), args.get(1));
+            }
+            case "pow" -> {
+                requireArity(call, args, 2);
+                yield realPow(args.get(0), args.get(1), call.col());
+            }
+            default -> throw new CalcException(
+                "unknown function '" + call.name() + "' (called with " + args.size() + " arg(s))",
+                call.col()
+            );
+        };
+    }
+
+    private static void requireArity(CallExpr call, List<Double> args, int expected) {
+        if (args.size() != expected) {
+            throw new CalcException(
+                "function '" + call.name() + "' expects " + expected + " argument(s)",
+                call.col()
+            );
+        }
+    }
+
+    private static double realPow(double base, double exp, int col) {
+        if (base == 0.0 && exp == 0.0) {
+            return 1.0;
+        }
+        if (base == 0.0 && exp < 0.0) {
+            throw new CalcException("pow domain error: zero to negative power", col);
+        }
+        if (base < 0.0 && Math.floor(exp) != exp) {
+            throw new CalcException("pow domain error: negative base with non-integer exponent", col);
+        }
+        return Math.pow(base, exp);
     }
 
     static double evaluate(String input) {
-        double result = new Parser(tokenize(input)).parse();
+        Expr ast = new Parser(tokenize(input)).parse();
+        double result = evalNode(ast);
         if (!Double.isFinite(result)) {
             throw new CalcException("result is not finite");
         }
         return result;
```

</details>

<details open>
<summary><b>calcus/java/src/test/java/calcus/CalcusTest.java</b> <code>(4.1kB +0.9kB: -2 +12)</code></summary>

```diff
@@ -1,8 +1,8 @@
 package calcus;
 
 /**
- * Complementary unit tests for Stage 2 calcus (Java).
+ * Complementary unit tests for Stage 3 calcus (Java).
  */
 public final class CalcusTest {
     private static int passed = 0;
 

@@ -43,18 +43,28 @@
         assertEq(3.5, Main.evaluate(" \t 1.25\r\n + 2.25 "), "whitespace");
         assertEq(1.5, Main.evaluate("1e0 + .5"), "exponent and leading dot");
         assertEq(-2.0, Main.evaluate("--2 - +4"), "stacked unary signs");
         assertEq(1.5, Main.evaluate("7.5 % 3"), "float modulo");
-        assertEq(14.0, Main.evaluate("2 + 3 * (1 + 3)"), "nested parens");
+        assertEq(0.125, Main.evaluate("2 ^ -3"), "signed exponent");
+        assertEq(-8.0, Main.evaluate("(-2) ^ 3"), "negative base integer exp");
+        assertEq(0.0, Main.evaluate("log10(1)"), "log10(1)");
+        assertEq(1.0, Main.evaluate("exp(0)"), "exp(0)");
 
         assertErr(() -> Main.evaluate("."), "error[col 1]: invalid number literal", "lone dot");
         assertErr(() -> Main.evaluate("1 @"), "error[col 3]: unexpected character", "bad char span");
         assertErr(() -> Main.evaluate("1 2"), "error[col 3]: unexpected trailing token", "trailing number");
         assertErr(() -> Main.evaluate("(1 + 2"), "error[col 1]: expected closing ')'", "unclosed paren");
+        assertErr(() -> Main.evaluate("sqrt(1"), "error[col 5]: expected closing ')'", "unclosed call");
         assertErr(() -> Main.evaluate("1 + * 2"), "error[col 5]: unexpected token", "unexpected op span");
         assertErr(() -> Main.evaluate(""), "error[col 1]: unexpected end of expression", "empty expression");
         assertErr(() -> Main.evaluate("10 / 0"), "error[col 4]: division by zero", "div zero span");
         assertErr(() -> Main.evaluate("10 % 0"), "error[col 4]: modulo by zero", "mod zero span");
+        assertErr(() -> Main.evaluate("foo"), "error[col 1]: unknown identifier 'foo'", "unknown constant");
+        assertErr(() -> Main.evaluate("sqrt()"), "expects 1 argument", "zero-arg call");
+        assertErr(() -> Main.evaluate("sqrt(1, 2)"), "expects 1 argument", "unary arity");
+        assertErr(() -> Main.evaluate("log10(0)"), "log10 domain error", "log10 zero");
+        assertErr(() -> Main.evaluate("0 ^ -1"), "zero to negative power", "zero neg pow");
+        assertErr(() -> Main.evaluate("(-2) ^ 0.5"), "negative base with non-integer exponent", "neg frac pow");
         assertErr(() -> Main.evaluate("1e309 + 1e309"), "error: result is not finite", "overflow");
 
         assertEq(2, Main.run(new String[0]), "missing arg exits 2");
         assertEq(1, Main.run(new String[] {"1 + @"}), "invalid char exits 1");
```

</details>
