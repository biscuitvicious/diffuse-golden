### Diff Summary

**6 files changed**: **-125** deletions, **+346** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `cpp/Makefile` | `0.8kB` | -1 | +1 |
| `cpp/README.md` | `376B +60B` | -3 | +4 |
| `cpp/src/calcus.cpp` | `29kB +7kB` | -104 | +280 |
| `cpp/src/calcus.hpp` | `1.6kB +164B` | -1 | +6 |
| `cpp/src/main.cpp` | `1.4kB +3B` | -1 | +1 |
| `cpp/tests/test_calcus.cpp` | `7kB +1.5kB` | -15 | +54 |

<details open>
<summary><b>cpp/Makefile</b> <code>(0.8kB: -1 +1)</code></summary>

```diff
@@ -24,9 +24,9 @@
 unit: $(TEST_BIN)
 	./$(TEST_BIN)
 
 acceptance: $(BIN)
-	python3 ../harness/run_acceptance.py --stage 3 -- ./$(BIN)
+	python3 ../harness/run_acceptance.py --stage 4 -- ./$(BIN)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>cpp/README.md</b> <code>(376B +60B: -3 +4)</code></summary>

```diff
@@ -8,7 +8,8 @@
 make
 make test
 ```
 
-Stage: **3** — AST evaluation (`std::variant`), right-associative
-exponentiation (`^`), constants (`pi`, `e`, `tau`), and real math functions
-with arity and domain validation.
+Stage: **4** — Full `std::complex<double>` value model across evaluation,
+arithmetic, elementary functions (`sqrt`, `abs`, `exp`, `ln`, `log10`, `^`),
+complex introspection (`conj`, `re`, `im`, `arg`), and canonical complex
+formatting.
```

</details>

<details open>
<summary><b>cpp/src/calcus.cpp</b> <code>(29kB +7kB: -104 +280)</code></summary>

```diff
@@ -14,8 +14,9 @@
 
 enum class TokenKind {
     Eof,
     Number,
+    Imag,
     Ident,
     Plus,
     Minus,
     Star,

@@ -36,10 +37,10 @@
 
 struct Expr;
 using ExprPtr = std::unique_ptr<Expr>;
 
-struct NumberExpr {
-    double value = 0.0;
+struct ValueExpr {
+    Complex value{0.0, 0.0};
 };
 
 struct IdentExpr {
     std::string name;

@@ -62,15 +63,35 @@
 };
 
 struct Expr {
     std::size_t col = 1;
-    std::variant<NumberExpr, IdentExpr, UnaryExpr, BinaryExpr, CallExpr> node;
+    std::variant<ValueExpr, IdentExpr, UnaryExpr, BinaryExpr, CallExpr> node;
 };
 
 [[nodiscard]] double snap_zero(double value) noexcept {
     return std::fabs(value) < kZeroSnapEps ? 0.0 : value;
 }
 
+// Normalize signed -0.0 to +0.0 so principal branch cuts (arg, ln) on the
+// negative real axis yield +pi rather than -pi.
+[[nodiscard]] Complex normalize_zero(Complex z) noexcept {
+    const double re = (z.real() == 0.0) ? 0.0 : z.real();
+    const double im = (z.imag() == 0.0) ? 0.0 : z.imag();
+    return Complex{re, im};
+}
+
+[[nodiscard]] Complex snap_complex(Complex z) noexcept {
+    return Complex{snap_zero(z.real()), snap_zero(z.imag())};
+}
+
+[[nodiscard]] bool is_finite_complex(Complex z) noexcept {
+    return std::isfinite(z.real()) && std::isfinite(z.imag());
+}
+
+[[nodiscard]] bool is_real(Complex z) noexcept {
+    return std::fabs(z.imag()) < kZeroSnapEps;
+}
+
 [[nodiscard]] bool is_ascii_space(char ch) noexcept {
     return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r';
 }
 

@@ -85,30 +106,107 @@
 [[nodiscard]] bool is_ident_char(char ch) noexcept {
     return is_ident_start(ch) || is_ascii_digit(ch);
 }
 
-[[nodiscard]] Result<double> eval_pow(double base, double exp,
-                                      std::size_t col) {
-    if (base == 0.0) {
-        if (exp == 0.0) {
-            return Result<double>::ok(1.0);
+[[nodiscard]] double complex_arg(Complex z) noexcept {
+    const Complex norm = normalize_zero(z);
+    return std::atan2(norm.imag(), norm.real());
+}
+
+[[nodiscard]] Complex complex_ln_unchecked(Complex z) noexcept {
+    const Complex norm = normalize_zero(z);
+    return Complex{std::log(std::hypot(norm.real(), norm.imag())),
+                   std::atan2(norm.imag(), norm.real())};
+}
+
+[[nodiscard]] Result<Complex> complex_div(Complex a, Complex b,
+                                          std::size_t col) {
+    const double denom = b.real() * b.real() + b.imag() * b.imag();
+    if (denom == 0.0 || !std::isfinite(denom)) {
+        if (b.real() == 0.0 && b.imag() == 0.0) {
+            return Result<Complex>::err("division by zero", col);
         }
-        if (exp < 0.0) {
-            return Result<double>::err("zero cannot be raised to a negative power",
-                                       col);
+        // Smith's formula avoids overflow/underflow for extreme magnitudes.
+        const Complex q = a / b;
+        if (!is_finite_complex(q)) {
+            return Result<Complex>::err("non-finite result", col);
         }
-        return Result<double>::ok(0.0);
+        return Result<Complex>::ok(q);
     }
-    if (base < 0.0 && std::floor(exp) != exp) {
-        return Result<double>::err(
-            "negative base with non-integer exponent is undefined over reals",
-            col);
+    return Result<Complex>::ok(a / b);
+}
+
+[[nodiscard]] Result<Complex> complex_sqrt(Complex z, std::size_t col) {
+    const Complex res = std::sqrt(normalize_zero(z));
+    if (!is_finite_complex(res)) {
+        return Result<Complex>::err("non-finite result", col);
     }
-    const double val = std::pow(base, exp);
-    if (!std::isfinite(val)) {
-        return Result<double>::err("non-finite result", col);
+    return Result<Complex>::ok(res);
+}
+
+[[nodiscard]] Result<Complex> complex_exp(Complex z, std::size_t col) {
+    const Complex res = std::exp(z);
+    if (!is_finite_complex(res)) {
+        return Result<Complex>::err("non-finite result", col);
     }
-    return Result<double>::ok(val);
+    return Result<Complex>::ok(res);
+}
+
+[[nodiscard]] Result<Complex> complex_ln(Complex z, std::size_t col) {
+    if (z.real() == 0.0 && z.imag() == 0.0) {
+        return Result<Complex>::err("ln domain error: input is zero", col);
+    }
+    const Complex res = complex_ln_unchecked(z);
+    if (!is_finite_complex(res)) {
+        return Result<Complex>::err("non-finite result", col);
+    }
+    return Result<Complex>::ok(res);
+}
+
+[[nodiscard]] Result<Complex> complex_log10(Complex z, std::size_t col) {
+    if (z.real() == 0.0 && z.imag() == 0.0) {
+        return Result<Complex>::err("log10 domain error: input is zero", col);
+    }
+    constexpr double kLn10 = std::numbers::ln10;
+    const Complex res = complex_ln_unchecked(z) / kLn10;
+    if (!is_finite_complex(res)) {
+        return Result<Complex>::err("non-finite result", col);
+    }
+    return Result<Complex>::ok(res);
+}
+
+[[nodiscard]] Result<Complex> complex_pow(Complex base, Complex exp,
+                                          std::size_t col) {
+    if (base.real() == 0.0 && base.imag() == 0.0) {
+        if (exp.real() == 0.0 && exp.imag() == 0.0) {
+            return Result<Complex>::ok(Complex{1.0, 0.0});
+        }
+        if (exp.real() < 0.0) {
+            return Result<Complex>::err(
+                "zero cannot be raised to a negative power", col);
+        }
+        if (exp.real() == 0.0 && exp.imag() != 0.0) {
+            return Result<Complex>::err(
+                "zero cannot be raised to a purely imaginary power", col);
+        }
+        return Result<Complex>::ok(Complex{0.0, 0.0});
+    }
+    if (is_real(base) && is_real(exp)) {
+        const double b = base.real();
+        const double e = exp.real();
+        if (b >= 0.0 || std::floor(e) == e) {
+            const double real_val = std::pow(b, e);
+            if (!std::isfinite(real_val)) {
+                return Result<Complex>::err("non-finite result", col);
+            }
+            return Result<Complex>::ok(Complex{real_val, 0.0});
+        }
+    }
+    const Complex res = std::exp(exp * complex_ln_unchecked(base));
+    if (!is_finite_complex(res)) {
+        return Result<Complex>::err("non-finite result", col);
+    }
+    return Result<Complex>::ok(res);
 }
 
 class Lexer {
 public:

@@ -210,8 +308,15 @@
         const double value = std::strtod(raw.c_str(), &end_ptr);
         if (end_ptr != raw.c_str() + raw.size() || !std::isfinite(value)) {
             return Result<Token>::err("numeric literal out of range", col);
         }
+
+        // Imaginary literal: `3i`, `2.5i`, `1e2i`, without trailing ident chars.
+        if (pos_ < input_.size() && input_[pos_] == 'i' &&
+            (pos_ + 1 >= input_.size() || !is_ident_char(input_[pos_ + 1]))) {
+            ++pos_;
+            return Result<Token>::ok(Token{TokenKind::Imag, col, value, {}});
+        }
         return Result<Token>::ok(Token{TokenKind::Number, col, value, {}});
     }
 
     [[nodiscard]] Result<Token> scan_ident(std::size_t col) {

@@ -308,9 +413,8 @@
         }
         return Result<ExprPtr>::ok(std::move(node));
     }
 
-    // Unary binds looser than `^`, so `-2^2` parses as `-(2^2)`.
     [[nodiscard]] Result<ExprPtr> parse_unary() {
         if (current_.kind == TokenKind::Plus ||
             current_.kind == TokenKind::Minus) {
             const TokenKind op = current_.kind;

@@ -337,9 +441,8 @@
             const std::size_t col = current_.col;
             if (auto err = advance()) {
                 return Result<ExprPtr>::err(err->message, err->col);
             }
-            // Right-associative; allows signed exponent like `2^-3`.
             auto exp = parse_unary();
             if (!exp.is_ok()) {
                 return exp;
             }

@@ -350,16 +453,19 @@
         return base;
     }
 
     [[nodiscard]] Result<ExprPtr> parse_primary() {
-        if (current_.kind == TokenKind::Number) {
-            const double val = current_.number;
+        if (current_.kind == TokenKind::Number ||
+            current_.kind == TokenKind::Imag) {
+            const Complex val = (current_.kind == TokenKind::Imag)
+                                    ? Complex{0.0, current_.number}
+                                    : Complex{current_.number, 0.0};
             const std::size_t col = current_.col;
             if (auto err = advance()) {
                 return Result<ExprPtr>::err(err->message, err->col);
             }
             return Result<ExprPtr>::ok(
-                std::make_unique<Expr>(Expr{col, NumberExpr{val}}));
+                std::make_unique<Expr>(Expr{col, ValueExpr{val}}));
         }
         if (current_.kind == TokenKind::Ident) {
             std::string name = std::move(current_.ident);
             const std::size_t col = current_.col;

@@ -424,23 +530,33 @@
     Lexer lexer_;
     Token current_;
 };
 
-[[nodiscard]] std::optional<double> lookup_constant(std::string_view name) {
-    static const std::unordered_map<std::string_view, double> kConstants = {
-        {"pi", std::numbers::pi},
-        {"e", std::numbers::e},
-        {"tau", 2.0 * std::numbers::pi},
+[[nodiscard]] std::optional<Complex> lookup_constant(std::string_view name) {
+    static const std::unordered_map<std::string_view, Complex> kConstants = {
+        {"pi", Complex{std::numbers::pi, 0.0}},
+        {"e", Complex{std::numbers::e, 0.0}},
+        {"tau", Complex{2.0 * std::numbers::pi, 0.0}},
+        {"i", Complex{0.0, 1.0}},
     };
     const auto it = kConstants.find(name);
     if (it == kConstants.end()) {
         return std::nullopt;
     }
     return it->second;
 }
 
-[[nodiscard]] Result<double> eval_call(const CallExpr& call, std::size_t col,
-                                       const std::vector<double>& args) {
+[[nodiscard]] Result<double> require_real(Complex z, std::string_view context,
+                                          std::size_t col) {
+    if (!is_real(z)) {
+        return Result<double>::err(
+            std::string(context) + " requires real arguments", col);
+    }
+    return Result<double>::ok(z.real());
+}
+
+[[nodiscard]] Result<Complex> eval_call(const CallExpr& call, std::size_t col,
+                                        const std::vector<Complex>& args) {
     const std::string_view name = call.callee;
     auto check_arity = [&](std::size_t expected) -> std::optional<Diagnostic> {
         if (args.size() != expected) {
             return Diagnostic{

@@ -453,107 +569,119 @@
     };
 
     if (name == "sqrt") {
         if (auto err = check_arity(1)) {
-            return Result<double>::err(err->message, err->col);
+            return Result<Complex>::err(err->message, err->col);
         }
-        if (args[0] < 0.0) {
-            return Result<double>::err("sqrt domain error: negative input",
-                                       col);
-        }
-        return Result<double>::ok(std::sqrt(args[0]));
+        return complex_sqrt(args[0], col);
     }
     if (name == "abs") {
         if (auto err = check_arity(1)) {
-            return Result<double>::err(err->message, err->col);
+            return Result<Complex>::err(err->message, err->col);
         }
-        return Result<double>::ok(std::fabs(args[0]));
+        return Result<Complex>::ok(
+            Complex{std::hypot(args[0].real(), args[0].imag()), 0.0});
     }
-    if (name == "floor") {
+    if (name == "floor" || name == "ceil" || name == "round") {
         if (auto err = check_arity(1)) {
-            return Result<double>::err(err->message, err->col);
+            return Result<Complex>::err(err->message, err->col);
         }
-        return Result<double>::ok(std::floor(args[0]));
-    }
-    if (name == "ceil") {
-        if (auto err = check_arity(1)) {
-            return Result<double>::err(err->message, err->col);
+        auto real_arg = require_real(args[0], name, col);
+        if (!real_arg.is_ok()) {
+            return Result<Complex>::err(real_arg.error().message, col);
         }
-        return Result<double>::ok(std::ceil(args[0]));
-    }
-    if (name == "round") {
-        if (auto err = check_arity(1)) {
-            return Result<double>::err(err->message, err->col);
-        }
-        return Result<double>::ok(std::round(args[0]));
+        const double val = (name == "floor")  ? std::floor(real_arg.value())
+                           : (name == "ceil") ? std::ceil(real_arg.value())
+                                              : std::round(real_arg.value());
+        return Result<Complex>::ok(Complex{val, 0.0});
     }
     if (name == "ln") {
         if (auto err = check_arity(1)) {
-            return Result<double>::err(err->message, err->col);
+            return Result<Complex>::err(err->message, err->col);
         }
-        if (args[0] <= 0.0) {
-            return Result<double>::err("ln domain error: input must be > 0",
-                                       col);
-        }
-        return Result<double>::ok(std::log(args[0]));
+        return complex_ln(args[0], col);
     }
     if (name == "log10") {
         if (auto err = check_arity(1)) {
-            return Result<double>::err(err->message, err->col);
+            return Result<Complex>::err(err->message, err->col);
         }
-        if (args[0] <= 0.0) {
-            return Result<double>::err("log10 domain error: input must be > 0",
-                                       col);
-        }
-        return Result<double>::ok(std::log10(args[0]));
+        return complex_log10(args[0], col);
     }
     if (name == "exp") {
         if (auto err = check_arity(1)) {
-            return Result<double>::err(err->message, err->col);
+            return Result<Complex>::err(err->message, err->col);
         }
-        return Result<double>::ok(std::exp(args[0]));
+        return complex_exp(args[0], col);
     }
-    if (name == "min") {
-        if (auto err = check_arity(2)) {
-            return Result<double>::err(err->message, err->col);
+    if (name == "conj") {
+        if (auto err = check_arity(1)) {
+            return Result<Complex>::err(err->message, err->col);
         }
-        return Result<double>::ok(std::fmin(args[0], args[1]));
+        return Result<Complex>::ok(std::conj(args[0]));
     }
-    if (name == "max") {
-        if (auto err = check_arity(2)) {
-            return Result<double>::err(err->message, err->col);
+    if (name == "re") {
+        if (auto err = check_arity(1)) {
+            return Result<Complex>::err(err->message, err->col);
         }
-        return Result<double>::ok(std::fmax(args[0], args[1]));
+        return Result<Complex>::ok(Complex{args[0].real(), 0.0});
+    }
+    if (name == "im") {
+        if (auto err = check_arity(1)) {
+            return Result<Complex>::err(err->message, err->col);
+        }
+        return Result<Complex>::ok(Complex{args[0].imag(), 0.0});
+    }
+    if (name == "arg") {
+        if (auto err = check_arity(1)) {
+            return Result<Complex>::err(err->message, err->col);
+        }
+        return Result<Complex>::ok(Complex{complex_arg(args[0]), 0.0});
+    }
+    if (name == "min" || name == "max") {
+        if (auto err = check_arity(2)) {
+            return Result<Complex>::err(err->message, err->col);
+        }
+        auto a = require_real(args[0], name, col);
+        if (!a.is_ok()) {
+            return Result<Complex>::err(a.error().message, col);
+        }
+        auto b = require_real(args[1], name, col);
+        if (!b.is_ok()) {
+            return Result<Complex>::err(b.error().message, col);
+        }
+        const double val = (name == "min") ? std::fmin(a.value(), b.value())
+                                           : std::fmax(a.value(), b.value());
+        return Result<Complex>::ok(Complex{val, 0.0});
     }
     if (name == "pow") {
         if (auto err = check_arity(2)) {
-            return Result<double>::err(err->message, err->col);
+            return Result<Complex>::err(err->message, err->col);
         }
-        return eval_pow(args[0], args[1], col);
+        return complex_pow(args[0], args[1], col);
     }
 
-    return Result<double>::err("unknown function '" + call.callee + "'", col);
+    return Result<Complex>::err("unknown function '" + call.callee + "'", col);
 }
 
-[[nodiscard]] Result<double> eval_expr(const Expr& expr) {
+[[nodiscard]] Result<Complex> eval_expr(const Expr& expr) {
     const std::size_t col = expr.col;
-    Result<double> result = std::visit(
-        [&](const auto& node) -> Result<double> {
+    Result<Complex> result = std::visit(
+        [&](const auto& node) -> Result<Complex> {
             using T = std::decay_t<decltype(node)>;
-            if constexpr (std::is_same_v<T, NumberExpr>) {
-                return Result<double>::ok(node.value);
+            if constexpr (std::is_same_v<T, ValueExpr>) {
+                return Result<Complex>::ok(node.value);
             } else if constexpr (std::is_same_v<T, IdentExpr>) {
                 if (auto val = lookup_constant(node.name)) {
-                    return Result<double>::ok(*val);
+                    return Result<Complex>::ok(*val);
                 }
-                return Result<double>::err(
+                return Result<Complex>::err(
                     "unknown identifier '" + node.name + "'", col);
             } else if constexpr (std::is_same_v<T, UnaryExpr>) {
                 auto val = eval_expr(*node.operand);
                 if (!val.is_ok()) {
                     return val;
                 }
-                return Result<double>::ok(
+                return Result<Complex>::ok(
                     node.op == TokenKind::Minus ? -val.value() : val.value());
             } else if constexpr (std::is_same_v<T, BinaryExpr>) {
                 auto lhs = eval_expr(*node.lhs);
                 if (!lhs.is_ok()) {

@@ -564,32 +692,38 @@
                     return rhs;
                 }
                 switch (node.op) {
                     case TokenKind::Plus:
-                        return Result<double>::ok(lhs.value() + rhs.value());
+                        return Result<Complex>::ok(lhs.value() + rhs.value());
                     case TokenKind::Minus:
-                        return Result<double>::ok(lhs.value() - rhs.value());
+                        return Result<Complex>::ok(lhs.value() - rhs.value());
                     case TokenKind::Star:
-                        return Result<double>::ok(lhs.value() * rhs.value());
+                        return Result<Complex>::ok(lhs.value() * rhs.value());
                     case TokenKind::Slash:
-                        if (rhs.value() == 0.0) {
-                            return Result<double>::err("division by zero", col);
+                        return complex_div(lhs.value(), rhs.value(), col);
+                    case TokenKind::Percent: {
+                        auto a = require_real(lhs.value(), "modulo", col);
+                        if (!a.is_ok()) {
+                            return Result<Complex>::err(a.error().message, col);
                         }
-                        return Result<double>::ok(lhs.value() / rhs.value());
-                    case TokenKind::Percent:
-                        if (rhs.value() == 0.0) {
-                            return Result<double>::err("modulo by zero", col);
+                        auto b = require_real(rhs.value(), "modulo", col);
+                        if (!b.is_ok()) {
+                            return Result<Complex>::err(b.error().message, col);
                         }
-                        return Result<double>::ok(
-                            std::fmod(lhs.value(), rhs.value()));
+                        if (b.value() == 0.0) {
+                            return Result<Complex>::err("modulo by zero", col);
+                        }
+                        return Result<Complex>::ok(
+                            Complex{std::fmod(a.value(), b.value()), 0.0});
+                    }
                     case TokenKind::Caret:
-                        return eval_pow(lhs.value(), rhs.value(), col);
+                        return complex_pow(lhs.value(), rhs.value(), col);
                     default:
-                        return Result<double>::err("invalid binary operator",
-                                                   col);
+                        return Result<Complex>::err("invalid binary operator",
+                                                    col);
                 }
             } else {
-                std::vector<double> vals;
+                std::vector<Complex> vals;
                 vals.reserve(node.args.size());
                 for (const auto& arg : node.args) {
                     auto evaluated = eval_expr(*arg);
                     if (!evaluated.is_ok()) {

@@ -601,10 +735,10 @@
             }
         },
         expr.node);
 
-    if (result.is_ok() && !std::isfinite(result.value())) {
-        return Result<double>::err("non-finite result", col);
+    if (result.is_ok() && !is_finite_complex(result.value())) {
+        return Result<Complex>::err("non-finite result", col);
     }
     return result;
 }
 

@@ -628,19 +762,19 @@
     }
     return "error: " + diag.message;
 }
 
-Result<double> evaluate(std::string_view expr) {
+Result<Complex> evaluate(std::string_view expr) {
     Parser parser(expr);
     auto ast = parser.parse();
     if (!ast.is_ok()) {
-        return Result<double>::err(ast.error().message, ast.error().col);
+        return Result<Complex>::err(ast.error().message, ast.error().col);
     }
     auto val = eval_expr(*ast.value());
     if (!val.is_ok()) {
         return val;
     }
-    return Result<double>::ok(snap_zero(val.value()));
+    return Result<Complex>::ok(snap_complex(val.value()));
 }
 
 Result<std::string> format_real(double value, int precision) {
     if (!std::isfinite(value)) {

@@ -689,5 +823,47 @@
     out.append(exp_part);
     return Result<std::string>::ok(std::move(out));
 }
 
+Result<std::string> format_complex(Complex value, int precision) {
+    if (!is_finite_complex(value)) {
+        return Result<std::string>::err("non-finite result");
+    }
+    const double re = snap_zero(value.real());
+    const double im = snap_zero(value.imag());
+    if (im == 0.0) {
+        return format_real(re, precision);
+    }
+    if (re == 0.0) {
+        if (std::fabs(im - 1.0) < kZeroSnapEps) {
+            return Result<std::string>::ok("i");
+        }
+        if (std::fabs(im + 1.0) < kZeroSnapEps) {
+            return Result<std::string>::ok("-i");
+        }
+        auto im_str = format_real(im, precision);
+        if (!im_str.is_ok()) {
+            return im_str;
+        }
+        return Result<std::string>::ok(im_str.value() + "i");
+    }
+
+    auto re_str = format_real(re, precision);
+    if (!re_str.is_ok()) {
+        return re_str;
+    }
+    const double abs_im = std::fabs(im);
+    std::string im_part;
+    if (std::fabs(abs_im - 1.0) < kZeroSnapEps) {
+        im_part = "i";
+    } else {
+        auto im_str = format_real(abs_im, precision);
+        if (!im_str.is_ok()) {
+            return im_str;
+        }
+        im_part = im_str.value() + "i";
+    }
+    const char* sign = (im > 0.0) ? " + " : " - ";
+    return Result<std::string>::ok(re_str.value() + sign + im_part);
+}
+
 }  // namespace calcus
```

</details>

<details open>
<summary><b>cpp/src/calcus.hpp</b> <code>(1.6kB +164B: -1 +6)</code></summary>

```diff
@@ -1,6 +1,7 @@
 #pragma once
 
+#include <complex>
 #include <cstddef>
 #include <optional>
 #include <string>
 #include <string_view>

@@ -8,8 +9,10 @@
 #include <variant>
 
 namespace calcus {
 
+using Complex = std::complex<double>;
+
 inline constexpr double kZeroSnapEps = 1e-12;
 inline constexpr double kFixedMinAbs = 1e-6;
 inline constexpr double kFixedMaxAbs = 1e12;
 inline constexpr int kDefaultPrecision = 9;

@@ -45,9 +48,11 @@
     std::variant<T, Diagnostic> data_;
 };
 
 [[nodiscard]] std::string format_diagnostic(const Diagnostic& diag);
-[[nodiscard]] Result<double> evaluate(std::string_view expr);
+[[nodiscard]] Result<Complex> evaluate(std::string_view expr);
 [[nodiscard]] Result<std::string> format_real(
     double value, int precision = kDefaultPrecision);
+[[nodiscard]] Result<std::string> format_complex(
+    Complex value, int precision = kDefaultPrecision);
 
 }  // namespace calcus
```

</details>

<details open>
<summary><b>cpp/src/main.cpp</b> <code>(1.4kB +3B: -1 +1)</code></summary>

```diff
@@ -47,9 +47,9 @@
         std::cerr << calcus::format_diagnostic(eval_res.error()) << '\n';
         return 1;
     }
 
-    const auto fmt_res = calcus::format_real(eval_res.value());
+    const auto fmt_res = calcus::format_complex(eval_res.value());
     if (!fmt_res.is_ok()) {
         std::cerr << calcus::format_diagnostic(fmt_res.error()) << '\n';
         return 1;
     }
```

</details>

<details open>
<summary><b>cpp/tests/test_calcus.cpp</b> <code>(7kB +1.5kB: -15 +54)</code></summary>

```diff
@@ -3,8 +3,9 @@
 #include <cmath>
 #include <cstdlib>
 #include <iostream>
 #include <limits>
+#include <numbers>
 #include <string>
 
 namespace {
 

@@ -26,8 +27,18 @@
         ++g_failures;
     }
 }
 
+void expect_cfmt(calcus::Complex value, const std::string& expected,
+                 int precision = 9) {
+    const auto res = calcus::format_complex(value, precision);
+    if (!res.is_ok() || res.value() != expected) {
+        std::cerr << "FAIL: format_complex expected '" << expected << "' got '"
+                  << (res.is_ok() ? res.value() : res.error().message) << "'\n";
+        ++g_failures;
+    }
+}
+
 void test_format_edges() {
     expect_fmt(-0.0, "0");
     expect_fmt(5e-13, "0");
     expect_fmt(-5e-13, "0");

@@ -41,14 +52,23 @@
     expect_fmt(-0.0000001, "-1e-7");
     expect_fmt(1.500, "1.5", 3);
     expect_fmt(-0.001, "0", 2);
 
+    expect_cfmt({-0.0, -0.0}, "0");
+    expect_cfmt({0.0, 1.0}, "i");
+    expect_cfmt({0.0, -1.0}, "-i");
+    expect_cfmt({0.0, 2.5}, "2.5i");
+    expect_cfmt({1.0, 1.0}, "1 + i");
+    expect_cfmt({1.0, -1.0}, "1 - i");
+    expect_cfmt({3.0, -4.0}, "3 - 4i");
+    expect_cfmt({2.0, 5e-13}, "2");
+
     const auto nan_res =
         calcus::format_real(std::numeric_limits<double>::quiet_NaN());
     expect(!nan_res.is_ok(), "NaN formatting must error");
     const auto inf_res =
-        calcus::format_real(std::numeric_limits<double>::infinity());
-    expect(!inf_res.is_ok(), "Inf formatting must error");
+        calcus::format_complex({std::numeric_limits<double>::infinity(), 0.0});
+    expect(!inf_res.is_ok(), "Inf complex formatting must error");
 }
 
 void test_eval_edges() {
     const auto empty = calcus::evaluate("   \t\r\n");

@@ -85,23 +105,23 @@
     expect(!mod_zero.is_ok() && mod_zero.error().col == 3,
            "modulo by zero reports operator column");
 
     const auto mod_val = calcus::evaluate("-7.5 % 2");
-    expect(mod_val.is_ok() && std::fabs(mod_val.value() - (-1.5)) < 1e-12,
+    expect(mod_val.is_ok() && std::fabs(mod_val.value().real() - (-1.5)) < 1e-12,
            "negative floating-point remainder matches fmod");
 
     const auto div_overflow = calcus::evaluate("1e308 / 1e-10");
     expect(!div_overflow.is_ok(), "overflow division must error");
 
-    const auto diag_no_col = calcus::format_diagnostic(
-        calcus::Diagnostic{"boom", std::nullopt});
+    const auto diag_no_col =
+        calcus::format_diagnostic(calcus::Diagnostic{"boom", std::nullopt});
     expect(diag_no_col == "error: boom", "diagnostic without column");
-    const auto diag_col = calcus::format_diagnostic(
-        calcus::Diagnostic{"boom", 4});
+    const auto diag_col =
+        calcus::format_diagnostic(calcus::Diagnostic{"boom", 4});
     expect(diag_col == "error[col 4]: boom", "diagnostic with column");
 
     const auto sci = calcus::evaluate("1e2 + 2.5e-1 - .5");
-    expect(sci.is_ok() && std::fabs(sci.value() - 99.75) < 1e-12,
+    expect(sci.is_ok() && std::fabs(sci.value().real() - 99.75) < 1e-12,
            "scientific + leading-dot literal evaluation");
 
     const auto unknown_id = calcus::evaluate("foo + 1");
     expect(!unknown_id.is_ok() && unknown_id.error().col == 1,

@@ -113,24 +133,43 @@
     const auto arity_empty = calcus::evaluate("min()");
     expect(!arity_empty.is_ok(), "zero args to min must error");
 
     const auto zero_pow_zero = calcus::evaluate("0^0");
-    expect(zero_pow_zero.is_ok() && zero_pow_zero.value() == 1.0, "0^0 == 1");
+    expect(zero_pow_zero.is_ok() && zero_pow_zero.value().real() == 1.0,
+           "0^0 == 1");
     const auto zero_pow_neg = calcus::evaluate("0^-2");
     expect(!zero_pow_neg.is_ok(), "0^-2 must error");
+    const auto zero_pow_imag = calcus::evaluate("0^i");
+    expect(!zero_pow_imag.is_ok(), "0^i must error");
     const auto neg_pow_int = calcus::evaluate("(-2)^3");
-    expect(neg_pow_int.is_ok() && neg_pow_int.value() == -8.0, "(-2)^3 == -8");
-    const auto neg_pow_frac = calcus::evaluate("(-2)^0.5");
-    expect(!neg_pow_frac.is_ok(), "(-2)^0.5 must error in stage 3");
+    expect(neg_pow_int.is_ok() && neg_pow_int.value().real() == -8.0,
+           "(-2)^3 == -8");
     const auto log_zero = calcus::evaluate("ln(0)");
     expect(!log_zero.is_ok(), "ln(0) must error");
-    const auto log10_neg = calcus::evaluate("log10(-1)");
-    expect(!log10_neg.is_ok(), "log10(-1) must error");
+    const auto log10_zero = calcus::evaluate("log10(0)");
+    expect(!log10_zero.is_ok(), "log10(0) must error");
+    const auto arg_neg1 = calcus::evaluate("arg(-1)");
+    expect(arg_neg1.is_ok() &&
+               std::fabs(arg_neg1.value().real() - std::numbers::pi) < 1e-12,
+           "arg(-1) == +pi");
+    const auto ln_neg1 = calcus::evaluate("ln(-1)");
+    expect(ln_neg1.is_ok() &&
+               std::fabs(ln_neg1.value().imag() - std::numbers::pi) < 1e-12,
+           "ln(-1) == +pi*i");
     const auto round_half = calcus::evaluate("round(-2.5)");
-    expect(round_half.is_ok() && round_half.value() == -3.0,
+    expect(round_half.is_ok() && round_half.value().real() == -3.0,
            "round(-2.5) half away from zero");
     const auto exp_ovf = calcus::evaluate("exp(1000)");
     expect(!exp_ovf.is_ok(), "exp overflow must error");
+
+    expect(!calcus::evaluate("floor(1+i)").is_ok(),
+           "floor rejects non-real input");
+    expect(!calcus::evaluate("min(1, 2i)").is_ok(),
+           "min rejects non-real input");
+    expect(!calcus::evaluate("i % 2").is_ok(),
+           "modulo rejects non-real input");
+    expect(!calcus::evaluate("3in").is_ok(),
+           "3in is not parsed as imaginary literal 3i + n");
 }
 
 }  // namespace
 
```

</details>
