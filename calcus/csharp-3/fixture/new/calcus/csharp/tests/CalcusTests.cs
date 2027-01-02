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

    private static void AssertFails(string expr, string expectedSubstr, string label)
    {
        try
        {
            double v = Program.Evaluate(expr);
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
        AssertClose(3.0, Program.Evaluate("1 + 2"), "basic add");
        AssertClose(7.0, Program.Evaluate("10 - 3"), "basic sub");
        AssertClose(9.0, Program.Evaluate("10 - 3 - 2 + 4"), "left assoc chain");
        AssertClose(1.0, Program.Evaluate(".5 + 1.25 - 0.75"), "leading dot");
        AssertClose(1250.0, Program.Evaluate("1e3 + 2.5e2"), "scientific add");
        AssertClose(5.0, Program.Evaluate("-5 + +8 - -2"), "unary ops");
        AssertClose(14.0, Program.Evaluate("2 + 3 * 4"), "precedence");
        AssertClose(20.0, Program.Evaluate("(2 + 3) * 4"), "parens");
        AssertClose(10.0, Program.Evaluate("((10 + 5) / (6 - 3)) * 2"), "nested parens");
        AssertClose(3.5, Program.Evaluate("7 / 2"), "float div");
        AssertClose(1.0, Program.Evaluate("10 % 3"), "modulo");
        AssertClose(-1.0, Program.Evaluate("-7 % 3"), "neg modulo");
        AssertClose(512.0, Program.Evaluate("2^3^2"), "right-assoc power");
        AssertClose(-4.0, Program.Evaluate("-2^2"), "unary lower than power");
        AssertClose(4.0, Program.Evaluate("(-2)^2"), "grouped neg power");
        AssertClose(Math.PI, Program.Evaluate("pi"), "pi");
        AssertClose(Math.E, Program.Evaluate("e"), "e");
        AssertClose(2.0 * Math.PI, Program.Evaluate("tau"), "tau");
        AssertClose(3.0, Program.Evaluate("sqrt(9)"), "sqrt");
        AssertClose(5.0, Program.Evaluate("abs(-5)"), "abs");
        AssertClose(2.0, Program.Evaluate("floor(2.9)"), "floor");
        AssertClose(3.0, Program.Evaluate("ceil(2.1)"), "ceil");
        AssertClose(-2.0, Program.Evaluate("round(-1.5)"), "round half away");
        AssertClose(0.0, Program.Evaluate("ln(1)"), "ln");
        AssertClose(2.0, Program.Evaluate("log10(100)"), "log10");
        AssertClose(1.0, Program.Evaluate("exp(0)"), "exp");
        AssertClose(2.0, Program.Evaluate("min(5, 2)"), "min");
        AssertClose(5.0, Program.Evaluate("max(5, 2)"), "max");
        AssertClose(16.0, Program.Evaluate("pow(2, 4)"), "pow");
        AssertEq("0", Program.FormatReal(-0.0), "format neg zero");
        AssertEq("1e12", Program.FormatReal(1e12), "format sci large");
        AssertEq("2.5e-7", Program.FormatReal(2.5e-7), "format sci small");
        AssertFails("sqrt(-1)", "negative input", "sqrt neg");
        AssertFails("ln(0)", "> 0", "ln zero");
        AssertFails("log10(-1)", "> 0", "log10 neg");
        AssertFails("0^-1", "negative power", "zero neg pow");
        AssertFails("(-2)^0.5", "non-integer exponent", "neg frac pow");
        AssertFails("min(1)", "expects 2 argument", "min arity");
        AssertFails("foo", "unknown identifier", "unknown ident");
        AssertFails("foo(1)", "unknown function", "unknown fn");
        AssertFails("5 / 0", "division by zero", "div zero");
        AssertFails("5 % 0", "modulo by zero", "mod zero");
        AssertFails("(1 + 2", "unclosed", "unclosed paren");
        AssertFails("1 + * 2", "col 5", "unexpected token span");
        AssertFails(")", "unexpected ')'", "leading extra paren");
        AssertFails("1 + 2)", "unexpected trailing token", "trailing extra paren");
        AssertFails("1 + @", "unexpected character", "bad char");
        AssertFails("1 +", "expected expression", "trailing op");
        Console.WriteLine($"calcus csharp unit tests: {_passed} passed");
    }
}
