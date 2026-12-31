// calcus is a command-line arithmetic expression calculator (Stage 4).
package main

import (
	"errors"
	"fmt"
	"math"
	"math/cmplx"
	"os"
	"strconv"
	"strings"
)

const (
	zeroSnap         = 1e-12
	defaultPrecision = 9
	fixedMin         = 1e-6
	fixedMax         = 1e12
)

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

type tokenKind int

const (
	tokEOF tokenKind = iota
	tokNumber
	tokIdent
	tokPlus
	tokMinus
	tokStar
	tokSlash
	tokPercent
	tokCaret
	tokLParen
	tokRParen
	tokComma
)

type token struct {
	kind   tokenKind
	col    int
	number complex128
	text   string
}

type lexer struct {
	src string
	pos int
}

func (l *lexer) skipWS() {
	for l.pos < len(l.src) {
		switch l.src[l.pos] {
		case ' ', '\t', '\n', '\r':
			l.pos++
		default:
			return
		}
	}
}

func (l *lexer) next() (token, error) {
	l.skipWS()
	col := l.pos + 1
	if l.pos >= len(l.src) {
		return token{kind: tokEOF, col: col}, nil
	}

	b := l.src[l.pos]
	switch b {
	case '+':
		l.pos++
		return token{kind: tokPlus, col: col, text: "+"}, nil
	case '-':
		l.pos++
		return token{kind: tokMinus, col: col, text: "-"}, nil
	case '*':
		l.pos++
		return token{kind: tokStar, col: col, text: "*"}, nil
	case '/':
		l.pos++
		return token{kind: tokSlash, col: col, text: "/"}, nil
	case '%':
		l.pos++
		return token{kind: tokPercent, col: col, text: "%"}, nil
	case '^':
		l.pos++
		return token{kind: tokCaret, col: col, text: "^"}, nil
	case '(':
		l.pos++
		return token{kind: tokLParen, col: col, text: "("}, nil
	case ')':
		l.pos++
		return token{kind: tokRParen, col: col, text: ")"}, nil
	case ',':
		l.pos++
		return token{kind: tokComma, col: col, text: ","}, nil
	}

	if isDigit(b) || b == '.' {
		return l.scanNumber(col)
	}
	if isIdentStart(b) {
		return l.scanIdent(col), nil
	}
	return token{}, errAt(col, "unexpected character %q", b)
}

func (l *lexer) scanNumber(col int) (token, error) {
	start := l.pos
	hasDigits := false

	for l.pos < len(l.src) && isDigit(l.src[l.pos]) {
		l.pos++
		hasDigits = true
	}
	if l.pos < len(l.src) && l.src[l.pos] == '.' {
		l.pos++
		for l.pos < len(l.src) && isDigit(l.src[l.pos]) {
			l.pos++
			hasDigits = true
		}
	}
	if !hasDigits {
		return token{}, errAt(col, "expected digits in number literal")
	}
	if l.pos < len(l.src) && (l.src[l.pos] == 'e' || l.src[l.pos] == 'E') {
		l.pos++
		if l.pos < len(l.src) && (l.src[l.pos] == '+' || l.src[l.pos] == '-') {
			l.pos++
		}
		expStart := l.pos
		for l.pos < len(l.src) && isDigit(l.src[l.pos]) {
			l.pos++
		}
		if l.pos == expStart {
			return token{}, errAt(expStart+1, "invalid exponent in number literal")
		}
	}

	numEnd := l.pos
	isImag := false
	if l.pos < len(l.src) && l.src[l.pos] == 'i' {
		if l.pos+1 < len(l.src) && isIdentPart(l.src[l.pos+1]) {
			return token{}, errAt(l.pos+1, "invalid suffix after numeric literal")
		}
		isImag = true
		l.pos++
	}

	raw := l.src[start:numEnd]
	val, err := strconv.ParseFloat(raw, 64)
	if err != nil {
		if errors.Is(err, strconv.ErrRange) {
			return token{}, errAt(col, "number literal out of range")
		}
		return token{}, errAt(col, "invalid number literal %q", raw)
	}
	num := complex(val, 0)
	if isImag {
		num = complex(0, val)
	}
	return token{kind: tokNumber, col: col, number: num, text: l.src[start:l.pos]}, nil
}

func (l *lexer) scanIdent(col int) token {
	start := l.pos
	for l.pos < len(l.src) && isIdentPart(l.src[l.pos]) {
		l.pos++
	}
	return token{kind: tokIdent, col: col, text: l.src[start:l.pos]}
}

// Expr is a parsed AST expression node.
type Expr interface {
	exprNode()
}

type NumberExpr struct {
	Value complex128
}

type IdentExpr struct {
	Name string
	Col  int
}

type UnaryExpr struct {
	Op      tokenKind
	Operand Expr
}

type BinaryExpr struct {
	Op    tokenKind
	Col   int
	Left  Expr
	Right Expr
}

type CallExpr struct {
	Name string
	Col  int
	Args []Expr
}

func (*NumberExpr) exprNode() {}
func (*IdentExpr) exprNode()  {}
func (*UnaryExpr) exprNode()  {}
func (*BinaryExpr) exprNode() {}
func (*CallExpr) exprNode()   {}

type parser struct {
	lex lexer
	cur token
}

func newParser(src string) (*parser, error) {
	p := &parser{lex: lexer{src: src}}
	if err := p.advance(); err != nil {
		return nil, err
	}
	return p, nil
}

func (p *parser) advance() error {
	tok, err := p.lex.next()
	if err != nil {
		return err
	}
	p.cur = tok
	return nil
}

func (p *parser) parseExpr() (Expr, error) {
	left, err := p.parseTerm()
	if err != nil {
		return nil, err
	}
	for p.cur.kind == tokPlus || p.cur.kind == tokMinus {
		opTok := p.cur
		if err := p.advance(); err != nil {
			return nil, err
		}
		right, err := p.parseTerm()
		if err != nil {
			return nil, err
		}
		left = &BinaryExpr{Op: opTok.kind, Col: opTok.col, Left: left, Right: right}
	}
	return left, nil
}

func (p *parser) parseTerm() (Expr, error) {
	left, err := p.parseUnary()
	if err != nil {
		return nil, err
	}
	for p.cur.kind == tokStar || p.cur.kind == tokSlash || p.cur.kind == tokPercent {
		opTok := p.cur
		if err := p.advance(); err != nil {
			return nil, err
		}
		right, err := p.parseUnary()
		if err != nil {
			return nil, err
		}
		left = &BinaryExpr{Op: opTok.kind, Col: opTok.col, Left: left, Right: right}
	}
	return left, nil
}

// Unary operators have lower precedence than exponentiation so `-2^2 == -4`.
func (p *parser) parseUnary() (Expr, error) {
	switch p.cur.kind {
	case tokPlus, tokMinus:
		op := p.cur.kind
		if err := p.advance(); err != nil {
			return nil, err
		}
		operand, err := p.parseUnary()
		if err != nil {
			return nil, err
		}
		return &UnaryExpr{Op: op, Operand: operand}, nil
	default:
		return p.parsePower()
	}
}

func (p *parser) parsePower() (Expr, error) {
	base, err := p.parsePrimary()
	if err != nil {
		return nil, err
	}
	if p.cur.kind == tokCaret {
		opTok := p.cur
		if err := p.advance(); err != nil {
			return nil, err
		}
		// Right-associative: `2^3^2 == 2^(3^2)`. Allow unary sign in exponent (`10^-7`).
		exp, err := p.parseUnary()
		if err != nil {
			return nil, err
		}
		return &BinaryExpr{Op: tokCaret, Col: opTok.col, Left: base, Right: exp}, nil
	}
	return base, nil
}

func (p *parser) parsePrimary() (Expr, error) {
	tok := p.cur
	switch tok.kind {
	case tokNumber:
		if err := p.advance(); err != nil {
			return nil, err
		}
		return &NumberExpr{Value: tok.number}, nil
	case tokIdent:
		if err := p.advance(); err != nil {
			return nil, err
		}
		if p.cur.kind != tokLParen {
			return &IdentExpr{Name: tok.text, Col: tok.col}, nil
		}
		return p.parseCall(tok)
	case tokLParen:
		if err := p.advance(); err != nil {
			return nil, err
		}
		expr, err := p.parseExpr()
		if err != nil {
			return nil, err
		}
		if p.cur.kind != tokRParen {
			return nil, errAt(p.cur.col, "expected ')' to match '(' at column %d", tok.col)
		}
		if err := p.advance(); err != nil {
			return nil, err
		}
		return expr, nil
	case tokEOF:
		return nil, errAt(tok.col, "unexpected end of expression")
	default:
		return nil, errAt(tok.col, "unexpected token %q", tok.text)
	}
}

func (p *parser) parseCall(nameTok token) (Expr, error) {
	openCol := p.cur.col
	if err := p.advance(); err != nil {
		return nil, err
	}
	var args []Expr
	if p.cur.kind != tokRParen {
		for {
			arg, err := p.parseExpr()
			if err != nil {
				return nil, err
			}
			args = append(args, arg)
			if p.cur.kind != tokComma {
				break
			}
			if err := p.advance(); err != nil {
				return nil, err
			}
		}
	}
	if p.cur.kind != tokRParen {
		return nil, errAt(p.cur.col, "expected ')' to match '(' at column %d", openCol)
	}
	if err := p.advance(); err != nil {
		return nil, err
	}
	return &CallExpr{Name: nameTok.text, Col: nameTok.col, Args: args}, nil
}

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

func isFinite(z complex128) bool {
	return !math.IsNaN(real(z)) && !math.IsInf(real(z), 0) &&
		!math.IsNaN(imag(z)) && !math.IsInf(imag(z), 0)
}

func requireReal(z complex128, op string, col int) (float64, error) {
	if math.Abs(imag(z)) >= zeroSnap {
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

func lookupConstant(name string) (complex128, bool) {
	switch name {
	case "pi":
		return complex(math.Pi, 0), true
	case "e":
		return complex(math.E, 0), true
	case "tau":
		return complex(2*math.Pi, 0), true
	case "i":
		return complex(0, 1), true
	default:
		return 0, false
	}
}

func requireArity(name string, col int, args []complex128, want int) error {
	if len(args) != want {
		return errAt(col, "function %q expects %d argument(s), got %d", name, want, len(args))
	}
	return nil
}

func evalCall(name string, col int, args []complex128) (complex128, error) {
	switch name {
	case "sqrt":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		return cmplx.Sqrt(clearNegZero(args[0])), nil
	case "abs":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		return complex(cmplx.Abs(args[0]), 0), nil
	case "conj":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		return cmplx.Conj(args[0]), nil
	case "re":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		return complex(real(args[0]), 0), nil
	case "im":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		return complex(imag(args[0]), 0), nil
	case "arg":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		return complex(cmplx.Phase(clearNegZero(args[0])), 0), nil
	case "floor":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		x, err := requireReal(args[0], name, col)
		if err != nil {
			return 0, err
		}
		return complex(math.Floor(x), 0), nil
	case "ceil":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		x, err := requireReal(args[0], name, col)
		if err != nil {
			return 0, err
		}
		return complex(math.Ceil(x), 0), nil
	case "round":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		x, err := requireReal(args[0], name, col)
		if err != nil {
			return 0, err
		}
		return complex(math.Round(x), 0), nil
	case "ln":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		if isZero(args[0]) {
			return 0, errAt(col, "ln(0) is undefined")
		}
		return cmplx.Log(clearNegZero(args[0])), nil
	case "log10":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		if isZero(args[0]) {
			return 0, errAt(col, "log10(0) is undefined")
		}
		return cmplx.Log(clearNegZero(args[0])) / complex(math.Ln10, 0), nil
	case "exp":
		if err := requireArity(name, col, args, 1); err != nil {
			return 0, err
		}
		return cmplx.Exp(args[0]), nil
	case "min":
		if err := requireArity(name, col, args, 2); err != nil {
			return 0, err
		}
		a, err := requireReal(args[0], name, col)
		if err != nil {
			return 0, err
		}
		b, err := requireReal(args[1], name, col)
		if err != nil {
			return 0, err
		}
		return complex(math.Min(a, b), 0), nil
	case "max":
		if err := requireArity(name, col, args, 2); err != nil {
			return 0, err
		}
		a, err := requireReal(args[0], name, col)
		if err != nil {
			return 0, err
		}
		b, err := requireReal(args[1], name, col)
		if err != nil {
			return 0, err
		}
		return complex(math.Max(a, b), 0), nil
	case "pow":
		if err := requireArity(name, col, args, 2); err != nil {
			return 0, err
		}
		return complexPow(args[0], args[1], col)
	default:
		return 0, errAt(col, "unknown function %q", name)
	}
}

func evalExpr(node Expr) (complex128, error) {
	switch e := node.(type) {
	case *NumberExpr:
		return e.Value, nil
	case *IdentExpr:
		if v, ok := lookupConstant(e.Name); ok {
			return v, nil
		}
		return 0, errAt(e.Col, "unknown identifier %q", e.Name)
	case *UnaryExpr:
		v, err := evalExpr(e.Operand)
		if err != nil {
			return 0, err
		}
		if e.Op == tokMinus {
			return clearNegZero(-v), nil
		}
		return v, nil
	case *BinaryExpr:
		left, err := evalExpr(e.Left)
		if err != nil {
			return 0, err
		}
		right, err := evalExpr(e.Right)
		if err != nil {
			return 0, err
		}
		switch e.Op {
		case tokPlus:
			return left + right, nil
		case tokMinus:
			return left - right, nil
		case tokStar:
			return left * right, nil
		case tokSlash:
			if isZero(right) {
				return 0, errAt(e.Col, "division by zero")
			}
			return left / right, nil
		case tokPercent:
			a, err := requireReal(left, "%", e.Col)
			if err != nil {
				return 0, err
			}
			b, err := requireReal(right, "%", e.Col)
			if err != nil {
				return 0, err
			}
			if b == 0 {
				return 0, errAt(e.Col, "modulo by zero")
			}
			return complex(math.Mod(a, b), 0), nil
		case tokCaret:
			return complexPow(left, right, e.Col)
		default:
			return 0, errAt(e.Col, "unexpected operator")
		}
	case *CallExpr:
		args := make([]complex128, len(e.Args))
		for i, a := range e.Args {
			v, err := evalExpr(a)
			if err != nil {
				return 0, err
			}
			args[i] = v
		}
		return evalCall(e.Name, e.Col, args)
	default:
		return 0, errRuntime("invalid AST node")
	}
}

func evaluate(expr string) (complex128, error) {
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
	val, err := evalExpr(ast)
	if err != nil {
		return 0, err
	}
	if !isFinite(val) {
		return 0, errRuntime("result is not finite")
	}
	return val, nil
}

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

func formatReal(x float64, precision int) string {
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

func formatComplex(z complex128, precision int) string {
	re := snapZero(real(z))
	im := snapZero(imag(z))
	if im == 0 {
		return formatReal(re, precision)
	}
	if re == 0 {
		if math.Abs(im-1) < zeroSnap {
			return "i"
		}
		if math.Abs(im+1) < zeroSnap {
			return "-i"
		}
		return formatReal(im, precision) + "i"
	}
	sign := "+"
	absIm := im
	if im < 0 {
		sign = "-"
		absIm = -im
	}
	mag := "i"
	if math.Abs(absIm-1) >= zeroSnap {
		mag = formatReal(absIm, precision) + "i"
	}
	return fmt.Sprintf("%s %s %s", formatReal(re, precision), sign, mag)
}

func isDigit(b byte) bool {
	return b >= '0' && b <= '9'
}

func isIdentStart(b byte) bool {
	return (b >= 'A' && b <= 'Z') || (b >= 'a' && b <= 'z') || b == '_'
}

func isIdentPart(b byte) bool {
	return isIdentStart(b) || isDigit(b)
}

func isLeadingNegativeNumber(arg string) bool {
	return len(arg) >= 2 && arg[0] == '-' && (isDigit(arg[1]) || arg[1] == '.')
}

func collectExpr(args []string) (string, error) {
	var parts []string
	afterDashDash := false
	for _, arg := range args {
		if !afterDashDash && arg == "--" {
			afterDashDash = true
			continue
		}
		if !afterDashDash && strings.HasPrefix(arg, "-") && arg != "-" && !isLeadingNegativeNumber(arg) {
			return "", fmt.Errorf("unknown option %q", arg)
		}
		parts = append(parts, arg)
	}
	if len(parts) == 0 {
		return "", fmt.Errorf("missing expression")
	}
	return strings.Join(parts, " "), nil
}

func run(args []string) (string, int, string) {
	expr, err := collectExpr(args)
	if err != nil {
		return "", 2, fmt.Sprintf("error: %s\nusage: calcus [--] <EXPR>...\n", err)
	}
	val, err := evaluate(expr)
	if err != nil {
		return "", 1, err.Error() + "\n"
	}
	return formatComplex(val, defaultPrecision) + "\n", 0, ""
}

func main() {
	out, code, errOut := run(os.Args[1:])
	if out != "" {
		_, _ = os.Stdout.WriteString(out)
	}
	if errOut != "" {
		_, _ = os.Stderr.WriteString(errOut)
	}
	os.Exit(code)
}
