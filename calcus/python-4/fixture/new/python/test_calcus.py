"""Unit tests for Stage 4 calcus."""

from __future__ import annotations

import io
import math
import unittest
from contextlib import redirect_stderr, redirect_stdout

import calcus
from calcus import Complex


class Stage4Tests(unittest.TestCase):
    def test_format_complex_branches(self) -> None:
        self.assertEqual(calcus.format_complex(Complex(-0.0, -0.0)), "0")
        self.assertEqual(calcus.format_complex(Complex(5e-13, -5e-13)), "0")
        self.assertEqual(calcus.format_complex(Complex(0.0, 1.0)), "i")
        self.assertEqual(calcus.format_complex(Complex(0.0, -1.0)), "-i")
        self.assertEqual(calcus.format_complex(Complex(0.0, 2.5)), "2.5i")
        self.assertEqual(calcus.format_complex(Complex(0.0, -2.5)), "-2.5i")
        self.assertEqual(calcus.format_complex(Complex(1.0, 1.0)), "1 + i")
        self.assertEqual(calcus.format_complex(Complex(1.0, -1.0)), "1 - i")
        self.assertEqual(calcus.format_complex(Complex(3.0, -4.0)), "3 - 4i")
        self.assertEqual(calcus.format_real(1e-6), "0.000001")
        self.assertEqual(calcus.format_real(1e12), "1e12")
        self.assertEqual(calcus.format_real(-2.5e-7), "-2.5e-7")
        self.assertEqual(calcus.format_real(1.5, precision=0), "2")
        with self.assertRaises(calcus.CalcError):
            calcus.format_real(math.inf)
        with self.assertRaises(calcus.CalcError):
            calcus.format_complex(Complex(math.nan, 0.0))

    def test_complex_math_and_branch_cuts(self) -> None:
        self.assertEqual(calcus.format_complex(calcus.evaluate("(1 + 2i) / (1 - i)")), "-0.5 + 1.5i")
        self.assertEqual(calcus.format_complex(calcus.evaluate("sqrt(-1)")), "i")
        self.assertEqual(calcus.format_complex(calcus.evaluate("sqrt(4)")), "2")
        self.assertEqual(calcus.format_complex(calcus.evaluate("arg(-1)")), "3.141592654")
        self.assertEqual(calcus.format_complex(calcus.evaluate("ln(-1)")), "3.141592654i")
        self.assertEqual(calcus.format_complex(calcus.evaluate("log10(100)")), "2")
        self.assertEqual(calcus.format_complex(calcus.evaluate("0 ^ 2")), "0")
        self.assertEqual(calcus.format_complex(calcus.evaluate("(-2) ^ 3")), "-8")
        self.assertEqual(calcus.format_complex(calcus.evaluate("(-2) ^ 0.5")), "1.414213562i")
        self.assertEqual(calcus.format_complex(calcus.evaluate("round(-1.5)")), "-2")
        self.assertEqual(calcus.format_complex(calcus.evaluate("round(1.5)")), "2")
        self.assertEqual(calcus.format_complex(calcus.evaluate("-7 % 3")), "-1")
        self.assertEqual(calcus.format_complex(calcus.evaluate("2.5i + .5i")), "3i")
        self.assertEqual(calcus.format_complex(calcus.evaluate("1e2i")), "100i")
        self.assertEqual(calcus.format_complex(calcus.evaluate("\t 1.0E+2 - .5 \r\n")), "99.5")
        self.assertEqual(calcus.format_complex(calcus.evaluate("--+3")), "3")

    def test_complex_and_syntax_errors(self) -> None:
        for expr in [
            "",
            "   ",
            ".",
            "1e",
            "1e+",
            "1info",
            "1 2",
            "1 + )",
            "(1 + 2",
            "1 + @",
            "1 +",
            "1e309",
            "1e309i",
            "5 / (0 + 0i)",
            "5 % 0",
            "0 ^ -1",
            "0 ^ i",
            "10 ^ 400",
            "ln(0)",
            "log10(0)",
            "exp(1000)",
            "ceil(i)",
            "round(i)",
            "min(i, 1)",
            "max(1, i)",
            "sqrt()",
            "min(1)",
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
