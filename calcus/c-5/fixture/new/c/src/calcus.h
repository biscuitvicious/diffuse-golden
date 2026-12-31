#ifndef CALCUS_H
#define CALCUS_H

#include <stddef.h>

#define CALCUS_VERSION "0.5.0"
#define CALCUS_ZERO_EPS 1e-12
#define CALCUS_DEFAULT_PRECISION 9
#define CALCUS_MIN_PRECISION 0
#define CALCUS_MAX_PRECISION 15
#define CALCUS_ERR_MSG_CAP 160

typedef enum {
    CALCUS_OK = 0,
    CALCUS_ERR_LEX = 1,
    CALCUS_ERR_PARSE = 2,
    CALCUS_ERR_MATH = 3
} CalcusStatus;

typedef struct {
    size_t col;
    char message[CALCUS_ERR_MSG_CAP];
} CalcusError;

typedef struct {
    double re;
    double im;
} CalcusComplex;

typedef struct {
    int deg;
    int precision;
    int json;
} CalcusOptions;

/* Return default CLI/evaluation options. */
CalcusOptions calcus_default_options(void);

/* Evaluate an arithmetic/complex/scientific expression into *out.
 * Populates *err on failure with a 1-based byte column (or 0 if unlocated). */
CalcusStatus calcus_eval_with_options(const char *expr, const CalcusOptions *opts,
                                      CalcusComplex *out, CalcusError *err);

/* Evaluate using default options. */
CalcusStatus calcus_eval(const char *expr, CalcusComplex *out, CalcusError *err);

/* Format a real value according to the canonical calcus specification. */
int calcus_format_real(double value, int precision, char *buf, size_t buf_cap);

/* Format a complex value according to the canonical calcus specification. */
int calcus_format_complex(CalcusComplex value, int precision, char *buf, size_t buf_cap);

/* Format an evaluation result as a single-line RFC-8259 JSON object. */
int calcus_format_json(const char *expr, CalcusComplex value, int precision,
                       char *buf, size_t buf_cap);

#endif /* CALCUS_H */
