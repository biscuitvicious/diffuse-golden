### Diff Summary

**3 files changed**: **-59** deletions, **+171** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/php/Makefile` | `351B` | -1 | +1 |
| `calcus/php/calcus.php` | `8kB +2.9kB` | -47 | +148 |
| `calcus/php/tests/calcus_test.php` | `3.4kB +0.8kB` | -11 | +22 |

<details open>
<summary><b>calcus/php/Makefile</b> <code>(351B: -1 +1)</code></summary>

```diff
@@ -13,9 +13,9 @@
 unit:
 	$(PHP) tests/calcus_test.php
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 1 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/php/calcus.php</b> <code>(8kB +2.9kB: -47 +148)</code></summary>

```diff
@@ -10,25 +10,45 @@
 {
     case Number;
     case Plus;
     case Minus;
+    case Star;
+    case Slash;
+    case Percent;
+    case LParen;
+    case RParen;
     case Eof;
 }
 
 final readonly class Token
 {
     public function __construct(
         public TokenKind $kind,
+        public int $col,
         public float $value = 0.0,
     ) {}
 }
 
 final class CalcException extends RuntimeException
 {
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
 }
 
 /**
- * Tokenize a Stage 1 arithmetic expression containing numbers, `+`, and `-`.
+ * Tokenize a Stage 2 arithmetic expression with 1-based byte-column spans.
  *
  * @param string $input Raw expression string.
  * @return list<Token>
  */

@@ -39,99 +59,180 @@
     $i = 0;
 
     while ($i < $len) {
         $ch = $input[$i];
+        $col = $i + 1;
 
         if ($ch === ' ' || $ch === "\t" || $ch === "\n" || $ch === "\r") {
             $i++;
             continue;
         }
 
-        if ($ch === '+') {
-            $tokens[] = new Token(TokenKind::Plus);
-            $i++;
-            continue;
-        }
+        $single = match ($ch) {
+            '+' => TokenKind::Plus,
+            '-' => TokenKind::Minus,
+            '*' => TokenKind::Star,
+            '/' => TokenKind::Slash,
+            '%' => TokenKind::Percent,
+            '(' => TokenKind::LParen,
+            ')' => TokenKind::RParen,
+            default => null,
+        };
 
-        if ($ch === '-') {
-            $tokens[] = new Token(TokenKind::Minus);
+        if ($single !== null) {
+            $tokens[] = new Token($single, $col);
             $i++;
             continue;
         }
 
         if (ctype_digit($ch) || $ch === '.') {
             if (preg_match('/\G(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?/', $input, $m, 0, $i) === 1) {
                 $raw = $m[0];
-                $tokens[] = new Token(TokenKind::Number, (float) $raw);
+                $tokens[] = new Token(TokenKind::Number, $col, (float) $raw);
                 $i += strlen($raw);
                 continue;
             }
-            throw new CalcException("invalid number literal near '$ch'");
+            throw new CalcException("invalid number literal near '$ch'", $col);
         }
 
-        throw new CalcException("unexpected character '$ch'");
+        throw new CalcException("unexpected character '$ch'", $col);
     }
 
-    $tokens[] = new Token(TokenKind::Eof);
+    $tokens[] = new Token(TokenKind::Eof, $len + 1);
     return $tokens;
 }
 
-/**
- * Parse a unary-signed primary number literal.
- *
- * @param list<Token> $tokens
- */
-function parseSignedNumber(array $tokens, int &$pos): float
+final class Parser
 {
-    $sign = 1.0;
+    /**
+     * @param list<Token> $tokens
+     */
+    public function __construct(
+        private readonly array $tokens,
+        private int $pos = 0,
+    ) {}
 
-    while (true) {
-        $kind = $tokens[$pos]->kind;
-        if ($kind === TokenKind::Plus) {
-            $pos++;
-        } elseif ($kind === TokenKind::Minus) {
-            $sign = -$sign;
-            $pos++;
-        } else {
-            break;
+    public function parse(): float
+    {
+        $value = $this->parseExpr();
+        $tok = $this->peek();
+        if ($tok->kind !== TokenKind::Eof) {
+            throw new CalcException('unexpected trailing token', $tok->col);
         }
+        return $value;
     }
 
-    $tok = $tokens[$pos];
-    if ($tok->kind !== TokenKind::Number) {
-        throw new CalcException('expected number');
+    private function peek(): Token
+    {
+        return $this->tokens[$this->pos];
     }
 
-    $pos++;
-    return $sign * $tok->value;
+    private function advance(): Token
+    {
+        return $this->tokens[$this->pos++];
+    }
+
+    private function parseExpr(): float
+    {
+        $left = $this->parseTerm();
+
+        while (true) {
+            $kind = $this->peek()->kind;
+            if ($kind === TokenKind::Plus) {
+                $this->advance();
+                $left += $this->parseTerm();
+            } elseif ($kind === TokenKind::Minus) {
+                $this->advance();
+                $left -= $this->parseTerm();
+            } else {
+                break;
+            }
+        }
+
+        return $left;
+    }
+
+    private function parseTerm(): float
+    {
+        $left = $this->parseUnary();
+
+        while (true) {
+            $tok = $this->peek();
+            if ($tok->kind === TokenKind::Star) {
+                $this->advance();
+                $left *= $this->parseUnary();
+            } elseif ($tok->kind === TokenKind::Slash) {
+                $this->advance();
+                $right = $this->parseUnary();
+                if ($right === 0.0) {
+                    throw new CalcException('division by zero', $tok->col);
+                }
+                $left /= $right;
+            } elseif ($tok->kind === TokenKind::Percent) {
+                $this->advance();
+                $right = $this->parseUnary();
+                if ($right === 0.0) {
+                    throw new CalcException('modulo by zero', $tok->col);
+                }
+                $left = fmod($left, $right);
+            } else {
+                break;
+            }
+        }
+
+        return $left;
+    }
+
+    private function parseUnary(): float
+    {
+        $tok = $this->peek();
+        if ($tok->kind === TokenKind::Plus) {
+            $this->advance();
+            return $this->parseUnary();
+        }
+        if ($tok->kind === TokenKind::Minus) {
+            $this->advance();
+            return -$this->parseUnary();
+        }
+        return $this->parsePrimary();
+    }
+
+    private function parsePrimary(): float
+    {
+        $tok = $this->peek();
+
+        if ($tok->kind === TokenKind::Number) {
+            $this->advance();
+            return $tok->value;
+        }
+
+        if ($tok->kind === TokenKind::LParen) {
+            $open = $this->advance();
+            $value = $this->parseExpr();
+            $close = $this->peek();
+            if ($close->kind !== TokenKind::RParen) {
+                throw new CalcException("expected closing ')'", $open->col);
+            }
+            $this->advance();
+            return $value;
+        }
+
+        if ($tok->kind === TokenKind::Eof) {
+            throw new CalcException('unexpected end of expression', $tok->col);
+        }
+
+        throw new CalcException('unexpected token', $tok->col);
+    }
 }
 
 /**
- * Evaluate a Stage 1 expression (binary `+` and `-`, unary `+` and `-`).
+ * Evaluate a Stage 2 arithmetic expression with full operator precedence.
  */
 function evaluate(string $input): float
 {
     $tokens = tokenize($input);
-    $pos = 0;
-
-    $result = parseSignedNumber($tokens, $pos);
-
-    while (true) {
-        $kind = $tokens[$pos]->kind;
-        if ($kind === TokenKind::Plus) {
-            $pos++;
-            $result += parseSignedNumber($tokens, $pos);
-        } elseif ($kind === TokenKind::Minus) {
-            $pos++;
-            $result -= parseSignedNumber($tokens, $pos);
-        } else {
-            break;
-        }
-    }
-
-    if ($tokens[$pos]->kind !== TokenKind::Eof) {
-        throw new CalcException('unexpected trailing token');
-    }
+    $parser = new Parser($tokens);
+    $result = $parser->parse();
 
     if (!is_finite($result)) {
         throw new CalcException('result is not finite');
     }

@@ -229,9 +330,9 @@
         $value = evaluate($expr);
         fwrite(STDOUT, formatReal($value) . "\n");
         return 0;
     } catch (CalcException $e) {
-        fwrite(STDERR, 'error: ' . $e->getMessage() . "\n");
+        fwrite(STDERR, $e->format() . "\n");
         return 1;
     }
 }
 
```

</details>

<details open>
<summary><b>calcus/php/tests/calcus_test.php</b> <code>(3.4kB +0.8kB: -11 +22)</code></summary>

```diff
@@ -19,18 +19,19 @@
     $passed++;
 }
 
 /**
- * Assert that a callable throws CalcException containing the expected substring.
+ * Assert that a callable throws CalcException with the expected formatted diagnostic.
  */
 function assertCalcError(callable $fn, string $needle, string $label): void
 {
     global $passed;
     try {
         $fn();
     } catch (CalcException $e) {
-        if (!str_contains($e->getMessage(), $needle)) {
-            fwrite(STDERR, "FAIL: {$label}: expected error containing '{$needle}', got '{$e->getMessage()}'\n");
+        $formatted = $e->format();
+        if (!str_contains($formatted, $needle)) {
+            fwrite(STDERR, "FAIL: {$label}: expected error containing '{$needle}', got '{$formatted}'\n");
             exit(1);
         }
         $passed++;
         return;

@@ -38,9 +39,9 @@
     fwrite(STDERR, "FAIL: {$label}: expected CalcException containing '{$needle}'\n");
     exit(1);
 }
 
-// Formatting edge cases not covered by Stage 1 black-box vectors.
+// Formatting edge cases.
 assertSameValue('0', formatReal(0.0), 'exact zero');
 assertSameValue('0', formatReal(-0.0), 'negative zero');
 assertSameValue('0', formatReal(5e-13), 'snap small positive');
 assertSameValue('0', formatReal(-5e-13), 'snap small negative');

@@ -48,19 +49,29 @@
 assertSameValue('1e12', formatReal(1e12), 'scientific large boundary');
 assertSameValue('2.5e-7', formatReal(2.5e-7), 'scientific small');
 assertSameValue('10000000000', formatReal(1e10, 0), 'trimFraction without dot');
 assertSameValue('1e12', formatReal(1e12, 0), 'scientific without dot');
-assertCalcError(fn () => formatReal(INF), 'not finite', 'format INF');
-assertCalcError(fn () => formatReal(NAN), 'not finite', 'format NAN');
+assertCalcError(fn () => formatReal(INF), 'error: result is not finite', 'format INF');
+assertCalcError(fn () => formatReal(NAN), 'error: result is not finite', 'format NAN');
 
-// Lexer and parser branches.
+// Precedence, unary nesting, modulo, and parentheses.
 assertSameValue(3.5, evaluate(" \t 1.25\r\n + 2.25 "), 'whitespace characters');
 assertSameValue(1.5, evaluate('1e0 + .5'), 'exponent and leading dot');
 assertSameValue(-2.0, evaluate('--2 - +4'), 'stacked unary signs');
-assertCalcError(fn () => evaluate('.'), 'invalid number literal', 'lone dot');
-assertCalcError(fn () => evaluate('1 2'), 'unexpected trailing token', 'trailing number');
-assertCalcError(fn () => evaluate('1e309 + 1e309'), 'not finite', 'overflow');
-assertCalcError(fn () => evaluate(''), 'expected number', 'empty expression');
+assertSameValue(-6.0, evaluate('2 * -3'), 'unary inside term');
+assertSameValue(1.5, evaluate('7.5 % 3'), 'floating point modulo');
+assertSameValue(14.0, evaluate('2 + 3 * (1 + 3)'), 'nested precedence');
+
+// Span-bearing error branches.
+assertCalcError(fn () => evaluate('.'), 'error[col 1]: invalid number literal', 'lone dot');
+assertCalcError(fn () => evaluate('1 @'), 'error[col 3]: unexpected character', 'bad char span');
+assertCalcError(fn () => evaluate('1 2'), 'error[col 3]: unexpected trailing token', 'trailing number');
+assertCalcError(fn () => evaluate('(1 + 2'), "error[col 1]: expected closing ')'", 'unclosed paren');
+assertCalcError(fn () => evaluate('1 + * 2'), 'error[col 5]: unexpected token', 'unexpected op span');
+assertCalcError(fn () => evaluate(''), 'error[col 1]: unexpected end of expression', 'empty expression');
+assertCalcError(fn () => evaluate('10 / 0'), 'error[col 4]: division by zero', 'div zero span');
+assertCalcError(fn () => evaluate('10 % 0'), 'error[col 4]: modulo by zero', 'mod zero span');
+assertCalcError(fn () => evaluate('1e309 + 1e309'), 'error: result is not finite', 'overflow');
 
 // CLI direct invocation.
 assertSameValue(2, main([]), 'missing arg exits 2');
 assertSameValue(1, main(['1 + @']), 'invalid char exits 1');
```

</details>
