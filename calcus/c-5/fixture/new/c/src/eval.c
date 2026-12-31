#include "complex_math.h"
#include "parser.h"

#include <math.h>
#include <stdio.h>
#include <string.h>

typedef struct {
    Lexer *lex;
    const CalcusOptions *opts;
} EvalCtx;

typedef int (*BuiltinFn)(EvalCtx *ctx, size_t col, const CalcusComplex *args, CalcusComplex *out);

typedef struct {
    const char *name;
    size_t arity;
    BuiltinFn fn;
} BuiltinEntry;

typedef struct {
    const char *name;
    CalcusComplex value;
} ConstEntry;

static const ConstEntry CONSTANTS[] = {
    {"pi", {CALCUS_PI, 0.0}},
    {"e", {CALCUS_E, 0.0}},
    {"tau", {CALCUS_TAU, 0.0}},
    {"i", {0.0, 1.0}},
};

static double deg_to_rad(double d) {
    return d * (CALCUS_PI / 180.0);
}

static double rad_to_deg(double r) {
    return r * (180.0 / CALCUS_PI);
}

static int require_real(EvalCtx *ctx, size_t col, CalcusComplex z, const char *name, double *out) {
    if (fabs(z.im) >= CALCUS_ZERO_EPS) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "%s requires a real argument", name);
        return 0;
    }
    *out = z.re;
    return 1;
}

static CalcusComplex maybe_in_deg(const EvalCtx *ctx, CalcusComplex z) {
    if (ctx->opts->deg && fabs(z.im) < CALCUS_ZERO_EPS) {
        return c_make(deg_to_rad(z.re), 0.0);
    }
    return z;
}

static CalcusComplex maybe_out_deg(const EvalCtx *ctx, CalcusComplex z) {
    if (ctx->opts->deg && fabs(z.im) < CALCUS_ZERO_EPS) {
        return c_make(rad_to_deg(z.re), 0.0);
    }
    return z;
}

static int fn_sqrt(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)ctx;
    (void)col;
    *out = c_sqrt(a[0]);
    return 0;
}

static int fn_abs(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)ctx;
    (void)col;
    *out = c_make(c_abs(a[0]), 0.0);
    return 0;
}

static int fn_conj(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)ctx;
    (void)col;
    *out = c_conj(a[0]);
    return 0;
}

static int fn_re(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)ctx;
    (void)col;
    *out = c_make(a[0].re, 0.0);
    return 0;
}

static int fn_im(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)ctx;
    (void)col;
    *out = c_make(a[0].im, 0.0);
    return 0;
}

static int fn_arg(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    double angle = c_arg(a[0]);
    (void)col;
    *out = c_make(ctx->opts->deg ? rad_to_deg(angle) : angle, 0.0);
    return 0;
}

static int fn_exp(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)ctx;
    (void)col;
    *out = c_exp(a[0]);
    return 0;
}

static int fn_ln(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    if (c_ln(a[0], out) != 0) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "ln domain error");
        return -1;
    }
    return 0;
}

static int fn_log10(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    CalcusComplex res;
    if (c_ln(a[0], &res) != 0) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "log10 domain error");
        return -1;
    }
    *out = c_make(res.re / CALCUS_LN10, res.im / CALCUS_LN10);
    return 0;
}

static int fn_floor(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    double r;
    if (!require_real(ctx, col, a[0], "floor", &r)) {
        return -1;
    }
    *out = c_make(floor(r), 0.0);
    return 0;
}

static int fn_ceil(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    double r;
    if (!require_real(ctx, col, a[0], "ceil", &r)) {
        return -1;
    }
    *out = c_make(ceil(r), 0.0);
    return 0;
}

static int fn_round(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    double r;
    if (!require_real(ctx, col, a[0], "round", &r)) {
        return -1;
    }
    *out = c_make(round(r), 0.0);
    return 0;
}

static int fn_min(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    double ra, rb;
    if (!require_real(ctx, col, a[0], "min", &ra) || !require_real(ctx, col, a[1], "min", &rb)) {
        return -1;
    }
    *out = c_make((ra < rb) ? ra : rb, 0.0);
    return 0;
}

static int fn_max(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    double ra, rb;
    if (!require_real(ctx, col, a[0], "max", &ra) || !require_real(ctx, col, a[1], "max", &rb)) {
        return -1;
    }
    *out = c_make((ra > rb) ? ra : rb, 0.0);
    return 0;
}

static int fn_pow(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    const char *msg = NULL;
    if (c_pow(a[0], a[1], out, &msg) != 0) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "%s", msg ? msg : "power error");
        return -1;
    }
    return 0;
}

static int fn_sin(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)col;
    *out = c_sin(maybe_in_deg(ctx, a[0]));
    return 0;
}

static int fn_cos(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)col;
    *out = c_cos(maybe_in_deg(ctx, a[0]));
    return 0;
}

static int fn_tan(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    if (c_tan(maybe_in_deg(ctx, a[0]), out) != 0) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "tan domain error");
        return -1;
    }
    return 0;
}

static int fn_asin(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    CalcusComplex res;
    if (c_asin(a[0], &res) != 0) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "asin domain error");
        return -1;
    }
    *out = maybe_out_deg(ctx, res);
    return 0;
}

static int fn_acos(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    CalcusComplex res;
    if (c_acos(a[0], &res) != 0) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "acos domain error");
        return -1;
    }
    *out = maybe_out_deg(ctx, res);
    return 0;
}

static int fn_atan(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    CalcusComplex res;
    if (c_atan(a[0], &res) != 0) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "atan domain error");
        return -1;
    }
    *out = maybe_out_deg(ctx, res);
    return 0;
}

static int fn_atan2(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    double y, x, res;
    if (!require_real(ctx, col, a[0], "atan2", &y) ||
        !require_real(ctx, col, a[1], "atan2", &x)) {
        return -1;
    }
    res = atan2(y, x);
    *out = c_make(ctx->opts->deg ? rad_to_deg(res) : res, 0.0);
    return 0;
}

static int fn_sinh(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)ctx;
    (void)col;
    *out = c_sinh(a[0]);
    return 0;
}

static int fn_cosh(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    (void)ctx;
    (void)col;
    *out = c_cosh(a[0]);
    return 0;
}

static int fn_tanh(EvalCtx *ctx, size_t col, const CalcusComplex *a, CalcusComplex *out) {
    if (c_tanh(a[0], out) != 0) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, col, "tanh domain error");
        return -1;
    }
    return 0;
}

static const BuiltinEntry BUILTINS[] = {
    {"sqrt", 1, fn_sqrt},   {"abs", 1, fn_abs},     {"conj", 1, fn_conj},
    {"re", 1, fn_re},       {"im", 1, fn_im},       {"arg", 1, fn_arg},
    {"exp", 1, fn_exp},     {"ln", 1, fn_ln},       {"log10", 1, fn_log10},
    {"floor", 1, fn_floor}, {"ceil", 1, fn_ceil},   {"round", 1, fn_round},
    {"min", 2, fn_min},     {"max", 2, fn_max},     {"pow", 2, fn_pow},
    {"sin", 1, fn_sin},     {"cos", 1, fn_cos},     {"tan", 1, fn_tan},
    {"asin", 1, fn_asin},   {"acos", 1, fn_acos},   {"atan", 1, fn_atan},
    {"atan2", 2, fn_atan2}, {"sinh", 1, fn_sinh},   {"cosh", 1, fn_cosh},
    {"tanh", 1, fn_tanh},
};

static int lookup_constant(const char *name, CalcusComplex *out) {
    size_t i;
    for (i = 0; i < sizeof(CONSTANTS) / sizeof(CONSTANTS[0]); i++) {
        if (strcmp(CONSTANTS[i].name, name) == 0) {
            *out = CONSTANTS[i].value;
            return 1;
        }
    }
    return 0;
}

static const BuiltinEntry *lookup_builtin(const char *name) {
    size_t i;
    for (i = 0; i < sizeof(BUILTINS) / sizeof(BUILTINS[0]); i++) {
        if (strcmp(BUILTINS[i].name, name) == 0) {
            return &BUILTINS[i];
        }
    }
    return NULL;
}

static CalcusComplex eval_node(EvalCtx *ctx, const AstNode *node) {
    CalcusComplex result = c_make(0.0, 0.0);
    if (ctx->lex->status != CALCUS_OK || node == NULL) {
        return result;
    }
    switch (node->kind) {
    case AST_COMPLEX:
        return node->data.value;
    case AST_IDENT:
        if (!lookup_constant(node->data.ident, &result)) {
            lexer_set_error(ctx->lex, CALCUS_ERR_PARSE, node->col, "unknown identifier '%s'",
                            node->data.ident);
            return c_make(0.0, 0.0);
        }
        return result;
    case AST_UNARY:
        result = eval_node(ctx, node->data.unary.operand);
        if (ctx->lex->status != CALCUS_OK) {
            return c_make(0.0, 0.0);
        }
        return (node->data.unary.op == TOK_MINUS) ? c_neg(result) : result;
    case AST_BINARY: {
        CalcusComplex lhs = eval_node(ctx, node->data.binary.lhs);
        CalcusComplex rhs;
        if (ctx->lex->status != CALCUS_OK) {
            return c_make(0.0, 0.0);
        }
        rhs = eval_node(ctx, node->data.binary.rhs);
        if (ctx->lex->status != CALCUS_OK) {
            return c_make(0.0, 0.0);
        }
        switch (node->data.binary.op) {
        case TOK_PLUS:
            result = c_add(lhs, rhs);
            break;
        case TOK_MINUS:
            result = c_sub(lhs, rhs);
            break;
        case TOK_STAR:
            result = c_mul(lhs, rhs);
            break;
        case TOK_SLASH:
            if (c_div(lhs, rhs, &result) != 0) {
                lexer_set_error(ctx->lex, CALCUS_ERR_MATH, node->col, "division by zero");
                return c_make(0.0, 0.0);
            }
            break;
        case TOK_PERCENT: {
            double ra, rb;
            if (!require_real(ctx, node->col, lhs, "%", &ra) ||
                !require_real(ctx, node->col, rhs, "%", &rb)) {
                return c_make(0.0, 0.0);
            }
            if (rb == 0.0) {
                lexer_set_error(ctx->lex, CALCUS_ERR_MATH, node->col, "modulo by zero");
                return c_make(0.0, 0.0);
            }
            result = c_make(fmod(ra, rb), 0.0);
            break;
        }
        case TOK_CARET: {
            const char *msg = NULL;
            if (c_pow(lhs, rhs, &result, &msg) != 0) {
                lexer_set_error(ctx->lex, CALCUS_ERR_MATH, node->col, "%s",
                                msg ? msg : "power error");
                return c_make(0.0, 0.0);
            }
            return result;
        }
        default:
            lexer_set_error(ctx->lex, CALCUS_ERR_PARSE, node->col, "invalid binary operator");
            return c_make(0.0, 0.0);
        }
        break;
    }
    case AST_CALL: {
        const BuiltinEntry *entry = lookup_builtin(node->data.call.name);
        CalcusComplex evaluated[CALCUS_MAX_CALL_ARGS];
        size_t i;
        if (entry == NULL) {
            lexer_set_error(ctx->lex, CALCUS_ERR_PARSE, node->col, "unknown function '%s'",
                            node->data.call.name);
            return c_make(0.0, 0.0);
        }
        if (node->data.call.arg_count != entry->arity) {
            lexer_set_error(ctx->lex, CALCUS_ERR_PARSE, node->col,
                            "function '%s' expects %zu argument(s)", entry->name, entry->arity);
            return c_make(0.0, 0.0);
        }
        for (i = 0; i < entry->arity; i++) {
            evaluated[i] = eval_node(ctx, node->data.call.args[i]);
            if (ctx->lex->status != CALCUS_OK) {
                return c_make(0.0, 0.0);
            }
        }
        if (entry->fn(ctx, node->col, evaluated, &result) != 0) {
            return c_make(0.0, 0.0);
        }
        break;
    }
    }
    if (ctx->lex->status == CALCUS_OK && !c_is_finite(result)) {
        lexer_set_error(ctx->lex, CALCUS_ERR_MATH, node->col, "result is not finite");
        return c_make(0.0, 0.0);
    }
    return result;
}

CalcusOptions calcus_default_options(void) {
    CalcusOptions opts;
    opts.deg = 0;
    opts.precision = CALCUS_DEFAULT_PRECISION;
    opts.json = 0;
    return opts;
}

CalcusStatus calcus_eval_with_options(const char *expr, const CalcusOptions *opts,
                                      CalcusComplex *out, CalcusError *err) {
    CalcusOptions fallback = calcus_default_options();
    const CalcusOptions *active = (opts != NULL) ? opts : &fallback;
    Lexer lex;
    AstNode *root;
    EvalCtx ctx;
    CalcusComplex value;

    if (err != NULL) {
        err->col = 0;
        err->message[0] = '\0';
    }
    if (expr == NULL || out == NULL) {
        if (err != NULL) {
            snprintf(err->message, sizeof(err->message), "null argument");
        }
        return CALCUS_ERR_PARSE;
    }

    lexer_init(&lex, expr, err);
    root = calcus_parse(&lex);
    if (lex.status != CALCUS_OK) {
        calcus_ast_free(root);
        return lex.status;
    }

    ctx.lex = &lex;
    ctx.opts = active;
    value = eval_node(&ctx, root);
    calcus_ast_free(root);
    if (lex.status != CALCUS_OK) {
        return lex.status;
    }
    if (!c_is_finite(value)) {
        lexer_set_error(&lex, CALCUS_ERR_MATH, 0, "result is not finite");
        return lex.status;
    }
    out->re = calcus_snap_zero(value.re);
    out->im = calcus_snap_zero(value.im);
    return CALCUS_OK;
}

CalcusStatus calcus_eval(const char *expr, CalcusComplex *out, CalcusError *err) {
    return calcus_eval_with_options(expr, NULL, out, err);
}
