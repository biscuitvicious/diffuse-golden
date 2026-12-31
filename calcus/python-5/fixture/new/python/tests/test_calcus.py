"""Complementary unit tests for Stage 5 modular calcus."""

from __future__ import annotations

import io
import json
import math
import unittest
from contextlib import redirect_stderr, redirect_stdout

from calcus import CalcError, Complex, Options, VERSION, evaluate, format_complex, format_json, format_real
from calcus.cli import main, parse_cli_args
from calcus.lexer import Lexer


class Stage5Tests(unittest.TestCase):
    def test_format_real_and_complex_branches(self) -> None:
        self.assertEqual(format_complex(Complex(-0.0, -0.0)), "0")
        self.assertEqual(format_complex(Complex(5e-13, -5e-13)), "0")
        self.assertEqual(format_complex(Complex(0.0, 1.0)), "i")
        self.assertEqual(format_complex(Complex(0.0, -1.0)), "-i")
        self.assertEqual(format_complex(Complex(0.0, 2.5)), "2.5i")
        self.assertEqual(format_complex(Complex(0.0, -2.5)), "-2.5i")
        self.assertEqual(format_complex(Complex(1.0, 1.0)), "1 + i")
        self.assertEqual(format_complex(Complex(1.0, -1.0)), "1 - i")
        self.assertEqual(format_complex(Complex(3.0, -4.0)), "3 - 4i")
        self.assertEqual(format_real(1e-6), "0.000001")
        self.assertEqual(format_real(1e12), "1e12")
        self.assertEqual(format_real(-2.5e-7), "-2.5e-7")
        self.assertEqual(format_real(1.5, precision=0), "2")
        self.assertEqual(format_real(math.pi, precision=15), "3.141592653589793")
        with self.assertRaises(CalcError):
            format_real(math.inf)
        with self.assertRaises(CalcError):
            format_complex(Complex(math.nan, 0.0))

    def test_json_formatting_and_escaping(self) -> None:
        raw_expr = '1 + "2"\\\n\t'
        line = format_json(raw_expr, Complex(-0.0, 3.0), precision=9)
        self.assertEqual(
            line,
            '{"expr":"1 + \\"2\\"\\\\\\n\\t","real":0,"imag":3,"formatted":"3i"}',
        )
        parsed = json.loads(line)
        self.assertEqual(parsed["expr"], raw_expr)
        self.assertEqual(parsed["real"], 0)
        self.assertEqual(parsed["imag"], 3)
        self.assertEqual(parsed["formatted"], "3i")

    def test_complex_elementary_and_branch_cuts(self) -> None:
        self.assertEqual(format_complex(evaluate("(1 + 2i) / (1 - i)")), "-0.5 + 1.5i")
        self.assertEqual(format_complex(evaluate("sqrt(-1)")), "i")
        self.assertEqual(format_complex(evaluate("sqrt(4)")), "2")
        self.assertEqual(format_complex(evaluate("arg(-1)")), "3.141592654")
        self.assertEqual(format_complex(evaluate("ln(-1)")), "3.141592654i")
        self.assertEqual(format_complex(evaluate("log10(100)")), "2")
        self.assertEqual(format_complex(evaluate("0 ^ 2")), "0")
        self.assertEqual(format_complex(evaluate("(-2) ^ 3")), "-8")
        self.assertEqual(format_complex(evaluate("(-2) ^ 0.5")), "1.414213562i")
        self.assertEqual(format_complex(evaluate("round(-1.5)")), "-2")
        self.assertEqual(format_complex(evaluate("round(1.5)")), "2")
        self.assertEqual(format_complex(evaluate("ceil(2.1)")), "3")
        self.assertEqual(format_complex(evaluate("floor(2.9)")), "2")
        self.assertEqual(format_complex(evaluate("-7 % 3")), "-1")
        self.assertEqual(format_complex(evaluate("2.5i + .5i")), "3i")
        self.assertEqual(format_complex(evaluate("1e2i")), "100i")
        self.assertEqual(format_complex(evaluate("\t 1.0E+2 - .5 \r\n")), "99.5")
        self.assertEqual(format_complex(evaluate("--+3")), "3")

    def test_trig_hyperbolic_and_deg_mode(self) -> None:
        deg = Options(deg=True)
        self.assertEqual(format_complex(evaluate("sin(90)", deg)), "1")
        self.assertEqual(format_complex(evaluate("cos(60)", deg)), "0.5")
        self.assertEqual(format_complex(evaluate("tan(45)", deg)), "1")
        self.assertEqual(format_complex(evaluate("asin(1)", deg)), "90")
        self.assertEqual(format_complex(evaluate("acos(0.5)", deg)), "60")
        self.assertEqual(format_complex(evaluate("atan(1)", deg)), "45")
        self.assertEqual(format_complex(evaluate("arg(i)", deg)), "90")
        self.assertEqual(format_complex(evaluate("atan2(0, -1)", deg)), "180")
        # Complex inputs bypass degree scaling.
        self.assertEqual(format_complex(evaluate("sin(i)", deg)), "1.175201194i")
        self.assertEqual(format_complex(evaluate("cos(i)", deg)), "1.543080635")
        self.assertEqual(format_complex(evaluate("tan(i)", deg)), "0.761594156i")
        self.assertEqual(format_complex(evaluate("asin(2)", deg)), "1.570796327 + 1.316957897i")
        self.assertEqual(format_complex(evaluate("acos(2)", deg)), "-1.316957897i")
        self.assertEqual(format_complex(evaluate("atan(2i)", deg)), "1.570796327 + 0.549306144i")
        self.assertEqual(format_complex(evaluate("tanh(0)")), "0")

    def test_errors_and_lexer_utf8_col(self) -> None:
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
            "sinh(1000)",
            "cosh(1000)",
            "atan(i)",
            "ceil(i)",
            "round(i)",
            "min(i, 1)",
            "max(1, i)",
            "atan2(1, i)",
            "sqrt()",
            "min(1)",
            "min(1, )",
            "min(1 2)",
            "unknown_const",
            "unknown_fn(1)",
        ]:
            with self.subTest(expr=expr):
                with self.assertRaises(CalcError):
                    evaluate(expr)

        self.assertEqual(CalcError("boom").format_diagnostic(), "error: boom")
        lexer = Lexer("éx")
        self.assertEqual(lexer._advance(), "é")
        self.assertEqual(lexer._byte_col, 3)

    def test_cli_flags_and_errors(self) -> None:
        opts, expr, msg = parse_cli_args(["--precision=4", "--deg", "--json", "--", "-2+5"])
        self.assertEqual(opts, Options(deg=True, precision=4, json_output=True))
        self.assertEqual(expr, "-2+5")
        self.assertIsNone(msg)

        for flag in ("--help", "-h"):
            out = io.StringIO()
            with redirect_stdout(out):
                self.assertEqual(main([flag]), 0)
            self.assertIn("usage: calcus", out.getvalue())

        for flag in ("--version", "-V"):
            out = io.StringIO()
            with redirect_stdout(out):
                self.assertEqual(main([flag]), 0)
            self.assertEqual(out.getvalue().strip(), f"calcus {VERSION}")

        for argv in [
            [],
            ["--"],
            ["--precision"],
            ["--precision", "-1", "1"],
            ["--precision", "16", "1"],
            ["--precision", "abc", "1"],
            ["--precision=99", "1"],
            ["--bogus", "1"],
        ]:
            with self.subTest(argv=argv):
                err = io.StringIO()
                with redirect_stderr(err):
                    self.assertEqual(main(argv), 2)
                self.assertTrue(err.getvalue().strip())

        err = io.StringIO()
        with redirect_stderr(err):
            self.assertEqual(main(["1", "+", "*", "2"]), 1)
        self.assertIn("error[col 5]:", err.getvalue())

        out = io.StringIO()
        with redirect_stdout(out):
            self.assertEqual(main(["--precision", "0", "3.6"]), 0)
        self.assertEqual(out.getvalue(), "4\n")


if __name__ == "__main__":
    unittest.main()
