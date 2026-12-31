"""calcus - standard-library arithmetic and scientific expression calculator."""

from .errors import CalcError
from .evaluator import Options, evaluate
from .formatter import format_complex, format_json, format_real
from .value import Complex

VERSION = "0.1.0"

__all__ = [
    "CalcError",
    "Complex",
    "Options",
    "VERSION",
    "evaluate",
    "format_complex",
    "format_json",
    "format_real",
]
