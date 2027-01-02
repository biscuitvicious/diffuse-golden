### Diff Summary

**15 files changed**: **-696** deletions, **+1003** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `README.md` | `2.7kB +9B` | -1 | +1 |
| `calcus/java/Makefile` | `338B` | -1 | +1 |
| `calcus/java/README.md` | `0.6kB +370B` | -0 | +8 |
| `calcus/java/src/main/java/calcus/Main.java` | `214B −22kB` | -642 | +2 |
| `calcus/java/src/test/java/calcus/CalcusTest.java` | `9kB +3.3kB` | -52 | +83 |
| `calcus/java/src/main/java/calcus/CalcException.java` | `added, +0.7kB` | -0 | +29 |
| `calcus/java/src/main/java/calcus/Cli.java` | `added, +3.7kB` | -0 | +117 |
| `calcus/java/src/main/java/calcus/Complex.java` | `added, +6kB` | -0 | +211 |
| `calcus/java/src/main/java/calcus/Evaluator.java` | `added, +6kB` | -0 | +162 |
| `calcus/java/src/main/java/calcus/Expr.java` | `added, +0.6kB` | -0 | +24 |
| `calcus/java/src/main/java/calcus/Formatter.java` | `added, +4kB` | -0 | +119 |
| `calcus/java/src/main/java/calcus/Lexer.java` | `added, +3.5kB` | -0 | +95 |
| `calcus/java/src/main/java/calcus/Parser.java` | `added, +3.7kB` | -0 | +120 |
| `calcus/java/src/main/java/calcus/Token.java` | `added, +342B` | -0 | +11 |
| `calcus/java/src/main/java/calcus/TokenKind.java` | `added, +248B` | -0 | +20 |

<details open>
<summary><b>README.md</b> <code>(2.7kB +9B: -1 +1)</code></summary>

```diff
@@ -5,9 +5,9 @@
 ## Subprojects
 
 | Directory | Domain | Stack |
 | :--- | :--- | :--- |
-| `calcus/` | Command-line arithmetic expression calculator | C11, C++20, Go, Python 3.12, TypeScript, JavaScript, Perl v5.40, PHP 8.3 |
+| `calcus/` | Command-line arithmetic expression calculator | C11, C++20, Go, Python 3.12, TypeScript, JavaScript, Perl v5.40, PHP 8.3, Java 25 |
 | `web/meridian/` | **Meridian Observatory** static skywatching almanac | HTML5, CSS3, XML (SVG, Atom 1.0, Sitemap) |
 | `web/solstice/html/` | **Solstice** single-page solar clock & daylight calculator | HTML5 with inline CSS, JS, JSON, ES module, event handlers, and SVG assets |
 | `web/solstice/astro/` | **Solar Dial Islands** multi-framework clock dial | Astro, Vue 3, Svelte 5, Markdown (YAML/TOML frontmatter), YAML |
 | `web/solstice/scss/` | **Solstice Stylesheets** preprocessor showcase | SCSS, Less, HTML5 |
```

</details>

<details open>
<summary><b>calcus/java/Makefile</b> <code>(338B: -1 +1)</code></summary>

```diff
@@ -12,9 +12,9 @@
 unit:
 	$(GRADLE) --offline unitTest
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 5 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/java/README.md</b> <code>(0.6kB +370B: -0 +8)</code></summary>

```diff
@@ -1,12 +1,20 @@
 # calcus (Java)
 
 Pure Java 25 LTS implementation of `calcus` built with Gradle Kotlin DSL and zero external runtime dependencies.
 
+## Layout
+
+- `calcus`: POSIX launcher invoking `java -cp build/classes/java/main calcus.Main`
+- `src/main/java/calcus/`: `CalcException`, `Complex`, `TokenKind`, `Token`, `Lexer`, `Expr`, `Parser`, `Evaluator`, `Formatter`, `Cli`, `Main`
+- `src/test/java/calcus/CalcusTest.java`: complementary unit tests
+
 ## Usage
 
 ```sh
 ./calcus "1 + 2"
+./calcus --deg "sin(30)"
+./calcus --json --precision 4 "3 + 4i"
 ./calcus -- -5 + 8
 ```
 
 ## Verification
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Main.java</b> <code>(214B −22kB: -642 +2)</code></summary>

```diff
@@ -1,652 +1,12 @@
 package calcus;
 
-import java.util.ArrayList;
-import java.util.List;
-import java.util.Locale;
-
 /**
- * Stage 4 command-line calculator replacing scalar doubles with an immutable
- * {@link Complex} value model supporting imaginary literals and branch cuts.
+ * Thin CLI entry point delegating to {@link Cli}.
  */
 public final class Main {
-    private static final double ZERO_EPSILON = 1e-12;
-    private static final int DEFAULT_PRECISION = 9;
-    private static final double LN_10 = Math.log(10.0);
-
     private Main() {}
 
-    enum TokenKind {
-        NUMBER,
-        IMAGINARY,
-        IDENT,
-        PLUS,
-        MINUS,
-        STAR,
-        SLASH,
-        PERCENT,
-        CARET,
-        LPAREN,
-        RPAREN,
-        COMMA,
-        EOF
-    }
-
-    record Token(TokenKind kind, int col, String lexeme, double value) {}
-
-    private static double normalizeZero(double value) {
-        return value == 0.0 ? 0.0 : value;
-    }
-
-    /**
-     * Immutable IEEE-754 binary64 complex number with principal branch ops.
-     */
-    record Complex(double re, double im) {
-        static Complex real(double re) {
-            return new Complex(normalizeZero(re), 0.0);
-        }
-
-        static Complex imag(double im) {
-            return new Complex(0.0, normalizeZero(im));
-        }
-
-        Complex add(Complex other) {
-            return new Complex(re + other.re, im + other.im);
-        }
-
-        Complex sub(Complex other) {
-            return new Complex(re - other.re, im - other.im);
-        }
-
-        Complex neg() {
-            return new Complex(-re, -im);
-        }
-
-        Complex mul(Complex other) {
-            return new Complex(re * other.re - im * other.im, re * other.im + im * other.re);
-        }
-
-        /** Overflow-safe complex division using Smith's scaling formula. */
-        Complex div(Complex other, int col) {
-            if (other.re == 0.0 && other.im == 0.0) {
-                throw new CalcException("division by zero", col);
-            }
-            double a = re;
-            double b = im;
-            double c = other.re;
-            double d = other.im;
-            if (Math.abs(c) >= Math.abs(d)) {
-                double r = d / c;
-                double den = c + d * r;
-                return new Complex((a + b * r) / den, (b - a * r) / den);
-            }
-            double r = c / d;
-            double den = d + c * r;
-            return new Complex((a * r + b) / den, (b * r - a) / den);
-        }
-
-        Complex conj() {
-            return new Complex(re, -im);
-        }
-
-        double modulus() {
-            return Math.hypot(re, im);
-        }
-
-        double arg() {
-            return Math.atan2(normalizeZero(im), normalizeZero(re));
-        }
-
-        boolean isFinite() {
-            return Double.isFinite(re) && Double.isFinite(im);
-        }
-
-        boolean isReal() {
-            return Math.abs(im) < ZERO_EPSILON;
-        }
-
-        double requireReal(String context, int col) {
-            if (!isReal()) {
-                throw new CalcException(context + " requires real operand(s)", col);
-            }
-            return normalizeZero(re);
-        }
-
-        Complex sqrt() {
-            double r0 = normalizeZero(re);
-            double i0 = normalizeZero(im);
-            if (r0 == 0.0 && i0 == 0.0) {
-                return real(0.0);
-            }
-            double r = Math.hypot(r0, i0);
-            if (r0 >= 0.0) {
-                double u = Math.sqrt((r + r0) * 0.5);
-                return new Complex(u, normalizeZero(i0 / (2.0 * u)));
-            }
-            double v = Math.sqrt((r - r0) * 0.5);
-            if (i0 < 0.0) {
-                v = -v;
-            }
-            return new Complex(Math.abs(i0 / (2.0 * v)), v);
-        }
-
-        Complex exp() {
-            double scale = Math.exp(re);
-            return new Complex(scale * Math.cos(im), scale * Math.sin(im));
-        }
-
-        Complex ln(int col) {
-            double r0 = normalizeZero(re);
-            double i0 = normalizeZero(im);
-            double r = Math.hypot(r0, i0);
-            if (r == 0.0) {
-                throw new CalcException("ln domain error: logarithm of zero", col);
-            }
-            return new Complex(Math.log(r), Math.atan2(i0, r0));
-        }
-
-        Complex log10(int col) {
-            Complex l = ln(col);
-            return new Complex(l.re / LN_10, l.im / LN_10);
-        }
-
-        Complex pow(Complex exp, int col) {
-            boolean baseZero = re == 0.0 && im == 0.0;
-            boolean expZero = exp.re == 0.0 && exp.im == 0.0;
-            if (baseZero) {
-                if (expZero) {
-                    return real(1.0);
-                }
-                if (exp.re < 0.0 || (exp.re == 0.0 && exp.im != 0.0)) {
-                    throw new CalcException(
-                        "pow domain error: zero raised to non-positive or imaginary power",
-                        col
-                    );
-                }
-                return real(0.0);
-            }
-            if (isReal() && exp.isReal()) {
-                double b = normalizeZero(re);
-                double e = normalizeZero(exp.re);
-                if (b > 0.0 || Math.floor(e) == e) {
-                    return real(Math.pow(b, e));
-                }
-            }
-            return ln(col).mul(exp).exp();
-        }
-    }
-
-    sealed interface Expr permits NumberExpr, ConstExpr, UnaryExpr, BinaryExpr, CallExpr {}
-
-    record NumberExpr(Complex value) implements Expr {}
-
-    record ConstExpr(String name, int col) implements Expr {}
-
-    record UnaryExpr(char op, Expr operand, int col) implements Expr {}
-
-    record BinaryExpr(char op, Expr left, Expr right, int col) implements Expr {}
-
-    record CallExpr(String name, List<Expr> args, int col) implements Expr {}
-
-    static final class CalcException extends RuntimeException {
-        private static final long serialVersionUID = 1L;
-        private final Integer col;
-
-        CalcException(String message) {
-            this(message, null);
-        }
-
-        CalcException(String message, Integer col) {
-            super(message);
-            this.col = col;
-        }
-
-        String format() {
-            return col != null
-                ? "error[col " + col + "]: " + getMessage()
-                : "error: " + getMessage();
-        }
-    }
-
-    static List<Token> tokenize(String input) {
-        List<Token> tokens = new ArrayList<>();
-        int n = input.length();
-        int i = 0;
-
-        while (i < n) {
-            char ch = input.charAt(i);
-            int col = i + 1;
-            if (ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r') {
-                i++;
-                continue;
-            }
-            TokenKind single = switch (ch) {
-                case '+' -> TokenKind.PLUS;
-                case '-' -> TokenKind.MINUS;
-                case '*' -> TokenKind.STAR;
-                case '/' -> TokenKind.SLASH;
-                case '%' -> TokenKind.PERCENT;
-                case '^' -> TokenKind.CARET;
-                case '(' -> TokenKind.LPAREN;
-                case ')' -> TokenKind.RPAREN;
-                case ',' -> TokenKind.COMMA;
-                default -> null;
-            };
-            if (single != null) {
-                tokens.add(new Token(single, col, String.valueOf(ch), 0.0));
-                i++;
-                continue;
-            }
-            if (Character.isDigit(ch) || ch == '.') {
-                int start = i;
-                while (i < n && Character.isDigit(input.charAt(i))) {
-                    i++;
-                }
-                if (i < n && input.charAt(i) == '.') {
-                    i++;
-                    while (i < n && Character.isDigit(input.charAt(i))) {
-                        i++;
-                    }
-                }
-                int mantissaEnd = i;
-                if (mantissaEnd == start || (mantissaEnd == start + 1 && ch == '.')) {
-                    throw new CalcException("invalid number literal near '" + ch + "'", col);
-                }
-                if (i < n && (input.charAt(i) == 'e' || input.charAt(i) == 'E')) {
-                    int expStart = i++;
-                    if (i < n && (input.charAt(i) == '+' || input.charAt(i) == '-')) {
-                        i++;
-                    }
-                    int digitsStart = i;
-                    while (i < n && Character.isDigit(input.charAt(i))) {
-                        i++;
-                    }
-                    if (i == digitsStart) {
-                        i = expStart;
-                    }
-                }
-                String raw = input.substring(start, i);
-                boolean isImag = i < n
-                    && input.charAt(i) == 'i'
-                    && (i + 1 >= n || !(Character.isLetterOrDigit(input.charAt(i + 1)) || input.charAt(i + 1) == '_'));
-                if (isImag) {
-                    tokens.add(new Token(TokenKind.IMAGINARY, col, raw + "i", Double.parseDouble(raw)));
-                    i++;
-                } else {
-                    tokens.add(new Token(TokenKind.NUMBER, col, raw, Double.parseDouble(raw)));
-                }
-                continue;
-            }
-            if (Character.isLetter(ch) || ch == '_') {
-                int start = i++;
-                while (i < n && (Character.isLetterOrDigit(input.charAt(i)) || input.charAt(i) == '_')) {
-                    i++;
-                }
-                String ident = input.substring(start, i);
-                tokens.add(new Token(TokenKind.IDENT, col, ident, 0.0));
-                continue;
-            }
-            throw new CalcException("unexpected character '" + ch + "'", col);
-        }
-
-        tokens.add(new Token(TokenKind.EOF, n + 1, "", 0.0));
-        return tokens;
-    }
-
-    private static final class Parser {
-        private final List<Token> tokens;
-        private int pos = 0;
-
-        Parser(List<Token> tokens) {
-            this.tokens = tokens;
-        }
-
-        private Token peek() {
-            return tokens.get(pos);
-        }
-
-        private Token advance() {
-            return tokens.get(pos++);
-        }
-
-        Expr parse() {
-            Expr node = parseExpr();
-            Token tok = peek();
-            if (tok.kind() != TokenKind.EOF) {
-                throw new CalcException("unexpected trailing token", tok.col());
-            }
-            return node;
-        }
-
-        private Expr parseExpr() {
-            Expr left = parseTerm();
-            while (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
-                Token op = advance();
-                left = new BinaryExpr(op.lexeme().charAt(0), left, parseTerm(), op.col());
-            }
-            return left;
-        }
-
-        private Expr parseTerm() {
-            Expr left = parseUnary();
-            while (peek().kind() == TokenKind.STAR
-                || peek().kind() == TokenKind.SLASH
-                || peek().kind() == TokenKind.PERCENT) {
-                Token op = advance();
-                left = new BinaryExpr(op.lexeme().charAt(0), left, parseUnary(), op.col());
-            }
-            return left;
-        }
-
-        private Expr parseUnary() {
-            if (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
-                Token op = advance();
-                return new UnaryExpr(op.lexeme().charAt(0), parseUnary(), op.col());
-            }
-            return parsePower();
-        }
-
-        private Expr parsePower() {
-            Expr base = parsePrimary();
-            if (peek().kind() == TokenKind.CARET) {
-                Token op = advance();
-                // Right-associative and allows signed exponents such as `10 ^ -7`.
-                return new BinaryExpr('^', base, parseUnary(), op.col());
-            }
-            return base;
-        }
-
-        private Expr parsePrimary() {
-            Token tok = peek();
-            if (tok.kind() == TokenKind.NUMBER) {
-                advance();
-                return new NumberExpr(Complex.real(tok.value()));
-            }
-            if (tok.kind() == TokenKind.IMAGINARY) {
-                advance();
-                return new NumberExpr(Complex.imag(tok.value()));
-            }
-            if (tok.kind() == TokenKind.IDENT) {
-                advance();
-                if (peek().kind() == TokenKind.LPAREN) {
-                    return parseCall(tok);
-                }
-                return new ConstExpr(tok.lexeme(), tok.col());
-            }
-            if (tok.kind() == TokenKind.LPAREN) {
-                Token open = advance();
-                Expr inner = parseExpr();
-                if (peek().kind() != TokenKind.RPAREN) {
-                    throw new CalcException("expected closing ')'", open.col());
-                }
-                advance();
-                return inner;
-            }
-            if (tok.kind() == TokenKind.EOF) {
-                throw new CalcException("unexpected end of expression", tok.col());
-            }
-            throw new CalcException("unexpected token", tok.col());
-        }
-
-        private CallExpr parseCall(Token ident) {
-            Token open = advance();
-            List<Expr> args = new ArrayList<>();
-            if (peek().kind() != TokenKind.RPAREN) {
-                args.add(parseExpr());
-                while (peek().kind() == TokenKind.COMMA) {
-                    advance();
-                    args.add(parseExpr());
-                }
-            }
-            if (peek().kind() != TokenKind.RPAREN) {
-                throw new CalcException("expected closing ')'", open.col());
-            }
-            advance();
-            return new CallExpr(ident.lexeme(), args, ident.col());
-        }
-    }
-
-    /**
-     * Evaluate an AST node to a complex IEEE-754 value.
-     *
-     * @param node Parsed expression node.
-     * @return Complex evaluation result.
-     */
-    static Complex evalNode(Expr node) {
-        return switch (node) {
-            case NumberExpr n -> n.value();
-            case ConstExpr c -> switch (c.name()) {
-                case "pi" -> Complex.real(Math.PI);
-                case "e" -> Complex.real(Math.E);
-                case "tau" -> Complex.real(Math.PI * 2.0);
-                case "i" -> Complex.imag(1.0);
-                default -> throw new CalcException("unknown identifier '" + c.name() + "'", c.col());
-            };
-            case UnaryExpr u -> u.op() == '-' ? evalNode(u.operand()).neg() : evalNode(u.operand());
-            case BinaryExpr b -> evalBinary(b);
-            case CallExpr call -> evalCall(call);
-        };
-    }
-
-    private static Complex evalBinary(BinaryExpr b) {
-        Complex left = evalNode(b.left());
-        Complex right = evalNode(b.right());
-        return switch (b.op()) {
-            case '+' -> left.add(right);
-            case '-' -> left.sub(right);
-            case '*' -> left.mul(right);
-            case '/' -> left.div(right, b.col());
-            case '%' -> {
-                double l = left.requireReal("operator '%'", b.col());
-                double r = right.requireReal("operator '%'", b.col());
-                if (r == 0.0) {
-                    throw new CalcException("modulo by zero", b.col());
-                }
-                yield Complex.real(l % r);
-            }
-            case '^' -> left.pow(right, b.col());
-            default -> throw new CalcException("unknown operator '" + b.op() + "'", b.col());
-        };
-    }
-
-    private static Complex evalCall(CallExpr call) {
-        List<Complex> args = new ArrayList<>(call.args().size());
-        for (Expr arg : call.args()) {
-            args.add(evalNode(arg));
-        }
-        return switch (call.name()) {
-            case "sqrt" -> {
-                requireArity(call, args, 1);
-                yield args.get(0).sqrt();
-            }
-            case "abs" -> {
-                requireArity(call, args, 1);
-                yield Complex.real(args.get(0).modulus());
-            }
-            case "conj" -> {
-                requireArity(call, args, 1);
-                yield args.get(0).conj();
-            }
-            case "re" -> {
-                requireArity(call, args, 1);
-                yield Complex.real(args.get(0).re());
-            }
-            case "im" -> {
-                requireArity(call, args, 1);
-                yield Complex.real(args.get(0).im());
-            }
-            case "arg" -> {
-                requireArity(call, args, 1);
-                yield Complex.real(args.get(0).arg());
-            }
-            case "exp" -> {
-                requireArity(call, args, 1);
-                yield args.get(0).exp();
-            }
-            case "ln" -> {
-                requireArity(call, args, 1);
-                yield args.get(0).ln(call.col());
-            }
-            case "log10" -> {
-                requireArity(call, args, 1);
-                yield args.get(0).log10(call.col());
-            }
-            case "floor" -> {
-                requireArity(call, args, 1);
-                yield Complex.real(Math.floor(args.get(0).requireReal("floor", call.col())));
-            }
-            case "ceil" -> {
-                requireArity(call, args, 1);
-                yield Complex.real(Math.ceil(args.get(0).requireReal("ceil", call.col())));
-            }
-            case "round" -> {
-                requireArity(call, args, 1);
-                double x = args.get(0).requireReal("round", call.col());
-                yield Complex.real(Math.copySign(Math.floor(Math.abs(x) + 0.5), x));
-            }
-            case "min" -> {
-                requireArity(call, args, 2);
-                yield Complex.real(Math.min(
-                    args.get(0).requireReal("min", call.col()),
-                    args.get(1).requireReal("min", call.col())
-                ));
-            }
-            case "max" -> {
-                requireArity(call, args, 2);
-                yield Complex.real(Math.max(
-                    args.get(0).requireReal("max", call.col()),
-                    args.get(1).requireReal("max", call.col())
-                ));
-            }
-            case "pow" -> {
-                requireArity(call, args, 2);
-                yield args.get(0).pow(args.get(1), call.col());
-            }
-            default -> throw new CalcException(
-                "unknown function '" + call.name() + "' (called with " + args.size() + " arg(s))",
-                call.col()
-            );
-        };
-    }
-
-    private static void requireArity(CallExpr call, List<Complex> args, int expected) {
-        if (args.size() != expected) {
-            throw new CalcException(
-                "function '" + call.name() + "' expects " + expected + " argument(s)",
-                call.col()
-            );
-        }
-    }
-
-    static Complex evaluate(String input) {
-        Expr ast = new Parser(tokenize(input)).parse();
-        Complex result = evalNode(ast);
-        if (!result.isFinite()) {
-            throw new CalcException("result is not finite");
-        }
-        return result;
-    }
-
-    static double snapZero(double value) {
-        return Math.abs(value) < ZERO_EPSILON ? 0.0 : value;
-    }
-
-    private static String trimFraction(String text) {
-        int dot = text.indexOf('.');
-        if (dot < 0) {
-            return text;
-        }
-        int end = text.length();
-        while (end > dot + 1 && text.charAt(end - 1) == '0') {
-            end--;
-        }
-        if (end == dot + 1) {
-            end = dot;
-        }
-        return text.substring(0, end);
-    }
-
-    static String formatReal(double value, int precision) {
-        if (!Double.isFinite(value)) {
-            throw new CalcException("result is not finite");
-        }
-        double snapped = snapZero(value);
-        if (snapped == 0.0) {
-            return "0";
-        }
-        double abs = Math.abs(snapped);
-        if (abs >= 1e-6 && abs < 1e12) {
-            String out = trimFraction(String.format(Locale.ROOT, "%." + precision + "f", snapped));
-            return (out.equals("-0") || out.isEmpty()) ? "0" : out;
-        }
-        String sci = String.format(Locale.ROOT, "%." + precision + "e", snapped);
-        int eIdx = sci.indexOf('e');
-        String mantissa = trimFraction(sci.substring(0, eIdx));
-        String exp = sci.substring(eIdx + 1);
-        String sign = "";
-        if (exp.startsWith("-")) {
-            sign = "-";
-            exp = exp.substring(1);
-        } else if (exp.startsWith("+")) {
-            exp = exp.substring(1);
-        }
-        int nz = 0;
-        while (nz < exp.length() && exp.charAt(nz) == '0') {
-            nz++;
-        }
-        exp = nz == exp.length() ? "0" : exp.substring(nz);
-        return mantissa + "e" + sign + exp;
-    }
-
-    static String formatComplex(Complex value, int precision) {
-        if (!value.isFinite()) {
-            throw new CalcException("result is not finite");
-        }
-        double re = snapZero(value.re());
-        double im = snapZero(value.im());
-        if (im == 0.0) {
-            return formatReal(re, precision);
-        }
-        if (re == 0.0) {
-            if (Math.abs(im - 1.0) < ZERO_EPSILON) {
-                return "i";
-            }
-            if (Math.abs(im + 1.0) < ZERO_EPSILON) {
-                return "-i";
-            }
-            return formatReal(im, precision) + "i";
-        }
-        String sign = im > 0.0 ? "+" : "-";
-        double absIm = Math.abs(im);
-        String mag = Math.abs(absIm - 1.0) < ZERO_EPSILON ? "i" : formatReal(absIm, precision) + "i";
-        return formatReal(re, precision) + " " + sign + " " + mag;
-    }
-
-    static int run(String[] args) {
-        List<String> exprParts = new ArrayList<>();
-        boolean endOfOptions = false;
-        for (String arg : args) {
-            if (!endOfOptions && arg.equals("--")) {
-                endOfOptions = true;
-                continue;
-            }
-            exprParts.add(arg);
-        }
-        if (exprParts.isEmpty()) {
-            System.err.println("usage: calcus [--] <EXPR>...");
-            return 2;
-        }
-        String expr = String.join(" ", exprParts);
-        try {
-            Complex value = evaluate(expr);
-            System.out.println(formatComplex(value, DEFAULT_PRECISION));
-            return 0;
-        } catch (CalcException e) {
-            System.err.println(e.format());
-            return 1;
-        }
-    }
-
     public static void main(String[] args) {
-        System.exit(run(args));
+        System.exit(Cli.run(args));
     }
 }
```

</details>

<details open>
<summary><b>calcus/java/src/test/java/calcus/CalcusTest.java</b> <code>(9kB +3.3kB: -52 +83)</code></summary>

```diff
@@ -1,8 +1,8 @@
 package calcus;
 
 /**
- * Complementary unit tests for Stage 4 calcus (Java).
+ * Complementary unit tests for Stage 5 calcus (Java).
  */
 public final class CalcusTest {
     private static int passed = 0;
 

@@ -15,9 +15,9 @@
 
     private static void assertErr(Runnable fn, String needle, String label) {
         try {
             fn.run();
-        } catch (Main.CalcException e) {
+        } catch (CalcException e) {
             String formatted = e.format();
             if (!formatted.contains(needle)) {
                 throw new AssertionError(
                     label + ": expected error containing '" + needle + "', got '" + formatted + "'"

@@ -29,61 +29,92 @@
         throw new AssertionError(label + ": expected CalcException containing '" + needle + "'");
     }
 
     public static void main(String[] args) {
-        assertEq("0", Main.formatReal(0.0, 9), "exact zero");
-        assertEq("0", Main.formatReal(-0.0, 9), "negative zero");
-        assertEq("0", Main.formatReal(5e-13, 9), "snap small positive");
-        assertEq("0", Main.formatReal(-1e-6, 4), "fixed rounding to -0");
-        assertEq("1e12", Main.formatReal(1e12, 9), "scientific large");
-        assertEq("2.5e-7", Main.formatReal(2.5e-7, 9), "scientific small");
-        assertEq("10000000000", Main.formatReal(1e10, 0), "no decimal point");
-        assertErr(() -> Main.formatReal(Double.POSITIVE_INFINITY, 9), "error: result is not finite", "format INF");
-        assertErr(() -> Main.formatReal(Double.NaN, 9), "error: result is not finite", "format NaN");
-        assertErr(() -> Main.formatComplex(new Main.Complex(1.0, Double.POSITIVE_INFINITY), 9), "error: result is not finite", "format complex INF");
+        assertEq("0", Formatter.formatReal(0.0, 9), "exact zero");
+        assertEq("0", Formatter.formatReal(-0.0, 9), "negative zero");
+        assertEq("0", Formatter.formatReal(5e-13, 9), "snap small positive");
+        assertEq("0", Formatter.formatReal(-1e-6, 4), "fixed rounding to -0");
+        assertEq("1e12", Formatter.formatReal(1e12, 9), "scientific large");
+        assertEq("2.5e-7", Formatter.formatReal(2.5e-7, 9), "scientific small");
+        assertEq("10000000000", Formatter.formatReal(1e10, 0), "no decimal point");
+        assertErr(() -> Formatter.formatReal(Double.POSITIVE_INFINITY, 9), "error: result is not finite", "format INF");
+        assertErr(() -> Formatter.formatReal(Double.NaN, 9), "error: result is not finite", "format NaN");
+        assertErr(() -> Formatter.formatComplex(new Complex(1.0, Double.POSITIVE_INFINITY), 9), "error: result is not finite", "format complex INF");
 
-        assertEq("i", Main.formatComplex(Main.Complex.imag(1.0), 9), "unit imag");
-        assertEq("-i", Main.formatComplex(Main.Complex.imag(-1.0), 9), "neg unit imag");
-        assertEq("2.5i", Main.formatComplex(Main.Complex.imag(2.5), 9), "scaled imag");
-        assertEq("1 + i", Main.formatComplex(new Main.Complex(1.0, 1.0), 9), "mixed +i");
-        assertEq("1 - 3i", Main.formatComplex(new Main.Complex(1.0, -3.0), 9), "mixed -3i");
-        assertEq("0.2 + 0.4i", Main.formatComplex(Main.evaluate("1 / (1 - 2i)"), 9), "smith div |c|<|d|");
-        assertEq("0.3 - 0.1i", Main.formatComplex(Main.evaluate("1 / (3 + i)"), 9), "smith div |c|>=|d|");
-        assertEq("0", Main.formatComplex(Main.evaluate("sqrt(0)"), 9), "sqrt(0)");
-        assertEq("1 - 2i", Main.formatComplex(Main.evaluate("sqrt(-3 - 4i)"), 9), "sqrt lower half-plane");
-        assertEq("2i", Main.formatComplex(Main.evaluate("sqrt(-4)"), 9), "sqrt(-4)");
-        assertEq("0", Main.formatComplex(Main.evaluate("0 ^ 3"), 9), "0^3");
-        assertEq("0.207879576", Main.formatComplex(Main.evaluate("i ^ i"), 9), "i^i");
-        assertEq("0", Main.formatComplex(Main.evaluate("log10(1)"), 9), "log10(1)");
-        assertEq("1", Main.formatComplex(Main.evaluate("exp(0)"), 9), "exp(0)");
-        assertEq("1.5", Main.formatComplex(Main.evaluate("7.5 % 3"), 9), "float modulo");
-        assertEq("1", Main.formatComplex(Main.evaluate("im(1 + 2.5e0i) - 1.5"), 9), "scientific imag literal");
+        assertEq(
+            "{\"expr\":\"\\\"1\\\"\\\\\\b\\f\\n\\r\\t\\u0001\",\"real\":1,\"imag\":0,\"formatted\":\"1\"}",
+            Formatter.formatJson("\"1\"\\\b\f\n\r\t\u0001", Complex.real(1.0), 9),
+            "json control escapes"
+        );
 
-        assertErr(() -> Main.evaluate("."), "error[col 1]: invalid number literal", "lone dot");
-        assertErr(() -> Main.evaluate("1 @"), "error[col 3]: unexpected character", "bad char span");
-        assertErr(() -> Main.evaluate("1 2"), "error[col 3]: unexpected trailing token", "trailing number");
-        assertErr(() -> Main.evaluate("(1 + 2"), "error[col 1]: expected closing ')'", "unclosed paren");
-        assertErr(() -> Main.evaluate("sqrt(1"), "error[col 5]: expected closing ')'", "unclosed call");
-        assertErr(() -> Main.evaluate("1 + * 2"), "error[col 5]: unexpected token", "unexpected op span");
-        assertErr(() -> Main.evaluate(""), "error[col 1]: unexpected end of expression", "empty expression");
-        assertErr(() -> Main.evaluate("10 / 0"), "error[col 4]: division by zero", "div zero span");
-        assertErr(() -> Main.evaluate("10 % 0"), "error[col 4]: modulo by zero", "mod zero span");
-        assertErr(() -> Main.evaluate("foo"), "error[col 1]: unknown identifier 'foo'", "unknown constant");
-        assertErr(() -> Main.evaluate("sqrt(1, 2)"), "expects 1 argument", "unary arity");
-        assertErr(() -> Main.evaluate("min(1)"), "expects 2 argument", "binary arity");
-        assertErr(() -> Main.evaluate("ln(0)"), "logarithm of zero", "ln(0)");
-        assertErr(() -> Main.evaluate("log10(0)"), "logarithm of zero", "log10(0)");
-        assertErr(() -> Main.evaluate("0 ^ -1"), "zero raised to non-positive", "0^-1");
-        assertErr(() -> Main.evaluate("0 ^ i"), "zero raised to non-positive or imaginary", "0^i");
-        assertErr(() -> Main.evaluate("ceil(i)"), "ceil requires real operand", "ceil(i)");
-        assertErr(() -> Main.evaluate("round(i)"), "round requires real operand", "round(i)");
-        assertErr(() -> Main.evaluate("min(i, 1)"), "min requires real operand", "min(i,1)");
-        assertErr(() -> Main.evaluate("max(1, i)"), "max requires real operand", "max(1,i)");
-        assertErr(() -> Main.evaluate("1e309 + 1e309"), "error: result is not finite", "overflow");
+        assertEq("i", Formatter.formatComplex(Complex.imag(1.0), 9), "unit imag");
+        assertEq("-i", Formatter.formatComplex(Complex.imag(-1.0), 9), "neg unit imag");
+        assertEq("2.5i", Formatter.formatComplex(Complex.imag(2.5), 9), "scaled imag");
+        assertEq("1 + i", Formatter.formatComplex(new Complex(1.0, 1.0), 9), "mixed +i");
+        assertEq("1 - 3i", Formatter.formatComplex(new Complex(1.0, -3.0), 9), "mixed -3i");
+        assertEq("0.2 + 0.4i", Formatter.formatComplex(Evaluator.evaluate("1 / (1 - 2i)", false), 9), "smith div |c|<|d|");
+        assertEq("0.3 - 0.1i", Formatter.formatComplex(Evaluator.evaluate("1 / (3 + i)", false), 9), "smith div |c|>=|d|");
+        assertEq("0", Formatter.formatComplex(Evaluator.evaluate("sqrt(0)", false), 9), "sqrt(0)");
+        assertEq("1 - 2i", Formatter.formatComplex(Evaluator.evaluate("sqrt(-3 - 4i)", false), 9), "sqrt lower half-plane");
+        assertEq("2i", Formatter.formatComplex(Evaluator.evaluate("sqrt(-4)", false), 9), "sqrt(-4)");
+        assertEq("0", Formatter.formatComplex(Evaluator.evaluate("0 ^ 3", false), 9), "0^3");
+        assertEq("0.207879576", Formatter.formatComplex(Evaluator.evaluate("i ^ i", false), 9), "i^i");
+        assertEq("0", Formatter.formatComplex(Evaluator.evaluate("log10(1)", false), 9), "log10(1)");
+        assertEq("1", Formatter.formatComplex(Evaluator.evaluate("exp(0)", false), 9), "exp(0)");
+        assertEq("1.5", Formatter.formatComplex(Evaluator.evaluate("7.5 % 3", false), 9), "float modulo");
+        assertEq("1", Formatter.formatComplex(Evaluator.evaluate("im(1 + 2.5e0i) - 1.5", false), 9), "scientific imag literal");
 
-        assertEq(2, Main.run(new String[0]), "missing arg exits 2");
-        assertEq(1, Main.run(new String[] {"1 + @"}), "invalid char exits 1");
-        assertEq(0, Main.run(new String[] {"--", "-2 + 5"}), "double dash exits 0");
+        assertEq("1.570796327 - 1.316957897i", Formatter.formatComplex(Evaluator.evaluate("asin(2)", false), 9), "complex asin");
+        assertEq("1.316957897i", Formatter.formatComplex(Evaluator.evaluate("acos(2)", false), 9), "complex acos");
+        assertEq("1.017221968 + 0.402359478i", Formatter.formatComplex(Evaluator.evaluate("atan(1 + i)", false), 9), "complex atan");
+        assertEq("1.175201194i", Formatter.formatComplex(Evaluator.evaluate("sin(i)", false), 9), "complex sin");
+        assertEq("1.543080635", Formatter.formatComplex(Evaluator.evaluate("cos(i)", false), 9), "complex cos");
+        assertEq("0.761594156i", Formatter.formatComplex(Evaluator.evaluate("tan(i)", false), 9), "complex tan");
+        assertEq("0.841470985i", Formatter.formatComplex(Evaluator.evaluate("sinh(i)", false), 9), "complex sinh");
+        assertEq("0.540302306", Formatter.formatComplex(Evaluator.evaluate("cosh(i)", false), 9), "complex cosh");
+        assertEq("1.557407725i", Formatter.formatComplex(Evaluator.evaluate("tanh(i)", false), 9), "complex tanh");
+        assertEq("0.761594156", Formatter.formatComplex(Evaluator.evaluate("tanh(1)", false), 9), "real tanh");
+        assertEq("0.785398163", Formatter.formatComplex(Evaluator.evaluate("atan(1)", false), 9), "real atan");
+        assertEq("0", Formatter.formatComplex(Evaluator.evaluate("acos(1)", false), 9), "real acos");
+        assertEq("1.175201194i", Formatter.formatComplex(Evaluator.evaluate("sin(i)", true), 9), "deg leaves complex sin unchanged");
+        assertEq("180", Formatter.formatComplex(Evaluator.evaluate("arg(-1)", true), 9), "deg scales arg");
+        assertEq("90", Formatter.formatComplex(Evaluator.evaluate("acos(0)", true), 9), "deg scales acos");
+        assertEq("1.316957897i", Formatter.formatComplex(Evaluator.evaluate("acos(2)", true), 9), "deg leaves complex acos unchanged");
+
+        assertErr(() -> Evaluator.evaluate(".", false), "error[col 1]: invalid number literal", "lone dot");
+        assertErr(() -> Evaluator.evaluate("1 @", false), "error[col 3]: unexpected character", "bad char span");
+        assertErr(() -> Evaluator.evaluate("1 2", false), "error[col 3]: unexpected trailing token", "trailing number");
+        assertErr(() -> Evaluator.evaluate("(1 + 2", false), "error[col 1]: expected closing ')'", "unclosed paren");
+        assertErr(() -> Evaluator.evaluate("sqrt(1", false), "error[col 5]: expected closing ')'", "unclosed call");
+        assertErr(() -> Evaluator.evaluate("1 + * 2", false), "error[col 5]: unexpected token", "unexpected op span");
+        assertErr(() -> Evaluator.evaluate("", false), "error[col 1]: unexpected end of expression", "empty expression");
+        assertErr(() -> Evaluator.evaluate("10 / 0", false), "error[col 4]: division by zero", "div zero span");
+        assertErr(() -> Evaluator.evaluate("10 % 0", false), "error[col 4]: modulo by zero", "mod zero span");
+        assertErr(() -> Evaluator.evaluate("foo", false), "error[col 1]: unknown identifier 'foo'", "unknown constant");
+        assertErr(() -> Evaluator.evaluate("sqrt(1, 2)", false), "expects 1 argument", "unary arity");
+        assertErr(() -> Evaluator.evaluate("min(1)", false), "expects 2 arguments", "binary arity");
+        assertErr(() -> Evaluator.evaluate("ln(0)", false), "logarithm of zero", "ln(0)");
+        assertErr(() -> Evaluator.evaluate("log10(0)", false), "logarithm of zero", "log10(0)");
+        assertErr(() -> Evaluator.evaluate("0 ^ -1", false), "zero raised to non-positive", "0^-1");
+        assertErr(() -> Evaluator.evaluate("0 ^ i", false), "zero raised to non-positive or imaginary", "0^i");
+        assertErr(() -> Evaluator.evaluate("ceil(i)", false), "ceil requires real operand", "ceil(i)");
+        assertErr(() -> Evaluator.evaluate("round(i)", false), "round requires real operand", "round(i)");
+        assertErr(() -> Evaluator.evaluate("min(i, 1)", false), "min requires real operand", "min(i,1)");
+        assertErr(() -> Evaluator.evaluate("max(1, i)", false), "max requires real operand", "max(1,i)");
+        assertErr(() -> Evaluator.evaluate("atan(i)", false), "logarithm of zero", "atan(i) pole");
+        assertErr(() -> Evaluator.evaluate("1e309 + 1e309", false), "error: result is not finite", "overflow");
+
+        assertEq(2, Cli.run(new String[0]), "missing arg exits 2");
+        assertEq(2, Cli.run(new String[] {"--precision"}), "missing precision exits 2");
+        assertEq(2, Cli.run(new String[] {"--precision", "abc", "1"}), "non-numeric precision exits 2");
+        assertEq(2, Cli.run(new String[] {"--bogus", "1"}), "unknown flag exits 2");
+        assertEq(1, Cli.run(new String[] {"1 + @"}), "invalid char exits 1");
+        assertEq(0, Cli.run(new String[] {"-2", "+", "5"}), "leading negative without --");
+        assertEq(0, Cli.run(new String[] {"--", "-2 + 5"}), "double dash exits 0");
+        assertEq(0, Cli.run(new String[] {"-h"}), "short help exits 0");
+        assertEq(0, Cli.run(new String[] {"-V"}), "short version exits 0");
+        assertEq(0, Cli.run(new String[] {"--json", "--precision", "2", "3 + 4i"}), "json with precision exits 0");
 
         System.out.println("ok (" + passed + " assertions)");
     }
 }
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/CalcException.java</b> <code>(added, +0.7kB: -0 +29)</code></summary>

```diff
@@ -1,0 +1,29 @@
+package calcus;
+
+/**
+ * Exception raised for lexical, syntax, arity, domain, or arithmetic errors.
+ */
+public final class CalcException extends RuntimeException {
+    private static final long serialVersionUID = 1L;
+    private final Integer col;
+
+    public CalcException(String message) {
+        this(message, null);
+    }
+
+    public CalcException(String message, Integer col) {
+        super(message);
+        this.col = col;
+    }
+
+    /**
+     * Format this exception using canonical `calcus` diagnostic syntax.
+     *
+     * @return Formatted diagnostic line without trailing newline.
+     */
+    public String format() {
+        return col != null
+            ? "error[col " + col + "]: " + getMessage()
+            : "error: " + getMessage();
+    }
+}
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Cli.java</b> <code>(added, +3.7kB: -0 +117)</code></summary>

```diff
@@ -1,0 +1,117 @@
+package calcus;
+
+import java.util.ArrayList;
+import java.util.List;
+
+/**
+ * Command-line option parsing and dispatch for `calcus`.
+ */
+public final class Cli {
+    public static final String VERSION = "1.0.0";
+
+    private static final String USAGE = """
+        usage: calcus [OPTIONS] [--] <EXPR>...
+
+        options:
+          --deg              Use degrees for real trig inputs and inverse trig outputs
+          --precision <N>    Decimal precision in 0..=15 (default: 9)
+          --json             Emit a single-line JSON result object
+          --help, -h         Print this help message and exit
+          --version, -V      Print version information and exit
+        """;
+
+    private Cli() {}
+
+    public static int run(String[] args) {
+        boolean deg = false;
+        boolean json = false;
+        int precision = Formatter.DEFAULT_PRECISION;
+        boolean endOfOptions = false;
+        List<String> exprParts = new ArrayList<>();
+
+        for (int i = 0; i < args.length; i++) {
+            String arg = args[i];
+            if (!endOfOptions && arg.equals("--")) {
+                endOfOptions = true;
+                continue;
+            }
+            if (!endOfOptions && isFlag(arg)) {
+                if (arg.equals("--help") || arg.equals("-h")) {
+                    System.out.print(USAGE);
+                    return 0;
+                }
+                if (arg.equals("--version") || arg.equals("-V")) {
+                    System.out.println("calcus " + VERSION);
+                    return 0;
+                }
+                if (arg.equals("--deg")) {
+                    deg = true;
+                    continue;
+                }
+                if (arg.equals("--json")) {
+                    json = true;
+                    continue;
+                }
+                if (arg.equals("--precision")) {
+                    if (i + 1 >= args.length) {
+                        System.err.println("error: --precision requires an integer in 0..=15");
+                        return 2;
+                    }
+                    Integer parsed = parsePrecision(args[++i]);
+                    if (parsed == null) {
+                        System.err.println("error: invalid precision value (expected integer in 0..=15)");
+                        return 2;
+                    }
+                    precision = parsed;
+                    continue;
+                }
+                System.err.println("error: unknown option '" + arg + "'");
+                return 2;
+            }
+            exprParts.add(arg);
+        }
+
+        if (exprParts.isEmpty()) {
+            System.err.print(USAGE);
+            return 2;
+        }
+
+        String expr = String.join(" ", exprParts);
+        try {
+            Complex value = Evaluator.evaluate(expr, deg);
+            String out = json
+                ? Formatter.formatJson(expr, value, precision)
+                : Formatter.formatComplex(value, precision);
+            System.out.println(out);
+            return 0;
+        } catch (CalcException e) {
+            System.err.println(e.format());
+            return 1;
+        }
+    }
+
+    private static boolean isFlag(String arg) {
+        if (!arg.startsWith("-") || arg.equals("-")) {
+            return false;
+        }
+        char second = arg.charAt(1);
+        return !Character.isDigit(second) && second != '.';
+    }
+
+    private static Integer parsePrecision(String raw) {
+        if (raw.isEmpty()) {
+            return null;
+        }
+        for (int i = 0; i < raw.length(); i++) {
+            if (!Character.isDigit(raw.charAt(i))) {
+                return null;
+            }
+        }
+        try {
+            int n = Integer.parseInt(raw);
+            return (n >= 0 && n <= 15) ? n : null;
+        } catch (NumberFormatException e) {
+            return null;
+        }
+    }
+}
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Complex.java</b> <code>(added, +6kB: -0 +211)</code></summary>

```diff
@@ -1,0 +1,211 @@
+package calcus;
+
+/**
+ * Immutable IEEE-754 binary64 complex number value with principal branch ops.
+ *
+ * @param re Real component.
+ * @param im Imaginary component.
+ */
+public record Complex(double re, double im) {
+    public static final double ZERO_EPSILON = 1e-12;
+    private static final double LN_10 = Math.log(10.0);
+
+    public static double normalizeZero(double value) {
+        return value == 0.0 ? 0.0 : value;
+    }
+
+    public static Complex real(double re) {
+        return new Complex(normalizeZero(re), 0.0);
+    }
+
+    public static Complex imag(double im) {
+        return new Complex(0.0, normalizeZero(im));
+    }
+
+    public Complex add(Complex other) {
+        return new Complex(re + other.re, im + other.im);
+    }
+
+    public Complex sub(Complex other) {
+        return new Complex(re - other.re, im - other.im);
+    }
+
+    public Complex neg() {
+        return new Complex(-re, -im);
+    }
+
+    public Complex mul(Complex other) {
+        return new Complex(re * other.re - im * other.im, re * other.im + im * other.re);
+    }
+
+    /** Overflow-safe complex division using Smith's scaling formula. */
+    public Complex div(Complex other, int col) {
+        if (other.re == 0.0 && other.im == 0.0) {
+            throw new CalcException("division by zero", col);
+        }
+        double a = re;
+        double b = im;
+        double c = other.re;
+        double d = other.im;
+        if (Math.abs(c) >= Math.abs(d)) {
+            double r = d / c;
+            double den = c + d * r;
+            return new Complex((a + b * r) / den, (b - a * r) / den);
+        }
+        double r = c / d;
+        double den = d + c * r;
+        return new Complex((a * r + b) / den, (b * r - a) / den);
+    }
+
+    public Complex conj() {
+        return new Complex(re, -im);
+    }
+
+    public double modulus() {
+        return Math.hypot(re, im);
+    }
+
+    public double arg() {
+        return Math.atan2(normalizeZero(im), normalizeZero(re));
+    }
+
+    public boolean isFinite() {
+        return Double.isFinite(re) && Double.isFinite(im);
+    }
+
+    public boolean isReal() {
+        return Math.abs(im) < ZERO_EPSILON;
+    }
+
+    public double requireReal(String context, int col) {
+        if (!isReal()) {
+            throw new CalcException(context + " requires real operand(s)", col);
+        }
+        return normalizeZero(re);
+    }
+
+    public Complex sqrt() {
+        double r0 = normalizeZero(re);
+        double i0 = normalizeZero(im);
+        if (r0 == 0.0 && i0 == 0.0) {
+            return real(0.0);
+        }
+        double r = Math.hypot(r0, i0);
+        if (r0 >= 0.0) {
+            double u = Math.sqrt((r + r0) * 0.5);
+            return new Complex(u, normalizeZero(i0 / (2.0 * u)));
+        }
+        double v = Math.sqrt((r - r0) * 0.5);
+        if (i0 < 0.0) {
+            v = -v;
+        }
+        return new Complex(Math.abs(i0 / (2.0 * v)), v);
+    }
+
+    public Complex exp() {
+        double scale = Math.exp(re);
+        return new Complex(scale * Math.cos(im), scale * Math.sin(im));
+    }
+
+    public Complex ln(int col) {
+        double r0 = normalizeZero(re);
+        double i0 = normalizeZero(im);
+        double r = Math.hypot(r0, i0);
+        if (r == 0.0) {
+            throw new CalcException("ln domain error: logarithm of zero", col);
+        }
+        return new Complex(Math.log(r), Math.atan2(i0, r0));
+    }
+
+    public Complex log10(int col) {
+        Complex l = ln(col);
+        return new Complex(l.re / LN_10, l.im / LN_10);
+    }
+
+    public Complex pow(Complex exp, int col) {
+        boolean baseZero = re == 0.0 && im == 0.0;
+        boolean expZero = exp.re == 0.0 && exp.im == 0.0;
+        if (baseZero) {
+            if (expZero) {
+                return real(1.0);
+            }
+            if (exp.re < 0.0 || (exp.re == 0.0 && exp.im != 0.0)) {
+                throw new CalcException(
+                    "pow domain error: zero raised to non-positive or imaginary power",
+                    col
+                );
+            }
+            return real(0.0);
+        }
+        if (isReal() && exp.isReal()) {
+            double b = normalizeZero(re);
+            double e = normalizeZero(exp.re);
+            if (b > 0.0 || Math.floor(e) == e) {
+                return real(Math.pow(b, e));
+            }
+        }
+        return ln(col).mul(exp).exp();
+    }
+
+    public Complex sin() {
+        if (isReal()) {
+            return real(Math.sin(re));
+        }
+        return new Complex(Math.sin(re) * Math.cosh(im), Math.cos(re) * Math.sinh(im));
+    }
+
+    public Complex cos() {
+        if (isReal()) {
+            return real(Math.cos(re));
+        }
+        return new Complex(Math.cos(re) * Math.cosh(im), -Math.sin(re) * Math.sinh(im));
+    }
+
+    public Complex tan(int col) {
+        return isReal() ? real(Math.tan(re)) : sin().div(cos(), col);
+    }
+
+    public Complex sinh() {
+        if (isReal()) {
+            return real(Math.sinh(re));
+        }
+        return new Complex(Math.sinh(re) * Math.cos(im), Math.cosh(re) * Math.sin(im));
+    }
+
+    public Complex cosh() {
+        if (isReal()) {
+            return real(Math.cosh(re));
+        }
+        return new Complex(Math.cosh(re) * Math.cos(im), Math.sinh(re) * Math.sin(im));
+    }
+
+    public Complex tanh(int col) {
+        return isReal() ? real(Math.tanh(re)) : sinh().div(cosh(), col);
+    }
+
+    public Complex asin(int col) {
+        if (isReal() && Math.abs(re) <= 1.0) {
+            return real(Math.asin(re));
+        }
+        // asin(z) = -i * ln(i*z + sqrt(1 - z^2))
+        Complex inner = imag(1.0).mul(this).add(real(1.0).sub(mul(this)).sqrt());
+        return imag(-1.0).mul(inner.ln(col));
+    }
+
+    public Complex acos(int col) {
+        if (isReal() && Math.abs(re) <= 1.0) {
+            return real(Math.acos(re));
+        }
+        return real(Math.PI * 0.5).sub(asin(col));
+    }
+
+    public Complex atan(int col) {
+        if (isReal()) {
+            return real(Math.atan(re));
+        }
+        // atan(z) = (i/2) * (ln(1 - i*z) - ln(1 + i*z))
+        Complex iz = imag(1.0).mul(this);
+        Complex one = real(1.0);
+        return imag(0.5).mul(one.sub(iz).ln(col).sub(one.add(iz).ln(col)));
+    }
+}
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Evaluator.java</b> <code>(added, +6kB: -0 +162)</code></summary>

```diff
@@ -1,0 +1,162 @@
+package calcus;
+
+import java.util.ArrayList;
+import java.util.List;
+import java.util.Map;
+
+/**
+ * Tree-walking evaluator with complex arithmetic and a builtin dispatch table.
+ */
+public final class Evaluator {
+    private static final double DEG_TO_RAD = Math.PI / 180.0;
+    private static final double RAD_TO_DEG = 180.0 / Math.PI;
+
+    @FunctionalInterface
+    private interface Builtin {
+        Complex invoke(String name, List<Complex> args, int col);
+    }
+
+    @FunctionalInterface
+    private interface UnaryOp {
+        Complex apply(Complex z, int col);
+    }
+
+    @FunctionalInterface
+    private interface BinaryOp {
+        Complex apply(Complex a, Complex b, int col);
+    }
+
+    private final boolean deg;
+    private final Map<String, Builtin> builtins;
+
+    public Evaluator(boolean deg) {
+        this.deg = deg;
+        this.builtins = Map.ofEntries(
+            Map.entry("sqrt", unary((z, col) -> z.sqrt())),
+            Map.entry("abs", unary((z, col) -> Complex.real(z.modulus()))),
+            Map.entry("conj", unary((z, col) -> z.conj())),
+            Map.entry("re", unary((z, col) -> Complex.real(z.re()))),
+            Map.entry("im", unary((z, col) -> Complex.real(z.im()))),
+            Map.entry("arg", unary((z, col) -> Complex.real(scaleAngleOut(z.arg())))),
+            Map.entry("exp", unary((z, col) -> z.exp())),
+            Map.entry("ln", unary(Complex::ln)),
+            Map.entry("log10", unary(Complex::log10)),
+            Map.entry("floor", unary((z, col) -> Complex.real(Math.floor(z.requireReal("floor", col))))),
+            Map.entry("ceil", unary((z, col) -> Complex.real(Math.ceil(z.requireReal("ceil", col))))),
+            Map.entry("round", unary((z, col) -> {
+                double x = z.requireReal("round", col);
+                return Complex.real(Math.copySign(Math.floor(Math.abs(x) + 0.5), x));
+            })),
+            Map.entry("sin", unary((z, col) -> scaleAngleIn(z).sin())),
+            Map.entry("cos", unary((z, col) -> scaleAngleIn(z).cos())),
+            Map.entry("tan", unary((z, col) -> scaleAngleIn(z).tan(col))),
+            Map.entry("asin", unary((z, col) -> scaleComplexAngleOut(z.asin(col)))),
+            Map.entry("acos", unary((z, col) -> scaleComplexAngleOut(z.acos(col)))),
+            Map.entry("atan", unary((z, col) -> scaleComplexAngleOut(z.atan(col)))),
+            Map.entry("sinh", unary((z, col) -> z.sinh())),
+            Map.entry("cosh", unary((z, col) -> z.cosh())),
+            Map.entry("tanh", unary(Complex::tanh)),
+            Map.entry("min", binary((a, b, col) -> Complex.real(Math.min(
+                a.requireReal("min", col), b.requireReal("min", col)
+            )))),
+            Map.entry("max", binary((a, b, col) -> Complex.real(Math.max(
+                a.requireReal("max", col), b.requireReal("max", col)
+            )))),
+            Map.entry("pow", binary(Complex::pow)),
+            Map.entry("atan2", binary((y, x, col) -> Complex.real(
+                scaleAngleOut(Math.atan2(y.requireReal("atan2", col), x.requireReal("atan2", col)))
+            )))
+        );
+    }
+
+    public static Complex evaluate(String input, boolean deg) {
+        Expr ast = new Parser(Lexer.tokenize(input)).parse();
+        Complex result = new Evaluator(deg).eval(ast);
+        if (!result.isFinite()) {
+            throw new CalcException("result is not finite");
+        }
+        return result;
+    }
+
+    public Complex eval(Expr node) {
+        return switch (node) {
+            case Expr.NumberExpr n -> n.value();
+            case Expr.ConstExpr c -> switch (c.name()) {
+                case "pi" -> Complex.real(Math.PI);
+                case "e" -> Complex.real(Math.E);
+                case "tau" -> Complex.real(Math.PI * 2.0);
+                case "i" -> Complex.imag(1.0);
+                default -> throw new CalcException("unknown identifier '" + c.name() + "'", c.col());
+            };
+            case Expr.UnaryExpr u -> u.op() == '-' ? eval(u.operand()).neg() : eval(u.operand());
+            case Expr.BinaryExpr b -> evalBinary(b);
+            case Expr.CallExpr call -> evalCall(call);
+        };
+    }
+
+    private Complex evalBinary(Expr.BinaryExpr b) {
+        Complex left = eval(b.left());
+        Complex right = eval(b.right());
+        return switch (b.op()) {
+            case '+' -> left.add(right);
+            case '-' -> left.sub(right);
+            case '*' -> left.mul(right);
+            case '/' -> left.div(right, b.col());
+            case '%' -> {
+                double l = left.requireReal("operator '%'", b.col());
+                double r = right.requireReal("operator '%'", b.col());
+                if (r == 0.0) {
+                    throw new CalcException("modulo by zero", b.col());
+                }
+                yield Complex.real(l % r);
+            }
+            case '^' -> left.pow(right, b.col());
+            default -> throw new CalcException("unknown operator '" + b.op() + "'", b.col());
+        };
+    }
+
+    private Complex evalCall(Expr.CallExpr call) {
+        List<Complex> args = new ArrayList<>(call.args().size());
+        for (Expr arg : call.args()) {
+            args.add(eval(arg));
+        }
+        Builtin fn = builtins.get(call.name());
+        if (fn == null) {
+            throw new CalcException(
+                "unknown function '" + call.name() + "' (called with " + args.size() + " arg(s))",
+                call.col()
+            );
+        }
+        return fn.invoke(call.name(), args, call.col());
+    }
+
+    private static Builtin unary(UnaryOp op) {
+        return (name, args, col) -> {
+            if (args.size() != 1) {
+                throw new CalcException("function '" + name + "' expects 1 argument", col);
+            }
+            return op.apply(args.get(0), col);
+        };
+    }
+
+    private static Builtin binary(BinaryOp op) {
+        return (name, args, col) -> {
+            if (args.size() != 2) {
+                throw new CalcException("function '" + name + "' expects 2 arguments", col);
+            }
+            return op.apply(args.get(0), args.get(1), col);
+        };
+    }
+
+    private Complex scaleAngleIn(Complex angle) {
+        return (deg && angle.isReal()) ? Complex.real(angle.re() * DEG_TO_RAD) : angle;
+    }
+
+    private double scaleAngleOut(double radians) {
+        return deg ? radians * RAD_TO_DEG : radians;
+    }
+
+    private Complex scaleComplexAngleOut(Complex radians) {
+        return (deg && radians.isReal()) ? Complex.real(radians.re() * RAD_TO_DEG) : radians;
+    }
+}
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Expr.java</b> <code>(added, +0.6kB: -0 +24)</code></summary>

```diff
@@ -1,0 +1,24 @@
+package calcus;
+
+import java.util.List;
+
+/**
+ * Sealed AST hierarchy representing parsed `calcus` expressions.
+ */
+public sealed interface Expr permits
+    Expr.NumberExpr,
+    Expr.ConstExpr,
+    Expr.UnaryExpr,
+    Expr.BinaryExpr,
+    Expr.CallExpr {
+
+    record NumberExpr(Complex value) implements Expr {}
+
+    record ConstExpr(String name, int col) implements Expr {}
+
+    record UnaryExpr(char op, Expr operand, int col) implements Expr {}
+
+    record BinaryExpr(char op, Expr left, Expr right, int col) implements Expr {}
+
+    record CallExpr(String name, List<Expr> args, int col) implements Expr {}
+}
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Formatter.java</b> <code>(added, +4kB: -0 +119)</code></summary>

```diff
@@ -1,0 +1,119 @@
+package calcus;
+
+import java.util.Locale;
+
+/**
+ * Canonical real, complex, and RFC 8259 JSON formatting routines.
+ */
+public final class Formatter {
+    public static final int DEFAULT_PRECISION = 9;
+
+    private Formatter() {}
+
+    public static double snapZero(double value) {
+        return Math.abs(value) < Complex.ZERO_EPSILON ? 0.0 : value;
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
+    public static String formatReal(double value, int precision) {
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
+    public static String formatComplex(Complex value, int precision) {
+        if (!value.isFinite()) {
+            throw new CalcException("result is not finite");
+        }
+        double re = snapZero(value.re());
+        double im = snapZero(value.im());
+        if (im == 0.0) {
+            return formatReal(re, precision);
+        }
+        if (re == 0.0) {
+            if (Math.abs(im - 1.0) < Complex.ZERO_EPSILON) {
+                return "i";
+            }
+            if (Math.abs(im + 1.0) < Complex.ZERO_EPSILON) {
+                return "-i";
+            }
+            return formatReal(im, precision) + "i";
+        }
+        String sign = im > 0.0 ? "+" : "-";
+        double absIm = Math.abs(im);
+        String mag = Math.abs(absIm - 1.0) < Complex.ZERO_EPSILON ? "i" : formatReal(absIm, precision) + "i";
+        return formatReal(re, precision) + " " + sign + " " + mag;
+    }
+
+    public static String escapeJson(String text) {
+        StringBuilder sb = new StringBuilder(text.length());
+        for (int i = 0; i < text.length(); i++) {
+            char ch = text.charAt(i);
+            switch (ch) {
+                case '"' -> sb.append("\\\"");
+                case '\\' -> sb.append("\\\\");
+                case '\b' -> sb.append("\\b");
+                case '\f' -> sb.append("\\f");
+                case '\n' -> sb.append("\\n");
+                case '\r' -> sb.append("\\r");
+                case '\t' -> sb.append("\\t");
+                default -> {
+                    if (ch < 0x20) {
+                        sb.append(String.format(Locale.ROOT, "\\u%04x", (int) ch));
+                    } else {
+                        sb.append(ch);
+                    }
+                }
+            }
+        }
+        return sb.toString();
+    }
+
+    public static String formatJson(String expr, Complex value, int precision) {
+        return "{\"expr\":\"" + escapeJson(expr)
+            + "\",\"real\":" + formatReal(value.re(), precision)
+            + ",\"imag\":" + formatReal(value.im(), precision)
+            + ",\"formatted\":\"" + escapeJson(formatComplex(value, precision))
+            + "\"}";
+    }
+}
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Lexer.java</b> <code>(added, +3.5kB: -0 +95)</code></summary>

```diff
@@ -1,0 +1,95 @@
+package calcus;
+
+import java.util.ArrayList;
+import java.util.List;
+
+/**
+ * Tokenizer producing {@link Token} instances with 1-based column spans.
+ */
+public final class Lexer {
+    private Lexer() {}
+
+    public static List<Token> tokenize(String input) {
+        List<Token> tokens = new ArrayList<>();
+        int n = input.length();
+        int i = 0;
+
+        while (i < n) {
+            char ch = input.charAt(i);
+            int col = i + 1;
+            if (ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r') {
+                i++;
+                continue;
+            }
+            TokenKind single = switch (ch) {
+                case '+' -> TokenKind.PLUS;
+                case '-' -> TokenKind.MINUS;
+                case '*' -> TokenKind.STAR;
+                case '/' -> TokenKind.SLASH;
+                case '%' -> TokenKind.PERCENT;
+                case '^' -> TokenKind.CARET;
+                case '(' -> TokenKind.LPAREN;
+                case ')' -> TokenKind.RPAREN;
+                case ',' -> TokenKind.COMMA;
+                default -> null;
+            };
+            if (single != null) {
+                tokens.add(new Token(single, col, String.valueOf(ch), 0.0));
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
+                    throw new CalcException("invalid number literal near '" + ch + "'", col);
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
+                boolean isImag = i < n
+                    && input.charAt(i) == 'i'
+                    && (i + 1 >= n || !(Character.isLetterOrDigit(input.charAt(i + 1)) || input.charAt(i + 1) == '_'));
+                if (isImag) {
+                    tokens.add(new Token(TokenKind.IMAGINARY, col, raw + "i", Double.parseDouble(raw)));
+                    i++;
+                } else {
+                    tokens.add(new Token(TokenKind.NUMBER, col, raw, Double.parseDouble(raw)));
+                }
+                continue;
+            }
+            if (Character.isLetter(ch) || ch == '_') {
+                int start = i++;
+                while (i < n && (Character.isLetterOrDigit(input.charAt(i)) || input.charAt(i) == '_')) {
+                    i++;
+                }
+                tokens.add(new Token(TokenKind.IDENT, col, input.substring(start, i), 0.0));
+                continue;
+            }
+            throw new CalcException("unexpected character '" + ch + "'", col);
+        }
+
+        tokens.add(new Token(TokenKind.EOF, n + 1, "", 0.0));
+        return tokens;
+    }
+}
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Parser.java</b> <code>(added, +3.7kB: -0 +120)</code></summary>

```diff
@@ -1,0 +1,120 @@
+package calcus;
+
+import java.util.ArrayList;
+import java.util.List;
+
+/**
+ * Recursive-descent parser building an {@link Expr} AST with right-associative `^`.
+ */
+public final class Parser {
+    private final List<Token> tokens;
+    private int pos = 0;
+
+    public Parser(List<Token> tokens) {
+        this.tokens = tokens;
+    }
+
+    private Token peek() {
+        return tokens.get(pos);
+    }
+
+    private Token advance() {
+        return tokens.get(pos++);
+    }
+
+    public Expr parse() {
+        Expr node = parseExpr();
+        Token tok = peek();
+        if (tok.kind() != TokenKind.EOF) {
+            throw new CalcException("unexpected trailing token", tok.col());
+        }
+        return node;
+    }
+
+    private Expr parseExpr() {
+        Expr left = parseTerm();
+        while (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
+            Token op = advance();
+            left = new Expr.BinaryExpr(op.lexeme().charAt(0), left, parseTerm(), op.col());
+        }
+        return left;
+    }
+
+    private Expr parseTerm() {
+        Expr left = parseUnary();
+        while (peek().kind() == TokenKind.STAR
+            || peek().kind() == TokenKind.SLASH
+            || peek().kind() == TokenKind.PERCENT) {
+            Token op = advance();
+            left = new Expr.BinaryExpr(op.lexeme().charAt(0), left, parseUnary(), op.col());
+        }
+        return left;
+    }
+
+    private Expr parseUnary() {
+        if (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
+            Token op = advance();
+            return new Expr.UnaryExpr(op.lexeme().charAt(0), parseUnary(), op.col());
+        }
+        return parsePower();
+    }
+
+    private Expr parsePower() {
+        Expr base = parsePrimary();
+        if (peek().kind() == TokenKind.CARET) {
+            Token op = advance();
+            // Right-associative and allows signed exponents such as `10 ^ -7`.
+            return new Expr.BinaryExpr('^', base, parseUnary(), op.col());
+        }
+        return base;
+    }
+
+    private Expr parsePrimary() {
+        Token tok = peek();
+        if (tok.kind() == TokenKind.NUMBER) {
+            advance();
+            return new Expr.NumberExpr(Complex.real(tok.value()));
+        }
+        if (tok.kind() == TokenKind.IMAGINARY) {
+            advance();
+            return new Expr.NumberExpr(Complex.imag(tok.value()));
+        }
+        if (tok.kind() == TokenKind.IDENT) {
+            advance();
+            if (peek().kind() == TokenKind.LPAREN) {
+                return parseCall(tok);
+            }
+            return new Expr.ConstExpr(tok.lexeme(), tok.col());
+        }
+        if (tok.kind() == TokenKind.LPAREN) {
+            Token open = advance();
+            Expr inner = parseExpr();
+            if (peek().kind() != TokenKind.RPAREN) {
+                throw new CalcException("expected closing ')'", open.col());
+            }
+            advance();
+            return inner;
+        }
+        if (tok.kind() == TokenKind.EOF) {
+            throw new CalcException("unexpected end of expression", tok.col());
+        }
+        throw new CalcException("unexpected token", tok.col());
+    }
+
+    private Expr.CallExpr parseCall(Token ident) {
+        Token open = advance();
+        List<Expr> args = new ArrayList<>();
+        if (peek().kind() != TokenKind.RPAREN) {
+            args.add(parseExpr());
+            while (peek().kind() == TokenKind.COMMA) {
+                advance();
+                args.add(parseExpr());
+            }
+        }
+        if (peek().kind() != TokenKind.RPAREN) {
+            throw new CalcException("expected closing ')'", open.col());
+        }
+        advance();
+        return new Expr.CallExpr(ident.lexeme(), args, ident.col());
+    }
+}
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/Token.java</b> <code>(added, +342B: -0 +11)</code></summary>

```diff
@@ -1,0 +1,11 @@
+package calcus;
+
+/**
+ * Immutable lexical token with a 1-based byte-column span start.
+ *
+ * @param kind Token kind.
+ * @param col 1-based starting column.
+ * @param lexeme Original lexeme text.
+ * @param value Parsed numeric value for number/imaginary tokens.
+ */
+public record Token(TokenKind kind, int col, String lexeme, double value) {}
```

</details>

<details open>
<summary><b>calcus/java/src/main/java/calcus/TokenKind.java</b> <code>(added, +248B: -0 +20)</code></summary>

```diff
@@ -1,0 +1,20 @@
+package calcus;
+
+/**
+ * Lexical token kinds produced by {@link Lexer}.
+ */
+public enum TokenKind {
+    NUMBER,
+    IMAGINARY,
+    IDENT,
+    PLUS,
+    MINUS,
+    STAR,
+    SLASH,
+    PERCENT,
+    CARET,
+    LPAREN,
+    RPAREN,
+    COMMA,
+    EOF
+}
```

</details>
