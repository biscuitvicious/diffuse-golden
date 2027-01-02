### Diff Summary

**13 files changed**: **-632** deletions, **+958** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `README.md` | `2.7kB +7B` | -1 | +1 |
| `calcus/csharp/Makefile` | `0.8kB` | -1 | +1 |
| `calcus/csharp/Program.cs` | `1.3kB −19kB` | -596 | +25 |
| `calcus/csharp/tests/CalcusTests.cs` | `7kB +2.5kB` | -34 | +74 |
| `calcus/csharp/CalcException.cs` | `added, +0.6kB` | -0 | +23 |
| `calcus/csharp/Cli.cs` | `added, +3.5kB` | -0 | +102 |
| `calcus/csharp/Complex.cs` | `added, +6kB` | -0 | +186 |
| `calcus/csharp/Evaluator.cs` | `added, +6kB` | -0 | +122 |
| `calcus/csharp/Expr.cs` | `added, +0.5kB` | -0 | +15 |
| `calcus/csharp/Formatter.cs` | `added, +3.8kB` | -0 | +117 |
| `calcus/csharp/Lexer.cs` | `added, +4.8kB` | -0 | +145 |
| `calcus/csharp/Parser.cs` | `added, +3.5kB` | -0 | +125 |
| `calcus/csharp/Token.cs` | `added, +296B` | -0 | +22 |

<details open>
<summary><b>README.md</b> <code>(2.7kB +7B: -1 +1)</code></summary>

```diff
@@ -5,9 +5,9 @@
 ## Subprojects
 
 | Directory | Domain | Stack |
 | :--- | :--- | :--- |
-| `calcus/` | Command-line arithmetic expression calculator | C11, C++20, Go, Python 3.12, TypeScript, JavaScript, Perl v5.40, PHP 8.3, Java 25, Kotlin 2.4 |
+| `calcus/` | Command-line arithmetic expression calculator | C11, C++20, Go, Python 3.12, TypeScript, JavaScript, Perl v5.40, PHP 8.3, Java 25, Kotlin 2.4, C# 14 |
 | `web/meridian/` | **Meridian Observatory** static skywatching almanac | HTML5, CSS3, XML (SVG, Atom 1.0, Sitemap) |
 | `web/solstice/html/` | **Solstice** single-page solar clock & daylight calculator | HTML5 with inline CSS, JS, JSON, ES module, event handlers, and SVG assets |
 | `web/solstice/astro/` | **Solar Dial Islands** multi-framework clock dial | Astro, Vue 3, Svelte 5, Markdown (YAML/TOML frontmatter), YAML |
 | `web/solstice/scss/` | **Solstice Stylesheets** preprocessor showcase | SCSS, Less, HTML5 |
```

</details>

<details open>
<summary><b>calcus/csharp/Makefile</b> <code>(0.8kB: -1 +1)</code></summary>

```diff
@@ -14,9 +14,9 @@
 unit: build
 	$(ENV) $(DOTNET) tests/bin/Debug/net10.0/Calcus.Tests.dll
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 5 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/csharp/Program.cs</b> <code>(1.3kB −19kB: -596 +25)</code></summary>

```diff
@@ -1,618 +1,47 @@
 #nullable enable
 
-using System.Globalization;
-using System.Runtime.CompilerServices;
-using System.Text;
-
 namespace Calcus;
 
-/// <summary>
-/// Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
-/// </summary>
-public sealed class CalcException : Exception
-{
-    public int? Col { get; init; }
-
-    public CalcException(string message, int? col = null) : base(message)
-    {
-        Col = col;
-    }
-
-    public string Format() => Col is int c ? $"error[col {c}]: {Message}" : $"error: {Message}";
-}
-
-/// <summary>
-/// Immutable complex value type with operator overloads and Smith division for numerical stability.
-/// </summary>
-public readonly record struct Complex(double Re, double Im = 0.0)
-{
-    public const double ZeroSnap = 1e-12;
-
-    public static readonly Complex Zero = new(0.0, 0.0);
-    public static readonly Complex One = new(1.0, 0.0);
-    public static readonly Complex I = new(0.0, 1.0);
-
-    public bool IsFinite => double.IsFinite(Re) && double.IsFinite(Im);
-    public bool IsReal => Math.Abs(Im) < ZeroSnap;
-    public bool IsZero => Re == 0.0 && Im == 0.0;
-
-    public static Complex Real(double value) => new(value, 0.0);
-    public static Complex Imag(double value) => new(0.0, value);
-
-    public static Complex operator +(Complex a) => a;
-    public static Complex operator -(Complex a) => new(-a.Re, -a.Im);
-    public static Complex operator +(Complex a, Complex b) => new(a.Re + b.Re, a.Im + b.Im);
-    public static Complex operator -(Complex a, Complex b) => new(a.Re - b.Re, a.Im - b.Im);
-    public static Complex operator *(Complex a, Complex b) => new(
-        a.Re * b.Re - a.Im * b.Im,
-        a.Re * b.Im + a.Im * b.Re
-    );
-
-    public static Complex operator /(Complex a, Complex b)
-    {
-        double c = b.Re;
-        double d = b.Im;
-        if (Math.Abs(c) >= Math.Abs(d))
-        {
-            double r = d / c;
-            double denom = c + d * r;
-            return new((a.Re + a.Im * r) / denom, (a.Im - a.Re * r) / denom);
-        }
-        else
-        {
-            double r = c / d;
-            double denom = d + c * r;
-            return new((a.Re * r + a.Im) / denom, (a.Im * r - a.Re) / denom);
-        }
-    }
-
-    public Complex Conj() => new(Re, -Im);
-    public double Abs() => Math.Sqrt(Re * Re + Im * Im);
-    public double Arg() => Math.Atan2(Im == 0.0 ? 0.0 : Im, Re == 0.0 ? 0.0 : Re);
-
-    public double RequireReal(string name, int col)
-    {
-        if (Math.Abs(Im) >= ZeroSnap)
-        {
-            throw new CalcException($"{name} requires real input", col);
-        }
-        return Re;
-    }
-
-    public Complex RequireFinite(int col) =>
-        IsFinite ? this : throw new CalcException("non-finite result", col);
-}
-
-internal static class ComplexExtensions
-{
-    private static readonly double Ln10 = Math.Log(10.0);
-
-    public static Complex ToComplex(this double value) => Complex.Real(value);
-
-    public static Complex SqrtPrincipal(this Complex z)
-    {
-        if (z.Im == 0.0 && z.Re >= 0.0)
-        {
-            return Complex.Real(Math.Sqrt(z.Re));
-        }
-        double mag = z.Abs();
-        double u = Math.Sqrt(Math.Max(0.0, (mag + z.Re) / 2.0));
-        double vMag = Math.Sqrt(Math.Max(0.0, (mag - z.Re) / 2.0));
-        double v = z.Im < 0.0 ? -vMag : vMag;
-        return new(u, v);
-    }
-
-    public static Complex ExpPrincipal(this Complex z)
-    {
-        double mag = Math.Exp(z.Re);
-        return new(mag * Math.Cos(z.Im), mag * Math.Sin(z.Im));
-    }
-
-    public static Complex LnPrincipal(this Complex z, int col)
-    {
-        if (z.IsZero)
-        {
-            throw new CalcException("ln domain error: zero input", col);
-        }
-        return new(Math.Log(z.Abs()), z.Arg());
-    }
-
-    public static Complex Log10Principal(this Complex z, int col)
-    {
-        if (z.IsZero)
-        {
-            throw new CalcException("log10 domain error: zero input", col);
-        }
-        return z.LnPrincipal(col) / Complex.Real(Ln10);
-    }
-
-    public static Complex PowPrincipal(this Complex b, Complex e, int col)
-    {
-        if (b.IsZero)
-        {
-            if (e.IsZero) return Complex.One;
-            if (e.IsReal && e.Re > 0.0) return Complex.Zero;
-            throw new CalcException("zero raised to a non-positive or complex power", col);
-        }
-        if (b.IsReal && e.IsReal && (b.Re > 0.0 || e.Re == Math.Floor(e.Re)))
-        {
-            return Math.Pow(b.Re, e.Re).ToComplex();
-        }
-        return (e * b.LnPrincipal(col)).ExpPrincipal();
-    }
-}
-
-public enum TokenKind
-{
-    Number,
-    Imag,
-    Ident,
-    Plus,
-    Minus,
-    Star,
-    Slash,
-    Percent,
-    Caret,
-    Comma,
-    LParen,
-    RParen,
-    Eof,
-}
-
-public readonly record struct Token(TokenKind Kind, double Value, string Text, int Col);
-
-/// <summary>
-/// Stage 4 expression AST node hierarchy.
-/// </summary>
-public abstract record Expr(int Col)
-{
-    public sealed record LiteralExpr(Complex Value, int Col) : Expr(Col);
-    public sealed record ConstExpr(string Name, int Col) : Expr(Col);
-    public sealed record UnaryExpr(TokenKind Op, Expr Operand, int Col) : Expr(Col);
-    public sealed record BinaryExpr(TokenKind Op, Expr Left, Expr Right, int Col) : Expr(Col);
-    public sealed record CallExpr(string Name, List<Expr> Args, int Col) : Expr(Col);
-}
-
-internal sealed class Lexer
-{
-    private readonly byte[] _bytes;
-    private int _pos;
-
-    public Lexer(string input) => _bytes = Encoding.UTF8.GetBytes(input);
-
-    public List<Token> Tokenize()
-    {
-        var tokens = new List<Token>();
-        while (_pos < _bytes.Length)
-        {
-            byte b = _bytes[_pos];
-            switch (b)
-            {
-                case (byte)' ':
-                case (byte)'\t':
-                case (byte)'\n':
-                case (byte)'\r':
-                    _pos++;
-                    break;
-                case (byte)'+': Emit(tokens, TokenKind.Plus); break;
-                case (byte)'-': Emit(tokens, TokenKind.Minus); break;
-                case (byte)'*': Emit(tokens, TokenKind.Star); break;
-                case (byte)'/': Emit(tokens, TokenKind.Slash); break;
-                case (byte)'%': Emit(tokens, TokenKind.Percent); break;
-                case (byte)'^': Emit(tokens, TokenKind.Caret); break;
-                case (byte)',': Emit(tokens, TokenKind.Comma); break;
-                case (byte)'(': Emit(tokens, TokenKind.LParen); break;
-                case (byte)')': Emit(tokens, TokenKind.RParen); break;
-                default:
-                    if (IsAsciiDigit(b) || b == (byte)'.')
-                    {
-                        tokens.Add(ReadNumber());
-                    }
-                    else if (IsIdentStart(b))
-                    {
-                        tokens.Add(ReadIdent());
-                    }
-                    else
-                    {
-                        throw new CalcException($"unexpected character '{DescribeByte(b)}'", _pos + 1);
-                    }
-                    break;
-            }
-        }
-        tokens.Add(new Token(TokenKind.Eof, 0.0, "", _bytes.Length + 1));
-        return tokens;
-    }
-
-    private void Emit(List<Token> tokens, TokenKind kind)
-    {
-        tokens.Add(new Token(kind, 0.0, "", _pos + 1));
-        _pos++;
-    }
-
-    private Token ReadNumber()
-    {
-        int start = _pos;
-        bool sawDigit = false;
-        while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
-        {
-            sawDigit = true;
-            _pos++;
-        }
-        if (_pos < _bytes.Length && _bytes[_pos] == (byte)'.')
-        {
-            _pos++;
-            while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
-            {
-                sawDigit = true;
-                _pos++;
-            }
-        }
-        if (!sawDigit)
-        {
-            throw new CalcException("invalid number literal", start + 1);
-        }
-        if (_pos < _bytes.Length && (_bytes[_pos] == (byte)'e' || _bytes[_pos] == (byte)'E'))
-        {
-            int expStart = _pos++;
-            if (_pos < _bytes.Length && (_bytes[_pos] == (byte)'+' || _bytes[_pos] == (byte)'-'))
-            {
-                _pos++;
-            }
-            int digitsStart = _pos;
-            while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
-            {
-                _pos++;
-            }
-            if (_pos == digitsStart)
-            {
-                throw new CalcException("invalid exponent in number literal", expStart + 1);
-            }
-        }
-        string raw = Encoding.UTF8.GetString(_bytes, start, _pos - start);
-        if (!double.TryParse(raw, NumberStyles.Float, CultureInfo.InvariantCulture, out double value))
-        {
-            throw new CalcException("invalid number literal", start + 1);
-        }
-        if (!double.IsFinite(value))
-        {
-            throw new CalcException("number literal out of range", start + 1);
-        }
-        if (_pos < _bytes.Length && _bytes[_pos] == (byte)'i' &&
-            (_pos + 1 >= _bytes.Length || !IsIdentPart(_bytes[_pos + 1])))
-        {
-            _pos++;
-            return new Token(TokenKind.Imag, value, "", start + 1);
-        }
-        return new Token(TokenKind.Number, value, "", start + 1);
-    }
-
-    private Token ReadIdent()
-    {
-        int start = _pos;
-        while (_pos < _bytes.Length && IsIdentPart(_bytes[_pos]))
-        {
-            _pos++;
-        }
-        string name = Encoding.UTF8.GetString(_bytes, start, _pos - start);
-        return new Token(TokenKind.Ident, 0.0, name, start + 1);
-    }
-
-    [MethodImpl(MethodImplOptions.AggressiveInlining)]
-    private static bool IsAsciiDigit(byte b) => b is >= (byte)'0' and <= (byte)'9';
-
-    [MethodImpl(MethodImplOptions.AggressiveInlining)]
-    private static bool IsIdentStart(byte b) =>
-        b is (>= (byte)'A' and <= (byte)'Z') or (>= (byte)'a' and <= (byte)'z') or (byte)'_';
-
-    private static bool IsIdentPart(byte b) => IsIdentStart(b) || IsAsciiDigit(b);
-
-    private static string DescribeByte(byte b) => b is >= 0x20 and <= 0x7E
-        ? ((char)b).ToString()
-        : $"0x{b:x2}";
-}
-
-internal sealed class Parser
-{
-    private readonly List<Token> _tokens;
-    private int _idx;
-
-    public Parser(List<Token> tokens) => _tokens = tokens;
-
-    public Expr ParseExpression()
-    {
-        Expr expr = ParseExpr();
-        Token tok = Peek();
-        if (tok.Kind != TokenKind.Eof)
-        {
-            throw new CalcException("unexpected trailing token", tok.Col);
-        }
-        return expr;
-    }
-
-    private Expr ParseExpr()
-    {
-        Expr node = ParseTerm();
-        while (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
-        {
-            Token op = Advance();
-            node = new Expr.BinaryExpr(op.Kind, node, ParseTerm(), op.Col);
-        }
-        return node;
-    }
-
-    private Expr ParseTerm()
-    {
-        Expr node = ParseUnary();
-        while (Peek().Kind is TokenKind.Star or TokenKind.Slash or TokenKind.Percent)
-        {
-            Token op = Advance();
-            node = new Expr.BinaryExpr(op.Kind, node, ParseUnary(), op.Col);
-        }
-        return node;
-    }
-
-    private Expr ParseUnary() => Peek().Kind switch
-    {
-        TokenKind.Plus or TokenKind.Minus => ParseUnaryOp(),
-        _ => ParsePower(),
-    };
-
-    private Expr ParseUnaryOp()
-    {
-        Token op = Advance();
-        return new Expr.UnaryExpr(op.Kind, ParseUnary(), op.Col);
-    }
-
-    private Expr ParsePower()
-    {
-        Expr baseExpr = ParsePrimary();
-        if (Peek().Kind == TokenKind.Caret)
-        {
-            Token op = Advance();
-            return new Expr.BinaryExpr(TokenKind.Caret, baseExpr, ParseUnary(), op.Col);
-        }
-        return baseExpr;
-    }
-
-    private Expr ParsePrimary()
-    {
-        Token tok = Peek();
-        switch (tok.Kind)
-        {
-            case TokenKind.Number:
-                Advance();
-                return new Expr.LiteralExpr(Complex.Real(tok.Value), tok.Col);
-            case TokenKind.Imag:
-                Advance();
-                return new Expr.LiteralExpr(Complex.Imag(tok.Value), tok.Col);
-            case TokenKind.Ident:
-                Token ident = Advance();
-                return Peek().Kind == TokenKind.LParen
-                    ? ParseCall(ident)
-                    : new Expr.ConstExpr(ident.Text, ident.Col);
-            case TokenKind.LParen:
-                Token open = Advance();
-                Expr inner = ParseExpr();
-                Token close = Peek();
-                if (close.Kind != TokenKind.RParen)
-                {
-                    throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
-                }
-                Advance();
-                return inner;
-            case TokenKind.RParen:
-                throw new CalcException("unexpected ')'", tok.Col);
-            default:
-                throw new CalcException("expected expression", tok.Col);
-        }
-    }
-
-    private Expr ParseCall(Token ident)
-    {
-        Token open = Advance();
-        var args = new List<Expr>();
-        if (Peek().Kind != TokenKind.RParen)
-        {
-            args.Add(ParseExpr());
-            while (Peek().Kind == TokenKind.Comma)
-            {
-                Advance();
-                args.Add(ParseExpr());
-            }
-        }
-        Token close = Peek();
-        if (close.Kind != TokenKind.RParen)
-        {
-            throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
-        }
-        Advance();
-        return new Expr.CallExpr(ident.Text, args, ident.Col);
-    }
-
-    private Token Peek() => _tokens[_idx];
-    private Token Advance() => _tokens[_idx++];
-}
-
 public static class Program
 {
-    private const double FixedMin = 1e-6;
-    private const double FixedMax = 1e12;
-    private const int DefaultPrecision = 9;
-
-    /// <summary>
-    /// Evaluates a Stage 4 complex expression string.
-    /// </summary>
-    /// <param name="expr">Expression source text.</param>
-    /// <returns>Finite complex result.</returns>
-    public static Complex Evaluate(string expr)
-    {
-        Expr ast = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
-        return EvalExpr(ast).RequireFinite(1);
-    }
-
-    private static Complex EvalExpr(Expr expr) => expr switch
-    {
-        Expr.LiteralExpr l => l.Value,
-        Expr.ConstExpr c => c.Name switch
-        {
-            "pi" => Math.PI.ToComplex(),
-            "e" => Math.E.ToComplex(),
-            "tau" => (2.0 * Math.PI).ToComplex(),
-            "i" => Complex.I,
-            _ => throw new CalcException($"unknown identifier '{c.Name}'", c.Col),
-        },
-        Expr.UnaryExpr u => (u.Op == TokenKind.Minus ? -EvalExpr(u.Operand) : +EvalExpr(u.Operand)).RequireFinite(u.Col),
-        Expr.BinaryExpr b => EvalBinary(b),
-        Expr.CallExpr call => EvalCall(call),
-        _ => throw new CalcException("unsupported expression", expr.Col),
-    };
-
-    private static Complex EvalBinary(Expr.BinaryExpr b)
-    {
-        Complex l = EvalExpr(b.Left);
-        Complex r = EvalExpr(b.Right);
-        Complex res = b.Op switch
-        {
-            TokenKind.Plus => l + r,
-            TokenKind.Minus => l - r,
-            TokenKind.Star => l * r,
-            TokenKind.Slash => r.IsZero ? throw new CalcException("division by zero", b.Col) : l / r,
-            TokenKind.Percent => EvalMod(l, r, b.Col),
-            TokenKind.Caret => l.PowPrincipal(r, b.Col),
-            _ => throw new CalcException("unknown operator", b.Col),
-        };
-        return res.RequireFinite(b.Col);
-    }
-
-    private static Complex EvalMod(Complex l, Complex r, int col)
-    {
-        double lv = l.RequireReal("%", col);
-        double rv = r.RequireReal("%", col);
-        if (rv == 0.0)
-        {
-            throw new CalcException("modulo by zero", col);
-        }
-        return Complex.Real(lv % rv);
-    }
-
-    private static Complex EvalCall(Expr.CallExpr call)
-    {
-        var args = call.Args.Select(EvalExpr).ToList();
-        Complex result = call.Name switch
-        {
-            "sqrt" when RequireArity(call, 1) => args[0].SqrtPrincipal(),
-            "abs" when RequireArity(call, 1) => Complex.Real(args[0].Abs()),
-            "arg" when RequireArity(call, 1) => Complex.Real(args[0].Arg()),
-            "re" when RequireArity(call, 1) => Complex.Real(args[0].Re),
-            "im" when RequireArity(call, 1) => Complex.Real(args[0].Im),
-            "conj" when RequireArity(call, 1) => args[0].Conj(),
-            "floor" when RequireArity(call, 1) => Math.Floor(args[0].RequireReal("floor", call.Col)).ToComplex(),
-            "ceil" when RequireArity(call, 1) => Math.Ceiling(args[0].RequireReal("ceil", call.Col)).ToComplex(),
-            "round" when RequireArity(call, 1) => RoundHalfAway(args[0].RequireReal("round", call.Col)).ToComplex(),
-            "ln" when RequireArity(call, 1) => args[0].LnPrincipal(call.Col),
-            "log10" when RequireArity(call, 1) => args[0].Log10Principal(call.Col),
-            "exp" when RequireArity(call, 1) => args[0].ExpPrincipal(),
-            "min" when RequireArity(call, 2) => Math.Min(args[0].RequireReal("min", call.Col), args[1].RequireReal("min", call.Col)).ToComplex(),
-            "max" when RequireArity(call, 2) => Math.Max(args[0].RequireReal("max", call.Col), args[1].RequireReal("max", call.Col)).ToComplex(),
-            "pow" when RequireArity(call, 2) => args[0].PowPrincipal(args[1], call.Col),
-            _ => throw new CalcException($"unknown function '{call.Name}'", call.Col),
-        };
-        return result.RequireFinite(call.Col);
-    }
-
-    private static bool RequireArity(Expr.CallExpr call, int expected)
-    {
-        if (call.Args.Count != expected)
-        {
-            throw new CalcException($"{call.Name}() expects {expected} argument(s), got {call.Args.Count}", call.Col);
-        }
-        return true;
-    }
-
-    private static double RoundHalfAway(double x) => x >= 0.0 ? Math.Floor(x + 0.5) : -Math.Floor(-x + 0.5);
-
-    public static double SnapZero(double x) => Math.Abs(x) < Complex.ZeroSnap ? 0.0 : x;
-
-    public static string FormatReal(double raw, int precision = DefaultPrecision)
-    {
-        if (!double.IsFinite(raw))
-        {
-            throw new CalcException("non-finite result");
-        }
-        double x = SnapZero(raw);
-        if (x == 0.0)
-        {
-            return "0";
-        }
-        double mag = Math.Abs(x);
-        if (mag >= FixedMin && mag < FixedMax)
-        {
-            decimal dec = Math.Round((decimal)x, precision, MidpointRounding.AwayFromZero);
-            string s = dec.ToString($"F{precision}", CultureInfo.InvariantCulture);
-            if (s.Contains('.'))
-            {
-                s = s.TrimEnd('0').TrimEnd('.');
-            }
-            return s == "-0" ? "0" : s;
-        }
-        string formatted = x.ToString($"e{precision}", CultureInfo.InvariantCulture);
-        int eIdx = formatted.IndexOf('e');
-        string mantissa = formatted[..eIdx];
-        if (mantissa.Contains('.'))
-        {
-            mantissa = mantissa.TrimEnd('0').TrimEnd('.');
-        }
-        string expRaw = formatted[(eIdx + 1)..];
-        string expSign = expRaw.StartsWith('-') ? "-" : "";
-        string expDigits = expRaw.TrimStart('+', '-').TrimStart('0');
-        if (expDigits.Length == 0)
-        {
-            expDigits = "0";
-        }
-        string result = $"{mantissa}e{expSign}{expDigits}";
-        return result == "-0e0" ? "0" : result;
-    }
-
-    public static string FormatComplex(Complex raw, int precision = DefaultPrecision)
-    {
-        if (!raw.IsFinite)
-        {
-            throw new CalcException("non-finite result");
-        }
-        double re = SnapZero(raw.Re);
-        double im = SnapZero(raw.Im);
-        if (im == 0.0)
-        {
-            return FormatReal(re, precision);
-        }
-        string imagMag = FormatReal(Math.Abs(im), precision);
-        string imagPart = imagMag == "1" ? "i" : $"{imagMag}i";
-        if (re == 0.0)
-        {
-            return im < 0.0 ? $"-{imagPart}" : imagPart;
-        }
-        string realPart = FormatReal(re, precision);
-        return im < 0.0 ? $"{realPart} - {imagPart}" : $"{realPart} + {imagPart}";
-    }
-
     public static int Main(string[] args)
     {
-        var exprArgs = args.Length > 0 && args[0] == "--" ? args[1..] : args;
-        if (exprArgs.Length == 0)
-        {
-            Console.Error.WriteLine("usage: calcus [--] <EXPR>...");
-            return 2;
-        }
-        string expr = string.Join(" ", exprArgs);
+        CliCommand cmd;
         try
         {
-            Console.WriteLine(FormatComplex(Evaluate(expr)));
-            return 0;
+            cmd = Cli.Parse(args);
         }
-        catch (CalcException ex)
+        catch (CliException ex)
         {
-            Console.Error.WriteLine(ex.Format());
-            return 1;
+            Console.Error.WriteLine($"error: {ex.Message}");
+            return 2;
+        }
+
+        switch (cmd)
+        {
+            case CliCommand.Help:
+                Console.WriteLine(Cli.HelpText);
+                return 0;
+            case CliCommand.Version:
+                Console.WriteLine($"calcus {Cli.Version}");
+                return 0;
+            case CliCommand.Eval eval:
+                try
+                {
+                    Complex value = Evaluator.Evaluate(eval.Expr, eval.Mode);
+                    string output = eval.Json
+                        ? Formatter.FormatJson(eval.Expr, value, eval.Precision)
+                        : Formatter.FormatComplex(value, eval.Precision);
+                    Console.WriteLine(output);
+                    return 0;
+                }
+                catch (CalcException ex)
+                {
+                    Console.Error.WriteLine(ex.Format());
+                    return 1;
+                }
+            default:
+                return 2;
         }
     }
 }
```

</details>

<details open>
<summary><b>calcus/csharp/tests/CalcusTests.cs</b> <code>(7kB +2.5kB: -34 +74)</code></summary>

```diff
@@ -36,9 +36,9 @@
     private static void AssertFails(string expr, string expectedSubstr, string label)
     {
         try
         {
-            Complex v = Program.Evaluate(expr);
+            Complex v = Evaluator.Evaluate(expr);
             throw new InvalidOperationException($"{label}: expected failure for '{expr}', got {v}");
         }
         catch (CalcException ex)
         {

@@ -50,45 +50,85 @@
             _passed++;
         }
     }
 
+    private static void AssertCliFails(string[] args, string expectedSubstr, string label)
+    {
+        try
+        {
+            CliCommand cmd = Cli.Parse(args);
+            throw new InvalidOperationException($"{label}: expected CLI error, got {cmd}");
+        }
+        catch (CliException ex)
+        {
+            if (!ex.Message.Contains(expectedSubstr, StringComparison.Ordinal))
+            {
+                throw new InvalidOperationException($"{label}: expected '{expectedSubstr}' in '{ex.Message}'");
+            }
+            _passed++;
+        }
+    }
+
     public static void Main()
     {
-        AssertClose(3.0, Program.Evaluate("1 + 2").Re, "basic add");
-        AssertClose(7.0, Program.Evaluate("10 - 3").Re, "basic sub");
-        AssertClose(14.0, Program.Evaluate("2 + 3 * 4").Re, "precedence");
-        AssertClose(512.0, Program.Evaluate("2^3^2").Re, "right-assoc power");
-        AssertClose(Math.PI, Program.Evaluate("pi").Re, "pi");
-        AssertClose(Math.E, Program.Evaluate("e").Re, "e");
-        AssertClose(2.0 * Math.PI, Program.Evaluate("tau").Re, "tau");
-        AssertClose(3.0, Program.Evaluate("sqrt(9)").Re, "sqrt");
-        AssertClose(5.0, Program.Evaluate("abs(-5)").Re, "abs");
-        AssertClose(2.0, Program.Evaluate("floor(2.9)").Re, "floor");
-        AssertClose(3.0, Program.Evaluate("ceil(2.1)").Re, "ceil");
-        AssertClose(-2.0, Program.Evaluate("round(-1.5)").Re, "round half away");
-        AssertClose(16.0, Program.Evaluate("pow(2, 4)").Re, "pow");
-        AssertComplexClose(new Complex(-1.0, 0.0), Program.Evaluate("i * i"), "i squared");
-        AssertComplexClose(new Complex(11.0, 2.0), Program.Evaluate("(1 + 2i) * (3 - 4i)"), "complex mul");
-        AssertComplexClose(new Complex(0.0, 1.0), Program.Evaluate("sqrt(-1)"), "sqrt neg");
-        AssertComplexClose(new Complex(0.0, -1.0), Program.Evaluate("i ^ 3"), "i cubed");
-        AssertComplexClose(Complex.Zero, Program.Evaluate("e ^ (i * pi) + 1"), "euler identity");
-        AssertComplexClose(new Complex(3.0, -4.0), Program.Evaluate("conj(3 + 4i)"), "conj");
-        AssertClose(3.0, Program.Evaluate("re(3 + 4i)").Re, "re");
-        AssertClose(4.0, Program.Evaluate("im(3 + 4i)").Re, "im");
-        AssertClose(5.0, Program.Evaluate("abs(3 + 4i)").Re, "abs complex");
-        AssertClose(Math.PI, Program.Evaluate("arg(-1)").Re, "arg -1");
-        AssertComplexClose(new Complex(0.0, Math.PI), Program.Evaluate("ln(-1)"), "ln -1");
-        AssertComplexClose(new Complex(0.0, 2.0), Program.Evaluate("4i / 2"), "smith div real");
-        AssertComplexClose(new Complex(2.0, 0.0), Program.Evaluate("4i / 2i"), "smith div imag");
-        AssertEq("0", Program.FormatComplex(new Complex(-0.0, -0.0)), "format neg zero");
-        AssertEq("i", Program.FormatComplex(Complex.I), "format i");
-        AssertEq("-i", Program.FormatComplex(-Complex.I), "format -i");
-        AssertEq("1 - i", Program.FormatComplex(new Complex(1.0, -1.0)), "format 1 - i");
-        AssertEq("3 + 4i", Program.FormatComplex(new Complex(3.0, 4.0)), "format 3 + 4i");
-        AssertEq("1e12", Program.FormatReal(1e12), "format sci large");
-        AssertEq("2.5e-7", Program.FormatReal(2.5e-7), "format sci small");
+        AssertClose(3.0, Evaluator.Evaluate("1 + 2").Re, "basic add");
+        AssertClose(7.0, Evaluator.Evaluate("10 - 3").Re, "basic sub");
+        AssertClose(14.0, Evaluator.Evaluate("2 + 3 * 4").Re, "precedence");
+        AssertClose(512.0, Evaluator.Evaluate("2^3^2").Re, "right-assoc power");
+        AssertClose(Math.PI, Evaluator.Evaluate("pi").Re, "pi");
+        AssertClose(Math.E, Evaluator.Evaluate("e").Re, "e");
+        AssertClose(2.0 * Math.PI, Evaluator.Evaluate("tau").Re, "tau");
+        AssertClose(3.0, Evaluator.Evaluate("sqrt(9)").Re, "sqrt");
+        AssertClose(5.0, Evaluator.Evaluate("abs(-5)").Re, "abs");
+        AssertClose(2.0, Evaluator.Evaluate("floor(2.9)").Re, "floor");
+        AssertClose(3.0, Evaluator.Evaluate("ceil(2.1)").Re, "ceil");
+        AssertClose(-2.0, Evaluator.Evaluate("round(-1.5)").Re, "round half away");
+        AssertClose(16.0, Evaluator.Evaluate("pow(2, 4)").Re, "pow");
+        AssertComplexClose(new Complex(-1.0, 0.0), Evaluator.Evaluate("i * i"), "i squared");
+        AssertComplexClose(new Complex(11.0, 2.0), Evaluator.Evaluate("(1 + 2i) * (3 - 4i)"), "complex mul");
+        AssertComplexClose(new Complex(0.0, 1.0), Evaluator.Evaluate("sqrt(-1)"), "sqrt neg");
+        AssertComplexClose(new Complex(0.0, -1.0), Evaluator.Evaluate("i ^ 3"), "i cubed");
+        AssertComplexClose(Complex.Zero, Evaluator.Evaluate("e ^ (i * pi) + 1"), "euler identity");
+        AssertComplexClose(new Complex(3.0, -4.0), Evaluator.Evaluate("conj(3 + 4i)"), "conj");
+        AssertClose(3.0, Evaluator.Evaluate("re(3 + 4i)").Re, "re");
+        AssertClose(4.0, Evaluator.Evaluate("im(3 + 4i)").Re, "im");
+        AssertClose(5.0, Evaluator.Evaluate("abs(3 + 4i)").Re, "abs complex");
+        AssertClose(Math.PI, Evaluator.Evaluate("arg(-1)").Re, "arg -1");
+        AssertComplexClose(new Complex(0.0, Math.PI), Evaluator.Evaluate("ln(-1)"), "ln -1");
+        AssertComplexClose(new Complex(0.0, 2.0), Evaluator.Evaluate("4i / 2"), "smith div real");
+        AssertComplexClose(new Complex(2.0, 0.0), Evaluator.Evaluate("4i / 2i"), "smith div imag");
+        AssertClose(0.0, Evaluator.Evaluate("sin(pi)").Re, "sin pi");
+        AssertClose(-1.0, Evaluator.Evaluate("cos(pi)").Re, "cos pi");
+        AssertClose(1.0, Evaluator.Evaluate("tan(pi / 4)").Re, "tan pi/4");
+        AssertClose(0.5, Evaluator.Evaluate("sin(30)", AngleMode.Deg).Re, "sin 30 deg");
+        AssertClose(30.0, Evaluator.Evaluate("asin(0.5)", AngleMode.Deg).Re, "asin 0.5 deg");
+        AssertClose(60.0, Evaluator.Evaluate("acos(0.5)", AngleMode.Deg).Re, "acos 0.5 deg");
+        AssertClose(45.0, Evaluator.Evaluate("atan(1)", AngleMode.Deg).Re, "atan 1 deg");
+        AssertClose(45.0, Evaluator.Evaluate("atan2(1, 1)", AngleMode.Deg).Re, "atan2 deg");
+        AssertClose(1.0, Evaluator.Evaluate("cosh(1)^2 - sinh(1)^2").Re, "hyperbolic identity");
+        AssertClose(Math.Tanh(1.0), Evaluator.Evaluate("tanh(1)").Re, "tanh 1");
+        AssertEq("0", Formatter.FormatComplex(new Complex(-0.0, -0.0)), "format neg zero");
+        AssertEq("i", Formatter.FormatComplex(Complex.I), "format i");
+        AssertEq("-i", Formatter.FormatComplex(-Complex.I), "format -i");
+        AssertEq("1 - i", Formatter.FormatComplex(new Complex(1.0, -1.0)), "format 1 - i");
+        AssertEq("3 + 4i", Formatter.FormatComplex(new Complex(3.0, 4.0)), "format 3 + 4i");
+        AssertEq("1e12", Formatter.FormatReal(1e12), "format sci large");
+        AssertEq("2.5e-7", Formatter.FormatReal(2.5e-7), "format sci small");
+        AssertEq("""{"expr":"3 + 4i","real":3,"imag":4,"formatted":"3 + 4i"}""", Formatter.FormatJson("3 + 4i", new Complex(3.0, 4.0)), "json complex");
+        AssertEq("""a\"b\\c\nd\u0007""", Formatter.EscapeJson("a\"b\\c\nd\u0007"), "json escape");
+        var evalCmd = (CliCommand.Eval)Cli.Parse(["--deg", "--precision=4", "--json", "--", "-2 + 1"]);
+        AssertEq("-2 + 1", evalCmd.Expr, "cli expr");
+        AssertEq("Deg", evalCmd.Mode.ToString(), "cli deg");
+        AssertEq("4", evalCmd.Precision.ToString(), "cli precision");
+        AssertEq("True", evalCmd.Json.ToString(), "cli json");
+        AssertCliFails(["--precision", "16", "1"], "out of range", "cli precision range");
+        AssertCliFails(["--bogus", "1"], "unknown flag", "cli unknown flag");
+        AssertCliFails([], "missing expression", "cli missing expr");
         AssertFails("ln(0)", "zero input", "ln zero");
         AssertFails("0^-1", "non-positive or complex power", "zero neg pow");
+        AssertFails("tan(pi / 2)", "pole", "tan pole");
+        AssertFails("atan(i)", "singularity", "atan i");
+        AssertFails("atan2(i, 1)", "real input", "atan2 complex");
         AssertFails("(1 + i) % 2", "real input", "complex mod");
         AssertFails("floor(i)", "real input", "complex floor");
         AssertFails("min(i, 1)", "real input", "complex min");
         AssertFails("min(1)", "expects 2 argument", "min arity");
```

</details>

<details open>
<summary><b>calcus/csharp/CalcException.cs</b> <code>(added, +0.6kB: -0 +23)</code></summary>

```diff
@@ -1,0 +1,23 @@
+#nullable enable
+
+namespace Calcus;
+
+/// <summary>
+/// Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
+/// </summary>
+public sealed class CalcException : Exception
+{
+    public int? Col { get; init; }
+
+    public CalcException(string message, int? col = null) : base(message)
+    {
+        Col = col;
+    }
+
+    public string Format() => Col is int c ? $"error[col {c}]: {Message}" : $"error: {Message}";
+}
+
+/// <summary>
+/// Signals a command-line usage or flag validation error (exit code 2).
+/// </summary>
+public sealed class CliException(string message) : Exception(message);
```

</details>

<details open>
<summary><b>calcus/csharp/Cli.cs</b> <code>(added, +3.5kB: -0 +102)</code></summary>

```diff
@@ -1,0 +1,102 @@
+#nullable enable
+
+namespace Calcus;
+
+public abstract record CliCommand
+{
+    public sealed record Help : CliCommand;
+    public sealed record Version : CliCommand;
+    public sealed record Eval(string Expr, AngleMode Mode, int Precision, bool Json) : CliCommand;
+}
+
+public static class Cli
+{
+    public const string Version = "0.5.0";
+    public const int MinPrecision = 0;
+    public const int MaxPrecision = 15;
+
+    public static readonly string HelpText = $"""
+        calcus {Version} — command-line complex arithmetic calculator
+
+        USAGE:
+            calcus [OPTIONS] [--] <EXPR>...
+
+        OPTIONS:
+            --deg                Use degrees for trigonometric functions
+            --rad                Use radians for trigonometric functions (default)
+            --precision <N>      Fractional precision in {MinPrecision}..{MaxPrecision} (default {Formatter.DefaultPrecision})
+            --json               Emit RFC-8259 JSON result object
+            -h, --help           Show this help text and exit
+            -V, --version        Show version information and exit
+        """;
+
+    public static CliCommand Parse(string[] args)
+    {
+        AngleMode mode = AngleMode.Rad;
+        int precision = Formatter.DefaultPrecision;
+        bool json = false;
+        bool endOfFlags = false;
+        var exprParts = new List<string>();
+
+        for (int i = 0; i < args.Length; i++)
+        {
+            string arg = args[i];
+            if (endOfFlags)
+            {
+                exprParts.Add(arg);
+                continue;
+            }
+            switch (arg)
+            {
+                case "--": endOfFlags = true; break;
+                case "-h":
+                case "--help": return new CliCommand.Help();
+                case "-V":
+                case "--version": return new CliCommand.Version();
+                case "--deg": mode = AngleMode.Deg; break;
+                case "--rad": mode = AngleMode.Rad; break;
+                case "--json": json = true; break;
+                case "--precision":
+                    if (i + 1 >= args.Length)
+                    {
+                        throw new CliException("missing value for --precision");
+                    }
+                    precision = ParsePrecision(args[++i]);
+                    break;
+                default:
+                    if (arg.StartsWith("--precision=", StringComparison.Ordinal))
+                    {
+                        precision = ParsePrecision(arg["--precision=".Length..]);
+                    }
+                    else if (arg.StartsWith('-') && arg.Length > 1)
+                    {
+                        throw new CliException($"unknown flag '{arg}'");
+                    }
+                    else
+                    {
+                        exprParts.Add(arg);
+                    }
+                    break;
+            }
+        }
+
+        if (exprParts.Count == 0)
+        {
+            throw new CliException("missing expression; run 'calcus --help' for usage");
+        }
+        return new CliCommand.Eval(string.Join(" ", exprParts), mode, precision, json);
+    }
+
+    private static int ParsePrecision(string raw)
+    {
+        if (!int.TryParse(raw, out int value))
+        {
+            throw new CliException($"invalid precision '{raw}' (expected integer in {MinPrecision}..{MaxPrecision})");
+        }
+        if (value is < MinPrecision or > MaxPrecision)
+        {
+            throw new CliException($"precision {value} out of range ({MinPrecision}..{MaxPrecision})");
+        }
+        return value;
+    }
+}
```

</details>

<details open>
<summary><b>calcus/csharp/Complex.cs</b> <code>(added, +6kB: -0 +186)</code></summary>

```diff
@@ -1,0 +1,186 @@
+#nullable enable
+
+namespace Calcus;
+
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
+    private const double DegToRad = Math.PI / 180.0;
+    private const double RadToDeg = 180.0 / Math.PI;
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
+
+    public static Complex SinPrincipal(this Complex z) =>
+        new(Math.Sin(z.Re) * Math.Cosh(z.Im), Math.Cos(z.Re) * Math.Sinh(z.Im));
+
+    public static Complex CosPrincipal(this Complex z) =>
+        new(Math.Cos(z.Re) * Math.Cosh(z.Im), -Math.Sin(z.Re) * Math.Sinh(z.Im));
+
+    public static Complex TanPrincipal(this Complex z, int col)
+    {
+        Complex denom = z.CosPrincipal();
+        if (Math.Abs(denom.Re) < Complex.ZeroSnap && Math.Abs(denom.Im) < Complex.ZeroSnap)
+        {
+            throw new CalcException("tan domain error: pole", col);
+        }
+        return z.SinPrincipal() / denom;
+    }
+
+    public static Complex SinhPrincipal(this Complex z) =>
+        new(Math.Sinh(z.Re) * Math.Cos(z.Im), Math.Cosh(z.Re) * Math.Sin(z.Im));
+
+    public static Complex CoshPrincipal(this Complex z) =>
+        new(Math.Cosh(z.Re) * Math.Cos(z.Im), Math.Sinh(z.Re) * Math.Sin(z.Im));
+
+    public static Complex TanhPrincipal(this Complex z, int col)
+    {
+        Complex denom = z.CoshPrincipal();
+        if (Math.Abs(denom.Re) < Complex.ZeroSnap && Math.Abs(denom.Im) < Complex.ZeroSnap)
+        {
+            throw new CalcException("tanh domain error: pole", col);
+        }
+        return z.SinhPrincipal() / denom;
+    }
+
+    public static Complex AsinPrincipal(this Complex z, int col)
+    {
+        Complex inside = (Complex.One - z * z).SqrtPrincipal();
+        return -Complex.I * (Complex.I * z + inside).LnPrincipal(col);
+    }
+
+    public static Complex AcosPrincipal(this Complex z, int col) =>
+        Complex.Real(Math.PI / 2.0) - z.AsinPrincipal(col);
+
+    public static Complex AtanPrincipal(this Complex z, int col)
+    {
+        Complex denom = Complex.I - z;
+        if (denom.IsZero || (Complex.I + z).IsZero)
+        {
+            throw new CalcException("atan domain error: singularity at +-i", col);
+        }
+        return (Complex.I / Complex.Real(2.0)) * ((Complex.I + z) / denom).LnPrincipal(col);
+    }
+
+    public static Complex ToRadiansIf(this Complex z, AngleMode mode) =>
+        mode == AngleMode.Deg ? z * Complex.Real(DegToRad) : z;
+
+    public static Complex FromRadiansIf(this Complex z, AngleMode mode) =>
+        mode == AngleMode.Deg ? z * Complex.Real(RadToDeg) : z;
+
+    public static double FromRadiansIf(this double x, AngleMode mode) =>
+        mode == AngleMode.Deg ? x * RadToDeg : x;
+}
```

</details>

<details open>
<summary><b>calcus/csharp/Evaluator.cs</b> <code>(added, +6kB: -0 +122)</code></summary>

```diff
@@ -1,0 +1,122 @@
+#nullable enable
+
+namespace Calcus;
+
+public enum AngleMode
+{
+    Rad,
+    Deg,
+}
+
+public static class Evaluator
+{
+    /// <summary>
+    /// Evaluates a Stage 5 complex expression string.
+    /// </summary>
+    /// <param name="expr">Expression source text.</param>
+    /// <param name="mode">Angle mode for trigonometric functions.</param>
+    /// <returns>Finite complex result.</returns>
+    public static Complex Evaluate(string expr, AngleMode mode = AngleMode.Rad)
+    {
+        Expr ast = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
+        return EvalExpr(ast, mode).RequireFinite(1);
+    }
+
+    private static Complex EvalExpr(Expr expr, AngleMode mode) => expr switch
+    {
+        Expr.LiteralExpr l => l.Value,
+        Expr.ConstExpr c => c.Name switch
+        {
+            "pi" => Math.PI.ToComplex(),
+            "e" => Math.E.ToComplex(),
+            "tau" => (2.0 * Math.PI).ToComplex(),
+            "i" => Complex.I,
+            _ => throw new CalcException($"unknown identifier '{c.Name}'", c.Col),
+        },
+        Expr.UnaryExpr u => (u.Op == TokenKind.Minus ? -EvalExpr(u.Operand, mode) : +EvalExpr(u.Operand, mode)).RequireFinite(u.Col),
+        Expr.BinaryExpr b => EvalBinary(b, mode),
+        Expr.CallExpr call => EvalCall(call, mode),
+        _ => throw new CalcException("unsupported expression", expr.Col),
+    };
+
+    private static Complex EvalBinary(Expr.BinaryExpr b, AngleMode mode)
+    {
+        Complex l = EvalExpr(b.Left, mode);
+        Complex r = EvalExpr(b.Right, mode);
+        Complex res = b.Op switch
+        {
+            TokenKind.Plus => l + r,
+            TokenKind.Minus => l - r,
+            TokenKind.Star => l * r,
+            TokenKind.Slash => r.IsZero ? throw new CalcException("division by zero", b.Col) : l / r,
+            TokenKind.Percent => EvalMod(l, r, b.Col),
+            TokenKind.Caret => l.PowPrincipal(r, b.Col),
+            _ => throw new CalcException("unknown operator", b.Col),
+        };
+        return res.RequireFinite(b.Col);
+    }
+
+    private static Complex EvalMod(Complex l, Complex r, int col)
+    {
+        double lv = l.RequireReal("%", col);
+        double rv = r.RequireReal("%", col);
+        if (rv == 0.0)
+        {
+            throw new CalcException("modulo by zero", col);
+        }
+        return Complex.Real(lv % rv);
+    }
+
+    private static Complex EvalCall(Expr.CallExpr call, AngleMode mode)
+    {
+        var args = call.Args.Select(a => EvalExpr(a, mode)).ToList();
+        Complex result = call.Name switch
+        {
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
+            "sin" when RequireArity(call, 1) => args[0].ToRadiansIf(mode).SinPrincipal(),
+            "cos" when RequireArity(call, 1) => args[0].ToRadiansIf(mode).CosPrincipal(),
+            "tan" when RequireArity(call, 1) => args[0].ToRadiansIf(mode).TanPrincipal(call.Col),
+            "asin" when RequireArity(call, 1) => args[0].AsinPrincipal(call.Col).FromRadiansIf(mode),
+            "acos" when RequireArity(call, 1) => args[0].AcosPrincipal(call.Col).FromRadiansIf(mode),
+            "atan" when RequireArity(call, 1) => args[0].AtanPrincipal(call.Col).FromRadiansIf(mode),
+            "atan2" when RequireArity(call, 2) => EvalAtan2(args[0], args[1], call.Col, mode),
+            "sinh" when RequireArity(call, 1) => args[0].SinhPrincipal(),
+            "cosh" when RequireArity(call, 1) => args[0].CoshPrincipal(),
+            "tanh" when RequireArity(call, 1) => args[0].TanhPrincipal(call.Col),
+            _ => throw new CalcException($"unknown function '{call.Name}'", call.Col),
+        };
+        return result.RequireFinite(call.Col);
+    }
+
+    private static Complex EvalAtan2(Complex yVal, Complex xVal, int col, AngleMode mode)
+    {
+        double y = yVal.RequireReal("atan2", col);
+        double x = xVal.RequireReal("atan2", col);
+        return Complex.Real(Math.Atan2(y == 0.0 ? 0.0 : y, x == 0.0 ? 0.0 : x).FromRadiansIf(mode));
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
+}
```

</details>

<details open>
<summary><b>calcus/csharp/Expr.cs</b> <code>(added, +0.5kB: -0 +15)</code></summary>

```diff
@@ -1,0 +1,15 @@
+#nullable enable
+
+namespace Calcus;
+
+/// <summary>
+/// Stage 5 expression AST node hierarchy.
+/// </summary>
+public abstract record Expr(int Col)
+{
+    public sealed record LiteralExpr(Complex Value, int Col) : Expr(Col);
+    public sealed record ConstExpr(string Name, int Col) : Expr(Col);
+    public sealed record UnaryExpr(TokenKind Op, Expr Operand, int Col) : Expr(Col);
+    public sealed record BinaryExpr(TokenKind Op, Expr Left, Expr Right, int Col) : Expr(Col);
+    public sealed record CallExpr(string Name, List<Expr> Args, int Col) : Expr(Col);
+}
```

</details>

<details open>
<summary><b>calcus/csharp/Formatter.cs</b> <code>(added, +3.8kB: -0 +117)</code></summary>

```diff
@@ -1,0 +1,117 @@
+#nullable enable
+
+using System.Globalization;
+using System.Text;
+
+namespace Calcus;
+
+public static class Formatter
+{
+    private const double FixedMin = 1e-6;
+    private const double FixedMax = 1e12;
+    public const int DefaultPrecision = 9;
+
+    public static double SnapZero(double x) => Math.Abs(x) < Complex.ZeroSnap ? 0.0 : x;
+
+    public static string FormatReal(double raw, int precision = DefaultPrecision)
+    {
+        if (!double.IsFinite(raw))
+        {
+            throw new CalcException("non-finite result");
+        }
+        double x = SnapZero(raw);
+        if (x == 0.0)
+        {
+            return "0";
+        }
+        double mag = Math.Abs(x);
+        if (mag >= FixedMin && mag < FixedMax)
+        {
+            decimal dec = Math.Round((decimal)x, precision, MidpointRounding.AwayFromZero);
+            string s = dec.ToString($"F{precision}", CultureInfo.InvariantCulture);
+            if (s.Contains('.'))
+            {
+                s = s.TrimEnd('0').TrimEnd('.');
+            }
+            return s == "-0" ? "0" : s;
+        }
+        string formatted = x.ToString($"e{precision}", CultureInfo.InvariantCulture);
+        int eIdx = formatted.IndexOf('e');
+        string mantissa = formatted[..eIdx];
+        if (mantissa.Contains('.'))
+        {
+            mantissa = mantissa.TrimEnd('0').TrimEnd('.');
+        }
+        string expRaw = formatted[(eIdx + 1)..];
+        string expSign = expRaw.StartsWith('-') ? "-" : "";
+        string expDigits = expRaw.TrimStart('+', '-').TrimStart('0');
+        if (expDigits.Length == 0)
+        {
+            expDigits = "0";
+        }
+        string result = $"{mantissa}e{expSign}{expDigits}";
+        return result == "-0e0" ? "0" : result;
+    }
+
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
+    /// <summary>
+    /// Escapes a string according to RFC 8259 Section 7.
+    /// </summary>
+    public static string EscapeJson(string value)
+    {
+        var sb = new StringBuilder(value.Length + 2);
+        foreach (char ch in value)
+        {
+            switch (ch)
+            {
+                case '"': sb.Append("\\\""); break;
+                case '\\': sb.Append("\\\\"); break;
+                case '\b': sb.Append("\\b"); break;
+                case '\f': sb.Append("\\f"); break;
+                case '\n': sb.Append("\\n"); break;
+                case '\r': sb.Append("\\r"); break;
+                case '\t': sb.Append("\\t"); break;
+                default:
+                    if (ch < 0x20)
+                    {
+                        sb.Append($"\\u{(int)ch:x4}");
+                    }
+                    else
+                    {
+                        sb.Append(ch);
+                    }
+                    break;
+            }
+        }
+        return sb.ToString();
+    }
+
+    public static string FormatJson(string expr, Complex value, int precision = DefaultPrecision)
+    {
+        string realJson = FormatReal(SnapZero(value.Re), precision);
+        string imagJson = FormatReal(SnapZero(value.Im), precision);
+        string formatted = FormatComplex(value, precision);
+        return $$"""{"expr":"{{EscapeJson(expr)}}","real":{{realJson}},"imag":{{imagJson}},"formatted":"{{EscapeJson(formatted)}}"}""";
+    }
+}
```

</details>

<details open>
<summary><b>calcus/csharp/Lexer.cs</b> <code>(added, +4.8kB: -0 +145)</code></summary>

```diff
@@ -1,0 +1,145 @@
+#nullable enable
+
+using System.Globalization;
+using System.Runtime.CompilerServices;
+using System.Text;
+
+namespace Calcus;
+
+internal sealed class Lexer
+{
+    private readonly byte[] _bytes;
+    private int _pos;
+
+    public Lexer(string input) => _bytes = Encoding.UTF8.GetBytes(input);
+
+    public List<Token> Tokenize()
+    {
+        var tokens = new List<Token>();
+        while (_pos < _bytes.Length)
+        {
+            byte b = _bytes[_pos];
+            switch (b)
+            {
+                case (byte)' ':
+                case (byte)'\t':
+                case (byte)'\n':
+                case (byte)'\r':
+                    _pos++;
+                    break;
+                case (byte)'+': Emit(tokens, TokenKind.Plus); break;
+                case (byte)'-': Emit(tokens, TokenKind.Minus); break;
+                case (byte)'*': Emit(tokens, TokenKind.Star); break;
+                case (byte)'/': Emit(tokens, TokenKind.Slash); break;
+                case (byte)'%': Emit(tokens, TokenKind.Percent); break;
+                case (byte)'^': Emit(tokens, TokenKind.Caret); break;
+                case (byte)',': Emit(tokens, TokenKind.Comma); break;
+                case (byte)'(': Emit(tokens, TokenKind.LParen); break;
+                case (byte)')': Emit(tokens, TokenKind.RParen); break;
+                default:
+                    if (IsAsciiDigit(b) || b == (byte)'.')
+                    {
+                        tokens.Add(ReadNumber());
+                    }
+                    else if (IsIdentStart(b))
+                    {
+                        tokens.Add(ReadIdent());
+                    }
+                    else
+                    {
+                        throw new CalcException($"unexpected character '{DescribeByte(b)}'", _pos + 1);
+                    }
+                    break;
+            }
+        }
+        tokens.Add(new Token(TokenKind.Eof, 0.0, "", _bytes.Length + 1));
+        return tokens;
+    }
+
+    private void Emit(List<Token> tokens, TokenKind kind)
+    {
+        tokens.Add(new Token(kind, 0.0, "", _pos + 1));
+        _pos++;
+    }
+
+    private Token ReadNumber()
+    {
+        int start = _pos;
+        bool sawDigit = false;
+        while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
+        {
+            sawDigit = true;
+            _pos++;
+        }
+        if (_pos < _bytes.Length && _bytes[_pos] == (byte)'.')
+        {
+            _pos++;
+            while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
+            {
+                sawDigit = true;
+                _pos++;
+            }
+        }
+        if (!sawDigit)
+        {
+            throw new CalcException("invalid number literal", start + 1);
+        }
+        if (_pos < _bytes.Length && (_bytes[_pos] == (byte)'e' || _bytes[_pos] == (byte)'E'))
+        {
+            int expStart = _pos++;
+            if (_pos < _bytes.Length && (_bytes[_pos] == (byte)'+' || _bytes[_pos] == (byte)'-'))
+            {
+                _pos++;
+            }
+            int digitsStart = _pos;
+            while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
+            {
+                _pos++;
+            }
+            if (_pos == digitsStart)
+            {
+                throw new CalcException("invalid exponent in number literal", expStart + 1);
+            }
+        }
+        string raw = Encoding.UTF8.GetString(_bytes, start, _pos - start);
+        if (!double.TryParse(raw, NumberStyles.Float, CultureInfo.InvariantCulture, out double value))
+        {
+            throw new CalcException("invalid number literal", start + 1);
+        }
+        if (!double.IsFinite(value))
+        {
+            throw new CalcException("number literal out of range", start + 1);
+        }
+        if (_pos < _bytes.Length && _bytes[_pos] == (byte)'i' &&
+            (_pos + 1 >= _bytes.Length || !IsIdentPart(_bytes[_pos + 1])))
+        {
+            _pos++;
+            return new Token(TokenKind.Imag, value, "", start + 1);
+        }
+        return new Token(TokenKind.Number, value, "", start + 1);
+    }
+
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
+    private static bool IsAsciiDigit(byte b) => b is >= (byte)'0' and <= (byte)'9';
+
+    [MethodImpl(MethodImplOptions.AggressiveInlining)]
+    private static bool IsIdentStart(byte b) =>
+        b is (>= (byte)'A' and <= (byte)'Z') or (>= (byte)'a' and <= (byte)'z') or (byte)'_';
+
+    private static bool IsIdentPart(byte b) => IsIdentStart(b) || IsAsciiDigit(b);
+
+    private static string DescribeByte(byte b) => b is >= 0x20 and <= 0x7E
+        ? ((char)b).ToString()
+        : $"0x{b:x2}";
+}
```

</details>

<details open>
<summary><b>calcus/csharp/Parser.cs</b> <code>(added, +3.5kB: -0 +125)</code></summary>

```diff
@@ -1,0 +1,125 @@
+#nullable enable
+
+namespace Calcus;
+
+internal sealed class Parser
+{
+    private readonly List<Token> _tokens;
+    private int _idx;
+
+    public Parser(List<Token> tokens) => _tokens = tokens;
+
+    public Expr ParseExpression()
+    {
+        Expr expr = ParseExpr();
+        Token tok = Peek();
+        if (tok.Kind != TokenKind.Eof)
+        {
+            throw new CalcException("unexpected trailing token", tok.Col);
+        }
+        return expr;
+    }
+
+    private Expr ParseExpr()
+    {
+        Expr node = ParseTerm();
+        while (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
+        {
+            Token op = Advance();
+            node = new Expr.BinaryExpr(op.Kind, node, ParseTerm(), op.Col);
+        }
+        return node;
+    }
+
+    private Expr ParseTerm()
+    {
+        Expr node = ParseUnary();
+        while (Peek().Kind is TokenKind.Star or TokenKind.Slash or TokenKind.Percent)
+        {
+            Token op = Advance();
+            node = new Expr.BinaryExpr(op.Kind, node, ParseUnary(), op.Col);
+        }
+        return node;
+    }
+
+    private Expr ParseUnary() => Peek().Kind switch
+    {
+        TokenKind.Plus or TokenKind.Minus => ParseUnaryOp(),
+        _ => ParsePower(),
+    };
+
+    private Expr ParseUnaryOp()
+    {
+        Token op = Advance();
+        return new Expr.UnaryExpr(op.Kind, ParseUnary(), op.Col);
+    }
+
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
+    {
+        Token tok = Peek();
+        switch (tok.Kind)
+        {
+            case TokenKind.Number:
+                Advance();
+                return new Expr.LiteralExpr(Complex.Real(tok.Value), tok.Col);
+            case TokenKind.Imag:
+                Advance();
+                return new Expr.LiteralExpr(Complex.Imag(tok.Value), tok.Col);
+            case TokenKind.Ident:
+                Token ident = Advance();
+                return Peek().Kind == TokenKind.LParen
+                    ? ParseCall(ident)
+                    : new Expr.ConstExpr(ident.Text, ident.Col);
+            case TokenKind.LParen:
+                Token open = Advance();
+                Expr inner = ParseExpr();
+                Token close = Peek();
+                if (close.Kind != TokenKind.RParen)
+                {
+                    throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
+                }
+                Advance();
+                return inner;
+            case TokenKind.RParen:
+                throw new CalcException("unexpected ')'", tok.Col);
+            default:
+                throw new CalcException("expected expression", tok.Col);
+        }
+    }
+
+    private Expr ParseCall(Token ident)
+    {
+        Token open = Advance();
+        var args = new List<Expr>();
+        if (Peek().Kind != TokenKind.RParen)
+        {
+            args.Add(ParseExpr());
+            while (Peek().Kind == TokenKind.Comma)
+            {
+                Advance();
+                args.Add(ParseExpr());
+            }
+        }
+        Token close = Peek();
+        if (close.Kind != TokenKind.RParen)
+        {
+            throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
+        }
+        Advance();
+        return new Expr.CallExpr(ident.Text, args, ident.Col);
+    }
+
+    private Token Peek() => _tokens[_idx];
+    private Token Advance() => _tokens[_idx++];
+}
```

</details>

<details open>
<summary><b>calcus/csharp/Token.cs</b> <code>(added, +296B: -0 +22)</code></summary>

```diff
@@ -1,0 +1,22 @@
+#nullable enable
+
+namespace Calcus;
+
+public enum TokenKind
+{
+    Number,
+    Imag,
+    Ident,
+    Plus,
+    Minus,
+    Star,
+    Slash,
+    Percent,
+    Caret,
+    Comma,
+    LParen,
+    RParen,
+    Eof,
+}
+
+public readonly record struct Token(TokenKind Kind, double Value, string Text, int Col);
```

</details>
