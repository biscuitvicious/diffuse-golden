"""Tokenizer with 1-based UTF-8 byte columns and imaginary literals."""

from __future__ import annotations

from dataclasses import dataclass
from enum import Enum, auto

from .errors import CalcError


class TokenKind(Enum):
    NUMBER = auto()
    IMAG = auto()
    IDENT = auto()
    PLUS = auto()
    MINUS = auto()
    STAR = auto()
    SLASH = auto()
    PERCENT = auto()
    CARET = auto()
    LPAREN = auto()
    RPAREN = auto()
    COMMA = auto()
    EOF = auto()


@dataclass(frozen=True, slots=True)
class Token:
    kind: TokenKind
    text: str
    col: int


_SINGLE_CHAR_TOKENS = {
    "+": TokenKind.PLUS,
    "-": TokenKind.MINUS,
    "*": TokenKind.STAR,
    "/": TokenKind.SLASH,
    "%": TokenKind.PERCENT,
    "^": TokenKind.CARET,
    "(": TokenKind.LPAREN,
    ")": TokenKind.RPAREN,
    ",": TokenKind.COMMA,
}


def _is_ident_start(ch: str) -> bool:
    return ch.isascii() and (ch.isalpha() or ch == "_")


def _is_ident_cont(ch: str) -> bool:
    return ch.isascii() and (ch.isalnum() or ch == "_")


class Lexer:
    """Stream-free expression lexer producing a token list ending in EOF."""

    def __init__(self, text: str) -> None:
        self._text = text
        self._pos = 0
        self._byte_col = 1

    def _advance(self) -> str:
        ch = self._text[self._pos]
        self._pos += 1
        self._byte_col += len(ch.encode("utf-8"))
        return ch

    def _skip_ws(self) -> None:
        while self._pos < len(self._text) and self._text[self._pos] in " \t\n\r":
            self._advance()

    def _scan_digits(self) -> bool:
        saw = False
        while (
            self._pos < len(self._text)
            and self._text[self._pos].isascii()
            and self._text[self._pos].isdigit()
        ):
            saw = True
            self._advance()
        return saw

    def _scan_number(self, col: int) -> Token:
        start = self._pos
        saw_digits = self._scan_digits()
        if self._pos < len(self._text) and self._text[self._pos] == ".":
            self._advance()
            saw_digits = self._scan_digits() or saw_digits
        if not saw_digits:
            raise CalcError("invalid number literal", col)
        if self._pos < len(self._text) and self._text[self._pos] in "eE":
            self._advance()
            if self._pos < len(self._text) and self._text[self._pos] in "+-":
                self._advance()
            if not self._scan_digits():
                raise CalcError("invalid exponent in number literal", col)
        if self._pos < len(self._text) and self._text[self._pos] == "i":
            next_pos = self._pos + 1
            if next_pos >= len(self._text) or not _is_ident_cont(self._text[next_pos]):
                num_text = self._text[start : self._pos]
                self._advance()
                return Token(TokenKind.IMAG, num_text, col)
        return Token(TokenKind.NUMBER, self._text[start : self._pos], col)

    def _scan_ident(self, col: int) -> Token:
        start = self._pos
        while self._pos < len(self._text) and _is_ident_cont(self._text[self._pos]):
            self._advance()
        return Token(TokenKind.IDENT, self._text[start : self._pos], col)

    def tokenize(self) -> list[Token]:
        """Tokenize the full expression string."""
        tokens: list[Token] = []
        while True:
            self._skip_ws()
            if self._pos >= len(self._text):
                tokens.append(Token(TokenKind.EOF, "", self._byte_col))
                return tokens
            col = self._byte_col
            ch = self._text[self._pos]
            if (ch.isascii() and ch.isdigit()) or ch == ".":
                tokens.append(self._scan_number(col))
            elif _is_ident_start(ch):
                tokens.append(self._scan_ident(col))
            elif (kind := _SINGLE_CHAR_TOKENS.get(ch)) is not None:
                self._advance()
                tokens.append(Token(kind, ch, col))
            else:
                raise CalcError(f"unexpected character {ch!r}", col)
