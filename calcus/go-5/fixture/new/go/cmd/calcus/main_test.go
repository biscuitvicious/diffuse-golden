package main

import (
	"strings"
	"testing"
)

func TestRunFlagsAndErrors(t *testing.T) {
	out, code, errOut := run(nil)
	if code != 2 || out != "" || !strings.Contains(errOut, "missing expression") {
		t.Fatalf("empty args: got (%q, %d, %q)", out, code, errOut)
	}

	out, code, errOut = run([]string{"--help"})
	if code != 0 || errOut != "" || !strings.Contains(out, "usage:") {
		t.Fatalf("--help: got (%q, %d, %q)", out, code, errOut)
	}

	out, code, errOut = run([]string{"-V"})
	if code != 0 || errOut != "" || !strings.HasPrefix(out, "calcus ") {
		t.Fatalf("-V: got (%q, %d, %q)", out, code, errOut)
	}

	out, code, errOut = run([]string{"--precision"})
	if code != 2 || out != "" || !strings.Contains(errOut, "missing value") {
		t.Fatalf("missing --precision value: got (%q, %d, %q)", out, code, errOut)
	}

	out, code, errOut = run([]string{"--precision=abc", "1"})
	if code != 2 || out != "" || !strings.Contains(errOut, "invalid precision") {
		t.Fatalf("bad --precision=: got (%q, %d, %q)", out, code, errOut)
	}

	out, code, errOut = run([]string{"--precision=4", "--json", "--deg", "sin(30)"})
	if code != 0 || errOut != "" || out != `{"expr":"sin(30)","real":0.5,"imag":0,"formatted":"0.5"}`+"\n" {
		t.Fatalf("combined flags: got (%q, %d, %q)", out, code, errOut)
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
