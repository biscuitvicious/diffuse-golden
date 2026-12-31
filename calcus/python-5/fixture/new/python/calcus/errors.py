"""Diagnostic error type with optional 1-based UTF-8 byte column."""

from __future__ import annotations


class CalcError(Exception):
    """Lexical, syntax, or runtime evaluation error."""

    def __init__(self, message: str, col: int | None = None) -> None:
        super().__init__(message)
        self.message = message
        self.col = col

    def format_diagnostic(self) -> str:
        """Render the canonical single-line stderr diagnostic."""
        if self.col is not None:
            return f"error[col {self.col}]: {self.message}"
        return f"error: {self.message}"
