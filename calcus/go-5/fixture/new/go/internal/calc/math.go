package calc

import (
	"math"
	"math/cmplx"
)

const (
	degToRad = math.Pi / 180
	radToDeg = 180 / math.Pi
)

// clearNegZero normalizes signed -0.0 components to +0.0 so IEEE-754 branch
// cuts (e.g. sqrt(-1), arg(-1), ln(-1)) consistently take the upper plane.
func clearNegZero(z complex128) complex128 {
	re, im := real(z), imag(z)
	if re == 0 {
		re = 0
	}
	if im == 0 {
		im = 0
	}
	return complex(re, im)
}

func isZero(z complex128) bool {
	return real(z) == 0 && imag(z) == 0
}

func isPurelyReal(z complex128) bool {
	return math.Abs(imag(z)) < zeroSnap
}

func isFinite(z complex128) bool {
	return !math.IsNaN(real(z)) && !math.IsInf(real(z), 0) &&
		!math.IsNaN(imag(z)) && !math.IsInf(imag(z), 0)
}

func requireReal(z complex128, op string, col int) (float64, error) {
	if !isPurelyReal(z) {
		return 0, errAt(col, "%s requires real arguments", op)
	}
	return real(z), nil
}

func complexPow(base, exp complex128, col int) (complex128, error) {
	if isZero(base) {
		if isZero(exp) {
			return 1, nil
		}
		if real(exp) < 0 || (real(exp) == 0 && imag(exp) != 0) {
			return 0, errAt(col, "0 raised to negative or purely imaginary power is undefined")
		}
		return 0, nil
	}
	return cmplx.Pow(base, exp), nil
}

func trigInput(z complex128, opts Options) complex128 {
	if opts.Degrees && isPurelyReal(z) {
		return complex(real(z)*degToRad, 0)
	}
	return z
}

func trigOutput(z complex128, opts Options) complex128 {
	if opts.Degrees && isPurelyReal(z) {
		return complex(real(z)*radToDeg, 0)
	}
	return z
}
