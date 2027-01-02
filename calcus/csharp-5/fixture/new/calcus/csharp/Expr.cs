#nullable enable

namespace Calcus;

/// <summary>
/// Stage 5 expression AST node hierarchy.
/// </summary>
public abstract record Expr(int Col)
{
    public sealed record LiteralExpr(Complex Value, int Col) : Expr(Col);
    public sealed record ConstExpr(string Name, int Col) : Expr(Col);
    public sealed record UnaryExpr(TokenKind Op, Expr Operand, int Col) : Expr(Col);
    public sealed record BinaryExpr(TokenKind Op, Expr Left, Expr Right, int Col) : Expr(Col);
    public sealed record CallExpr(string Name, List<Expr> Args, int Col) : Expr(Col);
}
