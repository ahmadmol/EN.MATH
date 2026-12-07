package com.ahmadmol.enmath.core.data

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction

/**
 * Repairs Arabic text that was saved after being decoded as Windows-1252 instead of UTF-8
 * (for example "Ø¯Ø±Ø³ Ù…ÙƒØªÙ…Ù„" instead of "درس مكتمل").
 *
 * Applied on read so that activity titles already stored by 1.1.1 display correctly
 * without rewriting user data. Text that is not provably mojibake is returned unchanged.
 */
object ArabicMojibake {
    private val cp1252: Charset = Charset.forName("windows-1252")

    fun repair(text: String): String {
        if (!looksBroken(text)) return text
        val bytes = ByteArray(text.length)
        for ((index, char) in text.withIndex()) {
            bytes[index] = toCp1252Byte(char) ?: return text
        }
        val decoded = try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes))
                .toString()
        } catch (_: CharacterCodingException) {
            return text
        }
        return if (decoded.any(::isArabic)) decoded else text
    }

    private fun looksBroken(text: String): Boolean =
        text.none(::isArabic) && text.windowed(2).any { it[0] == 'Ø' || it[0] == 'Ù' }

    private fun isArabic(char: Char): Boolean = char in '؀'..'ۿ'

    private fun toCp1252Byte(char: Char): Byte? {
        // Bytes 0x81, 0x8D, 0x8F, 0x90 and 0x9D have no Windows-1252 glyph and survive as C1 controls.
        if (char.code <= 0xFF && (char.code !in 0x80..0x9F || char.code in setOf(0x81, 0x8D, 0x8F, 0x90, 0x9D))) {
            return char.code.toByte()
        }
        val encoded = cp1252.newEncoder()
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .runCatching { encode(java.nio.CharBuffer.wrap(charArrayOf(char))) }
            .getOrNull() ?: return null
        return if (encoded.remaining() == 1) encoded.get() else null
    }
}
