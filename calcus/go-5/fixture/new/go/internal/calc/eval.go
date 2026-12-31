package calc

import (
	"math"
	"math/cmplx"
)

type builtinFunc struct {
	arity int
	call  func(args []complex128, opts Options, col int) (complex128, error)
}

var constants = map[string]complex128{
	"pi":  complex(math.Pi, 0),
	"e":   complex(math.E, 0),
	"tau": complex(2*math.Pi, 0),
	"i":   complex(0, 1),
}

var builtins = map[string]builtinFunc{
	"sqrt": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
		return cmplx.Sqrt(clearNegZero(a[0])), nil
	}},
	"abs": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
		return complex(cmplx.Abs(a[0]), 0), nil
	}},
	"conj": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
		return cmplx.Conj(a[0]), nil
	}},
	"re": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
		return complex(real(a[0]), 0), nil
	}},
	"im": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
		return complex(imag(a[0]), 0), nil
	}},
	"arg": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
		return trigOutput(complex(cmplx.Phase(clearNegZero(a[0])), 0), opts), nil
	}},
	"floor": {1, func(a []complex128, _ Options, col int) (complex128, error) {
		x, err := requireReal(a[0], "floor", col)
		if err != nil {
			return 0, err
		}
		return complex(math.Floor(x), 0), nil
	}},
	"ceil": {1, func(a []complex128, _ Options, col int) (complex128, error) {
		x, err := requireReal(a[0], "ceil", col)
		if err != nil {
			return 0, err
		}
		return complex(math.Ceil(x), 0), nil
	}},
	"round": {1, func(a []complex128, _ Options, col int) (complex128, error) {
		x, err := requireReal(a[0], "round", col)
		if err != nil {
			return 0, err
		}
		return complex(math.Round(x), 0), nil
	}},
	"ln": {1, func(a []complex128, _ Options, col int) (complex128, error) {
		if isZero(a[0]) {
			return 0, errAt(col, "ln(0) is undefined")
		}
		return cmplx.Log(clearNegZero(a[0])), nil
	}},
	"log10": {1, func(a []complex128, _ Options, col int) (complex128, error) {
		if isZero(a[0]) {
			return 0, errAt(col, "log10(0) is undefined")
		}
		return cmplx.Log(clearNegZero(a[0])) / complex(math.Ln10, 0), nil
	}},
	"exp": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
		return cmplx.Exp(a[0]), nil
	}},
	"sin": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
		return cmplx.Sin(trigInput(a[0], opts)), nil
	}},
	"cos": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
		return cmplx.Cos(trigInput(a[0], opts)), nil
	}},
	"tan": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
		return cmplx.Tan(trigInput(a[0], opts)), nil
	}},
	"asin": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
		return trigOutput(cmplx.Asin(clearNegZero(a[0])), opts), nil
	}},
	"acos": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
		return trigOutput(cmplx.Acos(clearNegZero(a[0])), opts), nil
	}},
	"atan": {1, func(a []complex128, opts Options, _ int) (complex128, error) {
		return trigOutput(cmplx.Atan(clearNegZero(a[0])), opts), nil
	}},
	"sinh": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
		return cmplx.Sinh(a[0]), nil
	}},
	"cosh": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
		return cmplx.Cosh(a[0]), nil
	}},
	"tanh": {1, func(a []complex128, _ Options, _ int) (complex128, error) {
		return cmplx.Tanh(a[0]), nil
	}},
	"min": {2, func(a []complex128, _ Options, col int) (complex128, error) {
		x, err := requireReal(a[0], "min", col)
		if err != nil {
			return 0, err
		}
		y, err := requireReal(a[1], "min", col)
		if err != nil {
			return 0, err
		}
		return complex(math.Min(x, y), 0), nil
	}},
	"max": {2, func(a []complex128, _ Options, col int) (complex128, error) {
		x, err := requireReal(a[0], "max", col)
		if err != nil {
			return 0, err
		}
		y, err := requireReal(a[1], "max", col)
		if err != nil {
			return 0, err
		}
		return complex(math.Max(x, y), 0), nil
	}},
	"pow": {2, func(a []complex128, _ Options, col int) (complex128, error) {
		return complexPow(a[0], a[1], col)
	}},
	"atan2": {2, func(a []complex128, opts Options, col int) (complex128, error) {
		y, err := requireReal(a[0], "atan2", col)
		if err != nil {
			return 0, err
		}
		x, err := requireReal(a[1], "atan2", col)
		if err != nil {
			return 0, err
		}
		return trigOutput(complex(math.Atan2(y, x), 0), opts), nil
	}},
}

func evalExpr(node Expr, opts Options) (complex128, error) {
	switch e := node.(type) {
	case *numberExpr:
		return e.value, nil
	case *identExpr:
		if v, ok := constants[e.name]; ok {
			return v, nil
		}
		return 0, errAt(e.col, "unknown identifier %q", e.name)
	case *unaryExpr:
		v, err := evalExpr(e.operand, opts)
		if err != nil {
			return 0, err
		}
		if e.op == tokMinus {
			return clearNegZero(-v), nil
		}
		return v, nil
	case *binaryExpr:
		left, err := evalExpr(e.left, opts)
		if err != nil {
			return 0, err
		}
		right, err := evalExpr(e.right, opts)
		if err != nil {
			return 0, err
		}
		return evalBinary(e.op, left, right, e.col)
	case *callExpr:
		fn, ok := builtins[e.name]
		if !ok {
			return 0, errAt(e.col, "unknown function %q", e.name)
		}
		if len(e.args) != fn.arity {
			return 0, errAt(e.col, "function %q expects %d argument(s), got %d", e.name, fn.arity, len(e.args))
		}
		args := make([]complex128, len(e.args))
		for i, a := range e.args {
			v, err := evalExpr(a, opts)
			if err != nil {
				return 0, err
			}
			args[i] = v
		}
		return fn.call(args, opts, e.col)
	default:
		return 0, errRuntime("invalid AST node")
	}
}

func evalBinary(op tokenKind, left, right complex128, col int) (complex128, error) {
	switch op {
	case tokPlus:
		return left + right, nil
	case tokMinus:
		return left - right, nil
	case tokStar:
		return left * right, nil
	case tokSlash:
		if isZero(right) {
			return 0, errAt(col, "division by zero")
		}
		return left / right, nil
	case tokPercent:
		a, err := requireReal(left, "%", col)
		if err != nil {
			return 0, err
		}
		b, err := requireReal(right, "%", col)
		if err != nil {
			return 0, err
		}
		if b == 0 {
			return 0, errAt(col, "modulo by zero")
		}
		return complex(math.Mod(a, b), 0), nil
	case tokCaret:
		return complexPow(left, right, col)
	default:
		return 0, errAt(col, "unexpected operator")
	}
}
