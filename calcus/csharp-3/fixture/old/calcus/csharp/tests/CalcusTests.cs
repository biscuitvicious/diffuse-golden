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
        AssertEq("0", Program.FormatReal(-0.0), "format neg zero");
        AssertEq("1e12", Program.FormatReal(1e12), "format sci large");
        AssertEq("2.5e-7", Program.FormatReal(2.5e-7), "format sci small");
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
