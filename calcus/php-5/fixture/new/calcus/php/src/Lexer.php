<?php

declare(strict_types=1);

namespace Calcus;

/**
 * Tokenize an expression into tokens carrying 1-based byte-column spans.
 */
final class Lexer
{
    /**
     * @param string $input Raw expression string.
     * @return list<Token>
     */
    public static function tokenize(string $input): array
    {
        $tokens = [];
        $len = strlen($input);
        $i = 0;

        while ($i < $len) {
            $ch = $input[$i];
            $col = $i + 1;

            if ($ch === ' ' || $ch === "\t" || $ch === "\n" || $ch === "\r") {
                $i++;
                continue;
            }

            $single = match ($ch) {
                '+' => TokenKind::Plus,
                '-' => TokenKind::Minus,
                '*' => TokenKind::Star,
                '/' => TokenKind::Slash,
                '%' => TokenKind::Percent,
                '^' => TokenKind::Caret,
                '(' => TokenKind::LParen,
                ')' => TokenKind::RParen,
                ',' => TokenKind::Comma,
                default => null,
            };

            if ($single !== null) {
                $tokens[] = new Token($single, $col, $ch);
                $i++;
                continue;
            }

            if (ctype_digit($ch) || $ch === '.') {
                if (preg_match('/\G(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?/', $input, $m, 0, $i) === 1) {
                    $raw = $m[0];
                    $end = $i + strlen($raw);
                    $isImag = $end < $len
                        && $input[$end] === 'i'
                        && ($end + 1 >= $len || !(ctype_alnum($input[$end + 1]) || $input[$end + 1] === '_'));

                    if ($isImag) {
                        $tokens[] = new Token(TokenKind::Imaginary, $col, $raw . 'i', (float) $raw);
                        $i = $end + 1;
                    } else {
                        $tokens[] = new Token(TokenKind::Number, $col, $raw, (float) $raw);
                        $i = $end;
                    }
                    continue;
                }
                throw new CalcException("invalid number literal near '$ch'", $col);
            }

            if (ctype_alpha($ch) || $ch === '_') {
                if (preg_match('/\G[A-Za-z_][A-Za-z0-9_]*/', $input, $m, 0, $i) === 1) {
                    $ident = $m[0];
                    $tokens[] = new Token(TokenKind::Ident, $col, $ident);
                    $i += strlen($ident);
                    continue;
                }
            }

            throw new CalcException("unexpected character '$ch'", $col);
        }

        $tokens[] = new Token(TokenKind::Eof, $len + 1);
        return $tokens;
    }
}
