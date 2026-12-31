#include "complex_math.h"

#include <math.h>

CalcusComplex c_make(double re, double im) {
    CalcusComplex z;
    z.re = re;
    z.im = im;
    return z;
}

CalcusComplex c_add(CalcusComplex a, CalcusComplex b) {
    return c_make(a.re + b.re, a.im + b.im);
}

CalcusComplex c_sub(CalcusComplex a, CalcusComplex b) {
    return c_make(a.re - b.re, a.im - b.im);
}

CalcusComplex c_neg(CalcusComplex a) {
    return c_make(-a.re, -a.im);
}

CalcusComplex c_mul(CalcusComplex a, CalcusComplex b) {
    return c_make(a.re * b.re - a.im * b.im, a.re * b.im + a.im * b.re);
}

int c_div(CalcusComplex a, CalcusComplex b, CalcusComplex *out) {
    double denom = b.re * b.re + b.im * b.im;
    if (denom == 0.0 || !isfinite(denom)) {
        if (b.re == 0.0 && b.im == 0.0) {
            return -1;
        }
        if (fabs(b.re) >= fabs(b.im)) {
            double r = b.im / b.re;
            double d = b.re + b.im * r;
            *out = c_make((a.re + a.im * r) / d, (a.im - a.re * r) / d);
        } else {
            double r = b.re / b.im;
            double d = b.im + b.re * r;
            *out = c_make((a.re * r + a.im) / d, (a.im * r - a.re) / d);
        }
        return 0;
    }
    *out = c_make((a.re * b.re + a.im * b.im) / denom, (a.im * b.re - a.re * b.im) / denom);
    return 0;
}

double c_abs(CalcusComplex z) {
    return hypot(z.re, z.im);
}

double c_arg(CalcusComplex z) {
    double im = (z.im == 0.0) ? 0.0 : z.im;
    return atan2(im, z.re);
}

CalcusComplex c_conj(CalcusComplex z) {
    return c_make(z.re, -z.im);
}

CalcusComplex c_exp(CalcusComplex z) {
    double m = exp(z.re);
    return c_make(m * cos(z.im), m * sin(z.im));
}

int c_ln(CalcusComplex z, CalcusComplex *out) {
    double r = c_abs(z);
    if (r == 0.0) {
        return -1;
    }
    *out = c_make(log(r), c_arg(z));
    return 0;
}

CalcusComplex c_sqrt(CalcusComplex z) {
    double r = c_abs(z);
    if (r == 0.0) {
        return c_make(0.0, 0.0);
    }
    if (z.re >= 0.0) {
        double u = sqrt(0.5 * (r + z.re));
        double v = (u == 0.0) ? 0.0 : (z.im / (2.0 * u));
        return c_make(u, v);
    }
    {
        double v = sqrt(0.5 * (r - z.re));
        double u;
        if (z.im < 0.0) {
            v = -v;
        }
        u = (v == 0.0) ? 0.0 : (z.im / (2.0 * v));
        return c_make(u, v);
    }
}

int c_pow(CalcusComplex base, CalcusComplex exp_val, CalcusComplex *out, const char **err_msg) {
    CalcusComplex ln_base;
    CalcusComplex result;
    if (base.re == 0.0 && base.im == 0.0) {
        if (exp_val.re == 0.0 && exp_val.im == 0.0) {
            *out = c_make(1.0, 0.0);
            return 0;
        }
        if (exp_val.re < 0.0 || (exp_val.re == 0.0 && exp_val.im != 0.0)) {
            if (err_msg != NULL) {
                *err_msg = "zero cannot be raised to this power";
            }
            return -1;
        }
        *out = c_make(0.0, 0.0);
        return 0;
    }
    if (base.im == 0.0 && exp_val.im == 0.0 && base.re > 0.0) {
        result = c_make(pow(base.re, exp_val.re), 0.0);
    } else {
        if (c_ln(base, &ln_base) != 0) {
            if (err_msg != NULL) {
                *err_msg = "power domain error";
            }
            return -1;
        }
        result = c_exp(c_mul(exp_val, ln_base));
    }
    if (!c_is_finite(result)) {
        if (err_msg != NULL) {
            *err_msg = "result is not finite";
        }
        return -1;
    }
    *out = result;
    return 0;
}

CalcusComplex c_sin(CalcusComplex z) {
    if (z.im == 0.0) {
        return c_make(sin(z.re), 0.0);
    }
    return c_make(sin(z.re) * cosh(z.im), cos(z.re) * sinh(z.im));
}

CalcusComplex c_cos(CalcusComplex z) {
    if (z.im == 0.0) {
        return c_make(cos(z.re), 0.0);
    }
    return c_make(cos(z.re) * cosh(z.im), -sin(z.re) * sinh(z.im));
}

int c_tan(CalcusComplex z, CalcusComplex *out) {
    CalcusComplex s = c_sin(z);
    CalcusComplex c = c_cos(z);
    if (c_abs(c) < 1e-15) {
        return -1;
    }
    return c_div(s, c, out);
}

CalcusComplex c_sinh(CalcusComplex z) {
    if (z.im == 0.0) {
        return c_make(sinh(z.re), 0.0);
    }
    return c_make(sinh(z.re) * cos(z.im), cosh(z.re) * sin(z.im));
}

CalcusComplex c_cosh(CalcusComplex z) {
    if (z.im == 0.0) {
        return c_make(cosh(z.re), 0.0);
    }
    return c_make(cosh(z.re) * cos(z.im), sinh(z.re) * sin(z.im));
}

int c_tanh(CalcusComplex z, CalcusComplex *out) {
    CalcusComplex sh = c_sinh(z);
    CalcusComplex ch = c_cosh(z);
    if (c_abs(ch) < 1e-15) {
        return -1;
    }
    return c_div(sh, ch, out);
}

int c_asin(CalcusComplex z, CalcusComplex *out) {
    CalcusComplex iz, one_minus_z2, inner, ln_inner;
    if (z.im == 0.0 && z.re >= -1.0 && z.re <= 1.0) {
        *out = c_make(asin(z.re), 0.0);
        return 0;
    }
    iz = c_make(-z.im, z.re);
    one_minus_z2 = c_sub(c_make(1.0, 0.0), c_mul(z, z));
    inner = c_add(iz, c_sqrt(one_minus_z2));
    if (c_ln(inner, &ln_inner) != 0) {
        return -1;
    }
    *out = c_make(ln_inner.im, -ln_inner.re);
    return 0;
}

int c_acos(CalcusComplex z, CalcusComplex *out) {
    CalcusComplex s;
    if (z.im == 0.0 && z.re >= -1.0 && z.re <= 1.0) {
        *out = c_make(acos(z.re), 0.0);
        return 0;
    }
    if (c_asin(z, &s) != 0) {
        return -1;
    }
    *out = c_sub(c_make(CALCUS_PI * 0.5, 0.0), s);
    return 0;
}

int c_atan(CalcusComplex z, CalcusComplex *out) {
    CalcusComplex iz = c_make(-z.im, z.re);
    CalcusComplex one = c_make(1.0, 0.0);
    CalcusComplex num, den, ratio, ln_ratio;
    if (z.im == 0.0) {
        *out = c_make(atan(z.re), 0.0);
        return 0;
    }
    num = c_add(one, iz);
    den = c_sub(one, iz);
    if (c_div(num, den, &ratio) != 0 || c_ln(ratio, &ln_ratio) != 0) {
        return -1;
    }
    *out = c_mul(c_make(0.0, -0.5), ln_ratio);
    return 0;
}

int c_is_finite(CalcusComplex z) {
    return isfinite(z.re) && isfinite(z.im);
}

double calcus_snap_zero(double x) {
    return (fabs(x) < CALCUS_ZERO_EPS) ? 0.0 : x;
}
