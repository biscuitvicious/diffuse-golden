#!/usr/bin/env node
/**
 * @file calcus — command-line arithmetic expression calculator (Stage 3).
 *
 * Introduces frozen AST node factories, right-associative exponentiation,
 * mathematical constants (`pi`, `e`, `tau`), and a `Map`-backed built-in
 * function dispatch table.
 */

import path from "node:path";
import { fileURLToPath } from "node:url";

export const ZERO_SNAP = 1e-12;
export const DEFAULT_PRECISION = 9;

/** Frozen token-kind enumeration for lexical analysis. */
export const TokenKind = Object.freeze({
  NUMBER: "number",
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
      const text = numMatch[0];
      const value = Number(text);
      if (!Number.isFinite(value)) {
        throw new CalcError("number literal out of range", col);
      }
      index = NUMBER_RE.lastIndex;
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
 * Raises real `base` to real `exp` with Stage 3 domain checks (`0^0 = 1`).
 *
 * @param {number} base
 * @param {number} exp
 * @param {number} col
 * @returns {number}
 */
function powReal(base, exp, col) {
  if (base === 0) {
    if (exp === 0) {
      return 1;
    }
    if (exp < 0) {
      throw new CalcError("0 cannot be raised to a negative power", col);
    }
    return 0;
  }
  if (base < 0 && !Number.isInteger(exp)) {
    throw new CalcError("negative base with non-integer exponent", col);
  }
  return requireFinite(base ** exp, col);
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

/** Frozen AST node constructors. */
export const ast = Object.freeze({
  number: (value, col) => Object.freeze({ kind: "number", value, col }),
  ident: (name, col) => Object.freeze({ kind: "ident", name, col }),
  unary: (op, operand, col) => Object.freeze({ kind: "unary", op, operand, col }),
  binary: (op, left, right, col) =>
    Object.freeze({ kind: "binary", op, left, right, col }),
  call: (name, args, col) =>
    Object.freeze({ kind: "call", name, args: Object.freeze(args), col }),
});

/** Built-in mathematical constants. */
export const CONSTANTS = new Map([
  ["pi", Math.PI],
  ["e", Math.E],
  ["tau", 2 * Math.PI],
]);

/** Built-in real-valued function dispatch table. */
export const BUILTINS = new Map([
  [
    "sqrt",
    {
      arity: 1,
      fn: ([x], col) => {
        if (x < 0) {
          throw new CalcError("sqrt of negative number", col);
        }
        return requireFinite(Math.sqrt(x), col);
      },
    },
  ],
  ["abs", { arity: 1, fn: ([x], col) => requireFinite(Math.abs(x), col) }],
  ["floor", { arity: 1, fn: ([x], col) => requireFinite(Math.floor(x), col) }],
  ["ceil", { arity: 1, fn: ([x], col) => requireFinite(Math.ceil(x), col) }],
  ["round", { arity: 1, fn: ([x], col) => requireFinite(roundHalfAway(x), col) }],
  [
    "ln",
    {
      arity: 1,
      fn: ([x], col) => {
        if (x <= 0) {
          throw new CalcError("ln domain error (expected > 0)", col);
        }
        return requireFinite(Math.log(x), col);
      },
    },
  ],
  [
    "log10",
    {
      arity: 1,
      fn: ([x], col) => {
        if (x <= 0) {
          throw new CalcError("log10 domain error (expected > 0)", col);
        }
        return requireFinite(Math.log10(x), col);
      },
    },
  ],
  ["exp", { arity: 1, fn: ([x], col) => requireFinite(Math.exp(x), col) }],
  ["min", { arity: 2, fn: ([a, b], col) => requireFinite(Math.min(a, b), col) }],
  ["max", { arity: 2, fn: ([a, b], col) => requireFinite(Math.max(a, b), col) }],
  ["pow", { arity: 2, fn: ([a, b], col) => powReal(a, b, col) }],
]);

/**
 * Recursive-descent AST parser with ES2022 private state.
 *
 * Precedence (lowest to highest): `+`/`-`, `*`/`/`/`%`, unary `+`/`-`,
 * right-associative `^`, primary (number, constant, call, grouping).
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
   * @returns {{ kind: string, text: string, value: number, col: number }}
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
   * Parses a function call argument list after consuming its identifier.
   *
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
 * Evaluates a Stage 3 AST node into a finite real number.
 *
 * @param {Readonly<object>} node
 * @returns {number}
 */
export function evaluate(node) {
  switch (node.kind) {
    case "number":
      return requireFinite(node.value, node.col);
    case "ident": {
      if (!CONSTANTS.has(node.name)) {
        throw new CalcError(`unknown identifier '${node.name}'`, node.col);
      }
      return CONSTANTS.get(node.name);
    }
    case "unary": {
      const value = evaluate(node.operand);
      return requireFinite(node.op === "-" ? -value : value, node.col);
    }
    case "binary": {
      const lhs = evaluate(node.left);
      const rhs = evaluate(node.right);
      switch (node.op) {
        case "+":
          return requireFinite(lhs + rhs, node.col);
        case "-":
          return requireFinite(lhs - rhs, node.col);
        case "*":
          return requireFinite(lhs * rhs, node.col);
        case "/":
          if (rhs === 0) {
            throw new CalcError("division by zero", node.col);
          }
          return requireFinite(lhs / rhs, node.col);
        case "%":
          if (rhs === 0) {
            throw new CalcError("modulo by zero", node.col);
          }
          return requireFinite(lhs % rhs, node.col);
        case "^":
          return powReal(lhs, rhs, node.col);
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
 * Parses and evaluates a Stage 3 expression.
 *
 * @param {string} source Input expression string.
 * @returns {number}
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
 * @returns {number} Exit status code (`0`, `1`, or `2`).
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
    stdout.write(`${formatReal(value)}\n`);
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
