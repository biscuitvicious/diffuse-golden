package calcus

class Parser(private val tokens: List<Token>) {
    private var idx = 0

    fun parseExpression(): Expr {
        val expr = parseExpr()
        val tok = peek()
        if (tok.kind != TokenKind.EOF) {
            throw CalcException("unexpected trailing token", tok.col)
        }
        return expr
    }

    private fun parseExpr(): Expr {
        var node = parseTerm()
        while (peek().kind == TokenKind.PLUS || peek().kind == TokenKind.MINUS) {
            val op = advance()
            val rhs = parseTerm()
            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
        }
        return node
    }

    private fun parseTerm(): Expr {
        var node = parseUnary()
        while (peek().kind in TERM_OPS) {
            val op = advance()
            val rhs = parseUnary()
            node = Expr.BinaryOp(op.kind, node, rhs, op.col)
        }
        return node
    }

    private fun parseUnary(): Expr = when (peek().kind) {
        TokenKind.PLUS, TokenKind.MINUS -> {
            val op = advance()
            Expr.UnaryOp(op.kind, parseUnary(), op.col)
        }
        else -> parsePower()
    }

    private fun parsePower(): Expr {
        val base = parsePrimary()
        if (peek().kind == TokenKind.CARET) {
            val op = advance()
            val exponent = parseUnary()
            return Expr.BinaryOp(TokenKind.CARET, base, exponent, op.col)
        }
        return base
    }

    private fun parsePrimary(): Expr {
        val tok = peek()
        return when (tok.kind) {
            TokenKind.NUMBER -> {
                advance()
                Expr.Literal(Complex.real(tok.value), tok.col)
            }
            TokenKind.IMAG -> {
                advance()
                Expr.Literal(Complex.imag(tok.value), tok.col)
            }
            TokenKind.IDENT -> {
                val ident = advance()
                if (peek().kind == TokenKind.LPAREN) {
                    parseCall(ident)
                } else {
                    Expr.ConstRef(ident.text, ident.col)
                }
            }
            TokenKind.LPAREN -> {
                val open = advance()
                val inner = parseExpr()
                val close = peek()
                if (close.kind != TokenKind.RPAREN) {
                    throw CalcException("unclosed '(' opened at column ${open.col}", close.col)
                }
                advance()
                inner
            }
            TokenKind.RPAREN -> throw CalcException("unexpected ')'", tok.col)
            else -> throw CalcException("expected expression", tok.col)
        }
    }

    private fun parseCall(ident: Token): Expr {
        val open = advance()
        val args = mutableListOf<Expr>()
        if (peek().kind != TokenKind.RPAREN) {
            args.add(parseExpr())
            while (peek().kind == TokenKind.COMMA) {
                advance()
                args.add(parseExpr())
            }
        }
        val close = peek()
        if (close.kind != TokenKind.RPAREN) {
            throw CalcException("unclosed '(' opened at column ${open.col}", close.col)
        }
        advance()
        return Expr.Call(ident.text, args, ident.col)
    }

    private fun peek(): Token = tokens[idx]
    private fun advance(): Token = tokens[idx++]

    private companion object {
        val TERM_OPS = setOf(TokenKind.STAR, TokenKind.SLASH, TokenKind.PERCENT)
    }
}
