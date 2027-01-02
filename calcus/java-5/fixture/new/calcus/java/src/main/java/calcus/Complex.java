package calcus;

/**
 * Immutable IEEE-754 binary64 complex number value with principal branch ops.
 *
 * @param re Real component.
 * @param im Imaginary component.
 */
public record Complex(double re, double im) {
    public static final double ZERO_EPSILON = 1e-12;
    private static final double LN_10 = Math.log(10.0);

    public static double normalizeZero(double value) {
        return value == 0.0 ? 0.0 : value;
    }

    public static Complex real(double re) {
        return new Complex(normalizeZero(re), 0.0);
    }

    public static Complex imag(double im) {
        return new Complex(0.0, normalizeZero(im));
    }

    public Complex add(Complex other) {
        return new Complex(re + other.re, im + other.im);
    }

    public Complex sub(Complex other) {
        return new Complex(re - other.re, im - other.im);
    }

    public Complex neg() {
        return new Complex(-re, -im);
    }

    public Complex mul(Complex other) {
        return new Complex(re * other.re - im * other.im, re * other.im + im * other.re);
    }

    /** Overflow-safe complex division using Smith's scaling formula. */
    public Complex div(Complex other, int col) {
        if (other.re == 0.0 && other.im == 0.0) {
            throw new CalcException("division by zero", col);
        }
        double a = re;
        double b = im;
        double c = other.re;
        double d = other.im;
        if (Math.abs(c) >= Math.abs(d)) {
            double r = d / c;
            double den = c + d * r;
            return new Complex((a + b * r) / den, (b - a * r) / den);
        }
        double r = c / d;
        double den = d + c * r;
        return new Complex((a * r + b) / den, (b * r - a) / den);
    }

    public Complex conj() {
        return new Complex(re, -im);
    }

    public double modulus() {
        return Math.hypot(re, im);
    }

    public double arg() {
        return Math.atan2(normalizeZero(im), normalizeZero(re));
    }

    public boolean isFinite() {
        return Double.isFinite(re) && Double.isFinite(im);
    }

    public boolean isReal() {
        return Math.abs(im) < ZERO_EPSILON;
    }

    public double requireReal(String context, int col) {
        if (!isReal()) {
            throw new CalcException(context + " requires real operand(s)", col);
        }
        return normalizeZero(re);
    }

    public Complex sqrt() {
        double r0 = normalizeZero(re);
        double i0 = normalizeZero(im);
        if (r0 == 0.0 && i0 == 0.0) {
            return real(0.0);
        }
        double r = Math.hypot(r0, i0);
        if (r0 >= 0.0) {
            double u = Math.sqrt((r + r0) * 0.5);
            return new Complex(u, normalizeZero(i0 / (2.0 * u)));
        }
        double v = Math.sqrt((r - r0) * 0.5);
        if (i0 < 0.0) {
            v = -v;
        }
        return new Complex(Math.abs(i0 / (2.0 * v)), v);
    }

    public Complex exp() {
        double scale = Math.exp(re);
        return new Complex(scale * Math.cos(im), scale * Math.sin(im));
    }

    public Complex ln(int col) {
        double r0 = normalizeZero(re);
        double i0 = normalizeZero(im);
        double r = Math.hypot(r0, i0);
        if (r == 0.0) {
            throw new CalcException("ln domain error: logarithm of zero", col);
        }
        return new Complex(Math.log(r), Math.atan2(i0, r0));
    }

    public Complex log10(int col) {
        Complex l = ln(col);
        return new Complex(l.re / LN_10, l.im / LN_10);
    }

    public Complex pow(Complex exp, int col) {
        boolean baseZero = re == 0.0 && im == 0.0;
        boolean expZero = exp.re == 0.0 && exp.im == 0.0;
        if (baseZero) {
            if (expZero) {
                return real(1.0);
            }
            if (exp.re < 0.0 || (exp.re == 0.0 && exp.im != 0.0)) {
                throw new CalcException(
                    "pow domain error: zero raised to non-positive or imaginary power",
                    col
                );
            }
            return real(0.0);
        }
        if (isReal() && exp.isReal()) {
            double b = normalizeZero(re);
            double e = normalizeZero(exp.re);
            if (b > 0.0 || Math.floor(e) == e) {
                return real(Math.pow(b, e));
            }
        }
        return ln(col).mul(exp).exp();
    }

    public Complex sin() {
        if (isReal()) {
            return real(Math.sin(re));
        }
        return new Complex(Math.sin(re) * Math.cosh(im), Math.cos(re) * Math.sinh(im));
    }

    public Complex cos() {
        if (isReal()) {
            return real(Math.cos(re));
        }
        return new Complex(Math.cos(re) * Math.cosh(im), -Math.sin(re) * Math.sinh(im));
    }

    public Complex tan(int col) {
        return isReal() ? real(Math.tan(re)) : sin().div(cos(), col);
    }

    public Complex sinh() {
        if (isReal()) {
            return real(Math.sinh(re));
        }
        return new Complex(Math.sinh(re) * Math.cos(im), Math.cosh(re) * Math.sin(im));
    }

    public Complex cosh() {
        if (isReal()) {
            return real(Math.cosh(re));
        }
        return new Complex(Math.cosh(re) * Math.cos(im), Math.sinh(re) * Math.sin(im));
    }

    public Complex tanh(int col) {
        return isReal() ? real(Math.tanh(re)) : sinh().div(cosh(), col);
    }

    public Complex asin(int col) {
        if (isReal() && Math.abs(re) <= 1.0) {
            return real(Math.asin(re));
        }
        // asin(z) = -i * ln(i*z + sqrt(1 - z^2))
        Complex inner = imag(1.0).mul(this).add(real(1.0).sub(mul(this)).sqrt());
        return imag(-1.0).mul(inner.ln(col));
    }

    public Complex acos(int col) {
        if (isReal() && Math.abs(re) <= 1.0) {
            return real(Math.acos(re));
        }
        return real(Math.PI * 0.5).sub(asin(col));
    }

    public Complex atan(int col) {
        if (isReal()) {
            return real(Math.atan(re));
        }
        // atan(z) = (i/2) * (ln(1 - i*z) - ln(1 + i*z))
        Complex iz = imag(1.0).mul(this);
        Complex one = real(1.0);
        return imag(0.5).mul(one.sub(iz).ln(col).sub(one.add(iz).ln(col)));
    }
}
