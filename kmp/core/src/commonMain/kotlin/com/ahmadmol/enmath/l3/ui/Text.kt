package com.ahmadmol.enmath.l3.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Colors

/** CSS currentColor: the ink that text and icons inherit. */
val LocalInk = compositionLocalOf { Color.Unspecified }

/** the inherited text style (font, size, line height) */
val LocalTs = compositionLocalOf { TextStyle.Default }

/** the colour of a CSS colour class: cp c2 c3 cok cbad cgold cgem cacc chint */
fun L3Colors.cls(c: String): Color? = when (c) {
    "cp" -> pri; "c2" -> ink2; "c3" -> ink3; "cok" -> ok; "cbad" -> bad; "cgold" -> gold; "cgem" -> gem; "cacc" -> acc; "chint" -> hint
    "ink" -> ink; "inv" -> inkInv; "onpri" -> onPri
    else -> null
}

/* D-007(a) bidi guard: math-like Latin runs inside Arabic are isolated as LTR islands (EM.bidi). */
private val BIDI_RUN = Regex("""[0-9A-Za-z√π∞(|−-][0-9A-Za-z√π∞²³ⁿ′'.,+−×÷=≠<>≤≥/()|^ -]*[0-9A-Za-z√π∞²³′)|]""")
private val BIDI_OP = Regex("""[=+−×÷<>≤≥≠/()|^-]|\d\s+\d""")
fun bidi(s: String): String {
    if (EM.st.lang != "ar" || (!BIDI_OP.containsMatchIn(s) && '√' !in s) || s.none { it.isLetterOrDigit() && it.code < 128 }) return s
    // a short signed number ("−1") is isolated too, or an RTL paragraph shows it as "1−"; so is a root ("√3", else "3√")
    return BIDI_RUN.replace(s) { m ->
        val signed = m.value.length >= 2 && (m.value[0] == '−' || m.value[0] == '-') && m.value[1].isDigit()
        val root = '√' in m.value && m.value.length >= 2
        if (!root && ((m.value.length < 3 && !signed) || !BIDI_OP.containsMatchIn(m.value))) m.value else "⁦${m.value}⁩"
    }
}

/**
 * Rich text, the way the HTML screens wrote it, in a small markup:
 *  - `$tex$` inline maths (EM.M)
 *  - `**bold**` (600)
 *  - `` `12` `` a number (.num: Inter, tabular)
 *  - `{cp b|text}` classes: colour classes (cp c2 c3 cok cbad cgold cgem cacc chint), b (bold), num, m (500)
 * Arabic math-like runs are bidi-isolated automatically.
 */
@Composable
fun Tx(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTs.current,
    color: Color = Color.Unspecified,
    align: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
) {
    val ink = if (color != Color.Unspecified) color else if (style.color != Color.Unspecified) style.color else LocalInk.current.takeIf { it != Color.Unspecified } ?: L3.c.ink
    // CSS takes a paragraph's direction from the document (dir=rtl / ltr), never from its first strong letter;
    // Compose's default would turn a line that starts with a formula or a Latin word into an LTR paragraph
    val dir = if (style.textDirection != TextDirection.Unspecified) style.textDirection else if (EM.st.lang == "ar") TextDirection.Rtl else TextDirection.Ltr
    val st = style.copy(color = ink, textDirection = dir).let { if (align != null) it.copy(textAlign = align) else it }
    val plain = '$' !in text && '*' !in text && '`' !in text && '{' !in text
    if (plain) {
        BasicText(bidi(text), modifier, st, maxLines = maxLines, overflow = overflow, softWrap = softWrap)
        return
    }
    val c = L3.c
    val numStyle = SpanStyle(fontFamily = L3.f.latin, fontFeatureSettings = "tnum")
    val maths = MATH_RE.findAll(text).map { it.groupValues[1] }.toList()
    val phs = maths.map { MathHook.inline(it, st, ink) }
    val ann: AnnotatedString = buildAnnotatedString {
        var i = 0
        var k = 0
        var bold = false
        val seg = StringBuilder()
        fun flush() {
            if (seg.isEmpty()) return
            val s = bidi(seg.toString()); seg.clear()
            if (bold) withStyle(SpanStyle(fontWeight = FontWeight.W600)) { append(s) } else append(s)
        }
        while (i < text.length) {
            val ch = text[i]
            when {
                ch == '$' && text.indexOf('$', i + 1) > i + 1 -> {
                    flush()
                    val e = text.indexOf('$', i + 1)
                    appendInlineContent("m$k", "\uFFFC"); k++  // an inline formula is an atomic inline: one neutral object (U+FFFC) to the bidi algorithm, as in the browser
                    i = e + 1
                }
                ch == '*' && text.startsWith("**", i) -> { flush(); bold = !bold; i += 2 }
                ch == '`' && text.indexOf('`', i + 1) > i -> {
                    flush()
                    val e = text.indexOf('`', i + 1)
                    withStyle(numStyle) { append(text.substring(i + 1, e)) }
                    i = e + 1
                }
                ch == '{' && text.indexOf('|', i) > i && text.indexOf('}', i) > text.indexOf('|', i) -> {
                    flush()
                    val bar = text.indexOf('|', i)
                    val e = text.indexOf('}', bar)
                    var sp = SpanStyle()
                    text.substring(i + 1, bar).split(' ').forEach { cl ->
                        c.cls(cl)?.let { sp = sp.merge(SpanStyle(color = it)) }
                        when (cl) {
                            "b" -> sp = sp.merge(SpanStyle(fontWeight = FontWeight.W600))
                            "bb" -> sp = sp.merge(SpanStyle(fontWeight = FontWeight.W700))
                            "m" -> sp = sp.merge(SpanStyle(fontWeight = FontWeight.W500))
                            "num" -> sp = sp.merge(numStyle)
                        }
                    }
                    withStyle(sp) { append(bidi(text.substring(bar + 1, e))) }
                    i = e + 1
                }
                else -> { seg.append(ch); i++ }
            }
        }
        flush()
    }
    // which formula each place gets: its own, except where the platform hands a right-to-left line's places out backwards
    var places by remember(text, st) { mutableStateOf<Pair<List<Int>, AnnotatedString>?>(null) }
    val fix = reversesInline && dir == TextDirection.Rtl && phs.size > 1
    val content = phs.indices.associate { j -> val (ph, draw) = phs[places?.first?.get(j) ?: j]; "m$j" to InlineTextContent(ph) { draw() } }
    val line = st.lineHeight.let { if (it.isEm) it.value else if (it.isSp && st.fontSize.isSp) it.value / st.fontSize.value else Float.MAX_VALUE }
    val tall = fixedLines && phs.any { (ph, _) -> ph.height.value > line }
    BasicText(places?.second ?: ann, modifier, if (tall) st.copy(lineHeight = TextUnit.Unspecified) else st, maxLines = maxLines, overflow = overflow, softWrap = softWrap, inlineContent = content,
        onTextLayout = if (!fix) null else { l ->
            // the lines stay as they were first broken: the formulas that change places have other widths
            if (places == null && l.lineCount > 0) places = ann.text.indices.filter { ann.text[it] == '\uFFFC' }.withIndex().groupBy { l.getLineForOffset(it.value) }.values.flatMap { line -> line.map { it.index }.reversed() } to
                buildAnnotatedString { for (n in 0 until l.lineCount) { if (n > 0) append("\n"); append(ann.subSequence(l.getLineStart(n), l.getLineEnd(n)).let { if (it.text.endsWith("\n")) it.subSequence(0, it.length - 1) else it }) } }
        },
    )
}

/**
 * Android gives every line of a paragraph the same height, so a line with a fraction does not grow and the next line is drawn
 * over it. Such a paragraph uses the font's own line height there, which does grow.
 */
internal expect val fixedLines: Boolean

/** Skia (the desktop renders) gives the formulas of one right-to-left line their places from left to right, so the line reads backwards */
internal expect val reversesInline: Boolean

private val MATH_RE = Regex("""\$([^$]+)\$""")
