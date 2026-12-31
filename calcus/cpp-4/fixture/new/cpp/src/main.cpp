#include "calcus.hpp"

#include <iostream>
#include <string>
#include <string_view>

namespace {

bool is_leading_negative_number(std::string_view arg) noexcept {
    if (arg.size() < 2 || arg[0] != '-') {
        return false;
    }
    const char next = arg[1];
    return (next >= '0' && next <= '9') || next == '.';
}

}  // namespace

int main(int argc, char* argv[]) {
    std::string expr;
    bool end_of_opts = false;

    for (int i = 1; i < argc; ++i) {
        const std::string_view arg(argv[i]);
        if (!end_of_opts && arg == "--") {
            end_of_opts = true;
            continue;
        }
        if (!end_of_opts && arg.size() > 1 && arg[0] == '-' &&
            !is_leading_negative_number(arg)) {
            std::cerr << "error: unknown option '" << arg << "'\n";
            return 2;
        }
        if (!expr.empty()) {
            expr.push_back(' ');
        }
        expr.append(arg);
    }

    if (expr.empty()) {
        std::cerr << "usage: calcus [--] <EXPR>...\n";
        return 2;
    }

    const auto eval_res = calcus::evaluate(expr);
    if (!eval_res.is_ok()) {
        std::cerr << calcus::format_diagnostic(eval_res.error()) << '\n';
        return 1;
    }

    const auto fmt_res = calcus::format_complex(eval_res.value());
    if (!fmt_res.is_ok()) {
        std::cerr << calcus::format_diagnostic(fmt_res.error()) << '\n';
        return 1;
    }

    std::cout << fmt_res.value() << '\n';
    return 0;
}
