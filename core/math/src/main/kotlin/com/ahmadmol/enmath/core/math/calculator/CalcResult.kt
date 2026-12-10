package com.ahmadmol.enmath.core.math.calculator

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.parse.ParseErrorCode
import java.math.BigDecimal

/** Why a calculation has no real value. Each code has one message key in the `calculator` bundle. */
enum class CalcErrorCode(val key: String) {
    SYNTAX("calc.error.syntax"),
    DIVISION_BY_ZERO("calc.error.division_by_zero"),
    SQRT_OF_NEGATIVE("calc.error.sqrt_of_negative"),
    EVEN_ROOT_OF_NEGATIVE("calc.error.even_root_of_negative"),
    NEGATIVE_BASE_POWER("calc.error.negative_base_power"),
    ZERO_POWER_ZERO("calc.error.zero_power_zero"),
    LOG_OF_NON_POSITIVE("calc.error.log_of_non_positive"),
    TAN_UNDEFINED("calc.error.tan_undefined"),
    COT_UNDEFINED("calc.error.cot_undefined"),
    INVERSE_TRIG_DOMAIN("calc.error.inverse_trig_domain"),
    FACTORIAL_DOMAIN("calc.error.factorial_domain"),
    COMBINATION_DOMAIN("calc.error.combination_domain"),
    OVERFLOW("calc.error.overflow"),
    UNKNOWN_VARIABLE("calc.error.unknown_variable"),
    NOT_A_NUMBER("calc.error.not_a_number")
}

sealed interface CalcResult {
    /**
     * A computed value.
     * @property exact canonical exact value (fraction, radical, π, e, special-angle value) when it has such a form and
     * it agreed with the independent decimal evaluation; null otherwise.
     * @property decimal the value to 34 significant digits.
     * @property degrees the result is an angle in degrees (asin, acos, atan in DEG); [display] appends `°`.
     * @property warnings parser hints for the student (`1/2x` read as `(1/2)·x`, …).
     */
    data class Value(
        val exact: Expr?,
        val decimal: BigDecimal,
        val exactText: String?,
        val decimalText: String,
        val decimalIsRounded: Boolean,
        val degrees: Boolean = false,
        val warnings: List<Message> = emptyList()
    ) : CalcResult {
        /** Text shown for [mode]; EXACT falls back to the decimal when there is no exact form. */
        fun display(mode: DisplayMode): String {
            val body = if (mode == DisplayMode.EXACT && exactText != null) exactText else decimalText
            return if (degrees) "$body°" else body
        }

        /** The decimal display is rounded, so the screen should show `≈`. */
        fun isApproximate(mode: DisplayMode): Boolean = (mode == DisplayMode.DECIMAL || exactText == null) && decimalIsRounded

        /** The display mode the S⇔D key switches to; null when both forms are the same text. */
        fun toggled(mode: DisplayMode): DisplayMode? {
            if (exactText == null || exactText == decimalText) return null
            return if (mode == DisplayMode.EXACT) DisplayMode.DECIMAL else DisplayMode.EXACT
        }
    }

    /**
     * No value. [start] and [end] locate the cause in the input (0-based, end exclusive); [message] is localized.
     * For [CalcErrorCode.SYNTAX], [parseCode] is the parser's own code.
     */
    data class Error(val code: CalcErrorCode, val start: Int, val end: Int, val message: Message, val parseCode: ParseErrorCode? = null) :
        CalcResult {
        fun text(lang: Lang): String = message.text(lang)
    }
}
