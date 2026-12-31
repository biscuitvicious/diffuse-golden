#include "lexer.h"

#include <ctype.h>
#include <errno.h>
#include <math.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static int is_ident_start(char ch) {
    return isalpha((unsigned char)ch) || ch == '_';
}

static int is_ident_cont(char ch) {
    return isalnum((unsigned char)ch) || ch == '_';
}

void lexer_init(Lexer *lex, const char *src, CalcusError *err) {
    memset(lex, 0, sizeof(*lex));
    lex->src = src;
    lex->status = CALCUS_OK;
    lex->err = err;
}

void lexer_set_error(Lexer *lex, CalcusStatus status, size_t col, const char *fmt, ...) {
    va_list args;
    if (lex->status != CALCUS_OK) {
        return;
    }
    lex->status = status;
    if (lex->err == NULL) {
        return;
    }
    lex->err->col = col;
    va_start(args, fmt);
    vsnprintf(lex->err->message, sizeof(lex->err->message), fmt, args);
    va_end(args);
}

static void skip_ws(Lexer *lex) {
    while (lex->src[lex->pos] != '\0' && isspace((unsigned char)lex->src[lex->pos])) {
        lex->pos++;
    }
}

void lexer_advance(Lexer *lex) {
    size_t col;
    char ch;

    skip_ws(lex);
    col = lex->pos + 1;
    ch = lex->src[lex->pos];
    lex->current.col = col;
    lex->current.value = 0.0;
    lex->current.text[0] = '\0';
    lex->current.len = 1;

    switch (ch) {
    case '\0':
        lex->current.kind = TOK_EOF;
        lex->current.len = 0;
        return;
    case '+':
        lex->pos++;
        lex->current.kind = TOK_PLUS;
        return;
    case '-':
        lex->pos++;
        lex->current.kind = TOK_MINUS;
        return;
    case '*':
        lex->pos++;
        lex->current.kind = TOK_STAR;
        return;
    case '/':
        lex->pos++;
        lex->current.kind = TOK_SLASH;
        return;
    case '%':
        lex->pos++;
        lex->current.kind = TOK_PERCENT;
        return;
    case '^':
        lex->pos++;
        lex->current.kind = TOK_CARET;
        return;
    case '(':
        lex->pos++;
        lex->current.kind = TOK_LPAREN;
        return;
    case ')':
        lex->pos++;
        lex->current.kind = TOK_RPAREN;
        return;
    case ',':
        lex->pos++;
        lex->current.kind = TOK_COMMA;
        return;
    default:
        break;
    }

    if (is_ident_start(ch)) {
        size_t start = lex->pos;
        size_t len;
        while (is_ident_cont(lex->src[lex->pos])) {
            lex->pos++;
        }
        len = lex->pos - start;
        if (len >= sizeof(lex->current.text)) {
            lexer_set_error(lex, CALCUS_ERR_LEX, col, "identifier too long");
            lex->current.kind = TOK_EOF;
            return;
        }
        memcpy(lex->current.text, lex->src + start, len);
        lex->current.text[len] = '\0';
        lex->current.len = len;
        lex->current.kind = TOK_IDENT;
        return;
    }

    if (isdigit((unsigned char)ch) || ch == '.') {
        const char *start = lex->src + lex->pos;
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
            lexer_set_error(lex, CALCUS_ERR_LEX, col, "invalid number literal");
            lex->current.kind = TOK_EOF;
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
                lexer_set_error(lex, CALCUS_ERR_LEX, col, "invalid exponent in number literal");
                lex->current.kind = TOK_EOF;
                return;
            }
        }
        errno = 0;
        val = strtod(start, &end);
        if (end != cursor || errno == ERANGE || !isfinite(val)) {
            lexer_set_error(lex, CALCUS_ERR_LEX, col, "numeric literal out of range");
            lex->current.kind = TOK_EOF;
            return;
        }
        if (*cursor == 'i' && !is_ident_cont(cursor[1])) {
            is_imag = 1;
            cursor++;
        }
        lex->current.len = (size_t)(cursor - start);
        lex->pos = (size_t)(cursor - lex->src);
        lex->current.kind = is_imag ? TOK_IMAG : TOK_NUMBER;
        lex->current.value = val;
        return;
    }

    lexer_set_error(lex, CALCUS_ERR_LEX, col, "unexpected character '%c'", ch);
    lex->current.kind = TOK_EOF;
}
