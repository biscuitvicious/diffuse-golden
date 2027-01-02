#nullable enable

namespace Calcus;

public enum AngleMode
{
    Rad,
    Deg,
}

public static class Evaluator
{
    /// <summary>
    /// Evaluates a Stage 5 complex expression string.
    /// </summary>
    /// <param name="expr">Expression source text.</param>
    /// <param name="mode">Angle mode for trigonometric functions.</param>
    /// <returns>Finite complex result.</returns>
    public static Complex Evaluate(string expr, AngleMode mode = AngleMode.Rad)
    {
        Expr ast = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
        return EvalExpr(ast, mode).RequireFinite(1);
    }

    private static Complex EvalExpr(Expr expr, AngleMode mode) => expr switch
    {
        Expr.LiteralExpr l => l.Value,
        Expr.ConstExpr c => c.Name switch
        {
            "pi" => Math.PI.ToComplex(),
            "e" => Math.E.ToComplex(),
            "tau" => (2.0 * Math.PI).ToComplex(),
            "i" => Complex.I,
            _ => throw new CalcException($"unknown identifier '{c.Name}'", c.Col),
        },
        Expr.UnaryExpr u => (u.Op == TokenKind.Minus ? -EvalExpr(u.Operand, mode) : +EvalExpr(u.Operand, mode)).RequireFinite(u.Col),
        Expr.BinaryExpr b => EvalBinary(b, mode),
        Expr.CallExpr call => EvalCall(call, mode),
        _ => throw new CalcException("unsupported expression", expr.Col),
    };

    private static Complex EvalBinary(Expr.BinaryExpr b, AngleMode mode)
    {
        Complex l = EvalExpr(b.Left, mode);
        Complex r = EvalExpr(b.Right, mode);
        Complex res = b.Op switch
        {
            TokenKind.Plus => l + r,
            TokenKind.Minus => l - r,
            TokenKind.Star => l * r,
            TokenKind.Slash => r.IsZero ? throw new CalcException("division by zero", b.Col) : l / r,
            TokenKind.Percent => EvalMod(l, r, b.Col),
            TokenKind.Caret => l.PowPrincipal(r, b.Col),
            _ => throw new CalcException("unknown operator", b.Col),
        };
        return res.RequireFinite(b.Col);
    }

    private static Complex EvalMod(Complex l, Complex r, int col)
    {
        double lv = l.RequireReal("%", col);
        double rv = r.RequireReal("%", col);
        if (rv == 0.0)
        {
            throw new CalcException("modulo by zero", col);
        }
        return Complex.Real(lv % rv);
    }

    private static Complex EvalCall(Expr.CallExpr call, AngleMode mode)
    {
        var args = call.Args.Select(a => EvalExpr(a, mode)).ToList();
        Complex result = call.Name switch
        {
            "sqrt" when RequireArity(call, 1) => args[0].SqrtPrincipal(),
            "abs" when RequireArity(call, 1) => Complex.Real(args[0].Abs()),
            "arg" when RequireArity(call, 1) => Complex.Real(args[0].Arg()),
            "re" when RequireArity(call, 1) => Complex.Real(args[0].Re),
            "im" when RequireArity(call, 1) => Complex.Real(args[0].Im),
            "conj" when RequireArity(call, 1) => args[0].Conj(),
            "floor" when RequireArity(call, 1) => Math.Floor(args[0].RequireReal("floor", call.Col)).ToComplex(),
            "ceil" when RequireArity(call, 1) => Math.Ceiling(args[0].RequireReal("ceil", call.Col)).ToComplex(),
            "round" when RequireArity(call, 1) => RoundHalfAway(args[0].RequireReal("round", call.Col)).ToComplex(),
            "ln" when RequireArity(call, 1) => args[0].LnPrincipal(call.Col),
            "log10" when RequireArity(call, 1) => args[0].Log10Principal(call.Col),
            "exp" when RequireArity(call, 1) => args[0].ExpPrincipal(),
            "min" when RequireArity(call, 2) => Math.Min(args[0].RequireReal("min", call.Col), args[1].RequireReal("min", call.Col)).ToComplex(),
            "max" when RequireArity(call, 2) => Math.Max(args[0].RequireReal("max", call.Col), args[1].RequireReal("max", call.Col)).ToComplex(),
            "pow" when RequireArity(call, 2) => args[0].PowPrincipal(args[1], call.Col),
            "sin" when RequireArity(call, 1) => args[0].ToRadiansIf(mode).SinPrincipal(),
            "cos" when RequireArity(call, 1) => args[0].ToRadiansIf(mode).CosPrincipal(),
            "tan" when RequireArity(call, 1) => args[0].ToRadiansIf(mode).TanPrincipal(call.Col),
            "asin" when RequireArity(call, 1) => args[0].AsinPrincipal(call.Col).FromRadiansIf(mode),
            "acos" when RequireArity(call, 1) => args[0].AcosPrincipal(call.Col).FromRadiansIf(mode),
            "atan" when RequireArity(call, 1) => args[0].AtanPrincipal(call.Col).FromRadiansIf(mode),
            "atan2" when RequireArity(call, 2) => EvalAtan2(args[0], args[1], call.Col, mode),
            "sinh" when RequireArity(call, 1) => args[0].SinhPrincipal(),
            "cosh" when RequireArity(call, 1) => args[0].CoshPrincipal(),
            "tanh" when RequireArity(call, 1) => args[0].TanhPrincipal(call.Col),
            _ => throw new CalcException($"unknown function '{call.Name}'", call.Col),
        };
        return result.RequireFinite(call.Col);
    }

    private static Complex EvalAtan2(Complex yVal, Complex xVal, int col, AngleMode mode)
    {
        double y = yVal.RequireReal("atan2", col);
        double x = xVal.RequireReal("atan2", col);
        return Complex.Real(Math.Atan2(y == 0.0 ? 0.0 : y, x == 0.0 ? 0.0 : x).FromRadiansIf(mode));
    }

    private static bool RequireArity(Expr.CallExpr call, int expected)
    {
        if (call.Args.Count != expected)
        {
            throw new CalcException($"{call.Name}() expects {expected} argument(s), got {call.Args.Count}", call.Col);
        }
        return true;
    }

    private static double RoundHalfAway(double x) => x >= 0.0 ? Math.Floor(x + 0.5) : -Math.Floor(-x + 0.5);
}
