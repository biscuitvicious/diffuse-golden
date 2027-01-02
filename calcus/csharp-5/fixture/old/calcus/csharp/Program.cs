#nullable enable

using System.Globalization;
using System.Runtime.CompilerServices;
using System.Text;

namespace Calcus;

/// <summary>
/// Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
/// </summary>
public sealed class CalcException : Exception
{
    public int? Col { get; init; }

    public CalcException(string message, int? col = null) : base(message)
    {
        Col = col;
    }

    public string Format() => Col is int c ? $"error[col {c}]: {Message}" : $"error: {Message}";
}

/// <summary>
/// Immutable complex value type with operator overloads and Smith division for numerical stability.
/// </summary>
public readonly record struct Complex(double Re, double Im = 0.0)
{
    public const double ZeroSnap = 1e-12;

    public static readonly Complex Zero = new(0.0, 0.0);
    public static readonly Complex One = new(1.0, 0.0);
    public static readonly Complex I = new(0.0, 1.0);

    public bool IsFinite => double.IsFinite(Re) && double.IsFinite(Im);
    public bool IsReal => Math.Abs(Im) < ZeroSnap;
    public bool IsZero => Re == 0.0 && Im == 0.0;

    public static Complex Real(double value) => new(value, 0.0);
    public static Complex Imag(double value) => new(0.0, value);

    public static Complex operator +(Complex a) => a;
    public static Complex operator -(Complex a) => new(-a.Re, -a.Im);
    public static Complex operator +(Complex a, Complex b) => new(a.Re + b.Re, a.Im + b.Im);
    public static Complex operator -(Complex a, Complex b) => new(a.Re - b.Re, a.Im - b.Im);
    public static Complex operator *(Complex a, Complex b) => new(
        a.Re * b.Re - a.Im * b.Im,
        a.Re * b.Im + a.Im * b.Re
    );

    public static Complex operator /(Complex a, Complex b)
    {
        double c = b.Re;
        double d = b.Im;
        if (Math.Abs(c) >= Math.Abs(d))
        {
            double r = d / c;
            double denom = c + d * r;
            return new((a.Re + a.Im * r) / denom, (a.Im - a.Re * r) / denom);
        }
        else
        {
            double r = c / d;
            double denom = d + c * r;
            return new((a.Re * r + a.Im) / denom, (a.Im * r - a.Re) / denom);
        }
    }

    public Complex Conj() => new(Re, -Im);
    public double Abs() => Math.Sqrt(Re * Re + Im * Im);
    public double Arg() => Math.Atan2(Im == 0.0 ? 0.0 : Im, Re == 0.0 ? 0.0 : Re);

    public double RequireReal(string name, int col)
    {
        if (Math.Abs(Im) >= ZeroSnap)
        {
            throw new CalcException($"{name} requires real input", col);
        }
        return Re;
    }

    public Complex RequireFinite(int col) =>
        IsFinite ? this : throw new CalcException("non-finite result", col);
}

internal static class ComplexExtensions
{
    private static readonly double Ln10 = Math.Log(10.0);

    public static Complex ToComplex(this double value) => Complex.Real(value);

    public static Complex SqrtPrincipal(this Complex z)
    {
        if (z.Im == 0.0 && z.Re >= 0.0)
        {
            return Complex.Real(Math.Sqrt(z.Re));
        }
        double mag = z.Abs();
        double u = Math.Sqrt(Math.Max(0.0, (mag + z.Re) / 2.0));
        double vMag = Math.Sqrt(Math.Max(0.0, (mag - z.Re) / 2.0));
        double v = z.Im < 0.0 ? -vMag : vMag;
        return new(u, v);
    }

    public static Complex ExpPrincipal(this Complex z)
    {
        double mag = Math.Exp(z.Re);
        return new(mag * Math.Cos(z.Im), mag * Math.Sin(z.Im));
    }

    public static Complex LnPrincipal(this Complex z, int col)
    {
        if (z.IsZero)
        {
            throw new CalcException("ln domain error: zero input", col);
        }
        return new(Math.Log(z.Abs()), z.Arg());
    }

    public static Complex Log10Principal(this Complex z, int col)
    {
        if (z.IsZero)
        {
            throw new CalcException("log10 domain error: zero input", col);
        }
        return z.LnPrincipal(col) / Complex.Real(Ln10);
    }

    public static Complex PowPrincipal(this Complex b, Complex e, int col)
    {
        if (b.IsZero)
        {
            if (e.IsZero) return Complex.One;
            if (e.IsReal && e.Re > 0.0) return Complex.Zero;
            throw new CalcException("zero raised to a non-positive or complex power", col);
        }
        if (b.IsReal && e.IsReal && (b.Re > 0.0 || e.Re == Math.Floor(e.Re)))
        {
            return Math.Pow(b.Re, e.Re).ToComplex();
        }
        return (e * b.LnPrincipal(col)).ExpPrincipal();
    }
}

public enum TokenKind
{
    Number,
    Imag,
    Ident,
    Plus,
    Minus,
    Star,
    Slash,
    Percent,
    Caret,
    Comma,
    LParen,
    RParen,
    Eof,
}

public readonly record struct Token(TokenKind Kind, double Value, string Text, int Col);

/// <summary>
/// Stage 4 expression AST node hierarchy.
/// </summary>
public abstract record Expr(int Col)
{
    public sealed record LiteralExpr(Complex Value, int Col) : Expr(Col);
    public sealed record ConstExpr(string Name, int Col) : Expr(Col);
    public sealed record UnaryExpr(TokenKind Op, Expr Operand, int Col) : Expr(Col);
    public sealed record BinaryExpr(TokenKind Op, Expr Left, Expr Right, int Col) : Expr(Col);
    public sealed record CallExpr(string Name, List<Expr> Args, int Col) : Expr(Col);
}

internal sealed class Lexer
{
    private readonly byte[] _bytes;
    private int _pos;

    public Lexer(string input) => _bytes = Encoding.UTF8.GetBytes(input);

    public List<Token> Tokenize()
    {
        var tokens = new List<Token>();
        while (_pos < _bytes.Length)
        {
            byte b = _bytes[_pos];
            switch (b)
            {
                case (byte)' ':
                case (byte)'\t':
                case (byte)'\n':
                case (byte)'\r':
                    _pos++;
                    break;
                case (byte)'+': Emit(tokens, TokenKind.Plus); break;
                case (byte)'-': Emit(tokens, TokenKind.Minus); break;
                case (byte)'*': Emit(tokens, TokenKind.Star); break;
                case (byte)'/': Emit(tokens, TokenKind.Slash); break;
                case (byte)'%': Emit(tokens, TokenKind.Percent); break;
                case (byte)'^': Emit(tokens, TokenKind.Caret); break;
                case (byte)',': Emit(tokens, TokenKind.Comma); break;
                case (byte)'(': Emit(tokens, TokenKind.LParen); break;
                case (byte)')': Emit(tokens, TokenKind.RParen); break;
                default:
                    if (IsAsciiDigit(b) || b == (byte)'.')
                    {
                        tokens.Add(ReadNumber());
                    }
                    else if (IsIdentStart(b))
                    {
                        tokens.Add(ReadIdent());
                    }
                    else
                    {
                        throw new CalcException($"unexpected character '{DescribeByte(b)}'", _pos + 1);
                    }
                    break;
            }
        }
        tokens.Add(new Token(TokenKind.Eof, 0.0, "", _bytes.Length + 1));
        return tokens;
    }

    private void Emit(List<Token> tokens, TokenKind kind)
    {
        tokens.Add(new Token(kind, 0.0, "", _pos + 1));
        _pos++;
    }

    private Token ReadNumber()
    {
        int start = _pos;
        bool sawDigit = false;
        while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
        {
            sawDigit = true;
            _pos++;
        }
        if (_pos < _bytes.Length && _bytes[_pos] == (byte)'.')
        {
            _pos++;
            while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
            {
                sawDigit = true;
                _pos++;
            }
        }
        if (!sawDigit)
        {
            throw new CalcException("invalid number literal", start + 1);
        }
        if (_pos < _bytes.Length && (_bytes[_pos] == (byte)'e' || _bytes[_pos] == (byte)'E'))
        {
            int expStart = _pos++;
            if (_pos < _bytes.Length && (_bytes[_pos] == (byte)'+' || _bytes[_pos] == (byte)'-'))
            {
                _pos++;
            }
            int digitsStart = _pos;
            while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
            {
                _pos++;
            }
            if (_pos == digitsStart)
            {
                throw new CalcException("invalid exponent in number literal", expStart + 1);
            }
        }
        string raw = Encoding.UTF8.GetString(_bytes, start, _pos - start);
        if (!double.TryParse(raw, NumberStyles.Float, CultureInfo.InvariantCulture, out double value))
        {
            throw new CalcException("invalid number literal", start + 1);
        }
        if (!double.IsFinite(value))
        {
            throw new CalcException("number literal out of range", start + 1);
        }
        if (_pos < _bytes.Length && _bytes[_pos] == (byte)'i' &&
            (_pos + 1 >= _bytes.Length || !IsIdentPart(_bytes[_pos + 1])))
        {
            _pos++;
            return new Token(TokenKind.Imag, value, "", start + 1);
        }
        return new Token(TokenKind.Number, value, "", start + 1);
    }

    private Token ReadIdent()
    {
        int start = _pos;
        while (_pos < _bytes.Length && IsIdentPart(_bytes[_pos]))
        {
            _pos++;
        }
        string name = Encoding.UTF8.GetString(_bytes, start, _pos - start);
        return new Token(TokenKind.Ident, 0.0, name, start + 1);
    }

    [MethodImpl(MethodImplOptions.AggressiveInlining)]
    private static bool IsAsciiDigit(byte b) => b is >= (byte)'0' and <= (byte)'9';

    [MethodImpl(MethodImplOptions.AggressiveInlining)]
    private static bool IsIdentStart(byte b) =>
        b is (>= (byte)'A' and <= (byte)'Z') or (>= (byte)'a' and <= (byte)'z') or (byte)'_';

    private static bool IsIdentPart(byte b) => IsIdentStart(b) || IsAsciiDigit(b);

    private static string DescribeByte(byte b) => b is >= 0x20 and <= 0x7E
        ? ((char)b).ToString()
        : $"0x{b:x2}";
}

internal sealed class Parser
{
    private readonly List<Token> _tokens;
    private int _idx;

    public Parser(List<Token> tokens) => _tokens = tokens;

    public Expr ParseExpression()
    {
        Expr expr = ParseExpr();
        Token tok = Peek();
        if (tok.Kind != TokenKind.Eof)
        {
            throw new CalcException("unexpected trailing token", tok.Col);
        }
        return expr;
    }

    private Expr ParseExpr()
    {
        Expr node = ParseTerm();
        while (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
        {
            Token op = Advance();
            node = new Expr.BinaryExpr(op.Kind, node, ParseTerm(), op.Col);
        }
        return node;
    }

    private Expr ParseTerm()
    {
        Expr node = ParseUnary();
        while (Peek().Kind is TokenKind.Star or TokenKind.Slash or TokenKind.Percent)
        {
            Token op = Advance();
            node = new Expr.BinaryExpr(op.Kind, node, ParseUnary(), op.Col);
        }
        return node;
    }

    private Expr ParseUnary() => Peek().Kind switch
    {
        TokenKind.Plus or TokenKind.Minus => ParseUnaryOp(),
        _ => ParsePower(),
    };

    private Expr ParseUnaryOp()
    {
        Token op = Advance();
        return new Expr.UnaryExpr(op.Kind, ParseUnary(), op.Col);
    }

    private Expr ParsePower()
    {
        Expr baseExpr = ParsePrimary();
        if (Peek().Kind == TokenKind.Caret)
        {
            Token op = Advance();
            return new Expr.BinaryExpr(TokenKind.Caret, baseExpr, ParseUnary(), op.Col);
        }
        return baseExpr;
    }

    private Expr ParsePrimary()
    {
        Token tok = Peek();
        switch (tok.Kind)
        {
            case TokenKind.Number:
                Advance();
                return new Expr.LiteralExpr(Complex.Real(tok.Value), tok.Col);
            case TokenKind.Imag:
                Advance();
                return new Expr.LiteralExpr(Complex.Imag(tok.Value), tok.Col);
            case TokenKind.Ident:
                Token ident = Advance();
                return Peek().Kind == TokenKind.LParen
                    ? ParseCall(ident)
                    : new Expr.ConstExpr(ident.Text, ident.Col);
            case TokenKind.LParen:
                Token open = Advance();
                Expr inner = ParseExpr();
                Token close = Peek();
                if (close.Kind != TokenKind.RParen)
                {
                    throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
                }
                Advance();
                return inner;
            case TokenKind.RParen:
                throw new CalcException("unexpected ')'", tok.Col);
            default:
                throw new CalcException("expected expression", tok.Col);
        }
    }

    private Expr ParseCall(Token ident)
    {
        Token open = Advance();
        var args = new List<Expr>();
        if (Peek().Kind != TokenKind.RParen)
        {
            args.Add(ParseExpr());
            while (Peek().Kind == TokenKind.Comma)
            {
                Advance();
                args.Add(ParseExpr());
            }
        }
        Token close = Peek();
        if (close.Kind != TokenKind.RParen)
        {
            throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
        }
        Advance();
        return new Expr.CallExpr(ident.Text, args, ident.Col);
    }

    private Token Peek() => _tokens[_idx];
    private Token Advance() => _tokens[_idx++];
}

public static class Program
{
    private const double FixedMin = 1e-6;
    private const double FixedMax = 1e12;
    private const int DefaultPrecision = 9;

    /// <summary>
    /// Evaluates a Stage 4 complex expression string.
    /// </summary>
    /// <param name="expr">Expression source text.</param>
    /// <returns>Finite complex result.</returns>
    public static Complex Evaluate(string expr)
    {
        Expr ast = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
        return EvalExpr(ast).RequireFinite(1);
    }

    private static Complex EvalExpr(Expr expr) => expr switch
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
        Expr.UnaryExpr u => (u.Op == TokenKind.Minus ? -EvalExpr(u.Operand) : +EvalExpr(u.Operand)).RequireFinite(u.Col),
        Expr.BinaryExpr b => EvalBinary(b),
        Expr.CallExpr call => EvalCall(call),
        _ => throw new CalcException("unsupported expression", expr.Col),
    };

    private static Complex EvalBinary(Expr.BinaryExpr b)
    {
        Complex l = EvalExpr(b.Left);
        Complex r = EvalExpr(b.Right);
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

    private static Complex EvalCall(Expr.CallExpr call)
    {
        var args = call.Args.Select(EvalExpr).ToList();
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
            _ => throw new CalcException($"unknown function '{call.Name}'", call.Col),
        };
        return result.RequireFinite(call.Col);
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

    public static double SnapZero(double x) => Math.Abs(x) < Complex.ZeroSnap ? 0.0 : x;

    public static string FormatReal(double raw, int precision = DefaultPrecision)
    {
        if (!double.IsFinite(raw))
        {
            throw new CalcException("non-finite result");
        }
        double x = SnapZero(raw);
        if (x == 0.0)
        {
            return "0";
        }
        double mag = Math.Abs(x);
        if (mag >= FixedMin && mag < FixedMax)
        {
            decimal dec = Math.Round((decimal)x, precision, MidpointRounding.AwayFromZero);
            string s = dec.ToString($"F{precision}", CultureInfo.InvariantCulture);
            if (s.Contains('.'))
            {
                s = s.TrimEnd('0').TrimEnd('.');
            }
            return s == "-0" ? "0" : s;
        }
        string formatted = x.ToString($"e{precision}", CultureInfo.InvariantCulture);
        int eIdx = formatted.IndexOf('e');
        string mantissa = formatted[..eIdx];
        if (mantissa.Contains('.'))
        {
            mantissa = mantissa.TrimEnd('0').TrimEnd('.');
        }
        string expRaw = formatted[(eIdx + 1)..];
        string expSign = expRaw.StartsWith('-') ? "-" : "";
        string expDigits = expRaw.TrimStart('+', '-').TrimStart('0');
        if (expDigits.Length == 0)
        {
            expDigits = "0";
        }
        string result = $"{mantissa}e{expSign}{expDigits}";
        return result == "-0e0" ? "0" : result;
    }

    public static string FormatComplex(Complex raw, int precision = DefaultPrecision)
    {
        if (!raw.IsFinite)
        {
            throw new CalcException("non-finite result");
        }
        double re = SnapZero(raw.Re);
        double im = SnapZero(raw.Im);
        if (im == 0.0)
        {
            return FormatReal(re, precision);
        }
        string imagMag = FormatReal(Math.Abs(im), precision);
        string imagPart = imagMag == "1" ? "i" : $"{imagMag}i";
        if (re == 0.0)
        {
            return im < 0.0 ? $"-{imagPart}" : imagPart;
        }
        string realPart = FormatReal(re, precision);
        return im < 0.0 ? $"{realPart} - {imagPart}" : $"{realPart} + {imagPart}";
    }

    public static int Main(string[] args)
    {
        var exprArgs = args.Length > 0 && args[0] == "--" ? args[1..] : args;
        if (exprArgs.Length == 0)
        {
            Console.Error.WriteLine("usage: calcus [--] <EXPR>...");
            return 2;
        }
        string expr = string.Join(" ", exprArgs);
        try
        {
            Console.WriteLine(FormatComplex(Evaluate(expr)));
            return 0;
        }
        catch (CalcException ex)
        {
            Console.Error.WriteLine(ex.Format());
            return 1;
        }
    }
}
