package calcus

/**
 * Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
 */
class CalcException(message: String, @get:JvmName("column") val col: Int? = null) : RuntimeException(message) {
    /** Formats this error according to the calcus CLI diagnostic contract. */
    fun format(): String = col?.let { "error[col $it]: $message" } ?: "error: $message"
}

/**
 * Signals a command-line usage or flag validation error (exit code 2).
 */
class CliException(message: String) : RuntimeException(message)
