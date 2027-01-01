import assert from "node:assert/strict";
import { test } from "node:test";

import {
  CalcError,
  Complex,
  Lexer,
  evaluate,
  formatComplex,
  formatReal,
  main,
} from "./calcus.ts";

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

test("formatComplex branches", () => {
  assert.equal(formatComplex(new Complex(-0, -0)), "0");
  assert.equal(formatComplex(new Complex(5e-13, -5e-13)), "0");
  assert.equal(formatComplex(new Complex(0, 1)), "i");
  assert.equal(formatComplex(new Complex(0, -1)), "-i");
  assert.equal(formatComplex(new Complex(0, 2.5)), "2.5i");
  assert.equal(formatComplex(new Complex(0, -2.5)), "-2.5i");
  assert.equal(formatComplex(new Complex(1, 1)), "1 + i");
  assert.equal(formatComplex(new Complex(1, -1)), "1 - i");
  assert.equal(formatComplex(new Complex(3, -4)), "3 - 4i");
  assert.equal(formatReal(1e-6), "0.000001");
  assert.equal(formatReal(1e12), "1e12");
  assert.equal(formatReal(-2.5e-7), "-2.5e-7");
  assert.equal(formatReal(1.5, 0), "2");
  assert.throws(() => formatReal(Number.POSITIVE_INFINITY), CalcError);
  assert.throws(() => formatComplex(new Complex(Number.NaN, 0)), CalcError);
});

test("complex math and branch cuts", () => {
  assert.equal(formatComplex(evaluate("(1 + 2i) / (1 - i)")), "-0.5 + 1.5i");
  assert.equal(formatComplex(evaluate("(3 + 4i) / 2i")), "2 - 1.5i");
  assert.equal(formatComplex(evaluate("sqrt(-1)")), "i");
  assert.equal(formatComplex(evaluate("sqrt(4)")), "2");
  assert.equal(formatComplex(evaluate("sqrt(-2i)")), "1 - i");
  assert.equal(formatComplex(evaluate("arg(-1)")), "3.141592654");
  assert.equal(formatComplex(evaluate("ln(-1)")), "3.141592654i");
  assert.equal(formatComplex(evaluate("log10(100)")), "2");
  assert.equal(formatComplex(evaluate("0 ^ 2")), "0");
  assert.equal(formatComplex(evaluate("(-2) ^ 3")), "-8");
  assert.equal(formatComplex(evaluate("(-2) ^ 0.5")), "1.414213562i");
  assert.equal(formatComplex(evaluate("round(-1.5)")), "-2");
  assert.equal(formatComplex(evaluate("round(1.5)")), "2");
  assert.equal(formatComplex(evaluate("-7 % 3")), "-1");
  assert.equal(formatComplex(evaluate("2.5i + .5i")), "3i");
  assert.equal(formatComplex(evaluate("1e2i")), "100i");
  assert.equal(formatComplex(evaluate("\t 1.0E+2 - .5 \r\n")), "99.5");
  assert.equal(formatComplex(evaluate("--+3")), "3");
});

test("complex and syntax errors", () => {
  for (const expr of [
    "",
    "   ",
    ".",
    "1e",
    "1e+",
    "1info",
    "1 2",
    "1 + )",
    "(1 + 2",
    "1 + @",
    "1 +",
    "1e309",
    "1e309i",
    "5 / (0 + 0i)",
    "5 % 0",
    "0 ^ -1",
    "0 ^ i",
    "10 ^ 400",
    "ln(0)",
    "log10(0)",
    "exp(1000)",
    "ceil(i)",
    "round(i)",
    "min(i, 1)",
    "max(1, i)",
    "sqrt()",
    "min(1)",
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
