using Calcus;

namespace Calcus.Tests;

internal static class CalcusTests
{
    private static int _passed;

    private static void AssertEq(string expected, string actual, string label)
    {
        if (expected != actual)
        {
            throw new InvalidOperationException($"{label}: expected <{expected}>, got <{actual}>");
        }
        _passed++;
    }

    private static void AssertClose(double expected, double actual, string label)
    {
        if (Math.Abs(expected - actual) > 1e-9)
        {
            throw new InvalidOperationException($"{label}: expected {expected}, got {actual}");
        }
        _passed++;
    }

    private static void AssertComplexClose(Complex expected, Complex actual, string label)
    {
        if (Math.Abs(expected.Re - actual.Re) > 1e-9 || Math.Abs(expected.Im - actual.Im) > 1e-9)
        {
            throw new InvalidOperationException($"{label}: expected {expected}, got {actual}");
        }
        _passed++;
    }

    private static void AssertFails(string expr, string expectedSubstr, string label)
    {
        try
        {
            Complex v = Evaluator.Evaluate(expr);
            throw new InvalidOperationException($"{label}: expected failure for '{expr}', got {v}");
        }
        catch (CalcException ex)
        {
            string msg = ex.Format();
            if (!msg.Contains(expectedSubstr, StringComparison.Ordinal))
            {
                throw new InvalidOperationException($"{label}: expected '{expectedSubstr}' in '{msg}'");
            }
            _passed++;
        }
    }

    private static void AssertCliFails(string[] args, string expectedSubstr, string label)
    {
        try
        {
            CliCommand cmd = Cli.Parse(args);
            throw new InvalidOperationException($"{label}: expected CLI error, got {cmd}");
        }
        catch (CliException ex)
        {
            if (!ex.Message.Contains(expectedSubstr, StringComparison.Ordinal))
            {
                throw new InvalidOperationException($"{label}: expected '{expectedSubstr}' in '{ex.Message}'");
            }
            _passed++;
        }
    }

    public static void Main()
    {
        AssertClose(3.0, Evaluator.Evaluate("1 + 2").Re, "basic add");
        AssertClose(7.0, Evaluator.Evaluate("10 - 3").Re, "basic sub");
        AssertClose(14.0, Evaluator.Evaluate("2 + 3 * 4").Re, "precedence");
        AssertClose(512.0, Evaluator.Evaluate("2^3^2").Re, "right-assoc power");
        AssertClose(Math.PI, Evaluator.Evaluate("pi").Re, "pi");
        AssertClose(Math.E, Evaluator.Evaluate("e").Re, "e");
        AssertClose(2.0 * Math.PI, Evaluator.Evaluate("tau").Re, "tau");
        AssertClose(3.0, Evaluator.Evaluate("sqrt(9)").Re, "sqrt");
        AssertClose(5.0, Evaluator.Evaluate("abs(-5)").Re, "abs");
        AssertClose(2.0, Evaluator.Evaluate("floor(2.9)").Re, "floor");
        AssertClose(3.0, Evaluator.Evaluate("ceil(2.1)").Re, "ceil");
        AssertClose(-2.0, Evaluator.Evaluate("round(-1.5)").Re, "round half away");
        AssertClose(16.0, Evaluator.Evaluate("pow(2, 4)").Re, "pow");
        AssertComplexClose(new Complex(-1.0, 0.0), Evaluator.Evaluate("i * i"), "i squared");
        AssertComplexClose(new Complex(11.0, 2.0), Evaluator.Evaluate("(1 + 2i) * (3 - 4i)"), "complex mul");
        AssertComplexClose(new Complex(0.0, 1.0), Evaluator.Evaluate("sqrt(-1)"), "sqrt neg");
        AssertComplexClose(new Complex(0.0, -1.0), Evaluator.Evaluate("i ^ 3"), "i cubed");
        AssertComplexClose(Complex.Zero, Evaluator.Evaluate("e ^ (i * pi) + 1"), "euler identity");
        AssertComplexClose(new Complex(3.0, -4.0), Evaluator.Evaluate("conj(3 + 4i)"), "conj");
        AssertClose(3.0, Evaluator.Evaluate("re(3 + 4i)").Re, "re");
        AssertClose(4.0, Evaluator.Evaluate("im(3 + 4i)").Re, "im");
        AssertClose(5.0, Evaluator.Evaluate("abs(3 + 4i)").Re, "abs complex");
        AssertClose(Math.PI, Evaluator.Evaluate("arg(-1)").Re, "arg -1");
        AssertComplexClose(new Complex(0.0, Math.PI), Evaluator.Evaluate("ln(-1)"), "ln -1");
        AssertComplexClose(new Complex(0.0, 2.0), Evaluator.Evaluate("4i / 2"), "smith div real");
        AssertComplexClose(new Complex(2.0, 0.0), Evaluator.Evaluate("4i / 2i"), "smith div imag");
        AssertClose(0.0, Evaluator.Evaluate("sin(pi)").Re, "sin pi");
        AssertClose(-1.0, Evaluator.Evaluate("cos(pi)").Re, "cos pi");
        AssertClose(1.0, Evaluator.Evaluate("tan(pi / 4)").Re, "tan pi/4");
        AssertClose(0.5, Evaluator.Evaluate("sin(30)", AngleMode.Deg).Re, "sin 30 deg");
        AssertClose(30.0, Evaluator.Evaluate("asin(0.5)", AngleMode.Deg).Re, "asin 0.5 deg");
        AssertClose(60.0, Evaluator.Evaluate("acos(0.5)", AngleMode.Deg).Re, "acos 0.5 deg");
        AssertClose(45.0, Evaluator.Evaluate("atan(1)", AngleMode.Deg).Re, "atan 1 deg");
        AssertClose(45.0, Evaluator.Evaluate("atan2(1, 1)", AngleMode.Deg).Re, "atan2 deg");
        AssertClose(1.0, Evaluator.Evaluate("cosh(1)^2 - sinh(1)^2").Re, "hyperbolic identity");
        AssertClose(Math.Tanh(1.0), Evaluator.Evaluate("tanh(1)").Re, "tanh 1");
        AssertEq("0", Formatter.FormatComplex(new Complex(-0.0, -0.0)), "format neg zero");
        AssertEq("i", Formatter.FormatComplex(Complex.I), "format i");
        AssertEq("-i", Formatter.FormatComplex(-Complex.I), "format -i");
        AssertEq("1 - i", Formatter.FormatComplex(new Complex(1.0, -1.0)), "format 1 - i");
        AssertEq("3 + 4i", Formatter.FormatComplex(new Complex(3.0, 4.0)), "format 3 + 4i");
        AssertEq("1e12", Formatter.FormatReal(1e12), "format sci large");
        AssertEq("2.5e-7", Formatter.FormatReal(2.5e-7), "format sci small");
        AssertEq("""{"expr":"3 + 4i","real":3,"imag":4,"formatted":"3 + 4i"}""", Formatter.FormatJson("3 + 4i", new Complex(3.0, 4.0)), "json complex");
        AssertEq("""a\"b\\c\nd\u0007""", Formatter.EscapeJson("a\"b\\c\nd\u0007"), "json escape");
        var evalCmd = (CliCommand.Eval)Cli.Parse(["--deg", "--precision=4", "--json", "--", "-2 + 1"]);
        AssertEq("-2 + 1", evalCmd.Expr, "cli expr");
        AssertEq("Deg", evalCmd.Mode.ToString(), "cli deg");
        AssertEq("4", evalCmd.Precision.ToString(), "cli precision");
        AssertEq("True", evalCmd.Json.ToString(), "cli json");
        AssertCliFails(["--precision", "16", "1"], "out of range", "cli precision range");
        AssertCliFails(["--bogus", "1"], "unknown flag", "cli unknown flag");
        AssertCliFails([], "missing expression", "cli missing expr");
        AssertFails("ln(0)", "zero input", "ln zero");
        AssertFails("0^-1", "non-positive or complex power", "zero neg pow");
        AssertFails("tan(pi / 2)", "pole", "tan pole");
        AssertFails("atan(i)", "singularity", "atan i");
        AssertFails("atan2(i, 1)", "real input", "atan2 complex");
        AssertFails("(1 + i) % 2", "real input", "complex mod");
        AssertFails("floor(i)", "real input", "complex floor");
        AssertFails("min(i, 1)", "real input", "complex min");
        AssertFails("min(1)", "expects 2 argument", "min arity");
        AssertFails("foo", "unknown identifier", "unknown ident");
        AssertFails("foo(1)", "unknown function", "unknown fn");
        AssertFails("5 / 0", "division by zero", "div zero");
        AssertFails("5 % 0", "modulo by zero", "mod zero");
        AssertFails("(1 + 2", "unclosed", "unclosed paren");
        AssertFails("1 + * 2", "col 5", "unexpected token span");
        Console.WriteLine($"calcus csharp unit tests: {_passed} passed");
    }
}
