<?php

declare(strict_types=1);

require_once __DIR__ . '/../calcus.php';

$passed = 0;

/**
 * Assert strict equality and count assertions.
 */
function assertSameValue(mixed $expected, mixed $actual, string $label): void
{
    global $passed;
    if ($expected !== $actual) {
        fwrite(STDERR, "FAIL: {$label}: expected " . var_export($expected, true) . ', got ' . var_export($actual, true) . "\n");
        exit(1);
    }
    $passed++;
}

/**
 * Assert that a callable throws CalcException containing the expected substring.
 */
function assertCalcError(callable $fn, string $needle, string $label): void
{
    global $passed;
    try {
        $fn();
    } catch (CalcException $e) {
        if (!str_contains($e->getMessage(), $needle)) {
            fwrite(STDERR, "FAIL: {$label}: expected error containing '{$needle}', got '{$e->getMessage()}'\n");
            exit(1);
        }
        $passed++;
        return;
    }
    fwrite(STDERR, "FAIL: {$label}: expected CalcException containing '{$needle}'\n");
    exit(1);
}

// Formatting edge cases not covered by Stage 1 black-box vectors.
assertSameValue('0', formatReal(0.0), 'exact zero');
assertSameValue('0', formatReal(-0.0), 'negative zero');
assertSameValue('0', formatReal(5e-13), 'snap small positive');
assertSameValue('0', formatReal(-5e-13), 'snap small negative');
assertSameValue('0', formatReal(-1e-6, 4), 'fixed rounding to -0');
assertSameValue('1e12', formatReal(1e12), 'scientific large boundary');
assertSameValue('2.5e-7', formatReal(2.5e-7), 'scientific small');
assertSameValue('10000000000', formatReal(1e10, 0), 'trimFraction without dot');
assertSameValue('1e12', formatReal(1e12, 0), 'scientific without dot');
assertCalcError(fn () => formatReal(INF), 'not finite', 'format INF');
assertCalcError(fn () => formatReal(NAN), 'not finite', 'format NAN');

// Lexer and parser branches.
assertSameValue(3.5, evaluate(" \t 1.25\r\n + 2.25 "), 'whitespace characters');
assertSameValue(1.5, evaluate('1e0 + .5'), 'exponent and leading dot');
assertSameValue(-2.0, evaluate('--2 - +4'), 'stacked unary signs');
assertCalcError(fn () => evaluate('.'), 'invalid number literal', 'lone dot');
assertCalcError(fn () => evaluate('1 2'), 'unexpected trailing token', 'trailing number');
assertCalcError(fn () => evaluate('1e309 + 1e309'), 'not finite', 'overflow');
assertCalcError(fn () => evaluate(''), 'expected number', 'empty expression');

// CLI direct invocation.
assertSameValue(2, main([]), 'missing arg exits 2');
assertSameValue(1, main(['1 + @']), 'invalid char exits 1');
assertSameValue(0, main(['--', '-2 + 5']), 'double dash exits 0');

echo "ok ({$passed} assertions)\n";
