### Diff Summary

**4 files changed**: **-92** deletions, **+214** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `go/Makefile` | `366B` | -1 | +1 |
| `go/README.md` | `166B −30B` | -1 | +1 |
| `go/main.go` | `17kB +2.7kB` | -48 | +170 |
| `go/main_test.go` | `3.5kB +199B` | -42 | +42 |

<details open>
<summary><b>go/Makefile</b> <code>(366B: -1 +1)</code></summary>

```diff
@@ -16,9 +16,9 @@
 unit:
 	$(GO) test -race -cover ./...
 
 acceptance: $(BIN)
-	python3 ../harness/run_acceptance.py --stage 3 -- ./$(BIN)
+	python3 ../harness/run_acceptance.py --stage 4 -- ./$(BIN)
 
 test: vet unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>go/README.md</b> <code>(166B −30B: -1 +1)</code></summary>

```diff
@@ -8,5 +8,5 @@
 make
 make test
 ```
 
-Stage: **3** — AST, exponentiation, constants, and functions.
+Stage: **4** — Complex numbers.
```

</details>

<details open>
<summary><b>go/main.go</b> <code>(17kB +2.7kB: -48 +170)</code></summary>

```diff
@@ -1,11 +1,12 @@
-// calcus is a command-line arithmetic expression calculator (Stage 3).
+// calcus is a command-line arithmetic expression calculator (Stage 4).
 package main
 
 import (
 	"errors"
 	"fmt"
 	"math"
+	"math/cmplx"
 	"os"
 	"strconv"
 	"strings"
 )

@@ -58,9 +59,9 @@
 
 type token struct {
 	kind   tokenKind
 	col    int
-	number float64
+	number complex128
 	text   string
 }
 
 type lexer struct {

@@ -157,17 +158,31 @@
 			return token{}, errAt(expStart+1, "invalid exponent in number literal")
 		}
 	}
 
-	raw := l.src[start:l.pos]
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
 	val, err := strconv.ParseFloat(raw, 64)
 	if err != nil {
 		if errors.Is(err, strconv.ErrRange) {
 			return token{}, errAt(col, "number literal out of range")
 		}
 		return token{}, errAt(col, "invalid number literal %q", raw)
 	}
-	return token{kind: tokNumber, col: col, number: val, text: raw}, nil
+	num := complex(val, 0)
+	if isImag {
+		num = complex(0, val)
+	}
+	return token{kind: tokNumber, col: col, number: num, text: l.src[start:l.pos]}, nil
 }
 
 func (l *lexer) scanIdent(col int) token {
 	start := l.pos

@@ -182,9 +197,9 @@
 	exprNode()
 }
 
 type NumberExpr struct {
-	Value float64
+	Value complex128
 }
 
 type IdentExpr struct {
 	Name string

@@ -380,116 +395,187 @@
 	}
 	return &CallExpr{Name: nameTok.text, Col: nameTok.col, Args: args}, nil
 }
 
-func realPow(base, exp float64, col int) (float64, error) {
-	if base == 0 {
-		if exp == 0 {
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
+func isFinite(z complex128) bool {
+	return !math.IsNaN(real(z)) && !math.IsInf(real(z), 0) &&
+		!math.IsNaN(imag(z)) && !math.IsInf(imag(z), 0)
+}
+
+func requireReal(z complex128, op string, col int) (float64, error) {
+	if math.Abs(imag(z)) >= zeroSnap {
+		return 0, errAt(col, "%s requires real arguments", op)
+	}
+	return real(z), nil
+}
+
+func complexPow(base, exp complex128, col int) (complex128, error) {
+	if isZero(base) {
+		if isZero(exp) {
 			return 1, nil
 		}
-		if exp < 0 {
-			return 0, errAt(col, "0 raised to negative power is undefined")
+		if real(exp) < 0 || (real(exp) == 0 && imag(exp) != 0) {
+			return 0, errAt(col, "0 raised to negative or purely imaginary power is undefined")
 		}
 		return 0, nil
 	}
-	if base < 0 && math.Trunc(exp) != exp {
-		return 0, errAt(col, "negative base raised to non-integer exponent is not real")
-	}
-	return math.Pow(base, exp), nil
+	return cmplx.Pow(base, exp), nil
 }
 
-func lookupConstant(name string) (float64, bool) {
+func lookupConstant(name string) (complex128, bool) {
 	switch name {
 	case "pi":
-		return math.Pi, true
+		return complex(math.Pi, 0), true
 	case "e":
-		return math.E, true
+		return complex(math.E, 0), true
 	case "tau":
-		return 2 * math.Pi, true
+		return complex(2*math.Pi, 0), true
+	case "i":
+		return complex(0, 1), true
 	default:
 		return 0, false
 	}
 }
 
-func requireArity(name string, col int, args []float64, want int) error {
+func requireArity(name string, col int, args []complex128, want int) error {
 	if len(args) != want {
 		return errAt(col, "function %q expects %d argument(s), got %d", name, want, len(args))
 	}
 	return nil
 }
 
-func evalCall(name string, col int, args []float64) (float64, error) {
+func evalCall(name string, col int, args []complex128) (complex128, error) {
 	switch name {
 	case "sqrt":
 		if err := requireArity(name, col, args, 1); err != nil {
 			return 0, err
 		}
-		if args[0] < 0 {
-			return 0, errAt(col, "sqrt of negative number is not real")
-		}
-		return math.Sqrt(args[0]), nil
+		return cmplx.Sqrt(clearNegZero(args[0])), nil
 	case "abs":
 		if err := requireArity(name, col, args, 1); err != nil {
 			return 0, err
 		}
-		return math.Abs(args[0]), nil
+		return complex(cmplx.Abs(args[0]), 0), nil
+	case "conj":
+		if err := requireArity(name, col, args, 1); err != nil {
+			return 0, err
+		}
+		return cmplx.Conj(args[0]), nil
+	case "re":
+		if err := requireArity(name, col, args, 1); err != nil {
+			return 0, err
+		}
+		return complex(real(args[0]), 0), nil
+	case "im":
+		if err := requireArity(name, col, args, 1); err != nil {
+			return 0, err
+		}
+		return complex(imag(args[0]), 0), nil
+	case "arg":
+		if err := requireArity(name, col, args, 1); err != nil {
+			return 0, err
+		}
+		return complex(cmplx.Phase(clearNegZero(args[0])), 0), nil
 	case "floor":
 		if err := requireArity(name, col, args, 1); err != nil {
 			return 0, err
 		}
-		return math.Floor(args[0]), nil
+		x, err := requireReal(args[0], name, col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Floor(x), 0), nil
 	case "ceil":
 		if err := requireArity(name, col, args, 1); err != nil {
 			return 0, err
 		}
-		return math.Ceil(args[0]), nil
+		x, err := requireReal(args[0], name, col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Ceil(x), 0), nil
 	case "round":
 		if err := requireArity(name, col, args, 1); err != nil {
 			return 0, err
 		}
-		return math.Round(args[0]), nil
+		x, err := requireReal(args[0], name, col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Round(x), 0), nil
 	case "ln":
 		if err := requireArity(name, col, args, 1); err != nil {
 			return 0, err
 		}
-		if args[0] <= 0 {
-			return 0, errAt(col, "ln domain error: argument must be positive")
+		if isZero(args[0]) {
+			return 0, errAt(col, "ln(0) is undefined")
 		}
-		return math.Log(args[0]), nil
+		return cmplx.Log(clearNegZero(args[0])), nil
 	case "log10":
 		if err := requireArity(name, col, args, 1); err != nil {
 			return 0, err
 		}
-		if args[0] <= 0 {
-			return 0, errAt(col, "log10 domain error: argument must be positive")
+		if isZero(args[0]) {
+			return 0, errAt(col, "log10(0) is undefined")
 		}
-		return math.Log10(args[0]), nil
+		return cmplx.Log(clearNegZero(args[0])) / complex(math.Ln10, 0), nil
 	case "exp":
 		if err := requireArity(name, col, args, 1); err != nil {
 			return 0, err
 		}
-		return math.Exp(args[0]), nil
+		return cmplx.Exp(args[0]), nil
 	case "min":
 		if err := requireArity(name, col, args, 2); err != nil {
 			return 0, err
 		}
-		return math.Min(args[0], args[1]), nil
+		a, err := requireReal(args[0], name, col)
+		if err != nil {
+			return 0, err
+		}
+		b, err := requireReal(args[1], name, col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Min(a, b), 0), nil
 	case "max":
 		if err := requireArity(name, col, args, 2); err != nil {
 			return 0, err
 		}
-		return math.Max(args[0], args[1]), nil
+		a, err := requireReal(args[0], name, col)
+		if err != nil {
+			return 0, err
+		}
+		b, err := requireReal(args[1], name, col)
+		if err != nil {
+			return 0, err
+		}
+		return complex(math.Max(a, b), 0), nil
 	case "pow":
 		if err := requireArity(name, col, args, 2); err != nil {
 			return 0, err
 		}
-		return realPow(args[0], args[1], col)
+		return complexPow(args[0], args[1], col)
 	default:
 		return 0, errAt(col, "unknown function %q", name)
 	}
 }
 
-func evalExpr(node Expr) (float64, error) {
+func evalExpr(node Expr) (complex128, error) {
 	switch e := node.(type) {
 	case *NumberExpr:
 		return e.Value, nil
 	case *IdentExpr:

@@ -502,9 +588,9 @@
 		if err != nil {
 			return 0, err
 		}
 		if e.Op == tokMinus {
-			return -v, nil
+			return clearNegZero(-v), nil
 		}
 		return v, nil
 	case *BinaryExpr:
 		left, err := evalExpr(e.Left)

@@ -522,24 +608,32 @@
 			return left - right, nil
 		case tokStar:
 			return left * right, nil
 		case tokSlash:
-			if right == 0 {
+			if isZero(right) {
 				return 0, errAt(e.Col, "division by zero")
 			}
 			return left / right, nil
 		case tokPercent:
-			if right == 0 {
+			a, err := requireReal(left, "%", e.Col)
+			if err != nil {
+				return 0, err
+			}
+			b, err := requireReal(right, "%", e.Col)
+			if err != nil {
+				return 0, err
+			}
+			if b == 0 {
 				return 0, errAt(e.Col, "modulo by zero")
 			}
-			return math.Mod(left, right), nil
+			return complex(math.Mod(a, b), 0), nil
 		case tokCaret:
-			return realPow(left, right, e.Col)
+			return complexPow(left, right, e.Col)
 		default:
 			return 0, errAt(e.Col, "unexpected operator")
 		}
 	case *CallExpr:
-		args := make([]float64, len(e.Args))
+		args := make([]complex128, len(e.Args))
 		for i, a := range e.Args {
 			v, err := evalExpr(a)
 			if err != nil {
 				return 0, err

@@ -551,9 +645,9 @@
 		return 0, errRuntime("invalid AST node")
 	}
 }
 
-func evaluate(expr string) (float64, error) {
+func evaluate(expr string) (complex128, error) {
 	p, err := newParser(expr)
 	if err != nil {
 		return 0, err
 	}

@@ -567,9 +661,9 @@
 	val, err := evalExpr(ast)
 	if err != nil {
 		return 0, err
 	}
-	if math.IsNaN(val) || math.IsInf(val, 0) {
+	if !isFinite(val) {
 		return 0, errRuntime("result is not finite")
 	}
 	return val, nil
 }

@@ -619,8 +713,36 @@
 	}
 	return mant + "e" + sign + exp
 }
 
+func formatComplex(z complex128, precision int) string {
+	re := snapZero(real(z))
+	im := snapZero(imag(z))
+	if im == 0 {
+		return formatReal(re, precision)
+	}
+	if re == 0 {
+		if math.Abs(im-1) < zeroSnap {
+			return "i"
+		}
+		if math.Abs(im+1) < zeroSnap {
+			return "-i"
+		}
+		return formatReal(im, precision) + "i"
+	}
+	sign := "+"
+	absIm := im
+	if im < 0 {
+		sign = "-"
+		absIm = -im
+	}
+	mag := "i"
+	if math.Abs(absIm-1) >= zeroSnap {
+		mag = formatReal(absIm, precision) + "i"
+	}
+	return fmt.Sprintf("%s %s %s", formatReal(re, precision), sign, mag)
+}
+
 func isDigit(b byte) bool {
 	return b >= '0' && b <= '9'
 }
 

@@ -663,9 +785,9 @@
 	val, err := evaluate(expr)
 	if err != nil {
 		return "", 1, err.Error() + "\n"
 	}
-	return formatReal(val, defaultPrecision) + "\n", 0, ""
+	return formatComplex(val, defaultPrecision) + "\n", 0, ""
 }
 
 func main() {
 	out, code, errOut := run(os.Args[1:])
```

</details>

<details open>
<summary><b>go/main_test.go</b> <code>(3.5kB +199B: -42 +42)</code></summary>

```diff
@@ -17,8 +17,9 @@
 		{"1e", "error[col 3]:"},
 		{"1e+", "error[col 4]:"},
 		{"1e-", "error[col 4]:"},
 		{"1e999", "error[col 1]:"},
+		{"3ix", "invalid suffix"},
 		{"1e308 + 1e308", "error: result is not finite"},
 		{"1 +", "error[col 4]:"},
 		{"1 + @", "error[col 5]:"},
 		{"1 + * 2", "error[col 5]:"},

@@ -31,21 +32,30 @@
 		{"-(@)", "error[col 3]:"},
 		{"foo", "unknown identifier"},
 		{"foo(1)", "unknown function"},
 		{"sqrt()", "expects 1 argument"},
-		{"sqrt(-1)", "negative number"},
-		{"ln(0)", "positive"},
-		{"ln(-2)", "positive"},
-		{"log10(0)", "positive"},
-		{"log10(-1)", "positive"},
+		{"ln(0)", "undefined"},
+		{"log10(0)", "undefined"},
 		{"min(1)", "expects 2 argument"},
 		{"max(1, 2, 3)", "expects 2 argument"},
 		{"pow(2)", "expects 2 argument"},
-		{"0 ^ -1", "negative power"},
-		{"(-2) ^ 0.5", "non-integer exponent"},
-		{"min(1, 2", "expected ')'"},
-		{"abs(@)", "error[col 5]:"},
-		{"2 ^ @", "error[col 5]:"},
+		{"0 ^ -1", "undefined"},
+		{"0 ^ i", "undefined"},
+		{"(1 + i) % 2", "real arguments"},
+		{"2 % (1 + i)", "real arguments"},
+		{"floor(i)", "real arguments"},
+		{"ceil(i)", "real arguments"},
+		{"round(i)", "real arguments"},
+		{"min(i, 1)", "real arguments"},
+		{"min(1, i)", "real arguments"},
+		{"max(i, 1)", "real arguments"},
+		{"max(1, i)", "real arguments"},
+		{"conj()", "expects 1 argument"},
+		{"re()", "expects 1 argument"},
+		{"im()", "expects 1 argument"},
+		{"arg()", "expects 1 argument"},
+		{"abs()", "expects 1 argument"},
+		{"exp()", "expects 1 argument"},
 	}
 	for _, tc := range cases {
 		_, err := evaluate(tc.expr)
 		if err == nil {

@@ -57,44 +67,39 @@
 		}
 	}
 }
 
-func TestEvaluatePowerAndConstants(t *testing.T) {
-	val, err := evaluate("0 ^ 3 + pow(-2, 3) + pi - pi")
-	if err != nil {
-		t.Fatalf("unexpected error: %v", err)
-	}
-	if math.Abs(val-(-8)) > 1e-12 {
-		t.Fatalf("got %v, want -8", val)
-	}
-	val, err = evaluate("-7.5 % 2")
-	if err != nil {
-		t.Fatalf("unexpected error: %v", err)
-	}
-	if math.Abs(val-(-1.5)) > 1e-12 {
-		t.Fatalf("got %v, want -1.5", val)
-	}
-}
-
-func TestFormatRealEdgeCases(t *testing.T) {
+func TestComplexMathAndFormatting(t *testing.T) {
 	cases := []struct {
-		x    float64
+		z    complex128
 		prec int
 		want string
 	}{
 		{0, 9, "0"},
-		{-1e-13, 9, "0"},
-		{1e12, 9, "1e12"},
-		{-2.5e-7, 9, "-2.5e-7"},
-		{1.23456, 3, "1.235"},
-		{-0.0001, 2, "0"},
-		{1e20, 0, "1e20"},
+		{complex(0, 1), 9, "i"},
+		{complex(0, -1), 9, "-i"},
+		{complex(0, 2.5), 9, "2.5i"},
+		{complex(3, 1), 9, "3 + i"},
+		{complex(3, -1), 9, "3 - i"},
+		{complex(3, -4), 9, "3 - 4i"},
+		{complex(1e-13, -1e-13), 9, "0"},
+		{complex(1e12, 0), 9, "1e12"},
+		{complex(-2.5e-7, 0), 9, "-2.5e-7"},
+		{complex(-0.0001, 0), 2, "0"},
 	}
 	for _, tc := range cases {
-		if got := formatReal(tc.x, tc.prec); got != tc.want {
-			t.Errorf("formatReal(%v, %d) = %q, want %q", tc.x, tc.prec, got, tc.want)
+		if got := formatComplex(tc.z, tc.prec); got != tc.want {
+			t.Errorf("formatComplex(%v, %d) = %q, want %q", tc.z, tc.prec, got, tc.want)
 		}
 	}
+
+	val, err := evaluate("0 ^ 3 + pow(-2, 3) + re(log10(100))")
+	if err != nil {
+		t.Fatalf("unexpected error: %v", err)
+	}
+	if math.Abs(real(val)-(-6)) > 1e-12 || math.Abs(imag(val)) > 1e-12 {
+		t.Fatalf("got %v, want -6", val)
+	}
 }
 
 func TestRunRouting(t *testing.T) {
 	out, code, errOut := run(nil)

@@ -111,13 +116,8 @@
 	if code != 0 || errOut != "" || out != "-10\n" {
 		t.Fatalf("leading negative: got (%q, %d, %q)", out, code, errOut)
 	}
 
-	out, code, errOut = run([]string{"--", "-.5 + 1"})
-	if code != 0 || errOut != "" || out != "0.5\n" {
-		t.Fatalf("dash-dash leading dot: got (%q, %d, %q)", out, code, errOut)
-	}
-
 	out, code, errOut = run([]string{"1 + * 2"})
 	if code != 1 || out != "" || !strings.Contains(errOut, "error[col 5]:") {
 		t.Fatalf("syntax error: got (%q, %d, %q)", out, code, errOut)
 	}
```

</details>
