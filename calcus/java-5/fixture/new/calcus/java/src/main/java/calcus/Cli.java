package calcus;

import java.util.ArrayList;
import java.util.List;

/**
 * Command-line option parsing and dispatch for `calcus`.
 */
public final class Cli {
    public static final String VERSION = "1.0.0";

    private static final String USAGE = """
        usage: calcus [OPTIONS] [--] <EXPR>...

        options:
          --deg              Use degrees for real trig inputs and inverse trig outputs
          --precision <N>    Decimal precision in 0..=15 (default: 9)
          --json             Emit a single-line JSON result object
          --help, -h         Print this help message and exit
          --version, -V      Print version information and exit
        """;

    private Cli() {}

    public static int run(String[] args) {
        boolean deg = false;
        boolean json = false;
        int precision = Formatter.DEFAULT_PRECISION;
        boolean endOfOptions = false;
        List<String> exprParts = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (!endOfOptions && arg.equals("--")) {
                endOfOptions = true;
                continue;
            }
            if (!endOfOptions && isFlag(arg)) {
                if (arg.equals("--help") || arg.equals("-h")) {
                    System.out.print(USAGE);
                    return 0;
                }
                if (arg.equals("--version") || arg.equals("-V")) {
                    System.out.println("calcus " + VERSION);
                    return 0;
                }
                if (arg.equals("--deg")) {
                    deg = true;
                    continue;
                }
                if (arg.equals("--json")) {
                    json = true;
                    continue;
                }
                if (arg.equals("--precision")) {
                    if (i + 1 >= args.length) {
                        System.err.println("error: --precision requires an integer in 0..=15");
                        return 2;
                    }
                    Integer parsed = parsePrecision(args[++i]);
                    if (parsed == null) {
                        System.err.println("error: invalid precision value (expected integer in 0..=15)");
                        return 2;
                    }
                    precision = parsed;
                    continue;
                }
                System.err.println("error: unknown option '" + arg + "'");
                return 2;
            }
            exprParts.add(arg);
        }

        if (exprParts.isEmpty()) {
            System.err.print(USAGE);
            return 2;
        }

        String expr = String.join(" ", exprParts);
        try {
            Complex value = Evaluator.evaluate(expr, deg);
            String out = json
                ? Formatter.formatJson(expr, value, precision)
                : Formatter.formatComplex(value, precision);
            System.out.println(out);
            return 0;
        } catch (CalcException e) {
            System.err.println(e.format());
            return 1;
        }
    }

    private static boolean isFlag(String arg) {
        if (!arg.startsWith("-") || arg.equals("-")) {
            return false;
        }
        char second = arg.charAt(1);
        return !Character.isDigit(second) && second != '.';
    }

    private static Integer parsePrecision(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        for (int i = 0; i < raw.length(); i++) {
            if (!Character.isDigit(raw.charAt(i))) {
                return null;
            }
        }
        try {
            int n = Integer.parseInt(raw);
            return (n >= 0 && n <= 15) ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
