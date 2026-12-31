"""Recursive-descent parser producing an explicit calcus AST."""

from __future__ import annotations

import math

from .ast_nodes import BinaryOp, CallExpr, Expr, IdentRef, ImagLit, NumberLit, UnaryOp
from .errors import CalcError
from .lexer import Token, TokenKind


class Parser:
    """Parse a token stream with standard calcus operator precedence."""

    def __init__(self, tokens: list[Token]) -> None:
        self._tokens = tokens
        self._pos = 0

    def _peek(self) -> Token:
        return self._tokens[self._pos]

    def _advance(self) -> Token:
        tok = self._tokens[self._pos]
        self._pos += 1
        return tok

    def parse_all(self) -> Expr:
        """Parse the complete token stream or raise CalcError."""
        if self._peek().kind == TokenKind.EOF:
            raise CalcError("empty expression", self._peek().col)
        expr = self._parse_expr()
        tok = self._peek()
        if tok.kind != TokenKind.EOF:
            raise CalcError(f"unexpected token {tok.text!r}", tok.col)
        return expr

    def _parse_expr(self) -> Expr:
        left = self._parse_term()
        while self._peek().kind in (TokenKind.PLUS, TokenKind.MINUS):
            op = self._advance()
            right = self._parse_term()
            left = BinaryOp(op.text, left, right, op.col)
        return left

    def _parse_term(self) -> Expr:
        left = self._parse_unary()
        while self._peek().kind in (TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT):
            op = self._advance()
            right = self._parse_unary()
            left = BinaryOp(op.text, left, right, op.col)
        return left

    def _parse_unary(self) -> Expr:
        tok = self._peek()
        if tok.kind in (TokenKind.PLUS, TokenKind.MINUS):
            self._advance()
            return UnaryOp(tok.text, self._parse_unary(), tok.col)
        return self._parse_power()

    def _parse_power(self) -> Expr:
        base = self._parse_primary()
        if self._peek().kind == TokenKind.CARET:
            op = self._advance()
            exponent = self._parse_unary()
            return BinaryOp(op.text, base, exponent, op.col)
        return base

    def _parse_call_args(self) -> tuple[Expr, ...]:
        self._advance()  # '('
        args: list[Expr] = []
        if self._peek().kind == TokenKind.RPAREN:
            self._advance()
            return ()
        while True:
            args.append(self._parse_expr())
            tok = self._peek()
            if tok.kind == TokenKind.COMMA:
                self._advance()
                continue
            if tok.kind == TokenKind.RPAREN:
                self._advance()
                return tuple(args)
            raise CalcError("expected ',' or ')' in function call", tok.col)

    def _parse_primary(self) -> Expr:
        tok = self._peek()
        if tok.kind == TokenKind.NUMBER:
            self._advance()
            val = float(tok.text)
            if not math.isfinite(val):
                raise CalcError("non-finite number literal", tok.col)
            return NumberLit(val, tok.col)
        if tok.kind == TokenKind.IMAG:
            self._advance()
            val = float(tok.text)
            if not math.isfinite(val):
                raise CalcError("non-finite imaginary literal", tok.col)
            return ImagLit(val, tok.col)
        if tok.kind == TokenKind.IDENT:
            self._advance()
            if self._peek().kind == TokenKind.LPAREN:
                return CallExpr(tok.text, self._parse_call_args(), tok.col)
            return IdentRef(tok.text, tok.col)
        if tok.kind == TokenKind.LPAREN:
            self._advance()
            expr = self._parse_expr()
            closing = self._peek()
            if closing.kind != TokenKind.RPAREN:
                raise CalcError("unmatched '('; expected ')'", closing.col)
            self._advance()
            return expr
        if tok.kind == TokenKind.EOF:
            raise CalcError("unexpected end of expression", tok.col)
        raise CalcError(f"unexpected token {tok.text!r}", tok.col)
