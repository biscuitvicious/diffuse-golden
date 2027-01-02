#!/usr/bin/env php
<?php

declare(strict_types=1);

const ZERO_EPSILON = 1e-12;
const DEFAULT_PRECISION = 9;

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
 * Normalize IEEE-754 negative zero to positive zero for branch-cut stability.
 */
function normalizeZero(float $value): float
{
    return $value == 0.0 ? 0.0 : $value;
}

/**
 * Immutable IEEE-754 binary64 complex number value.
 */
final readonly class Complex
{
    public function __construct(
        public float $re,
        public float $im = 0.0,
    ) {}

    public static function real(float $re): self
    {
        return new self(normalizeZero($re), 0.0);
    }

    public static function imag(float $im): self
    {
        return new self(0.0, normalizeZero($im));
    }

    public function add(self $other): self
    {
        return new self($this->re + $other->re, $this->im + $other->im);
    }

    public function sub(self $other): self
    {
        return new self($this->re - $other->re, $this->im - $other->im);
    }

    public function neg(): self
    {
        return new self(-$this->re, -$this->im);
    }

    public function mul(self $other): self
    {
        return new self(
            $this->re * $other->re - $this->im * $other->im,
            $this->re * $other->im + $this->im * $other->re,
        );
    }

    /**
     * Overflow-safe complex division using Smith's scaling formula.
     */
    public function div(self $other, int $col): self
    {
        if ($other->re === 0.0 && $other->im === 0.0) {
            throw new CalcException('division by zero', $col);
        }

        $a = $this->re;
        $b = $this->im;
        $c = $other->re;
        $d = $other->im;

        if (abs($c) >= abs($d)) {
            $r = $d / $c;
            $den = $c + $d * $r;
            return new self(($a + $b * $r) / $den, ($b - $a * $r) / $den);
        }

        $r = $c / $d;
        $den = $d + $c * $r;
        return new self(($a * $r + $b) / $den, ($b * $r - $a) / $den);
    }

    public function conj(): self
    {
        return new self($this->re, -$this->im);
    }

    public function modulus(): float
    {
        return hypot($this->re, $this->im);
    }

    public function arg(): float
    {
        return atan2(normalizeZero($this->im), normalizeZero($this->re));
    }

    public function isFinite(): bool
    {
        return is_finite($this->re) && is_finite($this->im);
    }

    public function isReal(): bool
    {
        return abs($this->im) < ZERO_EPSILON;
    }

    public function requireReal(string $context, int $col): float
    {
        if (!$this->isReal()) {
            throw new CalcException("{$context} requires real operand(s)", $col);
        }
        return normalizeZero($this->re);
    }

    public function sqrt(): self
    {
        $re = normalizeZero($this->re);
        $im = normalizeZero($this->im);

        if ($re === 0.0 && $im === 0.0) {
            return self::real(0.0);
        }

        $r = hypot($re, $im);
        if ($re >= 0.0) {
            $u = sqrt(($r + $re) * 0.5);
            $v = $im / (2.0 * $u);
            return new self($u, normalizeZero($v));
        }

        $v = sqrt(($r - $re) * 0.5);
        if ($im < 0.0) {
            $v = -$v;
        }
        $u = $im / (2.0 * $v);
        return new self(abs($u), $v);
    }

    public function exp(): self
    {
        $scale = exp($this->re);
        return new self($scale * cos($this->im), $scale * sin($this->im));
    }

    public function ln(int $col): self
    {
        $re = normalizeZero($this->re);
        $im = normalizeZero($this->im);
        $r = hypot($re, $im);
        if ($r === 0.0) {
            throw new CalcException('ln domain error: logarithm of zero', $col);
        }
        return new self(log($r), atan2($im, $re));
    }

    public function log10(int $col): self
    {
        $ln = $this->ln($col);
        $scale = 1.0 / M_LN10;
        return new self($ln->re * $scale, $ln->im * $scale);
    }

    public function pow(self $exp, int $col): self
    {
        $baseZero = $this->re === 0.0 && $this->im === 0.0;
        $expZero = $exp->re === 0.0 && $exp->im === 0.0;

        if ($baseZero) {
            if ($expZero) {
                return self::real(1.0);
            }
            if ($exp->re < 0.0 || ($exp->re === 0.0 && $exp->im !== 0.0)) {
                throw new CalcException('pow domain error: zero raised to non-positive or imaginary power', $col);
            }
            return self::real(0.0);
        }

        if ($this->isReal() && $exp->isReal()) {
            $b = normalizeZero($this->re);
            $e = normalizeZero($exp->re);
            if ($b > 0.0 || floor($e) === $e) {
                return self::real($b ** $e);
            }
        }

        return $this->ln($col)->mul($exp)->exp();
    }
}

interface ExprNode
{
}

final readonly class NumberNode implements ExprNode
{
    public function __construct(public Complex $value) {}
}

final readonly class ConstNode implements ExprNode
{
    public function __construct(
        public string $name,
        public int $col,
    ) {}
}

final readonly class UnaryNode implements ExprNode
{
    public function __construct(
        public string $op,
        public ExprNode $operand,
        public int $col,
    ) {}
}

final readonly class BinaryNode implements ExprNode
{
    public function __construct(
        public string $op,
        public ExprNode $left,
        public ExprNode $right,
        public int $col,
    ) {}
}

final readonly class CallNode implements ExprNode
{
    /**
     * @param list<ExprNode> $args
     */
    public function __construct(
        public string $name,
        public array $args,
        public int $col,
    ) {}
}

/**
 * Tokenize a Stage 4 expression with imaginary literals and 1-based byte columns.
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

final class Evaluator
{
    public function eval(ExprNode $node): Complex
    {
        return match (true) {
            $node instanceof NumberNode => $node->value,
            $node instanceof ConstNode => $this->evalConst($node),
            $node instanceof UnaryNode => $node->op === '-' ? $this->eval($node->operand)->neg() : $this->eval($node->operand),
            $node instanceof BinaryNode => $this->evalBinary($node),
            $node instanceof CallNode => $this->evalCall($node),
            default => throw new CalcException('unsupported AST node'),
        };
    }

    private function evalConst(ConstNode $node): Complex
    {
        return match ($node->name) {
            'pi' => Complex::real(M_PI),
            'e' => Complex::real(M_E),
            'tau' => Complex::real(M_PI * 2.0),
            'i' => Complex::imag(1.0),
            default => throw new CalcException("unknown identifier '{$node->name}'", $node->col),
        };
    }

    private function evalBinary(BinaryNode $node): Complex
    {
        $left = $this->eval($node->left);
        $right = $this->eval($node->right);

        return match ($node->op) {
            '+' => $left->add($right),
            '-' => $left->sub($right),
            '*' => $left->mul($right),
            '/' => $left->div($right, $node->col),
            '%' => $this->realModulo($left, $right, $node->col),
            '^' => $left->pow($right, $node->col),
            default => throw new CalcException("unknown operator '{$node->op}'", $node->col),
        };
    }

    private function realModulo(Complex $left, Complex $right, int $col): Complex
    {
        $l = $left->requireReal("operator '%'", $col);
        $r = $right->requireReal("operator '%'", $col);
        if ($r === 0.0) {
            throw new CalcException('modulo by zero', $col);
        }
        return Complex::real(fmod($l, $r));
    }

    private function evalCall(CallNode $node): Complex
    {
        $args = array_map(fn (ExprNode $arg): Complex => $this->eval($arg), $node->args);
        $count = count($args);

        return match ($node->name) {
            'sqrt' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->sqrt()),
            'abs' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->modulus())),
            'conj' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->conj()),
            're' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->re)),
            'im' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->im)),
            'arg' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->arg())),
            'exp' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->exp()),
            'ln' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->ln($node->col)),
            'log10' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->log10($node->col)),
            'floor' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real(floor($z->requireReal('floor', $node->col)))),
            'ceil' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real(ceil($z->requireReal('ceil', $node->col)))),
            'round' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real(round($z->requireReal('round', $node->col), 0, PHP_ROUND_HALF_UP))),
            'min' => $this->binary($node, $args, static fn (Complex $a, Complex $b): Complex => Complex::real(min($a->requireReal('min', $node->col), $b->requireReal('min', $node->col)))),
            'max' => $this->binary($node, $args, static fn (Complex $a, Complex $b): Complex => Complex::real(max($a->requireReal('max', $node->col), $b->requireReal('max', $node->col)))),
            'pow' => $this->binary($node, $args, static fn (Complex $a, Complex $b): Complex => $a->pow($b, $node->col)),
            default => throw new CalcException("unknown function '{$node->name}' (called with {$count} arg(s))", $node->col),
        };
    }

    /**
     * @param list<Complex> $args
     * @param callable(Complex): Complex $fn
     */
    private function unary(CallNode $node, array $args, callable $fn): Complex
    {
        if (count($args) !== 1) {
            throw new CalcException("function '{$node->name}' expects 1 argument", $node->col);
        }
        return $fn($args[0]);
    }

    /**
     * @param list<Complex> $args
     * @param callable(Complex, Complex): Complex $fn
     */
    private function binary(CallNode $node, array $args, callable $fn): Complex
    {
        if (count($args) !== 2) {
            throw new CalcException("function '{$node->name}' expects 2 arguments", $node->col);
        }
        return $fn($args[0], $args[1]);
    }
}

/**
 * Evaluate a Stage 4 expression to a finite complex value.
 */
function evaluate(string $input): Complex
{
    $tokens = tokenize($input);
    $ast = (new Parser($tokens))->parse();
    $result = (new Evaluator())->eval($ast);

    if (!$result->isFinite()) {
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
 * Format a finite complex value in canonical `calcus` representation.
 */
function formatComplex(Complex $value, int $precision = DEFAULT_PRECISION): string
{
    if (!$value->isFinite()) {
        throw new CalcException('result is not finite');
    }

    $re = snapZero($value->re);
    $im = snapZero($value->im);

    if ($im === 0.0) {
        return formatReal($re, $precision);
    }

    if ($re === 0.0) {
        if (abs($im - 1.0) < ZERO_EPSILON) {
            return 'i';
        }
        if (abs($im + 1.0) < ZERO_EPSILON) {
            return '-i';
        }
        return formatReal($im, $precision) . 'i';
    }

    $sign = $im > 0.0 ? '+' : '-';
    $absIm = abs($im);
    $mag = abs($absIm - 1.0) < ZERO_EPSILON ? 'i' : formatReal($absIm, $precision) . 'i';
    return formatReal($re, $precision) . " {$sign} {$mag}";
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
        fwrite(STDOUT, formatComplex($value) . "\n");
        return 0;
    } catch (CalcException $e) {
        fwrite(STDERR, $e->format() . "\n");
        return 1;
    }
}

if (PHP_SAPI === 'cli' && isset($_SERVER['SCRIPT_FILENAME']) && realpath($_SERVER['SCRIPT_FILENAME']) === __FILE__) {
    exit(main(array_slice($argv, 1)));
}
