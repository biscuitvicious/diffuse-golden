package calcus

const val VERSION: String = "0.5.0"
const val MIN_PRECISION: Int = 0
const val MAX_PRECISION: Int = 15

sealed interface CliCommand {
    data object Help : CliCommand
    data object Version : CliCommand
    data class Eval(
        val expr: String,
        val angleMode: AngleMode,
        val precision: Int,
        val json: Boolean,
    ) : CliCommand
}

object Cli {
    val HELP_TEXT: String = """
        calcus $VERSION — command-line complex arithmetic calculator

        USAGE:
            calcus [OPTIONS] [--] <EXPR>...

        OPTIONS:
            --deg                Use degrees for trigonometric functions
            --rad                Use radians for trigonometric functions (default)
            --precision <N>      Fractional precision in $MIN_PRECISION..$MAX_PRECISION (default $DEFAULT_PRECISION)
            --json               Emit RFC-8259 JSON result object
            -h, --help           Show this help text and exit
            -V, --version        Show version information and exit
    """.trimIndent()

    @JvmStatic
    fun parse(args: Array<String>): CliCommand {
        var angleMode = AngleMode.RAD
        var precision = DEFAULT_PRECISION
        var json = false
        var endOfFlags = false
        val exprParts = mutableListOf<String>()

        var i = 0
        while (i < args.size) {
            val arg = args[i]
            if (endOfFlags) {
                exprParts.add(arg)
                i++
                continue
            }
            when {
                arg == "--" -> endOfFlags = true
                arg == "-h" || arg == "--help" -> return CliCommand.Help
                arg == "-V" || arg == "--version" -> return CliCommand.Version
                arg == "--deg" -> angleMode = AngleMode.DEG
                arg == "--rad" -> angleMode = AngleMode.RAD
                arg == "--json" -> json = true
                arg == "--precision" -> {
                    if (i + 1 >= args.size) {
                        throw CliException("missing value for --precision")
                    }
                    precision = parsePrecision(args[++i])
                }
                arg.startsWith("--precision=") -> {
                    precision = parsePrecision(arg.removePrefix("--precision="))
                }
                arg.startsWith("-") && arg.length > 1 -> {
                    throw CliException("unknown flag '$arg'")
                }
                else -> exprParts.add(arg)
            }
            i++
        }

        if (exprParts.isEmpty()) {
            throw CliException("missing expression; run 'calcus --help' for usage")
        }
        return CliCommand.Eval(
            expr = exprParts.joinToString(" "),
            angleMode = angleMode,
            precision = precision,
            json = json,
        )
    }

    private fun parsePrecision(raw: String): Int {
        val value = raw.toIntOrNull()
            ?: throw CliException("invalid precision '$raw' (expected integer in $MIN_PRECISION..$MAX_PRECISION)")
        if (value !in MIN_PRECISION..MAX_PRECISION) {
            throw CliException("precision $value out of range ($MIN_PRECISION..$MAX_PRECISION)")
        }
        return value
    }
}
