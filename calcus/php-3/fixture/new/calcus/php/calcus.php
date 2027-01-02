#!/usr/bin/env php
<?php

declare(strict_types=1);

const ZERO_EPSILON = 1e-12;
const DEFAULT_PRECISION = 9;

enum TokenKind
{
    case Number;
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

interface ExprNode
{
}

final readonly class NumberNode implements ExprNode
{
    public function __construct(public float $value) {}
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
 * Tokenize a Stage 3 expression with 1-based byte-column spans.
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
                $tokens[] = new Token(TokenKind::Number, $col, $raw, (float) $raw);
                $i += strlen($raw);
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
            return new NumberNode($tok->value);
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
    /** @var array<string, float> */
    private const CONSTANTS = [
        'pi' => M_PI,
        'e' => M_E,
        'tau' => M_PI * 2.0,
    ];

    public function eval(ExprNode $node): float
    {
        return match (true) {
            $node instanceof NumberNode => $node->value,
            $node instanceof ConstNode => $this->evalConst($node),
            $node instanceof UnaryNode => $node->op === '-' ? -$this->eval($node->operand) : $this->eval($node->operand),
            $node instanceof BinaryNode => $this->evalBinary($node),
            $node instanceof CallNode => $this->evalCall($node),
            default => throw new CalcException('unsupported AST node'),
        };
    }

    private function evalConst(ConstNode $node): float
    {
        if (!array_key_exists($node->name, self::CONSTANTS)) {
            throw new CalcException("unknown identifier '{$node->name}'", $node->col);
        }
        return self::CONSTANTS[$node->name];
    }

    private function evalBinary(BinaryNode $node): float
    {
        $left = $this->eval($node->left);
        $right = $this->eval($node->right);

        return match ($node->op) {
            '+' => $left + $right,
            '-' => $left - $right,
            '*' => $left * $right,
            '/' => $right === 0.0
                ? throw new CalcException('division by zero', $node->col)
                : $left / $right,
            '%' => $right === 0.0
                ? throw new CalcException('modulo by zero', $node->col)
                : fmod($left, $right),
            '^' => $this->realPow($left, $right, $node->col),
            default => throw new CalcException("unknown operator '{$node->op}'", $node->col),
        };
    }

    private function evalCall(CallNode $node): float
    {
        $args = array_map(fn (ExprNode $arg): float => $this->eval($arg), $node->args);
        $count = count($args);

        return match ($node->name) {
            'sqrt' => $this->unary($node, $args, static fn (float $x): float => $x < 0.0
                ? throw new CalcException('sqrt domain error: negative input', $node->col)
                : sqrt($x)),
            'abs' => $this->unary($node, $args, static fn (float $x): float => abs($x)),
            'floor' => $this->unary($node, $args, static fn (float $x): float => floor($x)),
            'ceil' => $this->unary($node, $args, static fn (float $x): float => ceil($x)),
            'round' => $this->unary($node, $args, static fn (float $x): float => round($x, 0, PHP_ROUND_HALF_UP)),
            'ln' => $this->unary($node, $args, static fn (float $x): float => $x <= 0.0
                ? throw new CalcException('ln domain error: input must be positive', $node->col)
                : log($x)),
            'log10' => $this->unary($node, $args, static fn (float $x): float => $x <= 0.0
                ? throw new CalcException('log10 domain error: input must be positive', $node->col)
                : log10($x)),
            'exp' => $this->unary($node, $args, static fn (float $x): float => exp($x)),
            'min' => $this->binary($node, $args, static fn (float $a, float $b): float => min($a, $b)),
            'max' => $this->binary($node, $args, static fn (float $a, float $b): float => max($a, $b)),
            'pow' => $this->binary($node, $args, fn (float $a, float $b): float => $this->realPow($a, $b, $node->col)),
            default => throw new CalcException("unknown function '{$node->name}' (called with {$count} arg(s))", $node->col),
        };
    }

    /**
     * @param list<float> $args
     * @param callable(float): float $fn
     */
    private function unary(CallNode $node, array $args, callable $fn): float
    {
        if (count($args) !== 1) {
            throw new CalcException("function '{$node->name}' expects 1 argument", $node->col);
        }
        return $fn($args[0]);
    }

    /**
     * @param list<float> $args
     * @param callable(float, float): float $fn
     */
    private function binary(CallNode $node, array $args, callable $fn): float
    {
        if (count($args) !== 2) {
            throw new CalcException("function '{$node->name}' expects 2 arguments", $node->col);
        }
        return $fn($args[0], $args[1]);
    }

    private function realPow(float $base, float $exp, int $col): float
    {
        if ($base === 0.0 && $exp === 0.0) {
            return 1.0;
        }
        if ($base === 0.0 && $exp < 0.0) {
            throw new CalcException('pow domain error: zero to negative power', $col);
        }
        if ($base < 0.0 && floor($exp) !== $exp) {
            throw new CalcException('pow domain error: negative base with non-integer exponent', $col);
        }
        return $base ** $exp;
    }
}

/**
 * Evaluate a Stage 3 expression via tokenization, AST parsing, and tree evaluation.
 */
function evaluate(string $input): float
{
    $tokens = tokenize($input);
    $ast = (new Parser($tokens))->parse();
    $result = (new Evaluator())->eval($ast);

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
