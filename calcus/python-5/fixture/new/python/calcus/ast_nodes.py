"""Immutable AST node definitions for parsed calcus expressions."""

from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class NumberLit:
    value: float
    col: int


@dataclass(frozen=True, slots=True)
class ImagLit:
    value: float
    col: int


@dataclass(frozen=True, slots=True)
class IdentRef:
    name: str
    col: int


@dataclass(frozen=True, slots=True)
class UnaryOp:
    op: str
    operand: Expr
    col: int


@dataclass(frozen=True, slots=True)
class BinaryOp:
    op: str
    left: Expr
    right: Expr
    col: int


@dataclass(frozen=True, slots=True)
class CallExpr:
    name: str
    args: tuple[Expr, ...]
    col: int


type Expr = NumberLit | ImagLit | IdentRef | UnaryOp | BinaryOp | CallExpr
