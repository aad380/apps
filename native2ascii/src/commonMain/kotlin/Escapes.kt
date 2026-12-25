/** Replaces every UTF-16 code unit above U+007F with a `\uXXXX` escape. */
fun escapeToAscii(text: String): String = buildString(text.length) {
    for (c in text) if (c > '\u007f') appendEscape(c) else append(c)
}

/**
 * Replaces `\uXXXX` escapes with the characters they stand for.
 *
 * A character that [canEncode] rejects stays (or becomes) an escape, so nothing is lost.
 * As in the JDK tool, a backslash takes the next character with it: `\\u0041` is left as it is.
 */
fun unescapeFromAscii(text: String, canEncode: (String) -> Boolean): String = buildString(text.length) {
    var i = 0
    while (i < text.length) {
        val unit = readUnit(text, i)
        if (unit == null) {
            // A backslash that does not start a valid escape.
            append(text[i++])
            if (i < text.length && text[i] <= '\u007f') append(text[i++])
            continue
        }
        i += unit.length

        // Characters outside the BMP are two code units, and can only be encoded together.
        val low = if (unit.char.isHighSurrogate() && i < text.length) {
            readUnit(text, i)?.takeIf { it.char.isLowSurrogate() }
        } else {
            null
        }
        if (low != null) i += low.length

        val character = if (low == null) unit.char.toString() else "${unit.char}${low.char}"
        val encodable = if (low == null && unit.char.isSurrogate()) false else canEncode(character)
        if (encodable) append(character) else character.forEach { appendEscape(it) }
    }
}

private class CodeUnit(val char: Char, val length: Int)

/** Reads a plain character or an escape at [index]; null if there is a backslash but no valid escape. */
private fun readUnit(text: String, index: Int): CodeUnit? {
    if (text[index] != '\\') return CodeUnit(text[index], 1)
    if (index + 6 > text.length || text[index + 1] != 'u') return null
    var code = 0
    for (i in index + 2 until index + 6) {
        val digit = text[i].digitToIntOrNull(16) ?: return null
        code = code * 16 + digit
    }
    return CodeUnit(code.toChar(), 6)
}

private fun StringBuilder.appendEscape(c: Char) {
    append("\\u").append(c.code.toString(16).padStart(4, '0'))
}
