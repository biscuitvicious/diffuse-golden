package calcus;

/**
 * Complementary unit tests for Stage 4 calcus (Java).
 */
public final class CalcusTest {
    private static int passed = 0;

    private static void assertEq(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
        passed++;
    }

    private static void assertErr(Runnable fn, String needle, String label) {
        try {
            fn.run();
        } catch (Main.CalcException e) {
            String formatted = e.format();
            if (!formatted.contains(needle)) {
                throw new AssertionError(
                    label + ": expected error containing '" + needle + "', got '" + formatted + "'"
                );
            }
            passed++;
            return;
        }
        throw new AssertionError(label + ": expected CalcException containing '" + needle + "'");
    }

    public static void main(String[] args) {
        assertEq("0", Main.formatReal(0.0, 9), "exact zero");
        assertEq("0", Main.formatReal(-0.0, 9), "negative zero");
        assertEq("0", Main.formatReal(5e-13, 9), "snap small positive");
        assertEq("0", Main.formatReal(-1e-6, 4), "fixed rounding to -0");
        assertEq("1e12", Main.formatReal(1e12, 9), "scientific large");
        assertEq("2.5e-7", Main.formatReal(2.5e-7, 9), "scientific small");
        assertEq("10000000000", Main.formatReal(1e10, 0), "no decimal point");
        assertErr(() -> Main.formatReal(Double.POSITIVE_INFINITY, 9), "error: result is not finite", "format INF");
        assertErr(() -> Main.formatReal(Double.NaN, 9), "error: result is not finite", "format NaN");
        assertErr(() -> Main.formatComplex(new Main.Complex(1.0, Double.POSITIVE_INFINITY), 9), "error: result is not finite", "format complex INF");

        assertEq("i", Main.formatComplex(Main.Complex.imag(1.0), 9), "unit imag");
        assertEq("-i", Main.formatComplex(Main.Complex.imag(-1.0), 9), "neg unit imag");
        assertEq("2.5i", Main.formatComplex(Main.Complex.imag(2.5), 9), "scaled imag");
        assertEq("1 + i", Main.formatComplex(new Main.Complex(1.0, 1.0), 9), "mixed +i");
        assertEq("1 - 3i", Main.formatComplex(new Main.Complex(1.0, -3.0), 9), "mixed -3i");
        assertEq("0.2 + 0.4i", Main.formatComplex(Main.evaluate("1 / (1 - 2i)"), 9), "smith div |c|<|d|");
        assertEq("0.3 - 0.1i", Main.formatComplex(Main.evaluate("1 / (3 + i)"), 9), "smith div |c|>=|d|");
        assertEq("0", Main.formatComplex(Main.evaluate("sqrt(0)"), 9), "sqrt(0)");
        assertEq("1 - 2i", Main.formatComplex(Main.evaluate("sqrt(-3 - 4i)"), 9), "sqrt lower half-plane");
        assertEq("2i", Main.formatComplex(Main.evaluate("sqrt(-4)"), 9), "sqrt(-4)");
        assertEq("0", Main.formatComplex(Main.evaluate("0 ^ 3"), 9), "0^3");
        assertEq("0.207879576", Main.formatComplex(Main.evaluate("i ^ i"), 9), "i^i");
        assertEq("0", Main.formatComplex(Main.evaluate("log10(1)"), 9), "log10(1)");
        assertEq("1", Main.formatComplex(Main.evaluate("exp(0)"), 9), "exp(0)");
        assertEq("1.5", Main.formatComplex(Main.evaluate("7.5 % 3"), 9), "float modulo");
        assertEq("1", Main.formatComplex(Main.evaluate("im(1 + 2.5e0i) - 1.5"), 9), "scientific imag literal");

        assertErr(() -> Main.evaluate("."), "error[col 1]: invalid number literal", "lone dot");
        assertErr(() -> Main.evaluate("1 @"), "error[col 3]: unexpected character", "bad char span");
        assertErr(() -> Main.evaluate("1 2"), "error[col 3]: unexpected trailing token", "trailing number");
        assertErr(() -> Main.evaluate("(1 + 2"), "error[col 1]: expected closing ')'", "unclosed paren");
        assertErr(() -> Main.evaluate("sqrt(1"), "error[col 5]: expected closing ')'", "unclosed call");
        assertErr(() -> Main.evaluate("1 + * 2"), "error[col 5]: unexpected token", "unexpected op span");
        assertErr(() -> Main.evaluate(""), "error[col 1]: unexpected end of expression", "empty expression");
        assertErr(() -> Main.evaluate("10 / 0"), "error[col 4]: division by zero", "div zero span");
        assertErr(() -> Main.evaluate("10 % 0"), "error[col 4]: modulo by zero", "mod zero span");
        assertErr(() -> Main.evaluate("foo"), "error[col 1]: unknown identifier 'foo'", "unknown constant");
        assertErr(() -> Main.evaluate("sqrt(1, 2)"), "expects 1 argument", "unary arity");
        assertErr(() -> Main.evaluate("min(1)"), "expects 2 argument", "binary arity");
        assertErr(() -> Main.evaluate("ln(0)"), "logarithm of zero", "ln(0)");
        assertErr(() -> Main.evaluate("log10(0)"), "logarithm of zero", "log10(0)");
        assertErr(() -> Main.evaluate("0 ^ -1"), "zero raised to non-positive", "0^-1");
        assertErr(() -> Main.evaluate("0 ^ i"), "zero raised to non-positive or imaginary", "0^i");
        assertErr(() -> Main.evaluate("ceil(i)"), "ceil requires real operand", "ceil(i)");
        assertErr(() -> Main.evaluate("round(i)"), "round requires real operand", "round(i)");
        assertErr(() -> Main.evaluate("min(i, 1)"), "min requires real operand", "min(i,1)");
        assertErr(() -> Main.evaluate("max(1, i)"), "max requires real operand", "max(1,i)");
        assertErr(() -> Main.evaluate("1e309 + 1e309"), "error: result is not finite", "overflow");

        assertEq(2, Main.run(new String[0]), "missing arg exits 2");
        assertEq(1, Main.run(new String[] {"1 + @"}), "invalid char exits 1");
        assertEq(0, Main.run(new String[] {"--", "-2 + 5"}), "double dash exits 0");

        System.out.println("ok (" + passed + " assertions)");
    }
}
