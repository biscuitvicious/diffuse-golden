#include "calcus.h"

#include <assert.h>
#include <math.h>
#include <stdio.h>
#include <string.h>

static void test_eval_errors_and_spans(void) {
    CalcusComplex out;
    CalcusError err;

    assert(calcus_eval(NULL, &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("   \t\r\n", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval(".", &out, &err) == CALCUS_ERR_LEX);
    assert(calcus_eval("1e+", &out, &err) == CALCUS_ERR_LEX);
    assert(calcus_eval("1e9999", &out, &err) == CALCUS_ERR_LEX);
    assert(calcus_eval("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", &out, &err) == CALCUS_ERR_LEX);
    assert(calcus_eval("1 + @", &out, NULL) == CALCUS_ERR_LEX);

    assert(calcus_eval("1 + * 2", &out, &err) == CALCUS_ERR_PARSE);
    assert(err.col == 5);
    assert(calcus_eval("()", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("(1 + 2", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("1 2", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("1 +", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("min(1, 2", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("min(1, 2, 3, 4, 5)", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("sqrt()", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("min(1)", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("nope", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("nope(1)", &out, &err) == CALCUS_ERR_PARSE);

    assert(calcus_eval("1 / 0", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("(1 + i) / (0 + 0i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("5 % 0", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("0 ^ -2", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("0 ^ i", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("ln(0)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("log10(0)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("exp(1000)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("10 ^ 1000", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("(1 + i) % 2", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("floor(i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("ceil(i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("round(i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("min(i, 1)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("max(1, i)", &out, &err) == CALCUS_ERR_MATH);
}

static void test_complex_operations(void) {
    CalcusComplex out;
    CalcusError err;

    assert(calcus_eval("0 ^ (1 + i)", &out, &err) == CALCUS_OK);
    assert(out.re == 0.0 && out.im == 0.0);

    assert(calcus_eval("sqrt(0)", &out, &err) == CALCUS_OK);
    assert(out.re == 0.0 && out.im == 0.0);

    assert(calcus_eval("sqrt(-4i)", &out, &err) == CALCUS_OK);
    assert(fabs(out.re - 1.41421356237) < 1e-9);
    assert(fabs(out.im - (-1.41421356237)) < 1e-9);

    assert(calcus_eval("sqrt(3 + 4i)", &out, &err) == CALCUS_OK);
    assert(fabs(out.re - 2.0) < 1e-9 && fabs(out.im - 1.0) < 1e-9);

    assert(calcus_eval("log10(100)", &out, &err) == CALCUS_OK);
    assert(fabs(out.re - 2.0) < 1e-9 && out.im == 0.0);

    assert(calcus_eval("(1e200 + 2e200i) / (1e200 + 2e200i)", &out, &err) == CALCUS_OK);
    assert(fabs(out.re - 1.0) < 1e-9 && out.im == 0.0);

    assert(calcus_eval("(1e200 + 2e200i) / (1e199 + 2e200i)", &out, &err) == CALCUS_OK);
    assert(isfinite(out.re) && isfinite(out.im));

    assert(calcus_eval("3in", &out, &err) == CALCUS_ERR_PARSE);
}

static void test_format_complex(void) {
    char buf[128];
    CalcusComplex z;

    z.re = 0.0;
    z.im = 1.0;
    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "i") == 0);

    z.im = -1.0;
    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "-i") == 0);

    z.im = 2.5;
    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "2.5i") == 0);

    z.re = 1.0;
    z.im = 1.0;
    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "1 + i") == 0);

    z.re = -2.0;
    z.im = -3.0;
    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "-2 - 3i") == 0);

    z.re = NAN;
    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) != 0);
    z.re = 1.0;
    assert(calcus_format_complex(z, 9, buf, 2) != 0);
    assert(calcus_format_complex(z, 9, NULL, 16) != 0);
}

int main(void) {
    test_eval_errors_and_spans();
    test_complex_operations();
    test_format_complex();
    puts("c stage 4 unit tests passed");
    return 0;
}
