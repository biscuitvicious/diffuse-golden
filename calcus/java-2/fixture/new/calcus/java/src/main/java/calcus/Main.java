package calcus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Stage 2 command-line calculator with recursive-descent precedence,
 * parentheses, modulo, and 1-based byte-column diagnostics.
 */
public final class Main {
    private static final double ZERO_EPSILON = 1e-12;
    private static final int DEFAULT_PRECISION = 9;

    private Main() {}

    enum TokenKind {
        NUMBER,
        PLUS,
        MINUS,
        STAR,
        SLASH,
        PERCENT,
        LPAREN,
        RPAREN,
        EOF
    }

    record Token(TokenKind kind, int col, double value) {}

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
                case '(' -> TokenKind.LPAREN;
                case ')' -> TokenKind.RPAREN;
                default -> null;
            };
            if (single != null) {
                tokens.add(new Token(single, col, 0.0));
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
                tokens.add(new Token(TokenKind.NUMBER, col, Double.parseDouble(raw)));
                continue;
            }
            throw new CalcException("unexpected character '" + ch + "'", col);
        }

        tokens.add(new Token(TokenKind.EOF, n + 1, 0.0));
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

        double parse() {
            double value = parseExpr();
            Token tok = peek();
            if (tok.kind() != TokenKind.EOF) {
                throw new CalcException("unexpected trailing token", tok.col());
            }
            return value;
        }

        private double parseExpr() {
            double left = parseTerm();
            while (true) {
                TokenKind kind = peek().kind();
                if (kind == TokenKind.PLUS) {
                    advance();
                    left += parseTerm();
                } else if (kind == TokenKind.MINUS) {
                    advance();
                    left -= parseTerm();
                } else {
                    break;
                }
            }
            return left;
        }

        private double parseTerm() {
            double left = parseUnary();
            while (true) {
                Token tok = peek();
                if (tok.kind() == TokenKind.STAR) {
                    advance();
                    left *= parseUnary();
                } else if (tok.kind() == TokenKind.SLASH) {
                    advance();
                    double right = parseUnary();
                    if (right == 0.0) {
                        throw new CalcException("division by zero", tok.col());
                    }
                    left /= right;
                } else if (tok.kind() == TokenKind.PERCENT) {
                    advance();
                    double right = parseUnary();
                    if (right == 0.0) {
                        throw new CalcException("modulo by zero", tok.col());
                    }
                    left %= right;
                } else {
                    break;
                }
            }
            return left;
        }

        private double parseUnary() {
            Token tok = peek();
            if (tok.kind() == TokenKind.PLUS) {
                advance();
                return parseUnary();
            }
            if (tok.kind() == TokenKind.MINUS) {
                advance();
                return -parseUnary();
            }
            return parsePrimary();
        }

        private double parsePrimary() {
            Token tok = peek();
            if (tok.kind() == TokenKind.NUMBER) {
                advance();
                return tok.value();
            }
            if (tok.kind() == TokenKind.LPAREN) {
                Token open = advance();
                double value = parseExpr();
                if (peek().kind() != TokenKind.RPAREN) {
                    throw new CalcException("expected closing ')'", open.col());
                }
                advance();
                return value;
            }
            if (tok.kind() == TokenKind.EOF) {
                throw new CalcException("unexpected end of expression", tok.col());
            }
            throw new CalcException("unexpected token", tok.col());
        }
    }

    static double evaluate(String input) {
        double result = new Parser(tokenize(input)).parse();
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
