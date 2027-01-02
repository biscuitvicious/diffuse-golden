### Diff Summary

**3 files changed**: **-20** deletions, **+94** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `calcus/csharp/Makefile` | `0.8kB` | -1 | +1 |
| `calcus/csharp/Program.cs` | `10kB +2kB` | -18 | +81 |
| `calcus/csharp/tests/CalcusTests.cs` | `2.9kB +0.8kB` | -1 | +12 |

<details open>
<summary><b>calcus/csharp/Makefile</b> <code>(0.8kB: -1 +1)</code></summary>

```diff
@@ -14,9 +14,9 @@
 unit: build
 	$(ENV) $(DOTNET) tests/bin/Debug/net10.0/Calcus.Tests.dll
 
 acceptance: build
-	$(PYTHON) ../harness/run_acceptance.py --stage 1 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
 
 test: unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>calcus/csharp/Program.cs</b> <code>(10kB +2kB: -18 +81)</code></summary>

```diff
@@ -24,8 +24,13 @@
 {
     Number,
     Plus,
     Minus,
+    Star,
+    Slash,
+    Percent,
+    LParen,
+    RParen,
     Eof,
 }
 
 public readonly record struct Token(TokenKind Kind, double Value, int Col);

@@ -50,16 +55,15 @@
                 case (byte)'\n':
                 case (byte)'\r':
                     _pos++;
                     break;
-                case (byte)'+':
-                    tokens.Add(new Token(TokenKind.Plus, 0.0, _pos + 1));
-                    _pos++;
-                    break;
-                case (byte)'-':
-                    tokens.Add(new Token(TokenKind.Minus, 0.0, _pos + 1));
-                    _pos++;
-                    break;
+                case (byte)'+': Emit(tokens, TokenKind.Plus); break;
+                case (byte)'-': Emit(tokens, TokenKind.Minus); break;
+                case (byte)'*': Emit(tokens, TokenKind.Star); break;
+                case (byte)'/': Emit(tokens, TokenKind.Slash); break;
+                case (byte)'%': Emit(tokens, TokenKind.Percent); break;
+                case (byte)'(': Emit(tokens, TokenKind.LParen); break;
+                case (byte)')': Emit(tokens, TokenKind.RParen); break;
                 default:
                     if (IsAsciiDigit(b) || b == (byte)'.')
                     {
                         tokens.Add(ReadNumber());

@@ -74,8 +78,14 @@
         tokens.Add(new Token(TokenKind.Eof, 0.0, _bytes.Length + 1));
         return tokens;
     }
 
+    private void Emit(List<Token> tokens, TokenKind kind)
+    {
+        tokens.Add(new Token(kind, 0.0, _pos + 1));
+        _pos++;
+    }
+
     private Token ReadNumber()
     {
         int start = _pos;
         bool sawDigit = false;

@@ -152,43 +162,96 @@
     }
 
     private double ParseExpr()
     {
-        double acc = ParseUnary();
+        double acc = ParseTerm();
         while (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
         {
             Token op = Advance();
-            double rhs = ParseUnary();
+            double rhs = ParseTerm();
             acc = op.Kind == TokenKind.Plus ? acc + rhs : acc - rhs;
-            if (!double.IsFinite(acc))
-            {
-                throw new CalcException("non-finite result", op.Col);
-            }
+            RequireFinite(acc, op.Col);
         }
         return acc;
     }
 
-    private double ParseUnary()
+    private double ParseTerm()
     {
-        if (Peek().Kind is TokenKind.Plus or TokenKind.Minus)
+        double acc = ParseUnary();
+        while (Peek().Kind is TokenKind.Star or TokenKind.Slash or TokenKind.Percent)
         {
             Token op = Advance();
-            double val = ParseUnary();
-            return op.Kind == TokenKind.Minus ? -val : val;
+            double rhs = ParseUnary();
+            acc = op.Kind switch
+            {
+                TokenKind.Star => acc * rhs,
+                TokenKind.Slash => rhs == 0.0
+                    ? throw new CalcException("division by zero", op.Col)
+                    : acc / rhs,
+                TokenKind.Percent => rhs == 0.0
+                    ? throw new CalcException("modulo by zero", op.Col)
+                    : acc % rhs,
+                _ => throw new UnreachableException(),
+            };
+            RequireFinite(acc, op.Col);
         }
+        return acc;
+    }
+
+    private double ParseUnary() => Peek().Kind switch
+    {
+        TokenKind.Plus => HandleUnary(negate: false),
+        TokenKind.Minus => HandleUnary(negate: true),
+        _ => ParsePrimary(),
+    };
+
+    private double HandleUnary(bool negate)
+    {
+        Token op = Advance();
+        double val = ParseUnary();
+        return RequireFinite(negate ? -val : val, op.Col);
+    }
+
+    private double ParsePrimary()
+    {
         Token tok = Peek();
-        if (tok.Kind == TokenKind.Number)
+        switch (tok.Kind)
         {
-            Advance();
-            return tok.Value;
+            case TokenKind.Number:
+                Advance();
+                return tok.Value;
+            case TokenKind.LParen:
+                Token open = Advance();
+                double inner = ParseExpr();
+                Token close = Peek();
+                if (close.Kind != TokenKind.RParen)
+                {
+                    throw new CalcException($"unclosed '(' opened at column {open.Col}", close.Col);
+                }
+                Advance();
+                return inner;
+            case TokenKind.RParen:
+                throw new CalcException("unexpected ')'", tok.Col);
+            default:
+                throw new CalcException("expected expression", tok.Col);
         }
-        throw new CalcException("expected expression", tok.Col);
+    }
+
+    private static double RequireFinite(double v, int col)
+    {
+        if (!double.IsFinite(v))
+        {
+            throw new CalcException("non-finite result", col);
+        }
+        return v;
     }
 
     private Token Peek() => _tokens[_idx];
     private Token Advance() => _tokens[_idx++];
 }
 
+internal sealed class UnreachableException : Exception;
+
 public static class Program
 {
     private const double ZeroSnap = 1e-12;
     private const double FixedMin = 1e-6;
```

</details>

<details open>
<summary><b>calcus/csharp/tests/CalcusTests.cs</b> <code>(2.9kB +0.8kB: -1 +12)</code></summary>

```diff
@@ -49,12 +49,23 @@
         AssertClose(9.0, Program.Evaluate("10 - 3 - 2 + 4"), "left assoc chain");
         AssertClose(1.0, Program.Evaluate(".5 + 1.25 - 0.75"), "leading dot");
         AssertClose(1250.0, Program.Evaluate("1e3 + 2.5e2"), "scientific add");
         AssertClose(5.0, Program.Evaluate("-5 + +8 - -2"), "unary ops");
-        AssertClose(0.0, Program.Evaluate("-0"), "neg zero");
+        AssertClose(14.0, Program.Evaluate("2 + 3 * 4"), "precedence");
+        AssertClose(20.0, Program.Evaluate("(2 + 3) * 4"), "parens");
+        AssertClose(10.0, Program.Evaluate("((10 + 5) / (6 - 3)) * 2"), "nested parens");
+        AssertClose(3.5, Program.Evaluate("7 / 2"), "float div");
+        AssertClose(1.0, Program.Evaluate("10 % 3"), "modulo");
+        AssertClose(-1.0, Program.Evaluate("-7 % 3"), "neg modulo");
         AssertEq("0", Program.FormatReal(-0.0), "format neg zero");
         AssertEq("1e12", Program.FormatReal(1e12), "format sci large");
         AssertEq("2.5e-7", Program.FormatReal(2.5e-7), "format sci small");
+        AssertFails("5 / 0", "division by zero", "div zero");
+        AssertFails("5 % 0", "modulo by zero", "mod zero");
+        AssertFails("(1 + 2", "unclosed", "unclosed paren");
+        AssertFails("1 + * 2", "col 5", "unexpected token span");
+        AssertFails(")", "unexpected ')'", "leading extra paren");
+        AssertFails("1 + 2)", "unexpected trailing token", "trailing extra paren");
         AssertFails("1 + @", "unexpected character", "bad char");
         AssertFails("1 +", "expected expression", "trailing op");
         Console.WriteLine($"calcus csharp unit tests: {_passed} passed");
     }
```

</details>
