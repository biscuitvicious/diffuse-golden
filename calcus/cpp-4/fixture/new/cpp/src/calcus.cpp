#include "calcus.hpp"

#include <cmath>
#include <cstdio>
#include <cstdlib>
#include <memory>
#include <numbers>
#include <string>
#include <unordered_map>
#include <vector>

namespace calcus {
namespace {

enum class TokenKind {
    Eof,
    Number,
    Imag,
    Ident,
    Plus,
    Minus,
    Star,
    Slash,
    Percent,
    Caret,
    Comma,
    LParen,
    RParen,
};

struct Token {
    TokenKind kind = TokenKind::Eof;
    std::size_t col = 1;
    double number = 0.0;
    std::string ident;
};

struct Expr;
using ExprPtr = std::unique_ptr<Expr>;

struct ValueExpr {
    Complex value{0.0, 0.0};
};

struct IdentExpr {
    std::string name;
};

struct UnaryExpr {
    TokenKind op = TokenKind::Plus;
    ExprPtr operand;
};

struct BinaryExpr {
    TokenKind op = TokenKind::Plus;
    ExprPtr lhs;
    ExprPtr rhs;
};

struct CallExpr {
    std::string callee;
    std::vector<ExprPtr> args;
};

struct Expr {
    std::size_t col = 1;
    std::variant<ValueExpr, IdentExpr, UnaryExpr, BinaryExpr, CallExpr> node;
};

[[nodiscard]] double snap_zero(double value) noexcept {
    return std::fabs(value) < kZeroSnapEps ? 0.0 : value;
}

// Normalize signed -0.0 to +0.0 so principal branch cuts (arg, ln) on the
// negative real axis yield +pi rather than -pi.
[[nodiscard]] Complex normalize_zero(Complex z) noexcept {
    const double re = (z.real() == 0.0) ? 0.0 : z.real();
    const double im = (z.imag() == 0.0) ? 0.0 : z.imag();
    return Complex{re, im};
}

[[nodiscard]] Complex snap_complex(Complex z) noexcept {
    return Complex{snap_zero(z.real()), snap_zero(z.imag())};
}

[[nodiscard]] bool is_finite_complex(Complex z) noexcept {
    return std::isfinite(z.real()) && std::isfinite(z.imag());
}

[[nodiscard]] bool is_real(Complex z) noexcept {
    return std::fabs(z.imag()) < kZeroSnapEps;
}

[[nodiscard]] bool is_ascii_space(char ch) noexcept {
    return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r';
}

[[nodiscard]] bool is_ascii_digit(char ch) noexcept {
    return ch >= '0' && ch <= '9';
}

[[nodiscard]] bool is_ident_start(char ch) noexcept {
    return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || ch == '_';
}

[[nodiscard]] bool is_ident_char(char ch) noexcept {
    return is_ident_start(ch) || is_ascii_digit(ch);
}

[[nodiscard]] double complex_arg(Complex z) noexcept {
    const Complex norm = normalize_zero(z);
    return std::atan2(norm.imag(), norm.real());
}

[[nodiscard]] Complex complex_ln_unchecked(Complex z) noexcept {
    const Complex norm = normalize_zero(z);
    return Complex{std::log(std::hypot(norm.real(), norm.imag())),
                   std::atan2(norm.imag(), norm.real())};
}

[[nodiscard]] Result<Complex> complex_div(Complex a, Complex b,
                                          std::size_t col) {
    const double denom = b.real() * b.real() + b.imag() * b.imag();
    if (denom == 0.0 || !std::isfinite(denom)) {
        if (b.real() == 0.0 && b.imag() == 0.0) {
            return Result<Complex>::err("division by zero", col);
        }
        // Smith's formula avoids overflow/underflow for extreme magnitudes.
        const Complex q = a / b;
        if (!is_finite_complex(q)) {
            return Result<Complex>::err("non-finite result", col);
        }
        return Result<Complex>::ok(q);
    }
    return Result<Complex>::ok(a / b);
}

[[nodiscard]] Result<Complex> complex_sqrt(Complex z, std::size_t col) {
    const Complex res = std::sqrt(normalize_zero(z));
    if (!is_finite_complex(res)) {
        return Result<Complex>::err("non-finite result", col);
    }
    return Result<Complex>::ok(res);
}

[[nodiscard]] Result<Complex> complex_exp(Complex z, std::size_t col) {
    const Complex res = std::exp(z);
    if (!is_finite_complex(res)) {
        return Result<Complex>::err("non-finite result", col);
    }
    return Result<Complex>::ok(res);
}

[[nodiscard]] Result<Complex> complex_ln(Complex z, std::size_t col) {
    if (z.real() == 0.0 && z.imag() == 0.0) {
        return Result<Complex>::err("ln domain error: input is zero", col);
    }
    const Complex res = complex_ln_unchecked(z);
    if (!is_finite_complex(res)) {
        return Result<Complex>::err("non-finite result", col);
    }
    return Result<Complex>::ok(res);
}

[[nodiscard]] Result<Complex> complex_log10(Complex z, std::size_t col) {
    if (z.real() == 0.0 && z.imag() == 0.0) {
        return Result<Complex>::err("log10 domain error: input is zero", col);
    }
    constexpr double kLn10 = std::numbers::ln10;
    const Complex res = complex_ln_unchecked(z) / kLn10;
    if (!is_finite_complex(res)) {
        return Result<Complex>::err("non-finite result", col);
    }
    return Result<Complex>::ok(res);
}

[[nodiscard]] Result<Complex> complex_pow(Complex base, Complex exp,
                                          std::size_t col) {
    if (base.real() == 0.0 && base.imag() == 0.0) {
        if (exp.real() == 0.0 && exp.imag() == 0.0) {
            return Result<Complex>::ok(Complex{1.0, 0.0});
        }
        if (exp.real() < 0.0) {
            return Result<Complex>::err(
                "zero cannot be raised to a negative power", col);
        }
        if (exp.real() == 0.0 && exp.imag() != 0.0) {
            return Result<Complex>::err(
                "zero cannot be raised to a purely imaginary power", col);
        }
        return Result<Complex>::ok(Complex{0.0, 0.0});
    }
    if (is_real(base) && is_real(exp)) {
        const double b = base.real();
        const double e = exp.real();
        if (b >= 0.0 || std::floor(e) == e) {
            const double real_val = std::pow(b, e);
            if (!std::isfinite(real_val)) {
                return Result<Complex>::err("non-finite result", col);
            }
            return Result<Complex>::ok(Complex{real_val, 0.0});
        }
    }
    const Complex res = std::exp(exp * complex_ln_unchecked(base));
    if (!is_finite_complex(res)) {
        return Result<Complex>::err("non-finite result", col);
    }
    return Result<Complex>::ok(res);
}

class Lexer {
public:
    explicit Lexer(std::string_view input) : input_(input) {}

    [[nodiscard]] Result<Token> next() {
        while (pos_ < input_.size() && is_ascii_space(input_[pos_])) {
            ++pos_;
        }
        const std::size_t col = pos_ + 1;
        if (pos_ >= input_.size()) {
            return Result<Token>::ok(Token{TokenKind::Eof, col, 0.0, {}});
        }

        const char ch = input_[pos_];
        switch (ch) {
            case '+':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Plus, col, 0.0, {}});
            case '-':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Minus, col, 0.0, {}});
            case '*':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Star, col, 0.0, {}});
            case '/':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Slash, col, 0.0, {}});
            case '%':
                ++pos_;
                return Result<Token>::ok(
                    Token{TokenKind::Percent, col, 0.0, {}});
            case '^':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Caret, col, 0.0, {}});
            case ',':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Comma, col, 0.0, {}});
            case '(':
                ++pos_;
                return Result<Token>::ok(
                    Token{TokenKind::LParen, col, 0.0, {}});
            case ')':
                ++pos_;
                return Result<Token>::ok(
                    Token{TokenKind::RParen, col, 0.0, {}});
            default:
                break;
        }

        if (is_ascii_digit(ch) || ch == '.') {
            return scan_number(col);
        }
        if (is_ident_start(ch)) {
            return scan_ident(col);
        }
        return Result<Token>::err(
            std::string("unexpected character '") + ch + "'", col);
    }

private:
    [[nodiscard]] Result<Token> scan_number(std::size_t col) {
        const std::size_t start = pos_;
        bool saw_digit = false;
        while (pos_ < input_.size() && is_ascii_digit(input_[pos_])) {
            saw_digit = true;
            ++pos_;
        }
        if (pos_ < input_.size() && input_[pos_] == '.') {
            ++pos_;
            while (pos_ < input_.size() && is_ascii_digit(input_[pos_])) {
                saw_digit = true;
                ++pos_;
            }
        }
        if (!saw_digit) {
            return Result<Token>::err("invalid numeric literal", col);
        }
        if (pos_ < input_.size() &&
            (input_[pos_] == 'e' || input_[pos_] == 'E')) {
            const std::size_t exp_col = pos_ + 1;
            ++pos_;
            if (pos_ < input_.size() &&
                (input_[pos_] == '+' || input_[pos_] == '-')) {
                ++pos_;
            }
            bool saw_exp_digit = false;
            while (pos_ < input_.size() && is_ascii_digit(input_[pos_])) {
                saw_exp_digit = true;
                ++pos_;
            }
            if (!saw_exp_digit) {
                return Result<Token>::err("expected exponent digits", exp_col);
            }
        }

        const std::string raw(input_.substr(start, pos_ - start));
        char* end_ptr = nullptr;
        const double value = std::strtod(raw.c_str(), &end_ptr);
        if (end_ptr != raw.c_str() + raw.size() || !std::isfinite(value)) {
            return Result<Token>::err("numeric literal out of range", col);
        }

        // Imaginary literal: `3i`, `2.5i`, `1e2i`, without trailing ident chars.
        if (pos_ < input_.size() && input_[pos_] == 'i' &&
            (pos_ + 1 >= input_.size() || !is_ident_char(input_[pos_ + 1]))) {
            ++pos_;
            return Result<Token>::ok(Token{TokenKind::Imag, col, value, {}});
        }
        return Result<Token>::ok(Token{TokenKind::Number, col, value, {}});
    }

    [[nodiscard]] Result<Token> scan_ident(std::size_t col) {
        const std::size_t start = pos_;
        while (pos_ < input_.size() && is_ident_char(input_[pos_])) {
            ++pos_;
        }
        return Result<Token>::ok(Token{
            TokenKind::Ident, col, 0.0,
            std::string(input_.substr(start, pos_ - start))});
    }

    std::string_view input_;
    std::size_t pos_ = 0;
};

class Parser {
public:
    explicit Parser(std::string_view input) : lexer_(input) {}

    [[nodiscard]] Result<ExprPtr> parse() {
        if (auto err = advance()) {
            return Result<ExprPtr>::err(err->message, err->col);
        }
        if (current_.kind == TokenKind::Eof) {
            return Result<ExprPtr>::err("empty expression", current_.col);
        }
        auto expr = parse_expr();
        if (!expr.is_ok()) {
            return expr;
        }
        if (current_.kind != TokenKind::Eof) {
            return Result<ExprPtr>::err("unexpected trailing token",
                                        current_.col);
        }
        return expr;
    }

private:
    std::optional<Diagnostic> advance() {
        auto next = lexer_.next();
        if (!next.is_ok()) {
            return next.error();
        }
        current_ = std::move(next.value());
        return std::nullopt;
    }

    [[nodiscard]] Result<ExprPtr> parse_expr() {
        auto lhs = parse_term();
        if (!lhs.is_ok()) {
            return lhs;
        }
        ExprPtr node = std::move(lhs.value());
        while (current_.kind == TokenKind::Plus ||
               current_.kind == TokenKind::Minus) {
            const TokenKind op = current_.kind;
            const std::size_t col = current_.col;
            if (auto err = advance()) {
                return Result<ExprPtr>::err(err->message, err->col);
            }
            auto rhs = parse_term();
            if (!rhs.is_ok()) {
                return rhs;
            }
            node = std::make_unique<Expr>(
                Expr{col, BinaryExpr{op, std::move(node),
                                     std::move(rhs.value())}});
        }
        return Result<ExprPtr>::ok(std::move(node));
    }

    [[nodiscard]] Result<ExprPtr> parse_term() {
        auto lhs = parse_unary();
        if (!lhs.is_ok()) {
            return lhs;
        }
        ExprPtr node = std::move(lhs.value());
        while (current_.kind == TokenKind::Star ||
               current_.kind == TokenKind::Slash ||
               current_.kind == TokenKind::Percent) {
            const TokenKind op = current_.kind;
            const std::size_t col = current_.col;
            if (auto err = advance()) {
                return Result<ExprPtr>::err(err->message, err->col);
            }
            auto rhs = parse_unary();
            if (!rhs.is_ok()) {
                return rhs;
            }
            node = std::make_unique<Expr>(
                Expr{col, BinaryExpr{op, std::move(node),
                                     std::move(rhs.value())}});
        }
        return Result<ExprPtr>::ok(std::move(node));
    }

    [[nodiscard]] Result<ExprPtr> parse_unary() {
        if (current_.kind == TokenKind::Plus ||
            current_.kind == TokenKind::Minus) {
            const TokenKind op = current_.kind;
            const std::size_t col = current_.col;
            if (auto err = advance()) {
                return Result<ExprPtr>::err(err->message, err->col);
            }
            auto operand = parse_unary();
            if (!operand.is_ok()) {
                return operand;
            }
            return Result<ExprPtr>::ok(std::make_unique<Expr>(
                Expr{col, UnaryExpr{op, std::move(operand.value())}}));
        }
        return parse_power();
    }

    [[nodiscard]] Result<ExprPtr> parse_power() {
        auto base = parse_primary();
        if (!base.is_ok()) {
            return base;
        }
        if (current_.kind == TokenKind::Caret) {
            const std::size_t col = current_.col;
            if (auto err = advance()) {
                return Result<ExprPtr>::err(err->message, err->col);
            }
            auto exp = parse_unary();
            if (!exp.is_ok()) {
                return exp;
            }
            return Result<ExprPtr>::ok(std::make_unique<Expr>(
                Expr{col, BinaryExpr{TokenKind::Caret, std::move(base.value()),
                                     std::move(exp.value())}}));
        }
        return base;
    }

    [[nodiscard]] Result<ExprPtr> parse_primary() {
        if (current_.kind == TokenKind::Number ||
            current_.kind == TokenKind::Imag) {
            const Complex val = (current_.kind == TokenKind::Imag)
                                    ? Complex{0.0, current_.number}
                                    : Complex{current_.number, 0.0};
            const std::size_t col = current_.col;
            if (auto err = advance()) {
                return Result<ExprPtr>::err(err->message, err->col);
            }
            return Result<ExprPtr>::ok(
                std::make_unique<Expr>(Expr{col, ValueExpr{val}}));
        }
        if (current_.kind == TokenKind::Ident) {
            std::string name = std::move(current_.ident);
            const std::size_t col = current_.col;
            if (auto err = advance()) {
                return Result<ExprPtr>::err(err->message, err->col);
            }
            if (current_.kind == TokenKind::LParen) {
                if (auto err = advance()) {
                    return Result<ExprPtr>::err(err->message, err->col);
                }
                std::vector<ExprPtr> args;
                if (current_.kind != TokenKind::RParen) {
                    while (true) {
                        auto arg = parse_expr();
                        if (!arg.is_ok()) {
                            return arg;
                        }
                        args.push_back(std::move(arg.value()));
                        if (current_.kind == TokenKind::Comma) {
                            if (auto err = advance()) {
                                return Result<ExprPtr>::err(err->message,
                                                            err->col);
                            }
                            continue;
                        }
                        break;
                    }
                }
                if (current_.kind != TokenKind::RParen) {
                    return Result<ExprPtr>::err("expected closing ')'",
                                                current_.col);
                }
                if (auto err = advance()) {
                    return Result<ExprPtr>::err(err->message, err->col);
                }
                return Result<ExprPtr>::ok(std::make_unique<Expr>(
                    Expr{col, CallExpr{std::move(name), std::move(args)}}));
            }
            return Result<ExprPtr>::ok(
                std::make_unique<Expr>(Expr{col, IdentExpr{std::move(name)}}));
        }
        if (current_.kind == TokenKind::LParen) {
            if (auto err = advance()) {
                return Result<ExprPtr>::err(err->message, err->col);
            }
            auto inner = parse_expr();
            if (!inner.is_ok()) {
                return inner;
            }
            if (current_.kind != TokenKind::RParen) {
                return Result<ExprPtr>::err("expected closing ')'",
                                            current_.col);
            }
            if (auto err = advance()) {
                return Result<ExprPtr>::err(err->message, err->col);
            }
            return inner;
        }
        return Result<ExprPtr>::err("expected expression", current_.col);
    }

    Lexer lexer_;
    Token current_;
};

[[nodiscard]] std::optional<Complex> lookup_constant(std::string_view name) {
    static const std::unordered_map<std::string_view, Complex> kConstants = {
        {"pi", Complex{std::numbers::pi, 0.0}},
        {"e", Complex{std::numbers::e, 0.0}},
        {"tau", Complex{2.0 * std::numbers::pi, 0.0}},
        {"i", Complex{0.0, 1.0}},
    };
    const auto it = kConstants.find(name);
    if (it == kConstants.end()) {
        return std::nullopt;
    }
    return it->second;
}

[[nodiscard]] Result<double> require_real(Complex z, std::string_view context,
                                          std::size_t col) {
    if (!is_real(z)) {
        return Result<double>::err(
            std::string(context) + " requires real arguments", col);
    }
    return Result<double>::ok(z.real());
}

[[nodiscard]] Result<Complex> eval_call(const CallExpr& call, std::size_t col,
                                        const std::vector<Complex>& args) {
    const std::string_view name = call.callee;
    auto check_arity = [&](std::size_t expected) -> std::optional<Diagnostic> {
        if (args.size() != expected) {
            return Diagnostic{
                "function '" + call.callee + "' expects " +
                    std::to_string(expected) + " argument(s), got " +
                    std::to_string(args.size()),
                col};
        }
        return std::nullopt;
    };

    if (name == "sqrt") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return complex_sqrt(args[0], col);
    }
    if (name == "abs") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return Result<Complex>::ok(
            Complex{std::hypot(args[0].real(), args[0].imag()), 0.0});
    }
    if (name == "floor" || name == "ceil" || name == "round") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        auto real_arg = require_real(args[0], name, col);
        if (!real_arg.is_ok()) {
            return Result<Complex>::err(real_arg.error().message, col);
        }
        const double val = (name == "floor")  ? std::floor(real_arg.value())
                           : (name == "ceil") ? std::ceil(real_arg.value())
                                              : std::round(real_arg.value());
        return Result<Complex>::ok(Complex{val, 0.0});
    }
    if (name == "ln") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return complex_ln(args[0], col);
    }
    if (name == "log10") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return complex_log10(args[0], col);
    }
    if (name == "exp") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return complex_exp(args[0], col);
    }
    if (name == "conj") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return Result<Complex>::ok(std::conj(args[0]));
    }
    if (name == "re") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return Result<Complex>::ok(Complex{args[0].real(), 0.0});
    }
    if (name == "im") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return Result<Complex>::ok(Complex{args[0].imag(), 0.0});
    }
    if (name == "arg") {
        if (auto err = check_arity(1)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return Result<Complex>::ok(Complex{complex_arg(args[0]), 0.0});
    }
    if (name == "min" || name == "max") {
        if (auto err = check_arity(2)) {
            return Result<Complex>::err(err->message, err->col);
        }
        auto a = require_real(args[0], name, col);
        if (!a.is_ok()) {
            return Result<Complex>::err(a.error().message, col);
        }
        auto b = require_real(args[1], name, col);
        if (!b.is_ok()) {
            return Result<Complex>::err(b.error().message, col);
        }
        const double val = (name == "min") ? std::fmin(a.value(), b.value())
                                           : std::fmax(a.value(), b.value());
        return Result<Complex>::ok(Complex{val, 0.0});
    }
    if (name == "pow") {
        if (auto err = check_arity(2)) {
            return Result<Complex>::err(err->message, err->col);
        }
        return complex_pow(args[0], args[1], col);
    }

    return Result<Complex>::err("unknown function '" + call.callee + "'", col);
}

[[nodiscard]] Result<Complex> eval_expr(const Expr& expr) {
    const std::size_t col = expr.col;
    Result<Complex> result = std::visit(
        [&](const auto& node) -> Result<Complex> {
            using T = std::decay_t<decltype(node)>;
            if constexpr (std::is_same_v<T, ValueExpr>) {
                return Result<Complex>::ok(node.value);
            } else if constexpr (std::is_same_v<T, IdentExpr>) {
                if (auto val = lookup_constant(node.name)) {
                    return Result<Complex>::ok(*val);
                }
                return Result<Complex>::err(
                    "unknown identifier '" + node.name + "'", col);
            } else if constexpr (std::is_same_v<T, UnaryExpr>) {
                auto val = eval_expr(*node.operand);
                if (!val.is_ok()) {
                    return val;
                }
                return Result<Complex>::ok(
                    node.op == TokenKind::Minus ? -val.value() : val.value());
            } else if constexpr (std::is_same_v<T, BinaryExpr>) {
                auto lhs = eval_expr(*node.lhs);
                if (!lhs.is_ok()) {
                    return lhs;
                }
                auto rhs = eval_expr(*node.rhs);
                if (!rhs.is_ok()) {
                    return rhs;
                }
                switch (node.op) {
                    case TokenKind::Plus:
                        return Result<Complex>::ok(lhs.value() + rhs.value());
                    case TokenKind::Minus:
                        return Result<Complex>::ok(lhs.value() - rhs.value());
                    case TokenKind::Star:
                        return Result<Complex>::ok(lhs.value() * rhs.value());
                    case TokenKind::Slash:
                        return complex_div(lhs.value(), rhs.value(), col);
                    case TokenKind::Percent: {
                        auto a = require_real(lhs.value(), "modulo", col);
                        if (!a.is_ok()) {
                            return Result<Complex>::err(a.error().message, col);
                        }
                        auto b = require_real(rhs.value(), "modulo", col);
                        if (!b.is_ok()) {
                            return Result<Complex>::err(b.error().message, col);
                        }
                        if (b.value() == 0.0) {
                            return Result<Complex>::err("modulo by zero", col);
                        }
                        return Result<Complex>::ok(
                            Complex{std::fmod(a.value(), b.value()), 0.0});
                    }
                    case TokenKind::Caret:
                        return complex_pow(lhs.value(), rhs.value(), col);
                    default:
                        return Result<Complex>::err("invalid binary operator",
                                                    col);
                }
            } else {
                std::vector<Complex> vals;
                vals.reserve(node.args.size());
                for (const auto& arg : node.args) {
                    auto evaluated = eval_expr(*arg);
                    if (!evaluated.is_ok()) {
                        return evaluated;
                    }
                    vals.push_back(evaluated.value());
                }
                return eval_call(node, col, vals);
            }
        },
        expr.node);

    if (result.is_ok() && !is_finite_complex(result.value())) {
        return Result<Complex>::err("non-finite result", col);
    }
    return result;
}

void strip_fraction_zeros(std::string& out) {
    if (out.find('.') == std::string::npos) {
        return;
    }
    while (!out.empty() && out.back() == '0') {
        out.pop_back();
    }
    if (!out.empty() && out.back() == '.') {
        out.pop_back();
    }
}

}  // namespace

std::string format_diagnostic(const Diagnostic& diag) {
    if (diag.col.has_value()) {
        return "error[col " + std::to_string(*diag.col) + "]: " + diag.message;
    }
    return "error: " + diag.message;
}

Result<Complex> evaluate(std::string_view expr) {
    Parser parser(expr);
    auto ast = parser.parse();
    if (!ast.is_ok()) {
        return Result<Complex>::err(ast.error().message, ast.error().col);
    }
    auto val = eval_expr(*ast.value());
    if (!val.is_ok()) {
        return val;
    }
    return Result<Complex>::ok(snap_complex(val.value()));
}

Result<std::string> format_real(double value, int precision) {
    if (!std::isfinite(value)) {
        return Result<std::string>::err("non-finite result");
    }
    const double snapped = snap_zero(value);
    if (snapped == 0.0) {
        return Result<std::string>::ok("0");
    }

    const double mag = std::fabs(snapped);
    char buf[128];
    if (mag >= kFixedMinAbs && mag < kFixedMaxAbs) {
        std::snprintf(buf, sizeof(buf), "%.*f", precision, snapped);
        std::string out(buf);
        strip_fraction_zeros(out);
        if (out == "-0") {
            return Result<std::string>::ok("0");
        }
        return Result<std::string>::ok(std::move(out));
    }

    std::snprintf(buf, sizeof(buf), "%.*e", precision, snapped);
    const std::string raw(buf);
    const std::size_t exp_pos = raw.find('e');
    std::string mantissa = raw.substr(0, exp_pos);
    strip_fraction_zeros(mantissa);

    std::string_view exp_part = std::string_view(raw).substr(exp_pos + 1);
    bool neg_exp = false;
    if (!exp_part.empty() && exp_part.front() == '-') {
        neg_exp = true;
        exp_part.remove_prefix(1);
    } else if (!exp_part.empty() && exp_part.front() == '+') {
        exp_part.remove_prefix(1);
    }
    while (exp_part.size() > 1 && exp_part.front() == '0') {
        exp_part.remove_prefix(1);
    }

    std::string out = std::move(mantissa);
    out.push_back('e');
    if (neg_exp) {
        out.push_back('-');
    }
    out.append(exp_part);
    return Result<std::string>::ok(std::move(out));
}

Result<std::string> format_complex(Complex value, int precision) {
    if (!is_finite_complex(value)) {
        return Result<std::string>::err("non-finite result");
    }
    const double re = snap_zero(value.real());
    const double im = snap_zero(value.imag());
    if (im == 0.0) {
        return format_real(re, precision);
    }
    if (re == 0.0) {
        if (std::fabs(im - 1.0) < kZeroSnapEps) {
            return Result<std::string>::ok("i");
        }
        if (std::fabs(im + 1.0) < kZeroSnapEps) {
            return Result<std::string>::ok("-i");
        }
        auto im_str = format_real(im, precision);
        if (!im_str.is_ok()) {
            return im_str;
        }
        return Result<std::string>::ok(im_str.value() + "i");
    }

    auto re_str = format_real(re, precision);
    if (!re_str.is_ok()) {
        return re_str;
    }
    const double abs_im = std::fabs(im);
    std::string im_part;
    if (std::fabs(abs_im - 1.0) < kZeroSnapEps) {
        im_part = "i";
    } else {
        auto im_str = format_real(abs_im, precision);
        if (!im_str.is_ok()) {
            return im_str;
        }
        im_part = im_str.value() + "i";
    }
    const char* sign = (im > 0.0) ? " + " : " - ";
    return Result<std::string>::ok(re_str.value() + sign + im_part);
}

}  // namespace calcus
