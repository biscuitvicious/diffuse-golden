package calcus;

import java.util.ArrayList;
import java.util.List;

/**
 * Recursive-descent parser building an {@link Expr} AST with right-associative `^`.
 */
public final class Parser {
    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    private Token peek() {
        return tokens.get(pos);
    }

    private Token advance() {
        return tokens.get(pos++);
    }

    public Expr parse() {
        Expr node = parseExpr();
        Token tok = peek();
        if (tok.kind() != TokenKind.EOF) {
            throw new CalcException("unexpected trailing token", tok.col());
        }
        return node;
    }

    private Expr parseExpr() {
        Expr left = parseTerm();
        while (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
            Token op = advance();
            left = new Expr.BinaryExpr(op.lexeme().charAt(0), left, parseTerm(), op.col());
        }
        return left;
    }

    private Expr parseTerm() {
        Expr left = parseUnary();
        while (peek().kind() == TokenKind.STAR
            || peek().kind() == TokenKind.SLASH
            || peek().kind() == TokenKind.PERCENT) {
            Token op = advance();
            left = new Expr.BinaryExpr(op.lexeme().charAt(0), left, parseUnary(), op.col());
        }
        return left;
    }

    private Expr parseUnary() {
        if (peek().kind() == TokenKind.PLUS || peek().kind() == TokenKind.MINUS) {
            Token op = advance();
            return new Expr.UnaryExpr(op.lexeme().charAt(0), parseUnary(), op.col());
        }
        return parsePower();
    }

    private Expr parsePower() {
        Expr base = parsePrimary();
        if (peek().kind() == TokenKind.CARET) {
            Token op = advance();
            // Right-associative and allows signed exponents such as `10 ^ -7`.
            return new Expr.BinaryExpr('^', base, parseUnary(), op.col());
        }
        return base;
    }

    private Expr parsePrimary() {
        Token tok = peek();
        if (tok.kind() == TokenKind.NUMBER) {
            advance();
            return new Expr.NumberExpr(Complex.real(tok.value()));
        }
        if (tok.kind() == TokenKind.IMAGINARY) {
            advance();
            return new Expr.NumberExpr(Complex.imag(tok.value()));
        }
        if (tok.kind() == TokenKind.IDENT) {
            advance();
            if (peek().kind() == TokenKind.LPAREN) {
                return parseCall(tok);
            }
            return new Expr.ConstExpr(tok.lexeme(), tok.col());
        }
        if (tok.kind() == TokenKind.LPAREN) {
            Token open = advance();
            Expr inner = parseExpr();
            if (peek().kind() != TokenKind.RPAREN) {
                throw new CalcException("expected closing ')'", open.col());
            }
            advance();
            return inner;
        }
        if (tok.kind() == TokenKind.EOF) {
            throw new CalcException("unexpected end of expression", tok.col());
        }
        throw new CalcException("unexpected token", tok.col());
    }

    private Expr.CallExpr parseCall(Token ident) {
        Token open = advance();
        List<Expr> args = new ArrayList<>();
        if (peek().kind() != TokenKind.RPAREN) {
            args.add(parseExpr());
            while (peek().kind() == TokenKind.COMMA) {
                advance();
                args.add(parseExpr());
            }
        }
        if (peek().kind() != TokenKind.RPAREN) {
            throw new CalcException("expected closing ')'", open.col());
        }
        advance();
        return new Expr.CallExpr(ident.lexeme(), args, ident.col());
    }
}
