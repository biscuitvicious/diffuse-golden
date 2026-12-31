package calc

// Expr is a parsed AST expression node.
type Expr interface {
	exprNode()
}

type numberExpr struct {
	value complex128
}

type identExpr struct {
	name string
	col  int
}

type unaryExpr struct {
	op      tokenKind
	operand Expr
}

type binaryExpr struct {
	op    tokenKind
	col   int
	left  Expr
	right Expr
}

type callExpr struct {
	name string
	col  int
	args []Expr
}

func (*numberExpr) exprNode() {}
func (*identExpr) exprNode()  {}
func (*unaryExpr) exprNode()  {}
func (*binaryExpr) exprNode() {}
func (*callExpr) exprNode()   {}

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
		left = &binaryExpr{op: opTok.kind, col: opTok.col, left: left, right: right}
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
		left = &binaryExpr{op: opTok.kind, col: opTok.col, left: left, right: right}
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
		return &unaryExpr{op: op, operand: operand}, nil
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
		return &binaryExpr{op: tokCaret, col: opTok.col, left: base, right: exp}, nil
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
		return &numberExpr{value: tok.number}, nil
	case tokIdent:
		if err := p.advance(); err != nil {
			return nil, err
		}
		if p.cur.kind != tokLParen {
			return &identExpr{name: tok.text, col: tok.col}, nil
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
	return &callExpr{name: nameTok.text, col: nameTok.col, args: args}, nil
}
