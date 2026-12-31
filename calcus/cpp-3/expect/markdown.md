### Diff Summary

**4 files changed**: **-70** deletions, **+435** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `cpp/Makefile` | `0.8kB` | -1 | +1 |
| `cpp/README.md` | `316B +48B` | -2 | +3 |
| `cpp/src/calcus.cpp` | `23kB +12kB` | -67 | +403 |
| `cpp/tests/test_calcus.cpp` | `5kB +1.5kB` | -0 | +28 |

<details open>
<summary><b>cpp/Makefile</b> <code>(0.8kB: -1 +1)</code></summary>

```diff
@@ -24,9 +24,9 @@
 unit: $(TEST_BIN)
 	./$(TEST_BIN)
 
 acceptance: $(BIN)
-	python3 ../harness/run_acceptance.py --stage 2 -- ./$(BIN)
+	python3 ../harness/run_acceptance.py --stage 3 -- ./$(BIN)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>cpp/README.md</b> <code>(316B +48B: -2 +3)</code></summary>

```diff
@@ -8,6 +8,7 @@
 make
 make test
 ```
 
-Stage: **2** — Recursive-descent precedence layers (`+`, `-`, `*`, `/`, `%`,
-parentheses) with 1-based byte-column diagnostics.
+Stage: **3** — AST evaluation (`std::variant`), right-associative
+exponentiation (`^`), constants (`pi`, `e`, `tau`), and real math functions
+with arity and domain validation.
```

</details>

<details open>
<summary><b>cpp/src/calcus.cpp</b> <code>(23kB +12kB: -67 +403)</code></summary>

```diff
@@ -2,29 +2,69 @@
 
 #include <cmath>
 #include <cstdio>
 #include <cstdlib>
+#include <memory>
+#include <numbers>
 #include <string>
+#include <unordered_map>
+#include <vector>
 
 namespace calcus {
 namespace {
 
 enum class TokenKind {
     Eof,
     Number,
+    Ident,
     Plus,
     Minus,
     Star,
     Slash,
     Percent,
+    Caret,
+    Comma,
     LParen,
     RParen,
 };
 
 struct Token {
     TokenKind kind = TokenKind::Eof;
     std::size_t col = 1;
     double number = 0.0;
+    std::string ident;
+};
+
+struct Expr;
+using ExprPtr = std::unique_ptr<Expr>;
+
+struct NumberExpr {
+    double value = 0.0;
+};
+
+struct IdentExpr {
+    std::string name;
+};
+
+struct UnaryExpr {
+    TokenKind op = TokenKind::Plus;
+    ExprPtr operand;
+};
+
+struct BinaryExpr {
+    TokenKind op = TokenKind::Plus;
+    ExprPtr lhs;
+    ExprPtr rhs;
+};
+
+struct CallExpr {
+    std::string callee;
+    std::vector<ExprPtr> args;
+};
+
+struct Expr {
+    std::size_t col = 1;
+    std::variant<NumberExpr, IdentExpr, UnaryExpr, BinaryExpr, CallExpr> node;
 };
 
 [[nodiscard]] double snap_zero(double value) noexcept {
     return std::fabs(value) < kZeroSnapEps ? 0.0 : value;

@@ -37,8 +77,40 @@
 [[nodiscard]] bool is_ascii_digit(char ch) noexcept {
     return ch >= '0' && ch <= '9';
 }
 
+[[nodiscard]] bool is_ident_start(char ch) noexcept {
+    return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || ch == '_';
+}
+
+[[nodiscard]] bool is_ident_char(char ch) noexcept {
+    return is_ident_start(ch) || is_ascii_digit(ch);
+}
+
+[[nodiscard]] Result<double> eval_pow(double base, double exp,
+                                      std::size_t col) {
+    if (base == 0.0) {
+        if (exp == 0.0) {
+            return Result<double>::ok(1.0);
+        }
+        if (exp < 0.0) {
+            return Result<double>::err("zero cannot be raised to a negative power",
+                                       col);
+        }
+        return Result<double>::ok(0.0);
+    }
+    if (base < 0.0 && std::floor(exp) != exp) {
+        return Result<double>::err(
+            "negative base with non-integer exponent is undefined over reals",
+            col);
+    }
+    const double val = std::pow(base, exp);
+    if (!std::isfinite(val)) {
+        return Result<double>::err("non-finite result", col);
+    }
+    return Result<double>::ok(val);
+}
+
 class Lexer {
 public:
     explicit Lexer(std::string_view input) : input_(input) {}
 

@@ -47,41 +119,53 @@
             ++pos_;
         }
         const std::size_t col = pos_ + 1;
         if (pos_ >= input_.size()) {
-            return Result<Token>::ok(Token{TokenKind::Eof, col, 0.0});
+            return Result<Token>::ok(Token{TokenKind::Eof, col, 0.0, {}});
         }
 
         const char ch = input_[pos_];
         switch (ch) {
             case '+':
                 ++pos_;
-                return Result<Token>::ok(Token{TokenKind::Plus, col, 0.0});
+                return Result<Token>::ok(Token{TokenKind::Plus, col, 0.0, {}});
             case '-':
                 ++pos_;
-                return Result<Token>::ok(Token{TokenKind::Minus, col, 0.0});
+                return Result<Token>::ok(Token{TokenKind::Minus, col, 0.0, {}});
             case '*':
                 ++pos_;
-                return Result<Token>::ok(Token{TokenKind::Star, col, 0.0});
+                return Result<Token>::ok(Token{TokenKind::Star, col, 0.0, {}});
             case '/':
                 ++pos_;
-                return Result<Token>::ok(Token{TokenKind::Slash, col, 0.0});
+                return Result<Token>::ok(Token{TokenKind::Slash, col, 0.0, {}});
             case '%':
                 ++pos_;
-                return Result<Token>::ok(Token{TokenKind::Percent, col, 0.0});
+                return Result<Token>::ok(
+                    Token{TokenKind::Percent, col, 0.0, {}});
+            case '^':
+                ++pos_;
+                return Result<Token>::ok(Token{TokenKind::Caret, col, 0.0, {}});
+            case ',':
+                ++pos_;
+                return Result<Token>::ok(Token{TokenKind::Comma, col, 0.0, {}});
             case '(':
                 ++pos_;
-                return Result<Token>::ok(Token{TokenKind::LParen, col, 0.0});
+                return Result<Token>::ok(
+                    Token{TokenKind::LParen, col, 0.0, {}});
             case ')':
                 ++pos_;
-                return Result<Token>::ok(Token{TokenKind::RParen, col, 0.0});
+                return Result<Token>::ok(
+                    Token{TokenKind::RParen, col, 0.0, {}});
             default:
                 break;
         }
 
         if (is_ascii_digit(ch) || ch == '.') {
             return scan_number(col);
         }
+        if (is_ident_start(ch)) {
+            return scan_ident(col);
+        }
         return Result<Token>::err(
             std::string("unexpected character '") + ch + "'", col);
     }
 

@@ -126,9 +210,19 @@
         const double value = std::strtod(raw.c_str(), &end_ptr);
         if (end_ptr != raw.c_str() + raw.size() || !std::isfinite(value)) {
             return Result<Token>::err("numeric literal out of range", col);
         }
-        return Result<Token>::ok(Token{TokenKind::Number, col, value});
+        return Result<Token>::ok(Token{TokenKind::Number, col, value, {}});
+    }
+
+    [[nodiscard]] Result<Token> scan_ident(std::size_t col) {
+        const std::size_t start = pos_;
+        while (pos_ < input_.size() && is_ident_char(input_[pos_])) {
+            ++pos_;
+        }
+        return Result<Token>::ok(Token{
+            TokenKind::Ident, col, 0.0,
+            std::string(input_.substr(start, pos_ - start))});
     }
 
     std::string_view input_;
     std::size_t pos_ = 0;

@@ -137,150 +231,384 @@
 class Parser {
 public:
     explicit Parser(std::string_view input) : lexer_(input) {}
 
-    [[nodiscard]] Result<double> parse() {
-        auto err = advance();
-        if (err.has_value()) {
-            return Result<double>::err(err->message, err->col);
+    [[nodiscard]] Result<ExprPtr> parse() {
+        if (auto err = advance()) {
+            return Result<ExprPtr>::err(err->message, err->col);
         }
         if (current_.kind == TokenKind::Eof) {
-            return Result<double>::err("empty expression", current_.col);
+            return Result<ExprPtr>::err("empty expression", current_.col);
         }
-        auto value = parse_expr();
-        if (!value.is_ok()) {
-            return value;
+        auto expr = parse_expr();
+        if (!expr.is_ok()) {
+            return expr;
         }
         if (current_.kind != TokenKind::Eof) {
-            return Result<double>::err("unexpected trailing token",
-                                       current_.col);
+            return Result<ExprPtr>::err("unexpected trailing token",
+                                        current_.col);
         }
-        if (!std::isfinite(value.value())) {
-            return Result<double>::err("non-finite result");
-        }
-        return Result<double>::ok(snap_zero(value.value()));
+        return expr;
     }
 
 private:
     std::optional<Diagnostic> advance() {
         auto next = lexer_.next();
         if (!next.is_ok()) {
             return next.error();
         }
-        current_ = next.value();
+        current_ = std::move(next.value());
         return std::nullopt;
     }
 
-    [[nodiscard]] Result<double> parse_expr() {
+    [[nodiscard]] Result<ExprPtr> parse_expr() {
         auto lhs = parse_term();
         if (!lhs.is_ok()) {
             return lhs;
         }
-        double acc = lhs.value();
+        ExprPtr node = std::move(lhs.value());
         while (current_.kind == TokenKind::Plus ||
                current_.kind == TokenKind::Minus) {
-            const Token op = current_;
+            const TokenKind op = current_.kind;
+            const std::size_t col = current_.col;
             if (auto err = advance()) {
-                return Result<double>::err(err->message, err->col);
+                return Result<ExprPtr>::err(err->message, err->col);
             }
             auto rhs = parse_term();
             if (!rhs.is_ok()) {
                 return rhs;
             }
-            acc = (op.kind == TokenKind::Plus) ? (acc + rhs.value())
-                                               : (acc - rhs.value());
-            if (!std::isfinite(acc)) {
-                return Result<double>::err("non-finite result", op.col);
-            }
+            node = std::make_unique<Expr>(
+                Expr{col, BinaryExpr{op, std::move(node),
+                                     std::move(rhs.value())}});
         }
-        return Result<double>::ok(acc);
+        return Result<ExprPtr>::ok(std::move(node));
     }
 
-    [[nodiscard]] Result<double> parse_term() {
+    [[nodiscard]] Result<ExprPtr> parse_term() {
         auto lhs = parse_unary();
         if (!lhs.is_ok()) {
             return lhs;
         }
-        double acc = lhs.value();
+        ExprPtr node = std::move(lhs.value());
         while (current_.kind == TokenKind::Star ||
                current_.kind == TokenKind::Slash ||
                current_.kind == TokenKind::Percent) {
-            const Token op = current_;
+            const TokenKind op = current_.kind;
+            const std::size_t col = current_.col;
             if (auto err = advance()) {
-                return Result<double>::err(err->message, err->col);
+                return Result<ExprPtr>::err(err->message, err->col);
             }
             auto rhs = parse_unary();
             if (!rhs.is_ok()) {
                 return rhs;
             }
-            if (op.kind == TokenKind::Star) {
-                acc *= rhs.value();
-            } else if (op.kind == TokenKind::Slash) {
-                if (rhs.value() == 0.0) {
-                    return Result<double>::err("division by zero", op.col);
-                }
-                acc /= rhs.value();
-            } else {
-                if (rhs.value() == 0.0) {
-                    return Result<double>::err("modulo by zero", op.col);
-                }
-                acc = std::fmod(acc, rhs.value());
-            }
-            if (!std::isfinite(acc)) {
-                return Result<double>::err("non-finite result", op.col);
-            }
+            node = std::make_unique<Expr>(
+                Expr{col, BinaryExpr{op, std::move(node),
+                                     std::move(rhs.value())}});
         }
-        return Result<double>::ok(acc);
+        return Result<ExprPtr>::ok(std::move(node));
     }
 
-    [[nodiscard]] Result<double> parse_unary() {
+    // Unary binds looser than `^`, so `-2^2` parses as `-(2^2)`.
+    [[nodiscard]] Result<ExprPtr> parse_unary() {
         if (current_.kind == TokenKind::Plus ||
             current_.kind == TokenKind::Minus) {
-            const bool neg = (current_.kind == TokenKind::Minus);
+            const TokenKind op = current_.kind;
+            const std::size_t col = current_.col;
             if (auto err = advance()) {
-                return Result<double>::err(err->message, err->col);
+                return Result<ExprPtr>::err(err->message, err->col);
             }
             auto operand = parse_unary();
             if (!operand.is_ok()) {
                 return operand;
             }
-            return Result<double>::ok(neg ? -operand.value() : operand.value());
+            return Result<ExprPtr>::ok(std::make_unique<Expr>(
+                Expr{col, UnaryExpr{op, std::move(operand.value())}}));
         }
-        return parse_primary();
+        return parse_power();
     }
 
-    [[nodiscard]] Result<double> parse_primary() {
+    [[nodiscard]] Result<ExprPtr> parse_power() {
+        auto base = parse_primary();
+        if (!base.is_ok()) {
+            return base;
+        }
+        if (current_.kind == TokenKind::Caret) {
+            const std::size_t col = current_.col;
+            if (auto err = advance()) {
+                return Result<ExprPtr>::err(err->message, err->col);
+            }
+            // Right-associative; allows signed exponent like `2^-3`.
+            auto exp = parse_unary();
+            if (!exp.is_ok()) {
+                return exp;
+            }
+            return Result<ExprPtr>::ok(std::make_unique<Expr>(
+                Expr{col, BinaryExpr{TokenKind::Caret, std::move(base.value()),
+                                     std::move(exp.value())}}));
+        }
+        return base;
+    }
+
+    [[nodiscard]] Result<ExprPtr> parse_primary() {
         if (current_.kind == TokenKind::Number) {
             const double val = current_.number;
+            const std::size_t col = current_.col;
             if (auto err = advance()) {
-                return Result<double>::err(err->message, err->col);
+                return Result<ExprPtr>::err(err->message, err->col);
             }
-            return Result<double>::ok(val);
+            return Result<ExprPtr>::ok(
+                std::make_unique<Expr>(Expr{col, NumberExpr{val}}));
+        }
+        if (current_.kind == TokenKind::Ident) {
+            std::string name = std::move(current_.ident);
+            const std::size_t col = current_.col;
+            if (auto err = advance()) {
+                return Result<ExprPtr>::err(err->message, err->col);
+            }
+            if (current_.kind == TokenKind::LParen) {
+                if (auto err = advance()) {
+                    return Result<ExprPtr>::err(err->message, err->col);
+                }
+                std::vector<ExprPtr> args;
+                if (current_.kind != TokenKind::RParen) {
+                    while (true) {
+                        auto arg = parse_expr();
+                        if (!arg.is_ok()) {
+                            return arg;
+                        }
+                        args.push_back(std::move(arg.value()));
+                        if (current_.kind == TokenKind::Comma) {
+                            if (auto err = advance()) {
+                                return Result<ExprPtr>::err(err->message,
+                                                            err->col);
+                            }
+                            continue;
+                        }
+                        break;
+                    }
+                }
+                if (current_.kind != TokenKind::RParen) {
+                    return Result<ExprPtr>::err("expected closing ')'",
+                                                current_.col);
+                }
+                if (auto err = advance()) {
+                    return Result<ExprPtr>::err(err->message, err->col);
+                }
+                return Result<ExprPtr>::ok(std::make_unique<Expr>(
+                    Expr{col, CallExpr{std::move(name), std::move(args)}}));
+            }
+            return Result<ExprPtr>::ok(
+                std::make_unique<Expr>(Expr{col, IdentExpr{std::move(name)}}));
         }
         if (current_.kind == TokenKind::LParen) {
             if (auto err = advance()) {
-                return Result<double>::err(err->message, err->col);
+                return Result<ExprPtr>::err(err->message, err->col);
             }
             auto inner = parse_expr();
             if (!inner.is_ok()) {
                 return inner;
             }
             if (current_.kind != TokenKind::RParen) {
-                return Result<double>::err("expected closing ')'",
-                                           current_.col);
+                return Result<ExprPtr>::err("expected closing ')'",
+                                            current_.col);
             }
             if (auto err = advance()) {
-                return Result<double>::err(err->message, err->col);
+                return Result<ExprPtr>::err(err->message, err->col);
             }
             return inner;
         }
-        return Result<double>::err("expected expression", current_.col);
+        return Result<ExprPtr>::err("expected expression", current_.col);
     }
 
     Lexer lexer_;
     Token current_;
 };
 
+[[nodiscard]] std::optional<double> lookup_constant(std::string_view name) {
+    static const std::unordered_map<std::string_view, double> kConstants = {
+        {"pi", std::numbers::pi},
+        {"e", std::numbers::e},
+        {"tau", 2.0 * std::numbers::pi},
+    };
+    const auto it = kConstants.find(name);
+    if (it == kConstants.end()) {
+        return std::nullopt;
+    }
+    return it->second;
+}
+
+[[nodiscard]] Result<double> eval_call(const CallExpr& call, std::size_t col,
+                                       const std::vector<double>& args) {
+    const std::string_view name = call.callee;
+    auto check_arity = [&](std::size_t expected) -> std::optional<Diagnostic> {
+        if (args.size() != expected) {
+            return Diagnostic{
+                "function '" + call.callee + "' expects " +
+                    std::to_string(expected) + " argument(s), got " +
+                    std::to_string(args.size()),
+                col};
+        }
+        return std::nullopt;
+    };
+
+    if (name == "sqrt") {
+        if (auto err = check_arity(1)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        if (args[0] < 0.0) {
+            return Result<double>::err("sqrt domain error: negative input",
+                                       col);
+        }
+        return Result<double>::ok(std::sqrt(args[0]));
+    }
+    if (name == "abs") {
+        if (auto err = check_arity(1)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        return Result<double>::ok(std::fabs(args[0]));
+    }
+    if (name == "floor") {
+        if (auto err = check_arity(1)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        return Result<double>::ok(std::floor(args[0]));
+    }
+    if (name == "ceil") {
+        if (auto err = check_arity(1)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        return Result<double>::ok(std::ceil(args[0]));
+    }
+    if (name == "round") {
+        if (auto err = check_arity(1)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        return Result<double>::ok(std::round(args[0]));
+    }
+    if (name == "ln") {
+        if (auto err = check_arity(1)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        if (args[0] <= 0.0) {
+            return Result<double>::err("ln domain error: input must be > 0",
+                                       col);
+        }
+        return Result<double>::ok(std::log(args[0]));
+    }
+    if (name == "log10") {
+        if (auto err = check_arity(1)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        if (args[0] <= 0.0) {
+            return Result<double>::err("log10 domain error: input must be > 0",
+                                       col);
+        }
+        return Result<double>::ok(std::log10(args[0]));
+    }
+    if (name == "exp") {
+        if (auto err = check_arity(1)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        return Result<double>::ok(std::exp(args[0]));
+    }
+    if (name == "min") {
+        if (auto err = check_arity(2)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        return Result<double>::ok(std::fmin(args[0], args[1]));
+    }
+    if (name == "max") {
+        if (auto err = check_arity(2)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        return Result<double>::ok(std::fmax(args[0], args[1]));
+    }
+    if (name == "pow") {
+        if (auto err = check_arity(2)) {
+            return Result<double>::err(err->message, err->col);
+        }
+        return eval_pow(args[0], args[1], col);
+    }
+
+    return Result<double>::err("unknown function '" + call.callee + "'", col);
+}
+
+[[nodiscard]] Result<double> eval_expr(const Expr& expr) {
+    const std::size_t col = expr.col;
+    Result<double> result = std::visit(
+        [&](const auto& node) -> Result<double> {
+            using T = std::decay_t<decltype(node)>;
+            if constexpr (std::is_same_v<T, NumberExpr>) {
+                return Result<double>::ok(node.value);
+            } else if constexpr (std::is_same_v<T, IdentExpr>) {
+                if (auto val = lookup_constant(node.name)) {
+                    return Result<double>::ok(*val);
+                }
+                return Result<double>::err(
+                    "unknown identifier '" + node.name + "'", col);
+            } else if constexpr (std::is_same_v<T, UnaryExpr>) {
+                auto val = eval_expr(*node.operand);
+                if (!val.is_ok()) {
+                    return val;
+                }
+                return Result<double>::ok(
+                    node.op == TokenKind::Minus ? -val.value() : val.value());
+            } else if constexpr (std::is_same_v<T, BinaryExpr>) {
+                auto lhs = eval_expr(*node.lhs);
+                if (!lhs.is_ok()) {
+                    return lhs;
+                }
+                auto rhs = eval_expr(*node.rhs);
+                if (!rhs.is_ok()) {
+                    return rhs;
+                }
+                switch (node.op) {
+                    case TokenKind::Plus:
+                        return Result<double>::ok(lhs.value() + rhs.value());
+                    case TokenKind::Minus:
+                        return Result<double>::ok(lhs.value() - rhs.value());
+                    case TokenKind::Star:
+                        return Result<double>::ok(lhs.value() * rhs.value());
+                    case TokenKind::Slash:
+                        if (rhs.value() == 0.0) {
+                            return Result<double>::err("division by zero", col);
+                        }
+                        return Result<double>::ok(lhs.value() / rhs.value());
+                    case TokenKind::Percent:
+                        if (rhs.value() == 0.0) {
+                            return Result<double>::err("modulo by zero", col);
+                        }
+                        return Result<double>::ok(
+                            std::fmod(lhs.value(), rhs.value()));
+                    case TokenKind::Caret:
+                        return eval_pow(lhs.value(), rhs.value(), col);
+                    default:
+                        return Result<double>::err("invalid binary operator",
+                                                   col);
+                }
+            } else {
+                std::vector<double> vals;
+                vals.reserve(node.args.size());
+                for (const auto& arg : node.args) {
+                    auto evaluated = eval_expr(*arg);
+                    if (!evaluated.is_ok()) {
+                        return evaluated;
+                    }
+                    vals.push_back(evaluated.value());
+                }
+                return eval_call(node, col, vals);
+            }
+        },
+        expr.node);
+
+    if (result.is_ok() && !std::isfinite(result.value())) {
+        return Result<double>::err("non-finite result", col);
+    }
+    return result;
+}
+
 void strip_fraction_zeros(std::string& out) {
     if (out.find('.') == std::string::npos) {
         return;
     }

@@ -302,9 +630,17 @@
 }
 
 Result<double> evaluate(std::string_view expr) {
     Parser parser(expr);
-    return parser.parse();
+    auto ast = parser.parse();
+    if (!ast.is_ok()) {
+        return Result<double>::err(ast.error().message, ast.error().col);
+    }
+    auto val = eval_expr(*ast.value());
+    if (!val.is_ok()) {
+        return val;
+    }
+    return Result<double>::ok(snap_zero(val.value()));
 }
 
 Result<std::string> format_real(double value, int precision) {
     if (!std::isfinite(value)) {
```

</details>

<details open>
<summary><b>cpp/tests/test_calcus.cpp</b> <code>(5kB +1.5kB: -0 +28)</code></summary>

```diff
@@ -101,8 +101,36 @@
 
     const auto sci = calcus::evaluate("1e2 + 2.5e-1 - .5");
     expect(sci.is_ok() && std::fabs(sci.value() - 99.75) < 1e-12,
            "scientific + leading-dot literal evaluation");
+
+    const auto unknown_id = calcus::evaluate("foo + 1");
+    expect(!unknown_id.is_ok() && unknown_id.error().col == 1,
+           "unknown identifier reports col 1");
+    const auto unknown_fn = calcus::evaluate("nope(1)");
+    expect(!unknown_fn.is_ok(), "unknown function must error");
+    const auto arity_bad = calcus::evaluate("sqrt(1, 2)");
+    expect(!arity_bad.is_ok(), "arity mismatch must error");
+    const auto arity_empty = calcus::evaluate("min()");
+    expect(!arity_empty.is_ok(), "zero args to min must error");
+
+    const auto zero_pow_zero = calcus::evaluate("0^0");
+    expect(zero_pow_zero.is_ok() && zero_pow_zero.value() == 1.0, "0^0 == 1");
+    const auto zero_pow_neg = calcus::evaluate("0^-2");
+    expect(!zero_pow_neg.is_ok(), "0^-2 must error");
+    const auto neg_pow_int = calcus::evaluate("(-2)^3");
+    expect(neg_pow_int.is_ok() && neg_pow_int.value() == -8.0, "(-2)^3 == -8");
+    const auto neg_pow_frac = calcus::evaluate("(-2)^0.5");
+    expect(!neg_pow_frac.is_ok(), "(-2)^0.5 must error in stage 3");
+    const auto log_zero = calcus::evaluate("ln(0)");
+    expect(!log_zero.is_ok(), "ln(0) must error");
+    const auto log10_neg = calcus::evaluate("log10(-1)");
+    expect(!log10_neg.is_ok(), "log10(-1) must error");
+    const auto round_half = calcus::evaluate("round(-2.5)");
+    expect(round_half.is_ok() && round_half.value() == -3.0,
+           "round(-2.5) half away from zero");
+    const auto exp_ovf = calcus::evaluate("exp(1000)");
+    expect(!exp_ovf.is_ok(), "exp overflow must error");
 }
 
 }  // namespace
 
```

</details>
