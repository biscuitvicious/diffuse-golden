#include "calcus.h"

#include <assert.h>
#include <math.h>
#include <stdio.h>
#include <string.h>

static void test_eval_errors_and_spans(void) {
    double out = 0.0;
    CalcusError err;

    assert(calcus_eval(NULL, &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("   \t\r\n", &out, &err) == CALCUS_ERR_PARSE);
    assert(err.col == 1);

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
    assert(calcus_eval("sqrt(1, 2)", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("min(1)", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("nope", &out, &err) == CALCUS_ERR_PARSE);
    assert(calcus_eval("nope(1)", &out, &err) == CALCUS_ERR_PARSE);

    assert(calcus_eval("1 / 0", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("5 % 0", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("0 ^ -2", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("(-2) ^ 0.5", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("sqrt(-1)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("ln(0)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("log10(-3)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("exp(1000)", &out, &err) == CALCUS_ERR_MATH);
    assert(calcus_eval("10 ^ 1000", &out, &err) == CALCUS_ERR_MATH);
}

static void test_ast_and_functions(void) {
    double out = 0.0;
    CalcusError err;

    assert(calcus_eval("-(+3 * (2 + 4))", &out, &err) == CALCUS_OK);
    assert(fabs(out - (-18.0)) < 1e-12);
    assert(calcus_eval("7.5 % 2", &out, &err) == CALCUS_OK);
    assert(fabs(out - 1.5) < 1e-12);
    assert(calcus_eval("2 ^ -1", &out, &err) == CALCUS_OK);
    assert(fabs(out - 0.5) < 1e-12);
    assert(calcus_eval("sqrt(0) + abs(0) + pow(2, 3)", &out, &err) == CALCUS_OK);
    assert(fabs(out - 8.0) < 1e-12);
}

static void test_format_real(void) {
    char buf[64];

    assert(calcus_format_real(-0.0, 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "0") == 0);
    assert(calcus_format_real(1e12, 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "1e12") == 0);
    assert(calcus_format_real(2.5e-7, 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "2.5e-7") == 0);
    assert(calcus_format_real(-1.25e-8, 9, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "-1.25e-8") == 0);
    assert(calcus_format_real(1e-6, 2, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "0") == 0);
    assert(calcus_format_real(3.14159265, -3, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "3") == 0);
    assert(calcus_format_real(3.14159265, 99, buf, sizeof(buf)) == 0);
    assert(strcmp(buf, "3.14159265") == 0);
    assert(calcus_format_real(NAN, 9, buf, sizeof(buf)) != 0);
    assert(calcus_format_real(INFINITY, 9, buf, sizeof(buf)) != 0);
    assert(calcus_format_real(0.0, 9, buf, 1) != 0);
    assert(calcus_format_real(12345.0, 9, buf, 3) != 0);
    assert(calcus_format_real(1.0, 9, NULL, 16) != 0);
}

int main(void) {
    test_eval_errors_and_spans();
    test_ast_and_functions();
    test_format_real();
    puts("c stage 3 unit tests passed");
    return 0;
}
