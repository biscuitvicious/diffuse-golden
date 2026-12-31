#include "calcus.h"
#include "complex_math.h"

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
    assert(calcus_eval("3in", &out, &err) == CALCUS_ERR_PARSE);

    assert(calcus_eval("1 / 0", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("(1 + i) / (0 + 0i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("5 % 0", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("0 ^ -2", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("0 ^ i", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("ln(0)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("log10(0)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("tan(pi / 2)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("atan(i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("tanh((pi / 2) * i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("atan2(i, 1)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("(1 + i) % 2", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("floor(i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("ceil(i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("round(i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("min(i, 1)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("max(1, i)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("exp(1000)", &out, &err) == CALCUS_ERR_MATH);
}

static void test_trig_hyperbolic_and_deg(void) {
    CalcusOptions deg = calcus_default_options();
    CalcusComplex out;
    CalcusError err;

    deg.deg = 1;
    assert(calcus_eval_with_options("cos(60)", &deg, &out, &err) == CALCUS_OK);
    assert(fabs(out.re - 0.5) < 1e-9 && out.im == 0.0);
    assert(calcus_eval_with_options("tan(45)", &deg, &out, &err) == CALCUS_OK);
    assert(fabs(out.re - 1.0) < 1e-9 && out.im == 0.0);
    assert(calcus_eval_with_options("acos(0.5)", &deg, &out, &err) == CALCUS_OK);
    assert(fabs(out.re - 60.0) < 1e-9 && out.im == 0.0);
    assert(calcus_eval_with_options("atan(1)", &deg, &out, &err) == CALCUS_OK);
    assert(fabs(out.re - 45.0) < 1e-9 && out.im == 0.0);
    assert(calcus_eval_with_options("arg(-1)", &deg, &out, &err) == CALCUS_OK);
    assert(fabs(out.re - 180.0) < 1e-9 && out.im == 0.0);

    assert(calcus_eval("sin(i)", &out, &err) == CALCUS_OK);
    assert(out.re == 0.0 && fabs(out.im - sinh(1.0)) < 1e-9);
    assert(calcus_eval("cos(i)", &out, &err) == CALCUS_OK);
    assert(fabs(out.re - cosh(1.0)) < 1e-9 && out.im == 0.0);
    assert(calcus_eval("sinh(i * pi / 2)", &out, &err) == CALCUS_OK);
    assert(out.re == 0.0 && fabs(out.im - 1.0) < 1e-9);
    assert(calcus_eval("cosh(i * pi)", &out, &err) == CALCUS_OK);
    assert(fabs(out.re - (-1.0)) < 1e-9 && out.im == 0.0);
    assert(calcus_eval("tanh(0)", &out, &err) == CALCUS_OK);
    assert(out.re == 0.0 && out.im == 0.0);
    assert(calcus_eval("asin(2)", &out, &err) == CALCUS_OK);
    assert(fabs(out.re - (CALCUS_PI * 0.5)) < 1e-9 && fabs(out.im) > 1.0);
    assert(calcus_eval("acos(2)", &out, &err) == CALCUS_OK);
    assert(out.re == 0.0 && fabs(out.im) > 1.0);
    assert(calcus_eval("atan(2i)", &out, &err) == CALCUS_OK);
    assert(fabs(out.re - (CALCUS_PI * 0.5)) < 1e-9 && out.im > 0.0);
}

static void test_formatting_and_json(void) {
    char buf[256];
    CalcusComplex z = {3.0, 4.0};

    assert(calcus_format_json("1\t\"\\\n\x01", z, 4, buf, sizeof(buf)) == 0);
    assert(strstr(buf, "\"expr\":\"1\\t\\\"\\\\\\n\\u0001\"") != NULL);
    assert(strstr(buf, "\"real\":3,\"imag\":4,\"formatted\":\"3 + 4i\"") != NULL);
    assert(calcus_format_json(NULL, z, 4, buf, sizeof(buf)) != 0);
    assert(calcus_format_json("1", z, 4, buf, 8) != 0);
    assert(calcus_format_real(NAN, 4, buf, sizeof(buf)) != 0);
    assert(calcus_format_complex(c_make(0.0, -1.0), 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "-i") == 0);
    assert(calcus_format_complex(c_make(-2.0, -3.0), 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "-2 - 3i") == 0);
}

int main(void) {
    test_eval_errors_and_spans();
    test_trig_hyperbolic_and_deg();
    test_formatting_and_json();
    puts("c stage 5 unit tests passed");
    return 0;
}
