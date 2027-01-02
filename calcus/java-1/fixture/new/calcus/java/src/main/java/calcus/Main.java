package calcus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Stage 1 command-line calculator supporting addition, subtraction, unary signs,
 * and canonical real formatting.
 */
public final class Main {
    private static final double ZERO_EPSILON = 1e-12;
    private static final int DEFAULT_PRECISION = 9;

    private Main() {}

    enum TokenKind {
        NUMBER,
        PLUS,
        MINUS,
        EOF
    }

    record Token(TokenKind kind, double value) {}

    static final class CalcException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        CalcException(String message) {
            super(message);
        }
    }

    static List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        int n = input.length();
        int i = 0;

        while (i < n) {
            char ch = input.charAt(i);
            if (ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r') {
                i++;
                continue;
            }
            if (ch == '+') {
                tokens.add(new Token(TokenKind.PLUS, 0.0));
                i++;
                continue;
            }
            if (ch == '-') {
                tokens.add(new Token(TokenKind.MINUS, 0.0));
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
                    throw new CalcException("invalid number literal near '" + ch + "'");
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
                tokens.add(new Token(TokenKind.NUMBER, Double.parseDouble(raw)));
                continue;
            }
            throw new CalcException("unexpected character '" + ch + "'");
        }

        tokens.add(new Token(TokenKind.EOF, 0.0));
        return tokens;
    }

    static double evaluate(String input) {
        List<Token> tokens = tokenize(input);
        int[] pos = {0};
        double result = parseSignedNumber(tokens, pos);

        while (true) {
            TokenKind kind = tokens.get(pos[0]).kind();
            if (kind == TokenKind.PLUS) {
                pos[0]++;
                result += parseSignedNumber(tokens, pos);
            } else if (kind == TokenKind.MINUS) {
                pos[0]++;
                result -= parseSignedNumber(tokens, pos);
            } else {
                break;
            }
        }

        if (tokens.get(pos[0]).kind() != TokenKind.EOF) {
            throw new CalcException("unexpected trailing token");
        }
        if (!Double.isFinite(result)) {
            throw new CalcException("result is not finite");
        }
        return result;
    }

    private static double parseSignedNumber(List<Token> tokens, int[] pos) {
        double sign = 1.0;
        while (true) {
            TokenKind kind = tokens.get(pos[0]).kind();
            if (kind == TokenKind.PLUS) {
                pos[0]++;
            } else if (kind == TokenKind.MINUS) {
                sign = -sign;
                pos[0]++;
            } else {
                break;
            }
        }
        Token tok = tokens.get(pos[0]);
        if (tok.kind() != TokenKind.NUMBER) {
            throw new CalcException("expected number");
        }
        pos[0]++;
        return sign * tok.value();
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
            System.err.println("error: " + e.getMessage());
            return 1;
        }
    }

    public static void main(String[] args) {
        System.exit(run(args));
    }
}
