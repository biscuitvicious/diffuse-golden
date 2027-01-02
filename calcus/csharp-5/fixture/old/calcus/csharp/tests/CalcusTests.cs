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
            Complex v = Program.Evaluate(expr);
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

    public static void Main()
    {
        AssertClose(3.0, Program.Evaluate("1 + 2").Re, "basic add");
        AssertClose(7.0, Program.Evaluate("10 - 3").Re, "basic sub");
        AssertClose(14.0, Program.Evaluate("2 + 3 * 4").Re, "precedence");
        AssertClose(512.0, Program.Evaluate("2^3^2").Re, "right-assoc power");
        AssertClose(Math.PI, Program.Evaluate("pi").Re, "pi");
        AssertClose(Math.E, Program.Evaluate("e").Re, "e");
        AssertClose(2.0 * Math.PI, Program.Evaluate("tau").Re, "tau");
        AssertClose(3.0, Program.Evaluate("sqrt(9)").Re, "sqrt");
        AssertClose(5.0, Program.Evaluate("abs(-5)").Re, "abs");
        AssertClose(2.0, Program.Evaluate("floor(2.9)").Re, "floor");
        AssertClose(3.0, Program.Evaluate("ceil(2.1)").Re, "ceil");
        AssertClose(-2.0, Program.Evaluate("round(-1.5)").Re, "round half away");
        AssertClose(16.0, Program.Evaluate("pow(2, 4)").Re, "pow");
        AssertComplexClose(new Complex(-1.0, 0.0), Program.Evaluate("i * i"), "i squared");
        AssertComplexClose(new Complex(11.0, 2.0), Program.Evaluate("(1 + 2i) * (3 - 4i)"), "complex mul");
        AssertComplexClose(new Complex(0.0, 1.0), Program.Evaluate("sqrt(-1)"), "sqrt neg");
        AssertComplexClose(new Complex(0.0, -1.0), Program.Evaluate("i ^ 3"), "i cubed");
        AssertComplexClose(Complex.Zero, Program.Evaluate("e ^ (i * pi) + 1"), "euler identity");
        AssertComplexClose(new Complex(3.0, -4.0), Program.Evaluate("conj(3 + 4i)"), "conj");
        AssertClose(3.0, Program.Evaluate("re(3 + 4i)").Re, "re");
        AssertClose(4.0, Program.Evaluate("im(3 + 4i)").Re, "im");
        AssertClose(5.0, Program.Evaluate("abs(3 + 4i)").Re, "abs complex");
        AssertClose(Math.PI, Program.Evaluate("arg(-1)").Re, "arg -1");
        AssertComplexClose(new Complex(0.0, Math.PI), Program.Evaluate("ln(-1)"), "ln -1");
        AssertComplexClose(new Complex(0.0, 2.0), Program.Evaluate("4i / 2"), "smith div real");
        AssertComplexClose(new Complex(2.0, 0.0), Program.Evaluate("4i / 2i"), "smith div imag");
        AssertEq("0", Program.FormatComplex(new Complex(-0.0, -0.0)), "format neg zero");
        AssertEq("i", Program.FormatComplex(Complex.I), "format i");
        AssertEq("-i", Program.FormatComplex(-Complex.I), "format -i");
        AssertEq("1 - i", Program.FormatComplex(new Complex(1.0, -1.0)), "format 1 - i");
        AssertEq("3 + 4i", Program.FormatComplex(new Complex(3.0, 4.0)), "format 3 + 4i");
        AssertEq("1e12", Program.FormatReal(1e12), "format sci large");
        AssertEq("2.5e-7", Program.FormatReal(2.5e-7), "format sci small");
        AssertFails("ln(0)", "zero input", "ln zero");
        AssertFails("0^-1", "non-positive or complex power", "zero neg pow");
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
