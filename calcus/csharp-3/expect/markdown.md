### Diff Summary

**3 files changed**: **-50** deletions, **+214** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/csharp/Makefile` | `0.8kB` | -1 | +1 |
| `calcus/csharp/Program.cs` | `15kB +6kB` | -49 | +188 |
| `calcus/csharp/tests/CalcusTests.cs` | `4.5kB +1.6kB` | -0 | +25 |

<details open>
<summary><b>calcus/csharp/Makefile</b> <code>(0.8kB: -1 +1)</code></summary>

```diff
@@ -14,9 +14,9 @@
 unit: build
 	$(ENV) $(DOTNET) tests/bin/Debug/net10.0/Calcus.Tests.dll
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/csharp/Program.cs</b> <code>(15kB +6kB: -49 +188)</code></summary>

```diff
@@ -1,7 +1,8 @@
 #nullable enable
 
 using System.Globalization;
+using System.Runtime.CompilerServices;
 using System.Text;
 
 namespace Calcus;
 

@@ -22,19 +23,34 @@
 
 public enum TokenKind
 {
     Number,
+    Ident,
     Plus,
     Minus,
     Star,
     Slash,
     Percent,
+    Caret,
+    Comma,
     LParen,
     RParen,
     Eof,
 }
 
-public readonly record struct Token(TokenKind Kind, double Value, int Col);
+public readonly record struct Token(TokenKind Kind, double Value, string Text, int Col);
+
+/// <summary>
+/// Stage 3 expression AST node hierarchy.
+/// </summary>
+public abstract record Expr(int Col)
+{
+    public sealed record NumberExpr(double Value, int Col) : Expr(Col);
+    public sealed record ConstExpr(string Name, int Col) : Expr(Col);
+    public sealed record UnaryExpr(TokenKind Op, Expr Operand, int Col) : Expr(Col);
+    public sealed record BinaryExpr(TokenKind Op, Expr Left, Expr Right, int Col) : Expr(Col);
+    public sealed record CallExpr(string Name, List<Expr> Args, int Col) : Expr(Col);
+}
 
 internal sealed class Lexer
 {
     private readonly byte[] _bytes;

@@ -60,29 +76,35 @@
                 case (byte)'-': Emit(tokens, TokenKind.Minus); break;
                 case (byte)'*': Emit(tokens, TokenKind.Star); break;
                 case (byte)'/': Emit(tokens, TokenKind.Slash); break;
                 case (byte)'%': Emit(tokens, TokenKind.Percent); break;
+                case (byte)'^': Emit(tokens, TokenKind.Caret); break;
+                case (byte)',': Emit(tokens, TokenKind.Comma); break;
                 case (byte)'(': Emit(tokens, TokenKind.LParen); break;
                 case (byte)')': Emit(tokens, TokenKind.RParen); break;
                 default:
                     if (IsAsciiDigit(b) || b == (byte)'.')
                     {
                         tokens.Add(ReadNumber());
                     }
+                    else if (IsIdentStart(b))
+                    {
+                        tokens.Add(ReadIdent());
+                    }
                     else
                     {
                         throw new CalcException($"unexpected character '{DescribeByte(b)}'", _pos + 1);
                     }
                     break;
             }
         }
-        tokens.Add(new Token(TokenKind.Eof, 0.0, _bytes.Length + 1));
+        tokens.Add(new Token(TokenKind.Eof, 0.0, "", _bytes.Length + 1));
         return tokens;
     }
 
     private void Emit(List<Token> tokens, TokenKind kind)
     {
-        tokens.Add(new Token(kind, 0.0, _pos + 1));
+        tokens.Add(new Token(kind, 0.0, "", _pos + 1));
         _pos++;
     }
 
     private Token ReadNumber()

@@ -132,13 +154,31 @@
         if (!double.IsFinite(value))
         {
             throw new CalcException("number literal out of range", start + 1);
         }
-        return new Token(TokenKind.Number, value, start + 1);
+        return new Token(TokenKind.Number, value, "", start + 1);
     }
 
+    private Token ReadIdent()
+    {
+        int start = _pos;
+        while (_pos < _bytes.Length && IsIdentPart(_bytes[_pos]))
+        {
+            _pos++;
+        }
+        string name = Encoding.UTF8.GetString(_bytes, start, _pos - start);
+        return new Token(TokenKind.Ident, 0.0, name, start + 1);
+    }
+
+    [MethodImpl(MethodImplOptions.AggressiveInlining)]
     private static bool IsAsciiDigit(byte b) => b is >= (byte)'0' and <= (byte)'9';
 
+    [MethodImpl(MethodImplOptions.AggressiveInlining)]
+    private static bool IsIdentStart(byte b) =>
+        b is (>= (byte)'A' and <= (byte)'Z') or (>= (byte)'a' and <= (byte)'z') or (byte)'_';
+
+    private static bool IsIdentPart(byte b) => IsIdentStart(b) || IsAsciiDigit(b);
+
     private static string DescribeByte(byte b) => b is >= 0x20 and <= 0x7E
         ? ((char)b).ToString()
         : $"0x{b:x2}";
 }

@@ -149,80 +189,80 @@
     private int _idx;
 
     public Parser(List<Token> tokens) => _tokens = tokens;
 
-    public double ParseExpression()
+    public Expr ParseExpression()
     {
-        double result = ParseExpr();
+        Expr expr = ParseExpr();
         Token tok = Peek();
         if (tok.Kind != TokenKind.Eof)
         {
             throw new CalcException("unexpected trailing token", tok.Col);
         }
-        return result;
+        return expr;
     }
 
-    private double ParseExpr()
+    private Expr ParseExpr()
     {
-        double acc = ParseTerm();
+        Expr node = ParseTerm();
         while (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
         {
             Token op = Advance();
-            double rhs = ParseTerm();
-            acc = op.Kind == TokenKind.Plus ? acc + rhs : acc - rhs;
-            RequireFinite(acc, op.Col);
+            node = new Expr.BinaryExpr(op.Kind, node, ParseTerm(), op.Col);
         }
-        return acc;
+        return node;
     }
 
-    private double ParseTerm()
+    private Expr ParseTerm()
     {
-        double acc = ParseUnary();
+        Expr node = ParseUnary();
         while (Peek().Kind is TokenKind.Star or TokenKind.Slash or TokenKind.Percent)
         {
             Token op = Advance();
-            double rhs = ParseUnary();
-            acc = op.Kind switch
-            {
-                TokenKind.Star => acc * rhs,
-                TokenKind.Slash => rhs == 0.0
-                    ? throw new CalcException("division by zero", op.Col)
-                    : acc / rhs,
-                TokenKind.Percent => rhs == 0.0
-                    ? throw new CalcException("modulo by zero", op.Col)
-                    : acc % rhs,
-                _ => throw new UnreachableException(),
-            };
-            RequireFinite(acc, op.Col);
+            node = new Expr.BinaryExpr(op.Kind, node, ParseUnary(), op.Col);
         }
-        return acc;
+        return node;
     }
 
-    private double ParseUnary() => Peek().Kind switch
+    private Expr ParseUnary() => Peek().Kind switch
     {
-        TokenKind.Plus => HandleUnary(negate: false),
-        TokenKind.Minus => HandleUnary(negate: true),
-        _ => ParsePrimary(),
+        TokenKind.Plus or TokenKind.Minus => ParseUnaryOp(),
+        _ => ParsePower(),
     };
 
-    private double HandleUnary(bool negate)
+    private Expr ParseUnaryOp()
     {
         Token op = Advance();
-        double val = ParseUnary();
-        return RequireFinite(negate ? -val : val, op.Col);
+        return new Expr.UnaryExpr(op.Kind, ParseUnary(), op.Col);
     }
 
-    private double ParsePrimary()
+    private Expr ParsePower()
+    {
+        Expr baseExpr = ParsePrimary();
+        if (Peek().Kind == TokenKind.Caret)
+        {
+            Token op = Advance();
+            return new Expr.BinaryExpr(TokenKind.Caret, baseExpr, ParseUnary(), op.Col);
+        }
+        return baseExpr;
+    }
+
+    private Expr ParsePrimary()
     {
         Token tok = Peek();
         switch (tok.Kind)
         {
             case TokenKind.Number:
                 Advance();
-                return tok.Value;
+                return new Expr.NumberExpr(tok.Value, tok.Col);
+            case TokenKind.Ident:
+                Token ident = Advance();
+                return Peek().Kind == TokenKind.LParen
+                    ? ParseCall(ident)
+                    : new Expr.ConstExpr(ident.Text, ident.Col);
             case TokenKind.LParen:
                 Token open = Advance();
-                double inner = ParseExpr();
+                Expr inner = ParseExpr();
                 Token close = Peek();
                 if (close.Kind != TokenKind.RParen)
                 {
                     throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);

@@ -235,40 +275,139 @@
                 throw new CalcException("expected expression", tok.Col);
         }
     }
 
-    private static double RequireFinite(double v, int col)
+    private Expr ParseCall(Token ident)
     {
-        if (!double.IsFinite(v))
+        Token open = Advance();
+        var args = new List<Expr>();
+        if (Peek().Kind != TokenKind.RParen)
         {
-            throw new CalcException("non-finite result", col);
+            args.Add(ParseExpr());
+            while (Peek().Kind == TokenKind.Comma)
+            {
+                Advance();
+                args.Add(ParseExpr());
+            }
         }
-        return v;
+        Token close = Peek();
+        if (close.Kind != TokenKind.RParen)
+        {
+            throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
+        }
+        Advance();
+        return new Expr.CallExpr(ident.Text, args, ident.Col);
     }
 
     private Token Peek() => _tokens[_idx];
     private Token Advance() => _tokens[_idx++];
 }
 
-internal sealed class UnreachableException : Exception;
-
 public static class Program
 {
     private const double ZeroSnap = 1e-12;
     private const double FixedMin = 1e-6;
     private const double FixedMax = 1e12;
     private const int DefaultPrecision = 9;
 
+    /// <summary>
+    /// Evaluates a Stage 3 arithmetic expression string.
+    /// </summary>
+    /// <param name="expr">Expression source text.</param>
+    /// <returns>Finite double result.</returns>
     public static double Evaluate(string expr)
     {
-        double value = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
-        if (!double.IsFinite(value))
-        {
-            throw new CalcException("non-finite result", 1);
-        }
-        return value;
+        Expr ast = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
+        return RequireFinite(EvalExpr(ast), 1);
     }
 
+    private static double EvalExpr(Expr expr) => expr switch
+    {
+        Expr.NumberExpr n => n.Value,
+        Expr.ConstExpr c => c.Name switch
+        {
+            "pi" => Math.PI,
+            "e" => Math.E,
+            "tau" => 2.0 * Math.PI,
+            _ => throw new CalcException($"unknown identifier '{c.Name}'", c.Col),
+        },
+        Expr.UnaryExpr u => RequireFinite(u.Op == TokenKind.Minus ? -EvalExpr(u.Operand) : EvalExpr(u.Operand), u.Col),
+        Expr.BinaryExpr b => EvalBinary(b),
+        Expr.CallExpr call => EvalCall(call),
+        _ => throw new CalcException("unsupported expression", expr.Col),
+    };
+
+    private static double EvalBinary(Expr.BinaryExpr b)
+    {
+        double l = EvalExpr(b.Left);
+        double r = EvalExpr(b.Right);
+        double res = b.Op switch
+        {
+            TokenKind.Plus => l + r,
+            TokenKind.Minus => l - r,
+            TokenKind.Star => l * r,
+            TokenKind.Slash => r == 0.0 ? throw new CalcException("division by zero", b.Col) : l / r,
+            TokenKind.Percent => r == 0.0 ? throw new CalcException("modulo by zero", b.Col) : l % r,
+            TokenKind.Caret => EvalPower(l, r, b.Col),
+            _ => throw new CalcException("unknown operator", b.Col),
+        };
+        return RequireFinite(res, b.Col);
+    }
+
+    private static double EvalPower(double l, double r, int col)
+    {
+        if (l == 0.0 && r < 0.0)
+        {
+            throw new CalcException("zero raised to a negative power", col);
+        }
+        if (l < 0.0 && r != Math.Floor(r))
+        {
+            throw new CalcException("negative base with non-integer exponent", col);
+        }
+        return Math.Pow(l, r);
+    }
+
+    private static double EvalCall(Expr.CallExpr call)
+    {
+        var args = call.Args.Select(EvalExpr).ToList();
+        double result = call.Name switch
+        {
+            "sqrt" when RequireArity(call, 1) => args[0] < 0.0
+                ? throw new CalcException("sqrt domain error: negative input", call.Col)
+                : Math.Sqrt(args[0]),
+            "abs" when RequireArity(call, 1) => Math.Abs(args[0]),
+            "floor" when RequireArity(call, 1) => Math.Floor(args[0]),
+            "ceil" when RequireArity(call, 1) => Math.Ceiling(args[0]),
+            "round" when RequireArity(call, 1) => RoundHalfAway(args[0]),
+            "ln" when RequireArity(call, 1) => args[0] <= 0.0
+                ? throw new CalcException("ln domain error: input must be > 0", call.Col)
+                : Math.Log(args[0]),
+            "log10" when RequireArity(call, 1) => args[0] <= 0.0
+                ? throw new CalcException("log10 domain error: input must be > 0", call.Col)
+                : Math.Log10(args[0]),
+            "exp" when RequireArity(call, 1) => Math.Exp(args[0]),
+            "min" when RequireArity(call, 2) => Math.Min(args[0], args[1]),
+            "max" when RequireArity(call, 2) => Math.Max(args[0], args[1]),
+            "pow" when RequireArity(call, 2) => EvalPower(args[0], args[1], call.Col),
+            _ => throw new CalcException($"unknown function '{call.Name}'", call.Col),
+        };
+        return RequireFinite(result, call.Col);
+    }
+
+    private static bool RequireArity(Expr.CallExpr call, int expected)
+    {
+        if (call.Args.Count != expected)
+        {
+            throw new CalcException($"{call.Name}() expects {expected} argument(s), got {call.Args.Count}", call.Col);
+        }
+        return true;
+    }
+
+    private static double RoundHalfAway(double x) => x >= 0.0 ? Math.Floor(x + 0.5) : -Math.Floor(-x + 0.5);
+
+    private static double RequireFinite(double v, int col) =>
+        double.IsFinite(v) ? v : throw new CalcException("non-finite result", col);
+
     public static double SnapZero(double x) => Math.Abs(x) < ZeroSnap ? 0.0 : x;
 
     public static string FormatReal(double raw, int precision = DefaultPrecision)
     {
```

</details>

<details open>
<summary><b>calcus/csharp/tests/CalcusTests.cs</b> <code>(4.5kB +1.6kB: -0 +25)</code></summary>

```diff
@@ -55,11 +55,36 @@
         AssertClose(10.0, Program.Evaluate("((10 + 5) / (6 - 3)) * 2"), "nested parens");
         AssertClose(3.5, Program.Evaluate("7 / 2"), "float div");
         AssertClose(1.0, Program.Evaluate("10 % 3"), "modulo");
         AssertClose(-1.0, Program.Evaluate("-7 % 3"), "neg modulo");
+        AssertClose(512.0, Program.Evaluate("2^3^2"), "right-assoc power");
+        AssertClose(-4.0, Program.Evaluate("-2^2"), "unary lower than power");
+        AssertClose(4.0, Program.Evaluate("(-2)^2"), "grouped neg power");
+        AssertClose(Math.PI, Program.Evaluate("pi"), "pi");
+        AssertClose(Math.E, Program.Evaluate("e"), "e");
+        AssertClose(2.0 * Math.PI, Program.Evaluate("tau"), "tau");
+        AssertClose(3.0, Program.Evaluate("sqrt(9)"), "sqrt");
+        AssertClose(5.0, Program.Evaluate("abs(-5)"), "abs");
+        AssertClose(2.0, Program.Evaluate("floor(2.9)"), "floor");
+        AssertClose(3.0, Program.Evaluate("ceil(2.1)"), "ceil");
+        AssertClose(-2.0, Program.Evaluate("round(-1.5)"), "round half away");
+        AssertClose(0.0, Program.Evaluate("ln(1)"), "ln");
+        AssertClose(2.0, Program.Evaluate("log10(100)"), "log10");
+        AssertClose(1.0, Program.Evaluate("exp(0)"), "exp");
+        AssertClose(2.0, Program.Evaluate("min(5, 2)"), "min");
+        AssertClose(5.0, Program.Evaluate("max(5, 2)"), "max");
+        AssertClose(16.0, Program.Evaluate("pow(2, 4)"), "pow");
         AssertEq("0", Program.FormatReal(-0.0), "format neg zero");
         AssertEq("1e12", Program.FormatReal(1e12), "format sci large");
         AssertEq("2.5e-7", Program.FormatReal(2.5e-7), "format sci small");
+        AssertFails("sqrt(-1)", "negative input", "sqrt neg");
+        AssertFails("ln(0)", "> 0", "ln zero");
+        AssertFails("log10(-1)", "> 0", "log10 neg");
+        AssertFails("0^-1", "negative power", "zero neg pow");
+        AssertFails("(-2)^0.5", "non-integer exponent", "neg frac pow");
+        AssertFails("min(1)", "expects 2 argument", "min arity");
+        AssertFails("foo", "unknown identifier", "unknown ident");
+        AssertFails("foo(1)", "unknown function", "unknown fn");
         AssertFails("5 / 0", "division by zero", "div zero");
         AssertFails("5 % 0", "modulo by zero", "mod zero");
         AssertFails("(1 + 2", "unclosed", "unclosed paren");
         AssertFails("1 + * 2", "col 5", "unexpected token span");
```

</details>
