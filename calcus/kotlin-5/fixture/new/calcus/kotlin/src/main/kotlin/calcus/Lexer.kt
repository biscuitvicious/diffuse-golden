package calcus

import java.util.Locale

class Lexer(private val input: String) {
    private val bytes = input.toByteArray(Charsets.UTF_8)
    private var pos = 0

    fun tokenize(): List<Token> {
        val tokens = mutableListOf<Token>()
        while (pos < bytes.size) {
            val b = bytes[pos]
            when {
                b == ' '.code.toByte() || b == '\t'.code.toByte() ||
                    b == '\n'.code.toByte() || b == '\r'.code.toByte() -> pos++
                b == '+'.code.toByte() -> emit(tokens, TokenKind.PLUS)
                b == '-'.code.toByte() -> emit(tokens, TokenKind.MINUS)
                b == '*'.code.toByte() -> emit(tokens, TokenKind.STAR)
                b == '/'.code.toByte() -> emit(tokens, TokenKind.SLASH)
                b == '%'.code.toByte() -> emit(tokens, TokenKind.PERCENT)
                b == '^'.code.toByte() -> emit(tokens, TokenKind.CARET)
                b == ','.code.toByte() -> emit(tokens, TokenKind.COMMA)
                b == '('.code.toByte() -> emit(tokens, TokenKind.LPAREN)
                b == ')'.code.toByte() -> emit(tokens, TokenKind.RPAREN)
                b.isAsciiDigit() || b == '.'.code.toByte() -> tokens.add(readNumber())
                b.isIdentStart() -> tokens.add(readIdent())
                else -> throw CalcException("unexpected character '${describeByte(b)}'", pos + 1)
            }
        }
        tokens.add(Token(TokenKind.EOF, col = bytes.size + 1))
        return tokens
    }

    private fun emit(tokens: MutableList<Token>, kind: TokenKind) {
        tokens.add(Token(kind, col = pos + 1))
        pos++
    }

    private fun readNumber(): Token {
        val start = pos
        var sawDigit = false
        while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
            sawDigit = true
            pos++
        }
        if (pos < bytes.size && bytes[pos] == '.'.code.toByte()) {
            pos++
            while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
                sawDigit = true
                pos++
            }
        }
        if (!sawDigit) {
            throw CalcException("invalid number literal", start + 1)
        }
        if (pos < bytes.size && (bytes[pos] == 'e'.code.toByte() || bytes[pos] == 'E'.code.toByte())) {
            val expStart = pos
            pos++
            if (pos < bytes.size && (bytes[pos] == '+'.code.toByte() || bytes[pos] == '-'.code.toByte())) {
                pos++
            }
            val digitsStart = pos
            while (pos < bytes.size && bytes[pos].isAsciiDigit()) {
                pos++
            }
            if (pos == digitsStart) {
                throw CalcException("invalid exponent in number literal", expStart + 1)
            }
        }
        val raw = String(bytes, start, pos - start, Charsets.UTF_8)
        val value = raw.toDoubleOrNull() ?: throw CalcException("invalid number literal", start + 1)
        if (!value.isFinite()) {
            throw CalcException("number literal out of range", start + 1)
        }
        if (pos < bytes.size && bytes[pos] == 'i'.code.toByte() &&
            (pos + 1 >= bytes.size || !bytes[pos + 1].isIdentPart())
        ) {
            pos++
            return Token(TokenKind.IMAG, value = value, col = start + 1)
        }
        return Token(TokenKind.NUMBER, value = value, col = start + 1)
    }

    private fun readIdent(): Token {
        val start = pos
        while (pos < bytes.size && bytes[pos].isIdentPart()) {
            pos++
        }
        val name = String(bytes, start, pos - start, Charsets.UTF_8)
        return Token(TokenKind.IDENT, text = name, col = start + 1)
    }

    private fun Byte.isAsciiDigit(): Boolean = this in '0'.code.toByte()..'9'.code.toByte()
    private fun Byte.isIdentStart(): Boolean =
        this in 'A'.code.toByte()..'Z'.code.toByte() ||
            this in 'a'.code.toByte()..'z'.code.toByte() ||
            this == '_'.code.toByte()

    private fun Byte.isIdentPart(): Boolean = isIdentStart() || isAsciiDigit()

    private fun describeByte(b: Byte): String = when (val v = b.toInt() and 0xFF) {
        in 0x20..0x7E -> v.toChar().toString()
        else -> String.format(Locale.ROOT, "0x%02x", v)
    }
}
