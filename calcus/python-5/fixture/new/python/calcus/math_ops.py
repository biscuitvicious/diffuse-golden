"""Real and complex elementary, trigonometric, and hyperbolic operations."""

from __future__ import annotations

import cmath
import math
from typing import Callable

from .errors import CalcError
from .value import Complex, require_finite, require_real

_DEG_TO_RAD = math.pi / 180.0
_RAD_TO_DEG = 180.0 / math.pi


def round_half_away(x: float) -> float:
    """Round to nearest integer, breaking half ties away from zero."""
    return math.floor(x + 0.5) if x >= 0.0 else math.ceil(x - 0.5)


def sqrt_complex(z: Complex, col: int) -> Complex:
    if z.is_real and z.re >= 0.0:
        return Complex.real(math.sqrt(z.re))
    return require_finite(Complex.from_builtin(cmath.sqrt(z.to_builtin())), col)


def exp_complex(z: Complex, col: int) -> Complex:
    try:
        return require_finite(Complex.from_builtin(cmath.exp(z.to_builtin())), col)
    except OverflowError as exc:
        raise CalcError(f"exp overflow: {exc}", col) from exc


def ln_complex(z: Complex, col: int) -> Complex:
    if z.re == 0.0 and z.im == 0.0:
        raise CalcError("ln domain error: input cannot be zero", col)
    return require_finite(Complex.from_builtin(cmath.log(z.to_builtin())), col)


def log10_complex(z: Complex, col: int) -> Complex:
    if z.re == 0.0 and z.im == 0.0:
        raise CalcError("log10 domain error: input cannot be zero", col)
    return require_finite(ln_complex(z, col) / Complex.real(math.log(10.0)), col)


def pow_complex(base: Complex, exp: Complex, col: int) -> Complex:
    if base.re == 0.0 and base.im == 0.0:
        if exp.re == 0.0 and exp.im == 0.0:
            return Complex.real(1.0)
        if exp.re < 0.0 or (exp.re == 0.0 and exp.im != 0.0):
            raise CalcError("0 cannot be raised to a negative or imaginary power", col)
        return Complex.real(0.0)
    try:
        if base.is_real and exp.is_real:
            if base.re > 0.0 or exp.re.is_integer():
                return require_finite(Complex.real(math.pow(base.re, exp.re)), col)
        z = cmath.exp(exp.to_builtin() * cmath.log(base.to_builtin()))
        return require_finite(Complex.from_builtin(z), col)
    except (OverflowError, ValueError) as exc:
        raise CalcError(f"power error: {exc}", col) from exc


def arg_complex(z: Complex, deg: bool) -> Complex:
    angle = math.atan2(z.im, z.re)
    return Complex.real(angle * _RAD_TO_DEG if deg else angle)


def _apply_unary_cmath(
    name: str,
    func: Callable[[complex], complex],
    z: Complex,
    col: int,
) -> Complex:
    try:
        return require_finite(Complex.from_builtin(func(z.to_builtin())), col)
    except (OverflowError, ValueError, ZeroDivisionError) as exc:
        raise CalcError(f"{name} domain error: {exc}", col) from exc


def sin_complex(z: Complex, deg: bool, col: int) -> Complex:
    arg = Complex.real(z.re * _DEG_TO_RAD) if deg and z.is_real else z
    return _apply_unary_cmath("sin", cmath.sin, arg, col)


def cos_complex(z: Complex, deg: bool, col: int) -> Complex:
    arg = Complex.real(z.re * _DEG_TO_RAD) if deg and z.is_real else z
    return _apply_unary_cmath("cos", cmath.cos, arg, col)


def tan_complex(z: Complex, deg: bool, col: int) -> Complex:
    arg = Complex.real(z.re * _DEG_TO_RAD) if deg and z.is_real else z
    return _apply_unary_cmath("tan", cmath.tan, arg, col)


def _scale_inverse_trig(result: Complex, deg: bool) -> Complex:
    if deg and result.is_real:
        return Complex.real(result.re * _RAD_TO_DEG)
    return result


def asin_complex(z: Complex, deg: bool, col: int) -> Complex:
    return _scale_inverse_trig(_apply_unary_cmath("asin", cmath.asin, z, col), deg)


def acos_complex(z: Complex, deg: bool, col: int) -> Complex:
    return _scale_inverse_trig(_apply_unary_cmath("acos", cmath.acos, z, col), deg)


def atan_complex(z: Complex, deg: bool, col: int) -> Complex:
    return _scale_inverse_trig(_apply_unary_cmath("atan", cmath.atan, z, col), deg)


def atan2_real(y: Complex, x: Complex, deg: bool, col: int) -> Complex:
    ry = require_real(y, "atan2", col)
    rx = require_real(x, "atan2", col)
    angle = math.atan2(ry, rx)
    return Complex.real(angle * _RAD_TO_DEG if deg else angle)


def sinh_complex(z: Complex, col: int) -> Complex:
    return _apply_unary_cmath("sinh", cmath.sinh, z, col)


def cosh_complex(z: Complex, col: int) -> Complex:
    return _apply_unary_cmath("cosh", cmath.cosh, z, col)


def tanh_complex(z: Complex, col: int) -> Complex:
    return _apply_unary_cmath("tanh", cmath.tanh, z, col)
