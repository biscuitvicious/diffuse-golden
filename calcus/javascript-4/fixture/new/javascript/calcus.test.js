/**
 * Complementary unit tests for calcus Stage 4 (uncovered internal branches).
 */

import assert from "node:assert/strict";
import { Writable } from "node:stream";
import { describe, it } from "node:test";

import {
  CalcError,
  Complex,
  byteColumn,
  evalExpression,
  evaluate,
  formatComplex,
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

describe("stage 4 complex numbers and formatting", () => {
  it("computes complex branch cuts, powers, and formatting edge cases", () => {
    assert.equal(formatComplex(Complex.imag(1)), "i");
    assert.equal(formatComplex(Complex.imag(-1)), "-i");
    assert.equal(formatComplex(new Complex(1, -1)), "1 - i");
    assert.equal(formatComplex(new Complex(3, 4)), "3 + 4i");
    assert.equal(formatComplex(new Complex(0, 2.5)), "2.5i");
    assert.equal(formatComplex(new Complex(2, 1e-13)), "2");
    assert.equal(formatComplex(evalExpression("sqrt(-4)")), "2i");
    assert.equal(formatComplex(evalExpression("sqrt(3 - 4i)")), "2 - i");
    assert.equal(formatComplex(evalExpression("0^0")), "1");
    assert.equal(formatComplex(evalExpression("0^3")), "0");
    assert.equal(formatComplex(evalExpression("(-2)^3")), "-8");
    assert.equal(formatComplex(evalExpression("round(-0.5)")), "-1");
  });

  it("enforces real-only and domain constraints", () => {
    assert.throws(() => evalExpression("i % 2"), /requires a real value/);
    assert.throws(() => evalExpression("floor(i)"), /requires a real value/);
    assert.throws(() => evalExpression("min(1, i)"), /requires a real value/);
    assert.throws(() => evalExpression("5 % 0"), /modulo by zero/);
    assert.throws(() => evalExpression("1 / 0"), /division by zero/);
    assert.throws(() => evalExpression("0^-1"), /raised to this exponent/);
    assert.throws(() => evalExpression("0^i"), /raised to this exponent/);
    assert.throws(() => evalExpression("ln(0)"), /ln domain error/);
    assert.throws(() => evalExpression("log10(0)"), /log10 domain error/);
    assert.throws(() => evalExpression("foo"), /unknown identifier/);
    assert.throws(() => evalExpression("bar(1)"), /unknown function/);
    assert.throws(() => evalExpression("conj()"), /expects 1 argument/);
    assert.throws(() => evalExpression("()"), /empty parentheses/);
    assert.throws(() => evalExpression("min(1, 2"), /expected '\)'/);
    assert.throws(() => evalExpression("1 2"), /unexpected token/);
    assert.throws(() => evalExpression("+"), /expected expression/);
    assert.throws(() => evalExpression("1 + é"), /unexpected character/);
    assert.throws(() => [...tokenize("1e999")], /out of range/);
    assert.throws(() => evaluate({ kind: "bogus", col: 1 }), /invalid AST/);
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
  });

  it("handles real formatting helpers and CLI exit codes", () => {
    assert.equal(byteColumn("1 + é", 4), 5);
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
    assert.equal(main(["(1+i)*(1-i)"], ok), 0);
    assert.equal(ok.out, "2\n");
    const bad = captureIo();
    assert.equal(main(["ln(0)"], bad), 1);
    assert.match(bad.err, /error\[col 1\]/);
  });
});
