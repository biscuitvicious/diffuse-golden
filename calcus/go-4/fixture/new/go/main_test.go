package main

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
		{"conj()", "expects 1 argument"},
		{"re()", "expects 1 argument"},
		{"im()", "expects 1 argument"},
		{"arg()", "expects 1 argument"},
		{"abs()", "expects 1 argument"},
		{"exp()", "expects 1 argument"},
	}
	for _, tc := range cases {
		_, err := evaluate(tc.expr)
		if err == nil {
			t.Errorf("evaluate(%q) unexpectedly succeeded", tc.expr)
			continue
		}
		if !strings.Contains(err.Error(), tc.want) {
			t.Errorf("evaluate(%q) err = %q, want substring %q", tc.expr, err.Error(), tc.want)
		}
	}
}

func TestComplexMathAndFormatting(t *testing.T) {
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
	}
	for _, tc := range cases {
		if got := formatComplex(tc.z, tc.prec); got != tc.want {
			t.Errorf("formatComplex(%v, %d) = %q, want %q", tc.z, tc.prec, got, tc.want)
		}
	}

	val, err := evaluate("0 ^ 3 + pow(-2, 3) + re(log10(100))")
	if err != nil {
		t.Fatalf("unexpected error: %v", err)
	}
	if math.Abs(real(val)-(-6)) > 1e-12 || math.Abs(imag(val)) > 1e-12 {
		t.Fatalf("got %v, want -6", val)
	}
}

func TestRunRouting(t *testing.T) {
	out, code, errOut := run(nil)
	if code != 2 || out != "" || !strings.Contains(errOut, "missing expression") {
		t.Fatalf("empty args: got (%q, %d, %q)", out, code, errOut)
	}

	out, code, errOut = run([]string{"--bogus", "1"})
	if code != 2 || out != "" || !strings.Contains(errOut, "unknown option") {
		t.Fatalf("unknown option: got (%q, %d, %q)", out, code, errOut)
	}

	out, code, errOut = run([]string{"-2.5", "*", "(3", "+", "1)"})
	if code != 0 || errOut != "" || out != "-10\n" {
		t.Fatalf("leading negative: got (%q, %d, %q)", out, code, errOut)
	}

	out, code, errOut = run([]string{"1 + * 2"})
	if code != 1 || out != "" || !strings.Contains(errOut, "error[col 5]:") {
		t.Fatalf("syntax error: got (%q, %d, %q)", out, code, errOut)
	}
}
