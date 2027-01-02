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

// Real formatting edge cases.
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
assertCalcError(fn () => formatComplex(new Complex(1.0, INF)), 'error: result is not finite', 'format complex INF');

// Complex formatting & arithmetic branches.
assertSameValue('i', formatComplex(Complex::imag(1.0)), 'unit imaginary');
assertSameValue('-i', formatComplex(Complex::imag(-1.0)), 'neg unit imaginary');
assertSameValue('2.5i', formatComplex(Complex::imag(2.5)), 'scaled imaginary');
assertSameValue('1 + i', formatComplex(new Complex(1.0, 1.0)), 'mixed +i');
assertSameValue('1 - 3i', formatComplex(new Complex(1.0, -3.0)), 'mixed -3i');
assertSameValue('0.2 + 0.4i', formatComplex(evaluate('1 / (1 - 2i)')), 'smith division |c| < |d|');
assertSameValue('0.3 - 0.1i', formatComplex(evaluate('1 / (3 + i)')), 'smith division |c| >= |d|');
assertSameValue('0', formatComplex(evaluate('sqrt(0)')), 'sqrt(0)');
assertSameValue('-i', formatComplex(evaluate('sqrt(-1 - 0i) * -1')), 'sqrt negative real');
assertSameValue('1 - 2i', formatComplex(evaluate('sqrt(-3 - 4i)')), 'sqrt lower half-plane');
assertSameValue('2i', formatComplex(evaluate('sqrt(-4)')), 'sqrt(-4)');
assertSameValue('0', formatComplex(evaluate('0 ^ 3')), '0^positive');
assertSameValue('0.207879576', formatComplex(evaluate('i ^ i')), 'i^i');
assertSameValue('0', formatComplex(evaluate('log10(1)')), 'log10(1)');
assertSameValue('1', formatComplex(evaluate('exp(0)')), 'exp(0)');
assertSameValue('1.5', formatComplex(evaluate('7.5 % 3')), 'floating point modulo');
assertSameValue('-2', formatComplex(evaluate('--2 - +4')), 'stacked unary signs');
assertSameValue('1.5', formatComplex(evaluate('1e0 + .5')), 'exponent and leading dot');
assertSameValue('3.5', formatComplex(evaluate(" \t 1.25\r\n + 2.25 ")), 'whitespace characters');
assertSameValue('1', formatComplex(evaluate('im(1 + 2.5e0i) - 1.5')), 'scientific imag literal');

// Error branches.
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
assertCalcError(fn () => evaluate('min(1)'), "function 'min' expects 2 arguments", 'binary arity');
assertCalcError(fn () => evaluate('ln(0)'), 'logarithm of zero', 'ln(0)');
assertCalcError(fn () => evaluate('log10(0)'), 'logarithm of zero', 'log10(0)');
assertCalcError(fn () => evaluate('0 ^ -1'), 'zero raised to non-positive', '0^-1');
assertCalcError(fn () => evaluate('0 ^ i'), 'zero raised to non-positive or imaginary', '0^i');
assertCalcError(fn () => evaluate('ceil(i)'), 'ceil requires real operand', 'ceil(i)');
assertCalcError(fn () => evaluate('round(i)'), 'round requires real operand', 'round(i)');
assertCalcError(fn () => evaluate('min(i, 1)'), 'min requires real operand', 'min(i,1)');
assertCalcError(fn () => evaluate('max(1, i)'), 'max requires real operand', 'max(1,i)');
assertCalcError(fn () => evaluate('1e309 + 1e309'), 'error: result is not finite', 'overflow');

// CLI direct invocation.
assertSameValue(2, main([]), 'missing arg exits 2');
assertSameValue(1, main(['1 + @']), 'invalid char exits 1');
assertSameValue(0, main(['--', '-2 + 5']), 'double dash exits 0');

echo "ok ({$passed} assertions)\n";
