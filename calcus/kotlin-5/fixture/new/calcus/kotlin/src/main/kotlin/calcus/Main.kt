@file:JvmName("Main")

package calcus

import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val cmd = try {
        Cli.parse(args)
    } catch (e: CliException) {
        System.err.println("error: ${e.message}")
        exitProcess(2)
    }

    when (cmd) {
        CliCommand.Help -> println(Cli.HELP_TEXT)
        CliCommand.Version -> println("calcus $VERSION")
        is CliCommand.Eval -> try {
            val value = evaluate(cmd.expr, cmd.angleMode)
            val output = if (cmd.json) {
                formatJson(cmd.expr, value, cmd.precision)
            } else {
                formatComplex(value, cmd.precision)
            }
            println(output)
        } catch (e: CalcException) {
            System.err.println(e.format())
            exitProcess(1)
        }
    }
}
