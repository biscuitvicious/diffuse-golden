#include "calcus.h"

#include <ctype.h>
#include <errno.h>
#include <math.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define CALCUS_PI 3.14159265358979323846
#define CALCUS_E 2.71828182845904523536
#define CALCUS_TAU (2.0 * CALCUS_PI)
#define CALCUS_LN10 2.30258509299404568402
#define CALCUS_IDENT_CAP 32
#define CALCUS_MAX_CALL_ARGS 4

typedef enum {
    TOK_EOF,
    TOK_NUMBER,
    TOK_IMAG,
    TOK_IDENT,
    TOK_PLUS,
    TOK_MINUS,
    TOK_STAR,
    TOK_SLASH,
    TOK_PERCENT,
    TOK_CARET,
    TOK_LPAREN,
    TOK_RPAREN,
    TOK_COMMA
} TokenKind;

typedef struct {
    TokenKind kind;
    double value;
    char text[CALCUS_IDENT_CAP];
    size_t col;
    size_t len;
} Token;

typedef enum {
    AST_COMPLEX,
    AST_IDENT,
    AST_UNARY,
    AST_BINARY,
    AST_CALL
} AstKind;

typedef struct AstNode AstNode;

struct AstNode {
    AstKind kind;
    size_t col;
    union {
        CalcusComplex value;
        char ident[CALCUS_IDENT_CAP];
        struct {
            TokenKind op;
            AstNode *operand;
        } unary;
        struct {
            TokenKind op;
            AstNode *lhs;
            AstNode *rhs;
        } binary;
        struct {
            char name[CALCUS_IDENT_CAP];
            AstNode **args;
            size_t arg_count;
        } call;
    } data;
};

typedef struct {
    const char *src;
    size_t pos;
    Token current;
    CalcusStatus status;
    CalcusError *err;
} Parser;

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

static CalcusComplex c_make(double re, double im) {
    CalcusComplex z;
    z.re = re;
    z.im = im;
    return z;
}

static CalcusComplex c_add(CalcusComplex a, CalcusComplex b) {
    return c_make(a.re + b.re, a.im + b.im);
}

static CalcusComplex c_sub(CalcusComplex a, CalcusComplex b) {
    return c_make(a.re - b.re, a.im - b.im);
}

static CalcusComplex c_neg(CalcusComplex a) {
    return c_make(-a.re, -a.im);
}

static CalcusComplex c_mul(CalcusComplex a, CalcusComplex b) {
    return c_make(a.re * b.re - a.im * b.im, a.re * b.im + a.im * b.re);
}

static int c_div(CalcusComplex a, CalcusComplex b, CalcusComplex *out) {
    double denom = b.re * b.re + b.im * b.im;
    if (denom == 0.0 || !isfinite(denom)) {
        if (b.re == 0.0 && b.im == 0.0) {
            return -1;
        }
        if (fabs(b.re) >= fabs(b.im)) {
            double r = b.im / b.re;
            double d = b.re + b.im * r;
            *out = c_make((a.re + a.im * r) / d, (a.im - a.re * r) / d);
        } else {
            double r = b.re / b.im;
            double d = b.im + b.re * r;
            *out = c_make((a.re * r + a.im) / d, (a.im * r - a.re) / d);
        }
        return 0;
    }
    *out = c_make((a.re * b.re + a.im * b.im) / denom, (a.im * b.re - a.re * b.im) / denom);
    return 0;
}

static double c_abs(CalcusComplex z) {
    return hypot(z.re, z.im);
}

static double c_arg(CalcusComplex z) {
    double im = (z.im == 0.0) ? 0.0 : z.im;
    return atan2(im, z.re);
}

static CalcusComplex c_conj(CalcusComplex z) {
    return c_make(z.re, -z.im);
}

static CalcusComplex c_exp(CalcusComplex z) {
    double m = exp(z.re);
    return c_make(m * cos(z.im), m * sin(z.im));
}

static int c_ln(CalcusComplex z, CalcusComplex *out) {
    double r = c_abs(z);
    if (r == 0.0) {
        return -1;
    }
    *out = c_make(log(r), c_arg(z));
    return 0;
}

static CalcusComplex c_sqrt(CalcusComplex z) {
    double r = c_abs(z);
    if (r == 0.0) {
        return c_make(0.0, 0.0);
    }
    if (z.re >= 0.0) {
        double u = sqrt(0.5 * (r + z.re));
        double v = (u == 0.0) ? 0.0 : (z.im / (2.0 * u));
        return c_make(u, v);
    }
    {
        double v = sqrt(0.5 * (r - z.re));
        double u;
        if (z.im < 0.0) {
            v = -v;
        }
        u = (v == 0.0) ? 0.0 : (z.im / (2.0 * v));
        return c_make(u, v);
    }
}

static int c_is_finite(CalcusComplex z) {
    return isfinite(z.re) && isfinite(z.im);
}

static double snap_zero(double x) {
    return (fabs(x) < CALCUS_ZERO_EPS) ? 0.0 : x;
}

static void set_error(Parser *p, CalcusStatus status, size_t col, const char *fmt, ...) {
    va_list args;
    if (p->status != CALCUS_OK) {
        return;
    }
    p->status = status;
    if (p->err == NULL) {
        return;
    }
    p->err->col = col;
    va_start(args, fmt);
    vsnprintf(p->err->message, sizeof(p->err->message), fmt, args);
    va_end(args);
}

static void ast_free(AstNode *node) {
    size_t i;
    if (node == NULL) {
        return;
    }
    switch (node->kind) {
    case AST_UNARY:
        ast_free(node->data.unary.operand);
        break;
    case AST_BINARY:
        ast_free(node->data.binary.lhs);
        ast_free(node->data.binary.rhs);
        break;
    case AST_CALL:
        for (i = 0; i < node->data.call.arg_count; i++) {
            ast_free(node->data.call.args[i]);
        }
        free(node->data.call.args);
        break;
    case AST_COMPLEX:
    case AST_IDENT:
        break;
    }
    free(node);
}

static AstNode *ast_new(Parser *p, AstKind kind, size_t col) {
    AstNode *node = calloc(1, sizeof(*node));
    if (node == NULL) {
        set_error(p, CALCUS_ERR_MATH, col, "out of memory");
        return NULL;
    }
    node->kind = kind;
    node->col = col;
    return node;
}

static void skip_ws(Parser *p) {
    while (p->src[p->pos] != '\0' && isspace((unsigned char)p->src[p->pos])) {
        p->pos++;
    }
}

static int is_ident_start(char ch) {
    return isalpha((unsigned char)ch) || ch == '_';
}

static int is_ident_cont(char ch) {
    return isalnum((unsigned char)ch) || ch == '_';
}

static void advance_token(Parser *p) {
    size_t col;
    char ch;

    skip_ws(p);
    col = p->pos + 1;
    ch = p->src[p->pos];
    p->current.col = col;
    p->current.value = 0.0;
    p->current.text[0] = '\0';
    p->current.len = 1;

    switch (ch) {
    case '\0':
        p->current.kind = TOK_EOF;
        p->current.len = 0;
        return;
    case '+':
        p->pos++;
        p->current.kind = TOK_PLUS;
        return;
    case '-':
        p->pos++;
        p->current.kind = TOK_MINUS;
        return;
    case '*':
        p->pos++;
        p->current.kind = TOK_STAR;
        return;
    case '/':
        p->pos++;
        p->current.kind = TOK_SLASH;
        return;
    case '%':
        p->pos++;
        p->current.kind = TOK_PERCENT;
        return;
    case '^':
        p->pos++;
        p->current.kind = TOK_CARET;
        return;
    case '(':
        p->pos++;
        p->current.kind = TOK_LPAREN;
        return;
    case ')':
        p->pos++;
        p->current.kind = TOK_RPAREN;
        return;
    case ',':
        p->pos++;
        p->current.kind = TOK_COMMA;
        return;
    default:
        break;
    }

    if (is_ident_start(ch)) {
        size_t start = p->pos;
        size_t len;
        while (is_ident_cont(p->src[p->pos])) {
            p->pos++;
        }
        len = p->pos - start;
        if (len >= sizeof(p->current.text)) {
            set_error(p, CALCUS_ERR_LEX, col, "identifier too long");
            p->current.kind = TOK_EOF;
            return;
        }
        memcpy(p->current.text, p->src + start, len);
        p->current.text[len] = '\0';
        p->current.len = len;
        p->current.kind = TOK_IDENT;
        return;
    }

    if (isdigit((unsigned char)ch) || ch == '.') {
        const char *start = p->src + p->pos;
        const char *cursor = start;
        int has_digits = 0;
        int is_imag = 0;
        char *end = NULL;
        double val;

        while (isdigit((unsigned char)*cursor)) {
            has_digits = 1;
            cursor++;
        }
        if (*cursor == '.') {
            cursor++;
            while (isdigit((unsigned char)*cursor)) {
                has_digits = 1;
                cursor++;
            }
        }
        if (!has_digits) {
            set_error(p, CALCUS_ERR_LEX, col, "invalid number literal");
            p->current.kind = TOK_EOF;
            return;
        }
        if (*cursor == 'e' || *cursor == 'E') {
            int exp_digits = 0;
            cursor++;
            if (*cursor == '+' || *cursor == '-') {
                cursor++;
            }
            while (isdigit((unsigned char)*cursor)) {
                exp_digits = 1;
                cursor++;
            }
            if (!exp_digits) {
                set_error(p, CALCUS_ERR_LEX, col, "invalid exponent in number literal");
                p->current.kind = TOK_EOF;
                return;
            }
        }
        errno = 0;
        val = strtod(start, &end);
        if (end != cursor || errno == ERANGE || !isfinite(val)) {
            set_error(p, CALCUS_ERR_LEX, col, "numeric literal out of range");
            p->current.kind = TOK_EOF;
            return;
        }
        if (*cursor == 'i' && !is_ident_cont(cursor[1])) {
            is_imag = 1;
            cursor++;
        }
        p->current.len = (size_t)(cursor - start);
        p->pos = (size_t)(cursor - p->src);
        p->current.kind = is_imag ? TOK_IMAG : TOK_NUMBER;
        p->current.value = val;
        return;
    }

    set_error(p, CALCUS_ERR_LEX, col, "unexpected character '%c'", ch);
    p->current.kind = TOK_EOF;
}

static AstNode *parse_expr(Parser *p);
static AstNode *parse_unary(Parser *p);

static AstNode *parse_call(Parser *p, const char *name, size_t col) {
    AstNode **args = NULL;
    size_t count = 0;
    size_t cap = 0;
    AstNode *node;

    advance_token(p); /* consume '(' */
    if (p->current.kind != TOK_RPAREN) {
        for (;;) {
            AstNode *arg;
            if (count >= CALCUS_MAX_CALL_ARGS) {
                size_t i;
                for (i = 0; i < count; i++) {
                    ast_free(args[i]);
                }
                free(args);
                set_error(p, CALCUS_ERR_PARSE, p->current.col, "too many arguments");
                return NULL;
            }
            arg = parse_expr(p);
            if (p->status != CALCUS_OK) {
                size_t i;
                ast_free(arg);
                for (i = 0; i < count; i++) {
                    ast_free(args[i]);
                }
                free(args);
                return NULL;
            }
            if (count == cap) {
                size_t new_cap = (cap == 0) ? 2 : cap * 2;
                AstNode **grown = realloc(args, new_cap * sizeof(*grown));
                if (grown == NULL) {
                    size_t i;
                    ast_free(arg);
                    for (i = 0; i < count; i++) {
                        ast_free(args[i]);
                    }
                    free(args);
                    set_error(p, CALCUS_ERR_MATH, col, "out of memory");
                    return NULL;
                }
                args = grown;
                cap = new_cap;
            }
            args[count++] = arg;
            if (p->current.kind == TOK_COMMA) {
                advance_token(p);
                continue;
            }
            break;
        }
    }
    if (p->current.kind != TOK_RPAREN) {
        size_t i;
        for (i = 0; i < count; i++) {
            ast_free(args[i]);
        }
        free(args);
        set_error(p, CALCUS_ERR_PARSE, p->current.col, "expected ')' after arguments");
        return NULL;
    }
    advance_token(p); /* consume ')' */

    node = ast_new(p, AST_CALL, col);
    if (node == NULL) {
        size_t i;
        for (i = 0; i < count; i++) {
            ast_free(args[i]);
        }
        free(args);
        return NULL;
    }
    strncpy(node->data.call.name, name, sizeof(node->data.call.name) - 1);
    node->data.call.name[sizeof(node->data.call.name) - 1] = '\0';
    node->data.call.args = args;
    node->data.call.arg_count = count;
    return node;
}

static AstNode *parse_primary(Parser *p) {
    if (p->status != CALCUS_OK) {
        return NULL;
    }
    if (p->current.kind == TOK_NUMBER || p->current.kind == TOK_IMAG) {
        int is_imag = (p->current.kind == TOK_IMAG);
        AstNode *node = ast_new(p, AST_COMPLEX, p->current.col);
        if (node == NULL) {
            return NULL;
        }
        node->data.value = is_imag ? c_make(0.0, p->current.value) : c_make(p->current.value, 0.0);
        advance_token(p);
        return node;
    }
    if (p->current.kind == TOK_IDENT) {
        char name[CALCUS_IDENT_CAP];
        size_t col = p->current.col;
        strcpy(name, p->current.text);
        advance_token(p);
        if (p->current.kind == TOK_LPAREN) {
            return parse_call(p, name, col);
        }
        {
            AstNode *node = ast_new(p, AST_IDENT, col);
            if (node == NULL) {
                return NULL;
            }
            strcpy(node->data.ident, name);
            return node;
        }
    }
    if (p->current.kind == TOK_LPAREN) {
        size_t open_col = p->current.col;
        AstNode *inner;
        advance_token(p);
        if (p->current.kind == TOK_RPAREN) {
            set_error(p, CALCUS_ERR_PARSE, p->current.col, "empty parentheses");
            return NULL;
        }
        inner = parse_expr(p);
        if (p->status != CALCUS_OK) {
            ast_free(inner);
            return NULL;
        }
        if (p->current.kind != TOK_RPAREN) {
            ast_free(inner);
            set_error(p, CALCUS_ERR_PARSE, open_col, "unclosed '('");
            return NULL;
        }
        advance_token(p);
        return inner;
    }
    if (p->current.kind == TOK_EOF) {
        set_error(p, CALCUS_ERR_PARSE, p->current.col, "unexpected end of expression");
    } else {
        set_error(p, CALCUS_ERR_PARSE, p->current.col, "unexpected token");
    }
    return NULL;
}

static AstNode *parse_power(Parser *p) {
    AstNode *base = parse_primary(p);
    if (p->status != CALCUS_OK) {
        ast_free(base);
        return NULL;
    }
    if (p->current.kind == TOK_CARET) {
        size_t op_col = p->current.col;
        AstNode *exp_node;
        AstNode *node;
        advance_token(p);
        exp_node = parse_unary(p);
        if (p->status != CALCUS_OK) {
            ast_free(base);
            ast_free(exp_node);
            return NULL;
        }
        node = ast_new(p, AST_BINARY, op_col);
        if (node == NULL) {
            ast_free(base);
            ast_free(exp_node);
            return NULL;
        }
        node->data.binary.op = TOK_CARET;
        node->data.binary.lhs = base;
        node->data.binary.rhs = exp_node;
        return node;
    }
    return base;
}

static AstNode *parse_unary(Parser *p) {
    if (p->status != CALCUS_OK) {
        return NULL;
    }
    if (p->current.kind == TOK_PLUS || p->current.kind == TOK_MINUS) {
        TokenKind op = p->current.kind;
        size_t op_col = p->current.col;
        AstNode *operand;
        AstNode *node;
        advance_token(p);
        operand = parse_unary(p);
        if (p->status != CALCUS_OK) {
            ast_free(operand);
            return NULL;
        }
        node = ast_new(p, AST_UNARY, op_col);
        if (node == NULL) {
            ast_free(operand);
            return NULL;
        }
        node->data.unary.op = op;
        node->data.unary.operand = operand;
        return node;
    }
    return parse_power(p);
}

static AstNode *parse_term(Parser *p) {
    AstNode *lhs = parse_unary(p);
    while (p->status == CALCUS_OK &&
           (p->current.kind == TOK_STAR || p->current.kind == TOK_SLASH ||
            p->current.kind == TOK_PERCENT)) {
        TokenKind op = p->current.kind;
        size_t op_col = p->current.col;
        AstNode *rhs;
        AstNode *node;
        advance_token(p);
        rhs = parse_unary(p);
        if (p->status != CALCUS_OK) {
            ast_free(lhs);
            ast_free(rhs);
            return NULL;
        }
        node = ast_new(p, AST_BINARY, op_col);
        if (node == NULL) {
            ast_free(lhs);
            ast_free(rhs);
            return NULL;
        }
        node->data.binary.op = op;
        node->data.binary.lhs = lhs;
        node->data.binary.rhs = rhs;
        lhs = node;
    }
    return lhs;
}

static AstNode *parse_expr(Parser *p) {
    AstNode *lhs = parse_term(p);
    while (p->status == CALCUS_OK &&
           (p->current.kind == TOK_PLUS || p->current.kind == TOK_MINUS)) {
        TokenKind op = p->current.kind;
        size_t op_col = p->current.col;
        AstNode *rhs;
        AstNode *node;
        advance_token(p);
        rhs = parse_term(p);
        if (p->status != CALCUS_OK) {
            ast_free(lhs);
            ast_free(rhs);
            return NULL;
        }
        node = ast_new(p, AST_BINARY, op_col);
        if (node == NULL) {
            ast_free(lhs);
            ast_free(rhs);
            return NULL;
        }
        node->data.binary.op = op;
        node->data.binary.lhs = lhs;
        node->data.binary.rhs = rhs;
        lhs = node;
    }
    return lhs;
}

static int require_real(Parser *p, size_t col, CalcusComplex z, const char *ctx, double *out) {
    if (fabs(z.im) >= CALCUS_ZERO_EPS) {
        set_error(p, CALCUS_ERR_MATH, col, "%s requires a real argument", ctx);
        return 0;
    }
    *out = z.re;
    return 1;
}

static CalcusComplex eval_complex_pow(Parser *p, size_t col, CalcusComplex base,
                                      CalcusComplex exp_val) {
    CalcusComplex ln_base;
    CalcusComplex result;
    if (base.re == 0.0 && base.im == 0.0) {
        if (exp_val.re == 0.0 && exp_val.im == 0.0) {
            return c_make(1.0, 0.0);
        }
        if (exp_val.re < 0.0 || (exp_val.re == 0.0 && exp_val.im != 0.0)) {
            set_error(p, CALCUS_ERR_MATH, col, "zero cannot be raised to this power");
            return c_make(0.0, 0.0);
        }
        return c_make(0.0, 0.0);
    }
    if (base.im == 0.0 && exp_val.im == 0.0 && base.re > 0.0) {
        result = c_make(pow(base.re, exp_val.re), 0.0);
    } else {
        if (c_ln(base, &ln_base) != 0) {
            set_error(p, CALCUS_ERR_MATH, col, "power domain error");
            return c_make(0.0, 0.0);
        }
        result = c_exp(c_mul(exp_val, ln_base));
    }
    if (!c_is_finite(result)) {
        set_error(p, CALCUS_ERR_MATH, col, "result is not finite");
        return c_make(0.0, 0.0);
    }
    return result;
}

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

static CalcusComplex eval_node(Parser *p, const AstNode *node);

static CalcusComplex eval_call(Parser *p, const AstNode *node) {
    const char *name = node->data.call.name;
    size_t argc = node->data.call.arg_count;
    CalcusComplex a, b, res;
    double ra, rb;

    if (strcmp(name, "sqrt") == 0 || strcmp(name, "abs") == 0 || strcmp(name, "floor") == 0 ||
        strcmp(name, "ceil") == 0 || strcmp(name, "round") == 0 || strcmp(name, "ln") == 0 ||
        strcmp(name, "log10") == 0 || strcmp(name, "exp") == 0 || strcmp(name, "conj") == 0 ||
        strcmp(name, "re") == 0 || strcmp(name, "im") == 0 || strcmp(name, "arg") == 0) {
        if (argc != 1) {
            set_error(p, CALCUS_ERR_PARSE, node->col, "function '%s' expects 1 argument", name);
            return c_make(0.0, 0.0);
        }
        a = eval_node(p, node->data.call.args[0]);
        if (p->status != CALCUS_OK) {
            return c_make(0.0, 0.0);
        }
        if (strcmp(name, "sqrt") == 0) {
            return c_sqrt(a);
        }
        if (strcmp(name, "abs") == 0) {
            return c_make(c_abs(a), 0.0);
        }
        if (strcmp(name, "conj") == 0) {
            return c_conj(a);
        }
        if (strcmp(name, "re") == 0) {
            return c_make(a.re, 0.0);
        }
        if (strcmp(name, "im") == 0) {
            return c_make(a.im, 0.0);
        }
        if (strcmp(name, "arg") == 0) {
            return c_make(c_arg(a), 0.0);
        }
        if (strcmp(name, "exp") == 0) {
            return c_exp(a);
        }
        if (strcmp(name, "ln") == 0) {
            if (c_ln(a, &res) != 0) {
                set_error(p, CALCUS_ERR_MATH, node->col, "ln domain error");
                return c_make(0.0, 0.0);
            }
            return res;
        }
        if (strcmp(name, "log10") == 0) {
            if (c_ln(a, &res) != 0) {
                set_error(p, CALCUS_ERR_MATH, node->col, "log10 domain error");
                return c_make(0.0, 0.0);
            }
            return c_make(res.re / CALCUS_LN10, res.im / CALCUS_LN10);
        }
        if (!require_real(p, node->col, a, name, &ra)) {
            return c_make(0.0, 0.0);
        }
        if (strcmp(name, "floor") == 0) {
            return c_make(floor(ra), 0.0);
        }
        if (strcmp(name, "ceil") == 0) {
            return c_make(ceil(ra), 0.0);
        }
        return c_make(round(ra), 0.0);
    }

    if (strcmp(name, "min") == 0 || strcmp(name, "max") == 0 || strcmp(name, "pow") == 0) {
        if (argc != 2) {
            set_error(p, CALCUS_ERR_PARSE, node->col, "function '%s' expects 2 arguments", name);
            return c_make(0.0, 0.0);
        }
        a = eval_node(p, node->data.call.args[0]);
        if (p->status != CALCUS_OK) {
            return c_make(0.0, 0.0);
        }
        b = eval_node(p, node->data.call.args[1]);
        if (p->status != CALCUS_OK) {
            return c_make(0.0, 0.0);
        }
        if (strcmp(name, "pow") == 0) {
            return eval_complex_pow(p, node->col, a, b);
        }
        if (!require_real(p, node->col, a, name, &ra) ||
            !require_real(p, node->col, b, name, &rb)) {
            return c_make(0.0, 0.0);
        }
        return c_make((strcmp(name, "min") == 0) ? ((ra < rb) ? ra : rb) : ((ra > rb) ? ra : rb),
                      0.0);
    }

    set_error(p, CALCUS_ERR_PARSE, node->col, "unknown function '%s'", name);
    return c_make(0.0, 0.0);
}

static CalcusComplex eval_node(Parser *p, const AstNode *node) {
    CalcusComplex result = c_make(0.0, 0.0);
    if (p->status != CALCUS_OK || node == NULL) {
        return result;
    }
    switch (node->kind) {
    case AST_COMPLEX:
        return node->data.value;
    case AST_IDENT:
        if (!lookup_constant(node->data.ident, &result)) {
            set_error(p, CALCUS_ERR_PARSE, node->col, "unknown identifier '%s'", node->data.ident);
            return c_make(0.0, 0.0);
        }
        return result;
    case AST_UNARY:
        result = eval_node(p, node->data.unary.operand);
        if (p->status != CALCUS_OK) {
            return c_make(0.0, 0.0);
        }
        return (node->data.unary.op == TOK_MINUS) ? c_neg(result) : result;
    case AST_BINARY: {
        CalcusComplex lhs = eval_node(p, node->data.binary.lhs);
        CalcusComplex rhs;
        if (p->status != CALCUS_OK) {
            return c_make(0.0, 0.0);
        }
        rhs = eval_node(p, node->data.binary.rhs);
        if (p->status != CALCUS_OK) {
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
                set_error(p, CALCUS_ERR_MATH, node->col, "division by zero");
                return c_make(0.0, 0.0);
            }
            break;
        case TOK_PERCENT: {
            double ra, rb;
            if (!require_real(p, node->col, lhs, "%", &ra) ||
                !require_real(p, node->col, rhs, "%", &rb)) {
                return c_make(0.0, 0.0);
            }
            if (rb == 0.0) {
                set_error(p, CALCUS_ERR_MATH, node->col, "modulo by zero");
                return c_make(0.0, 0.0);
            }
            result = c_make(fmod(ra, rb), 0.0);
            break;
        }
        case TOK_CARET:
            return eval_complex_pow(p, node->col, lhs, rhs);
        default:
            set_error(p, CALCUS_ERR_PARSE, node->col, "invalid binary operator");
            return c_make(0.0, 0.0);
        }
        break;
    }
    case AST_CALL:
        result = eval_call(p, node);
        break;
    }
    if (p->status == CALCUS_OK && !c_is_finite(result)) {
        set_error(p, CALCUS_ERR_MATH, node->col, "result is not finite");
        return c_make(0.0, 0.0);
    }
    return result;
}

CalcusStatus calcus_eval(const char *expr, CalcusComplex *out, CalcusError *err) {
    Parser p;
    AstNode *root;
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

    memset(&p, 0, sizeof(p));
    p.src = expr;
    p.status = CALCUS_OK;
    p.err = err;

    advance_token(&p);
    if (p.status != CALCUS_OK) {
        return p.status;
    }
    if (p.current.kind == TOK_EOF) {
        set_error(&p, CALCUS_ERR_PARSE, 1, "empty expression");
        return p.status;
    }

    root = parse_expr(&p);
    if (p.status != CALCUS_OK) {
        ast_free(root);
        return p.status;
    }
    if (p.current.kind != TOK_EOF) {
        ast_free(root);
        set_error(&p, CALCUS_ERR_PARSE, p.current.col, "unexpected trailing token");
        return p.status;
    }

    value = eval_node(&p, root);
    ast_free(root);
    if (p.status != CALCUS_OK) {
        return p.status;
    }
    if (!c_is_finite(value)) {
        set_error(&p, CALCUS_ERR_MATH, 0, "result is not finite");
        return p.status;
    }
    out->re = snap_zero(value.re);
    out->im = snap_zero(value.im);
    return CALCUS_OK;
}

static void strip_trailing_zeros(char *num) {
    char *dot = strchr(num, '.');
    size_t len;
    if (dot == NULL) {
        return;
    }
    len = strlen(num);
    while (len > 0 && num[len - 1] == '0') {
        num[--len] = '\0';
    }
    if (len > 0 && num[len - 1] == '.') {
        num[--len] = '\0';
    }
}

int calcus_format_real(double value, int precision, char *buf, size_t buf_cap) {
    double mag;
    char tmp[128];

    if (buf == NULL || buf_cap == 0 || !isfinite(value)) {
        return -1;
    }
    if (precision < CALCUS_MIN_PRECISION) {
        precision = CALCUS_MIN_PRECISION;
    } else if (precision > CALCUS_MAX_PRECISION) {
        precision = CALCUS_MAX_PRECISION;
    }

    value = snap_zero(value);
    if (value == 0.0) {
        if (buf_cap < 2) {
            return -1;
        }
        buf[0] = '0';
        buf[1] = '\0';
        return 0;
    }

    mag = fabs(value);
    if (mag >= 1e-6 && mag < 1e12) {
        int n = snprintf(tmp, sizeof(tmp), "%.*f", precision, value);
        if (n < 0 || (size_t)n >= sizeof(tmp)) {
            return -1;
        }
        strip_trailing_zeros(tmp);
        if (strcmp(tmp, "-0") == 0) {
            strcpy(tmp, "0");
        }
    } else {
        char raw[128];
        char *e_ptr;
        char *exp_digits;
        char exp_sign = '\0';
        int n = snprintf(raw, sizeof(raw), "%.*e", precision, value);
        if (n < 0 || (size_t)n >= sizeof(raw)) {
            return -1;
        }
        e_ptr = strchr(raw, 'e');
        if (e_ptr == NULL) {
            return -1;
        }
        *e_ptr = '\0';
        strip_trailing_zeros(raw);
        exp_digits = e_ptr + 1;
        if (*exp_digits == '-') {
            exp_sign = '-';
            exp_digits++;
        } else if (*exp_digits == '+') {
            exp_digits++;
        }
        while (*exp_digits == '0' && exp_digits[1] != '\0') {
            exp_digits++;
        }
        if (exp_sign == '-') {
            n = snprintf(tmp, sizeof(tmp), "%se-%s", raw, exp_digits);
        } else {
            n = snprintf(tmp, sizeof(tmp), "%se%s", raw, exp_digits);
        }
        if (n < 0 || (size_t)n >= sizeof(tmp)) {
            return -1;
        }
    }

    if (strlen(tmp) + 1 > buf_cap) {
        return -1;
    }
    strcpy(buf, tmp);
    return 0;
}

int calcus_format_complex(CalcusComplex value, int precision, char *buf, size_t buf_cap) {
    char re_buf[128];
    char im_buf[128];
    char tmp[280];
    double re;
    double im;
    int n;

    if (buf == NULL || buf_cap == 0 || !c_is_finite(value)) {
        return -1;
    }
    re = snap_zero(value.re);
    im = snap_zero(value.im);

    if (im == 0.0) {
        return calcus_format_real(re, precision, buf, buf_cap);
    }
    if (re == 0.0) {
        if (fabs(im - 1.0) < CALCUS_ZERO_EPS) {
            n = snprintf(tmp, sizeof(tmp), "i");
        } else if (fabs(im + 1.0) < CALCUS_ZERO_EPS) {
            n = snprintf(tmp, sizeof(tmp), "-i");
        } else {
            if (calcus_format_real(im, precision, im_buf, sizeof(im_buf)) != 0) {
                return -1;
            }
            n = snprintf(tmp, sizeof(tmp), "%si", im_buf);
        }
    } else {
        double abs_im = fabs(im);
        const char *sign = (im > 0.0) ? "+" : "-";
        if (calcus_format_real(re, precision, re_buf, sizeof(re_buf)) != 0) {
            return -1;
        }
        if (fabs(abs_im - 1.0) < CALCUS_ZERO_EPS) {
            n = snprintf(tmp, sizeof(tmp), "%s %s i", re_buf, sign);
        } else {
            if (calcus_format_real(abs_im, precision, im_buf, sizeof(im_buf)) != 0) {
                return -1;
            }
            n = snprintf(tmp, sizeof(tmp), "%s %s %si", re_buf, sign, im_buf);
        }
    }

    if (n < 0 || (size_t)n >= sizeof(tmp) || (size_t)n + 1 > buf_cap) {
        return -1;
    }
    strcpy(buf, tmp);
    return 0;
}
