#!/usr/bin/env php
<?php

declare(strict_types=1);

const ZERO_EPSILON = 1e-12;
const DEFAULT_PRECISION = 9;

enum TokenKind
{
    case Number;
    case Plus;
    case Minus;
    case Eof;
}

final readonly class Token
{
    public function __construct(
        public TokenKind $kind,
        public float $value = 0.0,
    ) {}
}

final class CalcException extends RuntimeException
{
}

/**
 * Tokenize a Stage 1 arithmetic expression containing numbers, `+`, and `-`.
 *
 * @param string $input Raw expression string.
 * @return list<Token>
 */
function tokenize(string $input): array
{
    $tokens = [];
    $len = strlen($input);
    $i = 0;

    while ($i < $len) {
        $ch = $input[$i];

        if ($ch === ' ' || $ch === "\t" || $ch === "\n" || $ch === "\r") {
            $i++;
            continue;
        }

        if ($ch === '+') {
            $tokens[] = new Token(TokenKind::Plus);
            $i++;
            continue;
        }

        if ($ch === '-') {
            $tokens[] = new Token(TokenKind::Minus);
            $i++;
            continue;
        }

        if (ctype_digit($ch) || $ch === '.') {
            if (preg_match('/\G(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?/', $input, $m, 0, $i) === 1) {
                $raw = $m[0];
                $tokens[] = new Token(TokenKind::Number, (float) $raw);
                $i += strlen($raw);
                continue;
            }
            throw new CalcException("invalid number literal near '$ch'");
        }

        throw new CalcException("unexpected character '$ch'");
    }

    $tokens[] = new Token(TokenKind::Eof);
    return $tokens;
}

/**
 * Parse a unary-signed primary number literal.
 *
 * @param list<Token> $tokens
 */
function parseSignedNumber(array $tokens, int &$pos): float
{
    $sign = 1.0;

    while (true) {
        $kind = $tokens[$pos]->kind;
        if ($kind === TokenKind::Plus) {
            $pos++;
        } elseif ($kind === TokenKind::Minus) {
            $sign = -$sign;
            $pos++;
        } else {
            break;
        }
    }

    $tok = $tokens[$pos];
    if ($tok->kind !== TokenKind::Number) {
        throw new CalcException('expected number');
    }

    $pos++;
    return $sign * $tok->value;
}

/**
 * Evaluate a Stage 1 expression (binary `+` and `-`, unary `+` and `-`).
 */
function evaluate(string $input): float
{
    $tokens = tokenize($input);
    $pos = 0;

    $result = parseSignedNumber($tokens, $pos);

    while (true) {
        $kind = $tokens[$pos]->kind;
        if ($kind === TokenKind::Plus) {
            $pos++;
            $result += parseSignedNumber($tokens, $pos);
        } elseif ($kind === TokenKind::Minus) {
            $pos++;
            $result -= parseSignedNumber($tokens, $pos);
        } else {
            break;
        }
    }

    if ($tokens[$pos]->kind !== TokenKind::Eof) {
        throw new CalcException('unexpected trailing token');
    }

    if (!is_finite($result)) {
        throw new CalcException('result is not finite');
    }

    return $result;
}

/**
 * Snap near-zero values to exact `+0.0` to eliminate `-0` and residual noise.
 */
function snapZero(float $value): float
{
    return abs($value) < ZERO_EPSILON ? 0.0 : $value;
}

/**
 * Strip trailing zeros and any trailing decimal point from a fractional string.
 */
function trimFraction(string $text): string
{
    if (!str_contains($text, '.')) {
        return $text;
    }

    $trimmed = rtrim($text, '0');
    return rtrim($trimmed, '.');
}

/**
 * Format a finite real value in canonical `calcus` representation.
 */
function formatReal(float $value, int $precision = DEFAULT_PRECISION): string
{
    if (!is_finite($value)) {
        throw new CalcException('result is not finite');
    }

    $snapped = snapZero($value);
    if ($snapped === 0.0) {
        return '0';
    }

    $abs = abs($snapped);
    if ($abs >= 1e-6 && $abs < 1e12) {
        $out = trimFraction(sprintf("%.{$precision}f", $snapped));
        return ($out === '-0' || $out === '') ? '0' : $out;
    }

    $sci = sprintf("%.{$precision}e", $snapped);
    [$mantissa, $exponent] = explode('e', strtolower($sci), 2);
    $mantissa = trimFraction($mantissa);

    $expSign = '';
    if (str_starts_with($exponent, '-')) {
        $expSign = '-';
        $exponent = substr($exponent, 1);
    } elseif (str_starts_with($exponent, '+')) {
        $exponent = substr($exponent, 1);
    }

    $exponent = ltrim($exponent, '0');
    if ($exponent === '') {
        $exponent = '0';
    }

    return "{$mantissa}e{$expSign}{$exponent}";
}

/**
 * Execute the CLI with the provided argv slice (excluding program name).
 *
 * @param list<string> $argv
 */
function main(array $argv): int
{
    $exprParts = [];
    $endOfOptions = false;

    foreach ($argv as $arg) {
        if (!$endOfOptions && $arg === '--') {
            $endOfOptions = true;
            continue;
        }
        $exprParts[] = $arg;
    }

    if ($exprParts === []) {
        fwrite(STDERR, "usage: calcus [--] <EXPR>...\n");
        return 2;
    }

    $expr = implode(' ', $exprParts);

    try {
        $value = evaluate($expr);
        fwrite(STDOUT, formatReal($value) . "\n");
        return 0;
    } catch (CalcException $e) {
        fwrite(STDERR, 'error: ' . $e->getMessage() . "\n");
        return 1;
    }
}

if (PHP_SAPI === 'cli' && isset($_SERVER['SCRIPT_FILENAME']) && realpath($_SERVER['SCRIPT_FILENAME']) === __FILE__) {
    exit(main(array_slice($argv, 1)));
}
