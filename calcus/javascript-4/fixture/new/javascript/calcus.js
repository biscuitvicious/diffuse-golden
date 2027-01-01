#!/usr/bin/env node
/**
 * @file calcus — command-line scientific expression calculator (Stage 4).
 *
 * Replaces scalar real evaluation with an immutable `Complex` value class
 * backed by ES2022 private `#re`/`#im` fields, supporting imaginary literals
 * (`3i`, `i`) and principal-branch complex operations.
 */

import path from "node:path";
import { fileURLToPath } from "node:url";

export const ZERO_SNAP = 1e-12;
export const DEFAULT_PRECISION = 9;

/** Frozen token-kind enumeration for lexical analysis. */
export const TokenKind = Object.freeze({
  NUMBER: "number",
  IMAG: "imag",
  IDENT: "ident",
  PLUS: "plus",
  MINUS: "minus",
  STAR: "star",
  SLASH: "slash",
  PERCENT: "percent",
  CARET: "caret",
  LPAREN: "lparen",
  RPAREN: "rparen",
  COMMA: "comma",
  EOF: "eof",
});

const SINGLE_CHAR_TOKENS = Object.freeze({
  "+": TokenKind.PLUS,
  "-": TokenKind.MINUS,
  "*": TokenKind.STAR,
  "/": TokenKind.SLASH,
  "%": TokenKind.PERCENT,
  "^": TokenKind.CARET,
  "(": TokenKind.LPAREN,
  ")": TokenKind.RPAREN,
  ",": TokenKind.COMMA,
});

/**
 * Error raised for lexical, syntax, arity, domain, or arithmetic failures.
 *
 * @extends Error
 */
export class CalcError extends Error {
  /**
   * @param {string} message Human-readable diagnostic message.
   * @param {number | null} [col=null] Optional 1-based UTF-8 byte column.
   */
  constructor(message, col = null) {
    super(message);
    this.name = "CalcError";
    this.col = col;
  }

  /**
   * Formats this error according to the calcus CLI diagnostic contract.
   *
   * @returns {string}
   */
  format() {
    return this.col !== null
      ? `error[col ${this.col}]: ${this.message}`
      : `error: ${this.message}`;
  }
}

/**
 * Eliminates `-0` and residual floating-point noise below `ZERO_SNAP`.
 *
 * @param {number} x
 * @returns {number}
 */
export function snapZero(x) {
  return Math.abs(x) < ZERO_SNAP ? 0 : x;
}

/**
 * Ensures `value` is finite, otherwise throws a `CalcError`.
 *
 * @param {number} value
 * @param {number | null} [col=null]
 * @returns {number}
 */
export function requireFinite(value, col = null) {
  if (!Number.isFinite(value)) {
    throw new CalcError("non-finite result", col);
  }
  return value;
}

/**
 * Rounds half away from zero (unlike `Math.round`, which rounds `-0.5` to `0`).
 *
 * @param {number} x
 * @returns {number}
 */
function roundHalfAway(x) {
  return x >= 0 ? Math.floor(x + 0.5) : Math.ceil(x - 0.5);
}

/**
 * Immutable complex number using ES2022 private fields.
 */
export class Complex {
  /** @type {number} */
  #re;
  /** @type {number} */
  #im;

  /**
   * @param {number} re Real component.
   * @param {number} [im=0] Imaginary component.
   */
  constructor(re, im = 0) {
    this.#re = re;
    this.#im = im;
  }

  /** @param {number} re */
  static real(re) {
    return new Complex(re, 0);
  }

  /** @param {number} im */
  static imag(im) {
    return new Complex(0, im);
  }

  /**
   * Constructs a finite complex number, throwing on NaN/Infinity.
   *
   * @param {number} re
   * @param {number} im
   * @param {number | null} [col=null]
   * @returns {Complex}
   */
  static from(re, im, col = null) {
    const r = requireFinite(re, col);
    const i = requireFinite(im, col);
    return new Complex(r === 0 ? 0 : r, i === 0 ? 0 : i);
  }

  /** @returns {number} */
  get re() {
    return this.#re;
  }

  /** @returns {number} */
  get im() {
    return this.#im;
  }

  /** @returns {boolean} */
  get isReal() {
    return Math.abs(this.#im) < ZERO_SNAP;
  }

  /** @returns {number} */
  get modulus() {
    return Math.hypot(this.#re, this.#im);
  }

  /**
   * Extracts the real component, throwing if the imaginary part is non-zero.
   *
   * @param {string} context
   * @param {number | null} [col=null]
   * @returns {number}
   */
  requireReal(context, col = null) {
    if (!this.isReal) {
      throw new CalcError(`${context} requires a real value`, col);
    }
    return this.#re;
  }

  /** @param {Complex} rhs @param {number | null} [col=null] */
  add(rhs, col = null) {
    return Complex.from(this.#re + rhs.#re, this.#im + rhs.#im, col);
  }

  /** @param {Complex} rhs @param {number | null} [col=null] */
  sub(rhs, col = null) {
    return Complex.from(this.#re - rhs.#re, this.#im - rhs.#im, col);
  }

  /** @param {Complex} rhs @param {number | null} [col=null] */
  mul(rhs, col = null) {
    return Complex.from(
      this.#re * rhs.#re - this.#im * rhs.#im,
      this.#re * rhs.#im + this.#im * rhs.#re,
      col,
    );
  }

  /** @param {Complex} rhs @param {number | null} [col=null] */
  div(rhs, col = null) {
    const denom = rhs.#re * rhs.#re + rhs.#im * rhs.#im;
    if (denom === 0) {
      throw new CalcError("division by zero", col);
    }
    return Complex.from(
      (this.#re * rhs.#re + this.#im * rhs.#im) / denom,
      (this.#im * rhs.#re - this.#re * rhs.#im) / denom,
      col,
    );
  }

  /** @param {number | null} [col=null] */
  neg(col = null) {
    return Complex.from(-this.#re, -this.#im, col);
  }

  /** @param {number | null} [col=null] */
  conj(col = null) {
    return Complex.from(this.#re, -this.#im, col);
  }

  /** @param {number | null} [col=null] */
  arg(col = null) {
    return requireFinite(Math.atan2(this.#im, this.#re), col);
  }

  /** @param {number | null} [col=null] */
  sqrt(col = null) {
    if (this.isReal && this.#re >= 0) {
      return Complex.from(Math.sqrt(this.#re), 0, col);
    }
    const r = this.modulus;
    const re = Math.sqrt(Math.max(0, (r + this.#re) / 2));
    const imMag = Math.sqrt(Math.max(0, (r - this.#re) / 2));
    return Complex.from(re, this.#im < 0 ? -imMag : imMag, col);
  }

  /** @param {number | null} [col=null] */
  exp(col = null) {
    const mag = Math.exp(this.#re);
    return Complex.from(mag * Math.cos(this.#im), mag * Math.sin(this.#im), col);
  }

  /** @param {number | null} [col=null] */
  ln(col = null) {
    const r = this.modulus;
    if (r === 0) {
      throw new CalcError("ln domain error (argument is 0)", col);
    }
    return Complex.from(Math.log(r), Math.atan2(this.#im, this.#re), col);
  }

  /** @param {number | null} [col=null] */
  log10(col = null) {
    if (this.modulus === 0) {
      throw new CalcError("log10 domain error (argument is 0)", col);
    }
    return this.ln(col).div(Complex.real(Math.LN10), col);
  }

  /** @param {Complex} exp @param {number | null} [col=null] */
  pow(exp, col = null) {
    if (this.modulus === 0) {
      if (exp.isReal && exp.#re === 0) {
        return Complex.real(1);
      }
      if (exp.#re < 0 || (exp.#re === 0 && !exp.isReal)) {
        throw new CalcError("0 cannot be raised to this exponent", col);
      }
      return Complex.real(0);
    }
    if (this.isReal && exp.isReal && this.#re > 0) {
      return Complex.from(this.#re ** exp.#re, 0, col);
    }
    if (this.isReal && exp.isReal && Number.isInteger(exp.#re)) {
      return Complex.from(this.#re ** exp.#re, 0, col);
    }
    return this.ln(col).mul(exp, col).exp(col);
  }
}

const WS_RE = /[ \t\n\r]+/y;
const NUMBER_RE = /(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?/y;
const IDENT_RE = /[A-Za-z_][A-Za-z0-9_]*/y;

/**
 * Computes the 1-based UTF-8 byte column for a JS string code-unit index.
 *
 * @param {string} source Input expression string.
 * @param {number} index Code-unit index within `source`.
 * @returns {number}
 */
export function byteColumn(source, index) {
  return Buffer.byteLength(source.slice(0, index), "utf8") + 1;
}

/**
 * Lazily yields lexical tokens from `source` using sticky regexes.
 *
 * @param {string} source Input expression string.
 * @yields {{ kind: string, text: string, value: number, col: number }}
 */
export function* tokenize(source) {
  let index = 0;

  while (index < source.length) {
    WS_RE.lastIndex = index;
    if (WS_RE.exec(source)) {
      index = WS_RE.lastIndex;
      continue;
    }

    const col = byteColumn(source, index);

    NUMBER_RE.lastIndex = index;
    const numMatch = NUMBER_RE.exec(source);
    if (numMatch) {
      let text = numMatch[0];
      const value = Number(text);
      if (!Number.isFinite(value)) {
        throw new CalcError("number literal out of range", col);
      }
      index = NUMBER_RE.lastIndex;
      if (source[index] === "i") {
        const next = source[index + 1];
        if (next === undefined || !/[A-Za-z0-9_]/.test(next)) {
          text += "i";
          index += 1;
          yield Object.freeze({ kind: TokenKind.IMAG, text, value, col });
          continue;
        }
      }
      yield Object.freeze({ kind: TokenKind.NUMBER, text, value, col });
      continue;
    }

    IDENT_RE.lastIndex = index;
    const idMatch = IDENT_RE.exec(source);
    if (idMatch) {
      const text = idMatch[0];
      index = IDENT_RE.lastIndex;
      yield Object.freeze({ kind: TokenKind.IDENT, text, value: 0, col });
      continue;
    }

    const ch = source[index];
    if (Object.hasOwn(SINGLE_CHAR_TOKENS, ch)) {
      index += 1;
      yield Object.freeze({
        kind: SINGLE_CHAR_TOKENS[ch],
        text: ch,
        value: 0,
        col,
      });
      continue;
    }

    throw new CalcError(`unexpected character '${ch}'`, col);
  }

  yield Object.freeze({
    kind: TokenKind.EOF,
    text: "",
    value: 0,
    col: byteColumn(source, source.length),
  });
}

/**
 * Strips trailing zeros and an optional trailing decimal point.
 *
 * @param {string} s
 * @returns {string}
 */
function stripTrailingZeros(s) {
  if (!s.includes(".")) {
    return s;
  }
  return s.replace(/\.?0+$/, "");
}

/**
 * Formats a real number using calcus canonical fixed/scientific rules.
 *
 * @param {number} raw
 * @param {number} [precision=DEFAULT_PRECISION]
 * @returns {string}
 */
export function formatReal(raw, precision = DEFAULT_PRECISION) {
  requireFinite(raw);
  const x = snapZero(raw);
  if (x === 0) {
    return "0";
  }

  const abs = Math.abs(x);
  if (abs >= 1e-6 && abs < 1e12) {
    const out = stripTrailingZeros(x.toFixed(precision));
    return out === "-0" ? "0" : out;
  }

  const expStr = x.toExponential(precision);
  const eIdx = expStr.indexOf("e");
  const mantissa = stripTrailingZeros(expStr.slice(0, eIdx));
  const sign = expStr[eIdx + 1] === "-" ? "-" : "";
  const digits = expStr.slice(eIdx + 2).replace(/^0+/, "") || "0";
  return `${mantissa}e${sign}${digits}`;
}

/**
 * Formats a complex value according to calcus canonical rules.
 *
 * @param {Complex} value
 * @param {number} [precision=DEFAULT_PRECISION]
 * @returns {string}
 */
export function formatComplex(value, precision = DEFAULT_PRECISION) {
  const re = snapZero(requireFinite(value.re));
  const im = snapZero(requireFinite(value.im));

  if (im === 0) {
    return formatReal(re, precision);
  }
  if (re === 0) {
    if (Math.abs(im - 1) < ZERO_SNAP) {
      return "i";
    }
    if (Math.abs(im + 1) < ZERO_SNAP) {
      return "-i";
    }
    return `${formatReal(im, precision)}i`;
  }

  const sign = im > 0 ? "+" : "-";
  const absIm = Math.abs(im);
  const mag =
    Math.abs(absIm - 1) < ZERO_SNAP ? "i" : `${formatReal(absIm, precision)}i`;
  return `${formatReal(re, precision)} ${sign} ${mag}`;
}

/** Frozen AST node constructors. */
export const ast = Object.freeze({
  number: (value, col) => Object.freeze({ kind: "number", value, col }),
  imag: (value, col) => Object.freeze({ kind: "imag", value, col }),
  ident: (name, col) => Object.freeze({ kind: "ident", name, col }),
  unary: (op, operand, col) => Object.freeze({ kind: "unary", op, operand, col }),
  binary: (op, left, right, col) =>
    Object.freeze({ kind: "binary", op, left, right, col }),
  call: (name, args, col) =>
    Object.freeze({ kind: "call", name, args: Object.freeze(args), col }),
});

/** Built-in mathematical constants. */
export const CONSTANTS = new Map([
  ["pi", Complex.real(Math.PI)],
  ["e", Complex.real(Math.E)],
  ["tau", Complex.real(2 * Math.PI)],
  ["i", Complex.imag(1)],
]);

/** Built-in real/complex function dispatch table. */
export const BUILTINS = new Map([
  ["sqrt", { arity: 1, fn: ([z], col) => z.sqrt(col) }],
  ["abs", { arity: 1, fn: ([z], col) => Complex.from(z.modulus, 0, col) }],
  [
    "floor",
    {
      arity: 1,
      fn: ([z], col) => Complex.from(Math.floor(z.requireReal("floor", col)), 0, col),
    },
  ],
  [
    "ceil",
    {
      arity: 1,
      fn: ([z], col) => Complex.from(Math.ceil(z.requireReal("ceil", col)), 0, col),
    },
  ],
  [
    "round",
    {
      arity: 1,
      fn: ([z], col) =>
        Complex.from(roundHalfAway(z.requireReal("round", col)), 0, col),
    },
  ],
  ["ln", { arity: 1, fn: ([z], col) => z.ln(col) }],
  ["log10", { arity: 1, fn: ([z], col) => z.log10(col) }],
  ["exp", { arity: 1, fn: ([z], col) => z.exp(col) }],
  ["conj", { arity: 1, fn: ([z], col) => z.conj(col) }],
  ["re", { arity: 1, fn: ([z], col) => Complex.from(z.re, 0, col) }],
  ["im", { arity: 1, fn: ([z], col) => Complex.from(z.im, 0, col) }],
  ["arg", { arity: 1, fn: ([z], col) => Complex.from(z.arg(col), 0, col) }],
  [
    "min",
    {
      arity: 2,
      fn: ([a, b], col) =>
        Complex.from(
          Math.min(a.requireReal("min", col), b.requireReal("min", col)),
          0,
          col,
        ),
    },
  ],
  [
    "max",
    {
      arity: 2,
      fn: ([a, b], col) =>
        Complex.from(
          Math.max(a.requireReal("max", col), b.requireReal("max", col)),
          0,
          col,
        ),
    },
  ],
  ["pow", { arity: 2, fn: ([a, b], col) => a.pow(b, col) }],
]);

/**
 * Recursive-descent AST parser with ES2022 private state.
 */
export class Parser {
  /** @type {ReadonlyArray<{ kind: string, text: string, value: number, col: number }>} */
  #tokens;
  /** @type {number} */
  #pos = 0;

  /**
   * @param {Iterable<{ kind: string, text: string, value: number, col: number }>} tokens
   */
  constructor(tokens) {
    this.#tokens = [...tokens];
  }

  /** @returns {{ kind: string, text: string, value: number, col: number }} */
  #peek() {
    return this.#tokens[this.#pos] ?? this.#tokens[this.#tokens.length - 1];
  }

  /** @returns {{ kind: string, text: string, value: number, col: number }} */
  #advance() {
    const tok = this.#peek();
    if (this.#pos < this.#tokens.length - 1) {
      this.#pos += 1;
    }
    return tok;
  }

  /**
   * @param {string} kind
   * @param {string} message
   */
  #expect(kind, message) {
    const tok = this.#peek();
    if (tok.kind !== kind) {
      throw new CalcError(message, tok.col);
    }
    return this.#advance();
  }

  /** @returns {Readonly<object>} */
  parse() {
    const expr = this.#parseExpr();
    const trailing = this.#peek();
    if (trailing.kind !== TokenKind.EOF) {
      throw new CalcError(`unexpected token '${trailing.text}'`, trailing.col);
    }
    return expr;
  }

  /** @returns {Readonly<object>} */
  #parseExpr() {
    let left = this.#parseTerm();
    while (
      this.#peek().kind === TokenKind.PLUS ||
      this.#peek().kind === TokenKind.MINUS
    ) {
      const op = this.#advance();
      const right = this.#parseTerm();
      left = ast.binary(op.text, left, right, op.col);
    }
    return left;
  }

  /** @returns {Readonly<object>} */
  #parseTerm() {
    let left = this.#parseUnary();
    while (
      this.#peek().kind === TokenKind.STAR ||
      this.#peek().kind === TokenKind.SLASH ||
      this.#peek().kind === TokenKind.PERCENT
    ) {
      const op = this.#advance();
      const right = this.#parseUnary();
      left = ast.binary(op.text, left, right, op.col);
    }
    return left;
  }

  /** @returns {Readonly<object>} */
  #parseUnary() {
    if (
      this.#peek().kind === TokenKind.PLUS ||
      this.#peek().kind === TokenKind.MINUS
    ) {
      const op = this.#advance();
      return ast.unary(op.text, this.#parseUnary(), op.col);
    }
    return this.#parsePower();
  }

  /** @returns {Readonly<object>} */
  #parsePower() {
    const base = this.#parsePrimary();
    if (this.#peek().kind === TokenKind.CARET) {
      const op = this.#advance();
      const exponent = this.#parseUnary();
      return ast.binary("^", base, exponent, op.col);
    }
    return base;
  }

  /** @returns {Readonly<object>} */
  #parsePrimary() {
    const tok = this.#peek();
    if (tok.kind === TokenKind.NUMBER) {
      this.#advance();
      return ast.number(tok.value, tok.col);
    }
    if (tok.kind === TokenKind.IMAG) {
      this.#advance();
      return ast.imag(tok.value, tok.col);
    }
    if (tok.kind === TokenKind.IDENT) {
      this.#advance();
      if (this.#peek().kind === TokenKind.LPAREN) {
        return this.#parseCall(tok);
      }
      return ast.ident(tok.text, tok.col);
    }
    if (tok.kind === TokenKind.LPAREN) {
      this.#advance();
      if (this.#peek().kind === TokenKind.RPAREN) {
        throw new CalcError("empty parentheses", this.#peek().col);
      }
      const inner = this.#parseExpr();
      this.#expect(TokenKind.RPAREN, "expected ')'");
      return inner;
    }
    throw new CalcError("expected expression", tok.col);
  }

  /**
   * @param {{ text: string, col: number }} ident
   * @returns {Readonly<object>}
   */
  #parseCall(ident) {
    this.#advance();
    const args = [];
    if (this.#peek().kind !== TokenKind.RPAREN) {
      args.push(this.#parseExpr());
      while (this.#peek().kind === TokenKind.COMMA) {
        this.#advance();
        args.push(this.#parseExpr());
      }
    }
    this.#expect(TokenKind.RPAREN, "expected ')'");
    return ast.call(ident.text, args, ident.col);
  }
}

/**
 * Evaluates a Stage 4 AST node into a finite `Complex` value.
 *
 * @param {Readonly<object>} node
 * @returns {Complex}
 */
export function evaluate(node) {
  switch (node.kind) {
    case "number":
      return Complex.from(node.value, 0, node.col);
    case "imag":
      return Complex.from(0, node.value, node.col);
    case "ident": {
      if (!CONSTANTS.has(node.name)) {
        throw new CalcError(`unknown identifier '${node.name}'`, node.col);
      }
      return CONSTANTS.get(node.name);
    }
    case "unary": {
      const value = evaluate(node.operand);
      return node.op === "-" ? value.neg(node.col) : value;
    }
    case "binary": {
      const lhs = evaluate(node.left);
      const rhs = evaluate(node.right);
      switch (node.op) {
        case "+":
          return lhs.add(rhs, node.col);
        case "-":
          return lhs.sub(rhs, node.col);
        case "*":
          return lhs.mul(rhs, node.col);
        case "/":
          return lhs.div(rhs, node.col);
        case "%": {
          const a = lhs.requireReal("modulo", node.col);
          const b = rhs.requireReal("modulo", node.col);
          if (b === 0) {
            throw new CalcError("modulo by zero", node.col);
          }
          return Complex.from(a % b, 0, node.col);
        }
        case "^":
          return lhs.pow(rhs, node.col);
        default:
          throw new CalcError(`unsupported operator '${node.op}'`, node.col);
      }
    }
    case "call": {
      const entry = BUILTINS.get(node.name);
      if (!entry) {
        throw new CalcError(`unknown function '${node.name}'`, node.col);
      }
      if (node.args.length !== entry.arity) {
        throw new CalcError(
          `function '${node.name}' expects ${entry.arity} argument(s), got ${node.args.length}`,
          node.col,
        );
      }
      const values = node.args.map(evaluate);
      return entry.fn(values, node.col);
    }
    default:
      throw new CalcError(`invalid AST node '${node.kind}'`, node.col);
  }
}

/**
 * Parses and evaluates a Stage 4 expression.
 *
 * @param {string} source
 * @returns {Complex}
 */
export function evalExpression(source) {
  return evaluate(new Parser(tokenize(source)).parse());
}

/**
 * Parses CLI arguments into an expression string.
 *
 * @param {string[]} argv
 * @returns {{ expr: string } | { usageError: string }}
 */
export function parseArgs(argv) {
  const parts = [];
  let afterDoubleDash = false;

  for (const arg of argv) {
    if (!afterDoubleDash && arg === "--") {
      afterDoubleDash = true;
      continue;
    }
    if (!afterDoubleDash && arg.startsWith("-") && !/^-(?:\d|\.)/.test(arg)) {
      return { usageError: `unknown option '${arg}'` };
    }
    parts.push(arg);
  }

  if (parts.length === 0) {
    return { usageError: "missing expression" };
  }
  return { expr: parts.join(" ") };
}

/**
 * CLI entry point.
 *
 * @param {string[]} [argv=process.argv.slice(2)]
 * @param {{ stdout?: NodeJS.WritableStream, stderr?: NodeJS.WritableStream }} [io={}]
 * @returns {number}
 */
export function main(argv = process.argv.slice(2), io = {}) {
  const stdout = io.stdout ?? process.stdout;
  const stderr = io.stderr ?? process.stderr;
  const parsed = parseArgs(argv);

  if ("usageError" in parsed) {
    stderr.write(`usage: calcus [--] <EXPR>...\nerror: ${parsed.usageError}\n`);
    return 2;
  }

  try {
    const value = evalExpression(parsed.expr);
    stdout.write(`${formatComplex(value)}\n`);
    return 0;
  } catch (err) {
    if (err instanceof CalcError) {
      stderr.write(`${err.format()}\n`);
      return 1;
    }
    throw err;
  }
}

const isEntrypoint =
  process.argv[1] !== undefined &&
  path.resolve(process.argv[1]) === fileURLToPath(import.meta.url);

if (isEntrypoint) {
  process.exitCode = main();
}
