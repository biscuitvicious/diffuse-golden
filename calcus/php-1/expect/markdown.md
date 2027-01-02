### Diff Summary

**4 files changed**: **-0** deletions, **+347** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/php/Makefile` | `added, +351B` | -0 | +22 |
| `calcus/php/README.md` | `added, +197B` | -0 | +16 |
| `calcus/php/calcus.php` | `added, +5kB` | -0 | +240 |
| `calcus/php/tests/calcus_test.php` | `added, +2.6kB` | -0 | +69 |

<details open>
<summary><b>calcus/php/Makefile</b> <code>(added, +351B: -0 +22)</code></summary>

```diff
@@ -1,0 +1,22 @@
+PHP    ?= php
+PYTHON ?= python3
+SCRIPT := ./calcus.php
+
+.PHONY: all lint unit acceptance test clean
+
+all: lint
+
+lint:
+	$(PHP) -l calcus.php
+	for f in tests/*.php; do $(PHP) -l "$$f" || exit 1; done
+
+unit:
+	$(PHP) tests/calcus_test.php
+
+acceptance:
+	$(PYTHON) ../harness/run_acceptance.py --stage 1 -- $(SCRIPT)
+
+test: lint unit acceptance
+
+clean:
+	@:
```

</details>

<details open>
<summary><b>calcus/php/README.md</b> <code>(added, +197B: -0 +16)</code></summary>

```diff
@@ -1,0 +1,16 @@
+# calcus (PHP)
+
+Pure PHP 8.3+ implementation of `calcus` using only the PHP standard library.
+
+## Usage
+
+```sh
+./calcus.php "1 + 2"
+./calcus.php -- -5 + 8
+```
+
+## Verification
+
+```sh
+make test
+```
```

</details>

<details open>
<summary><b>calcus/php/calcus.php</b> <code>(added, +5kB: -0 +240)</code></summary>

```diff
@@ -1,0 +1,240 @@
+#!/usr/bin/env php
+<?php
+
+declare(strict_types=1);
+
+const ZERO_EPSILON = 1e-12;
+const DEFAULT_PRECISION = 9;
+
+enum TokenKind
+{
+    case Number;
+    case Plus;
+    case Minus;
+    case Eof;
+}
+
+final readonly class Token
+{
+    public function __construct(
+        public TokenKind $kind,
+        public float $value = 0.0,
+    ) {}
+}
+
+final class CalcException extends RuntimeException
+{
+}
+
+/**
+ * Tokenize a Stage 1 arithmetic expression containing numbers, `+`, and `-`.
+ *
+ * @param string $input Raw expression string.
+ * @return list<Token>
+ */
+function tokenize(string $input): array
+{
+    $tokens = [];
+    $len = strlen($input);
+    $i = 0;
+
+    while ($i < $len) {
+        $ch = $input[$i];
+
+        if ($ch === ' ' || $ch === "\t" || $ch === "\n" || $ch === "\r") {
+            $i++;
+            continue;
+        }
+
+        if ($ch === '+') {
+            $tokens[] = new Token(TokenKind::Plus);
+            $i++;
+            continue;
+        }
+
+        if ($ch === '-') {
+            $tokens[] = new Token(TokenKind::Minus);
+            $i++;
+            continue;
+        }
+
+        if (ctype_digit($ch) || $ch === '.') {
+            if (preg_match('/\G(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?/', $input, $m, 0, $i) === 1) {
+                $raw = $m[0];
+                $tokens[] = new Token(TokenKind::Number, (float) $raw);
+                $i += strlen($raw);
+                continue;
+            }
+            throw new CalcException("invalid number literal near '$ch'");
+        }
+
+        throw new CalcException("unexpected character '$ch'");
+    }
+
+    $tokens[] = new Token(TokenKind::Eof);
+    return $tokens;
+}
+
+/**
+ * Parse a unary-signed primary number literal.
+ *
+ * @param list<Token> $tokens
+ */
+function parseSignedNumber(array $tokens, int &$pos): float
+{
+    $sign = 1.0;
+
+    while (true) {
+        $kind = $tokens[$pos]->kind;
+        if ($kind === TokenKind::Plus) {
+            $pos++;
+        } elseif ($kind === TokenKind::Minus) {
+            $sign = -$sign;
+            $pos++;
+        } else {
+            break;
+        }
+    }
+
+    $tok = $tokens[$pos];
+    if ($tok->kind !== TokenKind::Number) {
+        throw new CalcException('expected number');
+    }
+
+    $pos++;
+    return $sign * $tok->value;
+}
+
+/**
+ * Evaluate a Stage 1 expression (binary `+` and `-`, unary `+` and `-`).
+ */
+function evaluate(string $input): float
+{
+    $tokens = tokenize($input);
+    $pos = 0;
+
+    $result = parseSignedNumber($tokens, $pos);
+
+    while (true) {
+        $kind = $tokens[$pos]->kind;
+        if ($kind === TokenKind::Plus) {
+            $pos++;
+            $result += parseSignedNumber($tokens, $pos);
+        } elseif ($kind === TokenKind::Minus) {
+            $pos++;
+            $result -= parseSignedNumber($tokens, $pos);
+        } else {
+            break;
+        }
+    }
+
+    if ($tokens[$pos]->kind !== TokenKind::Eof) {
+        throw new CalcException('unexpected trailing token');
+    }
+
+    if (!is_finite($result)) {
+        throw new CalcException('result is not finite');
+    }
+
+    return $result;
+}
+
+/**
+ * Snap near-zero values to exact `+0.0` to eliminate `-0` and residual noise.
+ */
+function snapZero(float $value): float
+{
+    return abs($value) < ZERO_EPSILON ? 0.0 : $value;
+}
+
+/**
+ * Strip trailing zeros and any trailing decimal point from a fractional string.
+ */
+function trimFraction(string $text): string
+{
+    if (!str_contains($text, '.')) {
+        return $text;
+    }
+
+    $trimmed = rtrim($text, '0');
+    return rtrim($trimmed, '.');
+}
+
+/**
+ * Format a finite real value in canonical `calcus` representation.
+ */
+function formatReal(float $value, int $precision = DEFAULT_PRECISION): string
+{
+    if (!is_finite($value)) {
+        throw new CalcException('result is not finite');
+    }
+
+    $snapped = snapZero($value);
+    if ($snapped === 0.0) {
+        return '0';
+    }
+
+    $abs = abs($snapped);
+    if ($abs >= 1e-6 && $abs < 1e12) {
+        $out = trimFraction(sprintf("%.{$precision}f", $snapped));
+        return ($out === '-0' || $out === '') ? '0' : $out;
+    }
+
+    $sci = sprintf("%.{$precision}e", $snapped);
+    [$mantissa, $exponent] = explode('e', strtolower($sci), 2);
+    $mantissa = trimFraction($mantissa);
+
+    $expSign = '';
+    if (str_starts_with($exponent, '-')) {
+        $expSign = '-';
+        $exponent = substr($exponent, 1);
+    } elseif (str_starts_with($exponent, '+')) {
+        $exponent = substr($exponent, 1);
+    }
+
+    $exponent = ltrim($exponent, '0');
+    if ($exponent === '') {
+        $exponent = '0';
+    }
+
+    return "{$mantissa}e{$expSign}{$exponent}";
+}
+
+/**
+ * Execute the CLI with the provided argv slice (excluding program name).
+ *
+ * @param list<string> $argv
+ */
+function main(array $argv): int
+{
+    $exprParts = [];
+    $endOfOptions = false;
+
+    foreach ($argv as $arg) {
+        if (!$endOfOptions && $arg === '--') {
+            $endOfOptions = true;
+            continue;
+        }
+        $exprParts[] = $arg;
+    }
+
+    if ($exprParts === []) {
+        fwrite(STDERR, "usage: calcus [--] <EXPR>...\n");
+        return 2;
+    }
+
+    $expr = implode(' ', $exprParts);
+
+    try {
+        $value = evaluate($expr);
+        fwrite(STDOUT, formatReal($value) . "\n");
+        return 0;
+    } catch (CalcException $e) {
+        fwrite(STDERR, 'error: ' . $e->getMessage() . "\n");
+        return 1;
+    }
+}
+
+if (PHP_SAPI === 'cli' && isset($_SERVER['SCRIPT_FILENAME']) && realpath($_SERVER['SCRIPT_FILENAME']) === __FILE__) {
+    exit(main(array_slice($argv, 1)));
+}
```

</details>

<details open>
<summary><b>calcus/php/tests/calcus_test.php</b> <code>(added, +2.6kB: -0 +69)</code></summary>

```diff
@@ -1,0 +1,69 @@
+<?php
+
+declare(strict_types=1);
+
+require_once __DIR__ . '/../calcus.php';
+
+$passed = 0;
+
+/**
+ * Assert strict equality and count assertions.
+ */
+function assertSameValue(mixed $expected, mixed $actual, string $label): void
+{
+    global $passed;
+    if ($expected !== $actual) {
+        fwrite(STDERR, "FAIL: {$label}: expected " . var_export($expected, true) . ', got ' . var_export($actual, true) . "\n");
+        exit(1);
+    }
+    $passed++;
+}
+
+/**
+ * Assert that a callable throws CalcException containing the expected substring.
+ */
+function assertCalcError(callable $fn, string $needle, string $label): void
+{
+    global $passed;
+    try {
+        $fn();
+    } catch (CalcException $e) {
+        if (!str_contains($e->getMessage(), $needle)) {
+            fwrite(STDERR, "FAIL: {$label}: expected error containing '{$needle}', got '{$e->getMessage()}'\n");
+            exit(1);
+        }
+        $passed++;
+        return;
+    }
+    fwrite(STDERR, "FAIL: {$label}: expected CalcException containing '{$needle}'\n");
+    exit(1);
+}
+
+// Formatting edge cases not covered by Stage 1 black-box vectors.
+assertSameValue('0', formatReal(0.0), 'exact zero');
+assertSameValue('0', formatReal(-0.0), 'negative zero');
+assertSameValue('0', formatReal(5e-13), 'snap small positive');
+assertSameValue('0', formatReal(-5e-13), 'snap small negative');
+assertSameValue('0', formatReal(-1e-6, 4), 'fixed rounding to -0');
+assertSameValue('1e12', formatReal(1e12), 'scientific large boundary');
+assertSameValue('2.5e-7', formatReal(2.5e-7), 'scientific small');
+assertSameValue('10000000000', formatReal(1e10, 0), 'trimFraction without dot');
+assertSameValue('1e12', formatReal(1e12, 0), 'scientific without dot');
+assertCalcError(fn () => formatReal(INF), 'not finite', 'format INF');
+assertCalcError(fn () => formatReal(NAN), 'not finite', 'format NAN');
+
+// Lexer and parser branches.
+assertSameValue(3.5, evaluate(" \t 1.25\r\n + 2.25 "), 'whitespace characters');
+assertSameValue(1.5, evaluate('1e0 + .5'), 'exponent and leading dot');
+assertSameValue(-2.0, evaluate('--2 - +4'), 'stacked unary signs');
+assertCalcError(fn () => evaluate('.'), 'invalid number literal', 'lone dot');
+assertCalcError(fn () => evaluate('1 2'), 'unexpected trailing token', 'trailing number');
+assertCalcError(fn () => evaluate('1e309 + 1e309'), 'not finite', 'overflow');
+assertCalcError(fn () => evaluate(''), 'expected number', 'empty expression');
+
+// CLI direct invocation.
+assertSameValue(2, main([]), 'missing arg exits 2');
+assertSameValue(1, main(['1 + @']), 'invalid char exits 1');
+assertSameValue(0, main(['--', '-2 + 5']), 'double dash exits 0');
+
+echo "ok ({$passed} assertions)\n";
```

</details>
