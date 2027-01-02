package calcus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Stage 4 command-line calculator replacing scalar doubles with an immutable
 * {@link Complex} value model supporting imaginary literals and branch cuts.
 */
public final class Main {
    private static final double ZERO_EPSILON = 1e-12;
    private static final int DEFAULT_PRECISION = 9;
    private static final double LN_10 = Math.log(10.0);

    private Main() {}

    enum TokenKind {
        NUMBER,
        IMAGINARY,
        IDENT,
        PLUS,
        MINUS,
        STAR,
        SLASH,
        PERCENT,
        CARET,
        LPAREN,
        RPAREN,
        COMMA,
        EOF
    }

    record Token(TokenKind kind, int col, String lexeme, double value) {}

    private static double normalizeZero(double value) {
        return value == 0.0 ? 0.0 : value;
    }

    /**
     * Immutable IEEE-754 binary64 complex number with principal branch ops.
     */
    record Complex(double re, double im) {
        static Complex real(double re) {
            return new Complex(normalizeZero(re), 0.0);
        }

        static Complex imag(double im) {
            return new Complex(0.0, normalizeZero(im));
        }

        Complex add(Complex other) {
            return new Complex(re + other.re, im + other.im);
        }

        Complex sub(Complex other) {
            return new Complex(re - other.re, im - other.im);
        }

        Complex neg() {
            return new Complex(-re, -im);
        }

        Complex mul(Complex other) {
            return new Complex(re * other.re - im * other.im, re * other.im + im * other.re);
        }

        /** Overflow-safe complex division using Smith's scaling formula. */
        Complex div(Complex other, int col) {
            if (other.re == 0.0 && other.im == 0.0) {
                throw new CalcException("division by zero", col);
            }
            double a = re;
            double b = im;
            double c = other.re;
            double d = other.im;
            if (Math.abs(c) >= Math.abs(d)) {
                double r = d / c;
                double den = c + d * r;
                return new Complex((a + b * r) / den, (b - a * r) / den);
            }
            double r = c / d;
            double den = d + c * r;
            return new Complex((a * r + b) / den, (b * r - a) / den);
        }

        Complex conj() {
            return new Complex(re, -im);
        }

        double modulus() {
            return Math.hypot(re, im);
        }

        double arg() {
            return Math.atan2(normalizeZero(im), normalizeZero(re));
        }

        boolean isFinite() {
            return Double.isFinite(re) && Double.isFinite(im);
        }

        boolean isReal() {
            return Math.abs(im) < ZERO_EPSILON;
        }

        double requireReal(String context, int col) {
            if (!isReal()) {
                throw new CalcException(context + " requires real operand(s)", col);
            }
            return normalizeZero(re);
        }

        Complex sqrt() {
            double r0 = normalizeZero(re);
            double i0 = normalizeZero(im);
            if (r0 == 0.0 && i0 == 0.0) {
                return real(0.0);
            }
            double r = Math.hypot(r0, i0);
            if (r0 >= 0.0) {
                double u = Math.sqrt((r + r0) * 0.5);
                return new Complex(u, normalizeZero(i0 / (2.0 * u)));
            }
            double v = Math.sqrt((r - r0) * 0.5);
            if (i0 < 0.0) {
                v = -v;
            }
            return new Complex(Math.abs(i0 / (2.0 * v)), v);
        }

        Complex exp() {
            double scale = Math.exp(re);
            return new Complex(scale * Math.cos(im), scale * Math.sin(im));
        }

        Complex ln(int col) {
            double r0 = normalizeZero(re);
            double i0 = normalizeZero(im);
            double r = Math.hypot(r0, i0);
            if (r == 0.0) {
                throw new CalcException("ln domain error: logarithm of zero", col);
            }
            return new Complex(Math.log(r), Math.atan2(i0, r0));
        }

        Complex log10(int col) {
            Complex l = ln(col);
            return new Complex(l.re / LN_10, l.im / LN_10);
        }

        Complex pow(Complex exp, int col) {
            boolean baseZero = re == 0.0 && im == 0.0;
            boolean expZero = exp.re == 0.0 && exp.im == 0.0;
            if (baseZero) {
                if (expZero) {
                    return real(1.0);
                }
                if (exp.re < 0.0 || (exp.re == 0.0 && exp.im != 0.0)) {
                    throw new CalcException(
                        "pow domain error: zero raised to non-positive or imaginary power",
                        col
                    );
                }
                return real(0.0);
            }
            if (isReal() && exp.isReal()) {
                double b = normalizeZero(re);
                double e = normalizeZero(exp.re);
                if (b > 0.0 || Math.floor(e) == e) {
                    return real(Math.pow(b, e));
                }
            }
            return ln(col).mul(exp).exp();
        }
    }

    sealed interface Expr permits NumberExpr, ConstExpr, UnaryExpr, BinaryExpr, CallExpr {}

    record NumberExpr(Complex value) implements Expr {}

    record ConstExpr(String name, int col) implements Expr {}

    record UnaryExpr(char op, Expr operand, int col) implements Expr {}

    record BinaryExpr(char op, Expr left, Expr right, int col) implements Expr {}

    record CallExpr(String name, List<Expr> args, int col) implements Expr {}

    static final class CalcException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        private final Integer col;

        CalcException(String message) {
            this(message, null);
        }

        CalcException(String message, Integer col) {
            super(message);
            this.col = col;
        }

        String format() {
            return col != null
                ? "error[col " + col + "]: " + getMessage()
                : "error: " + getMessage();
        }
    }

    static List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        int n = input.length();
        int i = 0;

        while (i < n) {
            char ch = input.charAt(i);
            int col = i + 1;
            if (ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r') {
                i++;
                continue;
            }
            TokenKind single = switch (ch) {
                case '+' -> TokenKind.PLUS;
                case '-' -> TokenKind.MINUS;
                case '*' -> TokenKind.STAR;
                case '/' -> TokenKind.SLASH;
                case '%' -> TokenKind.PERCENT;
                case '^' -> TokenKind.CARET;
                case '(' -> TokenKind.LPAREN;
                case ')' -> TokenKind.RPAREN;
                case ',' -> TokenKind.COMMA;
                default -> null;
            };
            if (single != null) {
                tokens.add(new Token(single, col, String.valueOf(ch), 0.0));
                i++;
                continue;
            }
            if (Character.isDigit(ch) || ch == '.') {
                int start = i;
                while (i < n && Character.isDigit(input.charAt(i))) {
                    i++;
                }
                if (i < n && input.charAt(i) == '.') {
                    i++;
                    while (i < n && Character.isDigit(input.charAt(i))) {
                        i++;
                    }
                }
                int mantissaEnd = i;
                if (mantissaEnd == start || (mantissaEnd == start + 1 && ch == '.')) {
                    throw new CalcException("invalid number literal near '" + ch + "'", col);
                }
                if (i < n && (input.charAt(i) == 'e' || input.charAt(i) == 'E')) {
                    int expStart = i++;
                    if (i < n && (input.charAt(i) == '+' || input.charAt(i) == '-')) {
                        i++;
                    }
                    int digitsStart = i;
                    while (i < n && Character.isDigit(input.charAt(i))) {
                        i++;
                    }
                    if (i == digitsStart) {
                        i = expStart;
                    }
                }
                String raw = input.substring(start, i);
                boolean isImag = i < n
                    && input.charAt(i) == 'i'
                    && (i + 1 >= n || !(Character.isLetterOrDigit(input.charAt(i + 1)) || input.charAt(i + 1) == '_'));
                if (isImag) {
                    tokens.add(new Token(TokenKind.IMAGINARY, col, raw + "i", Double.parseDouble(raw)));
                    i++;
                } else {
                    tokens.add(new Token(TokenKind.NUMBER, col, raw, Double.parseDouble(raw)));
                }
                continue;
            }
            if (Character.isLetter(ch) || ch == '_') {
                int start = i++;
                while (i < n && (Character.isLetterOrDigit(input.charAt(i)) || input.charAt(i) == '_')) {
                    i++;
                }
                String ident = input.substring(start, i);
                tokens.add(new Token(TokenKind.IDENT, col, ident, 0.0));
                continue;
            }
            throw new CalcException("unexpected character '" + ch + "'", col);
        }

        tokens.add(new Token(TokenKind.EOF, n + 1, "", 0.0));
        return tokens;
    }

    private static final class Parser {
        private final List<Token> tokens;
        private int pos = 0;

        Parser(List<Token> tokens) {
            this.tokens = tokens;
        }

        private Token peek() {
            return tokens.get(pos);
        }

        private Token advance() {
            return tokens.get(pos++);
        }

        Expr parse() {
            Expr node = parseExpr();
            Token tok = peek();
            if (tok.kind() != TokenKind.EOF) {
                throw new CalcException("unexpected trailing token", tok.col());
            }
            return node;
        }

        private Expr parseExpr() {
            Expr left = parseTerm();
            while (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
                Token op = advance();
                left = new BinaryExpr(op.lexeme().charAt(0), left, parseTerm(), op.col());
            }
            return left;
        }

        private Expr parseTerm() {
            Expr left = parseUnary();
            while (peek().kind() == TokenKind.STAR
                || peek().kind() == TokenKind.SLASH
                || peek().kind() == TokenKind.PERCENT) {
                Token op = advance();
                left = new BinaryExpr(op.lexeme().charAt(0), left, parseUnary(), op.col());
            }
            return left;
        }

        private Expr parseUnary() {
            if (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
                Token op = advance();
                return new UnaryExpr(op.lexeme().charAt(0), parseUnary(), op.col());
            }
            return parsePower();
        }

        private Expr parsePower() {
            Expr base = parsePrimary();
            if (peek().kind() == TokenKind.CARET) {
                Token op = advance();
                // Right-associative and allows signed exponents such as `10 ^ -7`.
                return new BinaryExpr('^', base, parseUnary(), op.col());
            }
            return base;
        }

        private Expr parsePrimary() {
            Token tok = peek();
            if (tok.kind() == TokenKind.NUMBER) {
                advance();
                return new NumberExpr(Complex.real(tok.value()));
            }
            if (tok.kind() == TokenKind.IMAGINARY) {
                advance();
                return new NumberExpr(Complex.imag(tok.value()));
            }
            if (tok.kind() == TokenKind.IDENT) {
                advance();
                if (peek().kind() == TokenKind.LPAREN) {
                    return parseCall(tok);
                }
                return new ConstExpr(tok.lexeme(), tok.col());
            }
            if (tok.kind() == TokenKind.LPAREN) {
                Token open = advance();
                Expr inner = parseExpr();
                if (peek().kind() != TokenKind.RPAREN) {
                    throw new CalcException("expected closing ')'", open.col());
                }
                advance();
                return inner;
            }
            if (tok.kind() == TokenKind.EOF) {
                throw new CalcException("unexpected end of expression", tok.col());
            }
            throw new CalcException("unexpected token", tok.col());
        }

        private CallExpr parseCall(Token ident) {
            Token open = advance();
            List<Expr> args = new ArrayList<>();
            if (peek().kind() != TokenKind.RPAREN) {
                args.add(parseExpr());
                while (peek().kind() == TokenKind.COMMA) {
                    advance();
                    args.add(parseExpr());
                }
            }
            if (peek().kind() != TokenKind.RPAREN) {
                throw new CalcException("expected closing ')'", open.col());
            }
            advance();
            return new CallExpr(ident.lexeme(), args, ident.col());
        }
    }

    /**
     * Evaluate an AST node to a complex IEEE-754 value.
     *
     * @param node Parsed expression node.
     * @return Complex evaluation result.
     */
    static Complex evalNode(Expr node) {
        return switch (node) {
            case NumberExpr n -> n.value();
            case ConstExpr c -> switch (c.name()) {
                case "pi" -> Complex.real(Math.PI);
                case "e" -> Complex.real(Math.E);
                case "tau" -> Complex.real(Math.PI * 2.0);
                case "i" -> Complex.imag(1.0);
                default -> throw new CalcException("unknown identifier '" + c.name() + "'", c.col());
            };
            case UnaryExpr u -> u.op() == '-' ? evalNode(u.operand()).neg() : evalNode(u.operand());
            case BinaryExpr b -> evalBinary(b);
            case CallExpr call -> evalCall(call);
        };
    }

    private static Complex evalBinary(BinaryExpr b) {
        Complex left = evalNode(b.left());
        Complex right = evalNode(b.right());
        return switch (b.op()) {
            case '+' -> left.add(right);
            case '-' -> left.sub(right);
            case '*' -> left.mul(right);
            case '/' -> left.div(right, b.col());
            case '%' -> {
                double l = left.requireReal("operator '%'", b.col());
                double r = right.requireReal("operator '%'", b.col());
                if (r == 0.0) {
                    throw new CalcException("modulo by zero", b.col());
                }
                yield Complex.real(l % r);
            }
            case '^' -> left.pow(right, b.col());
            default -> throw new CalcException("unknown operator '" + b.op() + "'", b.col());
        };
    }

    private static Complex evalCall(CallExpr call) {
        List<Complex> args = new ArrayList<>(call.args().size());
        for (Expr arg : call.args()) {
            args.add(evalNode(arg));
        }
        return switch (call.name()) {
            case "sqrt" -> {
                requireArity(call, args, 1);
                yield args.get(0).sqrt();
            }
            case "abs" -> {
                requireArity(call, args, 1);
                yield Complex.real(args.get(0).modulus());
            }
            case "conj" -> {
                requireArity(call, args, 1);
                yield args.get(0).conj();
            }
            case "re" -> {
                requireArity(call, args, 1);
                yield Complex.real(args.get(0).re());
            }
            case "im" -> {
                requireArity(call, args, 1);
                yield Complex.real(args.get(0).im());
            }
            case "arg" -> {
                requireArity(call, args, 1);
                yield Complex.real(args.get(0).arg());
            }
            case "exp" -> {
                requireArity(call, args, 1);
                yield args.get(0).exp();
            }
            case "ln" -> {
                requireArity(call, args, 1);
                yield args.get(0).ln(call.col());
            }
            case "log10" -> {
                requireArity(call, args, 1);
                yield args.get(0).log10(call.col());
            }
            case "floor" -> {
                requireArity(call, args, 1);
                yield Complex.real(Math.floor(args.get(0).requireReal("floor", call.col())));
            }
            case "ceil" -> {
                requireArity(call, args, 1);
                yield Complex.real(Math.ceil(args.get(0).requireReal("ceil", call.col())));
            }
            case "round" -> {
                requireArity(call, args, 1);
                double x = args.get(0).requireReal("round", call.col());
                yield Complex.real(Math.copySign(Math.floor(Math.abs(x) + 0.5), x));
            }
            case "min" -> {
                requireArity(call, args, 2);
                yield Complex.real(Math.min(
                    args.get(0).requireReal("min", call.col()),
                    args.get(1).requireReal("min", call.col())
                ));
            }
            case "max" -> {
                requireArity(call, args, 2);
                yield Complex.real(Math.max(
                    args.get(0).requireReal("max", call.col()),
                    args.get(1).requireReal("max", call.col())
                ));
            }
            case "pow" -> {
                requireArity(call, args, 2);
                yield args.get(0).pow(args.get(1), call.col());
            }
            default -> throw new CalcException(
                "unknown function '" + call.name() + "' (called with " + args.size() + " arg(s))",
                call.col()
            );
        };
    }

    private static void requireArity(CallExpr call, List<Complex> args, int expected) {
        if (args.size() != expected) {
            throw new CalcException(
                "function '" + call.name() + "' expects " + expected + " argument(s)",
                call.col()
            );
        }
    }

    static Complex evaluate(String input) {
        Expr ast = new Parser(tokenize(input)).parse();
        Complex result = evalNode(ast);
        if (!result.isFinite()) {
            throw new CalcException("result is not finite");
        }
        return result;
    }

    static double snapZero(double value) {
        return Math.abs(value) < ZERO_EPSILON ? 0.0 : value;
    }

    private static String trimFraction(String text) {
        int dot = text.indexOf('.');
        if (dot < 0) {
            return text;
        }
        int end = text.length();
        while (end > dot + 1 && text.charAt(end - 1) == '0') {
            end--;
        }
        if (end == dot + 1) {
            end = dot;
        }
        return text.substring(0, end);
    }

    static String formatReal(double value, int precision) {
        if (!Double.isFinite(value)) {
            throw new CalcException("result is not finite");
        }
        double snapped = snapZero(value);
        if (snapped == 0.0) {
            return "0";
        }
        double abs = Math.abs(snapped);
        if (abs >= 1e-6 && abs < 1e12) {
            String out = trimFraction(String.format(Locale.ROOT, "%." + precision + "f", snapped));
            return (out.equals("-0") || out.isEmpty()) ? "0" : out;
        }
        String sci = String.format(Locale.ROOT, "%." + precision + "e", snapped);
        int eIdx = sci.indexOf('e');
        String mantissa = trimFraction(sci.substring(0, eIdx));
        String exp = sci.substring(eIdx + 1);
        String sign = "";
        if (exp.startsWith("-")) {
            sign = "-";
            exp = exp.substring(1);
        } else if (exp.startsWith("+")) {
            exp = exp.substring(1);
        }
        int nz = 0;
        while (nz < exp.length() && exp.charAt(nz) == '0') {
            nz++;
        }
        exp = nz == exp.length() ? "0" : exp.substring(nz);
        return mantissa + "e" + sign + exp;
    }

    static String formatComplex(Complex value, int precision) {
        if (!value.isFinite()) {
            throw new CalcException("result is not finite");
        }
        double re = snapZero(value.re());
        double im = snapZero(value.im());
        if (im == 0.0) {
            return formatReal(re, precision);
        }
        if (re == 0.0) {
            if (Math.abs(im - 1.0) < ZERO_EPSILON) {
                return "i";
            }
            if (Math.abs(im + 1.0) < ZERO_EPSILON) {
                return "-i";
            }
            return formatReal(im, precision) + "i";
        }
        String sign = im > 0.0 ? "+" : "-";
        double absIm = Math.abs(im);
        String mag = Math.abs(absIm - 1.0) < ZERO_EPSILON ? "i" : formatReal(absIm, precision) + "i";
        return formatReal(re, precision) + " " + sign + " " + mag;
    }

    static int run(String[] args) {
        List<String> exprParts = new ArrayList<>();
        boolean endOfOptions = false;
        for (String arg : args) {
            if (!endOfOptions && arg.equals("--")) {
                endOfOptions = true;
                continue;
            }
            exprParts.add(arg);
        }
        if (exprParts.isEmpty()) {
            System.err.println("usage: calcus [--] <EXPR>...");
            return 2;
        }
        String expr = String.join(" ", exprParts);
        try {
            Complex value = evaluate(expr);
            System.out.println(formatComplex(value, DEFAULT_PRECISION));
            return 0;
        } catch (CalcException e) {
            System.err.println(e.format());
            return 1;
        }
    }

    public static void main(String[] args) {
        System.exit(run(args));
    }
}
