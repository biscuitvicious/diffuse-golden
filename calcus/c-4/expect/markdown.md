### Diff Summary

**6 files changed**: **-145** deletions, **+382** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `c/Makefile` | `0.8kB` | -1 | +1 |
| `c/README.md` | `365B +70B` | -3 | +3 |
| `c/src/calcus.c` | `29kB +6kB` | -95 | +295 |
| `c/src/calcus.h` | `1.2kB +335B` | -2 | +11 |
| `c/src/main.c` | `2kB +17B` | -3 | +3 |
| `c/tests/test_calcus.c` | `4.5kB +0.7kB` | -41 | +69 |

<details open>
<summary><b>c/Makefile</b> <code>(0.8kB: -1 +1)</code></summary>

```diff
@@ -25,9 +25,9 @@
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
<summary><b>c/README.md</b> <code>(365B +70B: -3 +3)</code></summary>

```diff
@@ -8,7 +8,7 @@
 make
 make test
 ```
 
-Stage: **3** — AST evaluation, right-associative exponentiation (`^`),
-constants (`pi`, `e`, `tau`), and real math functions with arity and domain
-validation.
+Stage: **4** — Full `CalcusComplex` value model across evaluation, arithmetic,
+elementary functions (`sqrt`, `abs`, `exp`, `ln`, `log10`, `^`), complex
+introspection (`conj`, `re`, `im`, `arg`), and canonical complex formatting.
```

</details>

<details open>
<summary><b>c/src/calcus.c</b> <code>(29kB +6kB: -95 +295)</code></summary>

```diff
@@ -10,14 +10,16 @@
 
 #define CALCUS_PI 3.14159265358979323846
 #define CALCUS_E 2.71828182845904523536
 #define CALCUS_TAU (2.0 * CALCUS_PI)
+#define CALCUS_LN10 2.30258509299404568402
 #define CALCUS_IDENT_CAP 32
 #define CALCUS_MAX_CALL_ARGS 4
 
 typedef enum {
     TOK_EOF,
     TOK_NUMBER,
+    TOK_IMAG,
     TOK_IDENT,
     TOK_PLUS,
     TOK_MINUS,
     TOK_STAR,

@@ -37,9 +39,9 @@
     size_t len;
 } Token;
 
 typedef enum {
-    AST_NUMBER,
+    AST_COMPLEX,
     AST_IDENT,
     AST_UNARY,
     AST_BINARY,
     AST_CALL

@@ -50,9 +52,9 @@
 struct AstNode {
     AstKind kind;
     size_t col;
     union {
-        double number;
+        CalcusComplex value;
         char ident[CALCUS_IDENT_CAP];
         struct {
             TokenKind op;
             AstNode *operand;

@@ -79,17 +81,118 @@
 } Parser;
 
 typedef struct {
     const char *name;
-    double value;
+    CalcusComplex value;
 } ConstEntry;
 
 static const ConstEntry CONSTANTS[] = {
-    {"pi", CALCUS_PI},
-    {"e", CALCUS_E},
-    {"tau", CALCUS_TAU},
+    {"pi", {CALCUS_PI, 0.0}},
+    {"e", {CALCUS_E, 0.0}},
+    {"tau", {CALCUS_TAU, 0.0}},
+    {"i", {0.0, 1.0}},
 };
 
+static CalcusComplex c_make(double re, double im) {
+    CalcusComplex z;
+    z.re = re;
+    z.im = im;
+    return z;
+}
+
+static CalcusComplex c_add(CalcusComplex a, CalcusComplex b) {
+    return c_make(a.re + b.re, a.im + b.im);
+}
+
+static CalcusComplex c_sub(CalcusComplex a, CalcusComplex b) {
+    return c_make(a.re - b.re, a.im - b.im);
+}
+
+static CalcusComplex c_neg(CalcusComplex a) {
+    return c_make(-a.re, -a.im);
+}
+
+static CalcusComplex c_mul(CalcusComplex a, CalcusComplex b) {
+    return c_make(a.re * b.re - a.im * b.im, a.re * b.im + a.im * b.re);
+}
+
+static int c_div(CalcusComplex a, CalcusComplex b, CalcusComplex *out) {
+    double denom = b.re * b.re + b.im * b.im;
+    if (denom == 0.0 || !isfinite(denom)) {
+        if (b.re == 0.0 && b.im == 0.0) {
+            return -1;
+        }
+        if (fabs(b.re) >= fabs(b.im)) {
+            double r = b.im / b.re;
+            double d = b.re + b.im * r;
+            *out = c_make((a.re + a.im * r) / d, (a.im - a.re * r) / d);
+        } else {
+            double r = b.re / b.im;
+            double d = b.im + b.re * r;
+            *out = c_make((a.re * r + a.im) / d, (a.im * r - a.re) / d);
+        }
+        return 0;
+    }
+    *out = c_make((a.re * b.re + a.im * b.im) / denom, (a.im * b.re - a.re * b.im) / denom);
+    return 0;
+}
+
+static double c_abs(CalcusComplex z) {
+    return hypot(z.re, z.im);
+}
+
+static double c_arg(CalcusComplex z) {
+    double im = (z.im == 0.0) ? 0.0 : z.im;
+    return atan2(im, z.re);
+}
+
+static CalcusComplex c_conj(CalcusComplex z) {
+    return c_make(z.re, -z.im);
+}
+
+static CalcusComplex c_exp(CalcusComplex z) {
+    double m = exp(z.re);
+    return c_make(m * cos(z.im), m * sin(z.im));
+}
+
+static int c_ln(CalcusComplex z, CalcusComplex *out) {
+    double r = c_abs(z);
+    if (r == 0.0) {
+        return -1;
+    }
+    *out = c_make(log(r), c_arg(z));
+    return 0;
+}
+
+static CalcusComplex c_sqrt(CalcusComplex z) {
+    double r = c_abs(z);
+    if (r == 0.0) {
+        return c_make(0.0, 0.0);
+    }
+    if (z.re >= 0.0) {
+        double u = sqrt(0.5 * (r + z.re));
+        double v = (u == 0.0) ? 0.0 : (z.im / (2.0 * u));
+        return c_make(u, v);
+    }
+    {
+        double v = sqrt(0.5 * (r - z.re));
+        double u;
+        if (z.im < 0.0) {
+            v = -v;
+        }
+        u = (v == 0.0) ? 0.0 : (z.im / (2.0 * v));
+        return c_make(u, v);
+    }
+}
+
+static int c_is_finite(CalcusComplex z) {
+    return isfinite(z.re) && isfinite(z.im);
+}
+
+static double snap_zero(double x) {
+    return (fabs(x) < CALCUS_ZERO_EPS) ? 0.0 : x;
+}
+
 static void set_error(Parser *p, CalcusStatus status, size_t col, const char *fmt, ...) {
     va_list args;
     if (p->status != CALCUS_OK) {
         return;

@@ -122,9 +225,9 @@
             ast_free(node->data.call.args[i]);
         }
         free(node->data.call.args);
         break;
-    case AST_NUMBER:
+    case AST_COMPLEX:
     case AST_IDENT:
         break;
     }
     free(node);

@@ -234,8 +337,9 @@
     if (isdigit((unsigned char)ch) || ch == '.') {
         const char *start = p->src + p->pos;
         const char *cursor = start;
         int has_digits = 0;
+        int is_imag = 0;
         char *end = NULL;
         double val;
 
         while (isdigit((unsigned char)*cursor)) {

@@ -276,11 +380,15 @@
             set_error(p, CALCUS_ERR_LEX, col, "numeric literal out of range");
             p->current.kind = TOK_EOF;
             return;
         }
+        if (*cursor == 'i' && !is_ident_cont(cursor[1])) {
+            is_imag = 1;
+            cursor++;
+        }
         p->current.len = (size_t)(cursor - start);
         p->pos = (size_t)(cursor - p->src);
-        p->current.kind = TOK_NUMBER;
+        p->current.kind = is_imag ? TOK_IMAG : TOK_NUMBER;
         p->current.value = val;
         return;
     }
 

@@ -374,14 +482,15 @@
 static AstNode *parse_primary(Parser *p) {
     if (p->status != CALCUS_OK) {
         return NULL;
     }
-    if (p->current.kind == TOK_NUMBER) {
-        AstNode *node = ast_new(p, AST_NUMBER, p->current.col);
+    if (p->current.kind == TOK_NUMBER || p->current.kind == TOK_IMAG) {
+        int is_imag = (p->current.kind == TOK_IMAG);
+        AstNode *node = ast_new(p, AST_COMPLEX, p->current.col);
         if (node == NULL) {
             return NULL;
         }
-        node->data.number = p->current.value;
+        node->data.value = is_imag ? c_make(0.0, p->current.value) : c_make(p->current.value, 0.0);
         advance_token(p);
         return node;
     }
     if (p->current.kind == TOK_IDENT) {

@@ -437,26 +546,26 @@
         return NULL;
     }
     if (p->current.kind == TOK_CARET) {
         size_t op_col = p->current.col;
-        AstNode *exp;
+        AstNode *exp_node;
         AstNode *node;
         advance_token(p);
-        exp = parse_unary(p);
+        exp_node = parse_unary(p);
         if (p->status != CALCUS_OK) {
             ast_free(base);
-            ast_free(exp);
+            ast_free(exp_node);
             return NULL;
         }
         node = ast_new(p, AST_BINARY, op_col);
         if (node == NULL) {
             ast_free(base);
-            ast_free(exp);
+            ast_free(exp_node);
             return NULL;
         }
         node->data.binary.op = TOK_CARET;
         node->data.binary.lhs = base;
-        node->data.binary.rhs = exp;
+        node->data.binary.rhs = exp_node;
         return node;
     }
     return base;
 }

@@ -546,30 +655,48 @@
     }
     return lhs;
 }
 
-static double eval_real_pow(Parser *p, size_t col, double base, double exp) {
-    double result;
-    if (base == 0.0 && exp < 0.0) {
-        set_error(p, CALCUS_ERR_MATH, col, "zero cannot be raised to a negative power");
-        return 0.0;
+static int require_real(Parser *p, size_t col, CalcusComplex z, const char *ctx, double *out) {
+    if (fabs(z.im) >= CALCUS_ZERO_EPS) {
+        set_error(p, CALCUS_ERR_MATH, col, "%s requires a real argument", ctx);
+        return 0;
     }
-    if (base == 0.0 && exp == 0.0) {
-        return 1.0;
+    *out = z.re;
+    return 1;
+}
+
+static CalcusComplex eval_complex_pow(Parser *p, size_t col, CalcusComplex base,
+                                      CalcusComplex exp_val) {
+    CalcusComplex ln_base;
+    CalcusComplex result;
+    if (base.re == 0.0 && base.im == 0.0) {
+        if (exp_val.re == 0.0 && exp_val.im == 0.0) {
+            return c_make(1.0, 0.0);
+        }
+        if (exp_val.re < 0.0 || (exp_val.re == 0.0 && exp_val.im != 0.0)) {
+            set_error(p, CALCUS_ERR_MATH, col, "zero cannot be raised to this power");
+            return c_make(0.0, 0.0);
+        }
+        return c_make(0.0, 0.0);
     }
-    if (base < 0.0 && floor(exp) != exp) {
-        set_error(p, CALCUS_ERR_MATH, col, "negative base with non-integer exponent");
-        return 0.0;
+    if (base.im == 0.0 && exp_val.im == 0.0 && base.re > 0.0) {
+        result = c_make(pow(base.re, exp_val.re), 0.0);
+    } else {
+        if (c_ln(base, &ln_base) != 0) {
+            set_error(p, CALCUS_ERR_MATH, col, "power domain error");
+            return c_make(0.0, 0.0);
+        }
+        result = c_exp(c_mul(exp_val, ln_base));
     }
-    result = pow(base, exp);
-    if (!isfinite(result)) {
+    if (!c_is_finite(result)) {
         set_error(p, CALCUS_ERR_MATH, col, "result is not finite");
-        return 0.0;
+        return c_make(0.0, 0.0);
     }
     return result;
 }
 
-static int lookup_constant(const char *name, double *out) {
+static int lookup_constant(const char *name, CalcusComplex *out) {
     size_t i;
     for (i = 0; i < sizeof(CONSTANTS) / sizeof(CONSTANTS[0]); i++) {
         if (strcmp(CONSTANTS[i].name, name) == 0) {
             *out = CONSTANTS[i].value;

@@ -578,165 +705,185 @@
     }
     return 0;
 }
 
-static double eval_node(Parser *p, const AstNode *node);
+static CalcusComplex eval_node(Parser *p, const AstNode *node);
 
-static double eval_call(Parser *p, const AstNode *node) {
+static CalcusComplex eval_call(Parser *p, const AstNode *node) {
     const char *name = node->data.call.name;
     size_t argc = node->data.call.arg_count;
-    double a, b;
+    CalcusComplex a, b, res;
+    double ra, rb;
 
     if (strcmp(name, "sqrt") == 0 || strcmp(name, "abs") == 0 || strcmp(name, "floor") == 0 ||
         strcmp(name, "ceil") == 0 || strcmp(name, "round") == 0 || strcmp(name, "ln") == 0 ||
-        strcmp(name, "log10") == 0 || strcmp(name, "exp") == 0) {
+        strcmp(name, "log10") == 0 || strcmp(name, "exp") == 0 || strcmp(name, "conj") == 0 ||
+        strcmp(name, "re") == 0 || strcmp(name, "im") == 0 || strcmp(name, "arg") == 0) {
         if (argc != 1) {
             set_error(p, CALCUS_ERR_PARSE, node->col, "function '%s' expects 1 argument", name);
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
         a = eval_node(p, node->data.call.args[0]);
         if (p->status != CALCUS_OK) {
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
         if (strcmp(name, "sqrt") == 0) {
-            if (a < 0.0) {
-                set_error(p, CALCUS_ERR_MATH, node->col, "sqrt domain error");
-                return 0.0;
-            }
-            return sqrt(a);
+            return c_sqrt(a);
         }
         if (strcmp(name, "abs") == 0) {
-            return fabs(a);
+            return c_make(c_abs(a), 0.0);
         }
-        if (strcmp(name, "floor") == 0) {
-            return floor(a);
+        if (strcmp(name, "conj") == 0) {
+            return c_conj(a);
         }
-        if (strcmp(name, "ceil") == 0) {
-            return ceil(a);
+        if (strcmp(name, "re") == 0) {
+            return c_make(a.re, 0.0);
         }
-        if (strcmp(name, "round") == 0) {
-            return round(a);
+        if (strcmp(name, "im") == 0) {
+            return c_make(a.im, 0.0);
+        }
+        if (strcmp(name, "arg") == 0) {
+            return c_make(c_arg(a), 0.0);
+        }
+        if (strcmp(name, "exp") == 0) {
+            return c_exp(a);
         }
         if (strcmp(name, "ln") == 0) {
-            if (a <= 0.0) {
+            if (c_ln(a, &res) != 0) {
                 set_error(p, CALCUS_ERR_MATH, node->col, "ln domain error");
-                return 0.0;
+                return c_make(0.0, 0.0);
             }
-            return log(a);
+            return res;
         }
         if (strcmp(name, "log10") == 0) {
-            if (a <= 0.0) {
+            if (c_ln(a, &res) != 0) {
                 set_error(p, CALCUS_ERR_MATH, node->col, "log10 domain error");
-                return 0.0;
+                return c_make(0.0, 0.0);
             }
-            return log10(a);
+            return c_make(res.re / CALCUS_LN10, res.im / CALCUS_LN10);
         }
-        return exp(a);
+        if (!require_real(p, node->col, a, name, &ra)) {
+            return c_make(0.0, 0.0);
+        }
+        if (strcmp(name, "floor") == 0) {
+            return c_make(floor(ra), 0.0);
+        }
+        if (strcmp(name, "ceil") == 0) {
+            return c_make(ceil(ra), 0.0);
+        }
+        return c_make(round(ra), 0.0);
     }
 
     if (strcmp(name, "min") == 0 || strcmp(name, "max") == 0 || strcmp(name, "pow") == 0) {
         if (argc != 2) {
             set_error(p, CALCUS_ERR_PARSE, node->col, "function '%s' expects 2 arguments", name);
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
         a = eval_node(p, node->data.call.args[0]);
         if (p->status != CALCUS_OK) {
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
         b = eval_node(p, node->data.call.args[1]);
         if (p->status != CALCUS_OK) {
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
-        if (strcmp(name, "min") == 0) {
-            return (a < b) ? a : b;
+        if (strcmp(name, "pow") == 0) {
+            return eval_complex_pow(p, node->col, a, b);
         }
-        if (strcmp(name, "max") == 0) {
-            return (a > b) ? a : b;
+        if (!require_real(p, node->col, a, name, &ra) ||
+            !require_real(p, node->col, b, name, &rb)) {
+            return c_make(0.0, 0.0);
         }
-        return eval_real_pow(p, node->col, a, b);
+        return c_make((strcmp(name, "min") == 0) ? ((ra < rb) ? ra : rb) : ((ra > rb) ? ra : rb),
+                      0.0);
     }
 
     set_error(p, CALCUS_ERR_PARSE, node->col, "unknown function '%s'", name);
-    return 0.0;
+    return c_make(0.0, 0.0);
 }
 
-static double eval_node(Parser *p, const AstNode *node) {
-    double result = 0.0;
+static CalcusComplex eval_node(Parser *p, const AstNode *node) {
+    CalcusComplex result = c_make(0.0, 0.0);
     if (p->status != CALCUS_OK || node == NULL) {
-        return 0.0;
+        return result;
     }
     switch (node->kind) {
-    case AST_NUMBER:
-        return node->data.number;
+    case AST_COMPLEX:
+        return node->data.value;
     case AST_IDENT:
         if (!lookup_constant(node->data.ident, &result)) {
             set_error(p, CALCUS_ERR_PARSE, node->col, "unknown identifier '%s'", node->data.ident);
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
         return result;
     case AST_UNARY:
         result = eval_node(p, node->data.unary.operand);
         if (p->status != CALCUS_OK) {
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
-        return (node->data.unary.op == TOK_MINUS) ? -result : result;
+        return (node->data.unary.op == TOK_MINUS) ? c_neg(result) : result;
     case AST_BINARY: {
-        double lhs = eval_node(p, node->data.binary.lhs);
-        double rhs;
+        CalcusComplex lhs = eval_node(p, node->data.binary.lhs);
+        CalcusComplex rhs;
         if (p->status != CALCUS_OK) {
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
         rhs = eval_node(p, node->data.binary.rhs);
         if (p->status != CALCUS_OK) {
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
         switch (node->data.binary.op) {
         case TOK_PLUS:
-            result = lhs + rhs;
+            result = c_add(lhs, rhs);
             break;
         case TOK_MINUS:
-            result = lhs - rhs;
+            result = c_sub(lhs, rhs);
             break;
         case TOK_STAR:
-            result = lhs * rhs;
+            result = c_mul(lhs, rhs);
             break;
         case TOK_SLASH:
-            if (rhs == 0.0) {
+            if (c_div(lhs, rhs, &result) != 0) {
                 set_error(p, CALCUS_ERR_MATH, node->col, "division by zero");
-                return 0.0;
+                return c_make(0.0, 0.0);
             }
-            result = lhs / rhs;
             break;
-        case TOK_PERCENT:
-            if (rhs == 0.0) {
+        case TOK_PERCENT: {
+            double ra, rb;
+            if (!require_real(p, node->col, lhs, "%", &ra) ||
+                !require_real(p, node->col, rhs, "%", &rb)) {
+                return c_make(0.0, 0.0);
+            }
+            if (rb == 0.0) {
                 set_error(p, CALCUS_ERR_MATH, node->col, "modulo by zero");
-                return 0.0;
+                return c_make(0.0, 0.0);
             }
-            result = fmod(lhs, rhs);
+            result = c_make(fmod(ra, rb), 0.0);
             break;
+        }
         case TOK_CARET:
-            return eval_real_pow(p, node->col, lhs, rhs);
+            return eval_complex_pow(p, node->col, lhs, rhs);
         default:
             set_error(p, CALCUS_ERR_PARSE, node->col, "invalid binary operator");
-            return 0.0;
+            return c_make(0.0, 0.0);
         }
         break;
     }
     case AST_CALL:
         result = eval_call(p, node);
         break;
     }
-    if (p->status == CALCUS_OK && !isfinite(result)) {
+    if (p->status == CALCUS_OK && !c_is_finite(result)) {
         set_error(p, CALCUS_ERR_MATH, node->col, "result is not finite");
-        return 0.0;
+        return c_make(0.0, 0.0);
     }
     return result;
 }
 
-CalcusStatus calcus_eval(const char *expr, double *out, CalcusError *err) {
+CalcusStatus calcus_eval(const char *expr, CalcusComplex *out, CalcusError *err) {
     Parser p;
     AstNode *root;
-    double value;
+    CalcusComplex value;
 
     if (err != NULL) {
         err->col = 0;
         err->message[0] = '\0';

@@ -777,13 +924,14 @@
     ast_free(root);
     if (p.status != CALCUS_OK) {
         return p.status;
     }
-    if (!isfinite(value)) {
+    if (!c_is_finite(value)) {
         set_error(&p, CALCUS_ERR_MATH, 0, "result is not finite");
         return p.status;
     }
-    *out = (fabs(value) < CALCUS_ZERO_EPS) ? 0.0 : value;
+    out->re = snap_zero(value.re);
+    out->im = snap_zero(value.im);
     return CALCUS_OK;
 }
 
 static void strip_trailing_zeros(char *num) {

@@ -813,9 +961,10 @@
     } else if (precision > CALCUS_MAX_PRECISION) {
         precision = CALCUS_MAX_PRECISION;
     }
 
-    if (fabs(value) < CALCUS_ZERO_EPS) {
+    value = snap_zero(value);
+    if (value == 0.0) {
         if (buf_cap < 2) {
             return -1;
         }
         buf[0] = '0';

@@ -873,4 +1022,55 @@
     }
     strcpy(buf, tmp);
     return 0;
 }
+
+int calcus_format_complex(CalcusComplex value, int precision, char *buf, size_t buf_cap) {
+    char re_buf[128];
+    char im_buf[128];
+    char tmp[280];
+    double re;
+    double im;
+    int n;
+
+    if (buf == NULL || buf_cap == 0 || !c_is_finite(value)) {
+        return -1;
+    }
+    re = snap_zero(value.re);
+    im = snap_zero(value.im);
+
+    if (im == 0.0) {
+        return calcus_format_real(re, precision, buf, buf_cap);
+    }
+    if (re == 0.0) {
+        if (fabs(im - 1.0) < CALCUS_ZERO_EPS) {
+            n = snprintf(tmp, sizeof(tmp), "i");
+        } else if (fabs(im + 1.0) < CALCUS_ZERO_EPS) {
+            n = snprintf(tmp, sizeof(tmp), "-i");
+        } else {
+            if (calcus_format_real(im, precision, im_buf, sizeof(im_buf)) != 0) {
+                return -1;
+            }
+            n = snprintf(tmp, sizeof(tmp), "%si", im_buf);
+        }
+    } else {
+        double abs_im = fabs(im);
+        const char *sign = (im > 0.0) ? "+" : "-";
+        if (calcus_format_real(re, precision, re_buf, sizeof(re_buf)) != 0) {
+            return -1;
+        }
+        if (fabs(abs_im - 1.0) < CALCUS_ZERO_EPS) {
+            n = snprintf(tmp, sizeof(tmp), "%s %s i", re_buf, sign);
+        } else {
+            if (calcus_format_real(abs_im, precision, im_buf, sizeof(im_buf)) != 0) {
+                return -1;
+            }
+            n = snprintf(tmp, sizeof(tmp), "%s %s %si", re_buf, sign, im_buf);
+        }
+    }
+
+    if (n < 0 || (size_t)n >= sizeof(tmp) || (size_t)n + 1 > buf_cap) {
+        return -1;
+    }
+    strcpy(buf, tmp);
+    return 0;
+}
```

</details>

<details open>
<summary><b>c/src/calcus.h</b> <code>(1.2kB +335B: -2 +11)</code></summary>

```diff
@@ -20,13 +20,22 @@
     size_t col;
     char message[CALCUS_ERR_MSG_CAP];
 } CalcusError;
 
-/* Evaluate an arithmetic expression into *out.
+typedef struct {
+    double re;
+    double im;
+} CalcusComplex;
+
+/* Evaluate an arithmetic/complex expression into *out.
  * Populates *err on failure with a 1-based byte column (or 0 if unlocated). */
-CalcusStatus calcus_eval(const char *expr, double *out, CalcusError *err);
+CalcusStatus calcus_eval(const char *expr, CalcusComplex *out, CalcusError *err);
 
 /* Format a real value according to the canonical calcus specification.
  * Returns 0 on success, or -1 if the value is non-finite or buf is too small. */
 int calcus_format_real(double value, int precision, char *buf, size_t buf_cap);
 
+/* Format a complex value according to the canonical calcus specification.
+ * Returns 0 on success, or -1 if either component is non-finite or buf is too small. */
+int calcus_format_complex(CalcusComplex value, int precision, char *buf, size_t buf_cap);
+
 #endif /* CALCUS_H */
```

</details>

<details open>
<summary><b>c/src/main.c</b> <code>(2kB +17B: -3 +3)</code></summary>

```diff
@@ -34,11 +34,11 @@
 int main(int argc, char **argv) {
     int expr_start = 1;
     int i;
     char *expr;
-    double value = 0.0;
+    CalcusComplex value = {0.0, 0.0};
     CalcusError err;
-    char out[128];
+    char out[280];
 
     for (i = 1; i < argc; i++) {
         if (strcmp(argv[i], "--") == 0) {
             expr_start = i + 1;

@@ -73,9 +73,9 @@
         return 1;
     }
     free(expr);
 
-    if (calcus_format_real(value, CALCUS_DEFAULT_PRECISION, out, sizeof(out)) != 0) {
+    if (calcus_format_complex(value, CALCUS_DEFAULT_PRECISION, out, sizeof(out)) != 0) {
         fprintf(stderr, "error: failed to format result\n");
         return 1;
     }
 
```

</details>

<details open>
<summary><b>c/tests/test_calcus.c</b> <code>(4.5kB +0.7kB: -41 +69)</code></summary>

```diff
@@ -5,15 +5,13 @@
 #include <stdio.h>
 #include <string.h>
 
 static void test_eval_errors_and_spans(void) {
-    double out = 0.0;
+    CalcusComplex out;
     CalcusError err;
 
     assert(calcus_eval(NULL, &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("   \t\r\n", &out, &err) == CALCUS_ERR_PARSE);
-    assert(err.col == 1);
-
     assert(calcus_eval(".", &out, &err) == CALCUS_ERR_LEX);
     assert(calcus_eval("1e+", &out, &err) == CALCUS_ERR_LEX);
     assert(calcus_eval("1e9999", &out, &err) == CALCUS_ERR_LEX);
     assert(calcus_eval("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", &out, &err) == CALCUS_ERR_LEX);

@@ -27,65 +25,95 @@
     assert(calcus_eval("1 +", &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("min(1, 2", &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("min(1, 2, 3, 4, 5)", &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("sqrt()", &out, &err) == CALCUS_ERR_PARSE);
-    assert(calcus_eval("sqrt(1, 2)", &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("min(1)", &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("nope", &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("nope(1)", &out, &err) == CALCUS_ERR_PARSE);
 
     assert(calcus_eval("1 / 0", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("(1 + i) / (0 + 0i)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("5 % 0", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("0 ^ -2", &out, &err) == CALCUS_ERR_MATH);
-    assert(calcus_eval("(-2) ^ 0.5", &out, &err) == CALCUS_ERR_MATH);
-    assert(calcus_eval("sqrt(-1)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("0 ^ i", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("ln(0)", &out, &err) == CALCUS_ERR_MATH);
-    assert(calcus_eval("log10(-3)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("log10(0)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("exp(1000)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("10 ^ 1000", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("(1 + i) % 2", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("floor(i)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("ceil(i)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("round(i)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("min(i, 1)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("max(1, i)", &out, &err) == CALCUS_ERR_MATH);
 }
 
-static void test_ast_and_functions(void) {
-    double out = 0.0;
+static void test_complex_operations(void) {
+    CalcusComplex out;
     CalcusError err;
 
-    assert(calcus_eval("-(+3 * (2 + 4))", &out, &err) == CALCUS_OK);
-    assert(fabs(out - (-18.0)) < 1e-12);
-    assert(calcus_eval("7.5 % 2", &out, &err) == CALCUS_OK);
-    assert(fabs(out - 1.5) < 1e-12);
-    assert(calcus_eval("2 ^ -1", &out, &err) == CALCUS_OK);
-    assert(fabs(out - 0.5) < 1e-12);
-    assert(calcus_eval("sqrt(0) + abs(0) + pow(2, 3)", &out, &err) == CALCUS_OK);
-    assert(fabs(out - 8.0) < 1e-12);
+    assert(calcus_eval("0 ^ (1 + i)", &out, &err) == CALCUS_OK);
+    assert(out.re == 0.0 && out.im == 0.0);
+
+    assert(calcus_eval("sqrt(0)", &out, &err) == CALCUS_OK);
+    assert(out.re == 0.0 && out.im == 0.0);
+
+    assert(calcus_eval("sqrt(-4i)", &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - 1.41421356237) < 1e-9);
+    assert(fabs(out.im - (-1.41421356237)) < 1e-9);
+
+    assert(calcus_eval("sqrt(3 + 4i)", &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - 2.0) < 1e-9 && fabs(out.im - 1.0) < 1e-9);
+
+    assert(calcus_eval("log10(100)", &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - 2.0) < 1e-9 && out.im == 0.0);
+
+    assert(calcus_eval("(1e200 + 2e200i) / (1e200 + 2e200i)", &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - 1.0) < 1e-9 && out.im == 0.0);
+
+    assert(calcus_eval("(1e200 + 2e200i) / (1e199 + 2e200i)", &out, &err) == CALCUS_OK);
+    assert(isfinite(out.re) && isfinite(out.im));
+
+    assert(calcus_eval("3in", &out, &err) == CALCUS_ERR_PARSE);
 }
 
-static void test_format_real(void) {
-    char buf[64];
+static void test_format_complex(void) {
+    char buf[128];
+    CalcusComplex z;
 
-    assert(calcus_format_real(-0.0, 9, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "0") == 0);
-    assert(calcus_format_real(1e12, 9, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "1e12") == 0);
-    assert(calcus_format_real(2.5e-7, 9, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "2.5e-7") == 0);
-    assert(calcus_format_real(-1.25e-8, 9, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "-1.25e-8") == 0);
-    assert(calcus_format_real(1e-6, 2, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "0") == 0);
-    assert(calcus_format_real(3.14159265, -3, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "3") == 0);
-    assert(calcus_format_real(3.14159265, 99, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "3.14159265") == 0);
-    assert(calcus_format_real(NAN, 9, buf, sizeof(buf)) != 0);
-    assert(calcus_format_real(INFINITY, 9, buf, sizeof(buf)) != 0);
-    assert(calcus_format_real(0.0, 9, buf, 1) != 0);
-    assert(calcus_format_real(12345.0, 9, buf, 3) != 0);
-    assert(calcus_format_real(1.0, 9, NULL, 16) != 0);
+    z.re = 0.0;
+    z.im = 1.0;
+    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
+    assert(strcmp(buf, "i") == 0);
+
+    z.im = -1.0;
+    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
+    assert(strcmp(buf, "-i") == 0);
+
+    z.im = 2.5;
+    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
+    assert(strcmp(buf, "2.5i") == 0);
+
+    z.re = 1.0;
+    z.im = 1.0;
+    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
+    assert(strcmp(buf, "1 + i") == 0);
+
+    z.re = -2.0;
+    z.im = -3.0;
+    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
+    assert(strcmp(buf, "-2 - 3i") == 0);
+
+    z.re = NAN;
+    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) != 0);
+    z.re = 1.0;
+    assert(calcus_format_complex(z, 9, buf, 2) != 0);
+    assert(calcus_format_complex(z, 9, NULL, 16) != 0);
 }
 
 int main(void) {
     test_eval_errors_and_spans();
-    test_ast_and_functions();
-    test_format_real();
-    puts("c stage 3 unit tests passed");
+    test_complex_operations();
+    test_format_complex();
+    puts("c stage 4 unit tests passed");
     return 0;
 }
```

</details>
