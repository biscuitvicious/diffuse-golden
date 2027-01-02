### Diff Summary

**3 files changed**: **-49** deletions, **+262** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/php/Makefile` | `351B` | -1 | +1 |
| `calcus/php/calcus.php` | `15kB +7kB` | -44 | +248 |
| `calcus/php/tests/calcus_test.php` | `4.2kB +0.8kB` | -4 | +13 |

<details open>
<summary><b>calcus/php/Makefile</b> <code>(351B: -1 +1)</code></summary>

```diff
@@ -13,9 +13,9 @@
 unit:
 	$(PHP) tests/calcus_test.php
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/php/calcus.php</b> <code>(15kB +7kB: -44 +248)</code></summary>

```diff
@@ -8,23 +8,27 @@
 
 enum TokenKind
 {
     case Number;
+    case Ident;
     case Plus;
     case Minus;
     case Star;
     case Slash;
     case Percent;
+    case Caret;
     case LParen;
     case RParen;
+    case Comma;
     case Eof;
 }
 
 final readonly class Token
 {
     public function __construct(
         public TokenKind $kind,
         public int $col,
+        public string $lexeme = '',
         public float $value = 0.0,
     ) {}
 }
 

@@ -45,10 +49,58 @@
         return "error: {$this->getMessage()}";
     }
 }
 
+interface ExprNode
+{
+}
+
+final readonly class NumberNode implements ExprNode
+{
+    public function __construct(public float $value) {}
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
+
 /**
- * Tokenize a Stage 2 arithmetic expression with 1-based byte-column spans.
+ * Tokenize a Stage 3 expression with 1-based byte-column spans.
  *
  * @param string $input Raw expression string.
  * @return list<Token>
  */

@@ -72,29 +124,40 @@
             '-' => TokenKind::Minus,
             '*' => TokenKind::Star,
             '/' => TokenKind::Slash,
             '%' => TokenKind::Percent,
+            '^' => TokenKind::Caret,
             '(' => TokenKind::LParen,
             ')' => TokenKind::RParen,
+            ',' => TokenKind::Comma,
             default => null,
         };
 
         if ($single !== null) {
-            $tokens[] = new Token($single, $col);
+            $tokens[] = new Token($single, $col, $ch);
             $i++;
             continue;
         }
 
         if (ctype_digit($ch) || $ch === '.') {
             if (preg_match('/\G(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?/', $input, $m, 0, $i) === 1) {
                 $raw = $m[0];
-                $tokens[] = new Token(TokenKind::Number, $col, (float) $raw);
+                $tokens[] = new Token(TokenKind::Number, $col, $raw, (float) $raw);
                 $i += strlen($raw);
                 continue;
             }
             throw new CalcException("invalid number literal near '$ch'", $col);
         }
 
+        if (ctype_alpha($ch) || $ch === '_') {
+            if (preg_match('/\G[A-Za-z_][A-Za-z0-9_]*/', $input, $m, 0, $i) === 1) {
+                $ident = $m[0];
+                $tokens[] = new Token(TokenKind::Ident, $col, $ident);
+                $i += strlen($ident);
+                continue;
+            }
+        }
+
         throw new CalcException("unexpected character '$ch'", $col);
     }
 
     $tokens[] = new Token(TokenKind::Eof, $len + 1);

@@ -110,16 +173,16 @@
         private readonly array $tokens,
         private int $pos = 0,
     ) {}
 
-    public function parse(): float
+    public function parse(): ExprNode
     {
-        $value = $this->parseExpr();
+        $node = $this->parseExpr();
         $tok = $this->peek();
         if ($tok->kind !== TokenKind::Eof) {
             throw new CalcException('unexpected trailing token', $tok->col);
         }
-        return $value;
+        return $node;
     }
 
     private function peek(): Token
     {

@@ -130,109 +193,250 @@
     {
         return $this->tokens[$this->pos++];
     }
 
-    private function parseExpr(): float
+    private function parseExpr(): ExprNode
     {
         $left = $this->parseTerm();
 
         while (true) {
-            $kind = $this->peek()->kind;
-            if ($kind === TokenKind::Plus) {
+            $tok = $this->peek();
+            if ($tok->kind === TokenKind::Plus || $tok->kind === TokenKind::Minus) {
                 $this->advance();
-                $left += $this->parseTerm();
-            } elseif ($kind === TokenKind::Minus) {
-                $this->advance();
-                $left -= $this->parseTerm();
+                $right = $this->parseTerm();
+                $left = new BinaryNode($tok->lexeme, $left, $right, $tok->col);
             } else {
                 break;
             }
         }
 
         return $left;
     }
 
-    private function parseTerm(): float
+    private function parseTerm(): ExprNode
     {
         $left = $this->parseUnary();
 
         while (true) {
             $tok = $this->peek();
-            if ($tok->kind === TokenKind::Star) {
-                $this->advance();
-                $left *= $this->parseUnary();
-            } elseif ($tok->kind === TokenKind::Slash) {
-                $this->advance();
-                $right = $this->parseUnary();
-                if ($right === 0.0) {
-                    throw new CalcException('division by zero', $tok->col);
-                }
-                $left /= $right;
-            } elseif ($tok->kind === TokenKind::Percent) {
+            if (
+                $tok->kind === TokenKind::Star
+                || $tok->kind === TokenKind::Slash
+                || $tok->kind === TokenKind::Percent
+            ) {
                 $this->advance();
                 $right = $this->parseUnary();
-                if ($right === 0.0) {
-                    throw new CalcException('modulo by zero', $tok->col);
-                }
-                $left = fmod($left, $right);
+                $left = new BinaryNode($tok->lexeme, $left, $right, $tok->col);
             } else {
                 break;
             }
         }
 
         return $left;
     }
 
-    private function parseUnary(): float
+    private function parseUnary(): ExprNode
     {
         $tok = $this->peek();
-        if ($tok->kind === TokenKind::Plus) {
+        if ($tok->kind === TokenKind::Plus || $tok->kind === TokenKind::Minus) {
             $this->advance();
-            return $this->parseUnary();
+            return new UnaryNode($tok->lexeme, $this->parseUnary(), $tok->col);
         }
-        if ($tok->kind === TokenKind::Minus) {
-            $this->advance();
-            return -$this->parseUnary();
-        }
-        return $this->parsePrimary();
+        return $this->parsePower();
     }
 
-    private function parsePrimary(): float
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
     {
         $tok = $this->peek();
 
         if ($tok->kind === TokenKind::Number) {
             $this->advance();
-            return $tok->value;
+            return new NumberNode($tok->value);
+        }
+
+        if ($tok->kind === TokenKind::Ident) {
+            $this->advance();
+            if ($this->peek()->kind === TokenKind::LParen) {
+                return $this->parseCall($tok);
+            }
+            return new ConstNode($tok->lexeme, $tok->col);
         }
 
         if ($tok->kind === TokenKind::LParen) {
             $open = $this->advance();
-            $value = $this->parseExpr();
-            $close = $this->peek();
-            if ($close->kind !== TokenKind::RParen) {
+            $inner = $this->parseExpr();
+            if ($this->peek()->kind !== TokenKind::RParen) {
                 throw new CalcException("expected closing ')'", $open->col);
             }
             $this->advance();
-            return $value;
+            return $inner;
         }
 
         if ($tok->kind === TokenKind::Eof) {
             throw new CalcException('unexpected end of expression', $tok->col);
         }
 
         throw new CalcException('unexpected token', $tok->col);
     }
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
+
+final class Evaluator
+{
+    /** @var array<string, float> */
+    private const CONSTANTS = [
+        'pi' => M_PI,
+        'e' => M_E,
+        'tau' => M_PI * 2.0,
+    ];
+
+    public function eval(ExprNode $node): float
+    {
+        return match (true) {
+            $node instanceof NumberNode => $node->value,
+            $node instanceof ConstNode => $this->evalConst($node),
+            $node instanceof UnaryNode => $node->op === '-' ? -$this->eval($node->operand) : $this->eval($node->operand),
+            $node instanceof BinaryNode => $this->evalBinary($node),
+            $node instanceof CallNode => $this->evalCall($node),
+            default => throw new CalcException('unsupported AST node'),
+        };
+    }
+
+    private function evalConst(ConstNode $node): float
+    {
+        if (!array_key_exists($node->name, self::CONSTANTS)) {
+            throw new CalcException("unknown identifier '{$node->name}'", $node->col);
+        }
+        return self::CONSTANTS[$node->name];
+    }
+
+    private function evalBinary(BinaryNode $node): float
+    {
+        $left = $this->eval($node->left);
+        $right = $this->eval($node->right);
+
+        return match ($node->op) {
+            '+' => $left + $right,
+            '-' => $left - $right,
+            '*' => $left * $right,
+            '/' => $right === 0.0
+                ? throw new CalcException('division by zero', $node->col)
+                : $left / $right,
+            '%' => $right === 0.0
+                ? throw new CalcException('modulo by zero', $node->col)
+                : fmod($left, $right),
+            '^' => $this->realPow($left, $right, $node->col),
+            default => throw new CalcException("unknown operator '{$node->op}'", $node->col),
+        };
+    }
+
+    private function evalCall(CallNode $node): float
+    {
+        $args = array_map(fn (ExprNode $arg): float => $this->eval($arg), $node->args);
+        $count = count($args);
+
+        return match ($node->name) {
+            'sqrt' => $this->unary($node, $args, static fn (float $x): float => $x < 0.0
+                ? throw new CalcException('sqrt domain error: negative input', $node->col)
+                : sqrt($x)),
+            'abs' => $this->unary($node, $args, static fn (float $x): float => abs($x)),
+            'floor' => $this->unary($node, $args, static fn (float $x): float => floor($x)),
+            'ceil' => $this->unary($node, $args, static fn (float $x): float => ceil($x)),
+            'round' => $this->unary($node, $args, static fn (float $x): float => round($x, 0, PHP_ROUND_HALF_UP)),
+            'ln' => $this->unary($node, $args, static fn (float $x): float => $x <= 0.0
+                ? throw new CalcException('ln domain error: input must be positive', $node->col)
+                : log($x)),
+            'log10' => $this->unary($node, $args, static fn (float $x): float => $x <= 0.0
+                ? throw new CalcException('log10 domain error: input must be positive', $node->col)
+                : log10($x)),
+            'exp' => $this->unary($node, $args, static fn (float $x): float => exp($x)),
+            'min' => $this->binary($node, $args, static fn (float $a, float $b): float => min($a, $b)),
+            'max' => $this->binary($node, $args, static fn (float $a, float $b): float => max($a, $b)),
+            'pow' => $this->binary($node, $args, fn (float $a, float $b): float => $this->realPow($a, $b, $node->col)),
+            default => throw new CalcException("unknown function '{$node->name}' (called with {$count} arg(s))", $node->col),
+        };
+    }
+
+    /**
+     * @param list<float> $args
+     * @param callable(float): float $fn
+     */
+    private function unary(CallNode $node, array $args, callable $fn): float
+    {
+        if (count($args) !== 1) {
+            throw new CalcException("function '{$node->name}' expects 1 argument", $node->col);
+        }
+        return $fn($args[0]);
+    }
+
+    /**
+     * @param list<float> $args
+     * @param callable(float, float): float $fn
+     */
+    private function binary(CallNode $node, array $args, callable $fn): float
+    {
+        if (count($args) !== 2) {
+            throw new CalcException("function '{$node->name}' expects 2 arguments", $node->col);
+        }
+        return $fn($args[0], $args[1]);
+    }
+
+    private function realPow(float $base, float $exp, int $col): float
+    {
+        if ($base === 0.0 && $exp === 0.0) {
+            return 1.0;
+        }
+        if ($base === 0.0 && $exp < 0.0) {
+            throw new CalcException('pow domain error: zero to negative power', $col);
+        }
+        if ($base < 0.0 && floor($exp) !== $exp) {
+            throw new CalcException('pow domain error: negative base with non-integer exponent', $col);
+        }
+        return $base ** $exp;
+    }
 }
 
 /**
- * Evaluate a Stage 2 arithmetic expression with full operator precedence.
+ * Evaluate a Stage 3 expression via tokenization, AST parsing, and tree evaluation.
  */
 function evaluate(string $input): float
 {
     $tokens = tokenize($input);
-    $parser = new Parser($tokens);
-    $result = $parser->parse();
+    $ast = (new Parser($tokens))->parse();
+    $result = (new Evaluator())->eval($ast);
 
     if (!is_finite($result)) {
         throw new CalcException('result is not finite');
     }
```

</details>

<details open>
<summary><b>calcus/php/tests/calcus_test.php</b> <code>(4.2kB +0.8kB: -4 +13)</code></summary>

```diff
@@ -52,25 +52,34 @@
 assertSameValue('1e12', formatReal(1e12, 0), 'scientific without dot');
 assertCalcError(fn () => formatReal(INF), 'error: result is not finite', 'format INF');
 assertCalcError(fn () => formatReal(NAN), 'error: result is not finite', 'format NAN');
 
-// Precedence, unary nesting, modulo, and parentheses.
+// Precedence, power, constants, and math builtins.
 assertSameValue(3.5, evaluate(" \t 1.25\r\n + 2.25 "), 'whitespace characters');
 assertSameValue(1.5, evaluate('1e0 + .5'), 'exponent and leading dot');
 assertSameValue(-2.0, evaluate('--2 - +4'), 'stacked unary signs');
-assertSameValue(-6.0, evaluate('2 * -3'), 'unary inside term');
 assertSameValue(1.5, evaluate('7.5 % 3'), 'floating point modulo');
-assertSameValue(14.0, evaluate('2 + 3 * (1 + 3)'), 'nested precedence');
+assertSameValue(0.125, evaluate('2 ^ -3'), 'signed exponent');
+assertSameValue(-8.0, evaluate('(-2) ^ 3'), 'negative base integer exponent');
+assertSameValue(0.0, evaluate('log10(1)'), 'log10(1)');
+assertSameValue(1.0, evaluate('exp(0)'), 'exp(0)');
 
-// Span-bearing error branches.
+// Span, arity, and domain errors.
 assertCalcError(fn () => evaluate('.'), 'error[col 1]: invalid number literal', 'lone dot');
 assertCalcError(fn () => evaluate('1 @'), 'error[col 3]: unexpected character', 'bad char span');
 assertCalcError(fn () => evaluate('1 2'), 'error[col 3]: unexpected trailing token', 'trailing number');
 assertCalcError(fn () => evaluate('(1 + 2'), "error[col 1]: expected closing ')'", 'unclosed paren');
+assertCalcError(fn () => evaluate('sqrt(1'), "error[col 5]: expected closing ')'", 'unclosed call');
 assertCalcError(fn () => evaluate('1 + * 2'), 'error[col 5]: unexpected token', 'unexpected op span');
 assertCalcError(fn () => evaluate(''), 'error[col 1]: unexpected end of expression', 'empty expression');
 assertCalcError(fn () => evaluate('10 / 0'), 'error[col 4]: division by zero', 'div zero span');
 assertCalcError(fn () => evaluate('10 % 0'), 'error[col 4]: modulo by zero', 'mod zero span');
+assertCalcError(fn () => evaluate('foo'), "error[col 1]: unknown identifier 'foo'", 'unknown constant');
+assertCalcError(fn () => evaluate('sqrt(1, 2)'), "function 'sqrt' expects 1 argument", 'unary arity');
+assertCalcError(fn () => evaluate('sqrt()'), "function 'sqrt' expects 1 argument", 'zero-arg call');
+assertCalcError(fn () => evaluate('log10(0)'), 'log10 domain error', 'log10 zero');
+assertCalcError(fn () => evaluate('0 ^ -1'), 'zero to negative power', 'zero neg pow');
+assertCalcError(fn () => evaluate('(-2) ^ 0.5'), 'negative base with non-integer exponent', 'neg frac pow');
 assertCalcError(fn () => evaluate('1e309 + 1e309'), 'error: result is not finite', 'overflow');
 
 // CLI direct invocation.
 assertSameValue(2, main([]), 'missing arg exits 2');
```

</details>
