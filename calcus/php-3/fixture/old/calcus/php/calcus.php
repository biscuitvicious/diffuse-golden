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
    case Star;
    case Slash;
    case Percent;
    case LParen;
    case RParen;
    case Eof;
}

final readonly class Token
{
    public function __construct(
        public TokenKind $kind,
        public int $col,
        public float $value = 0.0,
    ) {}
}

final class CalcException extends RuntimeException
{
    public function __construct(
        string $message,
        public readonly ?int $col = null,
    ) {
        parent::__construct($message);
    }

    public function format(): string
    {
        if ($this->col !== null) {
            return "error[col {$this->col}]: {$this->getMessage()}";
        }
        return "error: {$this->getMessage()}";
    }
}

/**
 * Tokenize a Stage 2 arithmetic expression with 1-based byte-column spans.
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
            '(' => TokenKind::LParen,
            ')' => TokenKind::RParen,
            default => null,
        };

        if ($single !== null) {
            $tokens[] = new Token($single, $col);
            $i++;
            continue;
        }

        if (ctype_digit($ch) || $ch === '.') {
            if (preg_match('/\G(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?/', $input, $m, 0, $i) === 1) {
                $raw = $m[0];
                $tokens[] = new Token(TokenKind::Number, $col, (float) $raw);
                $i += strlen($raw);
                continue;
            }
            throw new CalcException("invalid number literal near '$ch'", $col);
        }

        throw new CalcException("unexpected character '$ch'", $col);
    }

    $tokens[] = new Token(TokenKind::Eof, $len + 1);
    return $tokens;
}

final class Parser
{
    /**
     * @param list<Token> $tokens
     */
    public function __construct(
        private readonly array $tokens,
        private int $pos = 0,
    ) {}

    public function parse(): float
    {
        $value = $this->parseExpr();
        $tok = $this->peek();
        if ($tok->kind !== TokenKind::Eof) {
            throw new CalcException('unexpected trailing token', $tok->col);
        }
        return $value;
    }

    private function peek(): Token
    {
        return $this->tokens[$this->pos];
    }

    private function advance(): Token
    {
        return $this->tokens[$this->pos++];
    }

    private function parseExpr(): float
    {
        $left = $this->parseTerm();

        while (true) {
            $kind = $this->peek()->kind;
            if ($kind === TokenKind::Plus) {
                $this->advance();
                $left += $this->parseTerm();
            } elseif ($kind === TokenKind::Minus) {
                $this->advance();
                $left -= $this->parseTerm();
            } else {
                break;
            }
        }

        return $left;
    }

    private function parseTerm(): float
    {
        $left = $this->parseUnary();

        while (true) {
            $tok = $this->peek();
            if ($tok->kind === TokenKind::Star) {
                $this->advance();
                $left *= $this->parseUnary();
            } elseif ($tok->kind === TokenKind::Slash) {
                $this->advance();
                $right = $this->parseUnary();
                if ($right === 0.0) {
                    throw new CalcException('division by zero', $tok->col);
                }
                $left /= $right;
            } elseif ($tok->kind === TokenKind::Percent) {
                $this->advance();
                $right = $this->parseUnary();
                if ($right === 0.0) {
                    throw new CalcException('modulo by zero', $tok->col);
                }
                $left = fmod($left, $right);
            } else {
                break;
            }
        }

        return $left;
    }

    private function parseUnary(): float
    {
        $tok = $this->peek();
        if ($tok->kind === TokenKind::Plus) {
            $this->advance();
            return $this->parseUnary();
        }
        if ($tok->kind === TokenKind::Minus) {
            $this->advance();
            return -$this->parseUnary();
        }
        return $this->parsePrimary();
    }

    private function parsePrimary(): float
    {
        $tok = $this->peek();

        if ($tok->kind === TokenKind::Number) {
            $this->advance();
            return $tok->value;
        }

        if ($tok->kind === TokenKind::LParen) {
            $open = $this->advance();
            $value = $this->parseExpr();
            $close = $this->peek();
            if ($close->kind !== TokenKind::RParen) {
                throw new CalcException("expected closing ')'", $open->col);
            }
            $this->advance();
            return $value;
        }

        if ($tok->kind === TokenKind::Eof) {
            throw new CalcException('unexpected end of expression', $tok->col);
        }

        throw new CalcException('unexpected token', $tok->col);
    }
}

/**
 * Evaluate a Stage 2 arithmetic expression with full operator precedence.
 */
function evaluate(string $input): float
{
    $tokens = tokenize($input);
    $parser = new Parser($tokens);
    $result = $parser->parse();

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
        fwrite(STDERR, $e->format() . "\n");
        return 1;
    }
}

if (PHP_SAPI === 'cli' && isset($_SERVER['SCRIPT_FILENAME']) && realpath($_SERVER['SCRIPT_FILENAME']) === __FILE__) {
    exit(main(array_slice($argv, 1)));
}
