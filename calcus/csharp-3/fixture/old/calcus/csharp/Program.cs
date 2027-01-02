#nullable enable

using System.Globalization;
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
    Plus,
    Minus,
    Star,
    Slash,
    Percent,
    LParen,
    RParen,
    Eof,
}

public readonly record struct Token(TokenKind Kind, double Value, int Col);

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
                case (byte)'(': Emit(tokens, TokenKind.LParen); break;
                case (byte)')': Emit(tokens, TokenKind.RParen); break;
                default:
                    if (IsAsciiDigit(b) || b == (byte)'.')
                    {
                        tokens.Add(ReadNumber());
                    }
                    else
                    {
                        throw new CalcException($"unexpected character '{DescribeByte(b)}'", _pos + 1);
                    }
                    break;
            }
        }
        tokens.Add(new Token(TokenKind.Eof, 0.0, _bytes.Length + 1));
        return tokens;
    }

    private void Emit(List<Token> tokens, TokenKind kind)
    {
        tokens.Add(new Token(kind, 0.0, _pos + 1));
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
        return new Token(TokenKind.Number, value, start + 1);
    }

    private static bool IsAsciiDigit(byte b) => b is >= (byte)'0' and <= (byte)'9';

    private static string DescribeByte(byte b) => b is >= 0x20 and <= 0x7E
        ? ((char)b).ToString()
        : $"0x{b:x2}";
}

internal sealed class Parser
{
    private readonly List<Token> _tokens;
    private int _idx;

    public Parser(List<Token> tokens) => _tokens = tokens;

    public double ParseExpression()
    {
        double result = ParseExpr();
        Token tok = Peek();
        if (tok.Kind != TokenKind.Eof)
        {
            throw new CalcException("unexpected trailing token", tok.Col);
        }
        return result;
    }

    private double ParseExpr()
    {
        double acc = ParseTerm();
        while (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
        {
            Token op = Advance();
            double rhs = ParseTerm();
            acc = op.Kind == TokenKind.Plus ? acc + rhs : acc - rhs;
            RequireFinite(acc, op.Col);
        }
        return acc;
    }

    private double ParseTerm()
    {
        double acc = ParseUnary();
        while (Peek().Kind is TokenKind.Star or TokenKind.Slash or TokenKind.Percent)
        {
            Token op = Advance();
            double rhs = ParseUnary();
            acc = op.Kind switch
            {
                TokenKind.Star => acc * rhs,
                TokenKind.Slash => rhs == 0.0
                    ? throw new CalcException("division by zero", op.Col)
                    : acc / rhs,
                TokenKind.Percent => rhs == 0.0
                    ? throw new CalcException("modulo by zero", op.Col)
                    : acc % rhs,
                _ => throw new UnreachableException(),
            };
            RequireFinite(acc, op.Col);
        }
        return acc;
    }

    private double ParseUnary() => Peek().Kind switch
    {
        TokenKind.Plus => HandleUnary(negate: false),
        TokenKind.Minus => HandleUnary(negate: true),
        _ => ParsePrimary(),
    };

    private double HandleUnary(bool negate)
    {
        Token op = Advance();
        double val = ParseUnary();
        return RequireFinite(negate ? -val : val, op.Col);
    }

    private double ParsePrimary()
    {
        Token tok = Peek();
        switch (tok.Kind)
        {
            case TokenKind.Number:
                Advance();
                return tok.Value;
            case TokenKind.LParen:
                Token open = Advance();
                double inner = ParseExpr();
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

    private static double RequireFinite(double v, int col)
    {
        if (!double.IsFinite(v))
        {
            throw new CalcException("non-finite result", col);
        }
        return v;
    }

    private Token Peek() => _tokens[_idx];
    private Token Advance() => _tokens[_idx++];
}

internal sealed class UnreachableException : Exception;

public static class Program
{
    private const double ZeroSnap = 1e-12;
    private const double FixedMin = 1e-6;
    private const double FixedMax = 1e12;
    private const int DefaultPrecision = 9;

    public static double Evaluate(string expr)
    {
        double value = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
        if (!double.IsFinite(value))
        {
            throw new CalcException("non-finite result", 1);
        }
        return value;
    }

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
