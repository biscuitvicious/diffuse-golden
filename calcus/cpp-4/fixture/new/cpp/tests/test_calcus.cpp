#include "calcus.hpp"

#include <cmath>
#include <cstdlib>
#include <iostream>
#include <limits>
#include <numbers>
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

void expect_cfmt(calcus::Complex value, const std::string& expected,
                 int precision = 9) {
    const auto res = calcus::format_complex(value, precision);
    if (!res.is_ok() || res.value() != expected) {
        std::cerr << "FAIL: format_complex expected '" << expected << "' got '"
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

    expect_cfmt({-0.0, -0.0}, "0");
    expect_cfmt({0.0, 1.0}, "i");
    expect_cfmt({0.0, -1.0}, "-i");
    expect_cfmt({0.0, 2.5}, "2.5i");
    expect_cfmt({1.0, 1.0}, "1 + i");
    expect_cfmt({1.0, -1.0}, "1 - i");
    expect_cfmt({3.0, -4.0}, "3 - 4i");
    expect_cfmt({2.0, 5e-13}, "2");

    const auto nan_res =
        calcus::format_real(std::numeric_limits<double>::quiet_NaN());
    expect(!nan_res.is_ok(), "NaN formatting must error");
    const auto inf_res =
        calcus::format_complex({std::numeric_limits<double>::infinity(), 0.0});
    expect(!inf_res.is_ok(), "Inf complex formatting must error");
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
    expect(mod_val.is_ok() && std::fabs(mod_val.value().real() - (-1.5)) < 1e-12,
           "negative floating-point remainder matches fmod");

    const auto div_overflow = calcus::evaluate("1e308 / 1e-10");
    expect(!div_overflow.is_ok(), "overflow division must error");

    const auto diag_no_col =
        calcus::format_diagnostic(calcus::Diagnostic{"boom", std::nullopt});
    expect(diag_no_col == "error: boom", "diagnostic without column");
    const auto diag_col =
        calcus::format_diagnostic(calcus::Diagnostic{"boom", 4});
    expect(diag_col == "error[col 4]: boom", "diagnostic with column");

    const auto sci = calcus::evaluate("1e2 + 2.5e-1 - .5");
    expect(sci.is_ok() && std::fabs(sci.value().real() - 99.75) < 1e-12,
           "scientific + leading-dot literal evaluation");

    const auto unknown_id = calcus::evaluate("foo + 1");
    expect(!unknown_id.is_ok() && unknown_id.error().col == 1,
           "unknown identifier reports col 1");
    const auto unknown_fn = calcus::evaluate("nope(1)");
    expect(!unknown_fn.is_ok(), "unknown function must error");
    const auto arity_bad = calcus::evaluate("sqrt(1, 2)");
    expect(!arity_bad.is_ok(), "arity mismatch must error");
    const auto arity_empty = calcus::evaluate("min()");
    expect(!arity_empty.is_ok(), "zero args to min must error");

    const auto zero_pow_zero = calcus::evaluate("0^0");
    expect(zero_pow_zero.is_ok() && zero_pow_zero.value().real() == 1.0,
           "0^0 == 1");
    const auto zero_pow_neg = calcus::evaluate("0^-2");
    expect(!zero_pow_neg.is_ok(), "0^-2 must error");
    const auto zero_pow_imag = calcus::evaluate("0^i");
    expect(!zero_pow_imag.is_ok(), "0^i must error");
    const auto neg_pow_int = calcus::evaluate("(-2)^3");
    expect(neg_pow_int.is_ok() && neg_pow_int.value().real() == -8.0,
           "(-2)^3 == -8");
    const auto log_zero = calcus::evaluate("ln(0)");
    expect(!log_zero.is_ok(), "ln(0) must error");
    const auto log10_zero = calcus::evaluate("log10(0)");
    expect(!log10_zero.is_ok(), "log10(0) must error");
    const auto arg_neg1 = calcus::evaluate("arg(-1)");
    expect(arg_neg1.is_ok() &&
               std::fabs(arg_neg1.value().real() - std::numbers::pi) < 1e-12,
           "arg(-1) == +pi");
    const auto ln_neg1 = calcus::evaluate("ln(-1)");
    expect(ln_neg1.is_ok() &&
               std::fabs(ln_neg1.value().imag() - std::numbers::pi) < 1e-12,
           "ln(-1) == +pi*i");
    const auto round_half = calcus::evaluate("round(-2.5)");
    expect(round_half.is_ok() && round_half.value().real() == -3.0,
           "round(-2.5) half away from zero");
    const auto exp_ovf = calcus::evaluate("exp(1000)");
    expect(!exp_ovf.is_ok(), "exp overflow must error");

    expect(!calcus::evaluate("floor(1+i)").is_ok(),
           "floor rejects non-real input");
    expect(!calcus::evaluate("min(1, 2i)").is_ok(),
           "min rejects non-real input");
    expect(!calcus::evaluate("i % 2").is_ok(),
           "modulo rejects non-real input");
    expect(!calcus::evaluate("3in").is_ok(),
           "3in is not parsed as imaginary literal 3i + n");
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
