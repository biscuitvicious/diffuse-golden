#pragma once

#include <complex>
#include <cstddef>
#include <optional>
#include <string>
#include <string_view>
#include <utility>
#include <variant>

namespace calcus {

using Complex = std::complex<double>;

inline constexpr double kZeroSnapEps = 1e-12;
inline constexpr double kFixedMinAbs = 1e-6;
inline constexpr double kFixedMaxAbs = 1e12;
inline constexpr int kDefaultPrecision = 9;

struct Diagnostic {
    std::string message;
    std::optional<std::size_t> col;
};

template <typename T>
class Result {
public:
    static Result ok(T value) { return Result(std::move(value)); }
    static Result err(std::string message,
                      std::optional<std::size_t> col = std::nullopt) {
        return Result(Diagnostic{std::move(message), col});
    }

    [[nodiscard]] bool is_ok() const noexcept {
        return std::holds_alternative<T>(data_);
    }

    [[nodiscard]] const T& value() const { return std::get<T>(data_); }
    [[nodiscard]] T& value() { return std::get<T>(data_); }
    [[nodiscard]] const Diagnostic& error() const {
        return std::get<Diagnostic>(data_);
    }

private:
    explicit Result(T value) : data_(std::move(value)) {}
    explicit Result(Diagnostic error) : data_(std::move(error)) {}

    std::variant<T, Diagnostic> data_;
};

[[nodiscard]] std::string format_diagnostic(const Diagnostic& diag);
[[nodiscard]] Result<Complex> evaluate(std::string_view expr);
[[nodiscard]] Result<std::string> format_real(
    double value, int precision = kDefaultPrecision);
[[nodiscard]] Result<std::string> format_complex(
    Complex value, int precision = kDefaultPrecision);

}  // namespace calcus
