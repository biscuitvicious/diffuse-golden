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
 * Assert that a callable throws CalcException with the expected formatted diagnostic.
 */
function assertCalcError(callable $fn, string $needle, string $label): void
{
    global $passed;
    try {
        $fn();
    } catch (CalcException $e) {
        $formatted = $e->format();
        if (!str_contains($formatted, $needle)) {
            fwrite(STDERR, "FAIL: {$label}: expected error containing '{$needle}', got '{$formatted}'\n");
            exit(1);
        }
        $passed++;
        return;
    }
    fwrite(STDERR, "FAIL: {$label}: expected CalcException containing '{$needle}'\n");
    exit(1);
}

// Formatting edge cases.
assertSameValue('0', formatReal(0.0), 'exact zero');
assertSameValue('0', formatReal(-0.0), 'negative zero');
assertSameValue('0', formatReal(5e-13), 'snap small positive');
assertSameValue('0', formatReal(-5e-13), 'snap small negative');
assertSameValue('0', formatReal(-1e-6, 4), 'fixed rounding to -0');
assertSameValue('1e12', formatReal(1e12), 'scientific large boundary');
assertSameValue('2.5e-7', formatReal(2.5e-7), 'scientific small');
assertSameValue('10000000000', formatReal(1e10, 0), 'trimFraction without dot');
assertSameValue('1e12', formatReal(1e12, 0), 'scientific without dot');
assertCalcError(fn () => formatReal(INF), 'error: result is not finite', 'format INF');
assertCalcError(fn () => formatReal(NAN), 'error: result is not finite', 'format NAN');

// Precedence, unary nesting, modulo, and parentheses.
assertSameValue(3.5, evaluate(" \t 1.25\r\n + 2.25 "), 'whitespace characters');
assertSameValue(1.5, evaluate('1e0 + .5'), 'exponent and leading dot');
assertSameValue(-2.0, evaluate('--2 - +4'), 'stacked unary signs');
assertSameValue(-6.0, evaluate('2 * -3'), 'unary inside term');
assertSameValue(1.5, evaluate('7.5 % 3'), 'floating point modulo');
assertSameValue(14.0, evaluate('2 + 3 * (1 + 3)'), 'nested precedence');

// Span-bearing error branches.
assertCalcError(fn () => evaluate('.'), 'error[col 1]: invalid number literal', 'lone dot');
assertCalcError(fn () => evaluate('1 @'), 'error[col 3]: unexpected character', 'bad char span');
assertCalcError(fn () => evaluate('1 2'), 'error[col 3]: unexpected trailing token', 'trailing number');
assertCalcError(fn () => evaluate('(1 + 2'), "error[col 1]: expected closing ')'", 'unclosed paren');
assertCalcError(fn () => evaluate('1 + * 2'), 'error[col 5]: unexpected token', 'unexpected op span');
assertCalcError(fn () => evaluate(''), 'error[col 1]: unexpected end of expression', 'empty expression');
assertCalcError(fn () => evaluate('10 / 0'), 'error[col 4]: division by zero', 'div zero span');
assertCalcError(fn () => evaluate('10 % 0'), 'error[col 4]: modulo by zero', 'mod zero span');
assertCalcError(fn () => evaluate('1e309 + 1e309'), 'error: result is not finite', 'overflow');

// CLI direct invocation.
assertSameValue(2, main([]), 'missing arg exits 2');
assertSameValue(1, main(['1 + @']), 'invalid char exits 1');
assertSameValue(0, main(['--', '-2 + 5']), 'double dash exits 0');

echo "ok ({$passed} assertions)\n";
