package calcus

/*
 * Stage 5 AST representation.
 * /* Nested block comment verified by diffuse-syntax. */
 */
sealed interface Expr {
    val col: Int

    data class Literal(val value: Complex, override val col: Int) : Expr
    data class ConstRef(val name: String, override val col: Int) : Expr
    data class UnaryOp(val op: TokenKind, val operand: Expr, override val col: Int) : Expr
    data class BinaryOp(val op: TokenKind, val left: Expr, val right: Expr, override val col: Int) : Expr
    data class Call(val name: String, val args: List<Expr>, override val col: Int) : Expr
}
