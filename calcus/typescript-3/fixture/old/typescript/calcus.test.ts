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
  assert.throws(() => formatReal(Number.NaN), CalcError);
});

test("precedence and fmod", () => {
  assert.equal(evaluate("\t 1.0E+2 - .5 \r\n"), 99.5);
  assert.equal(evaluate("--+3"), 3);
  assert.equal(evaluate("-7 % 3"), -1);
  assert.equal(evaluate("7 % -3"), 1);
  assert.equal(evaluate("(((42)))"), 42);
  assert.equal(evaluate("10 / 2 * 3"), 15);
});

test("span diagnostics and UTF-8 byte columns", () => {
  const cases: ReadonlyArray<readonly [string, number]> = [
    ["", 1],
    ["   ", 4],
    [".", 1],
    ["1e", 1],
    ["1e+", 1],
    ["1 2", 3],
    ["1 + )", 5],
    ["(1 + 2", 7],
    ["1 + @", 5],
    ["1 +", 4],
    ["1 + é", 5],
  ];
  for (const [expr, col] of cases) {
    assert.throws(
      () => evaluate(expr),
      (err: unknown) =>
        err instanceof CalcError &&
        err.col === col &&
        err.formatDiagnostic().includes(`col ${col}`),
      expr,
    );
  }
  assert.equal(new CalcError("boom").formatDiagnostic(), "error: boom");

  const lexer = new Lexer("éx");
  assert.equal(lexer.advanceChar(), "é");
  assert.equal(lexer.byteCol, 3);

  assert.throws(() => evaluate("1e309"), CalcError);
  assert.throws(() => evaluate("5 / 0"), CalcError);
  assert.throws(() => evaluate("5 % 0"), CalcError);
});

test("cli edge cases", () => {
  assert.deepEqual(capture(["-2.5", "+", "5"]), {
    code: 0,
    out: "2.5\n",
    err: "",
  });
  assert.equal(capture(["--foo", "--", "1"]).code, 2);
  assert.equal(capture(["--bogus"]).code, 2);
  assert.equal(capture(["--"]).code, 2);
  const errRes = capture(["1", "+", "*", "2"]);
  assert.equal(errRes.code, 1);
  assert.match(errRes.err, /^error\[col 5\]:/);
});
