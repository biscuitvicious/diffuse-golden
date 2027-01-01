/**
 * Complementary unit tests for calcus Stage 3 (uncovered internal branches).
 */

import assert from "node:assert/strict";
import { Writable } from "node:stream";
import { describe, it } from "node:test";

import {
  CalcError,
  byteColumn,
  evalExpression,
  evaluate,
  formatReal,
  main,
  requireFinite,
  snapZero,
  tokenize,
} from "./calcus.js";

function captureIo() {
  let out = "";
  let err = "";
  const stdout = new Writable({
    write(chunk, _enc, cb) {
      out += chunk.toString();
      cb();
    },
  });
  const stderr = new Writable({
    write(chunk, _enc, cb) {
      err += chunk.toString();
      cb();
    },
  });
  return {
    stdout,
    stderr,
    get out() {
      return out;
    },
    get err() {
      return err;
    },
  };
}

describe("stage 3 AST, power, constants, and builtins", () => {
  it("computes UTF-8 byte columns and lexical errors", () => {
    assert.equal(byteColumn("1 + é", 4), 5);
    assert.throws(() => [...tokenize("1e999")], /out of range/);
    assert.throws(() => evalExpression("1 + é"), (e) => {
      return e instanceof CalcError && e.col === 5;
    });
  });

  it("evaluates unary vs power precedence and round half away from zero", () => {
    assert.equal(evalExpression("-2^2"), -4);
    assert.equal(evalExpression("(-2)^2"), 4);
    assert.equal(evalExpression("2^3^2"), 512);
    assert.equal(evalExpression("0^0"), 1);
    assert.equal(evalExpression("0^5"), 0);
    assert.equal(evalExpression("round(-0.5)"), -1);
    assert.equal(evalExpression("round(0.5)"), 1);
    assert.equal(evalExpression("pow(-2, 3)"), -8);
  });

  it("validates arity, domain, identifiers, and malformed AST nodes", () => {
    assert.throws(() => evalExpression("1 / 0"), /division by zero/);
    assert.throws(() => evalExpression("5 % 0"), /modulo by zero/);
    assert.throws(() => evalExpression("0^-2"), /negative power/);
    assert.throws(() => evalExpression("(-2)^0.5"), /non-integer exponent/);
    assert.throws(() => evalExpression("sqrt(-1)"), /negative number/);
    assert.throws(() => evalExpression("ln(0)"), /ln domain error/);
    assert.throws(() => evalExpression("log10(-3)"), /log10 domain error/);
    assert.throws(() => evalExpression("foo"), /unknown identifier/);
    assert.throws(() => evalExpression("bar(1)"), /unknown function/);
    assert.throws(() => evalExpression("sqrt()"), /expects 1 argument/);
    assert.throws(() => evalExpression("()"), /empty parentheses/);
    assert.throws(() => evalExpression("min(1, 2"), /expected '\)'/);
    assert.throws(() => evalExpression("1 2"), /unexpected token/);
    assert.throws(() => evalExpression("+"), /expected expression/);
    assert.throws(
      () =>
        evaluate({
          kind: "binary",
          op: "?",
          left: { kind: "number", value: 1, col: 1 },
          right: { kind: "number", value: 2, col: 3 },
          col: 2,
        }),
      /unsupported operator/,
    );
    assert.throws(() => evaluate({ kind: "bogus", col: 1 }), /invalid AST/);
  });

  it("formats numbers and handles CLI exit codes", () => {
    assert.equal(Object.is(snapZero(-0), 0), true);
    assert.equal(formatReal(1e12), "1e12");
    assert.equal(formatReal(2.5e-7), "2.5e-7");
    assert.equal(formatReal(-0.000001, 2), "0");
    assert.throws(() => requireFinite(Infinity), CalcError);

    const missing = captureIo();
    assert.equal(main([], missing), 2);
    const unknown = captureIo();
    assert.equal(main(["--bogus"], unknown), 2);
    const ok = captureIo();
    assert.equal(main(["tau", "/", "2"], ok), 0);
    assert.equal(ok.out, "3.141592654\n");
    const bad = captureIo();
    assert.equal(main(["sqrt(-1)"], bad), 1);
    assert.match(bad.err, /error\[col 1\]/);
  });
});
