package calcus;

import java.util.ArrayList;
import java.util.List;

/**
 * Tokenizer producing {@link Token} instances with 1-based column spans.
 */
public final class Lexer {
    private Lexer() {}

    public static List<Token> tokenize(String input) {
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
                tokens.add(new Token(TokenKind.IDENT, col, input.substring(start, i), 0.0));
                continue;
            }
            throw new CalcException("unexpected character '" + ch + "'", col);
        }

        tokens.add(new Token(TokenKind.EOF, n + 1, "", 0.0));
        return tokens;
    }
}
