package calcus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tree-walking evaluator with complex arithmetic and a builtin dispatch table.
 */
public final class Evaluator {
    private static final double DEG_TO_RAD = Math.PI / 180.0;
    private static final double RAD_TO_DEG = 180.0 / Math.PI;

    @FunctionalInterface
    private interface Builtin {
        Complex invoke(String name, List<Complex> args, int col);
    }

    @FunctionalInterface
    private interface UnaryOp {
        Complex apply(Complex z, int col);
    }

    @FunctionalInterface
    private interface BinaryOp {
        Complex apply(Complex a, Complex b, int col);
    }

    private final boolean deg;
    private final Map<String, Builtin> builtins;

    public Evaluator(boolean deg) {
        this.deg = deg;
        this.builtins = Map.ofEntries(
            Map.entry("sqrt", unary((z, col) -> z.sqrt())),
            Map.entry("abs", unary((z, col) -> Complex.real(z.modulus()))),
            Map.entry("conj", unary((z, col) -> z.conj())),
            Map.entry("re", unary((z, col) -> Complex.real(z.re()))),
            Map.entry("im", unary((z, col) -> Complex.real(z.im()))),
            Map.entry("arg", unary((z, col) -> Complex.real(scaleAngleOut(z.arg())))),
            Map.entry("exp", unary((z, col) -> z.exp())),
            Map.entry("ln", unary(Complex::ln)),
            Map.entry("log10", unary(Complex::log10)),
            Map.entry("floor", unary((z, col) -> Complex.real(Math.floor(z.requireReal("floor", col))))),
            Map.entry("ceil", unary((z, col) -> Complex.real(Math.ceil(z.requireReal("ceil", col))))),
            Map.entry("round", unary((z, col) -> {
                double x = z.requireReal("round", col);
                return Complex.real(Math.copySign(Math.floor(Math.abs(x) + 0.5), x));
            })),
            Map.entry("sin", unary((z, col) -> scaleAngleIn(z).sin())),
            Map.entry("cos", unary((z, col) -> scaleAngleIn(z).cos())),
            Map.entry("tan", unary((z, col) -> scaleAngleIn(z).tan(col))),
            Map.entry("asin", unary((z, col) -> scaleComplexAngleOut(z.asin(col)))),
            Map.entry("acos", unary((z, col) -> scaleComplexAngleOut(z.acos(col)))),
            Map.entry("atan", unary((z, col) -> scaleComplexAngleOut(z.atan(col)))),
            Map.entry("sinh", unary((z, col) -> z.sinh())),
            Map.entry("cosh", unary((z, col) -> z.cosh())),
            Map.entry("tanh", unary(Complex::tanh)),
            Map.entry("min", binary((a, b, col) -> Complex.real(Math.min(
                a.requireReal("min", col), b.requireReal("min", col)
            )))),
            Map.entry("max", binary((a, b, col) -> Complex.real(Math.max(
                a.requireReal("max", col), b.requireReal("max", col)
            )))),
            Map.entry("pow", binary(Complex::pow)),
            Map.entry("atan2", binary((y, x, col) -> Complex.real(
                scaleAngleOut(Math.atan2(y.requireReal("atan2", col), x.requireReal("atan2", col)))
            )))
        );
    }

    public static Complex evaluate(String input, boolean deg) {
        Expr ast = new Parser(Lexer.tokenize(input)).parse();
        Complex result = new Evaluator(deg).eval(ast);
        if (!result.isFinite()) {
            throw new CalcException("result is not finite");
        }
        return result;
    }

    public Complex eval(Expr node) {
        return switch (node) {
            case Expr.NumberExpr n -> n.value();
            case Expr.ConstExpr c -> switch (c.name()) {
                case "pi" -> Complex.real(Math.PI);
                case "e" -> Complex.real(Math.E);
                case "tau" -> Complex.real(Math.PI * 2.0);
                case "i" -> Complex.imag(1.0);
                default -> throw new CalcException("unknown identifier '" + c.name() + "'", c.col());
            };
            case Expr.UnaryExpr u -> u.op() == '-' ? eval(u.operand()).neg() : eval(u.operand());
            case Expr.BinaryExpr b -> evalBinary(b);
            case Expr.CallExpr call -> evalCall(call);
        };
    }

    private Complex evalBinary(Expr.BinaryExpr b) {
        Complex left = eval(b.left());
        Complex right = eval(b.right());
        return switch (b.op()) {
            case '+' -> left.add(right);
            case '-' -> left.sub(right);
            case '*' -> left.mul(right);
            case '/' -> left.div(right, b.col());
            case '%' -> {
                double l = left.requireReal("operator '%'", b.col());
                double r = right.requireReal("operator '%'", b.col());
                if (r == 0.0) {
                    throw new CalcException("modulo by zero", b.col());
                }
                yield Complex.real(l % r);
            }
            case '^' -> left.pow(right, b.col());
            default -> throw new CalcException("unknown operator '" + b.op() + "'", b.col());
        };
    }

    private Complex evalCall(Expr.CallExpr call) {
        List<Complex> args = new ArrayList<>(call.args().size());
        for (Expr arg : call.args()) {
            args.add(eval(arg));
        }
        Builtin fn = builtins.get(call.name());
        if (fn == null) {
            throw new CalcException(
                "unknown function '" + call.name() + "' (called with " + args.size() + " arg(s))",
                call.col()
            );
        }
        return fn.invoke(call.name(), args, call.col());
    }

    private static Builtin unary(UnaryOp op) {
        return (name, args, col) -> {
            if (args.size() != 1) {
                throw new CalcException("function '" + name + "' expects 1 argument", col);
            }
            return op.apply(args.get(0), col);
        };
    }

    private static Builtin binary(BinaryOp op) {
        return (name, args, col) -> {
            if (args.size() != 2) {
                throw new CalcException("function '" + name + "' expects 2 arguments", col);
            }
            return op.apply(args.get(0), args.get(1), col);
        };
    }

    private Complex scaleAngleIn(Complex angle) {
        return (deg && angle.isReal()) ? Complex.real(angle.re() * DEG_TO_RAD) : angle;
    }

    private double scaleAngleOut(double radians) {
        return deg ? radians * RAD_TO_DEG : radians;
    }

    private Complex scaleComplexAngleOut(Complex radians) {
        return (deg && radians.isReal()) ? Complex.real(radians.re() * RAD_TO_DEG) : radians;
    }
}
