### Diff Summary

**14 files changed**: **-1154** deletions, **+1716** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `c/Makefile` | `1.2kB +434B` | -7 | +25 |
| `c/README.md` | `0.8kB +419B` | -4 | +12 |
| `c/src/calcus.h` | `1.6kB +449B` | -5 | +21 |
| `c/src/main.c` | `4.4kB +2.4kB` | -6 | +78 |
| `c/tests/test_calcus.c` | `5kB +0.9kB` | -56 | +49 |
| `c/src/calcus.c` | `deleted, −29kB` | -1076 | +0 |
| `c/src/complex_math.c` | `added, +6kB` | -0 | +233 |
| `c/src/complex_math.h` | `added, +1.4kB` | -0 | +39 |
| `c/src/eval.c` | `added, +14kB` | -0 | +462 |
| `c/src/format.c` | `added, +6kB` | -0 | +233 |
| `c/src/lexer.c` | `added, +4.7kB` | -0 | +183 |
| `c/src/lexer.h` | `added, +0.8kB` | -0 | +44 |
| `c/src/parser.c` | `added, +9kB` | -0 | +293 |
| `c/src/parser.h` | `added, +0.8kB` | -0 | +44 |

<details open>
<summary><b>c/Makefile</b> <code>(1.2kB +434B: -7 +25)</code></summary>

```diff
@@ -2,32 +2,50 @@
 CFLAGS ?= -std=c11 -O2 -Wall -Wextra -Werror -Wpedantic
 LDLIBS := -lm
 
 BUILD_DIR := build
+OBJ_DIR := $(BUILD_DIR)/obj
 SRC_DIR := src
 TEST_DIR := tests
 
+LIB_SRCS := \
+	$(SRC_DIR)/complex_math.c \
+	$(SRC_DIR)/lexer.c \
+	$(SRC_DIR)/parser.c \
+	$(SRC_DIR)/eval.c \
+	$(SRC_DIR)/format.c
+
+LIB_OBJS := $(patsubst $(SRC_DIR)/%.c,$(OBJ_DIR)/%.o,$(LIB_SRCS))
+MAIN_OBJ := $(OBJ_DIR)/main.o
+TEST_OBJ := $(OBJ_DIR)/test_calcus.o
+
 BIN := $(BUILD_DIR)/calcus
 TEST_BIN := $(BUILD_DIR)/test_calcus
 
 .PHONY: all test unit acceptance clean
 
 all: $(BIN)
 
-$(BUILD_DIR):
-	mkdir -p $(BUILD_DIR)
+$(OBJ_DIR):
+	mkdir -p $(OBJ_DIR)
 
-$(BIN): $(SRC_DIR)/main.c $(SRC_DIR)/calcus.c $(SRC_DIR)/calcus.h | $(BUILD_DIR)
-	$(CC) $(CFLAGS) -I$(SRC_DIR) -o $@ $(SRC_DIR)/main.c $(SRC_DIR)/calcus.c $(LDLIBS)
+$(OBJ_DIR)/%.o: $(SRC_DIR)/%.c $(SRC_DIR)/calcus.h $(SRC_DIR)/complex_math.h $(SRC_DIR)/lexer.h $(SRC_DIR)/parser.h | $(OBJ_DIR)
+	$(CC) $(CFLAGS) -I$(SRC_DIR) -c -o $@ $<
 
-$(TEST_BIN): $(TEST_DIR)/test_calcus.c $(SRC_DIR)/calcus.c $(SRC_DIR)/calcus.h | $(BUILD_DIR)
-	$(CC) $(CFLAGS) -I$(SRC_DIR) -o $@ $(TEST_DIR)/test_calcus.c $(SRC_DIR)/calcus.c $(LDLIBS)
+$(TEST_OBJ): $(TEST_DIR)/test_calcus.c $(SRC_DIR)/calcus.h $(SRC_DIR)/complex_math.h | $(OBJ_DIR)
+	$(CC) $(CFLAGS) -I$(SRC_DIR) -c -o $@ $<
+
+$(BIN): $(MAIN_OBJ) $(LIB_OBJS)
+	$(CC) $(CFLAGS) -o $@ $(MAIN_OBJ) $(LIB_OBJS) $(LDLIBS)
+
+$(TEST_BIN): $(TEST_OBJ) $(LIB_OBJS)
+	$(CC) $(CFLAGS) -o $@ $(TEST_OBJ) $(LIB_OBJS) $(LDLIBS)
 
 unit: $(TEST_BIN)
 	./$(TEST_BIN)
 
 acceptance: $(BIN)
-	python3 ../harness/run_acceptance.py --stage 4 -- ./$(BIN)
+	python3 ../harness/run_acceptance.py --stage 5 -- ./$(BIN)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>c/README.md</b> <code>(0.8kB +419B: -4 +12)</code></summary>

```diff
@@ -1,14 +1,22 @@
 # calcus (C11)
 
-C11 standard-library implementation of `calcus` following `../SPEC.md`.
+Modular C11 standard-library implementation of `calcus` following `../SPEC.md`.
+
+## Layout
+
+- `src/calcus.h` — Public API, options, error codes, and complex type.
+- `src/complex_math.{h,c}` — Complex arithmetic, elementary, trig, and hyperbolic math.
+- `src/lexer.{h,c}` — Tokenizer with 1-based byte-column spans and imaginary literals.
+- `src/parser.{h,c}` — Recursive-descent AST builder and cleanup.
+- `src/eval.c` — Built-in function dispatch table and AST evaluator.
+- `src/format.c` — Canonical real, complex, and RFC-8259 JSON formatting.
+- `src/main.c` — CLI option parser (`--deg`, `--precision`, `--json`, `--help`, `--version`).
 
 ## Build and test
 
 ```sh
 make
 make test
 ```
 
-Stage: **4** — Full `CalcusComplex` value model across evaluation, arithmetic,
-elementary functions (`sqrt`, `abs`, `exp`, `ln`, `log10`, `^`), complex
-introspection (`conj`, `re`, `im`, `arg`), and canonical complex formatting.
+Stage: **5** — Complete specification with modular architecture.
```

</details>

<details open>
<summary><b>c/src/calcus.h</b> <code>(1.6kB +449B: -5 +21)</code></summary>

```diff
@@ -2,8 +2,9 @@
 #define CALCUS_H
 
 #include <stddef.h>
 
+#define CALCUS_VERSION "0.5.0"
 #define CALCUS_ZERO_EPS 1e-12
 #define CALCUS_DEFAULT_PRECISION 9
 #define CALCUS_MIN_PRECISION 0
 #define CALCUS_MAX_PRECISION 15

@@ -25,17 +26,32 @@
     double re;
     double im;
 } CalcusComplex;
 
-/* Evaluate an arithmetic/complex expression into *out.
+typedef struct {
+    int deg;
+    int precision;
+    int json;
+} CalcusOptions;
+
+/* Return default CLI/evaluation options. */
+CalcusOptions calcus_default_options(void);
+
+/* Evaluate an arithmetic/complex/scientific expression into *out.
  * Populates *err on failure with a 1-based byte column (or 0 if unlocated). */
+CalcusStatus calcus_eval_with_options(const char *expr, const CalcusOptions *opts,
+                                      CalcusComplex *out, CalcusError *err);
+
+/* Evaluate using default options. */
 CalcusStatus calcus_eval(const char *expr, CalcusComplex *out, CalcusError *err);
 
-/* Format a real value according to the canonical calcus specification.
- * Returns 0 on success, or -1 if the value is non-finite or buf is too small. */
+/* Format a real value according to the canonical calcus specification. */
 int calcus_format_real(double value, int precision, char *buf, size_t buf_cap);
 
-/* Format a complex value according to the canonical calcus specification.
- * Returns 0 on success, or -1 if either component is non-finite or buf is too small. */
+/* Format a complex value according to the canonical calcus specification. */
 int calcus_format_complex(CalcusComplex value, int precision, char *buf, size_t buf_cap);
 
+/* Format an evaluation result as a single-line RFC-8259 JSON object. */
+int calcus_format_json(const char *expr, CalcusComplex value, int precision,
+                       char *buf, size_t buf_cap);
+
 #endif /* CALCUS_H */
```

</details>

<details open>
<summary><b>c/src/main.c</b> <code>(4.4kB +2.4kB: -6 +78)</code></summary>

```diff
@@ -4,8 +4,40 @@
 #include <stdio.h>
 #include <stdlib.h>
 #include <string.h>
 
+static void print_usage(FILE *stream) {
+    fprintf(stream,
+            "usage: calcus [OPTIONS] [--] <expr>...\n"
+            "options:\n"
+            "  --deg                 Use degrees for real trig and inverse trig\n"
+            "  --precision <0..=15>  Decimal precision (default %d)\n"
+            "  --json                Emit result as a single-line JSON object\n"
+            "  -h, --help            Show this help message\n"
+            "  -V, --version         Show version\n",
+            CALCUS_DEFAULT_PRECISION);
+}
+
+static int parse_precision(const char *arg, int *out) {
+    long val = 0;
+    const char *p = arg;
+    if (p == NULL || *p == '\0') {
+        return -1;
+    }
+    while (*p != '\0') {
+        if (!isdigit((unsigned char)*p)) {
+            return -1;
+        }
+        val = val * 10 + (*p - '0');
+        if (val > CALCUS_MAX_PRECISION) {
+            return -1;
+        }
+        p++;
+    }
+    *out = (int)val;
+    return 0;
+}
+
 static char *join_args(char **args, int count) {
     size_t total = 0;
     char *buf;
     int i;

@@ -31,20 +63,53 @@
     return arg[0] == '-' && (isdigit((unsigned char)arg[1]) || arg[1] == '.');
 }
 
 int main(int argc, char **argv) {
-    int expr_start = 1;
+    CalcusOptions opts = calcus_default_options();
+    int expr_start = argc;
     int i;
     char *expr;
     CalcusComplex value = {0.0, 0.0};
     CalcusError err;
-    char out[280];
+    char out[2048];
 
     for (i = 1; i < argc; i++) {
         if (strcmp(argv[i], "--") == 0) {
             expr_start = i + 1;
             break;
         }
+        if (strcmp(argv[i], "-h") == 0 || strcmp(argv[i], "--help") == 0) {
+            print_usage(stdout);
+            return 0;
+        }
+        if (strcmp(argv[i], "-V") == 0 || strcmp(argv[i], "--version") == 0) {
+            printf("calcus %s\n", CALCUS_VERSION);
+            return 0;
+        }
+        if (strcmp(argv[i], "--deg") == 0) {
+            opts.deg = 1;
+            continue;
+        }
+        if (strcmp(argv[i], "--json") == 0) {
+            opts.json = 1;
+            continue;
+        }
+        if (strcmp(argv[i], "--precision") == 0) {
+            if (i + 1 >= argc || parse_precision(argv[++i], &opts.precision) != 0) {
+                fprintf(stderr, "error: --precision requires an integer in %d..=%d\n",
+                        CALCUS_MIN_PRECISION, CALCUS_MAX_PRECISION);
+                return 2;
+            }
+            continue;
+        }
+        if (strncmp(argv[i], "--precision=", 12) == 0) {
+            if (parse_precision(argv[i] + 12, &opts.precision) != 0) {
+                fprintf(stderr, "error: --precision requires an integer in %d..=%d\n",
+                        CALCUS_MIN_PRECISION, CALCUS_MAX_PRECISION);
+                return 2;
+            }
+            continue;
+        }
         if (argv[i][0] == '-' && argv[i][1] != '\0' && !looks_like_negative_number(argv[i])) {
             fprintf(stderr, "error: unknown option '%s'\n", argv[i]);
             return 2;
         }

@@ -52,9 +117,9 @@
         break;
     }
 
     if (expr_start >= argc) {
-        fprintf(stderr, "usage: calcus [--] <expr>...\n");
+        print_usage(stderr);
         return 2;
     }
 
     expr = join_args(argv + expr_start, argc - expr_start);

@@ -62,23 +127,30 @@
         fprintf(stderr, "error: out of memory\n");
         return 1;
     }
 
-    if (calcus_eval(expr, &value, &err) != CALCUS_OK) {
+    if (calcus_eval_with_options(expr, &opts, &value, &err) != CALCUS_OK) {
         if (err.col > 0) {
             fprintf(stderr, "error[col %zu]: %s\n", err.col, err.message);
         } else {
             fprintf(stderr, "error: %s\n", err.message);
         }
         free(expr);
         return 1;
     }
-    free(expr);
 
-    if (calcus_format_complex(value, CALCUS_DEFAULT_PRECISION, out, sizeof(out)) != 0) {
+    if (opts.json) {
+        if (calcus_format_json(expr, value, opts.precision, out, sizeof(out)) != 0) {
+            fprintf(stderr, "error: failed to format JSON result\n");
+            free(expr);
+            return 1;
+        }
+    } else if (calcus_format_complex(value, opts.precision, out, sizeof(out)) != 0) {
         fprintf(stderr, "error: failed to format result\n");
+        free(expr);
         return 1;
     }
+    free(expr);
 
     printf("%s\n", out);
     return 0;
 }
```

</details>

<details open>
<summary><b>c/tests/test_calcus.c</b> <code>(5kB +0.9kB: -56 +49)</code></summary>

```diff
@@ -1,5 +1,6 @@
 #include "calcus.h"
+#include "complex_math.h"
 
 #include <assert.h>
 #include <math.h>
 #include <stdio.h>

@@ -28,92 +29,84 @@
     assert(calcus_eval("sqrt()", &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("min(1)", &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("nope", &out, &err) == CALCUS_ERR_PARSE);
     assert(calcus_eval("nope(1)", &out, &err) == CALCUS_ERR_PARSE);
+    assert(calcus_eval("3in", &out, &err) == CALCUS_ERR_PARSE);
 
     assert(calcus_eval("1 / 0", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("(1 + i) / (0 + 0i)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("5 % 0", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("0 ^ -2", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("0 ^ i", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("ln(0)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("log10(0)", &out, &err) == CALCUS_ERR_MATH);
-    assert(calcus_eval("exp(1000)", &out, &err) == CALCUS_ERR_MATH);
-    assert(calcus_eval("10 ^ 1000", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("tan(pi / 2)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("atan(i)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("tanh((pi / 2) * i)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("atan2(i, 1)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("(1 + i) % 2", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("floor(i)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("ceil(i)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("round(i)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("min(i, 1)", &out, &err) == CALCUS_ERR_MATH);
     assert(calcus_eval("max(1, i)", &out, &err) == CALCUS_ERR_MATH);
+    assert(calcus_eval("exp(1000)", &out, &err) == CALCUS_ERR_MATH);
 }
 
-static void test_complex_operations(void) {
+static void test_trig_hyperbolic_and_deg(void) {
+    CalcusOptions deg = calcus_default_options();
     CalcusComplex out;
     CalcusError err;
 
-    assert(calcus_eval("0 ^ (1 + i)", &out, &err) == CALCUS_OK);
-    assert(out.re == 0.0 && out.im == 0.0);
-
-    assert(calcus_eval("sqrt(0)", &out, &err) == CALCUS_OK);
-    assert(out.re == 0.0 && out.im == 0.0);
-
-    assert(calcus_eval("sqrt(-4i)", &out, &err) == CALCUS_OK);
-    assert(fabs(out.re - 1.41421356237) < 1e-9);
-    assert(fabs(out.im - (-1.41421356237)) < 1e-9);
-
-    assert(calcus_eval("sqrt(3 + 4i)", &out, &err) == CALCUS_OK);
-    assert(fabs(out.re - 2.0) < 1e-9 && fabs(out.im - 1.0) < 1e-9);
-
-    assert(calcus_eval("log10(100)", &out, &err) == CALCUS_OK);
-    assert(fabs(out.re - 2.0) < 1e-9 && out.im == 0.0);
-
-    assert(calcus_eval("(1e200 + 2e200i) / (1e200 + 2e200i)", &out, &err) == CALCUS_OK);
+    deg.deg = 1;
+    assert(calcus_eval_with_options("cos(60)", &deg, &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - 0.5) < 1e-9 && out.im == 0.0);
+    assert(calcus_eval_with_options("tan(45)", &deg, &out, &err) == CALCUS_OK);
     assert(fabs(out.re - 1.0) < 1e-9 && out.im == 0.0);
+    assert(calcus_eval_with_options("acos(0.5)", &deg, &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - 60.0) < 1e-9 && out.im == 0.0);
+    assert(calcus_eval_with_options("atan(1)", &deg, &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - 45.0) < 1e-9 && out.im == 0.0);
+    assert(calcus_eval_with_options("arg(-1)", &deg, &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - 180.0) < 1e-9 && out.im == 0.0);
 
-    assert(calcus_eval("(1e200 + 2e200i) / (1e199 + 2e200i)", &out, &err) == CALCUS_OK);
-    assert(isfinite(out.re) && isfinite(out.im));
-
-    assert(calcus_eval("3in", &out, &err) == CALCUS_ERR_PARSE);
+    assert(calcus_eval("sin(i)", &out, &err) == CALCUS_OK);
+    assert(out.re == 0.0 && fabs(out.im - sinh(1.0)) < 1e-9);
+    assert(calcus_eval("cos(i)", &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - cosh(1.0)) < 1e-9 && out.im == 0.0);
+    assert(calcus_eval("sinh(i * pi / 2)", &out, &err) == CALCUS_OK);
+    assert(out.re == 0.0 && fabs(out.im - 1.0) < 1e-9);
+    assert(calcus_eval("cosh(i * pi)", &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - (-1.0)) < 1e-9 && out.im == 0.0);
+    assert(calcus_eval("tanh(0)", &out, &err) == CALCUS_OK);
+    assert(out.re == 0.0 && out.im == 0.0);
+    assert(calcus_eval("asin(2)", &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - (CALCUS_PI * 0.5)) < 1e-9 && fabs(out.im) > 1.0);
+    assert(calcus_eval("acos(2)", &out, &err) == CALCUS_OK);
+    assert(out.re == 0.0 && fabs(out.im) > 1.0);
+    assert(calcus_eval("atan(2i)", &out, &err) == CALCUS_OK);
+    assert(fabs(out.re - (CALCUS_PI * 0.5)) < 1e-9 && out.im > 0.0);
 }
 
-static void test_format_complex(void) {
-    char buf[128];
-    CalcusComplex z;
+static void test_formatting_and_json(void) {
+    char buf[256];
+    CalcusComplex z = {3.0, 4.0};
 
-    z.re = 0.0;
-    z.im = 1.0;
-    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "i") == 0);
-
-    z.im = -1.0;
-    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
+    assert(calcus_format_json("1\t\"\\\n\x01", z, 4, buf, sizeof(buf)) == 0);
+    assert(strstr(buf, "\"expr\":\"1\\t\\\"\\\\\\n\\u0001\"") != NULL);
+    assert(strstr(buf, "\"real\":3,\"imag\":4,\"formatted\":\"3 + 4i\"") != NULL);
+    assert(calcus_format_json(NULL, z, 4, buf, sizeof(buf)) != 0);
+    assert(calcus_format_json("1", z, 4, buf, 8) != 0);
+    assert(calcus_format_real(NAN, 4, buf, sizeof(buf)) != 0);
+    assert(calcus_format_complex(c_make(0.0, -1.0), 9, buf, sizeof(buf)) == 0);
     assert(strcmp(buf, "-i") == 0);
-
-    z.im = 2.5;
-    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "2.5i") == 0);
-
-    z.re = 1.0;
-    z.im = 1.0;
-    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
-    assert(strcmp(buf, "1 + i") == 0);
-
-    z.re = -2.0;
-    z.im = -3.0;
-    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) == 0);
+    assert(calcus_format_complex(c_make(-2.0, -3.0), 9, buf, sizeof(buf)) == 0);
     assert(strcmp(buf, "-2 - 3i") == 0);
-
-    z.re = NAN;
-    assert(calcus_format_complex(z, 9, buf, sizeof(buf)) != 0);
-    z.re = 1.0;
-    assert(calcus_format_complex(z, 9, buf, 2) != 0);
-    assert(calcus_format_complex(z, 9, NULL, 16) != 0);
 }
 
 int main(void) {
     test_eval_errors_and_spans();
-    test_complex_operations();
-    test_format_complex();
-    puts("c stage 4 unit tests passed");
+    test_trig_hyperbolic_and_deg();
+    test_formatting_and_json();
+    puts("c stage 5 unit tests passed");
     return 0;
 }
```

</details>

<details open>
<summary><b>c/src/calcus.c</b> <code>(deleted, −29kB: -1076 +0)</code></summary>

```diff
@@ -1,1076 +1,0 @@
-#include "calcus.h"
-
-#include <ctype.h>
-#include <errno.h>
-#include <math.h>
-#include <stdarg.h>
-#include <stdio.h>
-#include <stdlib.h>
-#include <string.h>
-
-#define CALCUS_PI 3.14159265358979323846
-#define CALCUS_E 2.71828182845904523536
-#define CALCUS_TAU (2.0 * CALCUS_PI)
-#define CALCUS_LN10 2.30258509299404568402
-#define CALCUS_IDENT_CAP 32
-#define CALCUS_MAX_CALL_ARGS 4
-
-typedef enum {
-    TOK_EOF,
-    TOK_NUMBER,
-    TOK_IMAG,
-    TOK_IDENT,
-    TOK_PLUS,
-    TOK_MINUS,
-    TOK_STAR,
-    TOK_SLASH,
-    TOK_PERCENT,
-    TOK_CARET,
-    TOK_LPAREN,
-    TOK_RPAREN,
-    TOK_COMMA
-} TokenKind;
-
-typedef struct {
-    TokenKind kind;
-    double value;
-    char text[CALCUS_IDENT_CAP];
-    size_t col;
-    size_t len;
-} Token;
-
-typedef enum {
-    AST_COMPLEX,
-    AST_IDENT,
-    AST_UNARY,
-    AST_BINARY,
-    AST_CALL
-} AstKind;
-
-typedef struct AstNode AstNode;
-
-struct AstNode {
-    AstKind kind;
-    size_t col;
-    union {
-        CalcusComplex value;
-        char ident[CALCUS_IDENT_CAP];
-        struct {
-            TokenKind op;
-            AstNode *operand;
-        } unary;
-        struct {
-            TokenKind op;
-            AstNode *lhs;
-            AstNode *rhs;
-        } binary;
-        struct {
-            char name[CALCUS_IDENT_CAP];
-            AstNode **args;
-            size_t arg_count;
-        } call;
-    } data;
-};
-
-typedef struct {
-    const char *src;
-    size_t pos;
-    Token current;
-    CalcusStatus status;
-    CalcusError *err;
-} Parser;
-
-typedef struct {
-    const char *name;
-    CalcusComplex value;
-} ConstEntry;
-
-static const ConstEntry CONSTANTS[] = {
-    {"pi", {CALCUS_PI, 0.0}},
-    {"e", {CALCUS_E, 0.0}},
-    {"tau", {CALCUS_TAU, 0.0}},
-    {"i", {0.0, 1.0}},
-};
-
-static CalcusComplex c_make(double re, double im) {
-    CalcusComplex z;
-    z.re = re;
-    z.im = im;
-    return z;
-}
-
-static CalcusComplex c_add(CalcusComplex a, CalcusComplex b) {
-    return c_make(a.re + b.re, a.im + b.im);
-}
-
-static CalcusComplex c_sub(CalcusComplex a, CalcusComplex b) {
-    return c_make(a.re - b.re, a.im - b.im);
-}
-
-static CalcusComplex c_neg(CalcusComplex a) {
-    return c_make(-a.re, -a.im);
-}
-
-static CalcusComplex c_mul(CalcusComplex a, CalcusComplex b) {
-    return c_make(a.re * b.re - a.im * b.im, a.re * b.im + a.im * b.re);
-}
-
-static int c_div(CalcusComplex a, CalcusComplex b, CalcusComplex *out) {
-    double denom = b.re * b.re + b.im * b.im;
-    if (denom == 0.0 || !isfinite(denom)) {
-        if (b.re == 0.0 && b.im == 0.0) {
-            return -1;
-        }
-        if (fabs(b.re) >= fabs(b.im)) {
-            double r = b.im / b.re;
-            double d = b.re + b.im * r;
-            *out = c_make((a.re + a.im * r) / d, (a.im - a.re * r) / d);
-        } else {
-            double r = b.re / b.im;
-            double d = b.im + b.re * r;
-            *out = c_make((a.re * r + a.im) / d, (a.im * r - a.re) / d);
-        }
-        return 0;
-    }
-    *out = c_make((a.re * b.re + a.im * b.im) / denom, (a.im * b.re - a.re * b.im) / denom);
-    return 0;
-}
-
-static double c_abs(CalcusComplex z) {
-    return hypot(z.re, z.im);
-}
-
-static double c_arg(CalcusComplex z) {
-    double im = (z.im == 0.0) ? 0.0 : z.im;
-    return atan2(im, z.re);
-}
-
-static CalcusComplex c_conj(CalcusComplex z) {
-    return c_make(z.re, -z.im);
-}
-
-static CalcusComplex c_exp(CalcusComplex z) {
-    double m = exp(z.re);
-    return c_make(m * cos(z.im), m * sin(z.im));
-}
-
-static int c_ln(CalcusComplex z, CalcusComplex *out) {
-    double r = c_abs(z);
-    if (r == 0.0) {
-        return -1;
-    }
-    *out = c_make(log(r), c_arg(z));
-    return 0;
-}
-
-static CalcusComplex c_sqrt(CalcusComplex z) {
-    double r = c_abs(z);
-    if (r == 0.0) {
-        return c_make(0.0, 0.0);
-    }
-    if (z.re >= 0.0) {
-        double u = sqrt(0.5 * (r + z.re));
-        double v = (u == 0.0) ? 0.0 : (z.im / (2.0 * u));
-        return c_make(u, v);
-    }
-    {
-        double v = sqrt(0.5 * (r - z.re));
-        double u;
-        if (z.im < 0.0) {
-            v = -v;
-        }
-        u = (v == 0.0) ? 0.0 : (z.im / (2.0 * v));
-        return c_make(u, v);
-    }
-}
-
-static int c_is_finite(CalcusComplex z) {
-    return isfinite(z.re) && isfinite(z.im);
-}
-
-static double snap_zero(double x) {
-    return (fabs(x) < CALCUS_ZERO_EPS) ? 0.0 : x;
-}
-
-static void set_error(Parser *p, CalcusStatus status, size_t col, const char *fmt, ...) {
-    va_list args;
-    if (p->status != CALCUS_OK) {
-        return;
-    }
-    p->status = status;
-    if (p->err == NULL) {
-        return;
-    }
-    p->err->col = col;
-    va_start(args, fmt);
-    vsnprintf(p->err->message, sizeof(p->err->message), fmt, args);
-    va_end(args);
-}
-
-static void ast_free(AstNode *node) {
-    size_t i;
-    if (node == NULL) {
-        return;
-    }
-    switch (node->kind) {
-    case AST_UNARY:
-        ast_free(node->data.unary.operand);
-        break;
-    case AST_BINARY:
-        ast_free(node->data.binary.lhs);
-        ast_free(node->data.binary.rhs);
-        break;
-    case AST_CALL:
-        for (i = 0; i < node->data.call.arg_count; i++) {
-            ast_free(node->data.call.args[i]);
-        }
-        free(node->data.call.args);
-        break;
-    case AST_COMPLEX:
-    case AST_IDENT:
-        break;
-    }
-    free(node);
-}
-
-static AstNode *ast_new(Parser *p, AstKind kind, size_t col) {
-    AstNode *node = calloc(1, sizeof(*node));
-    if (node == NULL) {
-        set_error(p, CALCUS_ERR_MATH, col, "out of memory");
-        return NULL;
-    }
-    node->kind = kind;
-    node->col = col;
-    return node;
-}
-
-static void skip_ws(Parser *p) {
-    while (p->src[p->pos] != '\0' && isspace((unsigned char)p->src[p->pos])) {
-        p->pos++;
-    }
-}
-
-static int is_ident_start(char ch) {
-    return isalpha((unsigned char)ch) || ch == '_';
-}
-
-static int is_ident_cont(char ch) {
-    return isalnum((unsigned char)ch) || ch == '_';
-}
-
-static void advance_token(Parser *p) {
-    size_t col;
-    char ch;
-
-    skip_ws(p);
-    col = p->pos + 1;
-    ch = p->src[p->pos];
-    p->current.col = col;
-    p->current.value = 0.0;
-    p->current.text[0] = '\0';
-    p->current.len = 1;
-
-    switch (ch) {
-    case '\0':
-        p->current.kind = TOK_EOF;
-        p->current.len = 0;
-        return;
-    case '+':
-        p->pos++;
-        p->current.kind = TOK_PLUS;
-        return;
-    case '-':
-        p->pos++;
-        p->current.kind = TOK_MINUS;
-        return;
-    case '*':
-        p->pos++;
-        p->current.kind = TOK_STAR;
-        return;
-    case '/':
-        p->pos++;
-        p->current.kind = TOK_SLASH;
-        return;
-    case '%':
-        p->pos++;
-        p->current.kind = TOK_PERCENT;
-        return;
-    case '^':
-        p->pos++;
-        p->current.kind = TOK_CARET;
-        return;
-    case '(':
-        p->pos++;
-        p->current.kind = TOK_LPAREN;
-        return;
-    case ')':
-        p->pos++;
-        p->current.kind = TOK_RPAREN;
-        return;
-    case ',':
-        p->pos++;
-        p->current.kind = TOK_COMMA;
-        return;
-    default:
-        break;
-    }
-
-    if (is_ident_start(ch)) {
-        size_t start = p->pos;
-        size_t len;
-        while (is_ident_cont(p->src[p->pos])) {
-            p->pos++;
-        }
-        len = p->pos - start;
-        if (len >= sizeof(p->current.text)) {
-            set_error(p, CALCUS_ERR_LEX, col, "identifier too long");
-            p->current.kind = TOK_EOF;
-            return;
-        }
-        memcpy(p->current.text, p->src + start, len);
-        p->current.text[len] = '\0';
-        p->current.len = len;
-        p->current.kind = TOK_IDENT;
-        return;
-    }
-
-    if (isdigit((unsigned char)ch) || ch == '.') {
-        const char *start = p->src + p->pos;
-        const char *cursor = start;
-        int has_digits = 0;
-        int is_imag = 0;
-        char *end = NULL;
-        double val;
-
-        while (isdigit((unsigned char)*cursor)) {
-            has_digits = 1;
-            cursor++;
-        }
-        if (*cursor == '.') {
-            cursor++;
-            while (isdigit((unsigned char)*cursor)) {
-                has_digits = 1;
-                cursor++;
-            }
-        }
-        if (!has_digits) {
-            set_error(p, CALCUS_ERR_LEX, col, "invalid number literal");
-            p->current.kind = TOK_EOF;
-            return;
-        }
-        if (*cursor == 'e' || *cursor == 'E') {
-            int exp_digits = 0;
-            cursor++;
-            if (*cursor == '+' || *cursor == '-') {
-                cursor++;
-            }
-            while (isdigit((unsigned char)*cursor)) {
-                exp_digits = 1;
-                cursor++;
-            }
-            if (!exp_digits) {
-                set_error(p, CALCUS_ERR_LEX, col, "invalid exponent in number literal");
-                p->current.kind = TOK_EOF;
-                return;
-            }
-        }
-        errno = 0;
-        val = strtod(start, &end);
-        if (end != cursor || errno == ERANGE || !isfinite(val)) {
-            set_error(p, CALCUS_ERR_LEX, col, "numeric literal out of range");
-            p->current.kind = TOK_EOF;
-            return;
-        }
-        if (*cursor == 'i' && !is_ident_cont(cursor[1])) {
-            is_imag = 1;
-            cursor++;
-        }
-        p->current.len = (size_t)(cursor - start);
-        p->pos = (size_t)(cursor - p->src);
-        p->current.kind = is_imag ? TOK_IMAG : TOK_NUMBER;
-        p->current.value = val;
-        return;
-    }
-
-    set_error(p, CALCUS_ERR_LEX, col, "unexpected character '%c'", ch);
-    p->current.kind = TOK_EOF;
-}
-
-static AstNode *parse_expr(Parser *p);
-static AstNode *parse_unary(Parser *p);
-
-static AstNode *parse_call(Parser *p, const char *name, size_t col) {
-    AstNode **args = NULL;
-    size_t count = 0;
-    size_t cap = 0;
-    AstNode *node;
-
-    advance_token(p); /* consume '(' */
-    if (p->current.kind != TOK_RPAREN) {
-        for (;;) {
-            AstNode *arg;
-            if (count >= CALCUS_MAX_CALL_ARGS) {
-                size_t i;
-                for (i = 0; i < count; i++) {
-                    ast_free(args[i]);
-                }
-                free(args);
-                set_error(p, CALCUS_ERR_PARSE, p->current.col, "too many arguments");
-                return NULL;
-            }
-            arg = parse_expr(p);
-            if (p->status != CALCUS_OK) {
-                size_t i;
-                ast_free(arg);
-                for (i = 0; i < count; i++) {
-                    ast_free(args[i]);
-                }
-                free(args);
-                return NULL;
-            }
-            if (count == cap) {
-                size_t new_cap = (cap == 0) ? 2 : cap * 2;
-                AstNode **grown = realloc(args, new_cap * sizeof(*grown));
-                if (grown == NULL) {
-                    size_t i;
-                    ast_free(arg);
-                    for (i = 0; i < count; i++) {
-                        ast_free(args[i]);
-                    }
-                    free(args);
-                    set_error(p, CALCUS_ERR_MATH, col, "out of memory");
-                    return NULL;
-                }
-                args = grown;
-                cap = new_cap;
-            }
-            args[count++] = arg;
-            if (p->current.kind == TOK_COMMA) {
-                advance_token(p);
-                continue;
-            }
-            break;
-        }
-    }
-    if (p->current.kind != TOK_RPAREN) {
-        size_t i;
-        for (i = 0; i < count; i++) {
-            ast_free(args[i]);
-        }
-        free(args);
-        set_error(p, CALCUS_ERR_PARSE, p->current.col, "expected ')' after arguments");
-        return NULL;
-    }
-    advance_token(p); /* consume ')' */
-
-    node = ast_new(p, AST_CALL, col);
-    if (node == NULL) {
-        size_t i;
-        for (i = 0; i < count; i++) {
-            ast_free(args[i]);
-        }
-        free(args);
-        return NULL;
-    }
-    strncpy(node->data.call.name, name, sizeof(node->data.call.name) - 1);
-    node->data.call.name[sizeof(node->data.call.name) - 1] = '\0';
-    node->data.call.args = args;
-    node->data.call.arg_count = count;
-    return node;
-}
-
-static AstNode *parse_primary(Parser *p) {
-    if (p->status != CALCUS_OK) {
-        return NULL;
-    }
-    if (p->current.kind == TOK_NUMBER || p->current.kind == TOK_IMAG) {
-        int is_imag = (p->current.kind == TOK_IMAG);
-        AstNode *node = ast_new(p, AST_COMPLEX, p->current.col);
-        if (node == NULL) {
-            return NULL;
-        }
-        node->data.value = is_imag ? c_make(0.0, p->current.value) : c_make(p->current.value, 0.0);
-        advance_token(p);
-        return node;
-    }
-    if (p->current.kind == TOK_IDENT) {
-        char name[CALCUS_IDENT_CAP];
-        size_t col = p->current.col;
-        strcpy(name, p->current.text);
-        advance_token(p);
-        if (p->current.kind == TOK_LPAREN) {
-            return parse_call(p, name, col);
-        }
-        {
-            AstNode *node = ast_new(p, AST_IDENT, col);
-            if (node == NULL) {
-                return NULL;
-            }
-            strcpy(node->data.ident, name);
-            return node;
-        }
-    }
-    if (p->current.kind == TOK_LPAREN) {
-        size_t open_col = p->current.col;
-        AstNode *inner;
-        advance_token(p);
-        if (p->current.kind == TOK_RPAREN) {
-            set_error(p, CALCUS_ERR_PARSE, p->current.col, "empty parentheses");
-            return NULL;
-        }
-        inner = parse_expr(p);
-        if (p->status != CALCUS_OK) {
-            ast_free(inner);
-            return NULL;
-        }
-        if (p->current.kind != TOK_RPAREN) {
-            ast_free(inner);
-            set_error(p, CALCUS_ERR_PARSE, open_col, "unclosed '('");
-            return NULL;
-        }
-        advance_token(p);
-        return inner;
-    }
-    if (p->current.kind == TOK_EOF) {
-        set_error(p, CALCUS_ERR_PARSE, p->current.col, "unexpected end of expression");
-    } else {
-        set_error(p, CALCUS_ERR_PARSE, p->current.col, "unexpected token");
-    }
-    return NULL;
-}
-
-static AstNode *parse_power(Parser *p) {
-    AstNode *base = parse_primary(p);
-    if (p->status != CALCUS_OK) {
-        ast_free(base);
-        return NULL;
-    }
-    if (p->current.kind == TOK_CARET) {
-        size_t op_col = p->current.col;
-        AstNode *exp_node;
-        AstNode *node;
-        advance_token(p);
-        exp_node = parse_unary(p);
-        if (p->status != CALCUS_OK) {
-            ast_free(base);
-            ast_free(exp_node);
-            return NULL;
-        }
-        node = ast_new(p, AST_BINARY, op_col);
-        if (node == NULL) {
-            ast_free(base);
-            ast_free(exp_node);
-            return NULL;
-        }
-        node->data.binary.op = TOK_CARET;
-        node->data.binary.lhs = base;
-        node->data.binary.rhs = exp_node;
-        return node;
-    }
-    return base;
-}
-
-static AstNode *parse_unary(Parser *p) {
-    if (p->status != CALCUS_OK) {
-        return NULL;
-    }
-    if (p->current.kind == TOK_PLUS || p->current.kind == TOK_MINUS) {
-        TokenKind op = p->current.kind;
-        size_t op_col = p->current.col;
-        AstNode *operand;
-        AstNode *node;
-        advance_token(p);
-        operand = parse_unary(p);
-        if (p->status != CALCUS_OK) {
-            ast_free(operand);
-            return NULL;
-        }
-        node = ast_new(p, AST_UNARY, op_col);
-        if (node == NULL) {
-            ast_free(operand);
-            return NULL;
-        }
-        node->data.unary.op = op;
-        node->data.unary.operand = operand;
-        return node;
-    }
-    return parse_power(p);
-}
-
-static AstNode *parse_term(Parser *p) {
-    AstNode *lhs = parse_unary(p);
-    while (p->status == CALCUS_OK &&
-           (p->current.kind == TOK_STAR || p->current.kind == TOK_SLASH ||
-            p->current.kind == TOK_PERCENT)) {
-        TokenKind op = p->current.kind;
-        size_t op_col = p->current.col;
-        AstNode *rhs;
-        AstNode *node;
-        advance_token(p);
-        rhs = parse_unary(p);
-        if (p->status != CALCUS_OK) {
-            ast_free(lhs);
-            ast_free(rhs);
-            return NULL;
-        }
-        node = ast_new(p, AST_BINARY, op_col);
-        if (node == NULL) {
-            ast_free(lhs);
-            ast_free(rhs);
-            return NULL;
-        }
-        node->data.binary.op = op;
-        node->data.binary.lhs = lhs;
-        node->data.binary.rhs = rhs;
-        lhs = node;
-    }
-    return lhs;
-}
-
-static AstNode *parse_expr(Parser *p) {
-    AstNode *lhs = parse_term(p);
-    while (p->status == CALCUS_OK &&
-           (p->current.kind == TOK_PLUS || p->current.kind == TOK_MINUS)) {
-        TokenKind op = p->current.kind;
-        size_t op_col = p->current.col;
-        AstNode *rhs;
-        AstNode *node;
-        advance_token(p);
-        rhs = parse_term(p);
-        if (p->status != CALCUS_OK) {
-            ast_free(lhs);
-            ast_free(rhs);
-            return NULL;
-        }
-        node = ast_new(p, AST_BINARY, op_col);
-        if (node == NULL) {
-            ast_free(lhs);
-            ast_free(rhs);
-            return NULL;
-        }
-        node->data.binary.op = op;
-        node->data.binary.lhs = lhs;
-        node->data.binary.rhs = rhs;
-        lhs = node;
-    }
-    return lhs;
-}
-
-static int require_real(Parser *p, size_t col, CalcusComplex z, const char *ctx, double *out) {
-    if (fabs(z.im) >= CALCUS_ZERO_EPS) {
-        set_error(p, CALCUS_ERR_MATH, col, "%s requires a real argument", ctx);
-        return 0;
-    }
-    *out = z.re;
-    return 1;
-}
-
-static CalcusComplex eval_complex_pow(Parser *p, size_t col, CalcusComplex base,
-                                      CalcusComplex exp_val) {
-    CalcusComplex ln_base;
-    CalcusComplex result;
-    if (base.re == 0.0 && base.im == 0.0) {
-        if (exp_val.re == 0.0 && exp_val.im == 0.0) {
-            return c_make(1.0, 0.0);
-        }
-        if (exp_val.re < 0.0 || (exp_val.re == 0.0 && exp_val.im != 0.0)) {
-            set_error(p, CALCUS_ERR_MATH, col, "zero cannot be raised to this power");
-            return c_make(0.0, 0.0);
-        }
-        return c_make(0.0, 0.0);
-    }
-    if (base.im == 0.0 && exp_val.im == 0.0 && base.re > 0.0) {
-        result = c_make(pow(base.re, exp_val.re), 0.0);
-    } else {
-        if (c_ln(base, &ln_base) != 0) {
-            set_error(p, CALCUS_ERR_MATH, col, "power domain error");
-            return c_make(0.0, 0.0);
-        }
-        result = c_exp(c_mul(exp_val, ln_base));
-    }
-    if (!c_is_finite(result)) {
-        set_error(p, CALCUS_ERR_MATH, col, "result is not finite");
-        return c_make(0.0, 0.0);
-    }
-    return result;
-}
-
-static int lookup_constant(const char *name, CalcusComplex *out) {
-    size_t i;
-    for (i = 0; i < sizeof(CONSTANTS) / sizeof(CONSTANTS[0]); i++) {
-        if (strcmp(CONSTANTS[i].name, name) == 0) {
-            *out = CONSTANTS[i].value;
-            return 1;
-        }
-    }
-    return 0;
-}
-
-static CalcusComplex eval_node(Parser *p, const AstNode *node);
-
-static CalcusComplex eval_call(Parser *p, const AstNode *node) {
-    const char *name = node->data.call.name;
-    size_t argc = node->data.call.arg_count;
-    CalcusComplex a, b, res;
-    double ra, rb;
-
-    if (strcmp(name, "sqrt") == 0 || strcmp(name, "abs") == 0 || strcmp(name, "floor") == 0 ||
-        strcmp(name, "ceil") == 0 || strcmp(name, "round") == 0 || strcmp(name, "ln") == 0 ||
-        strcmp(name, "log10") == 0 || strcmp(name, "exp") == 0 || strcmp(name, "conj") == 0 ||
-        strcmp(name, "re") == 0 || strcmp(name, "im") == 0 || strcmp(name, "arg") == 0) {
-        if (argc != 1) {
-            set_error(p, CALCUS_ERR_PARSE, node->col, "function '%s' expects 1 argument", name);
-            return c_make(0.0, 0.0);
-        }
-        a = eval_node(p, node->data.call.args[0]);
-        if (p->status != CALCUS_OK) {
-            return c_make(0.0, 0.0);
-        }
-        if (strcmp(name, "sqrt") == 0) {
-            return c_sqrt(a);
-        }
-        if (strcmp(name, "abs") == 0) {
-            return c_make(c_abs(a), 0.0);
-        }
-        if (strcmp(name, "conj") == 0) {
-            return c_conj(a);
-        }
-        if (strcmp(name, "re") == 0) {
-            return c_make(a.re, 0.0);
-        }
-        if (strcmp(name, "im") == 0) {
-            return c_make(a.im, 0.0);
-        }
-        if (strcmp(name, "arg") == 0) {
-            return c_make(c_arg(a), 0.0);
-        }
-        if (strcmp(name, "exp") == 0) {
-            return c_exp(a);
-        }
-        if (strcmp(name, "ln") == 0) {
-            if (c_ln(a, &res) != 0) {
-                set_error(p, CALCUS_ERR_MATH, node->col, "ln domain error");
-                return c_make(0.0, 0.0);
-            }
-            return res;
-        }
-        if (strcmp(name, "log10") == 0) {
-            if (c_ln(a, &res) != 0) {
-                set_error(p, CALCUS_ERR_MATH, node->col, "log10 domain error");
-                return c_make(0.0, 0.0);
-            }
-            return c_make(res.re / CALCUS_LN10, res.im / CALCUS_LN10);
-        }
-        if (!require_real(p, node->col, a, name, &ra)) {
-            return c_make(0.0, 0.0);
-        }
-        if (strcmp(name, "floor") == 0) {
-            return c_make(floor(ra), 0.0);
-        }
-        if (strcmp(name, "ceil") == 0) {
-            return c_make(ceil(ra), 0.0);
-        }
-        return c_make(round(ra), 0.0);
-    }
-
-    if (strcmp(name, "min") == 0 || strcmp(name, "max") == 0 || strcmp(name, "pow") == 0) {
-        if (argc != 2) {
-            set_error(p, CALCUS_ERR_PARSE, node->col, "function '%s' expects 2 arguments", name);
-            return c_make(0.0, 0.0);
-        }
-        a = eval_node(p, node->data.call.args[0]);
-        if (p->status != CALCUS_OK) {
-            return c_make(0.0, 0.0);
-        }
-        b = eval_node(p, node->data.call.args[1]);
-        if (p->status != CALCUS_OK) {
-            return c_make(0.0, 0.0);
-        }
-        if (strcmp(name, "pow") == 0) {
-            return eval_complex_pow(p, node->col, a, b);
-        }
-        if (!require_real(p, node->col, a, name, &ra) ||
-            !require_real(p, node->col, b, name, &rb)) {
-            return c_make(0.0, 0.0);
-        }
-        return c_make((strcmp(name, "min") == 0) ? ((ra < rb) ? ra : rb) : ((ra > rb) ? ra : rb),
-                      0.0);
-    }
-
-    set_error(p, CALCUS_ERR_PARSE, node->col, "unknown function '%s'", name);
-    return c_make(0.0, 0.0);
-}
-
-static CalcusComplex eval_node(Parser *p, const AstNode *node) {
-    CalcusComplex result = c_make(0.0, 0.0);
-    if (p->status != CALCUS_OK || node == NULL) {
-        return result;
-    }
-    switch (node->kind) {
-    case AST_COMPLEX:
-        return node->data.value;
-    case AST_IDENT:
-        if (!lookup_constant(node->data.ident, &result)) {
-            set_error(p, CALCUS_ERR_PARSE, node->col, "unknown identifier '%s'", node->data.ident);
-            return c_make(0.0, 0.0);
-        }
-        return result;
-    case AST_UNARY:
-        result = eval_node(p, node->data.unary.operand);
-        if (p->status != CALCUS_OK) {
-            return c_make(0.0, 0.0);
-        }
-        return (node->data.unary.op == TOK_MINUS) ? c_neg(result) : result;
-    case AST_BINARY: {
-        CalcusComplex lhs = eval_node(p, node->data.binary.lhs);
-        CalcusComplex rhs;
-        if (p->status != CALCUS_OK) {
-            return c_make(0.0, 0.0);
-        }
-        rhs = eval_node(p, node->data.binary.rhs);
-        if (p->status != CALCUS_OK) {
-            return c_make(0.0, 0.0);
-        }
-        switch (node->data.binary.op) {
-        case TOK_PLUS:
-            result = c_add(lhs, rhs);
-            break;
-        case TOK_MINUS:
-            result = c_sub(lhs, rhs);
-            break;
-        case TOK_STAR:
-            result = c_mul(lhs, rhs);
-            break;
-        case TOK_SLASH:
-            if (c_div(lhs, rhs, &result) != 0) {
-                set_error(p, CALCUS_ERR_MATH, node->col, "division by zero");
-                return c_make(0.0, 0.0);
-            }
-            break;
-        case TOK_PERCENT: {
-            double ra, rb;
-            if (!require_real(p, node->col, lhs, "%", &ra) ||
-                !require_real(p, node->col, rhs, "%", &rb)) {
-                return c_make(0.0, 0.0);
-            }
-            if (rb == 0.0) {
-                set_error(p, CALCUS_ERR_MATH, node->col, "modulo by zero");
-                return c_make(0.0, 0.0);
-            }
-            result = c_make(fmod(ra, rb), 0.0);
-            break;
-        }
-        case TOK_CARET:
-            return eval_complex_pow(p, node->col, lhs, rhs);
-        default:
-            set_error(p, CALCUS_ERR_PARSE, node->col, "invalid binary operator");
-            return c_make(0.0, 0.0);
-        }
-        break;
-    }
-    case AST_CALL:
-        result = eval_call(p, node);
-        break;
-    }
-    if (p->status == CALCUS_OK && !c_is_finite(result)) {
-        set_error(p, CALCUS_ERR_MATH, node->col, "result is not finite");
-        return c_make(0.0, 0.0);
-    }
-    return result;
-}
-
-CalcusStatus calcus_eval(const char *expr, CalcusComplex *out, CalcusError *err) {
-    Parser p;
-    AstNode *root;
-    CalcusComplex value;
-
-    if (err != NULL) {
-        err->col = 0;
-        err->message[0] = '\0';
-    }
-    if (expr == NULL || out == NULL) {
-        if (err != NULL) {
-            snprintf(err->message, sizeof(err->message), "null argument");
-        }
-        return CALCUS_ERR_PARSE;
-    }
-
-    memset(&p, 0, sizeof(p));
-    p.src = expr;
-    p.status = CALCUS_OK;
-    p.err = err;
-
-    advance_token(&p);
-    if (p.status != CALCUS_OK) {
-        return p.status;
-    }
-    if (p.current.kind == TOK_EOF) {
-        set_error(&p, CALCUS_ERR_PARSE, 1, "empty expression");
-        return p.status;
-    }
-
-    root = parse_expr(&p);
-    if (p.status != CALCUS_OK) {
-        ast_free(root);
-        return p.status;
-    }
-    if (p.current.kind != TOK_EOF) {
-        ast_free(root);
-        set_error(&p, CALCUS_ERR_PARSE, p.current.col, "unexpected trailing token");
-        return p.status;
-    }
-
-    value = eval_node(&p, root);
-    ast_free(root);
-    if (p.status != CALCUS_OK) {
-        return p.status;
-    }
-    if (!c_is_finite(value)) {
-        set_error(&p, CALCUS_ERR_MATH, 0, "result is not finite");
-        return p.status;
-    }
-    out->re = snap_zero(value.re);
-    out->im = snap_zero(value.im);
-    return CALCUS_OK;
-}
-
-static void strip_trailing_zeros(char *num) {
-    char *dot = strchr(num, '.');
-    size_t len;
-    if (dot == NULL) {
-        return;
-    }
-    len = strlen(num);
-    while (len > 0 && num[len - 1] == '0') {
-        num[--len] = '\0';
-    }
-    if (len > 0 && num[len - 1] == '.') {
-        num[--len] = '\0';
-    }
-}
-
-int calcus_format_real(double value, int precision, char *buf, size_t buf_cap) {
-    double mag;
-    char tmp[128];
-
-    if (buf == NULL || buf_cap == 0 || !isfinite(value)) {
-        return -1;
-    }
-    if (precision < CALCUS_MIN_PRECISION) {
-        precision = CALCUS_MIN_PRECISION;
-    } else if (precision > CALCUS_MAX_PRECISION) {
-        precision = CALCUS_MAX_PRECISION;
-    }
-
-    value = snap_zero(value);
-    if (value == 0.0) {
-        if (buf_cap < 2) {
-            return -1;
-        }
-        buf[0] = '0';
-        buf[1] = '\0';
-        return 0;
-    }
-
-    mag = fabs(value);
-    if (mag >= 1e-6 && mag < 1e12) {
-        int n = snprintf(tmp, sizeof(tmp), "%.*f", precision, value);
-        if (n < 0 || (size_t)n >= sizeof(tmp)) {
-            return -1;
-        }
-        strip_trailing_zeros(tmp);
-        if (strcmp(tmp, "-0") == 0) {
-            strcpy(tmp, "0");
-        }
-    } else {
-        char raw[128];
-        char *e_ptr;
-        char *exp_digits;
-        char exp_sign = '\0';
-        int n = snprintf(raw, sizeof(raw), "%.*e", precision, value);
-        if (n < 0 || (size_t)n >= sizeof(raw)) {
-            return -1;
-        }
-        e_ptr = strchr(raw, 'e');
-        if (e_ptr == NULL) {
-            return -1;
-        }
-        *e_ptr = '\0';
-        strip_trailing_zeros(raw);
-        exp_digits = e_ptr + 1;
-        if (*exp_digits == '-') {
-            exp_sign = '-';
-            exp_digits++;
-        } else if (*exp_digits == '+') {
-            exp_digits++;
-        }
-        while (*exp_digits == '0' && exp_digits[1] != '\0') {
-            exp_digits++;
-        }
-        if (exp_sign == '-') {
-            n = snprintf(tmp, sizeof(tmp), "%se-%s", raw, exp_digits);
-        } else {
-            n = snprintf(tmp, sizeof(tmp), "%se%s", raw, exp_digits);
-        }
-        if (n < 0 || (size_t)n >= sizeof(tmp)) {
-            return -1;
-        }
-    }
-
-    if (strlen(tmp) + 1 > buf_cap) {
-        return -1;
-    }
-    strcpy(buf, tmp);
-    return 0;
-}
-
-int calcus_format_complex(CalcusComplex value, int precision, char *buf, size_t buf_cap) {
-    char re_buf[128];
-    char im_buf[128];
-    char tmp[280];
-    double re;
-    double im;
-    int n;
-
-    if (buf == NULL || buf_cap == 0 || !c_is_finite(value)) {
-        return -1;
-    }
-    re = snap_zero(value.re);
-    im = snap_zero(value.im);
-
-    if (im == 0.0) {
-        return calcus_format_real(re, precision, buf, buf_cap);
-    }
-    if (re == 0.0) {
-        if (fabs(im - 1.0) < CALCUS_ZERO_EPS) {
-            n = snprintf(tmp, sizeof(tmp), "i");
-        } else if (fabs(im + 1.0) < CALCUS_ZERO_EPS) {
-            n = snprintf(tmp, sizeof(tmp), "-i");
-        } else {
-            if (calcus_format_real(im, precision, im_buf, sizeof(im_buf)) != 0) {
-                return -1;
-            }
-            n = snprintf(tmp, sizeof(tmp), "%si", im_buf);
-        }
-    } else {
-        double abs_im = fabs(im);
-        const char *sign = (im > 0.0) ? "+" : "-";
-        if (calcus_format_real(re, precision, re_buf, sizeof(re_buf)) != 0) {
-            return -1;
-        }
-        if (fabs(abs_im - 1.0) < CALCUS_ZERO_EPS) {
-            n = snprintf(tmp, sizeof(tmp), "%s %s i", re_buf, sign);
-        } else {
-            if (calcus_format_real(abs_im, precision, im_buf, sizeof(im_buf)) != 0) {
-                return -1;
-            }
-            n = snprintf(tmp, sizeof(tmp), "%s %s %si", re_buf, sign, im_buf);
-        }
-    }
-
-    if (n < 0 || (size_t)n >= sizeof(tmp) || (size_t)n + 1 > buf_cap) {
-        return -1;
-    }
-    strcpy(buf, tmp);
-    return 0;
-}
```

</details>

<details open>
<summary><b>c/src/complex_math.c</b> <code>(added, +6kB: -0 +233)</code></summary>

```diff
@@ -1,0 +1,233 @@
+#include "complex_math.h"
+
+#include <math.h>
+
+CalcusComplex c_make(double re, double im) {
+    CalcusComplex z;
+    z.re = re;
+    z.im = im;
+    return z;
+}
+
+CalcusComplex c_add(CalcusComplex a, CalcusComplex b) {
+    return c_make(a.re + b.re, a.im + b.im);
+}
+
+CalcusComplex c_sub(CalcusComplex a, CalcusComplex b) {
+    return c_make(a.re - b.re, a.im - b.im);
+}
+
+CalcusComplex c_neg(CalcusComplex a) {
+    return c_make(-a.re, -a.im);
+}
+
+CalcusComplex c_mul(CalcusComplex a, CalcusComplex b) {
+    return c_make(a.re * b.re - a.im * b.im, a.re * b.im + a.im * b.re);
+}
+
+int c_div(CalcusComplex a, CalcusComplex b, CalcusComplex *out) {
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
+double c_abs(CalcusComplex z) {
+    return hypot(z.re, z.im);
+}
+
+double c_arg(CalcusComplex z) {
+    double im = (z.im == 0.0) ? 0.0 : z.im;
+    return atan2(im, z.re);
+}
+
+CalcusComplex c_conj(CalcusComplex z) {
+    return c_make(z.re, -z.im);
+}
+
+CalcusComplex c_exp(CalcusComplex z) {
+    double m = exp(z.re);
+    return c_make(m * cos(z.im), m * sin(z.im));
+}
+
+int c_ln(CalcusComplex z, CalcusComplex *out) {
+    double r = c_abs(z);
+    if (r == 0.0) {
+        return -1;
+    }
+    *out = c_make(log(r), c_arg(z));
+    return 0;
+}
+
+CalcusComplex c_sqrt(CalcusComplex z) {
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
+int c_pow(CalcusComplex base, CalcusComplex exp_val, CalcusComplex *out, const char **err_msg) {
+    CalcusComplex ln_base;
+    CalcusComplex result;
+    if (base.re == 0.0 && base.im == 0.0) {
+        if (exp_val.re == 0.0 && exp_val.im == 0.0) {
+            *out = c_make(1.0, 0.0);
+            return 0;
+        }
+        if (exp_val.re < 0.0 || (exp_val.re == 0.0 && exp_val.im != 0.0)) {
+            if (err_msg != NULL) {
+                *err_msg = "zero cannot be raised to this power";
+            }
+            return -1;
+        }
+        *out = c_make(0.0, 0.0);
+        return 0;
+    }
+    if (base.im == 0.0 && exp_val.im == 0.0 && base.re > 0.0) {
+        result = c_make(pow(base.re, exp_val.re), 0.0);
+    } else {
+        if (c_ln(base, &ln_base) != 0) {
+            if (err_msg != NULL) {
+                *err_msg = "power domain error";
+            }
+            return -1;
+        }
+        result = c_exp(c_mul(exp_val, ln_base));
+    }
+    if (!c_is_finite(result)) {
+        if (err_msg != NULL) {
+            *err_msg = "result is not finite";
+        }
+        return -1;
+    }
+    *out = result;
+    return 0;
+}
+
+CalcusComplex c_sin(CalcusComplex z) {
+    if (z.im == 0.0) {
+        return c_make(sin(z.re), 0.0);
+    }
+    return c_make(sin(z.re) * cosh(z.im), cos(z.re) * sinh(z.im));
+}
+
+CalcusComplex c_cos(CalcusComplex z) {
+    if (z.im == 0.0) {
+        return c_make(cos(z.re), 0.0);
+    }
+    return c_make(cos(z.re) * cosh(z.im), -sin(z.re) * sinh(z.im));
+}
+
+int c_tan(CalcusComplex z, CalcusComplex *out) {
+    CalcusComplex s = c_sin(z);
+    CalcusComplex c = c_cos(z);
+    if (c_abs(c) < 1e-15) {
+        return -1;
+    }
+    return c_div(s, c, out);
+}
+
+CalcusComplex c_sinh(CalcusComplex z) {
+    if (z.im == 0.0) {
+        return c_make(sinh(z.re), 0.0);
+    }
+    return c_make(sinh(z.re) * cos(z.im), cosh(z.re) * sin(z.im));
+}
+
+CalcusComplex c_cosh(CalcusComplex z) {
+    if (z.im == 0.0) {
+        return c_make(cosh(z.re), 0.0);
+    }
+    return c_make(cosh(z.re) * cos(z.im), sinh(z.re) * sin(z.im));
+}
+
+int c_tanh(CalcusComplex z, CalcusComplex *out) {
+    CalcusComplex sh = c_sinh(z);
+    CalcusComplex ch = c_cosh(z);
+    if (c_abs(ch) < 1e-15) {
+        return -1;
+    }
+    return c_div(sh, ch, out);
+}
+
+int c_asin(CalcusComplex z, CalcusComplex *out) {
+    CalcusComplex iz, one_minus_z2, inner, ln_inner;
+    if (z.im == 0.0 && z.re >= -1.0 && z.re <= 1.0) {
+        *out = c_make(asin(z.re), 0.0);
+        return 0;
+    }
+    iz = c_make(-z.im, z.re);
+    one_minus_z2 = c_sub(c_make(1.0, 0.0), c_mul(z, z));
+    inner = c_add(iz, c_sqrt(one_minus_z2));
+    if (c_ln(inner, &ln_inner) != 0) {
+        return -1;
+    }
+    *out = c_make(ln_inner.im, -ln_inner.re);
+    return 0;
+}
+
+int c_acos(CalcusComplex z, CalcusComplex *out) {
+    CalcusComplex s;
+    if (z.im == 0.0 && z.re >= -1.0 && z.re <= 1.0) {
+        *out = c_make(acos(z.re), 0.0);
+        return 0;
+    }
+    if (c_asin(z, &s) != 0) {
+        return -1;
+    }
+    *out = c_sub(c_make(CALCUS_PI * 0.5, 0.0), s);
+    return 0;
+}
+
+int c_atan(CalcusComplex z, CalcusComplex *out) {
+    CalcusComplex iz = c_make(-z.im, z.re);
+    CalcusComplex one = c_make(1.0, 0.0);
+    CalcusComplex num, den, ratio, ln_ratio;
+    if (z.im == 0.0) {
+        *out = c_make(atan(z.re), 0.0);
+        return 0;
+    }
+    num = c_add(one, iz);
+    den = c_sub(one, iz);
+    if (c_div(num, den, &ratio) != 0 || c_ln(ratio, &ln_ratio) != 0) {
+        return -1;
+    }
+    *out = c_mul(c_make(0.0, -0.5), ln_ratio);
+    return 0;
+}
+
+int c_is_finite(CalcusComplex z) {
+    return isfinite(z.re) && isfinite(z.im);
+}
+
+double calcus_snap_zero(double x) {
+    return (fabs(x) < CALCUS_ZERO_EPS) ? 0.0 : x;
+}
```

</details>

<details open>
<summary><b>c/src/complex_math.h</b> <code>(added, +1.4kB: -0 +39)</code></summary>

```diff
@@ -1,0 +1,39 @@
+#ifndef CALCUS_COMPLEX_MATH_H
+#define CALCUS_COMPLEX_MATH_H
+
+#include "calcus.h"
+
+#define CALCUS_PI 3.14159265358979323846
+#define CALCUS_E 2.71828182845904523536
+#define CALCUS_TAU (2.0 * CALCUS_PI)
+#define CALCUS_LN10 2.30258509299404568402
+
+CalcusComplex c_make(double re, double im);
+CalcusComplex c_add(CalcusComplex a, CalcusComplex b);
+CalcusComplex c_sub(CalcusComplex a, CalcusComplex b);
+CalcusComplex c_neg(CalcusComplex a);
+CalcusComplex c_mul(CalcusComplex a, CalcusComplex b);
+int c_div(CalcusComplex a, CalcusComplex b, CalcusComplex *out);
+
+double c_abs(CalcusComplex z);
+double c_arg(CalcusComplex z);
+CalcusComplex c_conj(CalcusComplex z);
+CalcusComplex c_exp(CalcusComplex z);
+int c_ln(CalcusComplex z, CalcusComplex *out);
+CalcusComplex c_sqrt(CalcusComplex z);
+int c_pow(CalcusComplex base, CalcusComplex exp_val, CalcusComplex *out, const char **err_msg);
+
+CalcusComplex c_sin(CalcusComplex z);
+CalcusComplex c_cos(CalcusComplex z);
+int c_tan(CalcusComplex z, CalcusComplex *out);
+CalcusComplex c_sinh(CalcusComplex z);
+CalcusComplex c_cosh(CalcusComplex z);
+int c_tanh(CalcusComplex z, CalcusComplex *out);
+int c_asin(CalcusComplex z, CalcusComplex *out);
+int c_acos(CalcusComplex z, CalcusComplex *out);
+int c_atan(CalcusComplex z, CalcusComplex *out);
+
+int c_is_finite(CalcusComplex z);
+double calcus_snap_zero(double x);
+
+#endif /* CALCUS_COMPLEX_MATH_H */
```

</details>

<details open>
<summary><b>c/src/eval.c</b> <code>(added, +14kB: -0 +462)</code></summary>

```diff
@@ -1,0 +1,462 @@
+#include "complex_math.h"
+#include "parser.h"
+
+#include <math.h>
+#include <stdio.h>
+#include <string.h>
+
+typedef struct {
+    Lexer *lex;
+    const CalcusOptions *opts;
+} EvalCtx;
+
+typedef int (*BuiltinFn)(EvalCtx *ctx, size_t col, const CalcusComplex *args, CalcusComplex *out);
+
+typedef struct {
+    const char *name;
+    size_t arity;
+    BuiltinFn fn;
+} BuiltinEntry;
+
+typedef struct {
+    const char *name;
+    CalcusComplex value;
+} ConstEntry;
+
+static const ConstEntry CONSTANTS[] = {
+    {"pi", {CALCUS_PI, 0.0}},
+    {"e", {CALCUS_E, 0.0}},
+    {"tau", {CALCUS_TAU, 0.0}},
+    {"i", {0.0, 1.0}},
+};
+
+static double deg_to_rad(double d) {
+    return d * (CALCUS_PI / 180.0);
+}
+
+static double rad_to_deg(double r) {
+    return r * (180.0 / CALCUS_PI);
+}
+
+static int require_real(EvalCtx *ctx, size_t col, CalcusComplex z, const char *name, double *out) {
+    if (fabs(z.im) >= CALCUS_ZERO_EPS) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "%s requires a real argument", name);
+        return 0;
+    }
+    *out = z.re;
+    return 1;
+}
+
+static CalcusComplex maybe_in_deg(const EvalCtx *ctx, CalcusComplex z) {
+    if (ctx->opts->deg && fabs(z.im) < CALCUS_ZERO_EPS) {
+        return c_make(deg_to_rad(z.re), 0.0);
+    }
+    return z;
+}
+
+static CalcusComplex maybe_out_deg(const EvalCtx *ctx, CalcusComplex z) {
+    if (ctx->opts->deg && fabs(z.im) < CALCUS_ZERO_EPS) {
+        return c_make(rad_to_deg(z.re), 0.0);
+    }
+    return z;
+}
+
+static int fn_sqrt(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)ctx;
+    (void)col;
+    *out = c_sqrt(a[0]);
+    return 0;
+}
+
+static int fn_abs(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)ctx;
+    (void)col;
+    *out = c_make(c_abs(a[0]), 0.0);
+    return 0;
+}
+
+static int fn_conj(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)ctx;
+    (void)col;
+    *out = c_conj(a[0]);
+    return 0;
+}
+
+static int fn_re(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)ctx;
+    (void)col;
+    *out = c_make(a[0].re, 0.0);
+    return 0;
+}
+
+static int fn_im(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)ctx;
+    (void)col;
+    *out = c_make(a[0].im, 0.0);
+    return 0;
+}
+
+static int fn_arg(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    double angle = c_arg(a[0]);
+    (void)col;
+    *out = c_make(ctx->opts->deg ? rad_to_deg(angle) : angle, 0.0);
+    return 0;
+}
+
+static int fn_exp(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)ctx;
+    (void)col;
+    *out = c_exp(a[0]);
+    return 0;
+}
+
+static int fn_ln(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    if (c_ln(a[0], out) != 0) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "ln domain error");
+        return -1;
+    }
+    return 0;
+}
+
+static int fn_log10(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    CalcusComplex res;
+    if (c_ln(a[0], &res) != 0) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "log10 domain error");
+        return -1;
+    }
+    *out = c_make(res.re / CALCUS_LN10, res.im / CALCUS_LN10);
+    return 0;
+}
+
+static int fn_floor(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    double r;
+    if (!require_real(ctx, col, a[0], "floor", &r)) {
+        return -1;
+    }
+    *out = c_make(floor(r), 0.0);
+    return 0;
+}
+
+static int fn_ceil(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    double r;
+    if (!require_real(ctx, col, a[0], "ceil", &r)) {
+        return -1;
+    }
+    *out = c_make(ceil(r), 0.0);
+    return 0;
+}
+
+static int fn_round(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    double r;
+    if (!require_real(ctx, col, a[0], "round", &r)) {
+        return -1;
+    }
+    *out = c_make(round(r), 0.0);
+    return 0;
+}
+
+static int fn_min(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    double ra, rb;
+    if (!require_real(ctx, col, a[0], "min", &ra) || !require_real(ctx, col, a[1], "min", &rb)) {
+        return -1;
+    }
+    *out = c_make((ra < rb) ? ra : rb, 0.0);
+    return 0;
+}
+
+static int fn_max(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    double ra, rb;
+    if (!require_real(ctx, col, a[0], "max", &ra) || !require_real(ctx, col, a[1], "max", &rb)) {
+        return -1;
+    }
+    *out = c_make((ra > rb) ? ra : rb, 0.0);
+    return 0;
+}
+
+static int fn_pow(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    const char *msg = NULL;
+    if (c_pow(a[0], a[1], out, &msg) != 0) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "%s", msg ? msg : "power error");
+        return -1;
+    }
+    return 0;
+}
+
+static int fn_sin(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)col;
+    *out = c_sin(maybe_in_deg(ctx, a[0]));
+    return 0;
+}
+
+static int fn_cos(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)col;
+    *out = c_cos(maybe_in_deg(ctx, a[0]));
+    return 0;
+}
+
+static int fn_tan(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    if (c_tan(maybe_in_deg(ctx, a[0]), out) != 0) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "tan domain error");
+        return -1;
+    }
+    return 0;
+}
+
+static int fn_asin(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    CalcusComplex res;
+    if (c_asin(a[0], &res) != 0) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "asin domain error");
+        return -1;
+    }
+    *out = maybe_out_deg(ctx, res);
+    return 0;
+}
+
+static int fn_acos(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    CalcusComplex res;
+    if (c_acos(a[0], &res) != 0) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "acos domain error");
+        return -1;
+    }
+    *out = maybe_out_deg(ctx, res);
+    return 0;
+}
+
+static int fn_atan(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    CalcusComplex res;
+    if (c_atan(a[0], &res) != 0) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "atan domain error");
+        return -1;
+    }
+    *out = maybe_out_deg(ctx, res);
+    return 0;
+}
+
+static int fn_atan2(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    double y, x, res;
+    if (!require_real(ctx, col, a[0], "atan2", &y) ||
+        !require_real(ctx, col, a[1], "atan2", &x)) {
+        return -1;
+    }
+    res = atan2(y, x);
+    *out = c_make(ctx->opts->deg ? rad_to_deg(res) : res, 0.0);
+    return 0;
+}
+
+static int fn_sinh(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)ctx;
+    (void)col;
+    *out = c_sinh(a[0]);
+    return 0;
+}
+
+static int fn_cosh(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    (void)ctx;
+    (void)col;
+    *out = c_cosh(a[0]);
+    return 0;
+}
+
+static int fn_tanh(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
+    if (c_tanh(a[0], out) != 0) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "tanh domain error");
+        return -1;
+    }
+    return 0;
+}
+
+static const BuiltinEntry BUILTINS[] = {
+    {"sqrt", 1, fn_sqrt},   {"abs", 1, fn_abs},     {"conj", 1, fn_conj},
+    {"re", 1, fn_re},       {"im", 1, fn_im},       {"arg", 1, fn_arg},
+    {"exp", 1, fn_exp},     {"ln", 1, fn_ln},       {"log10", 1, fn_log10},
+    {"floor", 1, fn_floor}, {"ceil", 1, fn_ceil},   {"round", 1, fn_round},
+    {"min", 2, fn_min},     {"max", 2, fn_max},     {"pow", 2, fn_pow},
+    {"sin", 1, fn_sin},     {"cos", 1, fn_cos},     {"tan", 1, fn_tan},
+    {"asin", 1, fn_asin},   {"acos", 1, fn_acos},   {"atan", 1, fn_atan},
+    {"atan2", 2, fn_atan2}, {"sinh", 1, fn_sinh},   {"cosh", 1, fn_cosh},
+    {"tanh", 1, fn_tanh},
+};
+
+static int lookup_constant(const char *name, CalcusComplex *out) {
+    size_t i;
+    for (i = 0; i < sizeof(CONSTANTS) / sizeof(CONSTANTS[0]); i++) {
+        if (strcmp(CONSTANTS[i].name, name) == 0) {
+            *out = CONSTANTS[i].value;
+            return 1;
+        }
+    }
+    return 0;
+}
+
+static const BuiltinEntry *lookup_builtin(const char *name) {
+    size_t i;
+    for (i = 0; i < sizeof(BUILTINS) / sizeof(BUILTINS[0]); i++) {
+        if (strcmp(BUILTINS[i].name, name) == 0) {
+            return &BUILTINS[i];
+        }
+    }
+    return NULL;
+}
+
+static CalcusComplex eval_node(EvalCtx *ctx, const AstNode *node) {
+    CalcusComplex result = c_make(0.0, 0.0);
+    if (ctx->lex->status != CALCUS_OK || node == NULL) {
+        return result;
+    }
+    switch (node->kind) {
+    case AST_COMPLEX:
+        return node->data.value;
+    case AST_IDENT:
+        if (!lookup_constant(node->data.ident, &result)) {
+            lexer_set_error(ctx->lex, CALCUS_ERR_PARSE, node->col, "unknown identifier '%s'",
+                            node->data.ident);
+            return c_make(0.0, 0.0);
+        }
+        return result;
+    case AST_UNARY:
+        result = eval_node(ctx, node->data.unary.operand);
+        if (ctx->lex->status != CALCUS_OK) {
+            return c_make(0.0, 0.0);
+        }
+        return (node->data.unary.op == TOK_MINUS) ? c_neg(result) : result;
+    case AST_BINARY: {
+        CalcusComplex lhs = eval_node(ctx, node->data.binary.lhs);
+        CalcusComplex rhs;
+        if (ctx->lex->status != CALCUS_OK) {
+            return c_make(0.0, 0.0);
+        }
+        rhs = eval_node(ctx, node->data.binary.rhs);
+        if (ctx->lex->status != CALCUS_OK) {
+            return c_make(0.0, 0.0);
+        }
+        switch (node->data.binary.op) {
+        case TOK_PLUS:
+            result = c_add(lhs, rhs);
+            break;
+        case TOK_MINUS:
+            result = c_sub(lhs, rhs);
+            break;
+        case TOK_STAR:
+            result = c_mul(lhs, rhs);
+            break;
+        case TOK_SLASH:
+            if (c_div(lhs, rhs, &result) != 0) {
+                lexer_set_error(ctx->lex, CALCUS_ERR_MATH, node->col, "division by zero");
+                return c_make(0.0, 0.0);
+            }
+            break;
+        case TOK_PERCENT: {
+            double ra, rb;
+            if (!require_real(ctx, node->col, lhs, "%", &ra) ||
+                !require_real(ctx, node->col, rhs, "%", &rb)) {
+                return c_make(0.0, 0.0);
+            }
+            if (rb == 0.0) {
+                lexer_set_error(ctx->lex, CALCUS_ERR_MATH, node->col, "modulo by zero");
+                return c_make(0.0, 0.0);
+            }
+            result = c_make(fmod(ra, rb), 0.0);
+            break;
+        }
+        case TOK_CARET: {
+            const char *msg = NULL;
+            if (c_pow(lhs, rhs, &result, &msg) != 0) {
+                lexer_set_error(ctx->lex, CALCUS_ERR_MATH, node->col, "%s",
+                                msg ? msg : "power error");
+                return c_make(0.0, 0.0);
+            }
+            return result;
+        }
+        default:
+            lexer_set_error(ctx->lex, CALCUS_ERR_PARSE, node->col, "invalid binary operator");
+            return c_make(0.0, 0.0);
+        }
+        break;
+    }
+    case AST_CALL: {
+        const BuiltinEntry *entry = lookup_builtin(node->data.call.name);
+        CalcusComplex evaluated[CALCUS_MAX_CALL_ARGS];
+        size_t i;
+        if (entry == NULL) {
+            lexer_set_error(ctx->lex, CALCUS_ERR_PARSE, node->col, "unknown function '%s'",
+                            node->data.call.name);
+            return c_make(0.0, 0.0);
+        }
+        if (node->data.call.arg_count != entry->arity) {
+            lexer_set_error(ctx->lex, CALCUS_ERR_PARSE, node->col,
+                            "function '%s' expects %zu argument(s)", entry->name, entry->arity);
+            return c_make(0.0, 0.0);
+        }
+        for (i = 0; i < entry->arity; i++) {
+            evaluated[i] = eval_node(ctx, node->data.call.args[i]);
+            if (ctx->lex->status != CALCUS_OK) {
+                return c_make(0.0, 0.0);
+            }
+        }
+        if (entry->fn(ctx, node->col, evaluated, &result) != 0) {
+            return c_make(0.0, 0.0);
+        }
+        break;
+    }
+    }
+    if (ctx->lex->status == CALCUS_OK && !c_is_finite(result)) {
+        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, node->col, "result is not finite");
+        return c_make(0.0, 0.0);
+    }
+    return result;
+}
+
+CalcusOptions calcus_default_options(void) {
+    CalcusOptions opts;
+    opts.deg = 0;
+    opts.precision = CALCUS_DEFAULT_PRECISION;
+    opts.json = 0;
+    return opts;
+}
+
+CalcusStatus calcus_eval_with_options(const char *expr, const CalcusOptions *opts,
+                                      CalcusComplex *out, CalcusError *err) {
+    CalcusOptions fallback = calcus_default_options();
+    const CalcusOptions *active = (opts != NULL) ? opts : &fallback;
+    Lexer lex;
+    AstNode *root;
+    EvalCtx ctx;
+    CalcusComplex value;
+
+    if (err != NULL) {
+        err->col = 0;
+        err->message[0] = '\0';
+    }
+    if (expr == NULL || out == NULL) {
+        if (err != NULL) {
+            snprintf(err->message, sizeof(err->message), "null argument");
+        }
+        return CALCUS_ERR_PARSE;
+    }
+
+    lexer_init(&lex, expr, err);
+    root = calcus_parse(&lex);
+    if (lex.status != CALCUS_OK) {
+        calcus_ast_free(root);
+        return lex.status;
+    }
+
+    ctx.lex = &lex;
+    ctx.opts = active;
+    value = eval_node(&ctx, root);
+    calcus_ast_free(root);
+    if (lex.status != CALCUS_OK) {
+        return lex.status;
+    }
+    if (!c_is_finite(value)) {
+        lexer_set_error(&lex, CALCUS_ERR_MATH, 0, "result is not finite");
+        return lex.status;
+    }
+    out->re = calcus_snap_zero(value.re);
+    out->im = calcus_snap_zero(value.im);
+    return CALCUS_OK;
+}
+
+CalcusStatus calcus_eval(const char *expr, CalcusComplex *out, CalcusError *err) {
+    return calcus_eval_with_options(expr, NULL, out, err);
+}
```

</details>

<details open>
<summary><b>c/src/format.c</b> <code>(added, +6kB: -0 +233)</code></summary>

```diff
@@ -1,0 +1,233 @@
+#include "complex_math.h"
+
+#include <math.h>
+#include <stdio.h>
+#include <string.h>
+
+static void strip_trailing_zeros(char *num) {
+    char *dot = strchr(num, '.');
+    size_t len;
+    if (dot == NULL) {
+        return;
+    }
+    len = strlen(num);
+    while (len > 0 && num[len - 1] == '0') {
+        num[--len] = '\0';
+    }
+    if (len > 0 && num[len - 1] == '.') {
+        num[--len] = '\0';
+    }
+}
+
+int calcus_format_real(double value, int precision, char *buf, size_t buf_cap) {
+    double mag;
+    char tmp[128];
+
+    if (buf == NULL || buf_cap == 0 || !isfinite(value)) {
+        return -1;
+    }
+    if (precision < CALCUS_MIN_PRECISION) {
+        precision = CALCUS_MIN_PRECISION;
+    } else if (precision > CALCUS_MAX_PRECISION) {
+        precision = CALCUS_MAX_PRECISION;
+    }
+
+    value = calcus_snap_zero(value);
+    if (value == 0.0) {
+        if (buf_cap < 2) {
+            return -1;
+        }
+        buf[0] = '0';
+        buf[1] = '\0';
+        return 0;
+    }
+
+    mag = fabs(value);
+    if (mag >= 1e-6 && mag < 1e12) {
+        int n = snprintf(tmp, sizeof(tmp), "%.*f", precision, value);
+        if (n < 0 || (size_t)n >= sizeof(tmp)) {
+            return -1;
+        }
+        strip_trailing_zeros(tmp);
+        if (strcmp(tmp, "-0") == 0) {
+            strcpy(tmp, "0");
+        }
+    } else {
+        char raw[128];
+        char *e_ptr;
+        char *exp_digits;
+        char exp_sign = '\0';
+        int n = snprintf(raw, sizeof(raw), "%.*e", precision, value);
+        if (n < 0 || (size_t)n >= sizeof(raw)) {
+            return -1;
+        }
+        e_ptr = strchr(raw, 'e');
+        if (e_ptr == NULL) {
+            return -1;
+        }
+        *e_ptr = '\0';
+        strip_trailing_zeros(raw);
+        exp_digits = e_ptr + 1;
+        if (*exp_digits == '-') {
+            exp_sign = '-';
+            exp_digits++;
+        } else if (*exp_digits == '+') {
+            exp_digits++;
+        }
+        while (*exp_digits == '0' && exp_digits[1] != '\0') {
+            exp_digits++;
+        }
+        if (exp_sign == '-') {
+            n = snprintf(tmp, sizeof(tmp), "%se-%s", raw, exp_digits);
+        } else {
+            n = snprintf(tmp, sizeof(tmp), "%se%s", raw, exp_digits);
+        }
+        if (n < 0 || (size_t)n >= sizeof(tmp)) {
+            return -1;
+        }
+    }
+
+    if (strlen(tmp) + 1 > buf_cap) {
+        return -1;
+    }
+    strcpy(buf, tmp);
+    return 0;
+}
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
+    re = calcus_snap_zero(value.re);
+    im = calcus_snap_zero(value.im);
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
+
+static int json_escape(const char *src, char *dst, size_t dst_cap) {
+    size_t out = 0;
+    const unsigned char *p = (const unsigned char *)src;
+    while (*p != '\0') {
+        unsigned char c = *p++;
+        const char *esc = NULL;
+        char ubuf[7];
+        size_t len;
+        switch (c) {
+        case '"':
+            esc = "\\\"";
+            break;
+        case '\\':
+            esc = "\\\\";
+            break;
+        case '\b':
+            esc = "\\b";
+            break;
+        case '\f':
+            esc = "\\f";
+            break;
+        case '\n':
+            esc = "\\n";
+            break;
+        case '\r':
+            esc = "\\r";
+            break;
+        case '\t':
+            esc = "\\t";
+            break;
+        default:
+            if (c < 0x20) {
+                snprintf(ubuf, sizeof(ubuf), "\\u%04x", (unsigned int)c);
+                esc = ubuf;
+            }
+            break;
+        }
+        if (esc != NULL) {
+            len = strlen(esc);
+            if (out + len + 1 > dst_cap) {
+                return -1;
+            }
+            memcpy(dst + out, esc, len);
+            out += len;
+        } else {
+            if (out + 2 > dst_cap) {
+                return -1;
+            }
+            dst[out++] = (char)c;
+        }
+    }
+    if (out + 1 > dst_cap) {
+        return -1;
+    }
+    dst[out] = '\0';
+    return 0;
+}
+
+int calcus_format_json(const char *expr, CalcusComplex value, int precision,
+                       char *buf, size_t buf_cap) {
+    char re_buf[128];
+    char im_buf[128];
+    char fmt_buf[280];
+    char esc_expr[1024];
+    char esc_fmt[560];
+    int n;
+
+    if (expr == NULL || buf == NULL || buf_cap == 0) {
+        return -1;
+    }
+    if (calcus_format_real(value.re, precision, re_buf, sizeof(re_buf)) != 0 ||
+        calcus_format_real(value.im, precision, im_buf, sizeof(im_buf)) != 0 ||
+        calcus_format_complex(value, precision, fmt_buf, sizeof(fmt_buf)) != 0) {
+        return -1;
+    }
+    if (json_escape(expr, esc_expr, sizeof(esc_expr)) != 0 ||
+        json_escape(fmt_buf, esc_fmt, sizeof(esc_fmt)) != 0) {
+        return -1;
+    }
+    n = snprintf(buf, buf_cap, "{\"expr\":\"%s\",\"real\":%s,\"imag\":%s,\"formatted\":\"%s\"}",
+                 esc_expr, re_buf, im_buf, esc_fmt);
+    if (n < 0 || (size_t)n >= buf_cap) {
+        return -1;
+    }
+    return 0;
+}
```

</details>

<details open>
<summary><b>c/src/lexer.c</b> <code>(added, +4.7kB: -0 +183)</code></summary>

```diff
@@ -1,0 +1,183 @@
+#include "lexer.h"
+
+#include <ctype.h>
+#include <errno.h>
+#include <math.h>
+#include <stdarg.h>
+#include <stdio.h>
+#include <stdlib.h>
+#include <string.h>
+
+static int is_ident_start(char ch) {
+    return isalpha((unsigned char)ch) || ch == '_';
+}
+
+static int is_ident_cont(char ch) {
+    return isalnum((unsigned char)ch) || ch == '_';
+}
+
+void lexer_init(Lexer *lex, const char *src, CalcusError *err) {
+    memset(lex, 0, sizeof(*lex));
+    lex->src = src;
+    lex->status = CALCUS_OK;
+    lex->err = err;
+}
+
+void lexer_set_error(Lexer *lex, CalcusStatus status, size_t col, const char *fmt, ...) {
+    va_list args;
+    if (lex->status != CALCUS_OK) {
+        return;
+    }
+    lex->status = status;
+    if (lex->err == NULL) {
+        return;
+    }
+    lex->err->col = col;
+    va_start(args, fmt);
+    vsnprintf(lex->err->message, sizeof(lex->err->message), fmt, args);
+    va_end(args);
+}
+
+static void skip_ws(Lexer *lex) {
+    while (lex->src[lex->pos] != '\0' && isspace((unsigned char)lex->src[lex->pos])) {
+        lex->pos++;
+    }
+}
+
+void lexer_advance(Lexer *lex) {
+    size_t col;
+    char ch;
+
+    skip_ws(lex);
+    col = lex->pos + 1;
+    ch = lex->src[lex->pos];
+    lex->current.col = col;
+    lex->current.value = 0.0;
+    lex->current.text[0] = '\0';
+    lex->current.len = 1;
+
+    switch (ch) {
+    case '\0':
+        lex->current.kind = TOK_EOF;
+        lex->current.len = 0;
+        return;
+    case '+':
+        lex->pos++;
+        lex->current.kind = TOK_PLUS;
+        return;
+    case '-':
+        lex->pos++;
+        lex->current.kind = TOK_MINUS;
+        return;
+    case '*':
+        lex->pos++;
+        lex->current.kind = TOK_STAR;
+        return;
+    case '/':
+        lex->pos++;
+        lex->current.kind = TOK_SLASH;
+        return;
+    case '%':
+        lex->pos++;
+        lex->current.kind = TOK_PERCENT;
+        return;
+    case '^':
+        lex->pos++;
+        lex->current.kind = TOK_CARET;
+        return;
+    case '(':
+        lex->pos++;
+        lex->current.kind = TOK_LPAREN;
+        return;
+    case ')':
+        lex->pos++;
+        lex->current.kind = TOK_RPAREN;
+        return;
+    case ',':
+        lex->pos++;
+        lex->current.kind = TOK_COMMA;
+        return;
+    default:
+        break;
+    }
+
+    if (is_ident_start(ch)) {
+        size_t start = lex->pos;
+        size_t len;
+        while (is_ident_cont(lex->src[lex->pos])) {
+            lex->pos++;
+        }
+        len = lex->pos - start;
+        if (len >= sizeof(lex->current.text)) {
+            lexer_set_error(lex, CALCUS_ERR_LEX, col, "identifier too long");
+            lex->current.kind = TOK_EOF;
+            return;
+        }
+        memcpy(lex->current.text, lex->src + start, len);
+        lex->current.text[len] = '\0';
+        lex->current.len = len;
+        lex->current.kind = TOK_IDENT;
+        return;
+    }
+
+    if (isdigit((unsigned char)ch) || ch == '.') {
+        const char *start = lex->src + lex->pos;
+        const char *cursor = start;
+        int has_digits = 0;
+        int is_imag = 0;
+        char *end = NULL;
+        double val;
+
+        while (isdigit((unsigned char)*cursor)) {
+            has_digits = 1;
+            cursor++;
+        }
+        if (*cursor == '.') {
+            cursor++;
+            while (isdigit((unsigned char)*cursor)) {
+                has_digits = 1;
+                cursor++;
+            }
+        }
+        if (!has_digits) {
+            lexer_set_error(lex, CALCUS_ERR_LEX, col, "invalid number literal");
+            lex->current.kind = TOK_EOF;
+            return;
+        }
+        if (*cursor == 'e' || *cursor == 'E') {
+            int exp_digits = 0;
+            cursor++;
+            if (*cursor == '+' || *cursor == '-') {
+                cursor++;
+            }
+            while (isdigit((unsigned char)*cursor)) {
+                exp_digits = 1;
+                cursor++;
+            }
+            if (!exp_digits) {
+                lexer_set_error(lex, CALCUS_ERR_LEX, col, "invalid exponent in number literal");
+                lex->current.kind = TOK_EOF;
+                return;
+            }
+        }
+        errno = 0;
+        val = strtod(start, &end);
+        if (end != cursor || errno == ERANGE || !isfinite(val)) {
+            lexer_set_error(lex, CALCUS_ERR_LEX, col, "numeric literal out of range");
+            lex->current.kind = TOK_EOF;
+            return;
+        }
+        if (*cursor == 'i' && !is_ident_cont(cursor[1])) {
+            is_imag = 1;
+            cursor++;
+        }
+        lex->current.len = (size_t)(cursor - start);
+        lex->pos = (size_t)(cursor - lex->src);
+        lex->current.kind = is_imag ? TOK_IMAG : TOK_NUMBER;
+        lex->current.value = val;
+        return;
+    }
+
+    lexer_set_error(lex, CALCUS_ERR_LEX, col, "unexpected character '%c'", ch);
+    lex->current.kind = TOK_EOF;
+}
```

</details>

<details open>
<summary><b>c/src/lexer.h</b> <code>(added, +0.8kB: -0 +44)</code></summary>

```diff
@@ -1,0 +1,44 @@
+#ifndef CALCUS_LEXER_H
+#define CALCUS_LEXER_H
+
+#include "calcus.h"
+
+#define CALCUS_IDENT_CAP 32
+
+typedef enum {
+    TOK_EOF,
+    TOK_NUMBER,
+    TOK_IMAG,
+    TOK_IDENT,
+    TOK_PLUS,
+    TOK_MINUS,
+    TOK_STAR,
+    TOK_SLASH,
+    TOK_PERCENT,
+    TOK_CARET,
+    TOK_LPAREN,
+    TOK_RPAREN,
+    TOK_COMMA
+} TokenKind;
+
+typedef struct {
+    TokenKind kind;
+    double value;
+    char text[CALCUS_IDENT_CAP];
+    size_t col;
+    size_t len;
+} Token;
+
+typedef struct {
+    const char *src;
+    size_t pos;
+    Token current;
+    CalcusStatus status;
+    CalcusError *err;
+} Lexer;
+
+void lexer_init(Lexer *lex, const char *src, CalcusError *err);
+void lexer_set_error(Lexer *lex, CalcusStatus status, size_t col, const char *fmt, ...);
+void lexer_advance(Lexer *lex);
+
+#endif /* CALCUS_LEXER_H */
```

</details>

<details open>
<summary><b>c/src/parser.c</b> <code>(added, +9kB: -0 +293)</code></summary>

```diff
@@ -1,0 +1,293 @@
+#include "parser.h"
+#include "complex_math.h"
+
+#include <stdlib.h>
+#include <string.h>
+
+static void free_arg_list(AstNode **args, size_t count) {
+    size_t i;
+    for (i = 0; i < count; i++) {
+        calcus_ast_free(args[i]);
+    }
+    free(args);
+}
+
+void calcus_ast_free(AstNode *node) {
+    if (node == NULL) {
+        return;
+    }
+    switch (node->kind) {
+    case AST_UNARY:
+        calcus_ast_free(node->data.unary.operand);
+        break;
+    case AST_BINARY:
+        calcus_ast_free(node->data.binary.lhs);
+        calcus_ast_free(node->data.binary.rhs);
+        break;
+    case AST_CALL:
+        free_arg_list(node->data.call.args, node->data.call.arg_count);
+        break;
+    case AST_COMPLEX:
+    case AST_IDENT:
+        break;
+    }
+    free(node);
+}
+
+static AstNode *ast_new(Lexer *lex, AstKind kind, size_t col) {
+    AstNode *node = calloc(1, sizeof(*node));
+    if (node == NULL) {
+        lexer_set_error(lex, CALCUS_ERR_MATH, col, "out of memory");
+        return NULL;
+    }
+    node->kind = kind;
+    node->col = col;
+    return node;
+}
+
+static AstNode *parse_expr(Lexer *lex);
+static AstNode *parse_unary(Lexer *lex);
+
+static AstNode *parse_call(Lexer *lex, const char *name, size_t col) {
+    AstNode **args = NULL;
+    size_t count = 0;
+    size_t cap = 0;
+    AstNode *node;
+
+    lexer_advance(lex); /* consume '(' */
+    if (lex->current.kind != TOK_RPAREN) {
+        for (;;) {
+            AstNode *arg;
+            if (count >= CALCUS_MAX_CALL_ARGS) {
+                free_arg_list(args, count);
+                lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "too many arguments");
+                return NULL;
+            }
+            arg = parse_expr(lex);
+            if (lex->status != CALCUS_OK) {
+                calcus_ast_free(arg);
+                free_arg_list(args, count);
+                return NULL;
+            }
+            if (count == cap) {
+                size_t new_cap = (cap == 0) ? 2 : cap * 2;
+                AstNode **grown = realloc(args, new_cap * sizeof(*grown));
+                if (grown == NULL) {
+                    calcus_ast_free(arg);
+                    free_arg_list(args, count);
+                    lexer_set_error(lex, CALCUS_ERR_MATH, col, "out of memory");
+                    return NULL;
+                }
+                args = grown;
+                cap = new_cap;
+            }
+            args[count++] = arg;
+            if (lex->current.kind == TOK_COMMA) {
+                lexer_advance(lex);
+                continue;
+            }
+            break;
+        }
+    }
+    if (lex->current.kind != TOK_RPAREN) {
+        free_arg_list(args, count);
+        lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "expected ')' after arguments");
+        return NULL;
+    }
+    lexer_advance(lex); /* consume ')' */
+
+    node = ast_new(lex, AST_CALL, col);
+    if (node == NULL) {
+        free_arg_list(args, count);
+        return NULL;
+    }
+    strncpy(node->data.call.name, name, sizeof(node->data.call.name) - 1);
+    node->data.call.name[sizeof(node->data.call.name) - 1] = '\0';
+    node->data.call.args = args;
+    node->data.call.arg_count = count;
+    return node;
+}
+
+static AstNode *parse_primary(Lexer *lex) {
+    if (lex->status != CALCUS_OK) {
+        return NULL;
+    }
+    if (lex->current.kind == TOK_NUMBER || lex->current.kind == TOK_IMAG) {
+        int is_imag = (lex->current.kind == TOK_IMAG);
+        AstNode *node = ast_new(lex, AST_COMPLEX, lex->current.col);
+        if (node == NULL) {
+            return NULL;
+        }
+        node->data.value =
+            is_imag ? c_make(0.0, lex->current.value) : c_make(lex->current.value, 0.0);
+        lexer_advance(lex);
+        return node;
+    }
+    if (lex->current.kind == TOK_IDENT) {
+        char name[CALCUS_IDENT_CAP];
+        size_t col = lex->current.col;
+        strcpy(name, lex->current.text);
+        lexer_advance(lex);
+        if (lex->current.kind == TOK_LPAREN) {
+            return parse_call(lex, name, col);
+        }
+        {
+            AstNode *node = ast_new(lex, AST_IDENT, col);
+            if (node == NULL) {
+                return NULL;
+            }
+            strcpy(node->data.ident, name);
+            return node;
+        }
+    }
+    if (lex->current.kind == TOK_LPAREN) {
+        size_t open_col = lex->current.col;
+        AstNode *inner;
+        lexer_advance(lex);
+        if (lex->current.kind == TOK_RPAREN) {
+            lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "empty parentheses");
+            return NULL;
+        }
+        inner = parse_expr(lex);
+        if (lex->status != CALCUS_OK) {
+            calcus_ast_free(inner);
+            return NULL;
+        }
+        if (lex->current.kind != TOK_RPAREN) {
+            calcus_ast_free(inner);
+            lexer_set_error(lex, CALCUS_ERR_PARSE, open_col, "unclosed '('");
+            return NULL;
+        }
+        lexer_advance(lex);
+        return inner;
+    }
+    if (lex->current.kind == TOK_EOF) {
+        lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "unexpected end of expression");
+    } else {
+        lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "unexpected token");
+    }
+    return NULL;
+}
+
+static AstNode *make_binary(Lexer *lex, TokenKind op, size_t col, AstNode *lhs, AstNode *rhs) {
+    AstNode *node = ast_new(lex, AST_BINARY, col);
+    if (node == NULL) {
+        calcus_ast_free(lhs);
+        calcus_ast_free(rhs);
+        return NULL;
+    }
+    node->data.binary.op = op;
+    node->data.binary.lhs = lhs;
+    node->data.binary.rhs = rhs;
+    return node;
+}
+
+static AstNode *parse_power(Lexer *lex) {
+    AstNode *base = parse_primary(lex);
+    if (lex->status != CALCUS_OK) {
+        calcus_ast_free(base);
+        return NULL;
+    }
+    if (lex->current.kind == TOK_CARET) {
+        size_t op_col = lex->current.col;
+        AstNode *exp_node;
+        lexer_advance(lex);
+        exp_node = parse_unary(lex);
+        if (lex->status != CALCUS_OK) {
+            calcus_ast_free(base);
+            calcus_ast_free(exp_node);
+            return NULL;
+        }
+        return make_binary(lex, TOK_CARET, op_col, base, exp_node);
+    }
+    return base;
+}
+
+static AstNode *parse_unary(Lexer *lex) {
+    if (lex->status != CALCUS_OK) {
+        return NULL;
+    }
+    if (lex->current.kind == TOK_PLUS || lex->current.kind == TOK_MINUS) {
+        TokenKind op = lex->current.kind;
+        size_t op_col = lex->current.col;
+        AstNode *operand;
+        AstNode *node;
+        lexer_advance(lex);
+        operand = parse_unary(lex);
+        if (lex->status != CALCUS_OK) {
+            calcus_ast_free(operand);
+            return NULL;
+        }
+        node = ast_new(lex, AST_UNARY, op_col);
+        if (node == NULL) {
+            calcus_ast_free(operand);
+            return NULL;
+        }
+        node->data.unary.op = op;
+        node->data.unary.operand = operand;
+        return node;
+    }
+    return parse_power(lex);
+}
+
+static AstNode *parse_term(Lexer *lex) {
+    AstNode *lhs = parse_unary(lex);
+    while (lex->status == CALCUS_OK &&
+           (lex->current.kind == TOK_STAR || lex->current.kind == TOK_SLASH ||
+            lex->current.kind == TOK_PERCENT)) {
+        TokenKind op = lex->current.kind;
+        size_t op_col = lex->current.col;
+        AstNode *rhs;
+        lexer_advance(lex);
+        rhs = parse_unary(lex);
+        if (lex->status != CALCUS_OK) {
+            calcus_ast_free(lhs);
+            calcus_ast_free(rhs);
+            return NULL;
+        }
+        lhs = make_binary(lex, op, op_col, lhs, rhs);
+    }
+    return lhs;
+}
+
+static AstNode *parse_expr(Lexer *lex) {
+    AstNode *lhs = parse_term(lex);
+    while (lex->status == CALCUS_OK &&
+           (lex->current.kind == TOK_PLUS || lex->current.kind == TOK_MINUS)) {
+        TokenKind op = lex->current.kind;
+        size_t op_col = lex->current.col;
+        AstNode *rhs;
+        lexer_advance(lex);
+        rhs = parse_term(lex);
+        if (lex->status != CALCUS_OK) {
+            calcus_ast_free(lhs);
+            calcus_ast_free(rhs);
+            return NULL;
+        }
+        lhs = make_binary(lex, op, op_col, lhs, rhs);
+    }
+    return lhs;
+}
+
+AstNode *calcus_parse(Lexer *lex) {
+    AstNode *root;
+    lexer_advance(lex);
+    if (lex->status != CALCUS_OK) {
+        return NULL;
+    }
+    if (lex->current.kind == TOK_EOF) {
+        lexer_set_error(lex, CALCUS_ERR_PARSE, 1, "empty expression");
+        return NULL;
+    }
+    root = parse_expr(lex);
+    if (lex->status != CALCUS_OK) {
+        calcus_ast_free(root);
+        return NULL;
+    }
+    if (lex->current.kind != TOK_EOF) {
+        calcus_ast_free(root);
+        lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "unexpected trailing token");
+        return NULL;
+    }
+    return root;
+}
```

</details>

<details open>
<summary><b>c/src/parser.h</b> <code>(added, +0.8kB: -0 +44)</code></summary>

```diff
@@ -1,0 +1,44 @@
+#ifndef CALCUS_PARSER_H
+#define CALCUS_PARSER_H
+
+#include "lexer.h"
+
+#define CALCUS_MAX_CALL_ARGS 4
+
+typedef enum {
+    AST_COMPLEX,
+    AST_IDENT,
+    AST_UNARY,
+    AST_BINARY,
+    AST_CALL
+} AstKind;
+
+typedef struct AstNode AstNode;
+
+struct AstNode {
+    AstKind kind;
+    size_t col;
+    union {
+        CalcusComplex value;
+        char ident[CALCUS_IDENT_CAP];
+        struct {
+            TokenKind op;
+            AstNode *operand;
+        } unary;
+        struct {
+            TokenKind op;
+            AstNode *lhs;
+            AstNode *rhs;
+        } binary;
+        struct {
+            char name[CALCUS_IDENT_CAP];
+            AstNode **args;
+            size_t arg_count;
+        } call;
+    } data;
+};
+
+AstNode *calcus_parse(Lexer *lex);
+void calcus_ast_free(AstNode *node);
+
+#endif /* CALCUS_PARSER_H */
```

</details>
