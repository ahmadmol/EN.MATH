package com.ahmadmol.enmath.l3.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.L3

/**
 * The maths typesetter lives in :math (js/math.js); it installs itself here so that every module can write maths
 * without depending on it: M(tex), MB(tex) and `$tex$` inside Tx.
 */
object MathHook {
    var m: @Composable (tex: String, modifier: Modifier, size: TextUnit, color: Color) -> Unit = { tex, modifier, size, color ->
        BasicText(
            plainTex(tex), modifier,
            style = TextStyle(
                fontFamily = L3.f.math,
                fontSize = if (size == TextUnit.Unspecified) L3.t.sz(16f * 1.12f) else size,
                color = if (color == Color.Unspecified) L3.c.mathInk else color,
            ),
        )
    }
    var inline: @Composable (tex: String, style: TextStyle, color: Color) -> Pair<Placeholder, @Composable () -> Unit> = { tex, _, color ->
        val w = (plainTex(tex).length * 0.62f * 1.12f).coerceAtLeast(.6f)
        Placeholder(w.em, 1.35.em, PlaceholderVerticalAlign.TextCenter) to @Composable { M(tex, color = color) }
    }
}

/** EM.M(tex): inline maths (STIX, LTR, 1.12em of the surrounding text, math-ink) */
@Composable
fun M(tex: String, modifier: Modifier = Modifier, size: TextUnit = TextUnit.Unspecified, color: Color = Color.Unspecified) =
    MathHook.m(tex, modifier, size, color)

/** EM.MB(tex): display maths (.mb), centred on its own line, --t-math (26) by default */
@Composable
fun MB(tex: String, modifier: Modifier = Modifier, size: TextUnit = TextUnit.Unspecified, color: Color = Color.Unspecified) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        MathHook.m(tex, Modifier, if (size == TextUnit.Unspecified) L3.t.math else size, color)
    }
}

/** the TeX source as plain text (fallback and speech) */
fun plainTex(tex: String): String = tex.replace(Regex("""\\(frac|dfrac)\{([^{}]*)\}\{([^{}]*)\}"""), "$2/$3")
    .replace(Regex("""\\(left|right|,|;|!|quad)"""), "").replace("\\times", "×").replace("\\div", "÷").replace("\\le", "≤").replace("\\ge", "≥")
    .replace("\\ne", "≠").replace("\\infty", "∞").replace("\\to", "→").replace("\\pi", "π").replace("\\sqrt", "√").replace("\\lim", "lim")
    .replace("\\", "").replace("{", "").replace("}", "")
