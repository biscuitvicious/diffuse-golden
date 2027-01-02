#nullable enable

namespace Calcus;

public static class Program
{
    public static int Main(string[] args)
    {
        CliCommand cmd;
        try
        {
            cmd = Cli.Parse(args);
        }
        catch (CliException ex)
        {
            Console.Error.WriteLine($"error: {ex.Message}");
            return 2;
        }

        switch (cmd)
        {
            case CliCommand.Help:
                Console.WriteLine(Cli.HelpText);
                return 0;
            case CliCommand.Version:
                Console.WriteLine($"calcus {Cli.Version}");
                return 0;
            case CliCommand.Eval eval:
                try
                {
                    Complex value = Evaluator.Evaluate(eval.Expr, eval.Mode);
                    string output = eval.Json
                        ? Formatter.FormatJson(eval.Expr, value, eval.Precision)
                        : Formatter.FormatComplex(value, eval.Precision);
                    Console.WriteLine(output);
                    return 0;
                }
                catch (CalcException ex)
                {
                    Console.Error.WriteLine(ex.Format());
                    return 1;
                }
            default:
                return 2;
        }
    }
}
