<?php

declare(strict_types=1);

require_once __DIR__ . '/../src/CalcException.php';
require_once __DIR__ . '/../src/Complex.php';
require_once __DIR__ . '/../src/Token.php';
require_once __DIR__ . '/../src/Lexer.php';
require_once __DIR__ . '/../src/Ast.php';
require_once __DIR__ . '/../src/Parser.php';
require_once __DIR__ . '/../src/Evaluator.php';
require_once __DIR__ . '/../src/Formatter.php';
require_once __DIR__ . '/../src/Cli.php';

use Calcus\CalcException;
use Calcus\Cli;
use Calcus\Complex;
use Calcus\Evaluator;
use Calcus\Formatter;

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
assertSameValue('0', Formatter::formatReal(0.0), 'exact zero');
assertSameValue('0', Formatter::formatReal(-0.0), 'negative zero');
assertSameValue('0', Formatter::formatReal(5e-13), 'snap small positive');
assertSameValue('0', Formatter::formatReal(-5e-13), 'snap small negative');
assertSameValue('0', Formatter::formatReal(-1e-6, 4), 'fixed rounding to -0');
assertSameValue('1e12', Formatter::formatReal(1e12), 'scientific large boundary');
assertSameValue('2.5e-7', Formatter::formatReal(2.5e-7), 'scientific small');
assertSameValue('10000000000', Formatter::formatReal(1e10, 0), 'trimFraction without dot');
assertSameValue('1e12', Formatter::formatReal(1e12, 0), 'scientific without dot');
assertCalcError(fn () => Formatter::formatReal(INF), 'error: result is not finite', 'format INF');
assertCalcError(fn () => Formatter::formatReal(NAN), 'error: result is not finite', 'format NAN');
assertCalcError(fn () => Formatter::formatComplex(new Complex(1.0, INF)), 'error: result is not finite', 'format complex INF');

// RFC 8259 JSON escaping.
assertSameValue(
    '{"expr":"\"1\"\\\\\\b\\f\\n\\r\\t\\u0001","real":1,"imag":0,"formatted":"1"}',
    Formatter::formatJson("\"1\"\\\x08\f\n\r\t\x01", Complex::real(1.0)),
    'json control escapes',
);

// Complex formatting & arithmetic branches.
assertSameValue('i', Formatter::formatComplex(Complex::imag(1.0)), 'unit imaginary');
assertSameValue('-i', Formatter::formatComplex(Complex::imag(-1.0)), 'neg unit imaginary');
assertSameValue('2.5i', Formatter::formatComplex(Complex::imag(2.5)), 'scaled imaginary');
assertSameValue('1 + i', Formatter::formatComplex(new Complex(1.0, 1.0)), 'mixed +i');
assertSameValue('1 - 3i', Formatter::formatComplex(new Complex(1.0, -3.0)), 'mixed -3i');
assertSameValue('0.2 + 0.4i', Formatter::formatComplex(Evaluator::evaluate('1 / (1 - 2i)')), 'smith division |c| < |d|');
assertSameValue('0.3 - 0.1i', Formatter::formatComplex(Evaluator::evaluate('1 / (3 + i)')), 'smith division |c| >= |d|');
assertSameValue('0', Formatter::formatComplex(Evaluator::evaluate('sqrt(0)')), 'sqrt(0)');
assertSameValue('1 - 2i', Formatter::formatComplex(Evaluator::evaluate('sqrt(-3 - 4i)')), 'sqrt lower half-plane');
assertSameValue('2i', Formatter::formatComplex(Evaluator::evaluate('sqrt(-4)')), 'sqrt(-4)');
assertSameValue('0', Formatter::formatComplex(Evaluator::evaluate('0 ^ 3')), '0^positive');
assertSameValue('0.207879576', Formatter::formatComplex(Evaluator::evaluate('i ^ i')), 'i^i');
assertSameValue('0', Formatter::formatComplex(Evaluator::evaluate('log10(1)')), 'log10(1)');
assertSameValue('1', Formatter::formatComplex(Evaluator::evaluate('exp(0)')), 'exp(0)');
assertSameValue('1.5', Formatter::formatComplex(Evaluator::evaluate('7.5 % 3')), 'floating point modulo');
assertSameValue('-2', Formatter::formatComplex(Evaluator::evaluate('--2 - +4')), 'stacked unary signs');
assertSameValue('1.5', Formatter::formatComplex(Evaluator::evaluate('1e0 + .5')), 'exponent and leading dot');
assertSameValue('3.5', Formatter::formatComplex(Evaluator::evaluate(" \t 1.25\r\n + 2.25 ")), 'whitespace characters');
assertSameValue('1', Formatter::formatComplex(Evaluator::evaluate('im(1 + 2.5e0i) - 1.5')), 'scientific imag literal');

// Real and complex trig / hyperbolic branches.
assertSameValue('1.570796327 - 1.316957897i', Formatter::formatComplex(Evaluator::evaluate('asin(2)')), 'complex asin');
assertSameValue('1.316957897i', Formatter::formatComplex(Evaluator::evaluate('acos(2)')), 'complex acos');
assertSameValue('1.017221968 + 0.402359478i', Formatter::formatComplex(Evaluator::evaluate('atan(1 + i)')), 'complex atan');
assertSameValue('1.175201194i', Formatter::formatComplex(Evaluator::evaluate('sin(i)')), 'complex sin');
assertSameValue('1.543080635', Formatter::formatComplex(Evaluator::evaluate('cos(i)')), 'complex cos');
assertSameValue('0.761594156i', Formatter::formatComplex(Evaluator::evaluate('tan(i)')), 'complex tan');
assertSameValue('0.841470985i', Formatter::formatComplex(Evaluator::evaluate('sinh(i)')), 'complex sinh');
assertSameValue('0.540302306', Formatter::formatComplex(Evaluator::evaluate('cosh(i)')), 'complex cosh');
assertSameValue('1.557407725i', Formatter::formatComplex(Evaluator::evaluate('tanh(i)')), 'complex tanh');
assertSameValue('0.761594156', Formatter::formatComplex(Evaluator::evaluate('tanh(1)')), 'real tanh');
assertSameValue('0.785398163', Formatter::formatComplex(Evaluator::evaluate('atan(1)')), 'real atan');
assertSameValue('0', Formatter::formatComplex(Evaluator::evaluate('acos(1)')), 'real acos');
assertSameValue('1.175201194i', Formatter::formatComplex(Evaluator::evaluate('sin(i)', true)), 'deg mode leaves complex unchanged');
assertSameValue('180', Formatter::formatComplex(Evaluator::evaluate('arg(-1)', true)), 'deg mode scales arg');
assertSameValue('90', Formatter::formatComplex(Evaluator::evaluate('acos(0)', true)), 'deg mode scales acos');
assertSameValue('1.316957897i', Formatter::formatComplex(Evaluator::evaluate('acos(2)', true)), 'deg mode leaves complex acos unchanged');

// Error branches.
assertCalcError(fn () => Evaluator::evaluate('.'), 'error[col 1]: invalid number literal', 'lone dot');
assertCalcError(fn () => Evaluator::evaluate('1 @'), 'error[col 3]: unexpected character', 'bad char span');
assertCalcError(fn () => Evaluator::evaluate('1 2'), 'error[col 3]: unexpected trailing token', 'trailing number');
assertCalcError(fn () => Evaluator::evaluate('(1 + 2'), "error[col 1]: expected closing ')'", 'unclosed paren');
assertCalcError(fn () => Evaluator::evaluate('sqrt(1'), "error[col 5]: expected closing ')'", 'unclosed call');
assertCalcError(fn () => Evaluator::evaluate('1 + * 2'), 'error[col 5]: unexpected token', 'unexpected op span');
assertCalcError(fn () => Evaluator::evaluate(''), 'error[col 1]: unexpected end of expression', 'empty expression');
assertCalcError(fn () => Evaluator::evaluate('10 / 0'), 'error[col 4]: division by zero', 'div zero span');
assertCalcError(fn () => Evaluator::evaluate('10 % 0'), 'error[col 4]: modulo by zero', 'mod zero span');
assertCalcError(fn () => Evaluator::evaluate('foo'), "error[col 1]: unknown identifier 'foo'", 'unknown constant');
assertCalcError(fn () => Evaluator::evaluate('sqrt(1, 2)'), "function 'sqrt' expects 1 argument", 'unary arity');
assertCalcError(fn () => Evaluator::evaluate('min(1)'), "function 'min' expects 2 arguments", 'binary arity');
assertCalcError(fn () => Evaluator::evaluate('ln(0)'), 'logarithm of zero', 'ln(0)');
assertCalcError(fn () => Evaluator::evaluate('log10(0)'), 'logarithm of zero', 'log10(0)');
assertCalcError(fn () => Evaluator::evaluate('0 ^ -1'), 'zero raised to non-positive', '0^-1');
assertCalcError(fn () => Evaluator::evaluate('0 ^ i'), 'zero raised to non-positive or imaginary', '0^i');
assertCalcError(fn () => Evaluator::evaluate('ceil(i)'), 'ceil requires real operand', 'ceil(i)');
assertCalcError(fn () => Evaluator::evaluate('round(i)'), 'round requires real operand', 'round(i)');
assertCalcError(fn () => Evaluator::evaluate('min(i, 1)'), 'min requires real operand', 'min(i,1)');
assertCalcError(fn () => Evaluator::evaluate('max(1, i)'), 'max requires real operand', 'max(1,i)');
assertCalcError(fn () => Evaluator::evaluate('atan(i)'), 'logarithm of zero', 'atan(i) pole');
assertCalcError(fn () => Evaluator::evaluate('1e309 + 1e309'), 'error: result is not finite', 'overflow');

// CLI direct invocation.
assertSameValue(2, Cli::run([]), 'missing arg exits 2');
assertSameValue(2, Cli::run(['--precision']), 'missing precision value exits 2');
assertSameValue(2, Cli::run(['--precision', 'abc', '1']), 'non-numeric precision exits 2');
assertSameValue(2, Cli::run(['--bogus', '1']), 'unknown flag exits 2');
assertSameValue(1, Cli::run(['1 + @']), 'invalid char exits 1');
assertSameValue(0, Cli::run(['-2', '+', '5']), 'leading negative number without --');
assertSameValue(0, Cli::run(['--', '-2 + 5']), 'double dash exits 0');
assertSameValue(0, Cli::run(['-h']), 'short help exits 0');
assertSameValue(0, Cli::run(['-V']), 'short version exits 0');
assertSameValue(0, Cli::run(['--json', '--precision', '2', '3 + 4i']), 'json with precision exits 0');

echo "ok ({$passed} assertions)\n";
