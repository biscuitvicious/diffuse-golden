package calcus;

/**
 * Complementary unit tests for Stage 3 calcus (Java).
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

        assertEq(3.5, Main.evaluate(" \t 1.25\r\n + 2.25 "), "whitespace");
        assertEq(1.5, Main.evaluate("1e0 + .5"), "exponent and leading dot");
        assertEq(-2.0, Main.evaluate("--2 - +4"), "stacked unary signs");
        assertEq(1.5, Main.evaluate("7.5 % 3"), "float modulo");
        assertEq(0.125, Main.evaluate("2 ^ -3"), "signed exponent");
        assertEq(-8.0, Main.evaluate("(-2) ^ 3"), "negative base integer exp");
        assertEq(0.0, Main.evaluate("log10(1)"), "log10(1)");
        assertEq(1.0, Main.evaluate("exp(0)"), "exp(0)");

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
        assertErr(() -> Main.evaluate("sqrt()"), "expects 1 argument", "zero-arg call");
        assertErr(() -> Main.evaluate("sqrt(1, 2)"), "expects 1 argument", "unary arity");
        assertErr(() -> Main.evaluate("log10(0)"), "log10 domain error", "log10 zero");
        assertErr(() -> Main.evaluate("0 ^ -1"), "zero to negative power", "zero neg pow");
        assertErr(() -> Main.evaluate("(-2) ^ 0.5"), "negative base with non-integer exponent", "neg frac pow");
        assertErr(() -> Main.evaluate("1e309 + 1e309"), "error: result is not finite", "overflow");

        assertEq(2, Main.run(new String[0]), "missing arg exits 2");
        assertEq(1, Main.run(new String[] {"1 + @"}), "invalid char exits 1");
        assertEq(0, Main.run(new String[] {"--", "-2 + 5"}), "double dash exits 0");

        System.out.println("ok (" + passed + " assertions)");
    }
}
