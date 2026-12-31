#include "calcus.h"

#include <ctype.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static void print_usage(FILE *stream) {
    fprintf(stream,
            "usage: calcus [OPTIONS] [--] <expr>...\n"
            "options:\n"
            "  --deg                 Use degrees for real trig and inverse trig\n"
            "  --precision <0..=15>  Decimal precision (default %d)\n"
            "  --json                Emit result as a single-line JSON object\n"
            "  -h, --help            Show this help message\n"
            "  -V, --version         Show version\n",
            CALCUS_DEFAULT_PRECISION);
}

static int parse_precision(const char *arg, int *out) {
    long val = 0;
    const char *p = arg;
    if (p == NULL || *p == '\0') {
        return -1;
    }
    while (*p != '\0') {
        if (!isdigit((unsigned char)*p)) {
            return -1;
        }
        val = val * 10 + (*p - '0');
        if (val > CALCUS_MAX_PRECISION) {
            return -1;
        }
        p++;
    }
    *out = (int)val;
    return 0;
}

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
    CalcusOptions opts = calcus_default_options();
    int expr_start = argc;
    int i;
    char *expr;
    CalcusComplex value = {0.0, 0.0};
    CalcusError err;
    char out[2048];

    for (i = 1; i < argc; i++) {
        if (strcmp(argv[i], "--") == 0) {
            expr_start = i + 1;
            break;
        }
        if (strcmp(argv[i], "-h") == 0 || strcmp(argv[i], "--help") == 0) {
            print_usage(stdout);
            return 0;
        }
        if (strcmp(argv[i], "-V") == 0 || strcmp(argv[i], "--version") == 0) {
            printf("calcus %s\n", CALCUS_VERSION);
            return 0;
        }
        if (strcmp(argv[i], "--deg") == 0) {
            opts.deg = 1;
            continue;
        }
        if (strcmp(argv[i], "--json") == 0) {
            opts.json = 1;
            continue;
        }
        if (strcmp(argv[i], "--precision") == 0) {
            if (i + 1 >= argc || parse_precision(argv[++i], &opts.precision) != 0) {
                fprintf(stderr, "error: --precision requires an integer in %d..=%d\n",
                        CALCUS_MIN_PRECISION, CALCUS_MAX_PRECISION);
                return 2;
            }
            continue;
        }
        if (strncmp(argv[i], "--precision=", 12) == 0) {
            if (parse_precision(argv[i] + 12, &opts.precision) != 0) {
                fprintf(stderr, "error: --precision requires an integer in %d..=%d\n",
                        CALCUS_MIN_PRECISION, CALCUS_MAX_PRECISION);
                return 2;
            }
            continue;
        }
        if (argv[i][0] == '-' && argv[i][1] != '\0' && !looks_like_negative_number(argv[i])) {
            fprintf(stderr, "error: unknown option '%s'\n", argv[i]);
            return 2;
        }
        expr_start = i;
        break;
    }

    if (expr_start >= argc) {
        print_usage(stderr);
        return 2;
    }

    expr = join_args(argv + expr_start, argc - expr_start);
    if (expr == NULL) {
        fprintf(stderr, "error: out of memory\n");
        return 1;
    }

    if (calcus_eval_with_options(expr, &opts, &value, &err) != CALCUS_OK) {
        if (err.col > 0) {
            fprintf(stderr, "error[col %zu]: %s\n", err.col, err.message);
        } else {
            fprintf(stderr, "error: %s\n", err.message);
        }
        free(expr);
        return 1;
    }

    if (opts.json) {
        if (calcus_format_json(expr, value, opts.precision, out, sizeof(out)) != 0) {
            fprintf(stderr, "error: failed to format JSON result\n");
            free(expr);
            return 1;
        }
    } else if (calcus_format_complex(value, opts.precision, out, sizeof(out)) != 0) {
        fprintf(stderr, "error: failed to format result\n");
        free(expr);
        return 1;
    }
    free(expr);

    printf("%s\n", out);
    return 0;
}
