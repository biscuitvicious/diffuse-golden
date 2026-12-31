#include "complex_math.h"

#include <math.h>
#include <stdio.h>
#include <string.h>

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

    value = calcus_snap_zero(value);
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
    re = calcus_snap_zero(value.re);
    im = calcus_snap_zero(value.im);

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

static int json_escape(const char *src, char *dst, size_t dst_cap) {
    size_t out = 0;
    const unsigned char *p = (const unsigned char *)src;
    while (*p != '\0') {
        unsigned char c = *p++;
        const char *esc = NULL;
        char ubuf[7];
        size_t len;
        switch (c) {
        case '"':
            esc = "\\\"";
            break;
        case '\\':
            esc = "\\\\";
            break;
        case '\b':
            esc = "\\b";
            break;
        case '\f':
            esc = "\\f";
            break;
        case '\n':
            esc = "\\n";
            break;
        case '\r':
            esc = "\\r";
            break;
        case '\t':
            esc = "\\t";
            break;
        default:
            if (c < 0x20) {
                snprintf(ubuf, sizeof(ubuf), "\\u%04x", (unsigned int)c);
                esc = ubuf;
            }
            break;
        }
        if (esc != NULL) {
            len = strlen(esc);
            if (out + len + 1 > dst_cap) {
                return -1;
            }
            memcpy(dst + out, esc, len);
            out += len;
        } else {
            if (out + 2 > dst_cap) {
                return -1;
            }
            dst[out++] = (char)c;
        }
    }
    if (out + 1 > dst_cap) {
        return -1;
    }
    dst[out] = '\0';
    return 0;
}

int calcus_format_json(const char *expr, CalcusComplex value, int precision,
                       char *buf, size_t buf_cap) {
    char re_buf[128];
    char im_buf[128];
    char fmt_buf[280];
    char esc_expr[1024];
    char esc_fmt[560];
    int n;

    if (expr == NULL || buf == NULL || buf_cap == 0) {
        return -1;
    }
    if (calcus_format_real(value.re, precision, re_buf, sizeof(re_buf)) != 0 ||
        calcus_format_real(value.im, precision, im_buf, sizeof(im_buf)) != 0 ||
        calcus_format_complex(value, precision, fmt_buf, sizeof(fmt_buf)) != 0) {
        return -1;
    }
    if (json_escape(expr, esc_expr, sizeof(esc_expr)) != 0 ||
        json_escape(fmt_buf, esc_fmt, sizeof(esc_fmt)) != 0) {
        return -1;
    }
    n = snprintf(buf, buf_cap, "{\"expr\":\"%s\",\"real\":%s,\"imag\":%s,\"formatted\":\"%s\"}",
                 esc_expr, re_buf, im_buf, esc_fmt);
    if (n < 0 || (size_t)n >= buf_cap) {
        return -1;
    }
    return 0;
}
