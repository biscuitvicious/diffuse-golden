#!/usr/bin/env node
/** calcus - command-line arithmetic calculator (Stage 2). */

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
  | "plus"
  | "minus"
  | "star"
  | "slash"
  | "percent"
  | "lparen"
  | "rparen"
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
  "(": "lparen",
  ")": "rparen",
};

function isDigit(ch: string): boolean {
  return ch >= "0" && ch <= "9";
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

export function snapZero(x: number): number {
  return Math.abs(x) < ZERO_SNAP ? 0 : x;
}

function requireFinite(value: number, col?: number): number {
  if (!Number.isFinite(value)) {
    throw new CalcError("non-finite result", col);
  }
  return value;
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

  parseAll(): number {
    if (this.#peek().kind === "eof") {
      throw new CalcError("empty expression", this.#peek().col);
    }
    const val = this.#parseExpr();
    const tok = this.#peek();
    if (tok.kind !== "eof") {
      throw new CalcError(`unexpected token '${tok.text}'`, tok.col);
    }
    return requireFinite(val);
  }

  #parseExpr(): number {
    let left = this.#parseTerm();
    while (this.#peek().kind === "plus" || this.#peek().kind === "minus") {
      const op = this.#advance();
      const right = this.#parseTerm();
      left = op.kind === "plus" ? left + right : left - right;
    }
    return left;
  }

  #parseTerm(): number {
    let left = this.#parseUnary();
    while (
      this.#peek().kind === "star" ||
      this.#peek().kind === "slash" ||
      this.#peek().kind === "percent"
    ) {
      const op = this.#advance();
      const right = this.#parseUnary();
      if (op.kind === "star") {
        left *= right;
      } else if (op.kind === "slash") {
        if (right === 0) {
          throw new CalcError("division by zero", op.col);
        }
        left /= right;
      } else {
        if (right === 0) {
          throw new CalcError("modulo by zero", op.col);
        }
        left %= right;
      }
    }
    return left;
  }

  #parseUnary(): number {
    const tok = this.#peek();
    if (tok.kind === "plus") {
      this.#advance();
      return this.#parseUnary();
    }
    if (tok.kind === "minus") {
      this.#advance();
      return -this.#parseUnary();
    }
    return this.#parsePrimary();
  }

  #parsePrimary(): number {
    const tok = this.#peek();
    if (tok.kind === "number") {
      this.#advance();
      return requireFinite(Number(tok.text), tok.col);
    }
    if (tok.kind === "lparen") {
      this.#advance();
      const val = this.#parseExpr();
      const closing = this.#peek();
      if (closing.kind !== "rparen") {
        throw new CalcError("unmatched '('; expected ')'", closing.col);
      }
      this.#advance();
      return val;
    }
    if (tok.kind === "eof") {
      throw new CalcError("unexpected end of expression", tok.col);
    }
    throw new CalcError(`unexpected token '${tok.text}'`, tok.col);
  }
}

export function evaluate(expr: string): number {
  return new Parser(new Lexer(expr).tokenize()).parseAll();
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
