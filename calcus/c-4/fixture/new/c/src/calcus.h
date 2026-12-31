#ifndef CALCUS_H
#define CALCUS_H

#include <stddef.h>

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

/* Evaluate an arithmetic/complex expression into *out.
 * Populates *err on failure with a 1-based byte column (or 0 if unlocated). */
CalcusStatus calcus_eval(const char *expr, CalcusComplex *out, CalcusError *err);

/* Format a real value according to the canonical calcus specification.
 * Returns 0 on success, or -1 if the value is non-finite or buf is too small. */
int calcus_format_real(double value, int precision, char *buf, size_t buf_cap);

/* Format a complex value according to the canonical calcus specification.
 * Returns 0 on success, or -1 if either component is non-finite or buf is too small. */
int calcus_format_complex(CalcusComplex value, int precision, char *buf, size_t buf_cap);

#endif /* CALCUS_H */
