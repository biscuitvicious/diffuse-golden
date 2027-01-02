<?php

declare(strict_types=1);

namespace Calcus;

const ZERO_EPSILON = 1e-12;

/**
 * Normalize IEEE-754 negative zero to positive zero for branch-cut stability.
 */
function normalizeZero(float $value): float
{
    return $value == 0.0 ? 0.0 : $value;
}

/**
 * Immutable IEEE-754 binary64 complex number value with principal branch ops.
 */
final readonly class Complex
{
    public function __construct(
        public float $re,
        public float $im = 0.0,
    ) {}

    public static function real(float $re): self
    {
        return new self(normalizeZero($re), 0.0);
    }

    public static function imag(float $im): self
    {
        return new self(0.0, normalizeZero($im));
    }

    public function add(self $other): self
    {
        return new self($this->re + $other->re, $this->im + $other->im);
    }

    public function sub(self $other): self
    {
        return new self($this->re - $other->re, $this->im - $other->im);
    }

    public function neg(): self
    {
        return new self(-$this->re, -$this->im);
    }

    public function mul(self $other): self
    {
        return new self(
            $this->re * $other->re - $this->im * $other->im,
            $this->re * $other->im + $this->im * $other->re,
        );
    }

    /**
     * Overflow-safe complex division using Smith's scaling formula.
     */
    public function div(self $other, int $col): self
    {
        if ($other->re === 0.0 && $other->im === 0.0) {
            throw new CalcException('division by zero', $col);
        }

        $a = $this->re;
        $b = $this->im;
        $c = $other->re;
        $d = $other->im;

        if (abs($c) >= abs($d)) {
            $r = $d / $c;
            $den = $c + $d * $r;
            return new self(($a + $b * $r) / $den, ($b - $a * $r) / $den);
        }

        $r = $c / $d;
        $den = $d + $c * $r;
        return new self(($a * $r + $b) / $den, ($b * $r - $a) / $den);
    }

    public function conj(): self
    {
        return new self($this->re, -$this->im);
    }

    public function modulus(): float
    {
        return hypot($this->re, $this->im);
    }

    public function arg(): float
    {
        return atan2(normalizeZero($this->im), normalizeZero($this->re));
    }

    public function isFinite(): bool
    {
        return is_finite($this->re) && is_finite($this->im);
    }

    public function isReal(): bool
    {
        return abs($this->im) < ZERO_EPSILON;
    }

    public function requireReal(string $context, int $col): float
    {
        if (!$this->isReal()) {
            throw new CalcException("{$context} requires real operand(s)", $col);
        }
        return normalizeZero($this->re);
    }

    public function sqrt(): self
    {
        $re = normalizeZero($this->re);
        $im = normalizeZero($this->im);

        if ($re === 0.0 && $im === 0.0) {
            return self::real(0.0);
        }

        $r = hypot($re, $im);
        if ($re >= 0.0) {
            $u = sqrt(($r + $re) * 0.5);
            $v = $im / (2.0 * $u);
            return new self($u, normalizeZero($v));
        }

        $v = sqrt(($r - $re) * 0.5);
        if ($im < 0.0) {
            $v = -$v;
        }
        $u = $im / (2.0 * $v);
        return new self(abs($u), $v);
    }

    public function exp(): self
    {
        $scale = exp($this->re);
        return new self($scale * cos($this->im), $scale * sin($this->im));
    }

    public function ln(int $col): self
    {
        $re = normalizeZero($this->re);
        $im = normalizeZero($this->im);
        $r = hypot($re, $im);
        if ($r === 0.0) {
            throw new CalcException('ln domain error: logarithm of zero', $col);
        }
        return new self(log($r), atan2($im, $re));
    }

    public function log10(int $col): self
    {
        $ln = $this->ln($col);
        $scale = 1.0 / M_LN10;
        return new self($ln->re * $scale, $ln->im * $scale);
    }

    public function pow(self $exp, int $col): self
    {
        $baseZero = $this->re === 0.0 && $this->im === 0.0;
        $expZero = $exp->re === 0.0 && $exp->im === 0.0;

        if ($baseZero) {
            if ($expZero) {
                return self::real(1.0);
            }
            if ($exp->re < 0.0 || ($exp->re === 0.0 && $exp->im !== 0.0)) {
                throw new CalcException('pow domain error: zero raised to non-positive or imaginary power', $col);
            }
            return self::real(0.0);
        }

        if ($this->isReal() && $exp->isReal()) {
            $b = normalizeZero($this->re);
            $e = normalizeZero($exp->re);
            if ($b > 0.0 || floor($e) === $e) {
                return self::real($b ** $e);
            }
        }

        return $this->ln($col)->mul($exp)->exp();
    }

    public function sin(): self
    {
        if ($this->isReal()) {
            return self::real(sin($this->re));
        }
        return new self(
            sin($this->re) * cosh($this->im),
            cos($this->re) * sinh($this->im),
        );
    }

    public function cos(): self
    {
        if ($this->isReal()) {
            return self::real(cos($this->re));
        }
        return new self(
            cos($this->re) * cosh($this->im),
            -sin($this->re) * sinh($this->im),
        );
    }

    public function tan(int $col): self
    {
        if ($this->isReal()) {
            return self::real(tan($this->re));
        }
        return $this->sin()->div($this->cos(), $col);
    }

    public function sinh(): self
    {
        if ($this->isReal()) {
            return self::real(sinh($this->re));
        }
        return new self(
            sinh($this->re) * cos($this->im),
            cosh($this->re) * sin($this->im),
        );
    }

    public function cosh(): self
    {
        if ($this->isReal()) {
            return self::real(cosh($this->re));
        }
        return new self(
            cosh($this->re) * cos($this->im),
            sinh($this->re) * sin($this->im),
        );
    }

    public function tanh(int $col): self
    {
        if ($this->isReal()) {
            return self::real(tanh($this->re));
        }
        return $this->sinh()->div($this->cosh(), $col);
    }

    public function asin(int $col): self
    {
        if ($this->isReal() && abs($this->re) <= 1.0) {
            return self::real(asin($this->re));
        }
        // asin(z) = -i * ln(i*z + sqrt(1 - z^2))
        $i = self::imag(1.0);
        $inner = $i->mul($this)->add(self::real(1.0)->sub($this->mul($this))->sqrt());
        return self::imag(-1.0)->mul($inner->ln($col));
    }

    public function acos(int $col): self
    {
        if ($this->isReal() && abs($this->re) <= 1.0) {
            return self::real(acos($this->re));
        }
        return self::real(M_PI_2)->sub($this->asin($col));
    }

    public function atan(int $col): self
    {
        if ($this->isReal()) {
            return self::real(atan($this->re));
        }
        // atan(z) = (i/2) * (ln(1 - i*z) - ln(1 + i*z))
        $iz = self::imag(1.0)->mul($this);
        $one = self::real(1.0);
        $diff = $one->sub($iz)->ln($col)->sub($one->add($iz)->ln($col));
        return self::imag(0.5)->mul($diff);
    }
}
