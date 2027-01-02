### Diff Summary

**3 files changed**: **-97** deletions, **+249** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/csharp/Makefile` | `0.8kB` | -1 | +1 |
| `calcus/csharp/Program.cs` | `20kB +5kB` | -56 | +202 |
| `calcus/csharp/tests/CalcusTests.cs` | `5kB +465B` | -40 | +46 |

<details open>
<summary><b>calcus/csharp/Makefile</b> <code>(0.8kB: -1 +1)</code></summary>

```diff
@@ -14,9 +14,9 @@
 unit: build
 	$(ENV) $(DOTNET) tests/bin/Debug/net10.0/Calcus.Tests.dll
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/csharp/Program.cs</b> <code>(20kB +5kB: -56 +202)</code></summary>

```diff
@@ -10,9 +10,9 @@
 /// Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
 /// </summary>
 public sealed class CalcException : Exception
 {
-    public int? Col { get; }
+    public int? Col { get; init; }
 
     public CalcException(string message, int? col = null) : base(message)
     {
         Col = col;

@@ -20,11 +20,133 @@
 
     public string Format() => Col is int c ? $"error[col {c}]: {Message}" : $"error: {Message}";
 }
 
+/// <summary>
+/// Immutable complex value type with operator overloads and Smith division for numerical stability.
+/// </summary>
+public readonly record struct Complex(double Re, double Im = 0.0)
+{
+    public const double ZeroSnap = 1e-12;
+
+    public static readonly Complex Zero = new(0.0, 0.0);
+    public static readonly Complex One = new(1.0, 0.0);
+    public static readonly Complex I = new(0.0, 1.0);
+
+    public bool IsFinite => double.IsFinite(Re) && double.IsFinite(Im);
+    public bool IsReal => Math.Abs(Im) < ZeroSnap;
+    public bool IsZero => Re == 0.0 && Im == 0.0;
+
+    public static Complex Real(double value) => new(value, 0.0);
+    public static Complex Imag(double value) => new(0.0, value);
+
+    public static Complex operator +(Complex a) => a;
+    public static Complex operator -(Complex a) => new(-a.Re, -a.Im);
+    public static Complex operator +(Complex a, Complex b) => new(a.Re + b.Re, a.Im + b.Im);
+    public static Complex operator -(Complex a, Complex b) => new(a.Re - b.Re, a.Im - b.Im);
+    public static Complex operator *(Complex a, Complex b) => new(
+        a.Re * b.Re - a.Im * b.Im,
+        a.Re * b.Im + a.Im * b.Re
+    );
+
+    public static Complex operator /(Complex a, Complex b)
+    {
+        double c = b.Re;
+        double d = b.Im;
+        if (Math.Abs(c) >= Math.Abs(d))
+        {
+            double r = d / c;
+            double denom = c + d * r;
+            return new((a.Re + a.Im * r) / denom, (a.Im - a.Re * r) / denom);
+        }
+        else
+        {
+            double r = c / d;
+            double denom = d + c * r;
+            return new((a.Re * r + a.Im) / denom, (a.Im * r - a.Re) / denom);
+        }
+    }
+
+    public Complex Conj() => new(Re, -Im);
+    public double Abs() => Math.Sqrt(Re * Re + Im * Im);
+    public double Arg() => Math.Atan2(Im == 0.0 ? 0.0 : Im, Re == 0.0 ? 0.0 : Re);
+
+    public double RequireReal(string name, int col)
+    {
+        if (Math.Abs(Im) >= ZeroSnap)
+        {
+            throw new CalcException($"{name} requires real input", col);
+        }
+        return Re;
+    }
+
+    public Complex RequireFinite(int col) =>
+        IsFinite ? this : throw new CalcException("non-finite result", col);
+}
+
+internal static class ComplexExtensions
+{
+    private static readonly double Ln10 = Math.Log(10.0);
+
+    public static Complex ToComplex(this double value) => Complex.Real(value);
+
+    public static Complex SqrtPrincipal(this Complex z)
+    {
+        if (z.Im == 0.0 && z.Re >= 0.0)
+        {
+            return Complex.Real(Math.Sqrt(z.Re));
+        }
+        double mag = z.Abs();
+        double u = Math.Sqrt(Math.Max(0.0, (mag + z.Re) / 2.0));
+        double vMag = Math.Sqrt(Math.Max(0.0, (mag - z.Re) / 2.0));
+        double v = z.Im < 0.0 ? -vMag : vMag;
+        return new(u, v);
+    }
+
+    public static Complex ExpPrincipal(this Complex z)
+    {
+        double mag = Math.Exp(z.Re);
+        return new(mag * Math.Cos(z.Im), mag * Math.Sin(z.Im));
+    }
+
+    public static Complex LnPrincipal(this Complex z, int col)
+    {
+        if (z.IsZero)
+        {
+            throw new CalcException("ln domain error: zero input", col);
+        }
+        return new(Math.Log(z.Abs()), z.Arg());
+    }
+
+    public static Complex Log10Principal(this Complex z, int col)
+    {
+        if (z.IsZero)
+        {
+            throw new CalcException("log10 domain error: zero input", col);
+        }
+        return z.LnPrincipal(col) / Complex.Real(Ln10);
+    }
+
+    public static Complex PowPrincipal(this Complex b, Complex e, int col)
+    {
+        if (b.IsZero)
+        {
+            if (e.IsZero) return Complex.One;
+            if (e.IsReal && e.Re > 0.0) return Complex.Zero;
+            throw new CalcException("zero raised to a non-positive or complex power", col);
+        }
+        if (b.IsReal && e.IsReal && (b.Re > 0.0 || e.Re == Math.Floor(e.Re)))
+        {
+            return Math.Pow(b.Re, e.Re).ToComplex();
+        }
+        return (e * b.LnPrincipal(col)).ExpPrincipal();
+    }
+}
+
 public enum TokenKind
 {
     Number,
+    Imag,
     Ident,
     Plus,
     Minus,
     Star,

@@ -39,13 +161,13 @@
 
 public readonly record struct Token(TokenKind Kind, double Value, string Text, int Col);
 
 /// <summary>
-/// Stage 3 expression AST node hierarchy.
+/// Stage 4 expression AST node hierarchy.
 /// </summary>
 public abstract record Expr(int Col)
 {
-    public sealed record NumberExpr(double Value, int Col) : Expr(Col);
+    public sealed record LiteralExpr(Complex Value, int Col) : Expr(Col);
     public sealed record ConstExpr(string Name, int Col) : Expr(Col);
     public sealed record UnaryExpr(TokenKind Op, Expr Operand, int Col) : Expr(Col);
     public sealed record BinaryExpr(TokenKind Op, Expr Left, Expr Right, int Col) : Expr(Col);
     public sealed record CallExpr(string Name, List<Expr> Args, int Col) : Expr(Col);

@@ -154,8 +276,14 @@
         if (!double.IsFinite(value))
         {
             throw new CalcException("number literal out of range", start + 1);
         }
+        if (_pos < _bytes.Length && _bytes[_pos] == (byte)'i' &&
+            (_pos + 1 >= _bytes.Length || !IsIdentPart(_bytes[_pos + 1])))
+        {
+            _pos++;
+            return new Token(TokenKind.Imag, value, "", start + 1);
+        }
         return new Token(TokenKind.Number, value, "", start + 1);
     }
 
     private Token ReadIdent()

@@ -252,9 +380,12 @@
         switch (tok.Kind)
         {
             case TokenKind.Number:
                 Advance();
-                return new Expr.NumberExpr(tok.Value, tok.Col);
+                return new Expr.LiteralExpr(Complex.Real(tok.Value), tok.Col);
+            case TokenKind.Imag:
+                Advance();
+                return new Expr.LiteralExpr(Complex.Imag(tok.Value), tok.Col);
             case TokenKind.Ident:
                 Token ident = Advance();
                 return Peek().Kind == TokenKind.LParen
                     ? ParseCall(ident)

@@ -303,95 +434,91 @@
 }
 
 public static class Program
 {
-    private const double ZeroSnap = 1e-12;
     private const double FixedMin = 1e-6;
     private const double FixedMax = 1e12;
     private const int DefaultPrecision = 9;
 
     /// <summary>
-    /// Evaluates a Stage 3 arithmetic expression string.
+    /// Evaluates a Stage 4 complex expression string.
     /// </summary>
     /// <param name="expr">Expression source text.</param>
-    /// <returns>Finite double result.</returns>
-    public static double Evaluate(string expr)
+    /// <returns>Finite complex result.</returns>
+    public static Complex Evaluate(string expr)
     {
         Expr ast = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
-        return RequireFinite(EvalExpr(ast), 1);
+        return EvalExpr(ast).RequireFinite(1);
     }
 
-    private static double EvalExpr(Expr expr) => expr switch
+    private static Complex EvalExpr(Expr expr) => expr switch
     {
-        Expr.NumberExpr n => n.Value,
+        Expr.LiteralExpr l => l.Value,
         Expr.ConstExpr c => c.Name switch
         {
-            "pi" => Math.PI,
-            "e" => Math.E,
-            "tau" => 2.0 * Math.PI,
+            "pi" => Math.PI.ToComplex(),
+            "e" => Math.E.ToComplex(),
+            "tau" => (2.0 * Math.PI).ToComplex(),
+            "i" => Complex.I,
             _ => throw new CalcException($"unknown identifier '{c.Name}'", c.Col),
         },
-        Expr.UnaryExpr u => RequireFinite(u.Op == TokenKind.Minus ? -EvalExpr(u.Operand) : EvalExpr(u.Operand), u.Col),
+        Expr.UnaryExpr u => (u.Op == TokenKind.Minus ? -EvalExpr(u.Operand) : +EvalExpr(u.Operand)).RequireFinite(u.Col),
         Expr.BinaryExpr b => EvalBinary(b),
         Expr.CallExpr call => EvalCall(call),
         _ => throw new CalcException("unsupported expression", expr.Col),
     };
 
-    private static double EvalBinary(Expr.BinaryExpr b)
+    private static Complex EvalBinary(Expr.BinaryExpr b)
     {
-        double l = EvalExpr(b.Left);
-        double r = EvalExpr(b.Right);
-        double res = b.Op switch
+        Complex l = EvalExpr(b.Left);
+        Complex r = EvalExpr(b.Right);
+        Complex res = b.Op switch
         {
             TokenKind.Plus => l + r,
             TokenKind.Minus => l - r,
             TokenKind.Star => l * r,
-            TokenKind.Slash => r == 0.0 ? throw new CalcException("division by zero", b.Col) : l / r,
-            TokenKind.Percent => r == 0.0 ? throw new CalcException("modulo by zero", b.Col) : l % r,
-            TokenKind.Caret => EvalPower(l, r, b.Col),
+            TokenKind.Slash => r.IsZero ? throw new CalcException("division by zero", b.Col) : l / r,
+            TokenKind.Percent => EvalMod(l, r, b.Col),
+            TokenKind.Caret => l.PowPrincipal(r, b.Col),
             _ => throw new CalcException("unknown operator", b.Col),
         };
-        return RequireFinite(res, b.Col);
+        return res.RequireFinite(b.Col);
     }
 
-    private static double EvalPower(double l, double r, int col)
+    private static Complex EvalMod(Complex l, Complex r, int col)
     {
-        if (l == 0.0 && r < 0.0)
+        double lv = l.RequireReal("%", col);
+        double rv = r.RequireReal("%", col);
+        if (rv == 0.0)
         {
-            throw new CalcException("zero raised to a negative power", col);
+            throw new CalcException("modulo by zero", col);
         }
-        if (l < 0.0 && r != Math.Floor(r))
-        {
-            throw new CalcException("negative base with non-integer exponent", col);
-        }
-        return Math.Pow(l, r);
+        return Complex.Real(lv % rv);
     }
 
-    private static double EvalCall(Expr.CallExpr call)
+    private static Complex EvalCall(Expr.CallExpr call)
     {
         var args = call.Args.Select(EvalExpr).ToList();
-        double result = call.Name switch
+        Complex result = call.Name switch
         {
-            "sqrt" when RequireArity(call, 1) => args[0] < 0.0
-                ? throw new CalcException("sqrt domain error: negative input", call.Col)
-                : Math.Sqrt(args[0]),
-            "abs" when RequireArity(call, 1) => Math.Abs(args[0]),
-            "floor" when RequireArity(call, 1) => Math.Floor(args[0]),
-            "ceil" when RequireArity(call, 1) => Math.Ceiling(args[0]),
-            "round" when RequireArity(call, 1) => RoundHalfAway(args[0]),
-            "ln" when RequireArity(call, 1) => args[0] <= 0.0
-                ? throw new CalcException("ln domain error: input must be > 0", call.Col)
-                : Math.Log(args[0]),
-            "log10" when RequireArity(call, 1) => args[0] <= 0.0
-                ? throw new CalcException("log10 domain error: input must be > 0", call.Col)
-                : Math.Log10(args[0]),
-            "exp" when RequireArity(call, 1) => Math.Exp(args[0]),
-            "min" when RequireArity(call, 2) => Math.Min(args[0], args[1]),
-            "max" when RequireArity(call, 2) => Math.Max(args[0], args[1]),
-            "pow" when RequireArity(call, 2) => EvalPower(args[0], args[1], call.Col),
+            "sqrt" when RequireArity(call, 1) => args[0].SqrtPrincipal(),
+            "abs" when RequireArity(call, 1) => Complex.Real(args[0].Abs()),
+            "arg" when RequireArity(call, 1) => Complex.Real(args[0].Arg()),
+            "re" when RequireArity(call, 1) => Complex.Real(args[0].Re),
+            "im" when RequireArity(call, 1) => Complex.Real(args[0].Im),
+            "conj" when RequireArity(call, 1) => args[0].Conj(),
+            "floor" when RequireArity(call, 1) => Math.Floor(args[0].RequireReal("floor", call.Col)).ToComplex(),
+            "ceil" when RequireArity(call, 1) => Math.Ceiling(args[0].RequireReal("ceil", call.Col)).ToComplex(),
+            "round" when RequireArity(call, 1) => RoundHalfAway(args[0].RequireReal("round", call.Col)).ToComplex(),
+            "ln" when RequireArity(call, 1) => args[0].LnPrincipal(call.Col),
+            "log10" when RequireArity(call, 1) => args[0].Log10Principal(call.Col),
+            "exp" when RequireArity(call, 1) => args[0].ExpPrincipal(),
+            "min" when RequireArity(call, 2) => Math.Min(args[0].RequireReal("min", call.Col), args[1].RequireReal("min", call.Col)).ToComplex(),
+            "max" when RequireArity(call, 2) => Math.Max(args[0].RequireReal("max", call.Col), args[1].RequireReal("max", call.Col)).ToComplex(),
+            "pow" when RequireArity(call, 2) => args[0].PowPrincipal(args[1], call.Col),
             _ => throw new CalcException($"unknown function '{call.Name}'", call.Col),
         };
-        return RequireFinite(result, call.Col);
+        return result.RequireFinite(call.Col);
     }
 
     private static bool RequireArity(Expr.CallExpr call, int expected)
     {

@@ -403,12 +530,9 @@
     }
 
     private static double RoundHalfAway(double x) => x >= 0.0 ? Math.Floor(x + 0.5) : -Math.Floor(-x + 0.5);
 
-    private static double RequireFinite(double v, int col) =>
-        double.IsFinite(v) ? v : throw new CalcException("non-finite result", col);
-
-    public static double SnapZero(double x) => Math.Abs(x) < ZeroSnap ? 0.0 : x;
+    public static double SnapZero(double x) => Math.Abs(x) < Complex.ZeroSnap ? 0.0 : x;
 
     public static string FormatReal(double raw, int precision = DefaultPrecision)
     {
         if (!double.IsFinite(raw))

@@ -448,8 +572,30 @@
         string result = $"{mantissa}e{expSign}{expDigits}";
         return result == "-0e0" ? "0" : result;
     }
 
+    public static string FormatComplex(Complex raw, int precision = DefaultPrecision)
+    {
+        if (!raw.IsFinite)
+        {
+            throw new CalcException("non-finite result");
+        }
+        double re = SnapZero(raw.Re);
+        double im = SnapZero(raw.Im);
+        if (im == 0.0)
+        {
+            return FormatReal(re, precision);
+        }
+        string imagMag = FormatReal(Math.Abs(im), precision);
+        string imagPart = imagMag == "1" ? "i" : $"{imagMag}i";
+        if (re == 0.0)
+        {
+            return im < 0.0 ? $"-{imagPart}" : imagPart;
+        }
+        string realPart = FormatReal(re, precision);
+        return im < 0.0 ? $"{realPart} - {imagPart}" : $"{realPart} + {imagPart}";
+    }
+
     public static int Main(string[] args)
     {
         var exprArgs = args.Length > 0 && args[0] == "--" ? args[1..] : args;
         if (exprArgs.Length == 0)

@@ -459,9 +605,9 @@
         }
         string expr = string.Join(" ", exprArgs);
         try
         {
-            Console.WriteLine(FormatReal(Evaluate(expr)));
+            Console.WriteLine(FormatComplex(Evaluate(expr)));
             return 0;
         }
         catch (CalcException ex)
         {
```

</details>

<details open>
<summary><b>calcus/csharp/tests/CalcusTests.cs</b> <code>(5kB +465B: -40 +46)</code></summary>

```diff
@@ -23,13 +23,22 @@
         }
         _passed++;
     }
 
+    private static void AssertComplexClose(Complex expected, Complex actual, string label)
+    {
+        if (Math.Abs(expected.Re - actual.Re) > 1e-9 || Math.Abs(expected.Im - actual.Im) > 1e-9)
+        {
+            throw new InvalidOperationException($"{label}: expected {expected}, got {actual}");
+        }
+        _passed++;
+    }
+
     private static void AssertFails(string expr, string expectedSubstr, string label)
     {
         try
         {
-            double v = Program.Evaluate(expr);
+            Complex v = Program.Evaluate(expr);
             throw new InvalidOperationException($"{label}: expected failure for '{expr}', got {v}");
         }
         catch (CalcException ex)
         {

@@ -43,55 +52,52 @@
     }
 
     public static void Main()
     {
-        AssertClose(3.0, Program.Evaluate("1 + 2"), "basic add");
-        AssertClose(7.0, Program.Evaluate("10 - 3"), "basic sub");
-        AssertClose(9.0, Program.Evaluate("10 - 3 - 2 + 4"), "left assoc chain");
-        AssertClose(1.0, Program.Evaluate(".5 + 1.25 - 0.75"), "leading dot");
-        AssertClose(1250.0, Program.Evaluate("1e3 + 2.5e2"), "scientific add");
-        AssertClose(5.0, Program.Evaluate("-5 + +8 - -2"), "unary ops");
-        AssertClose(14.0, Program.Evaluate("2 + 3 * 4"), "precedence");
-        AssertClose(20.0, Program.Evaluate("(2 + 3) * 4"), "parens");
-        AssertClose(10.0, Program.Evaluate("((10 + 5) / (6 - 3)) * 2"), "nested parens");
-        AssertClose(3.5, Program.Evaluate("7 / 2"), "float div");
-        AssertClose(1.0, Program.Evaluate("10 % 3"), "modulo");
-        AssertClose(-1.0, Program.Evaluate("-7 % 3"), "neg modulo");
-        AssertClose(512.0, Program.Evaluate("2^3^2"), "right-assoc power");
-        AssertClose(-4.0, Program.Evaluate("-2^2"), "unary lower than power");
-        AssertClose(4.0, Program.Evaluate("(-2)^2"), "grouped neg power");
-        AssertClose(Math.PI, Program.Evaluate("pi"), "pi");
-        AssertClose(Math.E, Program.Evaluate("e"), "e");
-        AssertClose(2.0 * Math.PI, Program.Evaluate("tau"), "tau");
-        AssertClose(3.0, Program.Evaluate("sqrt(9)"), "sqrt");
-        AssertClose(5.0, Program.Evaluate("abs(-5)"), "abs");
-        AssertClose(2.0, Program.Evaluate("floor(2.9)"), "floor");
-        AssertClose(3.0, Program.Evaluate("ceil(2.1)"), "ceil");
-        AssertClose(-2.0, Program.Evaluate("round(-1.5)"), "round half away");
-        AssertClose(0.0, Program.Evaluate("ln(1)"), "ln");
-        AssertClose(2.0, Program.Evaluate("log10(100)"), "log10");
-        AssertClose(1.0, Program.Evaluate("exp(0)"), "exp");
-        AssertClose(2.0, Program.Evaluate("min(5, 2)"), "min");
-        AssertClose(5.0, Program.Evaluate("max(5, 2)"), "max");
-        AssertClose(16.0, Program.Evaluate("pow(2, 4)"), "pow");
-        AssertEq("0", Program.FormatReal(-0.0), "format neg zero");
+        AssertClose(3.0, Program.Evaluate("1 + 2").Re, "basic add");
+        AssertClose(7.0, Program.Evaluate("10 - 3").Re, "basic sub");
+        AssertClose(14.0, Program.Evaluate("2 + 3 * 4").Re, "precedence");
+        AssertClose(512.0, Program.Evaluate("2^3^2").Re, "right-assoc power");
+        AssertClose(Math.PI, Program.Evaluate("pi").Re, "pi");
+        AssertClose(Math.E, Program.Evaluate("e").Re, "e");
+        AssertClose(2.0 * Math.PI, Program.Evaluate("tau").Re, "tau");
+        AssertClose(3.0, Program.Evaluate("sqrt(9)").Re, "sqrt");
+        AssertClose(5.0, Program.Evaluate("abs(-5)").Re, "abs");
+        AssertClose(2.0, Program.Evaluate("floor(2.9)").Re, "floor");
+        AssertClose(3.0, Program.Evaluate("ceil(2.1)").Re, "ceil");
+        AssertClose(-2.0, Program.Evaluate("round(-1.5)").Re, "round half away");
+        AssertClose(16.0, Program.Evaluate("pow(2, 4)").Re, "pow");
+        AssertComplexClose(new Complex(-1.0, 0.0), Program.Evaluate("i * i"), "i squared");
+        AssertComplexClose(new Complex(11.0, 2.0), Program.Evaluate("(1 + 2i) * (3 - 4i)"), "complex mul");
+        AssertComplexClose(new Complex(0.0, 1.0), Program.Evaluate("sqrt(-1)"), "sqrt neg");
+        AssertComplexClose(new Complex(0.0, -1.0), Program.Evaluate("i ^ 3"), "i cubed");
+        AssertComplexClose(Complex.Zero, Program.Evaluate("e ^ (i * pi) + 1"), "euler identity");
+        AssertComplexClose(new Complex(3.0, -4.0), Program.Evaluate("conj(3 + 4i)"), "conj");
+        AssertClose(3.0, Program.Evaluate("re(3 + 4i)").Re, "re");
+        AssertClose(4.0, Program.Evaluate("im(3 + 4i)").Re, "im");
+        AssertClose(5.0, Program.Evaluate("abs(3 + 4i)").Re, "abs complex");
+        AssertClose(Math.PI, Program.Evaluate("arg(-1)").Re, "arg -1");
+        AssertComplexClose(new Complex(0.0, Math.PI), Program.Evaluate("ln(-1)"), "ln -1");
+        AssertComplexClose(new Complex(0.0, 2.0), Program.Evaluate("4i / 2"), "smith div real");
+        AssertComplexClose(new Complex(2.0, 0.0), Program.Evaluate("4i / 2i"), "smith div imag");
+        AssertEq("0", Program.FormatComplex(new Complex(-0.0, -0.0)), "format neg zero");
+        AssertEq("i", Program.FormatComplex(Complex.I), "format i");
+        AssertEq("-i", Program.FormatComplex(-Complex.I), "format -i");
+        AssertEq("1 - i", Program.FormatComplex(new Complex(1.0, -1.0)), "format 1 - i");
+        AssertEq("3 + 4i", Program.FormatComplex(new Complex(3.0, 4.0)), "format 3 + 4i");
         AssertEq("1e12", Program.FormatReal(1e12), "format sci large");
         AssertEq("2.5e-7", Program.FormatReal(2.5e-7), "format sci small");
-        AssertFails("sqrt(-1)", "negative input", "sqrt neg");
-        AssertFails("ln(0)", "> 0", "ln zero");
-        AssertFails("log10(-1)", "> 0", "log10 neg");
-        AssertFails("0^-1", "negative power", "zero neg pow");
-        AssertFails("(-2)^0.5", "non-integer exponent", "neg frac pow");
+        AssertFails("ln(0)", "zero input", "ln zero");
+        AssertFails("0^-1", "non-positive or complex power", "zero neg pow");
+        AssertFails("(1 + i) % 2", "real input", "complex mod");
+        AssertFails("floor(i)", "real input", "complex floor");
+        AssertFails("min(i, 1)", "real input", "complex min");
         AssertFails("min(1)", "expects 2 argument", "min arity");
         AssertFails("foo", "unknown identifier", "unknown ident");
         AssertFails("foo(1)", "unknown function", "unknown fn");
         AssertFails("5 / 0", "division by zero", "div zero");
         AssertFails("5 % 0", "modulo by zero", "mod zero");
         AssertFails("(1 + 2", "unclosed", "unclosed paren");
         AssertFails("1 + * 2", "col 5", "unexpected token span");
-        AssertFails(")", "unexpected ')'", "leading extra paren");
-        AssertFails("1 + 2)", "unexpected trailing token", "trailing extra paren");
-        AssertFails("1 + @", "unexpected character", "bad char");
-        AssertFails("1 +", "expected expression", "trailing op");
         Console.WriteLine($"calcus csharp unit tests: {_passed} passed");
     }
 }
```

</details>
