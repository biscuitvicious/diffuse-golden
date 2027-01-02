#nullable enable

namespace Calcus;

internal sealed class Parser
{
    private readonly List<Token> _tokens;
    private int _idx;

    public Parser(List<Token> tokens) => _tokens = tokens;

    public Expr ParseExpression()
    {
        Expr expr = ParseExpr();
        Token tok = Peek();
        if (tok.Kind != TokenKind.Eof)
        {
            throw new CalcException("unexpected trailing token", tok.Col);
        }
        return expr;
    }

    private Expr ParseExpr()
    {
        Expr node = ParseTerm();
        while (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
        {
            Token op = Advance();
            node = new Expr.BinaryExpr(op.Kind, node, ParseTerm(), op.Col);
        }
        return node;
    }

    private Expr ParseTerm()
    {
        Expr node = ParseUnary();
        while (Peek().Kind is TokenKind.Star or TokenKind.Slash or TokenKind.Percent)
        {
            Token op = Advance();
            node = new Expr.BinaryExpr(op.Kind, node, ParseUnary(), op.Col);
        }
        return node;
    }

    private Expr ParseUnary() => Peek().Kind switch
    {
        TokenKind.Plus or TokenKind.Minus => ParseUnaryOp(),
        _ => ParsePower(),
    };

    private Expr ParseUnaryOp()
    {
        Token op = Advance();
        return new Expr.UnaryExpr(op.Kind, ParseUnary(), op.Col);
    }

    private Expr ParsePower()
    {
        Expr baseExpr = ParsePrimary();
        if (Peek().Kind == TokenKind.Caret)
        {
            Token op = Advance();
            return new Expr.BinaryExpr(TokenKind.Caret, baseExpr, ParseUnary(), op.Col);
        }
        return baseExpr;
    }

    private Expr ParsePrimary()
    {
        Token tok = Peek();
        switch (tok.Kind)
        {
            case TokenKind.Number:
                Advance();
                return new Expr.LiteralExpr(Complex.Real(tok.Value), tok.Col);
            case TokenKind.Imag:
                Advance();
                return new Expr.LiteralExpr(Complex.Imag(tok.Value), tok.Col);
            case TokenKind.Ident:
                Token ident = Advance();
                return Peek().Kind == TokenKind.LParen
                    ? ParseCall(ident)
                    : new Expr.ConstExpr(ident.Text, ident.Col);
            case TokenKind.LParen:
                Token open = Advance();
                Expr inner = ParseExpr();
                Token close = Peek();
                if (close.Kind != TokenKind.RParen)
                {
                    throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
                }
                Advance();
                return inner;
            case TokenKind.RParen:
                throw new CalcException("unexpected ')'", tok.Col);
            default:
                throw new CalcException("expected expression", tok.Col);
        }
    }

    private Expr ParseCall(Token ident)
    {
        Token open = Advance();
        var args = new List<Expr>();
        if (Peek().Kind != TokenKind.RParen)
        {
            args.Add(ParseExpr());
            while (Peek().Kind == TokenKind.Comma)
            {
                Advance();
                args.Add(ParseExpr());
            }
        }
        Token close = Peek();
        if (close.Kind != TokenKind.RParen)
        {
            throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
        }
        Advance();
        return new Expr.CallExpr(ident.Text, args, ident.Col);
    }

    private Token Peek() => _tokens[_idx];
    private Token Advance() => _tokens[_idx++];
}
