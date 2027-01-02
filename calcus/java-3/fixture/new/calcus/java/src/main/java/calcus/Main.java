package calcus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Stage 3 command-line calculator introducing an explicit sealed AST,
 * right-associative exponentiation, mathematical constants, and real builtins.
 */
public final class Main {
    private static final double ZERO_EPSILON = 1e-12;
    private static final int DEFAULT_PRECISION = 9;

    private Main() {}

    enum TokenKind {
        NUMBER,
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

    sealed interface Expr permits NumberExpr, ConstExpr, UnaryExpr, BinaryExpr, CallExpr {}

    record NumberExpr(double value) implements Expr {}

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
                tokens.add(new Token(TokenKind.NUMBER, col, raw, Double.parseDouble(raw)));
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
                return new NumberExpr(tok.value());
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
     * Evaluate an AST node to a real IEEE-754 value.
     *
     * @param node Parsed expression node.
     * @return Real evaluation result.
     */
    static double evalNode(Expr node) {
        return switch (node) {
            case NumberExpr n -> n.value();
            case ConstExpr c -> switch (c.name()) {
                case "pi" -> Math.PI;
                case "e" -> Math.E;
                case "tau" -> Math.PI * 2.0;
                default -> throw new CalcException("unknown identifier '" + c.name() + "'", c.col());
            };
            case UnaryExpr u -> u.op() == '-' ? -evalNode(u.operand()) : evalNode(u.operand());
            case BinaryExpr b -> evalBinary(b);
            case CallExpr call -> evalCall(call);
        };
    }

    private static double evalBinary(BinaryExpr b) {
        double left = evalNode(b.left());
        double right = evalNode(b.right());
        return switch (b.op()) {
            case '+' -> left + right;
            case '-' -> left - right;
            case '*' -> left * right;
            case '/' -> {
                if (right == 0.0) {
                    throw new CalcException("division by zero", b.col());
                }
                yield left / right;
            }
            case '%' -> {
                if (right == 0.0) {
                    throw new CalcException("modulo by zero", b.col());
                }
                yield left % right;
            }
            case '^' -> realPow(left, right, b.col());
            default -> throw new CalcException("unknown operator '" + b.op() + "'", b.col());
        };
    }

    private static double evalCall(CallExpr call) {
        List<Double> args = new ArrayList<>(call.args().size());
        for (Expr arg : call.args()) {
            args.add(evalNode(arg));
        }
        return switch (call.name()) {
            case "sqrt" -> {
                requireArity(call, args, 1);
                double x = args.get(0);
                if (x < 0.0) {
                    throw new CalcException("sqrt domain error: negative input", call.col());
                }
                yield Math.sqrt(x);
            }
            case "abs" -> {
                requireArity(call, args, 1);
                yield Math.abs(args.get(0));
            }
            case "floor" -> {
                requireArity(call, args, 1);
                yield Math.floor(args.get(0));
            }
            case "ceil" -> {
                requireArity(call, args, 1);
                yield Math.ceil(args.get(0));
            }
            case "round" -> {
                requireArity(call, args, 1);
                double x = args.get(0);
                yield Math.copySign(Math.floor(Math.abs(x) + 0.5), x);
            }
            case "ln" -> {
                requireArity(call, args, 1);
                double x = args.get(0);
                if (x <= 0.0) {
                    throw new CalcException("ln domain error: input must be positive", call.col());
                }
                yield Math.log(x);
            }
            case "log10" -> {
                requireArity(call, args, 1);
                double x = args.get(0);
                if (x <= 0.0) {
                    throw new CalcException("log10 domain error: input must be positive", call.col());
                }
                yield Math.log10(x);
            }
            case "exp" -> {
                requireArity(call, args, 1);
                yield Math.exp(args.get(0));
            }
            case "min" -> {
                requireArity(call, args, 2);
                yield Math.min(args.get(0), args.get(1));
            }
            case "max" -> {
                requireArity(call, args, 2);
                yield Math.max(args.get(0), args.get(1));
            }
            case "pow" -> {
                requireArity(call, args, 2);
                yield realPow(args.get(0), args.get(1), call.col());
            }
            default -> throw new CalcException(
                "unknown function '" + call.name() + "' (called with " + args.size() + " arg(s))",
                call.col()
            );
        };
    }

    private static void requireArity(CallExpr call, List<Double> args, int expected) {
        if (args.size() != expected) {
            throw new CalcException(
                "function '" + call.name() + "' expects " + expected + " argument(s)",
                call.col()
            );
        }
    }

    private static double realPow(double base, double exp, int col) {
        if (base == 0.0 && exp == 0.0) {
            return 1.0;
        }
        if (base == 0.0 && exp < 0.0) {
            throw new CalcException("pow domain error: zero to negative power", col);
        }
        if (base < 0.0 && Math.floor(exp) != exp) {
            throw new CalcException("pow domain error: negative base with non-integer exponent", col);
        }
        return Math.pow(base, exp);
    }

    static double evaluate(String input) {
        Expr ast = new Parser(tokenize(input)).parse();
        double result = evalNode(ast);
        if (!Double.isFinite(result)) {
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
            double value = evaluate(expr);
            System.out.println(formatReal(value, DEFAULT_PRECISION));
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
