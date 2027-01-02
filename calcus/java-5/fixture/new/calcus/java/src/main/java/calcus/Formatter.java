package calcus;

import java.util.Locale;

/**
 * Canonical real, complex, and RFC 8259 JSON formatting routines.
 */
public final class Formatter {
    public static final int DEFAULT_PRECISION = 9;

    private Formatter() {}

    public static double snapZero(double value) {
        return Math.abs(value) < Complex.ZERO_EPSILON ? 0.0 : value;
    }

    private static String trimFraction(String text) {
        int dot = text.indexOf('.');
        if (dot < 0) {
            return text;
        }
        int end = text.length();
        while (end > dot + 1 && text.charAt(end - 1) == '0') {
            end--;
        }
        if (end == dot + 1) {
            end = dot;
        }
        return text.substring(0, end);
    }

    public static String formatReal(double value, int precision) {
        if (!Double.isFinite(value)) {
            throw new CalcException("result is not finite");
        }
        double snapped = snapZero(value);
        if (snapped == 0.0) {
            return "0";
        }
        double abs = Math.abs(snapped);
        if (abs >= 1e-6 && abs < 1e12) {
            String out = trimFraction(String.format(Locale.ROOT, "%." + precision + "f", snapped));
            return (out.equals("-0") || out.isEmpty()) ? "0" : out;
        }
        String sci = String.format(Locale.ROOT, "%." + precision + "e", snapped);
        int eIdx = sci.indexOf('e');
        String mantissa = trimFraction(sci.substring(0, eIdx));
        String exp = sci.substring(eIdx + 1);
        String sign = "";
        if (exp.startsWith("-")) {
            sign = "-";
            exp = exp.substring(1);
        } else if (exp.startsWith("+")) {
            exp = exp.substring(1);
        }
        int nz = 0;
        while (nz < exp.length() && exp.charAt(nz) == '0') {
            nz++;
        }
        exp = nz == exp.length() ? "0" : exp.substring(nz);
        return mantissa + "e" + sign + exp;
    }

    public static String formatComplex(Complex value, int precision) {
        if (!value.isFinite()) {
            throw new CalcException("result is not finite");
        }
        double re = snapZero(value.re());
        double im = snapZero(value.im());
        if (im == 0.0) {
            return formatReal(re, precision);
        }
        if (re == 0.0) {
            if (Math.abs(im - 1.0) < Complex.ZERO_EPSILON) {
                return "i";
            }
            if (Math.abs(im + 1.0) < Complex.ZERO_EPSILON) {
                return "-i";
            }
            return formatReal(im, precision) + "i";
        }
        String sign = im > 0.0 ? "+" : "-";
        double absIm = Math.abs(im);
        String mag = Math.abs(absIm - 1.0) < Complex.ZERO_EPSILON ? "i" : formatReal(absIm, precision) + "i";
        return formatReal(re, precision) + " " + sign + " " + mag;
    }

    public static String escapeJson(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        sb.append(String.format(Locale.ROOT, "\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
                }
            }
        }
        return sb.toString();
    }

    public static String formatJson(String expr, Complex value, int precision) {
        return "{\"expr\":\"" + escapeJson(expr)
            + "\",\"real\":" + formatReal(value.re(), precision)
            + ",\"imag\":" + formatReal(value.im(), precision)
            + ",\"formatted\":\"" + escapeJson(formatComplex(value, precision))
            + "\"}";
    }
}
