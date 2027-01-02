package calcus;

/**
 * Exception raised for lexical, syntax, arity, domain, or arithmetic errors.
 */
public final class CalcException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final Integer col;

    public CalcException(String message) {
        this(message, null);
    }

    public CalcException(String message, Integer col) {
        super(message);
        this.col = col;
    }

    /**
     * Format this exception using canonical `calcus` diagnostic syntax.
     *
     * @return Formatted diagnostic line without trailing newline.
     */
    public String format() {
        return col != null
            ? "error[col " + col + "]: " + getMessage()
            : "error: " + getMessage();
    }
}
