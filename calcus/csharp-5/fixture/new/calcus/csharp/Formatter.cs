#nullable enable

using System.Globalization;
using System.Text;

namespace Calcus;

public static class Formatter
{
    private const double FixedMin = 1e-6;
    private const double FixedMax = 1e12;
    public const int DefaultPrecision = 9;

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

    /// <summary>
    /// Escapes a string according to RFC 8259 Section 7.
    /// </summary>
    public static string EscapeJson(string value)
    {
        var sb = new StringBuilder(value.Length + 2);
        foreach (char ch in value)
        {
            switch (ch)
            {
                case '"': sb.Append("\\\""); break;
                case '\\': sb.Append("\\\\"); break;
                case '\b': sb.Append("\\b"); break;
                case '\f': sb.Append("\\f"); break;
                case '\n': sb.Append("\\n"); break;
                case '\r': sb.Append("\\r"); break;
                case '\t': sb.Append("\\t"); break;
                default:
                    if (ch < 0x20)
                    {
                        sb.Append($"\\u{(int)ch:x4}");
                    }
                    else
                    {
                        sb.Append(ch);
                    }
                    break;
            }
        }
        return sb.ToString();
    }

    public static string FormatJson(string expr, Complex value, int precision = DefaultPrecision)
    {
        string realJson = FormatReal(SnapZero(value.Re), precision);
        string imagJson = FormatReal(SnapZero(value.Im), precision);
        string formatted = FormatComplex(value, precision);
        return $$"""{"expr":"{{EscapeJson(expr)}}","real":{{realJson}},"imag":{{imagJson}},"formatted":"{{EscapeJson(formatted)}}"}""";
    }
}
