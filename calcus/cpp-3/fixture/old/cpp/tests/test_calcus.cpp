#include "calcus.hpp"

#include <cmath>
#include <cstdlib>
#include <iostream>
#include <limits>
#include <string>

namespace {

int g_failures = 0;

void expect(bool cond, const char* msg) {
    if (!cond) {
        std::cerr << "FAIL: " << msg << '\n';
        ++g_failures;
    }
}

void expect_fmt(double value, const std::string& expected, int precision = 9) {
    const auto res = calcus::format_real(value, precision);
    if (!res.is_ok() || res.value() != expected) {
        std::cerr << "FAIL: format_real(" << value << ", " << precision
                  << ") expected '" << expected << "' got '"
                  << (res.is_ok() ? res.value() : res.error().message) << "'\n";
        ++g_failures;
    }
}

void test_format_edges() {
    expect_fmt(-0.0, "0");
    expect_fmt(5e-13, "0");
    expect_fmt(-5e-13, "0");
    expect_fmt(1.0, "1");
    expect_fmt(-1e-10, "-1e-10");
    expect_fmt(-1e-7, "-1e-7");
    expect_fmt(2.5e-7, "2.5e-7");
    expect_fmt(1e12, "1e12");
    expect_fmt(1.25e15, "1.25e15");
    expect_fmt(-0.00001, "-0.00001");
    expect_fmt(-0.0000001, "-1e-7");
    expect_fmt(1.500, "1.5", 3);
    expect_fmt(-0.001, "0", 2);

    const auto nan_res =
        calcus::format_real(std::numeric_limits<double>::quiet_NaN());
    expect(!nan_res.is_ok(), "NaN formatting must error");
    const auto inf_res =
        calcus::format_real(std::numeric_limits<double>::infinity());
    expect(!inf_res.is_ok(), "Inf formatting must error");
}

void test_eval_edges() {
    const auto empty = calcus::evaluate("   \t\r\n");
    expect(!empty.is_ok(), "whitespace-only expression must error");

    const auto bad_exp = calcus::evaluate("1e+");
    expect(!bad_exp.is_ok(), "incomplete exponent must error");

    const auto lone_dot = calcus::evaluate(".");
    expect(!lone_dot.is_ok(), "lone dot must error");

    const auto overflow = calcus::evaluate("1e400");
    expect(!overflow.is_ok(), "overflow literal must error");

    const auto overflow_add = calcus::evaluate("1e308 + 1e308");
    expect(!overflow_add.is_ok(), "overflow addition must error");

    const auto bad_char = calcus::evaluate("2 @ 3");
    expect(!bad_char.is_ok(), "unexpected char must error");

    const auto bad_rhs = calcus::evaluate("1 + *");
    expect(!bad_rhs.is_ok() && bad_rhs.error().col == 5,
           "invalid rhs token reports column 5");

    const auto bad_paren = calcus::evaluate("(1 + 2");
    expect(!bad_paren.is_ok() && bad_paren.error().col == 7,
           "missing closing paren reports column 7");

    const auto trailing = calcus::evaluate("1 + 2 )");
    expect(!trailing.is_ok() && trailing.error().col == 7,
           "unexpected trailing ')' reports column 7");

    const auto mod_zero = calcus::evaluate("5 % 0");
    expect(!mod_zero.is_ok() && mod_zero.error().col == 3,
           "modulo by zero reports operator column");

    const auto mod_val = calcus::evaluate("-7.5 % 2");
    expect(mod_val.is_ok() && std::fabs(mod_val.value() - (-1.5)) < 1e-12,
           "negative floating-point remainder matches fmod");

    const auto div_overflow = calcus::evaluate("1e308 / 1e-10");
    expect(!div_overflow.is_ok(), "overflow division must error");

    const auto diag_no_col = calcus::format_diagnostic(
        calcus::Diagnostic{"boom", std::nullopt});
    expect(diag_no_col == "error: boom", "diagnostic without column");
    const auto diag_col = calcus::format_diagnostic(
        calcus::Diagnostic{"boom", 4});
    expect(diag_col == "error[col 4]: boom", "diagnostic with column");

    const auto sci = calcus::evaluate("1e2 + 2.5e-1 - .5");
    expect(sci.is_ok() && std::fabs(sci.value() - 99.75) < 1e-12,
           "scientific + leading-dot literal evaluation");
}

}  // namespace

int main() {
    test_format_edges();
    test_eval_edges();
    if (g_failures != 0) {
        return EXIT_FAILURE;
    }
    std::cout << "cpp unit tests: all passed\n";
    return EXIT_SUCCESS;
}
