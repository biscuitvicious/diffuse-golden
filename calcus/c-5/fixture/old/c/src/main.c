#include "calcus.h"

#include <ctype.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static char *join_args(char **args, int count) {
    size_t total = 0;
    char *buf;
    int i;

    for (i = 0; i < count; i++) {
        total += strlen(args[i]) + (size_t)(i > 0 ? 1 : 0);
    }
    buf = malloc(total + 1);
    if (buf == NULL) {
        return NULL;
    }
    buf[0] = '\0';
    for (i = 0; i < count; i++) {
        if (i > 0) {
            strcat(buf, " ");
        }
        strcat(buf, args[i]);
    }
    return buf;
}

static int looks_like_negative_number(const char *arg) {
    return arg[0] == '-' && (isdigit((unsigned char)arg[1]) || arg[1] == '.');
}

int main(int argc, char **argv) {
    int expr_start = 1;
    int i;
    char *expr;
    CalcusComplex value = {0.0, 0.0};
    CalcusError err;
    char out[280];

    for (i = 1; i < argc; i++) {
        if (strcmp(argv[i], "--") == 0) {
            expr_start = i + 1;
            break;
        }
        if (argv[i][0] == '-' && argv[i][1] != '\0' && !looks_like_negative_number(argv[i])) {
            fprintf(stderr, "error: unknown option '%s'\n", argv[i]);
            return 2;
        }
        expr_start = i;
        break;
    }

    if (expr_start >= argc) {
        fprintf(stderr, "usage: calcus [--] <expr>...\n");
        return 2;
    }

    expr = join_args(argv + expr_start, argc - expr_start);
    if (expr == NULL) {
        fprintf(stderr, "error: out of memory\n");
        return 1;
    }

    if (calcus_eval(expr, &value, &err) != CALCUS_OK) {
        if (err.col > 0) {
            fprintf(stderr, "error[col %zu]: %s\n", err.col, err.message);
        } else {
            fprintf(stderr, "error: %s\n", err.message);
        }
        free(expr);
        return 1;
    }
    free(expr);

    if (calcus_format_complex(value, CALCUS_DEFAULT_PRECISION, out, sizeof(out)) != 0) {
        fprintf(stderr, "error: failed to format result\n");
        return 1;
    }

    printf("%s\n", out);
    return 0;
}
