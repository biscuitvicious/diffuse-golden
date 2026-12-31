"""Unit tests for Stage 3 calcus."""

from __future__ import annotations

import io
import math
import unittest
from contextlib import redirect_stderr, redirect_stdout

import calcus


class Stage3Tests(unittest.TestCase):
    def test_format_real_boundaries(self) -> None:
        self.assertEqual(calcus.format_real(-0.0), "0")
        self.assertEqual(calcus.format_real(5e-13), "0")
        self.assertEqual(calcus.format_real(1e-6), "0.000001")
        self.assertEqual(calcus.format_real(1e12), "1e12")
        self.assertEqual(calcus.format_real(-2.5e-7), "-2.5e-7")
        self.assertEqual(calcus.format_real(1.5, precision=0), "2")
        with self.assertRaises(calcus.CalcError):
            calcus.format_real(math.inf)

    def test_precedence_ast_and_round_half_away(self) -> None:
        self.assertEqual(calcus.evaluate("\t 1.0E+2 - .5 \r\n"), 99.5)
        self.assertEqual(calcus.evaluate("--+3"), 3.0)
        self.assertEqual(calcus.evaluate("-7 % 3"), -1.0)
        self.assertEqual(calcus.evaluate("2 ^ -3"), 0.125)
        self.assertEqual(calcus.evaluate("0 ^ 3"), 0.0)
        self.assertEqual(calcus.evaluate("(-2) ^ 3"), -8.0)
        self.assertEqual(calcus.evaluate("round(0.5)"), 1.0)
        self.assertEqual(calcus.evaluate("round(1.5)"), 2.0)
        self.assertEqual(calcus.evaluate("round(-0.5)"), -1.0)
        self.assertEqual(calcus.evaluate("round(-1.5)"), -2.0)
        self.assertEqual(calcus.evaluate("round(2.4)"), 2.0)
        self.assertEqual(calcus.evaluate("round(-2.4)"), -2.0)

    def test_domain_syntax_and_arity_errors(self) -> None:
        for expr in [
            "",
            "   ",
            ".",
            "1e",
            "1e+",
            "1 2",
            "1 + )",
            "(1 + 2",
            "1 + @",
            "1 +",
            "1e309",
            "5 / 0",
            "5 % 0",
            "0 ^ -1",
            "(-2) ^ 0.5",
            "10 ^ 400",
            "sqrt(-1)",
            "ln(0)",
            "ln(-2)",
            "log10(0)",
            "log10(-5)",
            "exp(1000)",
            "sqrt()",
            "sqrt(1, 2)",
            "min(1)",
            "min(1, 2, 3)",
            "min(1, )",
            "min(1 2)",
            "unknown_const",
            "unknown_fn(1)",
        ]:
            with self.subTest(expr=expr):
                with self.assertRaises(calcus.CalcError):
                    calcus.evaluate(expr)

        err = calcus.CalcError("boom")
        self.assertEqual(err.format_diagnostic(), "error: boom")
        lexer = calcus.Lexer("éx")
        self.assertEqual(lexer._advance(), "é")
        self.assertEqual(lexer._byte_col, 3)

    def test_cli_edge_cases(self) -> None:
        out, err = io.StringIO(), io.StringIO()
        with redirect_stdout(out), redirect_stderr(err):
            code = calcus.main(["-2.5", "+", "5"])
        self.assertEqual(code, 0)
        self.assertEqual(out.getvalue(), "2.5\n")

        for argv in [["--foo", "--", "1"], ["--bogus"], ["--"]]:
            out, err = io.StringIO(), io.StringIO()
            with redirect_stdout(out), redirect_stderr(err):
                self.assertEqual(calcus.main(argv), 2)

        out, err = io.StringIO(), io.StringIO()
        with redirect_stdout(out), redirect_stderr(err):
            code = calcus.main(["1", "+", "*", "2"])
        self.assertEqual(code, 1)
        self.assertIn("error[col 5]:", err.getvalue())


if __name__ == "__main__":
    unittest.main()
