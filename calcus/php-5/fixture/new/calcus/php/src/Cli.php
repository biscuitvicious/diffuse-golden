<?php

declare(strict_types=1);

namespace Calcus;

/**
 * Command-line option parsing and dispatch for `calcus`.
 */
final class Cli
{
    public const VERSION = '1.0.0';

    /**
     * Execute the CLI with the provided argv slice (excluding program name).
     *
     * @param list<string> $argv
     */
    public static function run(array $argv): int
    {
        $deg = false;
        $json = false;
        $precision = Formatter::DEFAULT_PRECISION;
        $exprParts = [];
        $endOfOptions = false;
        $count = count($argv);

        for ($i = 0; $i < $count; $i++) {
            $arg = $argv[$i];

            if (!$endOfOptions && $arg === '--') {
                $endOfOptions = true;
                continue;
            }

            if (!$endOfOptions && str_starts_with($arg, '-') && $arg !== '-' && !preg_match('/^-(?:[0-9]|\.)/', $arg)) {
                if ($arg === '--help' || $arg === '-h') {
                    fwrite(STDOUT, self::usage());
                    return 0;
                }
                if ($arg === '--version' || $arg === '-V') {
                    fwrite(STDOUT, 'calcus ' . self::VERSION . "\n");
                    return 0;
                }
                if ($arg === '--deg') {
                    $deg = true;
                    continue;
                }
                if ($arg === '--json') {
                    $json = true;
                    continue;
                }
                if ($arg === '--precision') {
                    if ($i + 1 >= $count) {
                        fwrite(STDERR, "error: --precision requires an integer in 0..=15\n");
                        return 2;
                    }
                    $parsed = self::parsePrecision($argv[++$i]);
                    if ($parsed === null) {
                        fwrite(STDERR, "error: invalid precision value (expected integer in 0..=15)\n");
                        return 2;
                    }
                    $precision = $parsed;
                    continue;
                }

                fwrite(STDERR, "error: unknown option '{$arg}'\n");
                return 2;
            }

            $exprParts[] = $arg;
        }

        if ($exprParts === []) {
            fwrite(STDERR, self::usage());
            return 2;
        }

        $expr = implode(' ', $exprParts);

        try {
            $value = Evaluator::evaluate($expr, $deg);
            $out = $json
                ? Formatter::formatJson($expr, $value, $precision)
                : Formatter::formatComplex($value, $precision);
            fwrite(STDOUT, $out . "\n");
            return 0;
        } catch (CalcException $e) {
            fwrite(STDERR, $e->format() . "\n");
            return 1;
        }
    }

    private static function parsePrecision(string $raw): ?int
    {
        if (preg_match('/^[0-9]+$/', $raw) !== 1) {
            return null;
        }
        $n = (int) $raw;
        return ($n >= 0 && $n <= 15) ? $n : null;
    }

    private static function usage(): string
    {
        return <<<'USAGE'
usage: calcus [OPTIONS] [--] <EXPR>...

options:
  --deg              Use degrees for real trig inputs and inverse trig outputs
  --precision <N>    Decimal precision in 0..=15 (default: 9)
  --json             Emit a single-line JSON result object
  --help, -h         Print this help message and exit
  --version, -V      Print version information and exit

USAGE;
    }
}
