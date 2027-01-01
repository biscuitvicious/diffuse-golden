#!/usr/bin/env node
/** calcus - command-line arithmetic calculator (Stage 3). */

import { pathToFileURL } from "node:url";

const ZERO_SNAP = 1e-12;
const DEFAULT_PRECISION = 9;

export class CalcError extends Error {
  readonly col: number | undefined;

  constructor(message: string, col?: number) {
    super(message);
    this.name = "CalcError";
    this.col = col;
  }

  formatDiagnostic(): string {
    return this.col !== undefined
      ? `error[col ${this.col}]: ${this.message}`
      : `error: ${this.message}`;
  }
}

export type TokenKind =
  | "number"
  | "ident"
  | "plus"
  | "minus"
  | "star"
  | "slash"
  | "percent"
  | "caret"
  | "lparen"
  | "rparen"
  | "comma"
  | "eof";

export interface Token {
  readonly kind: TokenKind;
  readonly text: string;
  readonly col: number;
}

const SINGLE_CHAR_TOKENS: Readonly<Record<string, TokenKind>> = {
  "+": "plus",
  "-": "minus",
  "*": "star",
  "/": "slash",
  "%": "percent",
  "^": "caret",
  "(": "lparen",
  ")": "rparen",
  ",": "comma",
};

function isDigit(ch: string): boolean {
  return ch >= "0" && ch <= "9";
}

function isIdentStart(ch: string): boolean {
  return (
    (ch >= "a" && ch <= "z") || (ch >= "A" && ch <= "Z") || ch === "_"
  );
}

function isIdentCont(ch: string): boolean {
  return isIdentStart(ch) || isDigit(ch);
}

export class Lexer {
  readonly #text: string;
  #pos = 0;
  #byteCol = 1;

  constructor(text: string) {
    this.#text = text;
  }

  get byteCol(): number {
    return this.#byteCol;
  }

  advanceChar(): string {
    const code = this.#text.codePointAt(this.#pos);
    if (code === undefined) {
      return "";
    }
    const ch = String.fromCodePoint(code);
    this.#pos += ch.length;
    this.#byteCol += Buffer.byteLength(ch, "utf8");
    return ch;
  }

  #peek(): string {
    return this.#text[this.#pos] ?? "";
  }

  #skipWs(): void {
    while (this.#pos < this.#text.length) {
      const ch = this.#peek();
      if (ch !== " " && ch !== "\t" && ch !== "\n" && ch !== "\r") {
        break;
      }
      this.advanceChar();
    }
  }

  #scanDigits(): boolean {
    let saw = false;
    while (this.#pos < this.#text.length && isDigit(this.#peek())) {
      saw = true;
      this.advanceChar();
    }
    return saw;
  }

  #scanNumber(col: number): Token {
    const start = this.#pos;
    let sawDigits = this.#scanDigits();
    if (this.#peek() === ".") {
      this.advanceChar();
      sawDigits = this.#scanDigits() || sawDigits;
    }
    if (!sawDigits) {
      throw new CalcError("invalid number literal", col);
    }
    if (this.#peek() === "e" || this.#peek() === "E") {
      this.advanceChar();
      if (this.#peek() === "+" || this.#peek() === "-") {
        this.advanceChar();
      }
      if (!this.#scanDigits()) {
        throw new CalcError("invalid exponent in number literal", col);
      }
    }
    return { kind: "number", text: this.#text.slice(start, this.#pos), col };
  }

  #scanIdent(col: number): Token {
    const start = this.#pos;
    while (this.#pos < this.#text.length && isIdentCont(this.#peek())) {
      this.advanceChar();
    }
    return { kind: "ident", text: this.#text.slice(start, this.#pos), col };
  }

  tokenize(): Token[] {
    const tokens: Token[] = [];
    while (true) {
      this.#skipWs();
      if (this.#pos >= this.#text.length) {
        tokens.push({ kind: "eof", text: "", col: this.#byteCol });
        return tokens;
      }
      const col = this.#byteCol;
      const ch = this.#peek();
      if (isDigit(ch) || ch === ".") {
        tokens.push(this.#scanNumber(col));
      } else if (isIdentStart(ch)) {
        tokens.push(this.#scanIdent(col));
      } else {
        const kind = SINGLE_CHAR_TOKENS[ch];
        if (kind === undefined) {
          throw new CalcError(`unexpected character '${ch}'`, col);
        }
        this.advanceChar();
        tokens.push({ kind, text: ch, col });
      }
    }
  }
}

export interface NumberLit {
  readonly kind: "number";
  readonly value: number;
  readonly col: number;
}

export interface IdentRef {
  readonly kind: "ident";
  readonly name: string;
  readonly col: number;
}

export interface UnaryOp {
  readonly kind: "unary";
  readonly op: "+" | "-";
  readonly operand: Expr;
  readonly col: number;
}

export interface BinaryOp {
  readonly kind: "binary";
  readonly op: "+" | "-" | "*" | "/" | "%" | "^";
  readonly left: Expr;
  readonly right: Expr;
  readonly col: number;
}

export interface CallExpr {
  readonly kind: "call";
  readonly name: string;
  readonly args: readonly Expr[];
  readonly col: number;
}

export type Expr = NumberLit | IdentRef | UnaryOp | BinaryOp | CallExpr;

export function snapZero(x: number): number {
  return Math.abs(x) < ZERO_SNAP ? 0 : x;
}

function requireFinite(value: number, col?: number): number {
  if (!Number.isFinite(value)) {
    throw new CalcError("non-finite result", col);
  }
  return value;
}

function roundHalfAway(x: number): number {
  return x >= 0 ? Math.floor(x + 0.5) : Math.ceil(x - 0.5);
}

function powReal(base: number, exp: number, col: number): number {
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
  return requireFinite(Math.pow(base, exp), col);
}

export function formatReal(
  value: number,
  precision: number = DEFAULT_PRECISION,
): string {
  requireFinite(value);
  const x = snapZero(value);
  if (x === 0) {
    return "0";
  }
  const ax = Math.abs(x);
  if (ax >= 1e-6 && ax < 1e12) {
    let text = x.toFixed(precision);
    if (text.includes(".")) {
      text = text.replace(/\.?0+$/, "");
    }
    return text === "-0" ? "0" : text;
  }
  const [rawMantissa = "0", rawExp = "+0"] = x.toExponential(precision).split("e");
  const mantissa = rawMantissa.includes(".")
    ? rawMantissa.replace(/\.?0+$/, "")
    : rawMantissa;
  const sign = rawExp.startsWith("-") ? "-" : "";
  const digits = rawExp.slice(1).replace(/^0+/, "") || "0";
  return `${mantissa}e${sign}${digits}`;
}

class Parser {
  readonly #tokens: readonly Token[];
  #pos = 0;

  constructor(tokens: readonly Token[]) {
    this.#tokens = tokens;
  }

  #peek(): Token {
    return this.#tokens[this.#pos] ?? { kind: "eof", text: "", col: 1 };
  }

  #advance(): Token {
    const tok = this.#peek();
    this.#pos += 1;
    return tok;
  }

  parseAll(): Expr {
    if (this.#peek().kind === "eof") {
      throw new CalcError("empty expression", this.#peek().col);
    }
    const expr = this.#parseExpr();
    const tok = this.#peek();
    if (tok.kind !== "eof") {
      throw new CalcError(`unexpected token '${tok.text}'`, tok.col);
    }
    return expr;
  }

  #parseExpr(): Expr {
    let left = this.#parseTerm();
    while (this.#peek().kind === "plus" || this.#peek().kind === "minus") {
      const tok = this.#advance();
      const op = tok.kind === "plus" ? "+" : "-";
      const right = this.#parseTerm();
      left = { kind: "binary", op, left, right, col: tok.col };
    }
    return left;
  }

  #parseTerm(): Expr {
    let left = this.#parseUnary();
    while (
      this.#peek().kind === "star" ||
      this.#peek().kind === "slash" ||
      this.#peek().kind === "percent"
    ) {
      const tok = this.#advance();
      const op = tok.kind === "star" ? "*" : tok.kind === "slash" ? "/" : "%";
      const right = this.#parseUnary();
      left = { kind: "binary", op, left, right, col: tok.col };
    }
    return left;
  }

  #parseUnary(): Expr {
    const tok = this.#peek();
    if (tok.kind === "plus" || tok.kind === "minus") {
      this.#advance();
      const op = tok.kind === "plus" ? "+" : "-";
      return { kind: "unary", op, operand: this.#parseUnary(), col: tok.col };
    }
    return this.#parsePower();
  }

  #parsePower(): Expr {
    const base = this.#parsePrimary();
    if (this.#peek().kind === "caret") {
      const tok = this.#advance();
      const exponent = this.#parseUnary();
      return { kind: "binary", op: "^", left: base, right: exponent, col: tok.col };
    }
    return base;
  }

  #parseCallArgs(): Expr[] {
    this.#advance(); // '('
    const args: Expr[] = [];
    if (this.#peek().kind === "rparen") {
      this.#advance();
      return args;
    }
    while (true) {
      args.push(this.#parseExpr());
      const tok = this.#peek();
      if (tok.kind === "comma") {
        this.#advance();
        continue;
      }
      if (tok.kind === "rparen") {
        this.#advance();
        return args;
      }
      throw new CalcError("expected ',' or ')' in function call", tok.col);
    }
  }

  #parsePrimary(): Expr {
    const tok = this.#peek();
    if (tok.kind === "number") {
      this.#advance();
      return {
        kind: "number",
        value: requireFinite(Number(tok.text), tok.col),
        col: tok.col,
      };
    }
    if (tok.kind === "ident") {
      this.#advance();
      if (this.#peek().kind === "lparen") {
        return {
          kind: "call",
          name: tok.text,
          args: this.#parseCallArgs(),
          col: tok.col,
        };
      }
      return { kind: "ident", name: tok.text, col: tok.col };
    }
    if (tok.kind === "lparen") {
      this.#advance();
      const expr = this.#parseExpr();
      const closing = this.#peek();
      if (closing.kind !== "rparen") {
        throw new CalcError("unmatched '('; expected ')'", closing.col);
      }
      this.#advance();
      return expr;
    }
    if (tok.kind === "eof") {
      throw new CalcError("unexpected end of expression", tok.col);
    }
    throw new CalcError(`unexpected token '${tok.text}'`, tok.col);
  }
}

const CONSTANTS: Readonly<Record<string, number>> = {
  pi: Math.PI,
  e: Math.E,
  tau: Math.PI * 2,
};

function evalCall(expr: CallExpr): number {
  const { name, col } = expr;
  const args = expr.args.map((arg) => evalExpr(arg));
  switch (name) {
    case "sqrt":
    case "abs":
    case "floor":
    case "ceil":
    case "round":
    case "ln":
    case "log10":
    case "exp": {
      if (args.length !== 1) {
        throw new CalcError(
          `function '${name}' expects 1 argument, got ${args.length}`,
          col,
        );
      }
      const x = args[0] ?? 0;
      if (name === "sqrt") {
        if (x < 0) {
          throw new CalcError("sqrt domain error: negative input", col);
        }
        return Math.sqrt(x);
      }
      if (name === "abs") {
        return Math.abs(x);
      }
      if (name === "floor") {
        return Math.floor(x);
      }
      if (name === "ceil") {
        return Math.ceil(x);
      }
      if (name === "round") {
        return roundHalfAway(x);
      }
      if (name === "ln") {
        if (x <= 0) {
          throw new CalcError("ln domain error: input must be positive", col);
        }
        return Math.log(x);
      }
      if (name === "log10") {
        if (x <= 0) {
          throw new CalcError("log10 domain error: input must be positive", col);
        }
        return Math.log10(x);
      }
      return requireFinite(Math.exp(x), col);
    }
    case "min":
    case "max":
    case "pow": {
      if (args.length !== 2) {
        throw new CalcError(
          `function '${name}' expects 2 arguments, got ${args.length}`,
          col,
        );
      }
      const a = args[0] ?? 0;
      const b = args[1] ?? 0;
      if (name === "min") {
        return Math.min(a, b);
      }
      if (name === "max") {
        return Math.max(a, b);
      }
      return powReal(a, b, col);
    }
    default:
      throw new CalcError(`unknown function '${name}'`, col);
  }
}

export function evalExpr(expr: Expr): number {
  switch (expr.kind) {
    case "number":
      return expr.value;
    case "ident": {
      const val = CONSTANTS[expr.name];
      if (val === undefined) {
        throw new CalcError(`unknown identifier '${expr.name}'`, expr.col);
      }
      return val;
    }
    case "unary": {
      const val = evalExpr(expr.operand);
      return expr.op === "+" ? val : -val;
    }
    case "binary": {
      const a = evalExpr(expr.left);
      const b = evalExpr(expr.right);
      switch (expr.op) {
        case "+":
          return requireFinite(a + b, expr.col);
        case "-":
          return requireFinite(a - b, expr.col);
        case "*":
          return requireFinite(a * b, expr.col);
        case "/":
          if (b === 0) {
            throw new CalcError("division by zero", expr.col);
          }
          return requireFinite(a / b, expr.col);
        case "%":
          if (b === 0) {
            throw new CalcError("modulo by zero", expr.col);
          }
          return requireFinite(a % b, expr.col);
        case "^":
          return powReal(a, b, expr.col);
      }
    }
    case "call":
      return evalCall(expr);
  }
}

export function evaluate(expr: string): number {
  const ast = new Parser(new Lexer(expr).tokenize()).parseAll();
  return requireFinite(evalExpr(ast));
}

class UsageError extends Error {}

function extractExpr(argv: readonly string[]): string | null {
  const sep = argv.indexOf("--");
  let parts: readonly string[];
  if (sep !== -1) {
    if (sep > 0) {
      throw new UsageError(`unknown option '${argv[0]}'`);
    }
    parts = argv.slice(sep + 1);
  } else {
    for (const arg of argv) {
      if (arg.startsWith("-") && arg.length > 1) {
        const second = arg[1] ?? "";
        if (!isDigit(second) && second !== ".") {
          throw new UsageError(`unknown option '${arg}'`);
        }
      }
    }
    parts = argv;
  }
  return parts.length === 0 ? null : parts.join(" ");
}

export interface Streams {
  stdout: (text: string) => void;
  stderr: (text: string) => void;
}

const defaultStreams: Streams = {
  stdout: (text) => process.stdout.write(text),
  stderr: (text) => process.stderr.write(text),
};

export function main(
  argv: readonly string[] = process.argv.slice(2),
  streams: Streams = defaultStreams,
): number {
  let expr: string | null;
  try {
    expr = extractExpr(argv);
  } catch (err) {
    const msg = err instanceof Error ? err.message : String(err);
    streams.stderr(`error: ${msg}\n`);
    return 2;
  }
  if (expr === null) {
    streams.stderr("usage: calcus [--] <expr>...\n");
    return 2;
  }
  try {
    streams.stdout(`${formatReal(evaluate(expr))}\n`);
    return 0;
  } catch (err) {
    if (err instanceof CalcError) {
      streams.stderr(`${err.formatDiagnostic()}\n`);
    } else {
      const msg = err instanceof Error ? err.message : String(err);
      streams.stderr(`error: ${msg}\n`);
    }
    return 1;
  }
}

if (
  process.argv[1] !== undefined &&
  import.meta.url === pathToFileURL(process.argv[1]).href
) {
  process.exitCode = main();
}
