#nullable enable

namespace Calcus;

public abstract record CliCommand
{
    public sealed record Help : CliCommand;
    public sealed record Version : CliCommand;
    public sealed record Eval(string Expr, AngleMode Mode, int Precision, bool Json) : CliCommand;
}

public static class Cli
{
    public const string Version = "0.5.0";
    public const int MinPrecision = 0;
    public const int MaxPrecision = 15;

    public static readonly string HelpText = $"""
        calcus {Version} — command-line complex arithmetic calculator

        USAGE:
            calcus [OPTIONS] [--] <EXPR>...

        OPTIONS:
            --deg                Use degrees for trigonometric functions
            --rad                Use radians for trigonometric functions (default)
            --precision <N>      Fractional precision in {MinPrecision}..{MaxPrecision} (default {Formatter.DefaultPrecision})
            --json               Emit RFC-8259 JSON result object
            -h, --help           Show this help text and exit
            -V, --version        Show version information and exit
        """;

    public static CliCommand Parse(string[] args)
    {
        AngleMode mode = AngleMode.Rad;
        int precision = Formatter.DefaultPrecision;
        bool json = false;
        bool endOfFlags = false;
        var exprParts = new List<string>();

        for (int i = 0; i < args.Length; i++)
        {
            string arg = args[i];
            if (endOfFlags)
            {
                exprParts.Add(arg);
                continue;
            }
            switch (arg)
            {
                case "--": endOfFlags = true; break;
                case "-h":
                case "--help": return new CliCommand.Help();
                case "-V":
                case "--version": return new CliCommand.Version();
                case "--deg": mode = AngleMode.Deg; break;
                case "--rad": mode = AngleMode.Rad; break;
                case "--json": json = true; break;
                case "--precision":
                    if (i + 1 >= args.Length)
                    {
                        throw new CliException("missing value for --precision");
                    }
                    precision = ParsePrecision(args[++i]);
                    break;
                default:
                    if (arg.StartsWith("--precision=", StringComparison.Ordinal))
                    {
                        precision = ParsePrecision(arg["--precision=".Length..]);
                    }
                    else if (arg.StartsWith('-') && arg.Length > 1)
                    {
                        throw new CliException($"unknown flag '{arg}'");
                    }
                    else
                    {
                        exprParts.Add(arg);
                    }
                    break;
            }
        }

        if (exprParts.Count == 0)
        {
            throw new CliException("missing expression; run 'calcus --help' for usage");
        }
        return new CliCommand.Eval(string.Join(" ", exprParts), mode, precision, json);
    }

    private static int ParsePrecision(string raw)
    {
        if (!int.TryParse(raw, out int value))
        {
            throw new CliException($"invalid precision '{raw}' (expected integer in {MinPrecision}..{MaxPrecision})");
        }
        if (value is < MinPrecision or > MaxPrecision)
        {
            throw new CliException($"precision {value} out of range ({MinPrecision}..{MaxPrecision})");
        }
        return value;
    }
}
