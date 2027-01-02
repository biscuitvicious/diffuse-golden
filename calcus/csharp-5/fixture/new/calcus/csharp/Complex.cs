#nullable enable

namespace Calcus;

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
    private const double DegToRad = Math.PI / 180.0;
    private const double RadToDeg = 180.0 / Math.PI;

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

    public static Complex SinPrincipal(this Complex z) =>
        new(Math.Sin(z.Re) * Math.Cosh(z.Im), Math.Cos(z.Re) * Math.Sinh(z.Im));

    public static Complex CosPrincipal(this Complex z) =>
        new(Math.Cos(z.Re) * Math.Cosh(z.Im), -Math.Sin(z.Re) * Math.Sinh(z.Im));

    public static Complex TanPrincipal(this Complex z, int col)
    {
        Complex denom = z.CosPrincipal();
        if (Math.Abs(denom.Re) < Complex.ZeroSnap && Math.Abs(denom.Im) < Complex.ZeroSnap)
        {
            throw new CalcException("tan domain error: pole", col);
        }
        return z.SinPrincipal() / denom;
    }

    public static Complex SinhPrincipal(this Complex z) =>
        new(Math.Sinh(z.Re) * Math.Cos(z.Im), Math.Cosh(z.Re) * Math.Sin(z.Im));

    public static Complex CoshPrincipal(this Complex z) =>
        new(Math.Cosh(z.Re) * Math.Cos(z.Im), Math.Sinh(z.Re) * Math.Sin(z.Im));

    public static Complex TanhPrincipal(this Complex z, int col)
    {
        Complex denom = z.CoshPrincipal();
        if (Math.Abs(denom.Re) < Complex.ZeroSnap && Math.Abs(denom.Im) < Complex.ZeroSnap)
        {
            throw new CalcException("tanh domain error: pole", col);
        }
        return z.SinhPrincipal() / denom;
    }

    public static Complex AsinPrincipal(this Complex z, int col)
    {
        Complex inside = (Complex.One - z * z).SqrtPrincipal();
        return -Complex.I * (Complex.I * z + inside).LnPrincipal(col);
    }

    public static Complex AcosPrincipal(this Complex z, int col) =>
        Complex.Real(Math.PI / 2.0) - z.AsinPrincipal(col);

    public static Complex AtanPrincipal(this Complex z, int col)
    {
        Complex denom = Complex.I - z;
        if (denom.IsZero || (Complex.I + z).IsZero)
        {
            throw new CalcException("atan domain error: singularity at +-i", col);
        }
        return (Complex.I / Complex.Real(2.0)) * ((Complex.I + z) / denom).LnPrincipal(col);
    }

    public static Complex ToRadiansIf(this Complex z, AngleMode mode) =>
        mode == AngleMode.Deg ? z * Complex.Real(DegToRad) : z;

    public static Complex FromRadiansIf(this Complex z, AngleMode mode) =>
        mode == AngleMode.Deg ? z * Complex.Real(RadToDeg) : z;

    public static double FromRadiansIf(this double x, AngleMode mode) =>
        mode == AngleMode.Deg ? x * RadToDeg : x;
}
