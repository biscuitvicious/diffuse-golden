#ifndef CALCUS_COMPLEX_MATH_H
#define CALCUS_COMPLEX_MATH_H

#include "calcus.h"

#define CALCUS_PI 3.14159265358979323846
#define CALCUS_E 2.71828182845904523536
#define CALCUS_TAU (2.0 * CALCUS_PI)
#define CALCUS_LN10 2.30258509299404568402

CalcusComplex c_make(double re, double im);
CalcusComplex c_add(CalcusComplex a, CalcusComplex b);
CalcusComplex c_sub(CalcusComplex a, CalcusComplex b);
CalcusComplex c_neg(CalcusComplex a);
CalcusComplex c_mul(CalcusComplex a, CalcusComplex b);
int c_div(CalcusComplex a, CalcusComplex b, CalcusComplex *out);

double c_abs(CalcusComplex z);
double c_arg(CalcusComplex z);
CalcusComplex c_conj(CalcusComplex z);
CalcusComplex c_exp(CalcusComplex z);
int c_ln(CalcusComplex z, CalcusComplex *out);
CalcusComplex c_sqrt(CalcusComplex z);
int c_pow(CalcusComplex base, CalcusComplex exp_val, CalcusComplex *out, const char **err_msg);

CalcusComplex c_sin(CalcusComplex z);
CalcusComplex c_cos(CalcusComplex z);
int c_tan(CalcusComplex z, CalcusComplex *out);
CalcusComplex c_sinh(CalcusComplex z);
CalcusComplex c_cosh(CalcusComplex z);
int c_tanh(CalcusComplex z, CalcusComplex *out);
int c_asin(CalcusComplex z, CalcusComplex *out);
int c_acos(CalcusComplex z, CalcusComplex *out);
int c_atan(CalcusComplex z, CalcusComplex *out);

int c_is_finite(CalcusComplex z);
double calcus_snap_zero(double x);

#endif /* CALCUS_COMPLEX_MATH_H */
