"""Complex value representation and floating-point normalization helpers."""

from __future__ import annotations

import math
from dataclasses import dataclass

from .errors import CalcError

ZERO_SNAP = 1e-12


def clear_neg_zero(x: float) -> float:
    """Normalize -0.0 to +0.0 without altering small non-zero values."""
    return 0.0 if x == 0.0 else x


def snap_zero(x: float) -> float:
    """Snap residual floating-point noise and -0.0 to exact +0.0."""
    return 0.0 if abs(x) < ZERO_SNAP else x


@dataclass(frozen=True, slots=True)
class Complex:
    """Immutable IEEE-754 complex value with branch-cut normalization."""

    re: float
    im: float = 0.0

    @classmethod
    def real(cls, x: float) -> Complex:
        return cls(clear_neg_zero(x), 0.0)

    @classmethod
    def imag(cls, y: float) -> Complex:
        return cls(0.0, clear_neg_zero(y))

    @classmethod
    def from_builtin(cls, z: complex) -> Complex:
        return cls(clear_neg_zero(z.real), clear_neg_zero(z.imag))

    @property
    def is_real(self) -> bool:
        return abs(self.im) < ZERO_SNAP

    def normalized(self) -> Complex:
        return Complex(clear_neg_zero(self.re), clear_neg_zero(self.im))

    def snapped(self) -> Complex:
        return Complex(snap_zero(self.re), snap_zero(self.im))

    def to_builtin(self) -> complex:
        n = self.normalized()
        return complex(n.re, n.im)

    def __pos__(self) -> Complex:
        return self.normalized()

    def __neg__(self) -> Complex:
        return Complex(clear_neg_zero(-self.re), clear_neg_zero(-self.im))

    def __add__(self, other: Complex) -> Complex:
        return Complex(
            clear_neg_zero(self.re + other.re),
            clear_neg_zero(self.im + other.im),
        )

    def __sub__(self, other: Complex) -> Complex:
        return Complex(
            clear_neg_zero(self.re - other.re),
            clear_neg_zero(self.im - other.im),
        )

    def __mul__(self, other: Complex) -> Complex:
        re = self.re * other.re - self.im * other.im
        im = self.re * other.im + self.im * other.re
        return Complex(clear_neg_zero(re), clear_neg_zero(im))

    def __truediv__(self, other: Complex) -> Complex:
        if other.re == 0.0 and other.im == 0.0:
            raise ZeroDivisionError("division by zero")
        return Complex.from_builtin(self.to_builtin() / other.to_builtin())


def require_finite(value: Complex, col: int | None = None) -> Complex:
    """Validate that both components are finite and clear negative zeros."""
    if not (math.isfinite(value.re) and math.isfinite(value.im)):
        raise CalcError("non-finite result", col)
    return value.normalized()


def require_real(value: Complex, op_name: str, col: int | None = None) -> float:
    """Validate that `value` is finite and effectively real."""
    require_finite(value, col)
    if not value.is_real:
        raise CalcError(f"{op_name} requires a real value", col)
    return clear_neg_zero(value.re)
