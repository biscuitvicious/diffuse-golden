#include "parser.h"
#include "complex_math.h"

#include <stdlib.h>
#include <string.h>

static void free_arg_list(AstNode **args, size_t count) {
    size_t i;
    for (i = 0; i < count; i++) {
        calcus_ast_free(args[i]);
    }
    free(args);
}

void calcus_ast_free(AstNode *node) {
    if (node == NULL) {
        return;
    }
    switch (node->kind) {
    case AST_UNARY:
        calcus_ast_free(node->data.unary.operand);
        break;
    case AST_BINARY:
        calcus_ast_free(node->data.binary.lhs);
        calcus_ast_free(node->data.binary.rhs);
        break;
    case AST_CALL:
        free_arg_list(node->data.call.args, node->data.call.arg_count);
        break;
    case AST_COMPLEX:
    case AST_IDENT:
        break;
    }
    free(node);
}

static AstNode *ast_new(Lexer *lex, AstKind kind, size_t col) {
    AstNode *node = calloc(1, sizeof(*node));
    if (node == NULL) {
        lexer_set_error(lex, CALCUS_ERR_MATH, col, "out of memory");
        return NULL;
    }
    node->kind = kind;
    node->col = col;
    return node;
}

static AstNode *parse_expr(Lexer *lex);
static AstNode *parse_unary(Lexer *lex);

static AstNode *parse_call(Lexer *lex, const char *name, size_t col) {
    AstNode **args = NULL;
    size_t count = 0;
    size_t cap = 0;
    AstNode *node;

    lexer_advance(lex); /* consume '(' */
    if (lex->current.kind != TOK_RPAREN) {
        for (;;) {
            AstNode *arg;
            if (count >= CALCUS_MAX_CALL_ARGS) {
                free_arg_list(args, count);
                lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "too many arguments");
                return NULL;
            }
            arg = parse_expr(lex);
            if (lex->status != CALCUS_OK) {
                calcus_ast_free(arg);
                free_arg_list(args, count);
                return NULL;
            }
            if (count == cap) {
                size_t new_cap = (cap == 0) ? 2 : cap * 2;
                AstNode **grown = realloc(args, new_cap * sizeof(*grown));
                if (grown == NULL) {
                    calcus_ast_free(arg);
                    free_arg_list(args, count);
                    lexer_set_error(lex, CALCUS_ERR_MATH, col, "out of memory");
                    return NULL;
                }
                args = grown;
                cap = new_cap;
            }
            args[count++] = arg;
            if (lex->current.kind == TOK_COMMA) {
                lexer_advance(lex);
                continue;
            }
            break;
        }
    }
    if (lex->current.kind != TOK_RPAREN) {
        free_arg_list(args, count);
        lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "expected ')' after arguments");
        return NULL;
    }
    lexer_advance(lex); /* consume ')' */

    node = ast_new(lex, AST_CALL, col);
    if (node == NULL) {
        free_arg_list(args, count);
        return NULL;
    }
    strncpy(node->data.call.name, name, sizeof(node->data.call.name) - 1);
    node->data.call.name[sizeof(node->data.call.name) - 1] = '\0';
    node->data.call.args = args;
    node->data.call.arg_count = count;
    return node;
}

static AstNode *parse_primary(Lexer *lex) {
    if (lex->status != CALCUS_OK) {
        return NULL;
    }
    if (lex->current.kind == TOK_NUMBER || lex->current.kind == TOK_IMAG) {
        int is_imag = (lex->current.kind == TOK_IMAG);
        AstNode *node = ast_new(lex, AST_COMPLEX, lex->current.col);
        if (node == NULL) {
            return NULL;
        }
        node->data.value =
            is_imag ? c_make(0.0, lex->current.value) : c_make(lex->current.value, 0.0);
        lexer_advance(lex);
        return node;
    }
    if (lex->current.kind == TOK_IDENT) {
        char name[CALCUS_IDENT_CAP];
        size_t col = lex->current.col;
        strcpy(name, lex->current.text);
        lexer_advance(lex);
        if (lex->current.kind == TOK_LPAREN) {
            return parse_call(lex, name, col);
        }
        {
            AstNode *node = ast_new(lex, AST_IDENT, col);
            if (node == NULL) {
                return NULL;
            }
            strcpy(node->data.ident, name);
            return node;
        }
    }
    if (lex->current.kind == TOK_LPAREN) {
        size_t open_col = lex->current.col;
        AstNode *inner;
        lexer_advance(lex);
        if (lex->current.kind == TOK_RPAREN) {
            lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "empty parentheses");
            return NULL;
        }
        inner = parse_expr(lex);
        if (lex->status != CALCUS_OK) {
            calcus_ast_free(inner);
            return NULL;
        }
        if (lex->current.kind != TOK_RPAREN) {
            calcus_ast_free(inner);
            lexer_set_error(lex, CALCUS_ERR_PARSE, open_col, "unclosed '('");
            return NULL;
        }
        lexer_advance(lex);
        return inner;
    }
    if (lex->current.kind == TOK_EOF) {
        lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "unexpected end of expression");
    } else {
        lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "unexpected token");
    }
    return NULL;
}

static AstNode *make_binary(Lexer *lex, TokenKind op, size_t col, AstNode *lhs, AstNode *rhs) {
    AstNode *node = ast_new(lex, AST_BINARY, col);
    if (node == NULL) {
        calcus_ast_free(lhs);
        calcus_ast_free(rhs);
        return NULL;
    }
    node->data.binary.op = op;
    node->data.binary.lhs = lhs;
    node->data.binary.rhs = rhs;
    return node;
}

static AstNode *parse_power(Lexer *lex) {
    AstNode *base = parse_primary(lex);
    if (lex->status != CALCUS_OK) {
        calcus_ast_free(base);
        return NULL;
    }
    if (lex->current.kind == TOK_CARET) {
        size_t op_col = lex->current.col;
        AstNode *exp_node;
        lexer_advance(lex);
        exp_node = parse_unary(lex);
        if (lex->status != CALCUS_OK) {
            calcus_ast_free(base);
            calcus_ast_free(exp_node);
            return NULL;
        }
        return make_binary(lex, TOK_CARET, op_col, base, exp_node);
    }
    return base;
}

static AstNode *parse_unary(Lexer *lex) {
    if (lex->status != CALCUS_OK) {
        return NULL;
    }
    if (lex->current.kind == TOK_PLUS || lex->current.kind == TOK_MINUS) {
        TokenKind op = lex->current.kind;
        size_t op_col = lex->current.col;
        AstNode *operand;
        AstNode *node;
        lexer_advance(lex);
        operand = parse_unary(lex);
        if (lex->status != CALCUS_OK) {
            calcus_ast_free(operand);
            return NULL;
        }
        node = ast_new(lex, AST_UNARY, op_col);
        if (node == NULL) {
            calcus_ast_free(operand);
            return NULL;
        }
        node->data.unary.op = op;
        node->data.unary.operand = operand;
        return node;
    }
    return parse_power(lex);
}

static AstNode *parse_term(Lexer *lex) {
    AstNode *lhs = parse_unary(lex);
    while (lex->status == CALCUS_OK &&
           (lex->current.kind == TOK_STAR || lex->current.kind == TOK_SLASH ||
            lex->current.kind == TOK_PERCENT)) {
        TokenKind op = lex->current.kind;
        size_t op_col = lex->current.col;
        AstNode *rhs;
        lexer_advance(lex);
        rhs = parse_unary(lex);
        if (lex->status != CALCUS_OK) {
            calcus_ast_free(lhs);
            calcus_ast_free(rhs);
            return NULL;
        }
        lhs = make_binary(lex, op, op_col, lhs, rhs);
    }
    return lhs;
}

static AstNode *parse_expr(Lexer *lex) {
    AstNode *lhs = parse_term(lex);
    while (lex->status == CALCUS_OK &&
           (lex->current.kind == TOK_PLUS || lex->current.kind == TOK_MINUS)) {
        TokenKind op = lex->current.kind;
        size_t op_col = lex->current.col;
        AstNode *rhs;
        lexer_advance(lex);
        rhs = parse_term(lex);
        if (lex->status != CALCUS_OK) {
            calcus_ast_free(lhs);
            calcus_ast_free(rhs);
            return NULL;
        }
        lhs = make_binary(lex, op, op_col, lhs, rhs);
    }
    return lhs;
}

AstNode *calcus_parse(Lexer *lex) {
    AstNode *root;
    lexer_advance(lex);
    if (lex->status != CALCUS_OK) {
        return NULL;
    }
    if (lex->current.kind == TOK_EOF) {
        lexer_set_error(lex, CALCUS_ERR_PARSE, 1, "empty expression");
        return NULL;
    }
    root = parse_expr(lex);
    if (lex->status != CALCUS_OK) {
        calcus_ast_free(root);
        return NULL;
    }
    if (lex->current.kind != TOK_EOF) {
        calcus_ast_free(root);
        lexer_set_error(lex, CALCUS_ERR_PARSE, lex->current.col, "unexpected trailing token");
        return NULL;
    }
    return root;
}
