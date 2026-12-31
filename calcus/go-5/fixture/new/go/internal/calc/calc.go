// Package calc implements lexing, parsing, complex/scientific evaluation,
// and canonical formatting for the calcus CLI calculator.
package calc

import "fmt"

const (
	// Version is the calcus specification release version.
	Version = "1.0.0"

	// DefaultPrecision is the default decimal precision for real formatting.
	DefaultPrecision = 9

	// MinPrecision is the minimum supported --precision value.
	MinPrecision = 0

	// MaxPrecision is the maximum supported --precision value.
	MaxPrecision = 15

	zeroSnap = 1e-12
	fixedMin = 1e-6
	fixedMax = 1e12
)

// Options controls evaluation and output formatting.
type Options struct {
	Degrees   bool
	Precision int
	JSON      bool
}

// DefaultOptions returns the standard calcus configuration.
func DefaultOptions() Options {
	return Options{Precision: DefaultPrecision}
}

// CalcError represents a lexical, syntax, or runtime error with an optional
// 1-based byte column span.
type CalcError struct {
	Col int
	Msg string
}

func (e *CalcError) Error() string {
	if e.Col > 0 {
		return fmt.Sprintf("error[col %d]: %s", e.Col, e.Msg)
	}
	return fmt.Sprintf("error: %s", e.Msg)
}

func errAt(col int, format string, args ...any) error {
	return &CalcError{Col: col, Msg: fmt.Sprintf(format, args...)}
}

func errRuntime(format string, args ...any) error {
	return &CalcError{Msg: fmt.Sprintf(format, args...)}
}

// Evaluate parses and evaluates expr under opts, rejecting non-finite results.
func Evaluate(expr string, opts Options) (complex128, error) {
	p, err := newParser(expr)
	if err != nil {
		return 0, err
	}
	ast, err := p.parseExpr()
	if err != nil {
		return 0, err
	}
	if p.cur.kind != tokEOF {
		return 0, errAt(p.cur.col, "unexpected token %q", p.cur.text)
	}
	val, err := evalExpr(ast, opts)
	if err != nil {
		return 0, err
	}
	if !isFinite(val) {
		return 0, errRuntime("result is not finite")
	}
	return val, nil
}
