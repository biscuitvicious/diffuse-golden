### Diff Summary

**3 files changed**: **-88** deletions, **+324** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/php/Makefile` | `351B` | -1 | +1 |
| `calcus/php/calcus.php` | `21kB +6kB` | -72 | +290 |
| `calcus/php/tests/calcus_test.php` | `6kB +1.6kB` | -15 | +33 |

<details open>
<summary><b>calcus/php/Makefile</b> <code>(351B: -1 +1)</code></summary>

```diff
@@ -13,9 +13,9 @@
 unit:
 	$(PHP) tests/calcus_test.php
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/php/calcus.php</b> <code>(21kB +6kB: -72 +290)</code></summary>

```diff
@@ -8,8 +8,9 @@
 
 enum TokenKind
 {
     case Number;
+    case Imaginary;
     case Ident;
     case Plus;
     case Minus;
     case Star;

@@ -49,15 +50,199 @@
         return "error: {$this->getMessage()}";
     }
 }
 
+/**
+ * Normalize IEEE-754 negative zero to positive zero for branch-cut stability.
+ */
+function normalizeZero(float $value): float
+{
+    return $value == 0.0 ? 0.0 : $value;
+}
+
+/**
+ * Immutable IEEE-754 binary64 complex number value.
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
+}
+
 interface ExprNode
 {
 }
 
 final readonly class NumberNode implements ExprNode
 {
-    public function __construct(public float $value) {}
+    public function __construct(public Complex $value) {}
 }
 
 final readonly class ConstNode implements ExprNode
 {

@@ -98,9 +283,9 @@
     ) {}
 }
 
 /**
- * Tokenize a Stage 3 expression with 1-based byte-column spans.
+ * Tokenize a Stage 4 expression with imaginary literals and 1-based byte columns.
  *
  * @param string $input Raw expression string.
  * @return list<Token>
  */

@@ -140,10 +325,20 @@
 
         if (ctype_digit($ch) || $ch === '.') {
             if (preg_match('/\G(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?/', $input, $m, 0, $i) === 1) {
                 $raw = $m[0];
-                $tokens[] = new Token(TokenKind::Number, $col, $raw, (float) $raw);
-                $i += strlen($raw);
+                $end = $i + strlen($raw);
+                $isImag = $end < $len
+                    && $input[$end] === 'i'
+                    && ($end + 1 >= $len || !(ctype_alnum($input[$end + 1]) || $input[$end + 1] === '_'));
+
+                if ($isImag) {
+                    $tokens[] = new Token(TokenKind::Imaginary, $col, $raw . 'i', (float) $raw);
+                    $i = $end + 1;
+                } else {
+                    $tokens[] = new Token(TokenKind::Number, $col, $raw, (float) $raw);
+                    $i = $end;
+                }
                 continue;
             }
             throw new CalcException("invalid number literal near '$ch'", $col);
         }

@@ -262,9 +457,14 @@
         $tok = $this->peek();
 
         if ($tok->kind === TokenKind::Number) {
             $this->advance();
-            return new NumberNode($tok->value);
+            return new NumberNode(Complex::real($tok->value));
+        }
+
+        if ($tok->kind === TokenKind::Imaginary) {
+            $this->advance();
+            return new NumberNode(Complex::imag($tok->value));
         }
 
         if ($tok->kind === TokenKind::Ident) {
             $this->advance();

@@ -314,131 +514,117 @@
 }
 
 final class Evaluator
 {
-    /** @var array<string, float> */
-    private const CONSTANTS = [
-        'pi' => M_PI,
-        'e' => M_E,
-        'tau' => M_PI * 2.0,
-    ];
-
-    public function eval(ExprNode $node): float
+    public function eval(ExprNode $node): Complex
     {
         return match (true) {
             $node instanceof NumberNode => $node->value,
             $node instanceof ConstNode => $this->evalConst($node),
-            $node instanceof UnaryNode => $node->op === '-' ? -$this->eval($node->operand) : $this->eval($node->operand),
+            $node instanceof UnaryNode => $node->op === '-' ? $this->eval($node->operand)->neg() : $this->eval($node->operand),
             $node instanceof BinaryNode => $this->evalBinary($node),
             $node instanceof CallNode => $this->evalCall($node),
             default => throw new CalcException('unsupported AST node'),
         };
     }
 
-    private function evalConst(ConstNode $node): float
+    private function evalConst(ConstNode $node): Complex
     {
-        if (!array_key_exists($node->name, self::CONSTANTS)) {
-            throw new CalcException("unknown identifier '{$node->name}'", $node->col);
-        }
-        return self::CONSTANTS[$node->name];
+        return match ($node->name) {
+            'pi' => Complex::real(M_PI),
+            'e' => Complex::real(M_E),
+            'tau' => Complex::real(M_PI * 2.0),
+            'i' => Complex::imag(1.0),
+            default => throw new CalcException("unknown identifier '{$node->name}'", $node->col),
+        };
     }
 
-    private function evalBinary(BinaryNode $node): float
+    private function evalBinary(BinaryNode $node): Complex
     {
         $left = $this->eval($node->left);
         $right = $this->eval($node->right);
 
         return match ($node->op) {
-            '+' => $left + $right,
-            '-' => $left - $right,
-            '*' => $left * $right,
-            '/' => $right === 0.0
-                ? throw new CalcException('division by zero', $node->col)
-                : $left / $right,
-            '%' => $right === 0.0
-                ? throw new CalcException('modulo by zero', $node->col)
-                : fmod($left, $right),
-            '^' => $this->realPow($left, $right, $node->col),
+            '+' => $left->add($right),
+            '-' => $left->sub($right),
+            '*' => $left->mul($right),
+            '/' => $left->div($right, $node->col),
+            '%' => $this->realModulo($left, $right, $node->col),
+            '^' => $left->pow($right, $node->col),
             default => throw new CalcException("unknown operator '{$node->op}'", $node->col),
         };
     }
 
-    private function evalCall(CallNode $node): float
+    private function realModulo(Complex $left, Complex $right, int $col): Complex
     {
-        $args = array_map(fn (ExprNode $arg): float => $this->eval($arg), $node->args);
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
         $count = count($args);
 
         return match ($node->name) {
-            'sqrt' => $this->unary($node, $args, static fn (float $x): float => $x < 0.0
-                ? throw new CalcException('sqrt domain error: negative input', $node->col)
-                : sqrt($x)),
-            'abs' => $this->unary($node, $args, static fn (float $x): float => abs($x)),
-            'floor' => $this->unary($node, $args, static fn (float $x): float => floor($x)),
-            'ceil' => $this->unary($node, $args, static fn (float $x): float => ceil($x)),
-            'round' => $this->unary($node, $args, static fn (float $x): float => round($x, 0, PHP_ROUND_HALF_UP)),
-            'ln' => $this->unary($node, $args, static fn (float $x): float => $x <= 0.0
-                ? throw new CalcException('ln domain error: input must be positive', $node->col)
-                : log($x)),
-            'log10' => $this->unary($node, $args, static fn (float $x): float => $x <= 0.0
-                ? throw new CalcException('log10 domain error: input must be positive', $node->col)
-                : log10($x)),
-            'exp' => $this->unary($node, $args, static fn (float $x): float => exp($x)),
-            'min' => $this->binary($node, $args, static fn (float $a, float $b): float => min($a, $b)),
-            'max' => $this->binary($node, $args, static fn (float $a, float $b): float => max($a, $b)),
-            'pow' => $this->binary($node, $args, fn (float $a, float $b): float => $this->realPow($a, $b, $node->col)),
+            'sqrt' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->sqrt()),
+            'abs' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->modulus())),
+            'conj' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->conj()),
+            're' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->re)),
+            'im' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->im)),
+            'arg' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real($z->arg())),
+            'exp' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->exp()),
+            'ln' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->ln($node->col)),
+            'log10' => $this->unary($node, $args, static fn (Complex $z): Complex => $z->log10($node->col)),
+            'floor' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real(floor($z->requireReal('floor', $node->col)))),
+            'ceil' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real(ceil($z->requireReal('ceil', $node->col)))),
+            'round' => $this->unary($node, $args, static fn (Complex $z): Complex => Complex::real(round($z->requireReal('round', $node->col), 0, PHP_ROUND_HALF_UP))),
+            'min' => $this->binary($node, $args, static fn (Complex $a, Complex $b): Complex => Complex::real(min($a->requireReal('min', $node->col), $b->requireReal('min', $node->col)))),
+            'max' => $this->binary($node, $args, static fn (Complex $a, Complex $b): Complex => Complex::real(max($a->requireReal('max', $node->col), $b->requireReal('max', $node->col)))),
+            'pow' => $this->binary($node, $args, static fn (Complex $a, Complex $b): Complex => $a->pow($b, $node->col)),
             default => throw new CalcException("unknown function '{$node->name}' (called with {$count} arg(s))", $node->col),
         };
     }
 
     /**
-     * @param list<float> $args
-     * @param callable(float): float $fn
+     * @param list<Complex> $args
+     * @param callable(Complex): Complex $fn
      */
-    private function unary(CallNode $node, array $args, callable $fn): float
+    private function unary(CallNode $node, array $args, callable $fn): Complex
     {
         if (count($args) !== 1) {
             throw new CalcException("function '{$node->name}' expects 1 argument", $node->col);
         }
         return $fn($args[0]);
     }
 
     /**
-     * @param list<float> $args
-     * @param callable(float, float): float $fn
+     * @param list<Complex> $args
+     * @param callable(Complex, Complex): Complex $fn
      */
-    private function binary(CallNode $node, array $args, callable $fn): float
+    private function binary(CallNode $node, array $args, callable $fn): Complex
     {
         if (count($args) !== 2) {
             throw new CalcException("function '{$node->name}' expects 2 arguments", $node->col);
         }
         return $fn($args[0], $args[1]);
     }
-
-    private function realPow(float $base, float $exp, int $col): float
-    {
-        if ($base === 0.0 && $exp === 0.0) {
-            return 1.0;
-        }
-        if ($base === 0.0 && $exp < 0.0) {
-            throw new CalcException('pow domain error: zero to negative power', $col);
-        }
-        if ($base < 0.0 && floor($exp) !== $exp) {
-            throw new CalcException('pow domain error: negative base with non-integer exponent', $col);
-        }
-        return $base ** $exp;
-    }
 }
 
 /**
- * Evaluate a Stage 3 expression via tokenization, AST parsing, and tree evaluation.
+ * Evaluate a Stage 4 expression to a finite complex value.
  */
-function evaluate(string $input): float
+function evaluate(string $input): Complex
 {
     $tokens = tokenize($input);
     $ast = (new Parser($tokens))->parse();
     $result = (new Evaluator())->eval($ast);
 
-    if (!is_finite($result)) {
+    if (!$result->isFinite()) {
         throw new CalcException('result is not finite');
     }
 
     return $result;

@@ -504,8 +690,40 @@
 
     return "{$mantissa}e{$expSign}{$exponent}";
 }
 
+/**
+ * Format a finite complex value in canonical `calcus` representation.
+ */
+function formatComplex(Complex $value, int $precision = DEFAULT_PRECISION): string
+{
+    if (!$value->isFinite()) {
+        throw new CalcException('result is not finite');
+    }
+
+    $re = snapZero($value->re);
+    $im = snapZero($value->im);
+
+    if ($im === 0.0) {
+        return formatReal($re, $precision);
+    }
+
+    if ($re === 0.0) {
+        if (abs($im - 1.0) < ZERO_EPSILON) {
+            return 'i';
+        }
+        if (abs($im + 1.0) < ZERO_EPSILON) {
+            return '-i';
+        }
+        return formatReal($im, $precision) . 'i';
+    }
+
+    $sign = $im > 0.0 ? '+' : '-';
+    $absIm = abs($im);
+    $mag = abs($absIm - 1.0) < ZERO_EPSILON ? 'i' : formatReal($absIm, $precision) . 'i';
+    return formatReal($re, $precision) . " {$sign} {$mag}";
+}
+
 /**
  * Execute the CLI with the provided argv slice (excluding program name).
  *
  * @param list<string> $argv

@@ -531,9 +749,9 @@
     $expr = implode(' ', $exprParts);
 
     try {
         $value = evaluate($expr);
-        fwrite(STDOUT, formatReal($value) . "\n");
+        fwrite(STDOUT, formatComplex($value) . "\n");
         return 0;
     } catch (CalcException $e) {
         fwrite(STDERR, $e->format() . "\n");
         return 1;
```

</details>

<details open>
<summary><b>calcus/php/tests/calcus_test.php</b> <code>(6kB +1.6kB: -15 +33)</code></summary>

```diff
@@ -39,9 +39,9 @@
     fwrite(STDERR, "FAIL: {$label}: expected CalcException containing '{$needle}'\n");
     exit(1);
 }
 
-// Formatting edge cases.
+// Real formatting edge cases.
 assertSameValue('0', formatReal(0.0), 'exact zero');
 assertSameValue('0', formatReal(-0.0), 'negative zero');
 assertSameValue('0', formatReal(5e-13), 'snap small positive');
 assertSameValue('0', formatReal(-5e-13), 'snap small negative');

@@ -51,20 +51,33 @@
 assertSameValue('10000000000', formatReal(1e10, 0), 'trimFraction without dot');
 assertSameValue('1e12', formatReal(1e12, 0), 'scientific without dot');
 assertCalcError(fn () => formatReal(INF), 'error: result is not finite', 'format INF');
 assertCalcError(fn () => formatReal(NAN), 'error: result is not finite', 'format NAN');
+assertCalcError(fn () => formatComplex(new Complex(1.0, INF)), 'error: result is not finite', 'format complex INF');
 
-// Precedence, power, constants, and math builtins.
-assertSameValue(3.5, evaluate(" \t 1.25\r\n + 2.25 "), 'whitespace characters');
-assertSameValue(1.5, evaluate('1e0 + .5'), 'exponent and leading dot');
-assertSameValue(-2.0, evaluate('--2 - +4'), 'stacked unary signs');
-assertSameValue(1.5, evaluate('7.5 % 3'), 'floating point modulo');
-assertSameValue(0.125, evaluate('2 ^ -3'), 'signed exponent');
-assertSameValue(-8.0, evaluate('(-2) ^ 3'), 'negative base integer exponent');
-assertSameValue(0.0, evaluate('log10(1)'), 'log10(1)');
-assertSameValue(1.0, evaluate('exp(0)'), 'exp(0)');
+// Complex formatting & arithmetic branches.
+assertSameValue('i', formatComplex(Complex::imag(1.0)), 'unit imaginary');
+assertSameValue('-i', formatComplex(Complex::imag(-1.0)), 'neg unit imaginary');
+assertSameValue('2.5i', formatComplex(Complex::imag(2.5)), 'scaled imaginary');
+assertSameValue('1 + i', formatComplex(new Complex(1.0, 1.0)), 'mixed +i');
+assertSameValue('1 - 3i', formatComplex(new Complex(1.0, -3.0)), 'mixed -3i');
+assertSameValue('0.2 + 0.4i', formatComplex(evaluate('1 / (1 - 2i)')), 'smith division |c| < |d|');
+assertSameValue('0.3 - 0.1i', formatComplex(evaluate('1 / (3 + i)')), 'smith division |c| >= |d|');
+assertSameValue('0', formatComplex(evaluate('sqrt(0)')), 'sqrt(0)');
+assertSameValue('-i', formatComplex(evaluate('sqrt(-1 - 0i) * -1')), 'sqrt negative real');
+assertSameValue('1 - 2i', formatComplex(evaluate('sqrt(-3 - 4i)')), 'sqrt lower half-plane');
+assertSameValue('2i', formatComplex(evaluate('sqrt(-4)')), 'sqrt(-4)');
+assertSameValue('0', formatComplex(evaluate('0 ^ 3')), '0^positive');
+assertSameValue('0.207879576', formatComplex(evaluate('i ^ i')), 'i^i');
+assertSameValue('0', formatComplex(evaluate('log10(1)')), 'log10(1)');
+assertSameValue('1', formatComplex(evaluate('exp(0)')), 'exp(0)');
+assertSameValue('1.5', formatComplex(evaluate('7.5 % 3')), 'floating point modulo');
+assertSameValue('-2', formatComplex(evaluate('--2 - +4')), 'stacked unary signs');
+assertSameValue('1.5', formatComplex(evaluate('1e0 + .5')), 'exponent and leading dot');
+assertSameValue('3.5', formatComplex(evaluate(" \t 1.25\r\n + 2.25 ")), 'whitespace characters');
+assertSameValue('1', formatComplex(evaluate('im(1 + 2.5e0i) - 1.5')), 'scientific imag literal');
 
-// Span, arity, and domain errors.
+// Error branches.
 assertCalcError(fn () => evaluate('.'), 'error[col 1]: invalid number literal', 'lone dot');
 assertCalcError(fn () => evaluate('1 @'), 'error[col 3]: unexpected character', 'bad char span');
 assertCalcError(fn () => evaluate('1 2'), 'error[col 3]: unexpected trailing token', 'trailing number');
 assertCalcError(fn () => evaluate('(1 + 2'), "error[col 1]: expected closing ')'", 'unclosed paren');

@@ -74,12 +87,17 @@
 assertCalcError(fn () => evaluate('10 / 0'), 'error[col 4]: division by zero', 'div zero span');
 assertCalcError(fn () => evaluate('10 % 0'), 'error[col 4]: modulo by zero', 'mod zero span');
 assertCalcError(fn () => evaluate('foo'), "error[col 1]: unknown identifier 'foo'", 'unknown constant');
 assertCalcError(fn () => evaluate('sqrt(1, 2)'), "function 'sqrt' expects 1 argument", 'unary arity');
-assertCalcError(fn () => evaluate('sqrt()'), "function 'sqrt' expects 1 argument", 'zero-arg call');
-assertCalcError(fn () => evaluate('log10(0)'), 'log10 domain error', 'log10 zero');
-assertCalcError(fn () => evaluate('0 ^ -1'), 'zero to negative power', 'zero neg pow');
-assertCalcError(fn () => evaluate('(-2) ^ 0.5'), 'negative base with non-integer exponent', 'neg frac pow');
+assertCalcError(fn () => evaluate('min(1)'), "function 'min' expects 2 arguments", 'binary arity');
+assertCalcError(fn () => evaluate('ln(0)'), 'logarithm of zero', 'ln(0)');
+assertCalcError(fn () => evaluate('log10(0)'), 'logarithm of zero', 'log10(0)');
+assertCalcError(fn () => evaluate('0 ^ -1'), 'zero raised to non-positive', '0^-1');
+assertCalcError(fn () => evaluate('0 ^ i'), 'zero raised to non-positive or imaginary', '0^i');
+assertCalcError(fn () => evaluate('ceil(i)'), 'ceil requires real operand', 'ceil(i)');
+assertCalcError(fn () => evaluate('round(i)'), 'round requires real operand', 'round(i)');
+assertCalcError(fn () => evaluate('min(i, 1)'), 'min requires real operand', 'min(i,1)');
+assertCalcError(fn () => evaluate('max(1, i)'), 'max requires real operand', 'max(1,i)');
 assertCalcError(fn () => evaluate('1e309 + 1e309'), 'error: result is not finite', 'overflow');
 
 // CLI direct invocation.
 assertSameValue(2, main([]), 'missing arg exits 2');
```

</details>
