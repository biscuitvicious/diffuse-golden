package calc

import (
	"fmt"
	"math"
	"strconv"
	"strings"
)

func snapZero(x float64) float64 {
	if math.Abs(x) < zeroSnap {
		return 0
	}
	return x
}

func trimFraction(s string) string {
	if !strings.ContainsRune(s, '.') {
		return s
	}
	s = strings.TrimRight(s, "0")
	return strings.TrimRight(s, ".")
}

// FormatReal renders x using canonical fixed-point or scientific notation.
func FormatReal(x float64, precision int) string {
	x = snapZero(x)
	if x == 0 {
		return "0"
	}
	absX := math.Abs(x)
	if absX >= fixedMin && absX < fixedMax {
		s := trimFraction(strconv.FormatFloat(x, 'f', precision, 64))
		if s == "-0" {
			return "0"
		}
		return s
	}
	s := strconv.FormatFloat(x, 'e', precision, 64)
	eIdx := strings.IndexByte(s, 'e')
	mant := trimFraction(s[:eIdx])
	exp := s[eIdx+1:]
	sign := ""
	if strings.HasPrefix(exp, "-") {
		sign = "-"
		exp = exp[1:]
	} else {
		exp = strings.TrimPrefix(exp, "+")
	}
	exp = strings.TrimLeft(exp, "0")
	if exp == "" {
		exp = "0"
	}
	return mant + "e" + sign + exp
}

// FormatComplex renders z in canonical algebraic form.
func FormatComplex(z complex128, precision int) string {
	re := snapZero(real(z))
	im := snapZero(imag(z))
	if im == 0 {
		return FormatReal(re, precision)
	}
	if re == 0 {
		if math.Abs(im-1) < zeroSnap {
			return "i"
		}
		if math.Abs(im+1) < zeroSnap {
			return "-i"
		}
		return FormatReal(im, precision) + "i"
	}
	sign := "+"
	absIm := im
	if im < 0 {
		sign = "-"
		absIm = -im
	}
	mag := "i"
	if math.Abs(absIm-1) >= zeroSnap {
		mag = FormatReal(absIm, precision) + "i"
	}
	return fmt.Sprintf("%s %s %s", FormatReal(re, precision), sign, mag)
}

func escapeJSONString(s string) string {
	var b strings.Builder
	b.Grow(len(s) + 2)
	b.WriteByte('"')
	for i := 0; i < len(s); i++ {
		c := s[i]
		switch c {
		case '"':
			b.WriteString(`\"`)
		case '\\':
			b.WriteString(`\\`)
		case '\b':
			b.WriteString(`\b`)
		case '\f':
			b.WriteString(`\f`)
		case '\n':
			b.WriteString(`\n`)
		case '\r':
			b.WriteString(`\r`)
		case '\t':
			b.WriteString(`\t`)
		default:
			if c < 0x20 {
				fmt.Fprintf(&b, `\u%04x`, c)
			} else {
				b.WriteByte(c)
			}
		}
	}
	b.WriteByte('"')
	return b.String()
}

// FormatResult formats an evaluation result as plain text or single-line JSON.
func FormatResult(expr string, z complex128, opts Options) string {
	formatted := FormatComplex(z, opts.Precision)
	if !opts.JSON {
		return formatted
	}
	reStr := FormatReal(real(z), opts.Precision)
	imStr := FormatReal(imag(z), opts.Precision)
	return fmt.Sprintf(
		`{"expr":%s,"real":%s,"imag":%s,"formatted":%s}`,
		escapeJSONString(expr),
		reStr,
		imStr,
		escapeJSONString(formatted),
	)
}
