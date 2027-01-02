package calcus;

import java.util.List;

/**
 * Sealed AST hierarchy representing parsed `calcus` expressions.
 */
public sealed interface Expr permits
    Expr.NumberExpr,
    Expr.ConstExpr,
    Expr.UnaryExpr,
    Expr.BinaryExpr,
    Expr.CallExpr {

    record NumberExpr(Complex value) implements Expr {}

    record ConstExpr(String name, int col) implements Expr {}

    record UnaryExpr(char op, Expr operand, int col) implements Expr {}

    record BinaryExpr(char op, Expr left, Expr right, int col) implements Expr {}

    record CallExpr(String name, List<Expr> args, int col) implements Expr {}
}
