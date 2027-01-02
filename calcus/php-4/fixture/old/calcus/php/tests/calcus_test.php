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

// Precedence, power, constants, and math builtins.
assertSameValue(3.5, evaluate(" \t 1.25\r\n + 2.25 "), 'whitespace characters');
assertSameValue(1.5, evaluate('1e0 + .5'), 'exponent and leading dot');
assertSameValue(-2.0, evaluate('--2 - +4'), 'stacked unary signs');
assertSameValue(1.5, evaluate('7.5 % 3'), 'floating point modulo');
assertSameValue(0.125, evaluate('2 ^ -3'), 'signed exponent');
assertSameValue(-8.0, evaluate('(-2) ^ 3'), 'negative base integer exponent');
assertSameValue(0.0, evaluate('log10(1)'), 'log10(1)');
assertSameValue(1.0, evaluate('exp(0)'), 'exp(0)');

// Span, arity, and domain errors.
assertCalcError(fn () => evaluate('.'), 'error[col 1]: invalid number literal', 'lone dot');
assertCalcError(fn () => evaluate('1 @'), 'error[col 3]: unexpected character', 'bad char span');
assertCalcError(fn () => evaluate('1 2'), 'error[col 3]: unexpected trailing token', 'trailing number');
assertCalcError(fn () => evaluate('(1 + 2'), "error[col 1]: expected closing ')'", 'unclosed paren');
assertCalcError(fn () => evaluate('sqrt(1'), "error[col 5]: expected closing ')'", 'unclosed call');
assertCalcError(fn () => evaluate('1 + * 2'), 'error[col 5]: unexpected token', 'unexpected op span');
assertCalcError(fn () => evaluate(''), 'error[col 1]: unexpected end of expression', 'empty expression');
assertCalcError(fn () => evaluate('10 / 0'), 'error[col 4]: division by zero', 'div zero span');
assertCalcError(fn () => evaluate('10 % 0'), 'error[col 4]: modulo by zero', 'mod zero span');
assertCalcError(fn () => evaluate('foo'), "error[col 1]: unknown identifier 'foo'", 'unknown constant');
assertCalcError(fn () => evaluate('sqrt(1, 2)'), "function 'sqrt' expects 1 argument", 'unary arity');
assertCalcError(fn () => evaluate('sqrt()'), "function 'sqrt' expects 1 argument", 'zero-arg call');
assertCalcError(fn () => evaluate('log10(0)'), 'log10 domain error', 'log10 zero');
assertCalcError(fn () => evaluate('0 ^ -1'), 'zero to negative power', 'zero neg pow');
assertCalcError(fn () => evaluate('(-2) ^ 0.5'), 'negative base with non-integer exponent', 'neg frac pow');
assertCalcError(fn () => evaluate('1e309 + 1e309'), 'error: result is not finite', 'overflow');

// CLI direct invocation.
assertSameValue(2, main([]), 'missing arg exits 2');
assertSameValue(1, main(['1 + @']), 'invalid char exits 1');
assertSameValue(0, main(['--', '-2 + 5']), 'double dash exits 0');

echo "ok ({$passed} assertions)\n";
