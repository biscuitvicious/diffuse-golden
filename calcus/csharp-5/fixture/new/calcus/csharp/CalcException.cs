#nullable enable

namespace Calcus;

/// <summary>
/// Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
/// </summary>
public sealed class CalcException : Exception
{
    public int? Col { get; init; }

    public CalcException(string message, int? col = null) : base(message)
    {
        Col = col;
    }

    public string Format() => Col is int c ? $"error[col {c}]: {Message}" : $"error: {Message}";
}

/// <summary>
/// Signals a command-line usage or flag validation error (exit code 2).
/// </summary>
public sealed class CliException(string message) : Exception(message);
