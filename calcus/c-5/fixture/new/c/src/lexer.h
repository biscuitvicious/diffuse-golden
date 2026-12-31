#ifndef CALCUS_LEXER_H
#define CALCUS_LEXER_H

#include "calcus.h"

#define CALCUS_IDENT_CAP 32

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

typedef struct {
    const char *src;
    size_t pos;
    Token current;
    CalcusStatus status;
    CalcusError *err;
} Lexer;

void lexer_init(Lexer *lex, const char *src, CalcusError *err);
void lexer_set_error(Lexer *lex, CalcusStatus status, size_t col, const char *fmt, ...);
void lexer_advance(Lexer *lex);

#endif /* CALCUS_LEXER_H */
