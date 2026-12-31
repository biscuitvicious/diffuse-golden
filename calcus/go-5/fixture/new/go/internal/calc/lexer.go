package calc

import (
	"errors"
	"strconv"
)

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

func isDigit(b byte) bool {
	return b >= '0' && b <= '9'
}

func isIdentStart(b byte) bool {
	return (b >= 'A' && b <= 'Z') || (b >= 'a' && b <= 'z') || b == '_'
}

func isIdentPart(b byte) bool {
	return isIdentStart(b) || isDigit(b)
}
