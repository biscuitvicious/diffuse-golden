#nullable enable

using System.Globalization;
using System.Runtime.CompilerServices;
using System.Text;

namespace Calcus;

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
