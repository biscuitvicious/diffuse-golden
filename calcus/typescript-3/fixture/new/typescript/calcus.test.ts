import assert from "node:assert/strict";
import { test } from "node:test";

import { CalcError, Lexer, evaluate, formatReal, main } from "./calcus.ts";

function capture(argv: readonly string[]): {
  code: number;
  out: string;
  err: string;
} {
  let out = "";
  let err = "";
  const code = main(argv, {
    stdout: (t) => {
      out += t;
    },
    stderr: (t) => {
      err += t;
    },
  });
  return { code, out, err };
}

test("formatReal boundaries", () => {
  assert.equal(formatReal(-0), "0");
  assert.equal(formatReal(5e-13), "0");
  assert.equal(formatReal(1e-6), "0.000001");
  assert.equal(formatReal(1e12), "1e12");
  assert.equal(formatReal(-2.5e-7), "-2.5e-7");
  assert.equal(formatReal(1.5, 0), "2");
  assert.throws(() => formatReal(Number.POSITIVE_INFINITY), CalcError);
});

test("precedence, AST, and round half away from zero", () => {
  assert.equal(evaluate("\t 1.0E+2 - .5 \r\n"), 99.5);
  assert.equal(evaluate("--+3"), 3);
  assert.equal(evaluate("-7 % 3"), -1);
  assert.equal(evaluate("2 ^ -3"), 0.125);
  assert.equal(evaluate("0 ^ 3"), 0);
  assert.equal(evaluate("(-2) ^ 3"), -8);
  assert.equal(evaluate("round(0.5)"), 1);
  assert.equal(evaluate("round(1.5)"), 2);
  assert.equal(evaluate("round(-0.5)"), -1);
  assert.equal(evaluate("round(-1.5)"), -2);
  assert.equal(evaluate("round(2.4)"), 2);
  assert.equal(evaluate("round(-2.4)"), -2);
});

test("domain, syntax, and arity errors", () => {
  for (const expr of [
    "",
    "   ",
    ".",
    "1e",
    "1e+",
    "1 2",
    "1 + )",
    "(1 + 2",
    "1 + @",
    "1 +",
    "1e309",
    "5 / 0",
    "5 % 0",
    "0 ^ -1",
    "(-2) ^ 0.5",
    "10 ^ 400",
    "sqrt(-1)",
    "ln(0)",
    "ln(-2)",
    "log10(0)",
    "log10(-5)",
    "exp(1000)",
    "sqrt()",
    "sqrt(1, 2)",
    "min(1)",
    "min(1, 2, 3)",
    "min(1, )",
    "min(1 2)",
    "unknown_const",
    "unknown_fn(1)",
  ]) {
    assert.throws(() => evaluate(expr), CalcError, expr);
  }
  assert.equal(new CalcError("boom").formatDiagnostic(), "error: boom");
  const lexer = new Lexer("éx");
  assert.equal(lexer.advanceChar(), "é");
  assert.equal(lexer.byteCol, 3);
});

test("cli edge cases", () => {
  assert.deepEqual(capture(["-2.5", "+", "5"]), {
    code: 0,
    out: "2.5\n",
    err: "",
  });
  for (const argv of [["--foo", "--", "1"], ["--bogus"], ["--"]]) {
    assert.equal(capture(argv).code, 2);
  }
  const errRes = capture(["1", "+", "*", "2"]);
  assert.equal(errRes.code, 1);
  assert.match(errRes.err, /^error\[col 5\]:/);
});
