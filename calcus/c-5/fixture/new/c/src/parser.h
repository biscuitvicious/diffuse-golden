#ifndef CALCUS_PARSER_H
#define CALCUS_PARSER_H

#include "lexer.h"

#define CALCUS_MAX_CALL_ARGS 4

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

AstNode *calcus_parse(Lexer *lex);
void calcus_ast_free(AstNode *node);

#endif /* CALCUS_PARSER_H */
