### Diff Summary

**8 files changed**: **-0** deletions, **+403** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/csharp/.gitignore` | `added, +32B` | -0 | +4 |
| `calcus/csharp/Calcus.csproj` | `added, +475B` | -0 | +15 |
| `calcus/csharp/Makefile` | `added, +0.8kB` | -0 | +23 |
| `calcus/csharp/Program.cs` | `added, +8kB` | -0 | +270 |
| `calcus/csharp/README.md` | `added, +266B` | -0 | +12 |
| `calcus/csharp/calcus` | `added, +132B` | -0 | +4 |
| `calcus/csharp/tests/Calcus.Tests.csproj` | `added, +469B` | -0 | +14 |
| `calcus/csharp/tests/CalcusTests.cs` | `added, +2.2kB` | -0 | +61 |

<details open>
<summary><b>calcus/csharp/.gitignore</b> <code>(added, +32B: -0 +4)</code></summary>

```diff
@@ -1,0 +1,4 @@
+bin/
+obj/
+tests/bin/
+tests/obj/
```

</details>

<details open>
<summary><b>calcus/csharp/Calcus.csproj</b> <code>(added, +475B: -0 +15)</code></summary>

```diff
@@ -1,0 +1,15 @@
+<Project Sdk="Microsoft.NET.Sdk">
+  <PropertyGroup>
+    <OutputType>Exe</OutputType>
+    <TargetFramework>net10.0</TargetFramework>
+    <AssemblyName>calcus</AssemblyName>
+    <RootNamespace>Calcus</RootNamespace>
+    <Nullable>enable</Nullable>
+    <ImplicitUsings>enable</ImplicitUsings>
+    <TreatWarningsAsErrors>true</TreatWarningsAsErrors>
+  </PropertyGroup>
+  <ItemGroup>
+    <Compile Remove="tests/**/*.cs" />
+    <None Remove="tests/**" />
+  </ItemGroup>
+</Project>
```

</details>

<details open>
<summary><b>calcus/csharp/Makefile</b> <code>(added, +0.8kB: -0 +23)</code></summary>

```diff
@@ -1,0 +1,23 @@
+DOTNET ?= dotnet
+PYTHON ?= python3
+SCRIPT := ./calcus
+ENV := DOTNET_CLI_TELEMETRY_OPTOUT=1 DOTNET_NOLOGO=1
+
+.PHONY: all build unit acceptance test clean
+
+all: build
+
+build:
+	@if [ -f obj/project.assets.json ]; then $(ENV) $(DOTNET) build Calcus.csproj --nologo --no-restore -v quiet; else $(ENV) $(DOTNET) build Calcus.csproj --nologo -v quiet; fi
+	@if [ -f tests/obj/project.assets.json ]; then $(ENV) $(DOTNET) build tests/Calcus.Tests.csproj --nologo --no-restore -v quiet; else $(ENV) $(DOTNET) build tests/Calcus.Tests.csproj --nologo -v quiet; fi
+
+unit: build
+	$(ENV) $(DOTNET) tests/bin/Debug/net10.0/Calcus.Tests.dll
+
+acceptance: build
+	$(PYTHON) ../harness/run_acceptance.py --stage 1 -- $(SCRIPT)
+
+test: unit acceptance
+
+clean:
+	rm -rf bin obj tests/bin tests/obj
```

</details>

<details open>
<summary><b>calcus/csharp/Program.cs</b> <code>(added, +8kB: -0 +270)</code></summary>

```diff
@@ -1,0 +1,270 @@
+#nullable enable
+
+using System.Globalization;
+using System.Text;
+
+namespace Calcus;
+
+/// <summary>
+/// Exception carrying an optional 1-based byte column for syntax, lexical, or runtime diagnostics.
+/// </summary>
+public sealed class CalcException : Exception
+{
+    public int? Col { get; }
+
+    public CalcException(string message, int? col = null) : base(message)
+    {
+        Col = col;
+    }
+
+    public string Format() => Col is int c ? $"error[col {c}]: {Message}" : $"error: {Message}";
+}
+
+public enum TokenKind
+{
+    Number,
+    Plus,
+    Minus,
+    Eof,
+}
+
+public readonly record struct Token(TokenKind Kind, double Value, int Col);
+
+internal sealed class Lexer
+{
+    private readonly byte[] _bytes;
+    private int _pos;
+
+    public Lexer(string input) => _bytes = Encoding.UTF8.GetBytes(input);
+
+    public List<Token> Tokenize()
+    {
+        var tokens = new List<Token>();
+        while (_pos < _bytes.Length)
+        {
+            byte b = _bytes[_pos];
+            switch (b)
+            {
+                case (byte)' ':
+                case (byte)'\t':
+                case (byte)'\n':
+                case (byte)'\r':
+                    _pos++;
+                    break;
+                case (byte)'+':
+                    tokens.Add(new Token(TokenKind.Plus, 0.0, _pos + 1));
+                    _pos++;
+                    break;
+                case (byte)'-':
+                    tokens.Add(new Token(TokenKind.Minus, 0.0, _pos + 1));
+                    _pos++;
+                    break;
+                default:
+                    if (IsAsciiDigit(b) || b == (byte)'.')
+                    {
+                        tokens.Add(ReadNumber());
+                    }
+                    else
+                    {
+                        throw new CalcException($"unexpected character '{DescribeByte(b)}'", _pos + 1);
+                    }
+                    break;
+            }
+        }
+        tokens.Add(new Token(TokenKind.Eof, 0.0, _bytes.Length + 1));
+        return tokens;
+    }
+
+    private Token ReadNumber()
+    {
+        int start = _pos;
+        bool sawDigit = false;
+        while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
+        {
+            sawDigit = true;
+            _pos++;
+        }
+        if (_pos < _bytes.Length && _bytes[_pos] == (byte)'.')
+        {
+            _pos++;
+            while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
+            {
+                sawDigit = true;
+                _pos++;
+            }
+        }
+        if (!sawDigit)
+        {
+            throw new CalcException("invalid number literal", start + 1);
+        }
+        if (_pos < _bytes.Length && (_bytes[_pos] == (byte)'e' || _bytes[_pos] == (byte)'E'))
+        {
+            int expStart = _pos++;
+            if (_pos < _bytes.Length && (_bytes[_pos] == (byte)'+' || _bytes[_pos] == (byte)'-'))
+            {
+                _pos++;
+            }
+            int digitsStart = _pos;
+            while (_pos < _bytes.Length && IsAsciiDigit(_bytes[_pos]))
+            {
+                _pos++;
+            }
+            if (_pos == digitsStart)
+            {
+                throw new CalcException("invalid exponent in number literal", expStart + 1);
+            }
+        }
+        string raw = Encoding.UTF8.GetString(_bytes, start, _pos - start);
+        if (!double.TryParse(raw, NumberStyles.Float, CultureInfo.InvariantCulture, out double value))
+        {
+            throw new CalcException("invalid number literal", start + 1);
+        }
+        if (!double.IsFinite(value))
+        {
+            throw new CalcException("number literal out of range", start + 1);
+        }
+        return new Token(TokenKind.Number, value, start + 1);
+    }
+
+    private static bool IsAsciiDigit(byte b) => b is >= (byte)'0' and <= (byte)'9';
+
+    private static string DescribeByte(byte b) => b is >= 0x20 and <= 0x7E
+        ? ((char)b).ToString()
+        : $"0x{b:x2}";
+}
+
+internal sealed class Parser
+{
+    private readonly List<Token> _tokens;
+    private int _idx;
+
+    public Parser(List<Token> tokens) => _tokens = tokens;
+
+    public double ParseExpression()
+    {
+        double result = ParseExpr();
+        Token tok = Peek();
+        if (tok.Kind != TokenKind.Eof)
+        {
+            throw new CalcException("unexpected trailing token", tok.Col);
+        }
+        return result;
+    }
+
+    private double ParseExpr()
+    {
+        double acc = ParseUnary();
+        while (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
+        {
+            Token op = Advance();
+            double rhs = ParseUnary();
+            acc = op.Kind == TokenKind.Plus ? acc + rhs : acc - rhs;
+            if (!double.IsFinite(acc))
+            {
+                throw new CalcException("non-finite result", op.Col);
+            }
+        }
+        return acc;
+    }
+
+    private double ParseUnary()
+    {
+        if (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
+        {
+            Token op = Advance();
+            double val = ParseUnary();
+            return op.Kind == TokenKind.Minus ? -val : val;
+        }
+        Token tok = Peek();
+        if (tok.Kind == TokenKind.Number)
+        {
+            Advance();
+            return tok.Value;
+        }
+        throw new CalcException("expected expression", tok.Col);
+    }
+
+    private Token Peek() => _tokens[_idx];
+    private Token Advance() => _tokens[_idx++];
+}
+
+public static class Program
+{
+    private const double ZeroSnap = 1e-12;
+    private const double FixedMin = 1e-6;
+    private const double FixedMax = 1e12;
+    private const int DefaultPrecision = 9;
+
+    public static double Evaluate(string expr)
+    {
+        double value = new Parser(new Lexer(expr).Tokenize()).ParseExpression();
+        if (!double.IsFinite(value))
+        {
+            throw new CalcException("non-finite result", 1);
+        }
+        return value;
+    }
+
+    public static double SnapZero(double x) => Math.Abs(x) < ZeroSnap ? 0.0 : x;
+
+    public static string FormatReal(double raw, int precision = DefaultPrecision)
+    {
+        if (!double.IsFinite(raw))
+        {
+            throw new CalcException("non-finite result");
+        }
+        double x = SnapZero(raw);
+        if (x == 0.0)
+        {
+            return "0";
+        }
+        double mag = Math.Abs(x);
+        if (mag >= FixedMin && mag < FixedMax)
+        {
+            decimal dec = Math.Round((decimal)x, precision, MidpointRounding.AwayFromZero);
+            string s = dec.ToString($"F{precision}", CultureInfo.InvariantCulture);
+            if (s.Contains('.'))
+            {
+                s = s.TrimEnd('0').TrimEnd('.');
+            }
+            return s == "-0" ? "0" : s;
+        }
+        string formatted = x.ToString($"e{precision}", CultureInfo.InvariantCulture);
+        int eIdx = formatted.IndexOf('e');
+        string mantissa = formatted[..eIdx];
+        if (mantissa.Contains('.'))
+        {
+            mantissa = mantissa.TrimEnd('0').TrimEnd('.');
+        }
+        string expRaw = formatted[(eIdx + 1)..];
+        string expSign = expRaw.StartsWith('-') ? "-" : "";
+        string expDigits = expRaw.TrimStart('+', '-').TrimStart('0');
+        if (expDigits.Length == 0)
+        {
+            expDigits = "0";
+        }
+        string result = $"{mantissa}e{expSign}{expDigits}";
+        return result == "-0e0" ? "0" : result;
+    }
+
+    public static int Main(string[] args)
+    {
+        var exprArgs = args.Length > 0 && args[0] == "--" ? args[1..] : args;
+        if (exprArgs.Length == 0)
+        {
+            Console.Error.WriteLine("usage: calcus [--] <EXPR>...");
+            return 2;
+        }
+        string expr = string.Join(" ", exprArgs);
+        try
+        {
+            Console.WriteLine(FormatReal(Evaluate(expr)));
+            return 0;
+        }
+        catch (CalcException ex)
+        {
+            Console.Error.WriteLine(ex.Format());
+            return 1;
+        }
+    }
+}
```

</details>

<details open>
<summary><b>calcus/csharp/README.md</b> <code>(added, +266B: -0 +12)</code></summary>

```diff
@@ -1,0 +1,12 @@
+# calcus — C# 14 (.NET 10)
+
+Zero-dependency C# implementation of `calcus` built with the .NET 10 SDK (`Calcus.csproj`) and tested with a standalone console runner (`tests/Calcus.Tests.csproj`).
+
+## Targets
+
+```sh
+make build
+make unit
+make acceptance
+make test
+```
```

</details>

<details open>
<summary><b>calcus/csharp/calcus</b> <code>(added, +132B: -0 +4)</code></summary>

```diff
@@ -1,0 +1,4 @@
+#!/usr/bin/env bash
+set -euo pipefail
+DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
+exec "$DIR/bin/Debug/net10.0/calcus" "$@"
```

</details>

<details open>
<summary><b>calcus/csharp/tests/Calcus.Tests.csproj</b> <code>(added, +469B: -0 +14)</code></summary>

```diff
@@ -1,0 +1,14 @@
+<Project Sdk="Microsoft.NET.Sdk">
+  <PropertyGroup>
+    <OutputType>Exe</OutputType>
+    <TargetFramework>net10.0</TargetFramework>
+    <AssemblyName>Calcus.Tests</AssemblyName>
+    <RootNamespace>Calcus.Tests</RootNamespace>
+    <Nullable>enable</Nullable>
+    <ImplicitUsings>enable</ImplicitUsings>
+    <TreatWarningsAsErrors>true</TreatWarningsAsErrors>
+  </PropertyGroup>
+  <ItemGroup>
+    <ProjectReference Include="../Calcus.csproj" />
+  </ItemGroup>
+</Project>
```

</details>

<details open>
<summary><b>calcus/csharp/tests/CalcusTests.cs</b> <code>(added, +2.2kB: -0 +61)</code></summary>

```diff
@@ -1,0 +1,61 @@
+using Calcus;
+
+namespace Calcus.Tests;
+
+internal static class CalcusTests
+{
+    private static int _passed;
+
+    private static void AssertEq(string expected, string actual, string label)
+    {
+        if (expected != actual)
+        {
+            throw new InvalidOperationException($"{label}: expected <{expected}>, got <{actual}>");
+        }
+        _passed++;
+    }
+
+    private static void AssertClose(double expected, double actual, string label)
+    {
+        if (Math.Abs(expected - actual) > 1e-9)
+        {
+            throw new InvalidOperationException($"{label}: expected {expected}, got {actual}");
+        }
+        _passed++;
+    }
+
+    private static void AssertFails(string expr, string expectedSubstr, string label)
+    {
+        try
+        {
+            double v = Program.Evaluate(expr);
+            throw new InvalidOperationException($"{label}: expected failure for '{expr}', got {v}");
+        }
+        catch (CalcException ex)
+        {
+            string msg = ex.Format();
+            if (!msg.Contains(expectedSubstr, StringComparison.Ordinal))
+            {
+                throw new InvalidOperationException($"{label}: expected '{expectedSubstr}' in '{msg}'");
+            }
+            _passed++;
+        }
+    }
+
+    public static void Main()
+    {
+        AssertClose(3.0, Program.Evaluate("1 + 2"), "basic add");
+        AssertClose(7.0, Program.Evaluate("10 - 3"), "basic sub");
+        AssertClose(9.0, Program.Evaluate("10 - 3 - 2 + 4"), "left assoc chain");
+        AssertClose(1.0, Program.Evaluate(".5 + 1.25 - 0.75"), "leading dot");
+        AssertClose(1250.0, Program.Evaluate("1e3 + 2.5e2"), "scientific add");
+        AssertClose(5.0, Program.Evaluate("-5 + +8 - -2"), "unary ops");
+        AssertClose(0.0, Program.Evaluate("-0"), "neg zero");
+        AssertEq("0", Program.FormatReal(-0.0), "format neg zero");
+        AssertEq("1e12", Program.FormatReal(1e12), "format sci large");
+        AssertEq("2.5e-7", Program.FormatReal(2.5e-7), "format sci small");
+        AssertFails("1 + @", "unexpected character", "bad char");
+        AssertFails("1 +", "expected expression", "trailing op");
+        Console.WriteLine($"calcus csharp unit tests: {_passed} passed");
+    }
+}
```

</details>
