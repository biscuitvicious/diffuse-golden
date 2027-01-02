package calcus;

/**
 * Immutable lexical token with a 1-based byte-column span start.
 *
 * @param kind Token kind.
 * @param col 1-based starting column.
 * @param lexeme Original lexeme text.
 * @param value Parsed numeric value for number/imaginary tokens.
 */
public record Token(TokenKind kind, int col, String lexeme, double value) {}
