package calcus

enum class TokenKind {
    NUMBER,
    IMAG,
    IDENT,
    PLUS,
    MINUS,
    STAR,
    SLASH,
    PERCENT,
    CARET,
    COMMA,
    LPAREN,
    RPAREN,
    EOF,
}

data class Token(
    val kind: TokenKind,
    val value: Double = 0.0,
    val text: String = "",
    val col: Int,
)
