<?php

declare(strict_types=1);

namespace Calcus;

enum TokenKind
{
    case Number;
    case Imaginary;
    case Ident;
    case Plus;
    case Minus;
    case Star;
    case Slash;
    case Percent;
    case Caret;
    case LParen;
    case RParen;
    case Comma;
    case Eof;
}

final readonly class Token
{
    public function __construct(
        public TokenKind $kind,
        public int $col,
        public string $lexeme = '',
        public float $value = 0.0,
    ) {}
}
