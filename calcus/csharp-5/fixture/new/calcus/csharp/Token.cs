#nullable enable

namespace Calcus;

public enum TokenKind
{
    Number,
    Imag,
    Ident,
    Plus,
    Minus,
    Star,
    Slash,
    Percent,
    Caret,
    Comma,
    LParen,
    RParen,
    Eof,
}

public readonly record struct Token(TokenKind Kind, double Value, string Text, int Col);
