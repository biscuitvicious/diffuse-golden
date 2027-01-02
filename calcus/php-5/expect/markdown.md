### Diff Summary

**14 files changed**: **-817** deletions, **+1204** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `README.md` | `2.4kB +9B` | -1 | +1 |
| `calcus/php/Makefile` | `361B +10B` | -2 | +2 |
| `calcus/php/README.md` | `491B +294B` | -0 | +8 |
| `calcus/php/calcus.php` | `484B −21kB` | -757 | +10 |
| `calcus/php/tests/calcus_test.php` | `10kB +3.7kB` | -57 | +103 |
| `calcus/php/src/Ast.php` | `added, +0.9kB` | -0 | +53 |
| `calcus/php/src/CalcException.php` | `added, +0.6kB` | -0 | +28 |
| `calcus/php/src/Cli.php` | `added, +3.4kB` | -0 | +117 |
| `calcus/php/src/Complex.php` | `added, +7kB` | -0 | +282 |
| `calcus/php/src/Evaluator.php` | `added, +7kB` | -0 | +172 |
| `calcus/php/src/Formatter.php` | `added, +4.2kB` | -0 | +149 |
| `calcus/php/src/Lexer.php` | `added, +2.6kB` | -0 | +85 |
| `calcus/php/src/Parser.php` | `added, +4.3kB` | -0 | +162 |
| `calcus/php/src/Token.php` | `added, +486B` | -0 | +32 |

<details open>
<summary><b>README.md</b> <code>(2.4kB +9B: -1 +1)</code></summary>

```diff
@@ -5,9 +5,9 @@
 ## Subprojects
 
 | Directory | Domain | Stack |
 | :--- | :--- | :--- |
-| `calcus/` | Command-line arithmetic expression calculator | C11, C++20, Go, Python 3.12, TypeScript, JavaScript, Perl v5.40 |
+| `calcus/` | Command-line arithmetic expression calculator | C11, C++20, Go, Python 3.12, TypeScript, JavaScript, Perl v5.40, PHP 8.3 |
 | `web/meridian/` | **Meridian Observatory** static skywatching almanac | HTML5, CSS3, XML (SVG, Atom 1.0, Sitemap) |
 | `web/solstice/html/` | **Solstice** single-page solar clock & daylight calculator | HTML5 with inline CSS, JS, JSON, ES module, event handlers, and SVG assets |
 | `web/solstice/astro/` | **Solar Dial Islands** multi-framework clock dial | Astro, Vue 3, Svelte 5, Markdown (YAML/TOML frontmatter), YAML |
 | `web/solstice/scss/` | **Solstice Stylesheets** preprocessor showcase | SCSS, Less, HTML5 |
```

</details>

<details open>
<summary><b>calcus/php/Makefile</b> <code>(361B +10B: -2 +2)</code></summary>

```diff
@@ -7,15 +7,15 @@
 all: lint
 
 lint:
 	$(PHP) -l calcus.php
-	for f in tests/*.php; do $(PHP) -l "$$f" || exit 1; done
+	for f in src/*.php tests/*.php; do $(PHP) -l "$$f" || exit 1; done
 
 unit:
 	$(PHP) tests/calcus_test.php
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 5 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/php/README.md</b> <code>(491B +294B: -0 +8)</code></summary>

```diff
@@ -1,12 +1,20 @@
 # calcus (PHP)
 
 Pure PHP 8.3+ implementation of `calcus` using only the PHP standard library.
 
+## Layout
+
+- `calcus.php`: CLI entry point
+- `src/`: namespaced modules (`CalcException`, `Complex`, `Token`, `Lexer`, `Ast`, `Parser`, `Evaluator`, `Formatter`, `Cli`)
+- `tests/calcus_test.php`: complementary unit tests
+
 ## Usage
 
 ```sh
 ./calcus.php "1 + 2"
+./calcus.php --deg "sin(30)"
+./calcus.php --json --precision 4 "3 + 4i"
 ./calcus.php -- -5 + 8
 ```
 
 ## Verification
```

</details>

<details open>
<summary><b>calcus/php/calcus.php</b> <code>(484B −21kB: -757 +10)</code></summary>

```diff
@@ -2,762 +2,15 @@
 <?php
 
 declare(strict_types=1);
 
-const ZERO_EPSILON = 1e-12;
-const DEFAULT_PRECISION = 9;
-
-enum TokenKind
-{
-    case Number;
-    case Imaginary;
-    case Ident;
-    case Plus;
-    case Minus;
-    case Star;
-    case Slash;
-    case Percent;
-    case Caret;
-    case LParen;
-    case RParen;
-    case Comma;
-    case Eof;
-}
-
-final readonly class Token
-{
-    public function __construct(
-        public TokenKind $kind,
-        public int $col,
-        public string $lexeme = '',
-        public float $value = 0.0,
-    ) {}
-}
-
-final class CalcException extends RuntimeException
-{
-    public function __construct(
-        string $message,
-        public readonly ?int $col = null,
-    ) {
-        parent::__construct($message);
-    }
-
-    public function format(): string
-    {
-        if ($this->col !== null) {
-            return "error[col {$this->col}]: {$this->getMessage()}";
-        }
-        return "error: {$this->getMessage()}";
-    }
-}
-
-/**
- * Normalize IEEE-754 negative zero to positive zero for branch-cut stability.
- */
-function normalizeZero(float $value): float
-{
-    return $value == 0.0 ? 0.0 : $value;
-}
-
-/**
- * Immutable IEEE-754 binary64 complex number value.
- */
-final readonly class Complex
-{
-    public function __construct(
-        public float $re,
-        public float $im = 0.0,
-    ) {}
-
-    public static function real(float $re): self
-    {
-        return new self(normalizeZero($re), 0.0);
-    }
-
-    public static function imag(float $im): self
-    {
-        return new self(0.0, normalizeZero($im));
-    }
-
-    public function add(self $other): self
-    {
-        return new self($this->re + $other->re, $this->im + $other->im);
-    }
-
-    public function sub(self $other): self
-    {
-        return new self($this->re - $other->re, $this->im - $other->im);
-    }
-
-    public function neg(): self
-    {
-        return new self(-$this->re, -$this->im);
-    }
-
-    public function mul(self $other): self
-    {
-        return new self(
-            $this->re * $other->re - $this->im * $other->im,
-            $this->re * $other->im + $this->im * $other->re,
-        );
-    }
-
-    /**
-     * Overflow-safe complex division using Smith's scaling formula.
-     */
-    public function div(self $other, int $col): self
-    {
-        if ($other->re === 0.0 && $other->im === 0.0) {
-            throw new CalcException('division by zero', $col);
-        }
-
-        $a = $this->re;
-        $b = $this->im;
-        $c = $other->re;
-        $d = $other->im;
-
-        if (abs($c) >= abs($d)) {
-            $r = $d / $c;
-            $den = $c + $d * $r;
-            return new self(($a + $b * $r) / $den, ($b - $a * $r) / $den);
-        }
-
-        $r = $c / $d;
-        $den = $d + $c * $r;
-        return new self(($a * $r + $b) / $den, ($b * $r - $a) / $den);
-    }
-
-    public function conj(): self
-    {
-        return new self($this->re, -$this->im);
-    }
-
-    public function modulus(): float
-    {
-        return hypot($this->re, $this->im);
-    }
-
-    public function arg(): float
-    {
-        return atan2(normalizeZero($this->im), normalizeZero($this->re));
-    }
-
-    public function isFinite(): bool
-    {
-        return is_finite($this->re) && is_finite($this->im);
-    }
-
-    public function isReal(): bool
-    {
-        return abs($this->im) < ZERO_EPSILON;
-    }
-
-    public function requireReal(string $context, int $col): float
-    {
-        if (!$this->isReal()) {
-            throw new CalcException("{$context} requires real operand(s)", $col);
-        }
-        return normalizeZero($this->re);
-    }
-
-    public function sqrt(): self
-    {
-        $re = normalizeZero($this->re);
-        $im = normalizeZero($this->im);
-
-        if ($re === 0.0 && $im === 0.0) {
-            return self::real(0.0);
-        }
-
-        $r = hypot($re, $im);
-        if ($re >= 0.0) {
-            $u = sqrt(($r + $re) * 0.5);
-            $v = $im / (2.0 * $u);
-            return new self($u, normalizeZero($v));
-        }
-
-        $v = sqrt(($r - $re) * 0.5);
-        if ($im < 0.0) {
-            $v = -$v;
-        }
-        $u = $im / (2.0 * $v);
-        return new self(abs($u), $v);
-    }
-
-    public function exp(): self
-    {
-        $scale = exp($this->re);
-        return new self($scale * cos($this->im), $scale * sin($this->im));
-    }
-
-    public function ln(int $col): self
-    {
-        $re = normalizeZero($this->re);
-        $im = normalizeZero($this->im);
-        $r = hypot($re, $im);
-        if ($r === 0.0) {
-            throw new CalcException('ln domain error: logarithm of zero', $col);
-        }
-        return new self(log($r), atan2($im, $re));
-    }
-
-    public function log10(int $col): self
-    {
-        $ln = $this->ln($col);
-        $scale = 1.0 / M_LN10;
-        return new self($ln->re * $scale, $ln->im * $scale);
-    }
-
-    public function pow(self $exp, int $col): self
-    {
-        $baseZero = $this->re === 0.0 && $this->im === 0.0;
-        $expZero = $exp->re === 0.0 && $exp->im === 0.0;
-
-        if ($baseZero) {
-            if ($expZero) {
-                return self::real(1.0);
-            }
-            if ($exp->re < 0.0 || ($exp->re === 0.0 && $exp->im !== 0.0)) {
-                throw new CalcException('pow domain error: zero raised to non-positive or imaginary power', $col);
-            }
-            return self::real(0.0);
-        }
-
-        if ($this->isReal() && $exp->isReal()) {
-            $b = normalizeZero($this->re);
-            $e = normalizeZero($exp->re);
-            if ($b > 0.0 || floor($e) === $e) {
-                return self::real($b ** $e);
-            }
-        }
-
-        return $this->ln($col)->mul($exp)->exp();
-    }
-}
-
-interface ExprNode
-{
-}
-
-final readonly class NumberNode implements ExprNode
-{
-    public function __construct(public Complex $value) {}
-}
-
-final readonly class ConstNode implements ExprNode
-{
-    public function __construct(
-        public string $name,
-        public int $col,
-    ) {}
-}
-
-final readonly class UnaryNode implements ExprNode
-{
-    public function __construct(
-        public string $op,
-        public ExprNode $operand,
-        public int $col,
-    ) {}
-}
-
-final readonly class BinaryNode implements ExprNode
-{
-    public function __construct(
-        public string $op,
-        public ExprNode $left,
-        public ExprNode $right,
-        public int $col,
-    ) {}
-}
-
-final readonly class CallNode implements ExprNode
-{
-    /**
-     * @param list<ExprNode> $args
-     */
-    public function __construct(
-        public string $name,
-        public array $args,
-        public int $col,
-    ) {}
-}
-
-/**
- * Tokenize a Stage 4 expression with imaginary literals and 1-based byte columns.
- *
- * @param string $input Raw expression string.
- * @return list<Token>
- */
-function tokenize(string $input): array
-{
-    $tokens = [];
-    $len = strlen($input);
-    $i = 0;
-
-    while ($i < $len) {
-        $ch = $input[$i];
-        $col = $i + 1;
-
-        if ($ch === ' ' || $ch === "\t" || $ch === "\n" || $ch === "\r") {
-            $i++;
-            continue;
-        }
-
-        $single = match ($ch) {
-            '+' => TokenKind::Plus,
-            '-' => TokenKind::Minus,
-            '*' => TokenKind::Star,
-            '/' => TokenKind::Slash,
-            '%' => TokenKind::Percent,
-            '^' => TokenKind::Caret,
-            '(' => TokenKind::LParen,
-            ')' => TokenKind::RParen,
-            ',' => TokenKind::Comma,
-            default => null,
-        };
-
-        if ($single !== null) {
-            $tokens[] = new Token($single, $col, $ch);
-            $i++;
-            continue;
-        }
-
-        if (ctype_digit($ch) || $ch === '.') {
-            if (preg_match('/\G(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?/', $input, $m, 0, $i) === 1) {
-                $raw = $m[0];
-                $end = $i + strlen($raw);
-                $isImag = $end < $len
-                    && $input[$end] === 'i'
-                    && ($end + 1 >= $len || !(ctype_alnum($input[$end + 1]) || $input[$end + 1] === '_'));
-
-                if ($isImag) {
-                    $tokens[] = new Token(TokenKind::Imaginary, $col, $raw . 'i', (float) $raw);
-                    $i = $end + 1;
-                } else {
-                    $tokens[] = new Token(TokenKind::Number, $col, $raw, (float) $raw);
-                    $i = $end;
-                }
-                continue;
-            }
-            throw new CalcException("invalid number literal near '$ch'", $col);
-        }
-
-        if (ctype_alpha($ch) || $ch === '_') {
-            if (preg_match('/\G[A-Za-z_][A-Za-z0-9_]*/', $input, $m, 0, $i) === 1) {
-                $ident = $m[0];
-                $tokens[] = new Token(TokenKind::Ident, $col, $ident);
-                $i += strlen($ident);
-                continue;
-            }
-        }
-
-        throw new CalcException("unexpected character '$ch'", $col);
-    }
-
-    $tokens[] = new Token(TokenKind::Eof, $len + 1);
-    return $tokens;
-}
-
-final class Parser
-{
-    /**
-     * @param list<Token> $tokens
-     */
-    public function __construct(
-        private readonly array $tokens,
-        private int $pos = 0,
-    ) {}
-
-    public function parse(): ExprNode
-    {
-        $node = $this->parseExpr();
-        $tok = $this->peek();
-        if ($tok->kind !== TokenKind::Eof) {
-            throw new CalcException('unexpected trailing token', $tok->col);
-        }
-        return $node;
-    }
-
-    private function peek(): Token
-    {
-        return $this->tokens[$this->pos];
-    }
-
-    private function advance(): Token
-    {
-        return $this->tokens[$this->pos++];
-    }
-
-    private function parseExpr(): ExprNode
-    {
-        $left = $this->parseTerm();
-
-        while (true) {
-            $tok = $this->peek();
-            if ($tok->kind === TokenKind::Plus || $tok->kind === TokenKind::Minus) {
-                $this->advance();
-                $right = $this->parseTerm();
-                $left = new BinaryNode($tok->lexeme, $left, $right, $tok->col);
-            } else {
-                break;
-            }
-        }
-
-        return $left;
-    }
-
-    private function parseTerm(): ExprNode
-    {
-        $left = $this->parseUnary();
-
-        while (true) {
-            $tok = $this->peek();
-            if (
-                $tok->kind === TokenKind::Star
-                || $tok->kind === TokenKind::Slash
-                || $tok->kind === TokenKind::Percent
-            ) {
-                $this->advance();
-                $right = $this->parseUnary();
-                $left = new BinaryNode($tok->lexeme, $left, $right, $tok->col);
-            } else {
-                break;
-            }
-        }
-
-        return $left;
-    }
-
-    private function parseUnary(): ExprNode
-    {
-        $tok = $this->peek();
-        if ($tok->kind === TokenKind::Plus || $tok->kind === TokenKind::Minus) {
-            $this->advance();
-            return new UnaryNode($tok->lexeme, $this->parseUnary(), $tok->col);
-        }
-        return $this->parsePower();
-    }
-
-    private function parsePower(): ExprNode
-    {
-        $base = $this->parsePrimary();
-        $tok = $this->peek();
-        if ($tok->kind === TokenKind::Caret) {
-            $this->advance();
-            // Right-associative and allows signed exponents such as `10 ^ -7`.
-            $exp = $this->parseUnary();
-            return new BinaryNode('^', $base, $exp, $tok->col);
-        }
-        return $base;
-    }
-
-    private function parsePrimary(): ExprNode
-    {
-        $tok = $this->peek();
-
-        if ($tok->kind === TokenKind::Number) {
-            $this->advance();
-            return new NumberNode(Complex::real($tok->value));
-        }
-
-        if ($tok->kind === TokenKind::Imaginary) {
-            $this->advance();
-            return new NumberNode(Complex::imag($tok->value));
-        }
-
-        if ($tok->kind === TokenKind::Ident) {
-            $this->advance();
-            if ($this->peek()->kind === TokenKind::LParen) {
-                return $this->parseCall($tok);
-            }
-            return new ConstNode($tok->lexeme, $tok->col);
-        }
-
-        if ($tok->kind === TokenKind::LParen) {
-            $open = $this->advance();
-            $inner = $this->parseExpr();
-            if ($this->peek()->kind !== TokenKind::RParen) {
-                throw new CalcException("expected closing ')'", $open->col);
-            }
-            $this->advance();
-            return $inner;
-        }
-
-        if ($tok->kind === TokenKind::Eof) {
-            throw new CalcException('unexpected end of expression', $tok->col);
-        }
-
-        throw new CalcException('unexpected token', $tok->col);
-    }
-
-    private function parseCall(Token $ident): CallNode
-    {
-        $open = $this->advance();
-        $args = [];
-
-        if ($this->peek()->kind !== TokenKind::RParen) {
-            $args[] = $this->parseExpr();
-            while ($this->peek()->kind === TokenKind::Comma) {
-                $this->advance();
-                $args[] = $this->parseExpr();
-            }
-        }
-
-        if ($this->peek()->kind !== TokenKind::RParen) {
-            throw new CalcException("expected closing ')'", $open->col);
-        }
-        $this->advance();
-
-        return new CallNode($ident->lexeme, $args, $ident->col);
-    }
-}
-
-final class Evaluator
-{
-    public function eval(ExprNode $node): Complex
-    {
-        return match (true) {
-            $node instanceof NumberNode => $node->value,
-            $node instanceof ConstNode => $this->evalConst($node),
-            $node instanceof UnaryNode => $node->op === '-' ? $this->eval($node->operand)->neg() : $this->eval($node->operand),
-            $node instanceof BinaryNode => $this->evalBinary($node),
-            $node instanceof CallNode => $this->evalCall($node),
-            default => throw new CalcException('unsupported AST node'),
-        };
-    }
-
-    private function evalConst(ConstNode $node): Complex
-    {
-        return match ($node->name) {
-            'pi' => Complex::real(M_PI),
-            'e' => Complex::real(M_E),
-            'tau' => Complex::real(M_PI * 2.0),
-            'i' => Complex::imag(1.0),
-            default => throw new CalcException("unknown identifier '{$node->name}'", $node->col),
-        };
-    }
-
-    private function evalBinary(BinaryNode $node): Complex
-    {
-        $left = $this->eval($node->left);
-        $right = $this->eval($node->right);
-
-        return match ($node->op) {
-            '+' => $left->add($right),
-            '-' => $left->sub($right),
-            '*' => $left->mul($right),
-            '/' => $left->div($right, $node->col),
-            '%' => $this->realModulo($left, $right, $node->col),
-            '^' => $left->pow($right, $node->col),
-            default => throw new CalcException("unknown operator '{$node->op}'", $node->col),
-        };
-    }
-
-    private function realModulo(Complex $left, Complex $right, int $col): Complex
-    {
-        $l = $left->requireReal("operator '%'", $col);
-        $r = $right->requireReal("operator '%'", $col);
-        if ($r === 0.0) {
-            throw new CalcException('modulo by zero', $col);
-        }
-        return Complex::real(fmod($l, $r));
-    }
-
-    private function evalCall(CallNode $node): Complex
-    {
-        $args = array_map(fn (ExprNode $arg): Complex => $this->eval($arg), $node->args);
-        $count = count($args);
-
-        return match ($node->name) {
-            'sqrt' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->sqrt()),
-            'abs' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->modulus())),
-            'conj' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->conj()),
-            're' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->re)),
-            'im' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->im)),
-            'arg' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->arg())),
-            'exp' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->exp()),
-            'ln' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->ln($node->col)),
-            'log10' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->log10($node->col)),
-            'floor' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real(floor($z->requireReal('floor', $node->col)))),
-            'ceil' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real(ceil($z->requireReal('ceil', $node->col)))),
-            'round' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real(round($z->requireReal('round', $node->col), 0, PHP_ROUND_HALF_UP))),
-            'min' => $this->binary($node, $args, static fn (Complex $a, Complex $b): Complex => Complex::real(min($a->requireReal('min', $node->col), $b->requireReal('min', $node->col)))),
-            'max' => $this->binary($node, $args, static fn (Complex $a, Complex $b): Complex => Complex::real(max($a->requireReal('max', $node->col), $b->requireReal('max', $node->col)))),
-            'pow' => $this->binary($node, $args, static fn (Complex $a, Complex $b): Complex => $a->pow($b, $node->col)),
-            default => throw new CalcException("unknown function '{$node->name}' (called with {$count} arg(s))", $node->col),
-        };
-    }
-
-    /**
-     * @param list<Complex> $args
-     * @param callable(Complex): Complex $fn
-     */
-    private function unary(CallNode $node, array $args, callable $fn): Complex
-    {
-        if (count($args) !== 1) {
-            throw new CalcException("function '{$node->name}' expects 1 argument", $node->col);
-        }
-        return $fn($args[0]);
-    }
-
-    /**
-     * @param list<Complex> $args
-     * @param callable(Complex, Complex): Complex $fn
-     */
-    private function binary(CallNode $node, array $args, callable $fn): Complex
-    {
-        if (count($args) !== 2) {
-            throw new CalcException("function '{$node->name}' expects 2 arguments", $node->col);
-        }
-        return $fn($args[0], $args[1]);
-    }
-}
-
-/**
- * Evaluate a Stage 4 expression to a finite complex value.
- */
-function evaluate(string $input): Complex
-{
-    $tokens = tokenize($input);
-    $ast = (new Parser($tokens))->parse();
-    $result = (new Evaluator())->eval($ast);
-
-    if (!$result->isFinite()) {
-        throw new CalcException('result is not finite');
-    }
-
-    return $result;
-}
-
-/**
- * Snap near-zero values to exact `+0.0` to eliminate `-0` and residual noise.
- */
-function snapZero(float $value): float
-{
-    return abs($value) < ZERO_EPSILON ? 0.0 : $value;
-}
-
-/**
- * Strip trailing zeros and any trailing decimal point from a fractional string.
- */
-function trimFraction(string $text): string
-{
-    if (!str_contains($text, '.')) {
-        return $text;
-    }
-
-    $trimmed = rtrim($text, '0');
-    return rtrim($trimmed, '.');
-}
-
-/**
- * Format a finite real value in canonical `calcus` representation.
- */
-function formatReal(float $value, int $precision = DEFAULT_PRECISION): string
-{
-    if (!is_finite($value)) {
-        throw new CalcException('result is not finite');
-    }
-
-    $snapped = snapZero($value);
-    if ($snapped === 0.0) {
-        return '0';
-    }
-
-    $abs = abs($snapped);
-    if ($abs >= 1e-6 && $abs < 1e12) {
-        $out = trimFraction(sprintf("%.{$precision}f", $snapped));
-        return ($out === '-0' || $out === '') ? '0' : $out;
-    }
-
-    $sci = sprintf("%.{$precision}e", $snapped);
-    [$mantissa, $exponent] = explode('e', strtolower($sci), 2);
-    $mantissa = trimFraction($mantissa);
-
-    $expSign = '';
-    if (str_starts_with($exponent, '-')) {
-        $expSign = '-';
-        $exponent = substr($exponent, 1);
-    } elseif (str_starts_with($exponent, '+')) {
-        $exponent = substr($exponent, 1);
-    }
-
-    $exponent = ltrim($exponent, '0');
-    if ($exponent === '') {
-        $exponent = '0';
-    }
-
-    return "{$mantissa}e{$expSign}{$exponent}";
-}
-
-/**
- * Format a finite complex value in canonical `calcus` representation.
- */
-function formatComplex(Complex $value, int $precision = DEFAULT_PRECISION): string
-{
-    if (!$value->isFinite()) {
-        throw new CalcException('result is not finite');
-    }
-
-    $re = snapZero($value->re);
-    $im = snapZero($value->im);
-
-    if ($im === 0.0) {
-        return formatReal($re, $precision);
-    }
-
-    if ($re === 0.0) {
-        if (abs($im - 1.0) < ZERO_EPSILON) {
-            return 'i';
-        }
-        if (abs($im + 1.0) < ZERO_EPSILON) {
-            return '-i';
-        }
-        return formatReal($im, $precision) . 'i';
-    }
-
-    $sign = $im > 0.0 ? '+' : '-';
-    $absIm = abs($im);
-    $mag = abs($absIm - 1.0) < ZERO_EPSILON ? 'i' : formatReal($absIm, $precision) . 'i';
-    return formatReal($re, $precision) . " {$sign} {$mag}";
-}
-
-/**
- * Execute the CLI with the provided argv slice (excluding program name).
- *
- * @param list<string> $argv
- */
-function main(array $argv): int
-{
-    $exprParts = [];
-    $endOfOptions = false;
-
-    foreach ($argv as $arg) {
-        if (!$endOfOptions && $arg === '--') {
-            $endOfOptions = true;
-            continue;
-        }
-        $exprParts[] = $arg;
-    }
-
-    if ($exprParts === []) {
-        fwrite(STDERR, "usage: calcus [--] <EXPR>...\n");
-        return 2;
-    }
-
-    $expr = implode(' ', $exprParts);
-
-    try {
-        $value = evaluate($expr);
-        fwrite(STDOUT, formatComplex($value) . "\n");
-        return 0;
-    } catch (CalcException $e) {
-        fwrite(STDERR, $e->format() . "\n");
-        return 1;
-    }
-}
-
-if (PHP_SAPI === 'cli' && isset($_SERVER['SCRIPT_FILENAME']) && realpath($_SERVER['SCRIPT_FILENAME']) === __FILE__) {
-    exit(main(array_slice($argv, 1)));
-}
+require_once __DIR__ . '/src/CalcException.php';
+require_once __DIR__ . '/src/Complex.php';
+require_once __DIR__ . '/src/Token.php';
+require_once __DIR__ . '/src/Lexer.php';
+require_once __DIR__ . '/src/Ast.php';
+require_once __DIR__ . '/src/Parser.php';
+require_once __DIR__ . '/src/Evaluator.php';
+require_once __DIR__ . '/src/Formatter.php';
+require_once __DIR__ . '/src/Cli.php';
+
+exit(\Calcus\Cli::run(array_slice($argv, 1)));
```

</details>

<details open>
<summary><b>calcus/php/tests/calcus_test.php</b> <code>(10kB +3.7kB: -57 +103)</code></summary>

```diff
@@ -1,9 +1,23 @@
 <?php
 
 declare(strict_types=1);
 
-require_once __DIR__ . '/../calcus.php';
+require_once __DIR__ . '/../src/CalcException.php';
+require_once __DIR__ . '/../src/Complex.php';
+require_once __DIR__ . '/../src/Token.php';
+require_once __DIR__ . '/../src/Lexer.php';
+require_once __DIR__ . '/../src/Ast.php';
+require_once __DIR__ . '/../src/Parser.php';
+require_once __DIR__ . '/../src/Evaluator.php';
+require_once __DIR__ . '/../src/Formatter.php';
+require_once __DIR__ . '/../src/Cli.php';
+
+use Calcus\CalcException;
+use Calcus\Cli;
+use Calcus\Complex;
+use Calcus\Evaluator;
+use Calcus\Formatter;
 
 $passed = 0;
 
 /**

@@ -40,68 +54,100 @@
     exit(1);
 }
 
 // Real formatting edge cases.
-assertSameValue('0', formatReal(0.0), 'exact zero');
-assertSameValue('0', formatReal(-0.0), 'negative zero');
-assertSameValue('0', formatReal(5e-13), 'snap small positive');
-assertSameValue('0', formatReal(-5e-13), 'snap small negative');
-assertSameValue('0', formatReal(-1e-6, 4), 'fixed rounding to -0');
-assertSameValue('1e12', formatReal(1e12), 'scientific large boundary');
-assertSameValue('2.5e-7', formatReal(2.5e-7), 'scientific small');
-assertSameValue('10000000000', formatReal(1e10, 0), 'trimFraction without dot');
-assertSameValue('1e12', formatReal(1e12, 0), 'scientific without dot');
-assertCalcError(fn () => formatReal(INF), 'error: result is not finite', 'format INF');
-assertCalcError(fn () => formatReal(NAN), 'error: result is not finite', 'format NAN');
-assertCalcError(fn () => formatComplex(new Complex(1.0, INF)), 'error: result is not finite', 'format complex INF');
+assertSameValue('0', Formatter::formatReal(0.0), 'exact zero');
+assertSameValue('0', Formatter::formatReal(-0.0), 'negative zero');
+assertSameValue('0', Formatter::formatReal(5e-13), 'snap small positive');
+assertSameValue('0', Formatter::formatReal(-5e-13), 'snap small negative');
+assertSameValue('0', Formatter::formatReal(-1e-6, 4), 'fixed rounding to -0');
+assertSameValue('1e12', Formatter::formatReal(1e12), 'scientific large boundary');
+assertSameValue('2.5e-7', Formatter::formatReal(2.5e-7), 'scientific small');
+assertSameValue('10000000000', Formatter::formatReal(1e10, 0), 'trimFraction without dot');
+assertSameValue('1e12', Formatter::formatReal(1e12, 0), 'scientific without dot');
+assertCalcError(fn () => Formatter::formatReal(INF), 'error: result is not finite', 'format INF');
+assertCalcError(fn () => Formatter::formatReal(NAN), 'error: result is not finite', 'format NAN');
+assertCalcError(fn () => Formatter::formatComplex(new Complex(1.0, INF)), 'error: result is not finite', 'format complex INF');
+
+// RFC 8259 JSON escaping.
+assertSameValue(
+    '{"expr":"\"1\"\\\\\\b\\f\\n\\r\\t\\u0001","real":1,"imag":0,"formatted":"1"}',
+    Formatter::formatJson("\"1\"\\\x08\f\n\r\t\x01", Complex::real(1.0)),
+    'json control escapes',
+);
 
 // Complex formatting & arithmetic branches.
-assertSameValue('i', formatComplex(Complex::imag(1.0)), 'unit imaginary');
-assertSameValue('-i', formatComplex(Complex::imag(-1.0)), 'neg unit imaginary');
-assertSameValue('2.5i', formatComplex(Complex::imag(2.5)), 'scaled imaginary');
-assertSameValue('1 + i', formatComplex(new Complex(1.0, 1.0)), 'mixed +i');
-assertSameValue('1 - 3i', formatComplex(new Complex(1.0, -3.0)), 'mixed -3i');
-assertSameValue('0.2 + 0.4i', formatComplex(evaluate('1 / (1 - 2i)')), 'smith division |c| < |d|');
-assertSameValue('0.3 - 0.1i', formatComplex(evaluate('1 / (3 + i)')), 'smith division |c| >= |d|');
-assertSameValue('0', formatComplex(evaluate('sqrt(0)')), 'sqrt(0)');
-assertSameValue('-i', formatComplex(evaluate('sqrt(-1 - 0i) * -1')), 'sqrt negative real');
-assertSameValue('1 - 2i', formatComplex(evaluate('sqrt(-3 - 4i)')), 'sqrt lower half-plane');
-assertSameValue('2i', formatComplex(evaluate('sqrt(-4)')), 'sqrt(-4)');
-assertSameValue('0', formatComplex(evaluate('0 ^ 3')), '0^positive');
-assertSameValue('0.207879576', formatComplex(evaluate('i ^ i')), 'i^i');
-assertSameValue('0', formatComplex(evaluate('log10(1)')), 'log10(1)');
-assertSameValue('1', formatComplex(evaluate('exp(0)')), 'exp(0)');
-assertSameValue('1.5', formatComplex(evaluate('7.5 % 3')), 'floating point modulo');
-assertSameValue('-2', formatComplex(evaluate('--2 - +4')), 'stacked unary signs');
-assertSameValue('1.5', formatComplex(evaluate('1e0 + .5')), 'exponent and leading dot');
-assertSameValue('3.5', formatComplex(evaluate(" \t 1.25\r\n + 2.25 ")), 'whitespace characters');
-assertSameValue('1', formatComplex(evaluate('im(1 + 2.5e0i) - 1.5')), 'scientific imag literal');
+assertSameValue('i', Formatter::formatComplex(Complex::imag(1.0)), 'unit imaginary');
+assertSameValue('-i', Formatter::formatComplex(Complex::imag(-1.0)), 'neg unit imaginary');
+assertSameValue('2.5i', Formatter::formatComplex(Complex::imag(2.5)), 'scaled imaginary');
+assertSameValue('1 + i', Formatter::formatComplex(new Complex(1.0, 1.0)), 'mixed +i');
+assertSameValue('1 - 3i', Formatter::formatComplex(new Complex(1.0, -3.0)), 'mixed -3i');
+assertSameValue('0.2 + 0.4i', Formatter::formatComplex(Evaluator::evaluate('1 / (1 - 2i)')), 'smith division |c| < |d|');
+assertSameValue('0.3 - 0.1i', Formatter::formatComplex(Evaluator::evaluate('1 / (3 + i)')), 'smith division |c| >= |d|');
+assertSameValue('0', Formatter::formatComplex(Evaluator::evaluate('sqrt(0)')), 'sqrt(0)');
+assertSameValue('1 - 2i', Formatter::formatComplex(Evaluator::evaluate('sqrt(-3 - 4i)')), 'sqrt lower half-plane');
+assertSameValue('2i', Formatter::formatComplex(Evaluator::evaluate('sqrt(-4)')), 'sqrt(-4)');
+assertSameValue('0', Formatter::formatComplex(Evaluator::evaluate('0 ^ 3')), '0^positive');
+assertSameValue('0.207879576', Formatter::formatComplex(Evaluator::evaluate('i ^ i')), 'i^i');
+assertSameValue('0', Formatter::formatComplex(Evaluator::evaluate('log10(1)')), 'log10(1)');
+assertSameValue('1', Formatter::formatComplex(Evaluator::evaluate('exp(0)')), 'exp(0)');
+assertSameValue('1.5', Formatter::formatComplex(Evaluator::evaluate('7.5 % 3')), 'floating point modulo');
+assertSameValue('-2', Formatter::formatComplex(Evaluator::evaluate('--2 - +4')), 'stacked unary signs');
+assertSameValue('1.5', Formatter::formatComplex(Evaluator::evaluate('1e0 + .5')), 'exponent and leading dot');
+assertSameValue('3.5', Formatter::formatComplex(Evaluator::evaluate(" \t 1.25\r\n + 2.25 ")), 'whitespace characters');
+assertSameValue('1', Formatter::formatComplex(Evaluator::evaluate('im(1 + 2.5e0i) - 1.5')), 'scientific imag literal');
+
+// Real and complex trig / hyperbolic branches.
+assertSameValue('1.570796327 - 1.316957897i', Formatter::formatComplex(Evaluator::evaluate('asin(2)')), 'complex asin');
+assertSameValue('1.316957897i', Formatter::formatComplex(Evaluator::evaluate('acos(2)')), 'complex acos');
+assertSameValue('1.017221968 + 0.402359478i', Formatter::formatComplex(Evaluator::evaluate('atan(1 + i)')), 'complex atan');
+assertSameValue('1.175201194i', Formatter::formatComplex(Evaluator::evaluate('sin(i)')), 'complex sin');
+assertSameValue('1.543080635', Formatter::formatComplex(Evaluator::evaluate('cos(i)')), 'complex cos');
+assertSameValue('0.761594156i', Formatter::formatComplex(Evaluator::evaluate('tan(i)')), 'complex tan');
+assertSameValue('0.841470985i', Formatter::formatComplex(Evaluator::evaluate('sinh(i)')), 'complex sinh');
+assertSameValue('0.540302306', Formatter::formatComplex(Evaluator::evaluate('cosh(i)')), 'complex cosh');
+assertSameValue('1.557407725i', Formatter::formatComplex(Evaluator::evaluate('tanh(i)')), 'complex tanh');
+assertSameValue('0.761594156', Formatter::formatComplex(Evaluator::evaluate('tanh(1)')), 'real tanh');
+assertSameValue('0.785398163', Formatter::formatComplex(Evaluator::evaluate('atan(1)')), 'real atan');
+assertSameValue('0', Formatter::formatComplex(Evaluator::evaluate('acos(1)')), 'real acos');
+assertSameValue('1.175201194i', Formatter::formatComplex(Evaluator::evaluate('sin(i)', true)), 'deg mode leaves complex unchanged');
+assertSameValue('180', Formatter::formatComplex(Evaluator::evaluate('arg(-1)', true)), 'deg mode scales arg');
+assertSameValue('90', Formatter::formatComplex(Evaluator::evaluate('acos(0)', true)), 'deg mode scales acos');
+assertSameValue('1.316957897i', Formatter::formatComplex(Evaluator::evaluate('acos(2)', true)), 'deg mode leaves complex acos unchanged');
 
 // Error branches.
-assertCalcError(fn () => evaluate('.'), 'error[col 1]: invalid number literal', 'lone dot');
-assertCalcError(fn () => evaluate('1 @'), 'error[col 3]: unexpected character', 'bad char span');
-assertCalcError(fn () => evaluate('1 2'), 'error[col 3]: unexpected trailing token', 'trailing number');
-assertCalcError(fn () => evaluate('(1 + 2'), "error[col 1]: expected closing ')'", 'unclosed paren');
-assertCalcError(fn () => evaluate('sqrt(1'), "error[col 5]: expected closing ')'", 'unclosed call');
-assertCalcError(fn () => evaluate('1 + * 2'), 'error[col 5]: unexpected token', 'unexpected op span');
-assertCalcError(fn () => evaluate(''), 'error[col 1]: unexpected end of expression', 'empty expression');
-assertCalcError(fn () => evaluate('10 / 0'), 'error[col 4]: division by zero', 'div zero span');
-assertCalcError(fn () => evaluate('10 % 0'), 'error[col 4]: modulo by zero', 'mod zero span');
-assertCalcError(fn () => evaluate('foo'), "error[col 1]: unknown identifier 'foo'", 'unknown constant');
-assertCalcError(fn () => evaluate('sqrt(1, 2)'), "function 'sqrt' expects 1 argument", 'unary arity');
-assertCalcError(fn () => evaluate('min(1)'), "function 'min' expects 2 arguments", 'binary arity');
-assertCalcError(fn () => evaluate('ln(0)'), 'logarithm of zero', 'ln(0)');
-assertCalcError(fn () => evaluate('log10(0)'), 'logarithm of zero', 'log10(0)');
-assertCalcError(fn () => evaluate('0 ^ -1'), 'zero raised to non-positive', '0^-1');
-assertCalcError(fn () => evaluate('0 ^ i'), 'zero raised to non-positive or imaginary', '0^i');
-assertCalcError(fn () => evaluate('ceil(i)'), 'ceil requires real operand', 'ceil(i)');
-assertCalcError(fn () => evaluate('round(i)'), 'round requires real operand', 'round(i)');
-assertCalcError(fn () => evaluate('min(i, 1)'), 'min requires real operand', 'min(i,1)');
-assertCalcError(fn () => evaluate('max(1, i)'), 'max requires real operand', 'max(1,i)');
-assertCalcError(fn () => evaluate('1e309 + 1e309'), 'error: result is not finite', 'overflow');
+assertCalcError(fn () => Evaluator::evaluate('.'), 'error[col 1]: invalid number literal', 'lone dot');
+assertCalcError(fn () => Evaluator::evaluate('1 @'), 'error[col 3]: unexpected character', 'bad char span');
+assertCalcError(fn () => Evaluator::evaluate('1 2'), 'error[col 3]: unexpected trailing token', 'trailing number');
+assertCalcError(fn () => Evaluator::evaluate('(1 + 2'), "error[col 1]: expected closing ')'", 'unclosed paren');
+assertCalcError(fn () => Evaluator::evaluate('sqrt(1'), "error[col 5]: expected closing ')'", 'unclosed call');
+assertCalcError(fn () => Evaluator::evaluate('1 + * 2'), 'error[col 5]: unexpected token', 'unexpected op span');
+assertCalcError(fn () => Evaluator::evaluate(''), 'error[col 1]: unexpected end of expression', 'empty expression');
+assertCalcError(fn () => Evaluator::evaluate('10 / 0'), 'error[col 4]: division by zero', 'div zero span');
+assertCalcError(fn () => Evaluator::evaluate('10 % 0'), 'error[col 4]: modulo by zero', 'mod zero span');
+assertCalcError(fn () => Evaluator::evaluate('foo'), "error[col 1]: unknown identifier 'foo'", 'unknown constant');
+assertCalcError(fn () => Evaluator::evaluate('sqrt(1, 2)'), "function 'sqrt' expects 1 argument", 'unary arity');
+assertCalcError(fn () => Evaluator::evaluate('min(1)'), "function 'min' expects 2 arguments", 'binary arity');
+assertCalcError(fn () => Evaluator::evaluate('ln(0)'), 'logarithm of zero', 'ln(0)');
+assertCalcError(fn () => Evaluator::evaluate('log10(0)'), 'logarithm of zero', 'log10(0)');
+assertCalcError(fn () => Evaluator::evaluate('0 ^ -1'), 'zero raised to non-positive', '0^-1');
+assertCalcError(fn () => Evaluator::evaluate('0 ^ i'), 'zero raised to non-positive or imaginary', '0^i');
+assertCalcError(fn () => Evaluator::evaluate('ceil(i)'), 'ceil requires real operand', 'ceil(i)');
+assertCalcError(fn () => Evaluator::evaluate('round(i)'), 'round requires real operand', 'round(i)');
+assertCalcError(fn () => Evaluator::evaluate('min(i, 1)'), 'min requires real operand', 'min(i,1)');
+assertCalcError(fn () => Evaluator::evaluate('max(1, i)'), 'max requires real operand', 'max(1,i)');
+assertCalcError(fn () => Evaluator::evaluate('atan(i)'), 'logarithm of zero', 'atan(i) pole');
+assertCalcError(fn () => Evaluator::evaluate('1e309 + 1e309'), 'error: result is not finite', 'overflow');
 
 // CLI direct invocation.
-assertSameValue(2, main([]), 'missing arg exits 2');
-assertSameValue(1, main(['1 + @']), 'invalid char exits 1');
-assertSameValue(0, main(['--', '-2 + 5']), 'double dash exits 0');
+assertSameValue(2, Cli::run([]), 'missing arg exits 2');
+assertSameValue(2, Cli::run(['--precision']), 'missing precision value exits 2');
+assertSameValue(2, Cli::run(['--precision', 'abc', '1']), 'non-numeric precision exits 2');
+assertSameValue(2, Cli::run(['--bogus', '1']), 'unknown flag exits 2');
+assertSameValue(1, Cli::run(['1 + @']), 'invalid char exits 1');
+assertSameValue(0, Cli::run(['-2', '+', '5']), 'leading negative number without --');
+assertSameValue(0, Cli::run(['--', '-2 + 5']), 'double dash exits 0');
+assertSameValue(0, Cli::run(['-h']), 'short help exits 0');
+assertSameValue(0, Cli::run(['-V']), 'short version exits 0');
+assertSameValue(0, Cli::run(['--json', '--precision', '2', '3 + 4i']), 'json with precision exits 0');
 
 echo "ok ({$passed} assertions)\n";
```

</details>

<details open>
<summary><b>calcus/php/src/Ast.php</b> <code>(added, +0.9kB: -0 +53)</code></summary>

```diff
@@ -1,0 +1,53 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Calcus;
+
+interface ExprNode
+{
+}
+
+final readonly class NumberNode implements ExprNode
+{
+    public function __construct(public Complex $value) {}
+}
+
+final readonly class ConstNode implements ExprNode
+{
+    public function __construct(
+        public string $name,
+        public int $col,
+    ) {}
+}
+
+final readonly class UnaryNode implements ExprNode
+{
+    public function __construct(
+        public string $op,
+        public ExprNode $operand,
+        public int $col,
+    ) {}
+}
+
+final readonly class BinaryNode implements ExprNode
+{
+    public function __construct(
+        public string $op,
+        public ExprNode $left,
+        public ExprNode $right,
+        public int $col,
+    ) {}
+}
+
+final readonly class CallNode implements ExprNode
+{
+    /**
+     * @param list<ExprNode> $args
+     */
+    public function __construct(
+        public string $name,
+        public array $args,
+        public int $col,
+    ) {}
+}
```

</details>

<details open>
<summary><b>calcus/php/src/CalcException.php</b> <code>(added, +0.6kB: -0 +28)</code></summary>

```diff
@@ -1,0 +1,28 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Calcus;
+
+use RuntimeException;
+
+/**
+ * Exception raised for lexical, syntax, arity, domain, or arithmetic errors.
+ */
+final class CalcException extends RuntimeException
+{
+    public function __construct(
+        string $message,
+        public readonly ?int $col = null,
+    ) {
+        parent::__construct($message);
+    }
+
+    public function format(): string
+    {
+        if ($this->col !== null) {
+            return "error[col {$this->col}]: {$this->getMessage()}";
+        }
+        return "error: {$this->getMessage()}";
+    }
+}
```

</details>

<details open>
<summary><b>calcus/php/src/Cli.php</b> <code>(added, +3.4kB: -0 +117)</code></summary>

```diff
@@ -1,0 +1,117 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Calcus;
+
+/**
+ * Command-line option parsing and dispatch for `calcus`.
+ */
+final class Cli
+{
+    public const VERSION = '1.0.0';
+
+    /**
+     * Execute the CLI with the provided argv slice (excluding program name).
+     *
+     * @param list<string> $argv
+     */
+    public static function run(array $argv): int
+    {
+        $deg = false;
+        $json = false;
+        $precision = Formatter::DEFAULT_PRECISION;
+        $exprParts = [];
+        $endOfOptions = false;
+        $count = count($argv);
+
+        for ($i = 0; $i < $count; $i++) {
+            $arg = $argv[$i];
+
+            if (!$endOfOptions && $arg === '--') {
+                $endOfOptions = true;
+                continue;
+            }
+
+            if (!$endOfOptions && str_starts_with($arg, '-') && $arg !== '-' && !preg_match('/^-(?:[0-9]|\.)/', $arg)) {
+                if ($arg === '--help' || $arg === '-h') {
+                    fwrite(STDOUT, self::usage());
+                    return 0;
+                }
+                if ($arg === '--version' || $arg === '-V') {
+                    fwrite(STDOUT, 'calcus ' . self::VERSION . "\n");
+                    return 0;
+                }
+                if ($arg === '--deg') {
+                    $deg = true;
+                    continue;
+                }
+                if ($arg === '--json') {
+                    $json = true;
+                    continue;
+                }
+                if ($arg === '--precision') {
+                    if ($i + 1 >= $count) {
+                        fwrite(STDERR, "error: --precision requires an integer in 0..=15\n");
+                        return 2;
+                    }
+                    $parsed = self::parsePrecision($argv[++$i]);
+                    if ($parsed === null) {
+                        fwrite(STDERR, "error: invalid precision value (expected integer in 0..=15)\n");
+                        return 2;
+                    }
+                    $precision = $parsed;
+                    continue;
+                }
+
+                fwrite(STDERR, "error: unknown option '{$arg}'\n");
+                return 2;
+            }
+
+            $exprParts[] = $arg;
+        }
+
+        if ($exprParts === []) {
+            fwrite(STDERR, self::usage());
+            return 2;
+        }
+
+        $expr = implode(' ', $exprParts);
+
+        try {
+            $value = Evaluator::evaluate($expr, $deg);
+            $out = $json
+                ? Formatter::formatJson($expr, $value, $precision)
+                : Formatter::formatComplex($value, $precision);
+            fwrite(STDOUT, $out . "\n");
+            return 0;
+        } catch (CalcException $e) {
+            fwrite(STDERR, $e->format() . "\n");
+            return 1;
+        }
+    }
+
+    private static function parsePrecision(string $raw): ?int
+    {
+        if (preg_match('/^[0-9]+$/', $raw) !== 1) {
+            return null;
+        }
+        $n = (int) $raw;
+        return ($n >= 0 && $n <= 15) ? $n : null;
+    }
+
+    private static function usage(): string
+    {
+        return <<<'USAGE'
+usage: calcus [OPTIONS] [--] <EXPR>...
+
+options:
+  --deg              Use degrees for real trig inputs and inverse trig outputs
+  --precision <N>    Decimal precision in 0..=15 (default: 9)
+  --json             Emit a single-line JSON result object
+  --help, -h         Print this help message and exit
+  --version, -V      Print version information and exit
+
+USAGE;
+    }
+}
```

</details>

<details open>
<summary><b>calcus/php/src/Complex.php</b> <code>(added, +7kB: -0 +282)</code></summary>

```diff
@@ -1,0 +1,282 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Calcus;
+
+const ZERO_EPSILON = 1e-12;
+
+/**
+ * Normalize IEEE-754 negative zero to positive zero for branch-cut stability.
+ */
+function normalizeZero(float $value): float
+{
+    return $value == 0.0 ? 0.0 : $value;
+}
+
+/**
+ * Immutable IEEE-754 binary64 complex number value with principal branch ops.
+ */
+final readonly class Complex
+{
+    public function __construct(
+        public float $re,
+        public float $im = 0.0,
+    ) {}
+
+    public static function real(float $re): self
+    {
+        return new self(normalizeZero($re), 0.0);
+    }
+
+    public static function imag(float $im): self
+    {
+        return new self(0.0, normalizeZero($im));
+    }
+
+    public function add(self $other): self
+    {
+        return new self($this->re + $other->re, $this->im + $other->im);
+    }
+
+    public function sub(self $other): self
+    {
+        return new self($this->re - $other->re, $this->im - $other->im);
+    }
+
+    public function neg(): self
+    {
+        return new self(-$this->re, -$this->im);
+    }
+
+    public function mul(self $other): self
+    {
+        return new self(
+            $this->re * $other->re - $this->im * $other->im,
+            $this->re * $other->im + $this->im * $other->re,
+        );
+    }
+
+    /**
+     * Overflow-safe complex division using Smith's scaling formula.
+     */
+    public function div(self $other, int $col): self
+    {
+        if ($other->re === 0.0 && $other->im === 0.0) {
+            throw new CalcException('division by zero', $col);
+        }
+
+        $a = $this->re;
+        $b = $this->im;
+        $c = $other->re;
+        $d = $other->im;
+
+        if (abs($c) >= abs($d)) {
+            $r = $d / $c;
+            $den = $c + $d * $r;
+            return new self(($a + $b * $r) / $den, ($b - $a * $r) / $den);
+        }
+
+        $r = $c / $d;
+        $den = $d + $c * $r;
+        return new self(($a * $r + $b) / $den, ($b * $r - $a) / $den);
+    }
+
+    public function conj(): self
+    {
+        return new self($this->re, -$this->im);
+    }
+
+    public function modulus(): float
+    {
+        return hypot($this->re, $this->im);
+    }
+
+    public function arg(): float
+    {
+        return atan2(normalizeZero($this->im), normalizeZero($this->re));
+    }
+
+    public function isFinite(): bool
+    {
+        return is_finite($this->re) && is_finite($this->im);
+    }
+
+    public function isReal(): bool
+    {
+        return abs($this->im) < ZERO_EPSILON;
+    }
+
+    public function requireReal(string $context, int $col): float
+    {
+        if (!$this->isReal()) {
+            throw new CalcException("{$context} requires real operand(s)", $col);
+        }
+        return normalizeZero($this->re);
+    }
+
+    public function sqrt(): self
+    {
+        $re = normalizeZero($this->re);
+        $im = normalizeZero($this->im);
+
+        if ($re === 0.0 && $im === 0.0) {
+            return self::real(0.0);
+        }
+
+        $r = hypot($re, $im);
+        if ($re >= 0.0) {
+            $u = sqrt(($r + $re) * 0.5);
+            $v = $im / (2.0 * $u);
+            return new self($u, normalizeZero($v));
+        }
+
+        $v = sqrt(($r - $re) * 0.5);
+        if ($im < 0.0) {
+            $v = -$v;
+        }
+        $u = $im / (2.0 * $v);
+        return new self(abs($u), $v);
+    }
+
+    public function exp(): self
+    {
+        $scale = exp($this->re);
+        return new self($scale * cos($this->im), $scale * sin($this->im));
+    }
+
+    public function ln(int $col): self
+    {
+        $re = normalizeZero($this->re);
+        $im = normalizeZero($this->im);
+        $r = hypot($re, $im);
+        if ($r === 0.0) {
+            throw new CalcException('ln domain error: logarithm of zero', $col);
+        }
+        return new self(log($r), atan2($im, $re));
+    }
+
+    public function log10(int $col): self
+    {
+        $ln = $this->ln($col);
+        $scale = 1.0 / M_LN10;
+        return new self($ln->re * $scale, $ln->im * $scale);
+    }
+
+    public function pow(self $exp, int $col): self
+    {
+        $baseZero = $this->re === 0.0 && $this->im === 0.0;
+        $expZero = $exp->re === 0.0 && $exp->im === 0.0;
+
+        if ($baseZero) {
+            if ($expZero) {
+                return self::real(1.0);
+            }
+            if ($exp->re < 0.0 || ($exp->re === 0.0 && $exp->im !== 0.0)) {
+                throw new CalcException('pow domain error: zero raised to non-positive or imaginary power', $col);
+            }
+            return self::real(0.0);
+        }
+
+        if ($this->isReal() && $exp->isReal()) {
+            $b = normalizeZero($this->re);
+            $e = normalizeZero($exp->re);
+            if ($b > 0.0 || floor($e) === $e) {
+                return self::real($b ** $e);
+            }
+        }
+
+        return $this->ln($col)->mul($exp)->exp();
+    }
+
+    public function sin(): self
+    {
+        if ($this->isReal()) {
+            return self::real(sin($this->re));
+        }
+        return new self(
+            sin($this->re) * cosh($this->im),
+            cos($this->re) * sinh($this->im),
+        );
+    }
+
+    public function cos(): self
+    {
+        if ($this->isReal()) {
+            return self::real(cos($this->re));
+        }
+        return new self(
+            cos($this->re) * cosh($this->im),
+            -sin($this->re) * sinh($this->im),
+        );
+    }
+
+    public function tan(int $col): self
+    {
+        if ($this->isReal()) {
+            return self::real(tan($this->re));
+        }
+        return $this->sin()->div($this->cos(), $col);
+    }
+
+    public function sinh(): self
+    {
+        if ($this->isReal()) {
+            return self::real(sinh($this->re));
+        }
+        return new self(
+            sinh($this->re) * cos($this->im),
+            cosh($this->re) * sin($this->im),
+        );
+    }
+
+    public function cosh(): self
+    {
+        if ($this->isReal()) {
+            return self::real(cosh($this->re));
+        }
+        return new self(
+            cosh($this->re) * cos($this->im),
+            sinh($this->re) * sin($this->im),
+        );
+    }
+
+    public function tanh(int $col): self
+    {
+        if ($this->isReal()) {
+            return self::real(tanh($this->re));
+        }
+        return $this->sinh()->div($this->cosh(), $col);
+    }
+
+    public function asin(int $col): self
+    {
+        if ($this->isReal() && abs($this->re) <= 1.0) {
+            return self::real(asin($this->re));
+        }
+        // asin(z) = -i * ln(i*z + sqrt(1 - z^2))
+        $i = self::imag(1.0);
+        $inner = $i->mul($this)->add(self::real(1.0)->sub($this->mul($this))->sqrt());
+        return self::imag(-1.0)->mul($inner->ln($col));
+    }
+
+    public function acos(int $col): self
+    {
+        if ($this->isReal() && abs($this->re) <= 1.0) {
+            return self::real(acos($this->re));
+        }
+        return self::real(M_PI_2)->sub($this->asin($col));
+    }
+
+    public function atan(int $col): self
+    {
+        if ($this->isReal()) {
+            return self::real(atan($this->re));
+        }
+        // atan(z) = (i/2) * (ln(1 - i*z) - ln(1 + i*z))
+        $iz = self::imag(1.0)->mul($this);
+        $one = self::real(1.0);
+        $diff = $one->sub($iz)->ln($col)->sub($one->add($iz)->ln($col));
+        return self::imag(0.5)->mul($diff);
+    }
+}
```

</details>

<details open>
<summary><b>calcus/php/src/Evaluator.php</b> <code>(added, +7kB: -0 +172)</code></summary>

```diff
@@ -1,0 +1,172 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Calcus;
+
+/**
+ * Tree-walking evaluator supporting complex arithmetic and a builtin dispatch table.
+ */
+final class Evaluator
+{
+    private const DEG_TO_RAD = M_PI / 180.0;
+    private const RAD_TO_DEG = 180.0 / M_PI;
+
+    /** @var array<string, callable(list<Complex>, int): Complex> */
+    private readonly array $builtins;
+
+    public function __construct(
+        private readonly bool $deg = false,
+    ) {
+        $this->builtins = [
+            'sqrt' => $this->fnUnary(static fn (Complex $z): Complex => $z->sqrt()),
+            'abs' => $this->fnUnary(static fn (Complex $z): Complex => Complex::real($z->modulus())),
+            'conj' => $this->fnUnary(static fn (Complex $z): Complex => $z->conj()),
+            're' => $this->fnUnary(static fn (Complex $z): Complex => Complex::real($z->re)),
+            'im' => $this->fnUnary(static fn (Complex $z): Complex => Complex::real($z->im)),
+            'arg' => $this->fnUnary(fn (Complex $z): Complex => Complex::real($this->scaleAngleOut($z->arg()))),
+            'exp' => $this->fnUnary(static fn (Complex $z): Complex => $z->exp()),
+            'ln' => $this->fnUnary(static fn (Complex $z, int $col): Complex => $z->ln($col)),
+            'log10' => $this->fnUnary(static fn (Complex $z, int $col): Complex => $z->log10($col)),
+            'floor' => $this->fnUnary(static fn (Complex $z, int $col): Complex => Complex::real(floor($z->requireReal('floor', $col)))),
+            'ceil' => $this->fnUnary(static fn (Complex $z, int $col): Complex => Complex::real(ceil($z->requireReal('ceil', $col)))),
+            'round' => $this->fnUnary(static fn (Complex $z, int $col): Complex => Complex::real(round($z->requireReal('round', $col), 0, PHP_ROUND_HALF_UP))),
+            'sin' => $this->fnUnary(fn (Complex $z): Complex => $this->scaleAngleIn($z)->sin()),
+            'cos' => $this->fnUnary(fn (Complex $z): Complex => $this->scaleAngleIn($z)->cos()),
+            'tan' => $this->fnUnary(fn (Complex $z, int $col): Complex => $this->scaleAngleIn($z)->tan($col)),
+            'asin' => $this->fnUnary(fn (Complex $z, int $col): Complex => $this->scaleComplexAngleOut($z->asin($col))),
+            'acos' => $this->fnUnary(fn (Complex $z, int $col): Complex => $this->scaleComplexAngleOut($z->acos($col))),
+            'atan' => $this->fnUnary(fn (Complex $z, int $col): Complex => $this->scaleComplexAngleOut($z->atan($col))),
+            'sinh' => $this->fnUnary(static fn (Complex $z): Complex => $z->sinh()),
+            'cosh' => $this->fnUnary(static fn (Complex $z): Complex => $z->cosh()),
+            'tanh' => $this->fnUnary(static fn (Complex $z, int $col): Complex => $z->tanh($col)),
+            'min' => $this->fnBinary(static fn (Complex $a, Complex $b, int $col): Complex => Complex::real(min($a->requireReal('min', $col), $b->requireReal('min', $col)))),
+            'max' => $this->fnBinary(static fn (Complex $a, Complex $b, int $col): Complex => Complex::real(max($a->requireReal('max', $col), $b->requireReal('max', $col)))),
+            'pow' => $this->fnBinary(static fn (Complex $a, Complex $b, int $col): Complex => $a->pow($b, $col)),
+            'atan2' => $this->fnBinary(fn (Complex $y, Complex $x, int $col): Complex => Complex::real(
+                $this->scaleAngleOut(atan2($y->requireReal('atan2', $col), $x->requireReal('atan2', $col)))
+            )),
+        ];
+    }
+
+    public static function evaluate(string $input, bool $deg = false): Complex
+    {
+        $tokens = Lexer::tokenize($input);
+        $ast = (new Parser($tokens))->parse();
+        $result = (new self($deg))->eval($ast);
+
+        if (!$result->isFinite()) {
+            throw new CalcException('result is not finite');
+        }
+
+        return $result;
+    }
+
+    public function eval(ExprNode $node): Complex
+    {
+        return match (true) {
+            $node instanceof NumberNode => $node->value,
+            $node instanceof ConstNode => $this->evalConst($node),
+            $node instanceof UnaryNode => $node->op === '-' ? $this->eval($node->operand)->neg() : $this->eval($node->operand),
+            $node instanceof BinaryNode => $this->evalBinary($node),
+            $node instanceof CallNode => $this->evalCall($node),
+            default => throw new CalcException('unsupported AST node'),
+        };
+    }
+
+    private function evalConst(ConstNode $node): Complex
+    {
+        return match ($node->name) {
+            'pi' => Complex::real(M_PI),
+            'e' => Complex::real(M_E),
+            'tau' => Complex::real(M_PI * 2.0),
+            'i' => Complex::imag(1.0),
+            default => throw new CalcException("unknown identifier '{$node->name}'", $node->col),
+        };
+    }
+
+    private function evalBinary(BinaryNode $node): Complex
+    {
+        $left = $this->eval($node->left);
+        $right = $this->eval($node->right);
+
+        return match ($node->op) {
+            '+' => $left->add($right),
+            '-' => $left->sub($right),
+            '*' => $left->mul($right),
+            '/' => $left->div($right, $node->col),
+            '%' => $this->realModulo($left, $right, $node->col),
+            '^' => $left->pow($right, $node->col),
+            default => throw new CalcException("unknown operator '{$node->op}'", $node->col),
+        };
+    }
+
+    private function realModulo(Complex $left, Complex $right, int $col): Complex
+    {
+        $l = $left->requireReal("operator '%'", $col);
+        $r = $right->requireReal("operator '%'", $col);
+        if ($r === 0.0) {
+            throw new CalcException('modulo by zero', $col);
+        }
+        return Complex::real(fmod($l, $r));
+    }
+
+    private function evalCall(CallNode $node): Complex
+    {
+        $args = array_map(fn (ExprNode $arg): Complex => $this->eval($arg), $node->args);
+        if (!array_key_exists($node->name, $this->builtins)) {
+            $count = count($args);
+            throw new CalcException("unknown function '{$node->name}' (called with {$count} arg(s))", $node->col);
+        }
+        return ($this->builtins[$node->name])($args, $node->col, $node->name);
+    }
+
+    /**
+     * @param callable(Complex, int): Complex $fn
+     * @return callable(list<Complex>, int, string): Complex
+     */
+    private function fnUnary(callable $fn): callable
+    {
+        return static function (array $args, int $col, string $name) use ($fn): Complex {
+            if (count($args) !== 1) {
+                throw new CalcException("function '{$name}' expects 1 argument", $col);
+            }
+            return $fn($args[0], $col);
+        };
+    }
+
+    /**
+     * @param callable(Complex, Complex, int): Complex $fn
+     * @return callable(list<Complex>, int, string): Complex
+     */
+    private function fnBinary(callable $fn): callable
+    {
+        return static function (array $args, int $col, string $name) use ($fn): Complex {
+            if (count($args) !== 2) {
+                throw new CalcException("function '{$name}' expects 2 arguments", $col);
+            }
+            return $fn($args[0], $args[1], $col);
+        };
+    }
+
+    private function scaleAngleIn(Complex $angle): Complex
+    {
+        if ($this->deg && $angle->isReal()) {
+            return Complex::real($angle->re * self::DEG_TO_RAD);
+        }
+        return $angle;
+    }
+
+    private function scaleAngleOut(float $radians): float
+    {
+        return $this->deg ? $radians * self::RAD_TO_DEG : $radians;
+    }
+
+    private function scaleComplexAngleOut(Complex $radians): Complex
+    {
+        if ($this->deg && $radians->isReal()) {
+            return Complex::real($radians->re * self::RAD_TO_DEG);
+        }
+        return $radians;
+    }
+}
```

</details>

<details open>
<summary><b>calcus/php/src/Formatter.php</b> <code>(added, +4.2kB: -0 +149)</code></summary>

```diff
@@ -1,0 +1,149 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Calcus;
+
+/**
+ * Canonical real, complex, and RFC 8259 JSON formatting routines.
+ */
+final class Formatter
+{
+    public const DEFAULT_PRECISION = 9;
+
+    /**
+     * Snap near-zero values to exact `+0.0` to eliminate `-0` and residual noise.
+     */
+    public static function snapZero(float $value): float
+    {
+        return abs($value) < ZERO_EPSILON ? 0.0 : $value;
+    }
+
+    /**
+     * Strip trailing zeros and any trailing decimal point from a fractional string.
+     */
+    private static function trimFraction(string $text): string
+    {
+        if (!str_contains($text, '.')) {
+            return $text;
+        }
+        return rtrim(rtrim($text, '0'), '.');
+    }
+
+    /**
+     * Format a finite real value in canonical `calcus` representation.
+     */
+    public static function formatReal(float $value, int $precision = self::DEFAULT_PRECISION): string
+    {
+        if (!is_finite($value)) {
+            throw new CalcException('result is not finite');
+        }
+
+        $snapped = self::snapZero($value);
+        if ($snapped === 0.0) {
+            return '0';
+        }
+
+        $abs = abs($snapped);
+        if ($abs >= 1e-6 && $abs < 1e12) {
+            $out = self::trimFraction(sprintf("%.{$precision}f", $snapped));
+            return ($out === '-0' || $out === '') ? '0' : $out;
+        }
+
+        $sci = sprintf("%.{$precision}e", $snapped);
+        [$mantissa, $exponent] = explode('e', strtolower($sci), 2);
+        $mantissa = self::trimFraction($mantissa);
+
+        $expSign = '';
+        if (str_starts_with($exponent, '-')) {
+            $expSign = '-';
+            $exponent = substr($exponent, 1);
+        } elseif (str_starts_with($exponent, '+')) {
+            $exponent = substr($exponent, 1);
+        }
+
+        $exponent = ltrim($exponent, '0');
+        if ($exponent === '') {
+            $exponent = '0';
+        }
+
+        return "{$mantissa}e{$expSign}{$exponent}";
+    }
+
+    /**
+     * Format a finite complex value in canonical `calcus` representation.
+     */
+    public static function formatComplex(Complex $value, int $precision = self::DEFAULT_PRECISION): string
+    {
+        if (!$value->isFinite()) {
+            throw new CalcException('result is not finite');
+        }
+
+        $re = self::snapZero($value->re);
+        $im = self::snapZero($value->im);
+
+        if ($im === 0.0) {
+            return self::formatReal($re, $precision);
+        }
+
+        if ($re === 0.0) {
+            if (abs($im - 1.0) < ZERO_EPSILON) {
+                return 'i';
+            }
+            if (abs($im + 1.0) < ZERO_EPSILON) {
+                return '-i';
+            }
+            return self::formatReal($im, $precision) . 'i';
+        }
+
+        $sign = $im > 0.0 ? '+' : '-';
+        $absIm = abs($im);
+        $mag = abs($absIm - 1.0) < ZERO_EPSILON ? 'i' : self::formatReal($absIm, $precision) . 'i';
+        return self::formatReal($re, $precision) . " {$sign} {$mag}";
+    }
+
+    /**
+     * Escape a string per RFC 8259 JSON string rules.
+     */
+    public static function escapeJsonString(string $text): string
+    {
+        $out = '';
+        $len = strlen($text);
+
+        for ($i = 0; $i < $len; $i++) {
+            $ch = $text[$i];
+            $ord = ord($ch);
+
+            $out .= match ($ch) {
+                '"' => '\\"',
+                '\\' => '\\\\',
+                "\x08" => '\\b',
+                "\f" => '\\f',
+                "\n" => '\\n',
+                "\r" => '\\r',
+                "\t" => '\\t',
+                default => $ord < 0x20 ? sprintf('\\u%04x', $ord) : $ch,
+            };
+        }
+
+        return $out;
+    }
+
+    /**
+     * Format an evaluation result as a single-line RFC 8259 JSON object.
+     */
+    public static function formatJson(string $expr, Complex $value, int $precision = self::DEFAULT_PRECISION): string
+    {
+        $real = self::formatReal($value->re, $precision);
+        $imag = self::formatReal($value->im, $precision);
+        $formatted = self::formatComplex($value, $precision);
+
+        return sprintf(
+            '{"expr":"%s","real":%s,"imag":%s,"formatted":"%s"}',
+            self::escapeJsonString($expr),
+            $real,
+            $imag,
+            self::escapeJsonString($formatted),
+        );
+    }
+}
```

</details>

<details open>
<summary><b>calcus/php/src/Lexer.php</b> <code>(added, +2.6kB: -0 +85)</code></summary>

```diff
@@ -1,0 +1,85 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Calcus;
+
+/**
+ * Tokenize an expression into tokens carrying 1-based byte-column spans.
+ */
+final class Lexer
+{
+    /**
+     * @param string $input Raw expression string.
+     * @return list<Token>
+     */
+    public static function tokenize(string $input): array
+    {
+        $tokens = [];
+        $len = strlen($input);
+        $i = 0;
+
+        while ($i < $len) {
+            $ch = $input[$i];
+            $col = $i + 1;
+
+            if ($ch === ' ' || $ch === "\t" || $ch === "\n" || $ch === "\r") {
+                $i++;
+                continue;
+            }
+
+            $single = match ($ch) {
+                '+' => TokenKind::Plus,
+                '-' => TokenKind::Minus,
+                '*' => TokenKind::Star,
+                '/' => TokenKind::Slash,
+                '%' => TokenKind::Percent,
+                '^' => TokenKind::Caret,
+                '(' => TokenKind::LParen,
+                ')' => TokenKind::RParen,
+                ',' => TokenKind::Comma,
+                default => null,
+            };
+
+            if ($single !== null) {
+                $tokens[] = new Token($single, $col, $ch);
+                $i++;
+                continue;
+            }
+
+            if (ctype_digit($ch) || $ch === '.') {
+                if (preg_match('/\G(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?/', $input, $m, 0, $i) === 1) {
+                    $raw = $m[0];
+                    $end = $i + strlen($raw);
+                    $isImag = $end < $len
+                        && $input[$end] === 'i'
+                        && ($end + 1 >= $len || !(ctype_alnum($input[$end + 1]) || $input[$end + 1] === '_'));
+
+                    if ($isImag) {
+                        $tokens[] = new Token(TokenKind::Imaginary, $col, $raw . 'i', (float) $raw);
+                        $i = $end + 1;
+                    } else {
+                        $tokens[] = new Token(TokenKind::Number, $col, $raw, (float) $raw);
+                        $i = $end;
+                    }
+                    continue;
+                }
+                throw new CalcException("invalid number literal near '$ch'", $col);
+            }
+
+            if (ctype_alpha($ch) || $ch === '_') {
+                if (preg_match('/\G[A-Za-z_][A-Za-z0-9_]*/', $input, $m, 0, $i) === 1) {
+                    $ident = $m[0];
+                    $tokens[] = new Token(TokenKind::Ident, $col, $ident);
+                    $i += strlen($ident);
+                    continue;
+                }
+            }
+
+            throw new CalcException("unexpected character '$ch'", $col);
+        }
+
+        $tokens[] = new Token(TokenKind::Eof, $len + 1);
+        return $tokens;
+    }
+}
```

</details>

<details open>
<summary><b>calcus/php/src/Parser.php</b> <code>(added, +4.3kB: -0 +162)</code></summary>

```diff
@@ -1,0 +1,162 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Calcus;
+
+/**
+ * Recursive-descent parser building an explicit AST with right-associative `^`.
+ */
+final class Parser
+{
+    /**
+     * @param list<Token> $tokens
+     */
+    public function __construct(
+        private readonly array $tokens,
+        private int $pos = 0,
+    ) {}
+
+    public function parse(): ExprNode
+    {
+        $node = $this->parseExpr();
+        $tok = $this->peek();
+        if ($tok->kind !== TokenKind::Eof) {
+            throw new CalcException('unexpected trailing token', $tok->col);
+        }
+        return $node;
+    }
+
+    private function peek(): Token
+    {
+        return $this->tokens[$this->pos];
+    }
+
+    private function advance(): Token
+    {
+        return $this->tokens[$this->pos++];
+    }
+
+    private function parseExpr(): ExprNode
+    {
+        $left = $this->parseTerm();
+
+        while (true) {
+            $tok = $this->peek();
+            if ($tok->kind === TokenKind::Plus || $tok->kind === TokenKind::Minus) {
+                $this->advance();
+                $right = $this->parseTerm();
+                $left = new BinaryNode($tok->lexeme, $left, $right, $tok->col);
+            } else {
+                break;
+            }
+        }
+
+        return $left;
+    }
+
+    private function parseTerm(): ExprNode
+    {
+        $left = $this->parseUnary();
+
+        while (true) {
+            $tok = $this->peek();
+            if (
+                $tok->kind === TokenKind::Star
+                || $tok->kind === TokenKind::Slash
+                || $tok->kind === TokenKind::Percent
+            ) {
+                $this->advance();
+                $right = $this->parseUnary();
+                $left = new BinaryNode($tok->lexeme, $left, $right, $tok->col);
+            } else {
+                break;
+            }
+        }
+
+        return $left;
+    }
+
+    private function parseUnary(): ExprNode
+    {
+        $tok = $this->peek();
+        if ($tok->kind === TokenKind::Plus || $tok->kind === TokenKind::Minus) {
+            $this->advance();
+            return new UnaryNode($tok->lexeme, $this->parseUnary(), $tok->col);
+        }
+        return $this->parsePower();
+    }
+
+    private function parsePower(): ExprNode
+    {
+        $base = $this->parsePrimary();
+        $tok = $this->peek();
+        if ($tok->kind === TokenKind::Caret) {
+            $this->advance();
+            // Right-associative and allows signed exponents such as `10 ^ -7`.
+            $exp = $this->parseUnary();
+            return new BinaryNode('^', $base, $exp, $tok->col);
+        }
+        return $base;
+    }
+
+    private function parsePrimary(): ExprNode
+    {
+        $tok = $this->peek();
+
+        if ($tok->kind === TokenKind::Number) {
+            $this->advance();
+            return new NumberNode(Complex::real($tok->value));
+        }
+
+        if ($tok->kind === TokenKind::Imaginary) {
+            $this->advance();
+            return new NumberNode(Complex::imag($tok->value));
+        }
+
+        if ($tok->kind === TokenKind::Ident) {
+            $this->advance();
+            if ($this->peek()->kind === TokenKind::LParen) {
+                return $this->parseCall($tok);
+            }
+            return new ConstNode($tok->lexeme, $tok->col);
+        }
+
+        if ($tok->kind === TokenKind::LParen) {
+            $open = $this->advance();
+            $inner = $this->parseExpr();
+            if ($this->peek()->kind !== TokenKind::RParen) {
+                throw new CalcException("expected closing ')'", $open->col);
+            }
+            $this->advance();
+            return $inner;
+        }
+
+        if ($tok->kind === TokenKind::Eof) {
+            throw new CalcException('unexpected end of expression', $tok->col);
+        }
+
+        throw new CalcException('unexpected token', $tok->col);
+    }
+
+    private function parseCall(Token $ident): CallNode
+    {
+        $open = $this->advance();
+        $args = [];
+
+        if ($this->peek()->kind !== TokenKind::RParen) {
+            $args[] = $this->parseExpr();
+            while ($this->peek()->kind === TokenKind::Comma) {
+                $this->advance();
+                $args[] = $this->parseExpr();
+            }
+        }
+
+        if ($this->peek()->kind !== TokenKind::RParen) {
+            throw new CalcException("expected closing ')'", $open->col);
+        }
+        $this->advance();
+
+        return new CallNode($ident->lexeme, $args, $ident->col);
+    }
+}
```

</details>

<details open>
<summary><b>calcus/php/src/Token.php</b> <code>(added, +486B: -0 +32)</code></summary>

```diff
@@ -1,0 +1,32 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Calcus;
+
+enum TokenKind
+{
+    case Number;
+    case Imaginary;
+    case Ident;
+    case Plus;
+    case Minus;
+    case Star;
+    case Slash;
+    case Percent;
+    case Caret;
+    case LParen;
+    case RParen;
+    case Comma;
+    case Eof;
+}
+
+final readonly class Token
+{
+    public function __construct(
+        public TokenKind $kind,
+        public int $col,
+        public string $lexeme = '',
+        public float $value = 0.0,
+    ) {}
+}
```

</details>
