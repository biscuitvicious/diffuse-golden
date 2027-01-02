<?php

declare(strict_types=1);

namespace Calcus;

/**
 * Recursive-descent parser building an explicit AST with right-associative `^`.
 */
final class Parser
{
    /**
     * @param list<Token> $tokens
     */
    public function __construct(
        private readonly array $tokens,
        private int $pos = 0,
    ) {}

    public function parse(): ExprNode
    {
        $node = $this->parseExpr();
        $tok = $this->peek();
        if ($tok->kind !== TokenKind::Eof) {
            throw new CalcException('unexpected trailing token', $tok->col);
        }
        return $node;
    }

    private function peek(): Token
    {
        return $this->tokens[$this->pos];
    }

    private function advance(): Token
    {
        return $this->tokens[$this->pos++];
    }

    private function parseExpr(): ExprNode
    {
        $left = $this->parseTerm();

        while (true) {
            $tok = $this->peek();
            if ($tok->kind === TokenKind::Plus || $tok->kind === TokenKind::Minus) {
                $this->advance();
                $right = $this->parseTerm();
                $left = new BinaryNode($tok->lexeme, $left, $right, $tok->col);
            } else {
                break;
            }
        }

        return $left;
    }

    private function parseTerm(): ExprNode
    {
        $left = $this->parseUnary();

        while (true) {
            $tok = $this->peek();
            if (
                $tok->kind === TokenKind::Star
                || $tok->kind === TokenKind::Slash
                || $tok->kind === TokenKind::Percent
            ) {
                $this->advance();
                $right = $this->parseUnary();
                $left = new BinaryNode($tok->lexeme, $left, $right, $tok->col);
            } else {
                break;
            }
        }

        return $left;
    }

    private function parseUnary(): ExprNode
    {
        $tok = $this->peek();
        if ($tok->kind === TokenKind::Plus || $tok->kind === TokenKind::Minus) {
            $this->advance();
            return new UnaryNode($tok->lexeme, $this->parseUnary(), $tok->col);
        }
        return $this->parsePower();
    }

    private function parsePower(): ExprNode
    {
        $base = $this->parsePrimary();
        $tok = $this->peek();
        if ($tok->kind === TokenKind::Caret) {
            $this->advance();
            // Right-associative and allows signed exponents such as `10 ^ -7`.
            $exp = $this->parseUnary();
            return new BinaryNode('^', $base, $exp, $tok->col);
        }
        return $base;
    }

    private function parsePrimary(): ExprNode
    {
        $tok = $this->peek();

        if ($tok->kind === TokenKind::Number) {
            $this->advance();
            return new NumberNode(Complex::real($tok->value));
        }

        if ($tok->kind === TokenKind::Imaginary) {
            $this->advance();
            return new NumberNode(Complex::imag($tok->value));
        }

        if ($tok->kind === TokenKind::Ident) {
            $this->advance();
            if ($this->peek()->kind === TokenKind::LParen) {
                return $this->parseCall($tok);
            }
            return new ConstNode($tok->lexeme, $tok->col);
        }

        if ($tok->kind === TokenKind::LParen) {
            $open = $this->advance();
            $inner = $this->parseExpr();
            if ($this->peek()->kind !== TokenKind::RParen) {
                throw new CalcException("expected closing ')'", $open->col);
            }
            $this->advance();
            return $inner;
        }

        if ($tok->kind === TokenKind::Eof) {
            throw new CalcException('unexpected end of expression', $tok->col);
        }

        throw new CalcException('unexpected token', $tok->col);
    }

    private function parseCall(Token $ident): CallNode
    {
        $open = $this->advance();
        $args = [];

        if ($this->peek()->kind !== TokenKind::RParen) {
            $args[] = $this->parseExpr();
            while ($this->peek()->kind === TokenKind::Comma) {
                $this->advance();
                $args[] = $this->parseExpr();
            }
        }

        if ($this->peek()->kind !== TokenKind::RParen) {
            throw new CalcException("expected closing ')'", $open->col);
        }
        $this->advance();

        return new CallNode($ident->lexeme, $args, $ident->col);
    }
}
