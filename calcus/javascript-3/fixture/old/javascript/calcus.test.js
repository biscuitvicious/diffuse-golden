/**
 * Complementary unit tests for calcus Stage 2 (uncovered internal branches).
 */

import assert from "node:assert/strict";
import { Writable } from "node:stream";
import { describe, it } from "node:test";

import {
  CalcError,
  byteColumn,
  evalExpression,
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

describe("stage 2 helpers and span diagnostics", () => {
  it("computes UTF-8 byte columns and lexical errors", () => {
    assert.equal(byteColumn("1 + é", 4), 5);
    assert.throws(() => [...tokenize("1e999")], (e) => {
      return e instanceof CalcError && e.col === 1 && /out of range/.test(e.message);
    });
    assert.throws(() => evalExpression("1 + é"), (e) => {
      return e instanceof CalcError && e.col === 5;
    });
  });

  it("reports precedence, parens, and division/modulo spans", () => {
    assert.equal(evalExpression("+(-2 * (3 + 4)) % 5"), -4);
    assert.throws(() => evalExpression("1 / 0"), (e) => {
      return e instanceof CalcError && e.col === 3 && /division by zero/.test(e.message);
    });
    assert.throws(() => evalExpression("5 % 0"), (e) => {
      return e instanceof CalcError && e.col === 3 && /modulo by zero/.test(e.message);
    });
    assert.throws(() => evalExpression("()"), (e) => {
      return e instanceof CalcError && e.col === 2 && /empty parentheses/.test(e.message);
    });
    assert.throws(() => evalExpression("(1 + 2"), (e) => {
      return e instanceof CalcError && e.col === 7 && /expected '\)'/.test(e.message);
    });
    assert.throws(() => evalExpression("1 2"), (e) => {
      return e instanceof CalcError && e.col === 3 && /unexpected token/.test(e.message);
    });
  });

  it("snaps negative zero and formats fixed/scientific boundaries", () => {
    assert.equal(Object.is(snapZero(-0), 0), true);
    assert.equal(formatReal(-1e-13), "0");
    assert.equal(formatReal(1e12), "1e12");
    assert.equal(formatReal(2.5e-7), "2.5e-7");
    assert.equal(formatReal(-1e-10, 9), "-1e-10");
    assert.equal(formatReal(-0.000001, 2), "0");
    assert.throws(() => requireFinite(NaN), CalcError);
    assert.throws(() => evalExpression("1e308 * 10"), /non-finite/);
  });

  it("reports usage errors with exit code 2 and supports --", () => {
    const missing = captureIo();
    assert.equal(main([], missing), 2);
    const unknown = captureIo();
    assert.equal(main(["--bogus"], unknown), 2);
    const dash = captureIo();
    assert.equal(main(["--", "-2+5"], dash), 0);
    assert.equal(dash.out, "3\n");
    const bad = captureIo();
    assert.equal(main(["(1 + 2"], bad), 1);
    assert.match(bad.err, /error\[col 7\]/);
  });
});
