#include "calcus.hpp"

#include <cmath>
#include <cstdio>
#include <cstdlib>
#include <string>

namespace calcus {
namespace {

enum class TokenKind {
    Eof,
    Number,
    Plus,
    Minus,
    Star,
    Slash,
    Percent,
    LParen,
    RParen,
};

struct Token {
    TokenKind kind = TokenKind::Eof;
    std::size_t col = 1;
    double number = 0.0;
};

[[nodiscard]] double snap_zero(double value) noexcept {
    return std::fabs(value) < kZeroSnapEps ? 0.0 : value;
}

[[nodiscard]] bool is_ascii_space(char ch) noexcept {
    return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r';
}

[[nodiscard]] bool is_ascii_digit(char ch) noexcept {
    return ch >= '0' && ch <= '9';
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
            return Result<Token>::ok(Token{TokenKind::Eof, col, 0.0});
        }

        const char ch = input_[pos_];
        switch (ch) {
            case '+':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Plus, col, 0.0});
            case '-':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Minus, col, 0.0});
            case '*':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Star, col, 0.0});
            case '/':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Slash, col, 0.0});
            case '%':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::Percent, col, 0.0});
            case '(':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::LParen, col, 0.0});
            case ')':
                ++pos_;
                return Result<Token>::ok(Token{TokenKind::RParen, col, 0.0});
            default:
                break;
        }

        if (is_ascii_digit(ch) || ch == '.') {
            return scan_number(col);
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
        return Result<Token>::ok(Token{TokenKind::Number, col, value});
    }

    std::string_view input_;
    std::size_t pos_ = 0;
};

class Parser {
public:
    explicit Parser(std::string_view input) : lexer_(input) {}

    [[nodiscard]] Result<double> parse() {
        auto err = advance();
        if (err.has_value()) {
            return Result<double>::err(err->message, err->col);
        }
        if (current_.kind == TokenKind::Eof) {
            return Result<double>::err("empty expression", current_.col);
        }
        auto value = parse_expr();
        if (!value.is_ok()) {
            return value;
        }
        if (current_.kind != TokenKind::Eof) {
            return Result<double>::err("unexpected trailing token",
                                       current_.col);
        }
        if (!std::isfinite(value.value())) {
            return Result<double>::err("non-finite result");
        }
        return Result<double>::ok(snap_zero(value.value()));
    }

private:
    std::optional<Diagnostic> advance() {
        auto next = lexer_.next();
        if (!next.is_ok()) {
            return next.error();
        }
        current_ = next.value();
        return std::nullopt;
    }

    [[nodiscard]] Result<double> parse_expr() {
        auto lhs = parse_term();
        if (!lhs.is_ok()) {
            return lhs;
        }
        double acc = lhs.value();
        while (current_.kind == TokenKind::Plus ||
               current_.kind == TokenKind::Minus) {
            const Token op = current_;
            if (auto err = advance()) {
                return Result<double>::err(err->message, err->col);
            }
            auto rhs = parse_term();
            if (!rhs.is_ok()) {
                return rhs;
            }
            acc = (op.kind == TokenKind::Plus) ? (acc + rhs.value())
                                               : (acc - rhs.value());
            if (!std::isfinite(acc)) {
                return Result<double>::err("non-finite result", op.col);
            }
        }
        return Result<double>::ok(acc);
    }

    [[nodiscard]] Result<double> parse_term() {
        auto lhs = parse_unary();
        if (!lhs.is_ok()) {
            return lhs;
        }
        double acc = lhs.value();
        while (current_.kind == TokenKind::Star ||
               current_.kind == TokenKind::Slash ||
               current_.kind == TokenKind::Percent) {
            const Token op = current_;
            if (auto err = advance()) {
                return Result<double>::err(err->message, err->col);
            }
            auto rhs = parse_unary();
            if (!rhs.is_ok()) {
                return rhs;
            }
            if (op.kind == TokenKind::Star) {
                acc *= rhs.value();
            } else if (op.kind == TokenKind::Slash) {
                if (rhs.value() == 0.0) {
                    return Result<double>::err("division by zero", op.col);
                }
                acc /= rhs.value();
            } else {
                if (rhs.value() == 0.0) {
                    return Result<double>::err("modulo by zero", op.col);
                }
                acc = std::fmod(acc, rhs.value());
            }
            if (!std::isfinite(acc)) {
                return Result<double>::err("non-finite result", op.col);
            }
        }
        return Result<double>::ok(acc);
    }

    [[nodiscard]] Result<double> parse_unary() {
        if (current_.kind == TokenKind::Plus ||
            current_.kind == TokenKind::Minus) {
            const bool neg = (current_.kind == TokenKind::Minus);
            if (auto err = advance()) {
                return Result<double>::err(err->message, err->col);
            }
            auto operand = parse_unary();
            if (!operand.is_ok()) {
                return operand;
            }
            return Result<double>::ok(neg ? -operand.value() : operand.value());
        }
        return parse_primary();
    }

    [[nodiscard]] Result<double> parse_primary() {
        if (current_.kind == TokenKind::Number) {
            const double val = current_.number;
            if (auto err = advance()) {
                return Result<double>::err(err->message, err->col);
            }
            return Result<double>::ok(val);
        }
        if (current_.kind == TokenKind::LParen) {
            if (auto err = advance()) {
                return Result<double>::err(err->message, err->col);
            }
            auto inner = parse_expr();
            if (!inner.is_ok()) {
                return inner;
            }
            if (current_.kind != TokenKind::RParen) {
                return Result<double>::err("expected closing ')'",
                                           current_.col);
            }
            if (auto err = advance()) {
                return Result<double>::err(err->message, err->col);
            }
            return inner;
        }
        return Result<double>::err("expected expression", current_.col);
    }

    Lexer lexer_;
    Token current_;
};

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

Result<double> evaluate(std::string_view expr) {
    Parser parser(expr);
    return parser.parse();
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

}  // namespace calcus
