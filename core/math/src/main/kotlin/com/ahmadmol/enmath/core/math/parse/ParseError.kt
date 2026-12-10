package com.ahmadmol.enmath.core.math.parse

import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText

enum class ParseErrorCode(val key: String) {
    EMPTY("parse.empty"),
    UNEXPECTED_CHAR("parse.unexpected_char"),
    UNEXPECTED_TOKEN("parse.unexpected_token"),
    MISSING_OPERAND("parse.missing_operand"),
    MISSING_CLOSE("parse.missing_close"),
    UNMATCHED_CLOSE("parse.unmatched_close"),
    ABS_NOT_CLOSED("parse.abs_not_closed"),
    UNKNOWN_NAME("parse.unknown_name"),
    ARITY("parse.arity"),
    BAD_NUMBER("parse.bad_number"),
    ARABIC_LETTER("parse.arabic_letter"),
    BAD_INTERVAL("parse.bad_interval"),
    TOO_DEEP("parse.too_deep")
}

/** A parse error located in the input, with a message in Arabic and English. */
data class ParseError(val code: ParseErrorCode, val start: Int, val end: Int, val args: Map<String, String> = emptyMap()) {
    fun message(lang: Lang): String = MathText.format(code.key, lang, args + ("pos" to (start + 1).toString()))
}

internal class ParseException(val error: ParseError) : RuntimeException(error.code.key)

/** Something the parser accepted but that students often mean differently; the UI may ask to confirm. */
enum class ParseWarning(val key: String) {
    IMPLICIT_AFTER_DIVISION("parse.warn.implicit_after_division"),
    ROOT_BEFORE_PRODUCT("parse.warn.root_before_product"),
    EXPONENT_BEFORE_PRODUCT("parse.warn.exponent_before_product"),

    /** `ln(x)^2`: the power of the logarithm, or the logarithm of the power? */
    LOG_POWER("parse.warn.log_power")
}

sealed interface ParseResult {
    data class Ok(val node: Node, val warnings: List<Pair<ParseWarning, Int>> = emptyList()) : ParseResult
    data class Failed(val error: ParseError) : ParseResult
}
