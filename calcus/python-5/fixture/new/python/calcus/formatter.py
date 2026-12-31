"""Canonical real, complex, and RFC-8259 JSON formatting."""

from __future__ import annotations

import json
import math

from .errors import CalcError
from .value import ZERO_SNAP, Complex, require_finite, snap_zero

DEFAULT_PRECISION = 9


def format_real(value: float, precision: int = DEFAULT_PRECISION) -> str:
    """Format a finite float according to the canonical calcus rules."""
    if not math.isfinite(value):
        raise CalcError("non-finite result")
    x = snap_zero(value)
    if x == 0.0:
        return "0"
    ax = abs(x)
    if 1e-6 <= ax < 1e12:
        text = f"{x:.{precision}f}"
        if "." in text:
            text = text.rstrip("0").rstrip(".")
        return "0" if text == "-0" else text
    text = f"{x:.{precision}e}"
    mantissa, exp = text.split("e")
    if "." in mantissa:
        mantissa = mantissa.rstrip("0").rstrip(".")
    sign = "-" if exp.startswith("-") else ""
    digits = exp[1:].lstrip("0") or "0"
    return f"{mantissa}e{sign}{digits}"


def format_complex(value: Complex, precision: int = DEFAULT_PRECISION) -> str:
    """Format a complex value according to the canonical calcus rules."""
    require_finite(value)
    z = value.snapped()
    if z.im == 0.0:
        return format_real(z.re, precision)
    if z.re == 0.0:
        if abs(z.im - 1.0) < ZERO_SNAP:
            return "i"
        if abs(z.im + 1.0) < ZERO_SNAP:
            return "-i"
        return f"{format_real(z.im, precision)}i"
    sign = "+" if z.im > 0.0 else "-"
    aim = abs(z.im)
    mag = "i" if abs(aim - 1.0) < ZERO_SNAP else f"{format_real(aim, precision)}i"
    return f"{format_real(z.re, precision)} {sign} {mag}"


def format_json(expr: str, value: Complex, precision: int = DEFAULT_PRECISION) -> str:
    """Format an evaluation result as a compact single-line JSON object."""
    z = require_finite(value).snapped()
    escaped_expr = json.dumps(expr, ensure_ascii=False)
    real_num = format_real(z.re, precision)
    imag_num = format_real(z.im, precision)
    escaped_fmt = json.dumps(format_complex(z, precision), ensure_ascii=False)
    return (
        f'{{"expr":{escaped_expr},"real":{real_num},'
        f'"imag":{imag_num},"formatted":{escaped_fmt}}}'
    )
