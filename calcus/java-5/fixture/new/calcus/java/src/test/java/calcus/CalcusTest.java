package calcus;

/**
 * Complementary unit tests for Stage 5 calcus (Java).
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
        } catch (CalcException e) {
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
        assertEq("0", Formatter.formatReal(0.0, 9), "exact zero");
        assertEq("0", Formatter.formatReal(-0.0, 9), "negative zero");
        assertEq("0", Formatter.formatReal(5e-13, 9), "snap small positive");
        assertEq("0", Formatter.formatReal(-1e-6, 4), "fixed rounding to -0");
        assertEq("1e12", Formatter.formatReal(1e12, 9), "scientific large");
        assertEq("2.5e-7", Formatter.formatReal(2.5e-7, 9), "scientific small");
        assertEq("10000000000", Formatter.formatReal(1e10, 0), "no decimal point");
        assertErr(() -> Formatter.formatReal(Double.POSITIVE_INFINITY, 9), "error: result is not finite", "format INF");
        assertErr(() -> Formatter.formatReal(Double.NaN, 9), "error: result is not finite", "format NaN");
        assertErr(() -> Formatter.formatComplex(new Complex(1.0, Double.POSITIVE_INFINITY), 9), "error: result is not finite", "format complex INF");

        assertEq(
            "{\"expr\":\"\\\"1\\\"\\\\\\b\\f\\n\\r\\t\\u0001\",\"real\":1,\"imag\":0,\"formatted\":\"1\"}",
            Formatter.formatJson("\"1\"\\\b\f\n\r\t\u0001", Complex.real(1.0), 9),
            "json control escapes"
        );

        assertEq("i", Formatter.formatComplex(Complex.imag(1.0), 9), "unit imag");
        assertEq("-i", Formatter.formatComplex(Complex.imag(-1.0), 9), "neg unit imag");
        assertEq("2.5i", Formatter.formatComplex(Complex.imag(2.5), 9), "scaled imag");
        assertEq("1 + i", Formatter.formatComplex(new Complex(1.0, 1.0), 9), "mixed +i");
        assertEq("1 - 3i", Formatter.formatComplex(new Complex(1.0, -3.0), 9), "mixed -3i");
        assertEq("0.2 + 0.4i", Formatter.formatComplex(Evaluator.evaluate("1 / (1 - 2i)", false), 9), "smith div |c|<|d|");
        assertEq("0.3 - 0.1i", Formatter.formatComplex(Evaluator.evaluate("1 / (3 + i)", false), 9), "smith div |c|>=|d|");
        assertEq("0", Formatter.formatComplex(Evaluator.evaluate("sqrt(0)", false), 9), "sqrt(0)");
        assertEq("1 - 2i", Formatter.formatComplex(Evaluator.evaluate("sqrt(-3 - 4i)", false), 9), "sqrt lower half-plane");
        assertEq("2i", Formatter.formatComplex(Evaluator.evaluate("sqrt(-4)", false), 9), "sqrt(-4)");
        assertEq("0", Formatter.formatComplex(Evaluator.evaluate("0 ^ 3", false), 9), "0^3");
        assertEq("0.207879576", Formatter.formatComplex(Evaluator.evaluate("i ^ i", false), 9), "i^i");
        assertEq("0", Formatter.formatComplex(Evaluator.evaluate("log10(1)", false), 9), "log10(1)");
        assertEq("1", Formatter.formatComplex(Evaluator.evaluate("exp(0)", false), 9), "exp(0)");
        assertEq("1.5", Formatter.formatComplex(Evaluator.evaluate("7.5 % 3", false), 9), "float modulo");
        assertEq("1", Formatter.formatComplex(Evaluator.evaluate("im(1 + 2.5e0i) - 1.5", false), 9), "scientific imag literal");

        assertEq("1.570796327 - 1.316957897i", Formatter.formatComplex(Evaluator.evaluate("asin(2)", false), 9), "complex asin");
        assertEq("1.316957897i", Formatter.formatComplex(Evaluator.evaluate("acos(2)", false), 9), "complex acos");
        assertEq("1.017221968 + 0.402359478i", Formatter.formatComplex(Evaluator.evaluate("atan(1 + i)", false), 9), "complex atan");
        assertEq("1.175201194i", Formatter.formatComplex(Evaluator.evaluate("sin(i)", false), 9), "complex sin");
        assertEq("1.543080635", Formatter.formatComplex(Evaluator.evaluate("cos(i)", false), 9), "complex cos");
        assertEq("0.761594156i", Formatter.formatComplex(Evaluator.evaluate("tan(i)", false), 9), "complex tan");
        assertEq("0.841470985i", Formatter.formatComplex(Evaluator.evaluate("sinh(i)", false), 9), "complex sinh");
        assertEq("0.540302306", Formatter.formatComplex(Evaluator.evaluate("cosh(i)", false), 9), "complex cosh");
        assertEq("1.557407725i", Formatter.formatComplex(Evaluator.evaluate("tanh(i)", false), 9), "complex tanh");
        assertEq("0.761594156", Formatter.formatComplex(Evaluator.evaluate("tanh(1)", false), 9), "real tanh");
        assertEq("0.785398163", Formatter.formatComplex(Evaluator.evaluate("atan(1)", false), 9), "real atan");
        assertEq("0", Formatter.formatComplex(Evaluator.evaluate("acos(1)", false), 9), "real acos");
        assertEq("1.175201194i", Formatter.formatComplex(Evaluator.evaluate("sin(i)", true), 9), "deg leaves complex sin unchanged");
        assertEq("180", Formatter.formatComplex(Evaluator.evaluate("arg(-1)", true), 9), "deg scales arg");
        assertEq("90", Formatter.formatComplex(Evaluator.evaluate("acos(0)", true), 9), "deg scales acos");
        assertEq("1.316957897i", Formatter.formatComplex(Evaluator.evaluate("acos(2)", true), 9), "deg leaves complex acos unchanged");

        assertErr(() -> Evaluator.evaluate(".", false), "error[col 1]: invalid number literal", "lone dot");
        assertErr(() -> Evaluator.evaluate("1 @", false), "error[col 3]: unexpected character", "bad char span");
        assertErr(() -> Evaluator.evaluate("1 2", false), "error[col 3]: unexpected trailing token", "trailing number");
        assertErr(() -> Evaluator.evaluate("(1 + 2", false), "error[col 1]: expected closing ')'", "unclosed paren");
        assertErr(() -> Evaluator.evaluate("sqrt(1", false), "error[col 5]: expected closing ')'", "unclosed call");
        assertErr(() -> Evaluator.evaluate("1 + * 2", false), "error[col 5]: unexpected token", "unexpected op span");
        assertErr(() -> Evaluator.evaluate("", false), "error[col 1]: unexpected end of expression", "empty expression");
        assertErr(() -> Evaluator.evaluate("10 / 0", false), "error[col 4]: division by zero", "div zero span");
        assertErr(() -> Evaluator.evaluate("10 % 0", false), "error[col 4]: modulo by zero", "mod zero span");
        assertErr(() -> Evaluator.evaluate("foo", false), "error[col 1]: unknown identifier 'foo'", "unknown constant");
        assertErr(() -> Evaluator.evaluate("sqrt(1, 2)", false), "expects 1 argument", "unary arity");
        assertErr(() -> Evaluator.evaluate("min(1)", false), "expects 2 arguments", "binary arity");
        assertErr(() -> Evaluator.evaluate("ln(0)", false), "logarithm of zero", "ln(0)");
        assertErr(() -> Evaluator.evaluate("log10(0)", false), "logarithm of zero", "log10(0)");
        assertErr(() -> Evaluator.evaluate("0 ^ -1", false), "zero raised to non-positive", "0^-1");
        assertErr(() -> Evaluator.evaluate("0 ^ i", false), "zero raised to non-positive or imaginary", "0^i");
        assertErr(() -> Evaluator.evaluate("ceil(i)", false), "ceil requires real operand", "ceil(i)");
        assertErr(() -> Evaluator.evaluate("round(i)", false), "round requires real operand", "round(i)");
        assertErr(() -> Evaluator.evaluate("min(i, 1)", false), "min requires real operand", "min(i,1)");
        assertErr(() -> Evaluator.evaluate("max(1, i)", false), "max requires real operand", "max(1,i)");
        assertErr(() -> Evaluator.evaluate("atan(i)", false), "logarithm of zero", "atan(i) pole");
        assertErr(() -> Evaluator.evaluate("1e309 + 1e309", false), "error: result is not finite", "overflow");

        assertEq(2, Cli.run(new String[0]), "missing arg exits 2");
        assertEq(2, Cli.run(new String[] {"--precision"}), "missing precision exits 2");
        assertEq(2, Cli.run(new String[] {"--precision", "abc", "1"}), "non-numeric precision exits 2");
        assertEq(2, Cli.run(new String[] {"--bogus", "1"}), "unknown flag exits 2");
        assertEq(1, Cli.run(new String[] {"1 + @"}), "invalid char exits 1");
        assertEq(0, Cli.run(new String[] {"-2", "+", "5"}), "leading negative without --");
        assertEq(0, Cli.run(new String[] {"--", "-2 + 5"}), "double dash exits 0");
        assertEq(0, Cli.run(new String[] {"-h"}), "short help exits 0");
        assertEq(0, Cli.run(new String[] {"-V"}), "short version exits 0");
        assertEq(0, Cli.run(new String[] {"--json", "--precision", "2", "3 + 4i"}), "json with precision exits 0");

        System.out.println("ok (" + passed + " assertions)");
    }
}
