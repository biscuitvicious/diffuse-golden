### Diff Summary

**12 files changed**: **-846** deletions, **+1124** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `go/Makefile` | `377B +11B` | -2 | +2 |
| `go/README.md` | `0.8kB +0.7kB` | -2 | +12 |
| `go/{main_test.go => internal/calc/calc_test.go}` | `renamed, 3.9kB +416B` | -41 | +57 |
| `go/cmd/calcus/main.go` | `added, +3kB` | -0 | +119 |
| `go/cmd/calcus/main_test.go` | `added, +1.8kB` | -0 | +53 |
| `go/internal/calc/calc.go` | `added, +1.8kB` | -0 | +80 |
| `go/internal/calc/eval.go` | `added, +6kB` | -0 | +221 |
| `go/internal/calc/format.go` | `added, +2.6kB` | -0 | +134 |
| `go/internal/calc/lexer.go` | `added, +3.3kB` | -0 | +170 |
| `go/internal/calc/math.go` | `added, +1.5kB` | -0 | +71 |
| `go/internal/calc/parser.go` | `added, +4.1kB` | -0 | +205 |
| `go/main.go` | `deleted, −17kB` | -801 | +0 |

<details open>
<summary><b>go/Makefile</b> <code>(377B +11B: -2 +2)</code></summary>

```diff
@@ -7,18 +7,18 @@
 all: $(BIN)
 
 $(BIN):
 	mkdir -p $(BUILD_DIR)
-	$(GO) build -o $(BIN) .
+	$(GO) build -o $(BIN) ./cmd/calcus
 
 vet:
 	$(GO) vet ./...
 
 unit:
 	$(GO) test -race -cover ./...
 
 acceptance: $(BIN)
-	python3 ../harness/run_acceptance.py --stage 4 -- ./$(BIN)
+	python3 ../harness/run_acceptance.py --stage 5 -- ./$(BIN)
 
 test: vet unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>go/README.md</b> <code>(0.8kB +0.7kB: -2 +12)</code></summary>

```diff
@@ -1,12 +1,22 @@
 # calcus (Go)
 
-Standard-library Go implementation of `calcus` following `../SPEC.md`.
+Modular standard-library Go implementation of `calcus` following `../SPEC.md`.
+
+## Layout
+
+- `cmd/calcus/main.go` — CLI flag parser (`--deg`, `--precision`, `--json`, `--help`, `--version`) and exit-code routing.
+- `internal/calc/calc.go` — Public `Options`, `CalcError`, `Evaluate`, and `FormatResult`.
+- `internal/calc/lexer.go` — Tokenizer with 1-based byte-column spans and imaginary literals.
+- `internal/calc/parser.go` — Recursive-descent AST builder.
+- `internal/calc/math.go` — Complex arithmetic, elementary, trigonometric, and hyperbolic math.
+- `internal/calc/eval.go` — Built-in function dispatch table and AST evaluator.
+- `internal/calc/format.go` — Canonical real, complex, and RFC-8259 JSON formatting.
 
 ## Build and test
 
 ```sh
 make
 make test
 ```
 
-Stage: **4** — Complex numbers.
+Stage: **5** — Complete specification with modular architecture.
```

</details>

<details open>
<summary><b>go/{main_test.go => internal/calc/calc_test.go}</b> <code>(renamed, 3.9kB +416B: -41 +57)</code></summary>

```diff
@@ -1,5 +1,5 @@
-package main
+package calc
 
 import (
 	"math"
 	"strings"

@@ -48,28 +48,66 @@
 		{"min(i, 1)", "real arguments"},
 		{"min(1, i)", "real arguments"},
 		{"max(i, 1)", "real arguments"},
 		{"max(1, i)", "real arguments"},
-		{"conj()", "expects 1 argument"},
-		{"re()", "expects 1 argument"},
-		{"im()", "expects 1 argument"},
-		{"arg()", "expects 1 argument"},
-		{"abs()", "expects 1 argument"},
-		{"exp()", "expects 1 argument"},
+		{"atan2(i, 1)", "real arguments"},
+		{"atan2(1, i)", "real arguments"},
+		{"min(1, 2", "expected ')'"},
+		{"abs(@)", "error[col 5]:"},
+		{"2 ^ @", "error[col 5]:"},
 	}
+	opts := DefaultOptions()
 	for _, tc := range cases {
-		_, err := evaluate(tc.expr)
+		_, err := Evaluate(tc.expr, opts)
 		if err == nil {
-			t.Errorf("evaluate(%q) unexpectedly succeeded", tc.expr)
+			t.Errorf("Evaluate(%q) unexpectedly succeeded", tc.expr)
 			continue
 		}
 		if !strings.Contains(err.Error(), tc.want) {
-			t.Errorf("evaluate(%q) err = %q, want substring %q", tc.expr, err.Error(), tc.want)
+			t.Errorf("Evaluate(%q) err = %q, want substring %q", tc.expr, err.Error(), tc.want)
 		}
 	}
 }
 
-func TestComplexMathAndFormatting(t *testing.T) {
+func TestComplexTrigAndDegrees(t *testing.T) {
+	deg := Options{Degrees: true, Precision: DefaultPrecision}
+	cases := []struct {
+		expr string
+		opts Options
+		want string
+	}{
+		{"0 ^ 3 + pow(-2, 3) + re(log10(100))", DefaultOptions(), "-6"},
+		{"cos(60)", deg, "0.5"},
+		{"tan(45)", deg, "1"},
+		{"acos(0.5)", deg, "60"},
+		{"atan(1)", deg, "45"},
+		{"arg(-1)", deg, "180"},
+		{"sin(i)", deg, "1.175201194i"},
+		{"tanh(0)", DefaultOptions(), "0"},
+		{"re(conj(3 + 4i)) + im(conj(3 + 4i))", DefaultOptions(), "-1"},
+	}
+	for _, tc := range cases {
+		val, err := Evaluate(tc.expr, tc.opts)
+		if err != nil {
+			t.Errorf("Evaluate(%q) error: %v", tc.expr, err)
+			continue
+		}
+		if got := FormatComplex(val, tc.opts.Precision); got != tc.want {
+			t.Errorf("Evaluate(%q) = %q, want %q", tc.expr, got, tc.want)
+		}
+	}
+
+	// Ensure trigOutput preserves complex outputs under --deg.
+	z := complex(1, 2)
+	if got := trigOutput(z, deg); got != z {
+		t.Errorf("trigOutput(%v, deg) = %v, want unchanged", z, got)
+	}
+	if got := trigInput(z, deg); got != z {
+		t.Errorf("trigInput(%v, deg) = %v, want unchanged", z, got)
+	}
+}
+
+func TestFormattingAndJSONEscaping(t *testing.T) {
 	cases := []struct {
 		z    complex128
 		prec int
 		want string

@@ -84,41 +122,19 @@
 		{complex(1e-13, -1e-13), 9, "0"},
 		{complex(1e12, 0), 9, "1e12"},
 		{complex(-2.5e-7, 0), 9, "-2.5e-7"},
 		{complex(-0.0001, 0), 2, "0"},
+		{complex(1e20, 0), 0, "1e20"},
 	}
 	for _, tc := range cases {
-		if got := formatComplex(tc.z, tc.prec); got != tc.want {
-			t.Errorf("formatComplex(%v, %d) = %q, want %q", tc.z, tc.prec, got, tc.want)
+		if got := FormatComplex(tc.z, tc.prec); got != tc.want {
+			t.Errorf("FormatComplex(%v, %d) = %q, want %q", tc.z, tc.prec, got, tc.want)
 		}
 	}
 
-	val, err := evaluate("0 ^ 3 + pow(-2, 3) + re(log10(100))")
-	if err != nil {
-		t.Fatalf("unexpected error: %v", err)
-	}
-	if math.Abs(real(val)-(-6)) > 1e-12 || math.Abs(imag(val)) > 1e-12 {
-		t.Fatalf("got %v, want -6", val)
-	}
-}
-
-func TestRunRouting(t *testing.T) {
-	out, code, errOut := run(nil)
-	if code != 2 || out != "" || !strings.Contains(errOut, "missing expression") {
-		t.Fatalf("empty args: got (%q, %d, %q)", out, code, errOut)
-	}
-
-	out, code, errOut = run([]string{"--bogus", "1"})
-	if code != 2 || out != "" || !strings.Contains(errOut, "unknown option") {
-		t.Fatalf("unknown option: got (%q, %d, %q)", out, code, errOut)
-	}
-
-	out, code, errOut = run([]string{"-2.5", "*", "(3", "+", "1)"})
-	if code != 0 || errOut != "" || out != "-10\n" {
-		t.Fatalf("leading negative: got (%q, %d, %q)", out, code, errOut)
-	}
-
-	out, code, errOut = run([]string{"1 + * 2"})
-	if code != 1 || out != "" || !strings.Contains(errOut, "error[col 5]:") {
-		t.Fatalf("syntax error: got (%q, %d, %q)", out, code, errOut)
+	opts := Options{Precision: 4, JSON: true}
+	got := FormatResult("a\"b\\c\b\f\n\r\t\x01", complex(math.Pi, -1), opts)
+	want := `{"expr":"a\"b\\c\b\f\n\r\t\u0001","real":3.1416,"imag":-1,"formatted":"3.1416 - i"}`
+	if got != want {
+		t.Errorf("FormatResult JSON:\ngot:  %s\nwant: %s", got, want)
 	}
 }
```

</details>

<details open>
<summary><b>go/cmd/calcus/main.go</b> <code>(added, +3kB: -0 +119)</code></summary>

```diff
@@ -1,0 +1,119 @@
+// calcus is a command-line arithmetic and scientific expression calculator.
+package main
+
+import (
+	"fmt"
+	"os"
+	"strconv"
+	"strings"
+
+	"calcus/internal/calc"
+)
+
+const usageText = `usage: calcus [OPTIONS] [--] <EXPR>...
+
+options:
+  --deg              use degrees for real trig inputs and outputs
+  --precision <N>    decimal precision (0..=15, default 9)
+  --json             emit result as single-line JSON
+  -h, --help         show this help text and exit
+  -V, --version      show version and exit
+`
+
+func isDigit(b byte) bool {
+	return b >= '0' && b <= '9'
+}
+
+func isLeadingNegativeNumber(arg string) bool {
+	return len(arg) >= 2 && arg[0] == '-' && (isDigit(arg[1]) || arg[1] == '.')
+}
+
+func parsePrecision(raw string) (int, error) {
+	val, err := strconv.Atoi(raw)
+	if err != nil || val < calc.MinPrecision || val > calc.MaxPrecision {
+		return 0, fmt.Errorf("invalid precision %q (expected %d..=%d)", raw, calc.MinPrecision, calc.MaxPrecision)
+	}
+	return val, nil
+}
+
+func parseArgs(args []string) (expr string, opts calc.Options, showHelp, showVersion bool, err error) {
+	opts = calc.DefaultOptions()
+	var parts []string
+	afterDashDash := false
+
+	for i := 0; i < len(args); i++ {
+		arg := args[i]
+		if !afterDashDash {
+			switch {
+			case arg == "--":
+				afterDashDash = true
+				continue
+			case arg == "--deg":
+				opts.Degrees = true
+				continue
+			case arg == "--json":
+				opts.JSON = true
+				continue
+			case arg == "-h" || arg == "--help":
+				return "", opts, true, false, nil
+			case arg == "-V" || arg == "--version":
+				return "", opts, false, true, nil
+			case arg == "--precision":
+				if i+1 >= len(args) {
+					return "", opts, false, false, fmt.Errorf("missing value for --precision")
+				}
+				i++
+				p, perr := parsePrecision(args[i])
+				if perr != nil {
+					return "", opts, false, false, perr
+				}
+				opts.Precision = p
+				continue
+			case strings.HasPrefix(arg, "--precision="):
+				p, perr := parsePrecision(strings.TrimPrefix(arg, "--precision="))
+				if perr != nil {
+					return "", opts, false, false, perr
+				}
+				opts.Precision = p
+				continue
+			case strings.HasPrefix(arg, "-") && arg != "-" && !isLeadingNegativeNumber(arg):
+				return "", opts, false, false, fmt.Errorf("unknown option %q", arg)
+			}
+		}
+		parts = append(parts, arg)
+	}
+
+	if len(parts) == 0 {
+		return "", opts, false, false, fmt.Errorf("missing expression")
+	}
+	return strings.Join(parts, " "), opts, false, false, nil
+}
+
+func run(args []string) (stdout string, code int, stderr string) {
+	expr, opts, showHelp, showVersion, err := parseArgs(args)
+	if err != nil {
+		return "", 2, fmt.Sprintf("error: %s\n%s", err, usageText)
+	}
+	if showHelp {
+		return usageText, 0, ""
+	}
+	if showVersion {
+		return fmt.Sprintf("calcus %s\n", calc.Version), 0, ""
+	}
+	val, err := calc.Evaluate(expr, opts)
+	if err != nil {
+		return "", 1, err.Error() + "\n"
+	}
+	return calc.FormatResult(expr, val, opts) + "\n", 0, ""
+}
+
+func main() {
+	out, code, errOut := run(os.Args[1:])
+	if out != "" {
+		_, _ = os.Stdout.WriteString(out)
+	}
+	if errOut != "" {
+		_, _ = os.Stderr.WriteString(errOut)
+	}
+	os.Exit(code)
+}
```

</details>

<details open>
<summary><b>go/cmd/calcus/main_test.go</b> <code>(added, +1.8kB: -0 +53)</code></summary>

```diff
@@ -1,0 +1,53 @@
+package main
+
+import (
+	"strings"
+	"testing"
+)
+
+func TestRunFlagsAndErrors(t *testing.T) {
+	out, code, errOut := run(nil)
+	if code != 2 || out != "" || !strings.Contains(errOut, "missing expression") {
+		t.Fatalf("empty args: got (%q, %d, %q)", out, code, errOut)
+	}
+
+	out, code, errOut = run([]string{"--help"})
+	if code != 0 || errOut != "" || !strings.Contains(out, "usage:") {
+		t.Fatalf("--help: got (%q, %d, %q)", out, code, errOut)
+	}
+
+	out, code, errOut = run([]string{"-V"})
+	if code != 0 || errOut != "" || !strings.HasPrefix(out, "calcus ") {
+		t.Fatalf("-V: got (%q, %d, %q)", out, code, errOut)
+	}
+
+	out, code, errOut = run([]string{"--precision"})
+	if code != 2 || out != "" || !strings.Contains(errOut, "missing value") {
+		t.Fatalf("missing --precision value: got (%q, %d, %q)", out, code, errOut)
+	}
+
+	out, code, errOut = run([]string{"--precision=abc", "1"})
+	if code != 2 || out != "" || !strings.Contains(errOut, "invalid precision") {
+		t.Fatalf("bad --precision=: got (%q, %d, %q)", out, code, errOut)
+	}
+
+	out, code, errOut = run([]string{"--precision=4", "--json", "--deg", "sin(30)"})
+	if code != 0 || errOut != "" || out != `{"expr":"sin(30)","real":0.5,"imag":0,"formatted":"0.5"}`+"\n" {
+		t.Fatalf("combined flags: got (%q, %d, %q)", out, code, errOut)
+	}
+
+	out, code, errOut = run([]string{"--bogus", "1"})
+	if code != 2 || out != "" || !strings.Contains(errOut, "unknown option") {
+		t.Fatalf("unknown option: got (%q, %d, %q)", out, code, errOut)
+	}
+
+	out, code, errOut = run([]string{"-2.5", "*", "(3", "+", "1)"})
+	if code != 0 || errOut != "" || out != "-10\n" {
+		t.Fatalf("leading negative: got (%q, %d, %q)", out, code, errOut)
+	}
+
+	out, code, errOut = run([]string{"1 + * 2"})
+	if code != 1 || out != "" || !strings.Contains(errOut, "error[col 5]:") {
+		t.Fatalf("syntax error: got (%q, %d, %q)", out, code, errOut)
+	}
+}
```

</details>

<details open>
<summary><b>go/internal/calc/calc.go</b> <code>(added, +1.8kB: -0 +80)</code></summary>

```diff
@@ -1,0 +1,80 @@
+// Package calc implements lexing, parsing, complex/scientific evaluation,
+// and canonical formatting for the calcus CLI calculator.
+package calc
+
+import "fmt"
+
+const (
+	// Version is the calcus specification release version.
+	Version = "1.0.0"
+
+	// DefaultPrecision is the default decimal precision for real formatting.
+	DefaultPrecision = 9
+
+	// MinPrecision is the minimum supported --precision value.
+	MinPrecision = 0
+
+	// MaxPrecision is the maximum supported --precision value.
+	MaxPrecision = 15
+
+	zeroSnap = 1e-12
+	fixedMin = 1e-6
+	fixedMax = 1e12
+)
+
+// Options controls evaluation and output formatting.
+type Options struct {
+	Degrees   bool
+	Precision int
+	JSON      bool
+}
+
+// DefaultOptions returns the standard calcus configuration.
+func DefaultOptions() Options {
+	return Options{Precision: DefaultPrecision}
+}
+
+// CalcError represents a lexical, syntax, or runtime error with an optional
+// 1-based byte column span.
+type CalcError struct {
+	Col int
+	Msg string
+}
+
+func (e *CalcError) Error() string {
+	if e.Col > 0 {
+		return fmt.Sprintf("error[col %d]: %s", e.Col, e.Msg)
+	}
+	return fmt.Sprintf("error: %s", e.Msg)
+}
+
+func errAt(col int, format string, args ...any) error {
+	return &CalcError{Col: col, Msg: fmt.Sprintf(format, args...)}
+}
+
+func errRuntime(format string, args ...any) error {
+	return &CalcError{Msg: fmt.Sprintf(format, args...)}
+}
+
+// Evaluate parses and evaluates expr under opts, rejecting non-finite results.
+func Evaluate(expr string, opts Options) (complex128, error) {
+	p, err := newParser(expr)
+	if err != nil {
+		return 0, err
+	}
+	ast, err := p.parseExpr()
+	if err != nil {
+		return 0, err
+	}
+	if p.cur.kind != tokEOF {
+		return 0, errAt(p.cur.col, "unexpected token %q", p.cur.text)
+	}
+	val, err := evalExpr(ast, opts)
+	if err != nil {
+		return 0, err
+	}
+	if !isFinite(val) {
+		return 0, errRuntime("result is not finite")
+	}
+	return val, nil
+}
```

</details>

<details open>
<summary><b>go/internal/calc/eval.go</b> <code>(added, +6kB: -0 +221)</code></summary>

```diff
@@ -1,0 +1,221 @@
+package calc
+
+import (
+	"math"
+	"math/cmplx"
+)
+
+type builtinFunc struct {
+	arity int
+	call  func(args []complex128, opts Options, col int) (complex128, error)
+}
+
+var constants = map[string]complex128{
+	"pi":  complex(math.Pi, 0),
+	"e":   complex(math.E, 0),
+	"tau": complex(2*math.Pi, 0),
+	"i":   complex(0, 1),
+}
+
+var builtins = map[string]builtinFunc{
+	"sqrt": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
+		return cmplx.Sqrt(clearNegZero(a[0])), nil
+	}},
+	"abs": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
+		return complex(cmplx.Abs(a[0]), 0), nil
+	}},
+	"conj": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
+		return cmplx.Conj(a[0]), nil
+	}},
+	"re": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
+		return complex(real(a[0]), 0), nil
+	}},
+	"im": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
+		return complex(imag(a[0]), 0), nil
+	}},
+	"arg": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
+		return trigOutput(complex(cmplx.Phase(clearNegZero(a[0])), 0), opts), nil
+	}},
+	"floor": {1, func(a []complex128, _ Options, col int) (complex128, error) {
+		x, err := requireReal(a[0], "floor", col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Floor(x), 0), nil
+	}},
+	"ceil": {1, func(a []complex128, _ Options, col int) (complex128, error) {
+		x, err := requireReal(a[0], "ceil", col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Ceil(x), 0), nil
+	}},
+	"round": {1, func(a []complex128, _ Options, col int) (complex128, error) {
+		x, err := requireReal(a[0], "round", col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Round(x), 0), nil
+	}},
+	"ln": {1, func(a []complex128, _ Options, col int) (complex128, error) {
+		if isZero(a[0]) {
+			return 0, errAt(col, "ln(0) is undefined")
+		}
+		return cmplx.Log(clearNegZero(a[0])), nil
+	}},
+	"log10": {1, func(a []complex128, _ Options, col int) (complex128, error) {
+		if isZero(a[0]) {
+			return 0, errAt(col, "log10(0) is undefined")
+		}
+		return cmplx.Log(clearNegZero(a[0])) / complex(math.Ln10, 0), nil
+	}},
+	"exp": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
+		return cmplx.Exp(a[0]), nil
+	}},
+	"sin": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
+		return cmplx.Sin(trigInput(a[0], opts)), nil
+	}},
+	"cos": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
+		return cmplx.Cos(trigInput(a[0], opts)), nil
+	}},
+	"tan": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
+		return cmplx.Tan(trigInput(a[0], opts)), nil
+	}},
+	"asin": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
+		return trigOutput(cmplx.Asin(clearNegZero(a[0])), opts), nil
+	}},
+	"acos": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
+		return trigOutput(cmplx.Acos(clearNegZero(a[0])), opts), nil
+	}},
+	"atan": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
+		return trigOutput(cmplx.Atan(clearNegZero(a[0])), opts), nil
+	}},
+	"sinh": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
+		return cmplx.Sinh(a[0]), nil
+	}},
+	"cosh": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
+		return cmplx.Cosh(a[0]), nil
+	}},
+	"tanh": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
+		return cmplx.Tanh(a[0]), nil
+	}},
+	"min": {2, func(a []complex128, _ Options, col int) (complex128, error) {
+		x, err := requireReal(a[0], "min", col)
+		if err != nil {
+			return 0, err
+		}
+		y, err := requireReal(a[1], "min", col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Min(x, y), 0), nil
+	}},
+	"max": {2, func(a []complex128, _ Options, col int) (complex128, error) {
+		x, err := requireReal(a[0], "max", col)
+		if err != nil {
+			return 0, err
+		}
+		y, err := requireReal(a[1], "max", col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Max(x, y), 0), nil
+	}},
+	"pow": {2, func(a []complex128, _ Options, col int) (complex128, error) {
+		return complexPow(a[0], a[1], col)
+	}},
+	"atan2": {2, func(a []complex128, opts Options, col int) (complex128, error) {
+		y, err := requireReal(a[0], "atan2", col)
+		if err != nil {
+			return 0, err
+		}
+		x, err := requireReal(a[1], "atan2", col)
+		if err != nil {
+			return 0, err
+		}
+		return trigOutput(complex(math.Atan2(y, x), 0), opts), nil
+	}},
+}
+
+func evalExpr(node Expr, opts Options) (complex128, error) {
+	switch e := node.(type) {
+	case *numberExpr:
+		return e.value, nil
+	case *identExpr:
+		if v, ok := constants[e.name]; ok {
+			return v, nil
+		}
+		return 0, errAt(e.col, "unknown identifier %q", e.name)
+	case *unaryExpr:
+		v, err := evalExpr(e.operand, opts)
+		if err != nil {
+			return 0, err
+		}
+		if e.op == tokMinus {
+			return clearNegZero(-v), nil
+		}
+		return v, nil
+	case *binaryExpr:
+		left, err := evalExpr(e.left, opts)
+		if err != nil {
+			return 0, err
+		}
+		right, err := evalExpr(e.right, opts)
+		if err != nil {
+			return 0, err
+		}
+		return evalBinary(e.op, left, right, e.col)
+	case *callExpr:
+		fn, ok := builtins[e.name]
+		if !ok {
+			return 0, errAt(e.col, "unknown function %q", e.name)
+		}
+		if len(e.args) != fn.arity {
+			return 0, errAt(e.col, "function %q expects %d argument(s), got %d", e.name, fn.arity, len(e.args))
+		}
+		args := make([]complex128, len(e.args))
+		for i, a := range e.args {
+			v, err := evalExpr(a, opts)
+			if err != nil {
+				return 0, err
+			}
+			args[i] = v
+		}
+		return fn.call(args, opts, e.col)
+	default:
+		return 0, errRuntime("invalid AST node")
+	}
+}
+
+func evalBinary(op tokenKind, left, right complex128, col int) (complex128, error) {
+	switch op {
+	case tokPlus:
+		return left + right, nil
+	case tokMinus:
+		return left - right, nil
+	case tokStar:
+		return left * right, nil
+	case tokSlash:
+		if isZero(right) {
+			return 0, errAt(col, "division by zero")
+		}
+		return left / right, nil
+	case tokPercent:
+		a, err := requireReal(left, "%", col)
+		if err != nil {
+			return 0, err
+		}
+		b, err := requireReal(right, "%", col)
+		if err != nil {
+			return 0, err
+		}
+		if b == 0 {
+			return 0, errAt(col, "modulo by zero")
+		}
+		return complex(math.Mod(a, b), 0), nil
+	case tokCaret:
+		return complexPow(left, right, col)
+	default:
+		return 0, errAt(col, "unexpected operator")
+	}
+}
```

</details>

<details open>
<summary><b>go/internal/calc/format.go</b> <code>(added, +2.6kB: -0 +134)</code></summary>

```diff
@@ -1,0 +1,134 @@
+package calc
+
+import (
+	"fmt"
+	"math"
+	"strconv"
+	"strings"
+)
+
+func snapZero(x float64) float64 {
+	if math.Abs(x) < zeroSnap {
+		return 0
+	}
+	return x
+}
+
+func trimFraction(s string) string {
+	if !strings.ContainsRune(s, '.') {
+		return s
+	}
+	s = strings.TrimRight(s, "0")
+	return strings.TrimRight(s, ".")
+}
+
+// FormatReal renders x using canonical fixed-point or scientific notation.
+func FormatReal(x float64, precision int) string {
+	x = snapZero(x)
+	if x == 0 {
+		return "0"
+	}
+	absX := math.Abs(x)
+	if absX >= fixedMin && absX < fixedMax {
+		s := trimFraction(strconv.FormatFloat(x, 'f', precision, 64))
+		if s == "-0" {
+			return "0"
+		}
+		return s
+	}
+	s := strconv.FormatFloat(x, 'e', precision, 64)
+	eIdx := strings.IndexByte(s, 'e')
+	mant := trimFraction(s[:eIdx])
+	exp := s[eIdx+1:]
+	sign := ""
+	if strings.HasPrefix(exp, "-") {
+		sign = "-"
+		exp = exp[1:]
+	} else {
+		exp = strings.TrimPrefix(exp, "+")
+	}
+	exp = strings.TrimLeft(exp, "0")
+	if exp == "" {
+		exp = "0"
+	}
+	return mant + "e" + sign + exp
+}
+
+// FormatComplex renders z in canonical algebraic form.
+func FormatComplex(z complex128, precision int) string {
+	re := snapZero(real(z))
+	im := snapZero(imag(z))
+	if im == 0 {
+		return FormatReal(re, precision)
+	}
+	if re == 0 {
+		if math.Abs(im-1) < zeroSnap {
+			return "i"
+		}
+		if math.Abs(im+1) < zeroSnap {
+			return "-i"
+		}
+		return FormatReal(im, precision) + "i"
+	}
+	sign := "+"
+	absIm := im
+	if im < 0 {
+		sign = "-"
+		absIm = -im
+	}
+	mag := "i"
+	if math.Abs(absIm-1) >= zeroSnap {
+		mag = FormatReal(absIm, precision) + "i"
+	}
+	return fmt.Sprintf("%s %s %s", FormatReal(re, precision), sign, mag)
+}
+
+func escapeJSONString(s string) string {
+	var b strings.Builder
+	b.Grow(len(s) + 2)
+	b.WriteByte('"')
+	for i := 0; i < len(s); i++ {
+		c := s[i]
+		switch c {
+		case '"':
+			b.WriteString(`\"`)
+		case '\\':
+			b.WriteString(`\\`)
+		case '\b':
+			b.WriteString(`\b`)
+		case '\f':
+			b.WriteString(`\f`)
+		case '\n':
+			b.WriteString(`\n`)
+		case '\r':
+			b.WriteString(`\r`)
+		case '\t':
+			b.WriteString(`\t`)
+		default:
+			if c < 0x20 {
+				fmt.Fprintf(&b, `\u%04x`, c)
+			} else {
+				b.WriteByte(c)
+			}
+		}
+	}
+	b.WriteByte('"')
+	return b.String()
+}
+
+// FormatResult formats an evaluation result as plain text or single-line JSON.
+func FormatResult(expr string, z complex128, opts Options) string {
+	formatted := FormatComplex(z, opts.Precision)
+	if !opts.JSON {
+		return formatted
+	}
+	reStr := FormatReal(real(z), opts.Precision)
+	imStr := FormatReal(imag(z), opts.Precision)
+	return fmt.Sprintf(
+		`{"expr":%s,"real":%s,"imag":%s,"formatted":%s}`,
+		escapeJSONString(expr),
+		reStr,
+		imStr,
+		escapeJSONString(formatted),
+	)
+}
```

</details>

<details open>
<summary><b>go/internal/calc/lexer.go</b> <code>(added, +3.3kB: -0 +170)</code></summary>

```diff
@@ -1,0 +1,170 @@
+package calc
+
+import (
+	"errors"
+	"strconv"
+)
+
+type tokenKind int
+
+const (
+	tokEOF tokenKind = iota
+	tokNumber
+	tokIdent
+	tokPlus
+	tokMinus
+	tokStar
+	tokSlash
+	tokPercent
+	tokCaret
+	tokLParen
+	tokRParen
+	tokComma
+)
+
+type token struct {
+	kind   tokenKind
+	col    int
+	number complex128
+	text   string
+}
+
+type lexer struct {
+	src string
+	pos int
+}
+
+func (l *lexer) skipWS() {
+	for l.pos < len(l.src) {
+		switch l.src[l.pos] {
+		case ' ', '\t', '\n', '\r':
+			l.pos++
+		default:
+			return
+		}
+	}
+}
+
+func (l *lexer) next() (token, error) {
+	l.skipWS()
+	col := l.pos + 1
+	if l.pos >= len(l.src) {
+		return token{kind: tokEOF, col: col}, nil
+	}
+
+	b := l.src[l.pos]
+	switch b {
+	case '+':
+		l.pos++
+		return token{kind: tokPlus, col: col, text: "+"}, nil
+	case '-':
+		l.pos++
+		return token{kind: tokMinus, col: col, text: "-"}, nil
+	case '*':
+		l.pos++
+		return token{kind: tokStar, col: col, text: "*"}, nil
+	case '/':
+		l.pos++
+		return token{kind: tokSlash, col: col, text: "/"}, nil
+	case '%':
+		l.pos++
+		return token{kind: tokPercent, col: col, text: "%"}, nil
+	case '^':
+		l.pos++
+		return token{kind: tokCaret, col: col, text: "^"}, nil
+	case '(':
+		l.pos++
+		return token{kind: tokLParen, col: col, text: "("}, nil
+	case ')':
+		l.pos++
+		return token{kind: tokRParen, col: col, text: ")"}, nil
+	case ',':
+		l.pos++
+		return token{kind: tokComma, col: col, text: ","}, nil
+	}
+
+	if isDigit(b) || b == '.' {
+		return l.scanNumber(col)
+	}
+	if isIdentStart(b) {
+		return l.scanIdent(col), nil
+	}
+	return token{}, errAt(col, "unexpected character %q", b)
+}
+
+func (l *lexer) scanNumber(col int) (token, error) {
+	start := l.pos
+	hasDigits := false
+
+	for l.pos < len(l.src) && isDigit(l.src[l.pos]) {
+		l.pos++
+		hasDigits = true
+	}
+	if l.pos < len(l.src) && l.src[l.pos] == '.' {
+		l.pos++
+		for l.pos < len(l.src) && isDigit(l.src[l.pos]) {
+			l.pos++
+			hasDigits = true
+		}
+	}
+	if !hasDigits {
+		return token{}, errAt(col, "expected digits in number literal")
+	}
+	if l.pos < len(l.src) && (l.src[l.pos] == 'e' || l.src[l.pos] == 'E') {
+		l.pos++
+		if l.pos < len(l.src) && (l.src[l.pos] == '+' || l.src[l.pos] == '-') {
+			l.pos++
+		}
+		expStart := l.pos
+		for l.pos < len(l.src) && isDigit(l.src[l.pos]) {
+			l.pos++
+		}
+		if l.pos == expStart {
+			return token{}, errAt(expStart+1, "invalid exponent in number literal")
+		}
+	}
+
+	numEnd := l.pos
+	isImag := false
+	if l.pos < len(l.src) && l.src[l.pos] == 'i' {
+		if l.pos+1 < len(l.src) && isIdentPart(l.src[l.pos+1]) {
+			return token{}, errAt(l.pos+1, "invalid suffix after numeric literal")
+		}
+		isImag = true
+		l.pos++
+	}
+
+	raw := l.src[start:numEnd]
+	val, err := strconv.ParseFloat(raw, 64)
+	if err != nil {
+		if errors.Is(err, strconv.ErrRange) {
+			return token{}, errAt(col, "number literal out of range")
+		}
+		return token{}, errAt(col, "invalid number literal %q", raw)
+	}
+	num := complex(val, 0)
+	if isImag {
+		num = complex(0, val)
+	}
+	return token{kind: tokNumber, col: col, number: num, text: l.src[start:l.pos]}, nil
+}
+
+func (l *lexer) scanIdent(col int) token {
+	start := l.pos
+	for l.pos < len(l.src) && isIdentPart(l.src[l.pos]) {
+		l.pos++
+	}
+	return token{kind: tokIdent, col: col, text: l.src[start:l.pos]}
+}
+
+func isDigit(b byte) bool {
+	return b >= '0' && b <= '9'
+}
+
+func isIdentStart(b byte) bool {
+	return (b >= 'A' && b <= 'Z') || (b >= 'a' && b <= 'z') || b == '_'
+}
+
+func isIdentPart(b byte) bool {
+	return isIdentStart(b) || isDigit(b)
+}
```

</details>

<details open>
<summary><b>go/internal/calc/math.go</b> <code>(added, +1.5kB: -0 +71)</code></summary>

```diff
@@ -1,0 +1,71 @@
+package calc
+
+import (
+	"math"
+	"math/cmplx"
+)
+
+const (
+	degToRad = math.Pi / 180
+	radToDeg = 180 / math.Pi
+)
+
+// clearNegZero normalizes signed -0.0 components to +0.0 so IEEE-754 branch
+// cuts (e.g. sqrt(-1), arg(-1), ln(-1)) consistently take the upper plane.
+func clearNegZero(z complex128) complex128 {
+	re, im := real(z), imag(z)
+	if re == 0 {
+		re = 0
+	}
+	if im == 0 {
+		im = 0
+	}
+	return complex(re, im)
+}
+
+func isZero(z complex128) bool {
+	return real(z) == 0 && imag(z) == 0
+}
+
+func isPurelyReal(z complex128) bool {
+	return math.Abs(imag(z)) < zeroSnap
+}
+
+func isFinite(z complex128) bool {
+	return !math.IsNaN(real(z)) && !math.IsInf(real(z), 0) &&
+		!math.IsNaN(imag(z)) && !math.IsInf(imag(z), 0)
+}
+
+func requireReal(z complex128, op string, col int) (float64, error) {
+	if !isPurelyReal(z) {
+		return 0, errAt(col, "%s requires real arguments", op)
+	}
+	return real(z), nil
+}
+
+func complexPow(base, exp complex128, col int) (complex128, error) {
+	if isZero(base) {
+		if isZero(exp) {
+			return 1, nil
+		}
+		if real(exp) < 0 || (real(exp) == 0 && imag(exp) != 0) {
+			return 0, errAt(col, "0 raised to negative or purely imaginary power is undefined")
+		}
+		return 0, nil
+	}
+	return cmplx.Pow(base, exp), nil
+}
+
+func trigInput(z complex128, opts Options) complex128 {
+	if opts.Degrees && isPurelyReal(z) {
+		return complex(real(z)*degToRad, 0)
+	}
+	return z
+}
+
+func trigOutput(z complex128, opts Options) complex128 {
+	if opts.Degrees && isPurelyReal(z) {
+		return complex(real(z)*radToDeg, 0)
+	}
+	return z
+}
```

</details>

<details open>
<summary><b>go/internal/calc/parser.go</b> <code>(added, +4.1kB: -0 +205)</code></summary>

```diff
@@ -1,0 +1,205 @@
+package calc
+
+// Expr is a parsed AST expression node.
+type Expr interface {
+	exprNode()
+}
+
+type numberExpr struct {
+	value complex128
+}
+
+type identExpr struct {
+	name string
+	col  int
+}
+
+type unaryExpr struct {
+	op      tokenKind
+	operand Expr
+}
+
+type binaryExpr struct {
+	op    tokenKind
+	col   int
+	left  Expr
+	right Expr
+}
+
+type callExpr struct {
+	name string
+	col  int
+	args []Expr
+}
+
+func (*numberExpr) exprNode() {}
+func (*identExpr) exprNode()  {}
+func (*unaryExpr) exprNode()  {}
+func (*binaryExpr) exprNode() {}
+func (*callExpr) exprNode()   {}
+
+type parser struct {
+	lex lexer
+	cur token
+}
+
+func newParser(src string) (*parser, error) {
+	p := &parser{lex: lexer{src: src}}
+	if err := p.advance(); err != nil {
+		return nil, err
+	}
+	return p, nil
+}
+
+func (p *parser) advance() error {
+	tok, err := p.lex.next()
+	if err != nil {
+		return err
+	}
+	p.cur = tok
+	return nil
+}
+
+func (p *parser) parseExpr() (Expr, error) {
+	left, err := p.parseTerm()
+	if err != nil {
+		return nil, err
+	}
+	for p.cur.kind == tokPlus || p.cur.kind == tokMinus {
+		opTok := p.cur
+		if err := p.advance(); err != nil {
+			return nil, err
+		}
+		right, err := p.parseTerm()
+		if err != nil {
+			return nil, err
+		}
+		left = &binaryExpr{op: opTok.kind, col: opTok.col, left: left, right: right}
+	}
+	return left, nil
+}
+
+func (p *parser) parseTerm() (Expr, error) {
+	left, err := p.parseUnary()
+	if err != nil {
+		return nil, err
+	}
+	for p.cur.kind == tokStar || p.cur.kind == tokSlash || p.cur.kind == tokPercent {
+		opTok := p.cur
+		if err := p.advance(); err != nil {
+			return nil, err
+		}
+		right, err := p.parseUnary()
+		if err != nil {
+			return nil, err
+		}
+		left = &binaryExpr{op: opTok.kind, col: opTok.col, left: left, right: right}
+	}
+	return left, nil
+}
+
+// Unary operators have lower precedence than exponentiation so `-2^2 == -4`.
+func (p *parser) parseUnary() (Expr, error) {
+	switch p.cur.kind {
+	case tokPlus, tokMinus:
+		op := p.cur.kind
+		if err := p.advance(); err != nil {
+			return nil, err
+		}
+		operand, err := p.parseUnary()
+		if err != nil {
+			return nil, err
+		}
+		return &unaryExpr{op: op, operand: operand}, nil
+	default:
+		return p.parsePower()
+	}
+}
+
+func (p *parser) parsePower() (Expr, error) {
+	base, err := p.parsePrimary()
+	if err != nil {
+		return nil, err
+	}
+	if p.cur.kind == tokCaret {
+		opTok := p.cur
+		if err := p.advance(); err != nil {
+			return nil, err
+		}
+		// Right-associative: `2^3^2 == 2^(3^2)`. Allow unary sign in exponent (`10^-7`).
+		exp, err := p.parseUnary()
+		if err != nil {
+			return nil, err
+		}
+		return &binaryExpr{op: tokCaret, col: opTok.col, left: base, right: exp}, nil
+	}
+	return base, nil
+}
+
+func (p *parser) parsePrimary() (Expr, error) {
+	tok := p.cur
+	switch tok.kind {
+	case tokNumber:
+		if err := p.advance(); err != nil {
+			return nil, err
+		}
+		return &numberExpr{value: tok.number}, nil
+	case tokIdent:
+		if err := p.advance(); err != nil {
+			return nil, err
+		}
+		if p.cur.kind != tokLParen {
+			return &identExpr{name: tok.text, col: tok.col}, nil
+		}
+		return p.parseCall(tok)
+	case tokLParen:
+		if err := p.advance(); err != nil {
+			return nil, err
+		}
+		expr, err := p.parseExpr()
+		if err != nil {
+			return nil, err
+		}
+		if p.cur.kind != tokRParen {
+			return nil, errAt(p.cur.col, "expected ')' to match '(' at column %d", tok.col)
+		}
+		if err := p.advance(); err != nil {
+			return nil, err
+		}
+		return expr, nil
+	case tokEOF:
+		return nil, errAt(tok.col, "unexpected end of expression")
+	default:
+		return nil, errAt(tok.col, "unexpected token %q", tok.text)
+	}
+}
+
+func (p *parser) parseCall(nameTok token) (Expr, error) {
+	openCol := p.cur.col
+	if err := p.advance(); err != nil {
+		return nil, err
+	}
+	var args []Expr
+	if p.cur.kind != tokRParen {
+		for {
+			arg, err := p.parseExpr()
+			if err != nil {
+				return nil, err
+			}
+			args = append(args, arg)
+			if p.cur.kind != tokComma {
+				break
+			}
+			if err := p.advance(); err != nil {
+				return nil, err
+			}
+		}
+	}
+	if p.cur.kind != tokRParen {
+		return nil, errAt(p.cur.col, "expected ')' to match '(' at column %d", openCol)
+	}
+	if err := p.advance(); err != nil {
+		return nil, err
+	}
+	return &callExpr{name: nameTok.text, col: nameTok.col, args: args}, nil
+}
```

</details>

<details open>
<summary><b>go/main.go</b> <code>(deleted, −17kB: -801 +0)</code></summary>

```diff
@@ -1,801 +1,0 @@
-// calcus is a command-line arithmetic expression calculator (Stage 4).
-package main
-
-import (
-	"errors"
-	"fmt"
-	"math"
-	"math/cmplx"
-	"os"
-	"strconv"
-	"strings"
-)
-
-const (
-	zeroSnap         = 1e-12
-	defaultPrecision = 9
-	fixedMin         = 1e-6
-	fixedMax         = 1e12
-)
-
-// CalcError represents a lexical, syntax, or runtime error with an optional
-// 1-based byte column span.
-type CalcError struct {
-	Col int
-	Msg string
-}
-
-func (e *CalcError) Error() string {
-	if e.Col > 0 {
-		return fmt.Sprintf("error[col %d]: %s", e.Col, e.Msg)
-	}
-	return fmt.Sprintf("error: %s", e.Msg)
-}
-
-func errAt(col int, format string, args ...any) error {
-	return &CalcError{Col: col, Msg: fmt.Sprintf(format, args...)}
-}
-
-func errRuntime(format string, args ...any) error {
-	return &CalcError{Msg: fmt.Sprintf(format, args...)}
-}
-
-type tokenKind int
-
-const (
-	tokEOF tokenKind = iota
-	tokNumber
-	tokIdent
-	tokPlus
-	tokMinus
-	tokStar
-	tokSlash
-	tokPercent
-	tokCaret
-	tokLParen
-	tokRParen
-	tokComma
-)
-
-type token struct {
-	kind   tokenKind
-	col    int
-	number complex128
-	text   string
-}
-
-type lexer struct {
-	src string
-	pos int
-}
-
-func (l *lexer) skipWS() {
-	for l.pos < len(l.src) {
-		switch l.src[l.pos] {
-		case ' ', '\t', '\n', '\r':
-			l.pos++
-		default:
-			return
-		}
-	}
-}
-
-func (l *lexer) next() (token, error) {
-	l.skipWS()
-	col := l.pos + 1
-	if l.pos >= len(l.src) {
-		return token{kind: tokEOF, col: col}, nil
-	}
-
-	b := l.src[l.pos]
-	switch b {
-	case '+':
-		l.pos++
-		return token{kind: tokPlus, col: col, text: "+"}, nil
-	case '-':
-		l.pos++
-		return token{kind: tokMinus, col: col, text: "-"}, nil
-	case '*':
-		l.pos++
-		return token{kind: tokStar, col: col, text: "*"}, nil
-	case '/':
-		l.pos++
-		return token{kind: tokSlash, col: col, text: "/"}, nil
-	case '%':
-		l.pos++
-		return token{kind: tokPercent, col: col, text: "%"}, nil
-	case '^':
-		l.pos++
-		return token{kind: tokCaret, col: col, text: "^"}, nil
-	case '(':
-		l.pos++
-		return token{kind: tokLParen, col: col, text: "("}, nil
-	case ')':
-		l.pos++
-		return token{kind: tokRParen, col: col, text: ")"}, nil
-	case ',':
-		l.pos++
-		return token{kind: tokComma, col: col, text: ","}, nil
-	}
-
-	if isDigit(b) || b == '.' {
-		return l.scanNumber(col)
-	}
-	if isIdentStart(b) {
-		return l.scanIdent(col), nil
-	}
-	return token{}, errAt(col, "unexpected character %q", b)
-}
-
-func (l *lexer) scanNumber(col int) (token, error) {
-	start := l.pos
-	hasDigits := false
-
-	for l.pos < len(l.src) && isDigit(l.src[l.pos]) {
-		l.pos++
-		hasDigits = true
-	}
-	if l.pos < len(l.src) && l.src[l.pos] == '.' {
-		l.pos++
-		for l.pos < len(l.src) && isDigit(l.src[l.pos]) {
-			l.pos++
-			hasDigits = true
-		}
-	}
-	if !hasDigits {
-		return token{}, errAt(col, "expected digits in number literal")
-	}
-	if l.pos < len(l.src) && (l.src[l.pos] == 'e' || l.src[l.pos] == 'E') {
-		l.pos++
-		if l.pos < len(l.src) && (l.src[l.pos] == '+' || l.src[l.pos] == '-') {
-			l.pos++
-		}
-		expStart := l.pos
-		for l.pos < len(l.src) && isDigit(l.src[l.pos]) {
-			l.pos++
-		}
-		if l.pos == expStart {
-			return token{}, errAt(expStart+1, "invalid exponent in number literal")
-		}
-	}
-
-	numEnd := l.pos
-	isImag := false
-	if l.pos < len(l.src) && l.src[l.pos] == 'i' {
-		if l.pos+1 < len(l.src) && isIdentPart(l.src[l.pos+1]) {
-			return token{}, errAt(l.pos+1, "invalid suffix after numeric literal")
-		}
-		isImag = true
-		l.pos++
-	}
-
-	raw := l.src[start:numEnd]
-	val, err := strconv.ParseFloat(raw, 64)
-	if err != nil {
-		if errors.Is(err, strconv.ErrRange) {
-			return token{}, errAt(col, "number literal out of range")
-		}
-		return token{}, errAt(col, "invalid number literal %q", raw)
-	}
-	num := complex(val, 0)
-	if isImag {
-		num = complex(0, val)
-	}
-	return token{kind: tokNumber, col: col, number: num, text: l.src[start:l.pos]}, nil
-}
-
-func (l *lexer) scanIdent(col int) token {
-	start := l.pos
-	for l.pos < len(l.src) && isIdentPart(l.src[l.pos]) {
-		l.pos++
-	}
-	return token{kind: tokIdent, col: col, text: l.src[start:l.pos]}
-}
-
-// Expr is a parsed AST expression node.
-type Expr interface {
-	exprNode()
-}
-
-type NumberExpr struct {
-	Value complex128
-}
-
-type IdentExpr struct {
-	Name string
-	Col  int
-}
-
-type UnaryExpr struct {
-	Op      tokenKind
-	Operand Expr
-}
-
-type BinaryExpr struct {
-	Op    tokenKind
-	Col   int
-	Left  Expr
-	Right Expr
-}
-
-type CallExpr struct {
-	Name string
-	Col  int
-	Args []Expr
-}
-
-func (*NumberExpr) exprNode() {}
-func (*IdentExpr) exprNode()  {}
-func (*UnaryExpr) exprNode()  {}
-func (*BinaryExpr) exprNode() {}
-func (*CallExpr) exprNode()   {}
-
-type parser struct {
-	lex lexer
-	cur token
-}
-
-func newParser(src string) (*parser, error) {
-	p := &parser{lex: lexer{src: src}}
-	if err := p.advance(); err != nil {
-		return nil, err
-	}
-	return p, nil
-}
-
-func (p *parser) advance() error {
-	tok, err := p.lex.next()
-	if err != nil {
-		return err
-	}
-	p.cur = tok
-	return nil
-}
-
-func (p *parser) parseExpr() (Expr, error) {
-	left, err := p.parseTerm()
-	if err != nil {
-		return nil, err
-	}
-	for p.cur.kind == tokPlus || p.cur.kind == tokMinus {
-		opTok := p.cur
-		if err := p.advance(); err != nil {
-			return nil, err
-		}
-		right, err := p.parseTerm()
-		if err != nil {
-			return nil, err
-		}
-		left = &BinaryExpr{Op: opTok.kind, Col: opTok.col, Left: left, Right: right}
-	}
-	return left, nil
-}
-
-func (p *parser) parseTerm() (Expr, error) {
-	left, err := p.parseUnary()
-	if err != nil {
-		return nil, err
-	}
-	for p.cur.kind == tokStar || p.cur.kind == tokSlash || p.cur.kind == tokPercent {
-		opTok := p.cur
-		if err := p.advance(); err != nil {
-			return nil, err
-		}
-		right, err := p.parseUnary()
-		if err != nil {
-			return nil, err
-		}
-		left = &BinaryExpr{Op: opTok.kind, Col: opTok.col, Left: left, Right: right}
-	}
-	return left, nil
-}
-
-// Unary operators have lower precedence than exponentiation so `-2^2 == -4`.
-func (p *parser) parseUnary() (Expr, error) {
-	switch p.cur.kind {
-	case tokPlus, tokMinus:
-		op := p.cur.kind
-		if err := p.advance(); err != nil {
-			return nil, err
-		}
-		operand, err := p.parseUnary()
-		if err != nil {
-			return nil, err
-		}
-		return &UnaryExpr{Op: op, Operand: operand}, nil
-	default:
-		return p.parsePower()
-	}
-}
-
-func (p *parser) parsePower() (Expr, error) {
-	base, err := p.parsePrimary()
-	if err != nil {
-		return nil, err
-	}
-	if p.cur.kind == tokCaret {
-		opTok := p.cur
-		if err := p.advance(); err != nil {
-			return nil, err
-		}
-		// Right-associative: `2^3^2 == 2^(3^2)`. Allow unary sign in exponent (`10^-7`).
-		exp, err := p.parseUnary()
-		if err != nil {
-			return nil, err
-		}
-		return &BinaryExpr{Op: tokCaret, Col: opTok.col, Left: base, Right: exp}, nil
-	}
-	return base, nil
-}
-
-func (p *parser) parsePrimary() (Expr, error) {
-	tok := p.cur
-	switch tok.kind {
-	case tokNumber:
-		if err := p.advance(); err != nil {
-			return nil, err
-		}
-		return &NumberExpr{Value: tok.number}, nil
-	case tokIdent:
-		if err := p.advance(); err != nil {
-			return nil, err
-		}
-		if p.cur.kind != tokLParen {
-			return &IdentExpr{Name: tok.text, Col: tok.col}, nil
-		}
-		return p.parseCall(tok)
-	case tokLParen:
-		if err := p.advance(); err != nil {
-			return nil, err
-		}
-		expr, err := p.parseExpr()
-		if err != nil {
-			return nil, err
-		}
-		if p.cur.kind != tokRParen {
-			return nil, errAt(p.cur.col, "expected ')' to match '(' at column %d", tok.col)
-		}
-		if err := p.advance(); err != nil {
-			return nil, err
-		}
-		return expr, nil
-	case tokEOF:
-		return nil, errAt(tok.col, "unexpected end of expression")
-	default:
-		return nil, errAt(tok.col, "unexpected token %q", tok.text)
-	}
-}
-
-func (p *parser) parseCall(nameTok token) (Expr, error) {
-	openCol := p.cur.col
-	if err := p.advance(); err != nil {
-		return nil, err
-	}
-	var args []Expr
-	if p.cur.kind != tokRParen {
-		for {
-			arg, err := p.parseExpr()
-			if err != nil {
-				return nil, err
-			}
-			args = append(args, arg)
-			if p.cur.kind != tokComma {
-				break
-			}
-			if err := p.advance(); err != nil {
-				return nil, err
-			}
-		}
-	}
-	if p.cur.kind != tokRParen {
-		return nil, errAt(p.cur.col, "expected ')' to match '(' at column %d", openCol)
-	}
-	if err := p.advance(); err != nil {
-		return nil, err
-	}
-	return &CallExpr{Name: nameTok.text, Col: nameTok.col, Args: args}, nil
-}
-
-func clearNegZero(z complex128) complex128 {
-	re, im := real(z), imag(z)
-	if re == 0 {
-		re = 0
-	}
-	if im == 0 {
-		im = 0
-	}
-	return complex(re, im)
-}
-
-func isZero(z complex128) bool {
-	return real(z) == 0 && imag(z) == 0
-}
-
-func isFinite(z complex128) bool {
-	return !math.IsNaN(real(z)) && !math.IsInf(real(z), 0) &&
-		!math.IsNaN(imag(z)) && !math.IsInf(imag(z), 0)
-}
-
-func requireReal(z complex128, op string, col int) (float64, error) {
-	if math.Abs(imag(z)) >= zeroSnap {
-		return 0, errAt(col, "%s requires real arguments", op)
-	}
-	return real(z), nil
-}
-
-func complexPow(base, exp complex128, col int) (complex128, error) {
-	if isZero(base) {
-		if isZero(exp) {
-			return 1, nil
-		}
-		if real(exp) < 0 || (real(exp) == 0 && imag(exp) != 0) {
-			return 0, errAt(col, "0 raised to negative or purely imaginary power is undefined")
-		}
-		return 0, nil
-	}
-	return cmplx.Pow(base, exp), nil
-}
-
-func lookupConstant(name string) (complex128, bool) {
-	switch name {
-	case "pi":
-		return complex(math.Pi, 0), true
-	case "e":
-		return complex(math.E, 0), true
-	case "tau":
-		return complex(2*math.Pi, 0), true
-	case "i":
-		return complex(0, 1), true
-	default:
-		return 0, false
-	}
-}
-
-func requireArity(name string, col int, args []complex128, want int) error {
-	if len(args) != want {
-		return errAt(col, "function %q expects %d argument(s), got %d", name, want, len(args))
-	}
-	return nil
-}
-
-func evalCall(name string, col int, args []complex128) (complex128, error) {
-	switch name {
-	case "sqrt":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		return cmplx.Sqrt(clearNegZero(args[0])), nil
-	case "abs":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		return complex(cmplx.Abs(args[0]), 0), nil
-	case "conj":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		return cmplx.Conj(args[0]), nil
-	case "re":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		return complex(real(args[0]), 0), nil
-	case "im":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		return complex(imag(args[0]), 0), nil
-	case "arg":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		return complex(cmplx.Phase(clearNegZero(args[0])), 0), nil
-	case "floor":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		x, err := requireReal(args[0], name, col)
-		if err != nil {
-			return 0, err
-		}
-		return complex(math.Floor(x), 0), nil
-	case "ceil":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		x, err := requireReal(args[0], name, col)
-		if err != nil {
-			return 0, err
-		}
-		return complex(math.Ceil(x), 0), nil
-	case "round":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		x, err := requireReal(args[0], name, col)
-		if err != nil {
-			return 0, err
-		}
-		return complex(math.Round(x), 0), nil
-	case "ln":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		if isZero(args[0]) {
-			return 0, errAt(col, "ln(0) is undefined")
-		}
-		return cmplx.Log(clearNegZero(args[0])), nil
-	case "log10":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		if isZero(args[0]) {
-			return 0, errAt(col, "log10(0) is undefined")
-		}
-		return cmplx.Log(clearNegZero(args[0])) / complex(math.Ln10, 0), nil
-	case "exp":
-		if err := requireArity(name, col, args, 1); err != nil {
-			return 0, err
-		}
-		return cmplx.Exp(args[0]), nil
-	case "min":
-		if err := requireArity(name, col, args, 2); err != nil {
-			return 0, err
-		}
-		a, err := requireReal(args[0], name, col)
-		if err != nil {
-			return 0, err
-		}
-		b, err := requireReal(args[1], name, col)
-		if err != nil {
-			return 0, err
-		}
-		return complex(math.Min(a, b), 0), nil
-	case "max":
-		if err := requireArity(name, col, args, 2); err != nil {
-			return 0, err
-		}
-		a, err := requireReal(args[0], name, col)
-		if err != nil {
-			return 0, err
-		}
-		b, err := requireReal(args[1], name, col)
-		if err != nil {
-			return 0, err
-		}
-		return complex(math.Max(a, b), 0), nil
-	case "pow":
-		if err := requireArity(name, col, args, 2); err != nil {
-			return 0, err
-		}
-		return complexPow(args[0], args[1], col)
-	default:
-		return 0, errAt(col, "unknown function %q", name)
-	}
-}
-
-func evalExpr(node Expr) (complex128, error) {
-	switch e := node.(type) {
-	case *NumberExpr:
-		return e.Value, nil
-	case *IdentExpr:
-		if v, ok := lookupConstant(e.Name); ok {
-			return v, nil
-		}
-		return 0, errAt(e.Col, "unknown identifier %q", e.Name)
-	case *UnaryExpr:
-		v, err := evalExpr(e.Operand)
-		if err != nil {
-			return 0, err
-		}
-		if e.Op == tokMinus {
-			return clearNegZero(-v), nil
-		}
-		return v, nil
-	case *BinaryExpr:
-		left, err := evalExpr(e.Left)
-		if err != nil {
-			return 0, err
-		}
-		right, err := evalExpr(e.Right)
-		if err != nil {
-			return 0, err
-		}
-		switch e.Op {
-		case tokPlus:
-			return left + right, nil
-		case tokMinus:
-			return left - right, nil
-		case tokStar:
-			return left * right, nil
-		case tokSlash:
-			if isZero(right) {
-				return 0, errAt(e.Col, "division by zero")
-			}
-			return left / right, nil
-		case tokPercent:
-			a, err := requireReal(left, "%", e.Col)
-			if err != nil {
-				return 0, err
-			}
-			b, err := requireReal(right, "%", e.Col)
-			if err != nil {
-				return 0, err
-			}
-			if b == 0 {
-				return 0, errAt(e.Col, "modulo by zero")
-			}
-			return complex(math.Mod(a, b), 0), nil
-		case tokCaret:
-			return complexPow(left, right, e.Col)
-		default:
-			return 0, errAt(e.Col, "unexpected operator")
-		}
-	case *CallExpr:
-		args := make([]complex128, len(e.Args))
-		for i, a := range e.Args {
-			v, err := evalExpr(a)
-			if err != nil {
-				return 0, err
-			}
-			args[i] = v
-		}
-		return evalCall(e.Name, e.Col, args)
-	default:
-		return 0, errRuntime("invalid AST node")
-	}
-}
-
-func evaluate(expr string) (complex128, error) {
-	p, err := newParser(expr)
-	if err != nil {
-		return 0, err
-	}
-	ast, err := p.parseExpr()
-	if err != nil {
-		return 0, err
-	}
-	if p.cur.kind != tokEOF {
-		return 0, errAt(p.cur.col, "unexpected token %q", p.cur.text)
-	}
-	val, err := evalExpr(ast)
-	if err != nil {
-		return 0, err
-	}
-	if !isFinite(val) {
-		return 0, errRuntime("result is not finite")
-	}
-	return val, nil
-}
-
-func snapZero(x float64) float64 {
-	if math.Abs(x) < zeroSnap {
-		return 0
-	}
-	return x
-}
-
-func trimFraction(s string) string {
-	if !strings.ContainsRune(s, '.') {
-		return s
-	}
-	s = strings.TrimRight(s, "0")
-	return strings.TrimRight(s, ".")
-}
-
-func formatReal(x float64, precision int) string {
-	x = snapZero(x)
-	if x == 0 {
-		return "0"
-	}
-	absX := math.Abs(x)
-	if absX >= fixedMin && absX < fixedMax {
-		s := trimFraction(strconv.FormatFloat(x, 'f', precision, 64))
-		if s == "-0" {
-			return "0"
-		}
-		return s
-	}
-	s := strconv.FormatFloat(x, 'e', precision, 64)
-	eIdx := strings.IndexByte(s, 'e')
-	mant := trimFraction(s[:eIdx])
-	exp := s[eIdx+1:]
-	sign := ""
-	if strings.HasPrefix(exp, "-") {
-		sign = "-"
-		exp = exp[1:]
-	} else {
-		exp = strings.TrimPrefix(exp, "+")
-	}
-	exp = strings.TrimLeft(exp, "0")
-	if exp == "" {
-		exp = "0"
-	}
-	return mant + "e" + sign + exp
-}
-
-func formatComplex(z complex128, precision int) string {
-	re := snapZero(real(z))
-	im := snapZero(imag(z))
-	if im == 0 {
-		return formatReal(re, precision)
-	}
-	if re == 0 {
-		if math.Abs(im-1) < zeroSnap {
-			return "i"
-		}
-		if math.Abs(im+1) < zeroSnap {
-			return "-i"
-		}
-		return formatReal(im, precision) + "i"
-	}
-	sign := "+"
-	absIm := im
-	if im < 0 {
-		sign = "-"
-		absIm = -im
-	}
-	mag := "i"
-	if math.Abs(absIm-1) >= zeroSnap {
-		mag = formatReal(absIm, precision) + "i"
-	}
-	return fmt.Sprintf("%s %s %s", formatReal(re, precision), sign, mag)
-}
-
-func isDigit(b byte) bool {
-	return b >= '0' && b <= '9'
-}
-
-func isIdentStart(b byte) bool {
-	return (b >= 'A' && b <= 'Z') || (b >= 'a' && b <= 'z') || b == '_'
-}
-
-func isIdentPart(b byte) bool {
-	return isIdentStart(b) || isDigit(b)
-}
-
-func isLeadingNegativeNumber(arg string) bool {
-	return len(arg) >= 2 && arg[0] == '-' && (isDigit(arg[1]) || arg[1] == '.')
-}
-
-func collectExpr(args []string) (string, error) {
-	var parts []string
-	afterDashDash := false
-	for _, arg := range args {
-		if !afterDashDash && arg == "--" {
-			afterDashDash = true
-			continue
-		}
-		if !afterDashDash && strings.HasPrefix(arg, "-") && arg != "-" && !isLeadingNegativeNumber(arg) {
-			return "", fmt.Errorf("unknown option %q", arg)
-		}
-		parts = append(parts, arg)
-	}
-	if len(parts) == 0 {
-		return "", fmt.Errorf("missing expression")
-	}
-	return strings.Join(parts, " "), nil
-}
-
-func run(args []string) (string, int, string) {
-	expr, err := collectExpr(args)
-	if err != nil {
-		return "", 2, fmt.Sprintf("error: %s\nusage: calcus [--] <EXPR>...\n", err)
-	}
-	val, err := evaluate(expr)
-	if err != nil {
-		return "", 1, err.Error() + "\n"
-	}
-	return formatComplex(val, defaultPrecision) + "\n", 0, ""
-}
-
-func main() {
-	out, code, errOut := run(os.Args[1:])
-	if out != "" {
-		_, _ = os.Stdout.WriteString(out)
-	}
-	if errOut != "" {
-		_, _ = os.Stderr.WriteString(errOut)
-	}
-	os.Exit(code)
-}
```

</details>
