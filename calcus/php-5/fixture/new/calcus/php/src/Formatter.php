<?php

declare(strict_types=1);

namespace Calcus;

/**
 * Canonical real, complex, and RFC 8259 JSON formatting routines.
 */
final class Formatter
{
    public const DEFAULT_PRECISION = 9;

    /**
     * Snap near-zero values to exact `+0.0` to eliminate `-0` and residual noise.
     */
    public static function snapZero(float $value): float
    {
        return abs($value) < ZERO_EPSILON ? 0.0 : $value;
    }

    /**
     * Strip trailing zeros and any trailing decimal point from a fractional string.
     */
    private static function trimFraction(string $text): string
    {
        if (!str_contains($text, '.')) {
            return $text;
        }
        return rtrim(rtrim($text, '0'), '.');
    }

    /**
     * Format a finite real value in canonical `calcus` representation.
     */
    public static function formatReal(float $value, int $precision = self::DEFAULT_PRECISION): string
    {
        if (!is_finite($value)) {
            throw new CalcException('result is not finite');
        }

        $snapped = self::snapZero($value);
        if ($snapped === 0.0) {
            return '0';
        }

        $abs = abs($snapped);
        if ($abs >= 1e-6 && $abs < 1e12) {
            $out = self::trimFraction(sprintf("%.{$precision}f", $snapped));
            return ($out === '-0' || $out === '') ? '0' : $out;
        }

        $sci = sprintf("%.{$precision}e", $snapped);
        [$mantissa, $exponent] = explode('e', strtolower($sci), 2);
        $mantissa = self::trimFraction($mantissa);

        $expSign = '';
        if (str_starts_with($exponent, '-')) {
            $expSign = '-';
            $exponent = substr($exponent, 1);
        } elseif (str_starts_with($exponent, '+')) {
            $exponent = substr($exponent, 1);
        }

        $exponent = ltrim($exponent, '0');
        if ($exponent === '') {
            $exponent = '0';
        }

        return "{$mantissa}e{$expSign}{$exponent}";
    }

    /**
     * Format a finite complex value in canonical `calcus` representation.
     */
    public static function formatComplex(Complex $value, int $precision = self::DEFAULT_PRECISION): string
    {
        if (!$value->isFinite()) {
            throw new CalcException('result is not finite');
        }

        $re = self::snapZero($value->re);
        $im = self::snapZero($value->im);

        if ($im === 0.0) {
            return self::formatReal($re, $precision);
        }

        if ($re === 0.0) {
            if (abs($im - 1.0) < ZERO_EPSILON) {
                return 'i';
            }
            if (abs($im + 1.0) < ZERO_EPSILON) {
                return '-i';
            }
            return self::formatReal($im, $precision) . 'i';
        }

        $sign = $im > 0.0 ? '+' : '-';
        $absIm = abs($im);
        $mag = abs($absIm - 1.0) < ZERO_EPSILON ? 'i' : self::formatReal($absIm, $precision) . 'i';
        return self::formatReal($re, $precision) . " {$sign} {$mag}";
    }

    /**
     * Escape a string per RFC 8259 JSON string rules.
     */
    public static function escapeJsonString(string $text): string
    {
        $out = '';
        $len = strlen($text);

        for ($i = 0; $i < $len; $i++) {
            $ch = $text[$i];
            $ord = ord($ch);

            $out .= match ($ch) {
                '"' => '\\"',
                '\\' => '\\\\',
                "\x08" => '\\b',
                "\f" => '\\f',
                "\n" => '\\n',
                "\r" => '\\r',
                "\t" => '\\t',
                default => $ord < 0x20 ? sprintf('\\u%04x', $ord) : $ch,
            };
        }

        return $out;
    }

    /**
     * Format an evaluation result as a single-line RFC 8259 JSON object.
     */
    public static function formatJson(string $expr, Complex $value, int $precision = self::DEFAULT_PRECISION): string
    {
        $real = self::formatReal($value->re, $precision);
        $imag = self::formatReal($value->im, $precision);
        $formatted = self::formatComplex($value, $precision);

        return sprintf(
            '{"expr":"%s","real":%s,"imag":%s,"formatted":"%s"}',
            self::escapeJsonString($expr),
            $real,
            $imag,
            self::escapeJsonString($formatted),
        );
    }
}
