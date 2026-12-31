package calc

import (
	"math"
	"strings"
	"testing"
)

func TestEvaluateErrorsAndSpans(t *testing.T) {
	cases := []struct {
		expr string
		want string
	}{
		{"", "error[col 1]:"},
		{"   \t\r\n", "error[col 7]:"},
		{".", "error[col 1]:"},
		{"1e", "error[col 3]:"},
		{"1e+", "error[col 4]:"},
		{"1e-", "error[col 4]:"},
		{"1e999", "error[col 1]:"},
		{"3ix", "invalid suffix"},
		{"1e308 + 1e308", "error: result is not finite"},
		{"1 +", "error[col 4]:"},
		{"1 + @", "error[col 5]:"},
		{"1 + * 2", "error[col 5]:"},
		{"(1 + 2", "column 1"},
		{"1 + 2)", "error[col 6]:"},
		{"1 2", "error[col 3]:"},
		{"5 / 0", "division by zero"},
		{"5 % 0", "modulo by zero"},
		{"()", "error[col 2]:"},
		{"-(@)", "error[col 3]:"},
		{"foo", "unknown identifier"},
		{"foo(1)", "unknown function"},
		{"sqrt()", "expects 1 argument"},
		{"ln(0)", "undefined"},
		{"log10(0)", "undefined"},
		{"min(1)", "expects 2 argument"},
		{"max(1, 2, 3)", "expects 2 argument"},
		{"pow(2)", "expects 2 argument"},
		{"0 ^ -1", "undefined"},
		{"0 ^ i", "undefined"},
		{"(1 + i) % 2", "real arguments"},
		{"2 % (1 + i)", "real arguments"},
		{"floor(i)", "real arguments"},
		{"ceil(i)", "real arguments"},
		{"round(i)", "real arguments"},
		{"min(i, 1)", "real arguments"},
		{"min(1, i)", "real arguments"},
		{"max(i, 1)", "real arguments"},
		{"max(1, i)", "real arguments"},
		{"atan2(i, 1)", "real arguments"},
		{"atan2(1, i)", "real arguments"},
		{"min(1, 2", "expected ')'"},
		{"abs(@)", "error[col 5]:"},
		{"2 ^ @", "error[col 5]:"},
	}
	opts := DefaultOptions()
	for _, tc := range cases {
		_, err := Evaluate(tc.expr, opts)
		if err == nil {
			t.Errorf("Evaluate(%q) unexpectedly succeeded", tc.expr)
			continue
		}
		if !strings.Contains(err.Error(), tc.want) {
			t.Errorf("Evaluate(%q) err = %q, want substring %q", tc.expr, err.Error(), tc.want)
		}
	}
}

func TestComplexTrigAndDegrees(t *testing.T) {
	deg := Options{Degrees: true, Precision: DefaultPrecision}
	cases := []struct {
		expr string
		opts Options
		want string
	}{
		{"0 ^ 3 + pow(-2, 3) + re(log10(100))", DefaultOptions(), "-6"},
		{"cos(60)", deg, "0.5"},
		{"tan(45)", deg, "1"},
		{"acos(0.5)", deg, "60"},
		{"atan(1)", deg, "45"},
		{"arg(-1)", deg, "180"},
		{"sin(i)", deg, "1.175201194i"},
		{"tanh(0)", DefaultOptions(), "0"},
		{"re(conj(3 + 4i)) + im(conj(3 + 4i))", DefaultOptions(), "-1"},
	}
	for _, tc := range cases {
		val, err := Evaluate(tc.expr, tc.opts)
		if err != nil {
			t.Errorf("Evaluate(%q) error: %v", tc.expr, err)
			continue
		}
		if got := FormatComplex(val, tc.opts.Precision); got != tc.want {
			t.Errorf("Evaluate(%q) = %q, want %q", tc.expr, got, tc.want)
		}
	}

	// Ensure trigOutput preserves complex outputs under --deg.
	z := complex(1, 2)
	if got := trigOutput(z, deg); got != z {
		t.Errorf("trigOutput(%v, deg) = %v, want unchanged", z, got)
	}
	if got := trigInput(z, deg); got != z {
		t.Errorf("trigInput(%v, deg) = %v, want unchanged", z, got)
	}
}

func TestFormattingAndJSONEscaping(t *testing.T) {
	cases := []struct {
		z    complex128
		prec int
		want string
	}{
		{0, 9, "0"},
		{complex(0, 1), 9, "i"},
		{complex(0, -1), 9, "-i"},
		{complex(0, 2.5), 9, "2.5i"},
		{complex(3, 1), 9, "3 + i"},
		{complex(3, -1), 9, "3 - i"},
		{complex(3, -4), 9, "3 - 4i"},
		{complex(1e-13, -1e-13), 9, "0"},
		{complex(1e12, 0), 9, "1e12"},
		{complex(-2.5e-7, 0), 9, "-2.5e-7"},
		{complex(-0.0001, 0), 2, "0"},
		{complex(1e20, 0), 0, "1e20"},
	}
	for _, tc := range cases {
		if got := FormatComplex(tc.z, tc.prec); got != tc.want {
			t.Errorf("FormatComplex(%v, %d) = %q, want %q", tc.z, tc.prec, got, tc.want)
		}
	}

	opts := Options{Precision: 4, JSON: true}
	got := FormatResult("a\"b\\c\b\f\n\r\t\x01", complex(math.Pi, -1), opts)
	want := `{"expr":"a\"b\\c\b\f\n\r\t\u0001","real":3.1416,"imag":-1,"formatted":"3.1416 - i"}`
	if got != want {
		t.Errorf("FormatResult JSON:\ngot:  %s\nwant: %s", got, want)
	}
}
