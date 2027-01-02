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
    public int? Col { get; }

    public CalcException(string message, int? col = null) : base(message)
    {
        Col = col;
    }

    public string Format() => Col is int c ? $"error[col {c}]: {Message}" : $"error: {Message}";
}

public enum TokenKind
{
    Number,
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
/// Stage 3 expression AST node hierarchy.
/// </summary>
public abstract record Expr(int Col)
{
    public sealed record NumberExpr(double Value, int Col) : Expr(Col);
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
                return new Expr.NumberExpr(tok.Value, tok.Col);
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
    private const double ZeroSnap = 1e-12;
    private const double FixedMin = 1e-6;
    private const double FixedMax = 1e12;
    private const int DefaultPrecision = 9;

    /// <summary>
    /// Evaluates a Stage 3 arithmetic expression string.
    /// </summary>
    /// <param name="expr">Expression source text.</param>
    /// <returns>Finite double result.</returns>
    public static double Evaluate(string expr)
    {
        Expr ast = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
        return RequireFinite(EvalExpr(ast), 1);
    }

    private static double EvalExpr(Expr expr) => expr switch
    {
        Expr.NumberExpr n => n.Value,
        Expr.ConstExpr c => c.Name switch
        {
            "pi" => Math.PI,
            "e" => Math.E,
            "tau" => 2.0 * Math.PI,
            _ => throw new CalcException($"unknown identifier '{c.Name}'", c.Col),
        },
        Expr.UnaryExpr u => RequireFinite(u.Op == TokenKind.Minus ? -EvalExpr(u.Operand) : EvalExpr(u.Operand), u.Col),
        Expr.BinaryExpr b => EvalBinary(b),
        Expr.CallExpr call => EvalCall(call),
        _ => throw new CalcException("unsupported expression", expr.Col),
    };

    private static double EvalBinary(Expr.BinaryExpr b)
    {
        double l = EvalExpr(b.Left);
        double r = EvalExpr(b.Right);
        double res = b.Op switch
        {
            TokenKind.Plus => l + r,
            TokenKind.Minus => l - r,
            TokenKind.Star => l * r,
            TokenKind.Slash => r == 0.0 ? throw new CalcException("division by zero", b.Col) : l / r,
            TokenKind.Percent => r == 0.0 ? throw new CalcException("modulo by zero", b.Col) : l % r,
            TokenKind.Caret => EvalPower(l, r, b.Col),
            _ => throw new CalcException("unknown operator", b.Col),
        };
        return RequireFinite(res, b.Col);
    }

    private static double EvalPower(double l, double r, int col)
    {
        if (l == 0.0 && r < 0.0)
        {
            throw new CalcException("zero raised to a negative power", col);
        }
        if (l < 0.0 && r != Math.Floor(r))
        {
            throw new CalcException("negative base with non-integer exponent", col);
        }
        return Math.Pow(l, r);
    }

    private static double EvalCall(Expr.CallExpr call)
    {
        var args = call.Args.Select(EvalExpr).ToList();
        double result = call.Name switch
        {
            "sqrt" when RequireArity(call, 1) => args[0] < 0.0
                ? throw new CalcException("sqrt domain error: negative input", call.Col)
                : Math.Sqrt(args[0]),
            "abs" when RequireArity(call, 1) => Math.Abs(args[0]),
            "floor" when RequireArity(call, 1) => Math.Floor(args[0]),
            "ceil" when RequireArity(call, 1) => Math.Ceiling(args[0]),
            "round" when RequireArity(call, 1) => RoundHalfAway(args[0]),
            "ln" when RequireArity(call, 1) => args[0] <= 0.0
                ? throw new CalcException("ln domain error: input must be > 0", call.Col)
                : Math.Log(args[0]),
            "log10" when RequireArity(call, 1) => args[0] <= 0.0
                ? throw new CalcException("log10 domain error: input must be > 0", call.Col)
                : Math.Log10(args[0]),
            "exp" when RequireArity(call, 1) => Math.Exp(args[0]),
            "min" when RequireArity(call, 2) => Math.Min(args[0], args[1]),
            "max" when RequireArity(call, 2) => Math.Max(args[0], args[1]),
            "pow" when RequireArity(call, 2) => EvalPower(args[0], args[1], call.Col),
            _ => throw new CalcException($"unknown function '{call.Name}'", call.Col),
        };
        return RequireFinite(result, call.Col);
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

    private static double RequireFinite(double v, int col) =>
        double.IsFinite(v) ? v : throw new CalcException("non-finite result", col);

    public static double SnapZero(double x) => Math.Abs(x) < ZeroSnap ? 0.0 : x;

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
            Console.WriteLine(FormatReal(Evaluate(expr)));
            return 0;
        }
        catch (CalcException ex)
        {
            Console.Error.WriteLine(ex.Format());
            return 1;
        }
    }
}
