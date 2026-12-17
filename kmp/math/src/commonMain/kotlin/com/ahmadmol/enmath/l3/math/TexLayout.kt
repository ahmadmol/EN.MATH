package com.ahmadmol.enmath.l3.math

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.ahmadmol.enmath.l3.core.L3Colors
import com.ahmadmol.enmath.l3.core.L3Fonts
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/*
 * The CSS box model of `.m` (css/app.css «Maths») replayed in px: every element of math.js render() becomes a [Lay]
 * (border box, baseline, horizontal margins, align-self, vertical-align, transform) and the containers place their
 * items the way Blink lays out the inline-flex / flex-column / inline-grid / inline formatting contexts the CSS uses.
 * Measured against the site (headless Edge, getBoundingClientRect) to the pixel: font ascent/descent are rounded and
 * the half-leading floored like Blink, border widths snap to whole device pixels.
 */

/** font metrics (OS/2 typo, USE_TYPO_METRICS): STIX Two Math, IBM Plex Sans Arabic, Inter */
internal const val STIX_A = .762f
internal const val STIX_D = .238f
internal const val STIX_XH = .473f
/** STIX Two Math line gap (hhea / typo), em */
internal const val STIX_LG = .25f
internal const val PLEX_A = 1.085f
internal const val PLEX_D = .415f
internal const val INTER_A = 1984f / 2048f
internal const val INTER_D = 494f / 2048f

/** what a draw call may vary without a new layout */
internal class DrawK { var caretOn = true }

internal typealias DrawFn = DrawScope.(x: Float, y: Float, ww: Float, hh: Float, k: DrawK) -> Unit

/** one laid-out box: border-box size, baseline from its top, horizontal margins and the self-alignment flags */
internal class Lay(
    val w: Float,
    val h: Float,
    val base: Float,
    val ml: Float = 0f,
    val mr: Float = 0f,
    /** align-self: center (fr, sq, lm, lr, s-both, bo.int) */
    val center: Boolean = false,
    /** vertical-align: middle in an inline formatting context (fr, s-both, mbox, caret) */
    val mid: Boolean = false,
    /** transform: translateY (paint only) */
    val ty: Float = 0f,
    val caret: Boolean = false,
    val draw: DrawFn = { _, _, _, _, _ -> },
) {
    val ow get() = ml + w + mr
}

/** inherited style: font size (px), line-height, currentColor, and the descendant selectors that change sizes */
/** [w]: the inherited font-weight (`.m` inherits it: maths is bold inside bold text) */
internal data class Sty(val F: Float, val lh: Float, val col: Color, val inFr: Boolean = false, val inSBoth: Boolean = false, val w: FontWeight? = null)

internal class TexCtx(val tm: TextMeasurer, val d: Density, val f: L3Fonts, val c: L3Colors) {
    val dp = d.density
    private val cache = HashMap<String, TextLayoutResult>()

    /** a glyph run (cached): one line, natural line box */
    fun measure(s: String, fam: FontFamily, px: Float, weight: FontWeight? = null, italic: Boolean = false, auto: Boolean = false): TextLayoutResult {
        val key = "$s\u0000${fam.hashCode()}\u0000$px\u0000${weight?.weight}\u0000$italic\u0000$auto"
        return cache.getOrPut(key) {
            tm.measure(
                AnnotatedString(s),
                TextStyle(
                    fontFamily = fam, fontSize = with(d) { px.toSp() }, fontWeight = weight,
                    fontStyle = if (italic) FontStyle.Italic else null,
                    textDirection = if (auto) TextDirection.Content else TextDirection.Ltr,
                ),
                softWrap = false, maxLines = 1, constraints = Constraints(), layoutDirection = LayoutDirection.Ltr, density = d,
            )
        }
    }

    /**
     * Where a run's glyphs sit from its top. Compose reports the first baseline below the drawn one by half the font's
     * line gap (measured: STIX Two Math at 100 px draws at 89, reports 101.2); the other fonts have no line gap.
     */
    fun glyphBase(r: TextLayoutResult, fam: FontFamily?, px: Float): Float = r.firstBaseline - (if (fam == f.math) STIX_LG / 2f * px else 0f)

    /** Blink: ascent and descent rounded, half the leading floored */
    fun baseOf(F: Float, lh: Float, A: Float, D: Float): Float {
        val asc = round(A * F); val desc = round(D * F)
        return floor((lh * F - asc - desc) / 2f) + asc
    }

    /** a border width snapped like Blink: at least one device pixel, else whole device pixels */
    fun bw(v: Float) = if (v <= 0f) 0f else max(1f, floor(v))

    /* ── primitives ── */

    fun atom(
        s: String, st: Sty, fam: FontFamily = f.math, A: Float = STIX_A, D: Float = STIX_D, F: Float = st.F, lh: Float = st.lh,
        ml: Float = 0f, mr: Float = 0f, col: Color = st.col, center: Boolean = false, ty: Float = 0f, auto: Boolean = false,
    ): Lay {
        val r = measure(s, fam, F, weight = st.w, auto = auto)
        val w = if (s.isEmpty()) 0f else r.multiParagraph.intrinsics.maxIntrinsicWidth
        val b = baseOf(F, lh, A, D)
        val dx = if (auto) (r.size.width - w).coerceAtLeast(0f) else 0f
        return Lay(w, lh * F, b, ml, mr, center = center, ty = ty) { x, y, _, _, _ ->
            if (s.isNotEmpty()) drawText(r, col, Offset(x - dx, y + b - glyphBase(r, fam, F)))
        }
    }

    /**
     * a flex row. [align]: 'c' center, 'b' baseline, 's' stretch (normal). [justify]: justify-content: center.
     * Padding and the top / bottom borders (currentColor) are part of the box.
     */
    fun row(
        items: List<Lay>, align: Char, justify: Boolean = false,
        pl: Float = 0f, pt: Float = 0f, pr: Float = 0f, pb: Float = 0f, bt: Float = 0f, bb: Float = 0f, col: Color = Color.Unspecified,
        ml: Float = 0f, mr: Float = 0f, center: Boolean = false, mid: Boolean = false, ty: Float = 0f,
        under: (DrawScope.(x: Float, y: Float, ww: Float, hh: Float) -> Unit)? = null,
    ): Lay {
        val cw = items.sumOf { it.ow.toDouble() }.toFloat()
        val tops = FloatArray(items.size)
        val parts = if (align == 'b') items.filter { !it.center } else emptyList()
        val H: Float
        val cbase: Float
        var asc = 0f
        if (parts.isNotEmpty()) {
            asc = parts.maxOf { it.base }
            val desc = parts.maxOf { it.h - it.base }
            H = max(asc + desc, items.filter { it.center }.maxOfOrNull { it.h } ?: 0f)
            cbase = asc
        } else {
            H = items.maxOfOrNull { it.h } ?: 0f
            cbase = Float.NaN
        }
        fun topsFor(hh: Float) {
            items.forEachIndexed { i, it ->
                tops[i] = when {
                    align == 's' -> 0f
                    align == 'b' && !it.center -> asc - it.base
                    else -> (hh - it.h) / 2f
                }
            }
        }
        topsFor(H)
        val contentBase = if (!cbase.isNaN()) cbase else if (items.isEmpty()) H else tops[0] + items[0].base
        val w = pl + cw + pr
        val h = bt + pt + H + pb + bb
        val caret = items.any { it.caret }
        return Lay(w, h, bt + pt + contentBase, ml, mr, center, mid, ty, caret) { x, y, ww, hh, k ->
            under?.invoke(this, x, y, ww, hh)
            if (bt > 0f) drawRect(col, Offset(x, y), Size(ww, bt))
            if (bb > 0f) drawRect(col, Offset(x, y + hh - bb), Size(ww, bb))
            val ch = hh - bt - pt - pb - bb
            val t = FloatArray(items.size)
            items.forEachIndexed { i, it ->
                t[i] = when {
                    align == 's' -> 0f
                    align == 'b' && !it.center -> asc - it.base
                    else -> (ch - it.h) / 2f
                }
            }
            var cx = x + pl + if (justify) (ww - w) / 2f else 0f
            val cy = y + bt + pt
            items.forEachIndexed { i, it ->
                cx += it.ml
                it.draw(this, cx, cy + t[i] + it.ty, it.w, if (align == 's') ch else it.h, k)
                cx += it.w + it.mr
            }
        }
    }

    /** a flex column; [align] 's' stretch or 'c' center; [gap] between items */
    fun col(items: List<Lay>, align: Char, gap: Float = 0f, ml: Float = 0f, mr: Float = 0f, center: Boolean = false, mid: Boolean = false): Lay {
        val W = items.maxOfOrNull { it.ow } ?: 0f
        val H = items.sumOf { it.h.toDouble() }.toFloat() + gap * max(0, items.size - 1)
        val base = items.firstOrNull()?.base ?: H
        return Lay(W, H, base, ml, mr, center, mid, caret = items.any { it.caret }) { x, y, ww, _, k ->
            var cy = y
            items.forEach { it ->
                if (align == 's') it.draw(this, x + it.ml, cy + it.ty, ww - it.ml - it.mr, it.h, k)
                else it.draw(this, x + (ww - it.ow) / 2f + it.ml, cy + it.ty, it.w, it.h, k)
                cy += it.h + gap
            }
        }
    }

    /** an inline formatting context (one line box with the strut of [st]): items sit on the baseline or by their middle */
    fun inline(items: List<Lay>, st: Sty, ml: Float = 0f, mr: Float = 0f, under: (DrawScope.(x: Float, y: Float, ww: Float, hh: Float) -> Unit)? = null): Lay {
        val sb = baseOf(st.F, st.lh, STIX_A, STIX_D)
        val xh = STIX_XH * st.F
        var top = -sb
        var bot = st.lh * st.F - sb
        val tops = items.map { if (it.mid) -xh / 2f - it.h / 2f else -it.base }
        items.forEachIndexed { i, it -> top = min(top, tops[i]); bot = max(bot, tops[i] + it.h) }
        val w = items.sumOf { it.ow.toDouble() }.toFloat()
        return Lay(w, bot - top, -top, ml, mr, caret = items.any { it.caret }) { x, y, ww, hh, k ->
            under?.invoke(this, x, y, ww, hh)
            var cx = x
            items.forEachIndexed { i, it ->
                cx += it.ml
                it.draw(this, cx, y + tops[i] - top + it.ty, it.w, it.h, k)
                cx += it.w + it.mr
            }
        }
    }

    /* ── render(nodes) / node() ── */

    fun lays(list: List<N>, st: Sty): List<Lay> = ArrayList<Lay>().also { nodes(list, st, it) }

    private fun nodes(list: List<N>, st: Sty, out: MutableList<Lay>) {
        var prev: N? = null
        for (n in list) { node(n, prev, st, out); prev = n }
    }

    private fun isUnary(prev: N?) = prev == null || prev is N.Op || (prev is N.Del && (prev.v == "(" || prev.v == "[")) || prev is N.Punc

    private fun node(n: N, prev: N?, st: Sty, out: MutableList<Lay>) {
        val F = st.F
        when (n) {
            is N.Caret -> out += caret(st)
            is N.Bx -> out += mbox(st)
            is N.Hl -> {
                val o = hl
                val r = (o?.radius?.value ?: 4f) * dp; val s = (o?.spread?.value ?: 2f) * dp; val bg = o?.bg ?: c.accCont
                val ul = o?.under?.takeIf { it.isSpecified }
                val st2 = o?.fg?.takeIf { it.isSpecified }?.let { st.copy(col = it) } ?: st
                out += inline(lays(n.c, st2), st2, under = { x, y, ww, hh ->
                    drawRoundRect(bg, Offset(x - s, y - s), Size(ww + 2 * s, hh + 2 * s), CornerRadius(r + s))
                    // box-shadow: inset 0 -2px 0 <under>: a 2 px band along the bottom, inside the rounded border box
                    if (ul != null) clipPath(Path().apply { addRoundRect(RoundRect(x, y, x + ww, y + hh, CornerRadius(r))) }) {
                        drawRect(ul, Offset(x, y + hh - 2f * dp), Size(ww, 2f * dp))
                    }
                })
            }
            is N.Num -> out += atom(n.v, st)
            is N.Var -> out += atom(TexTables.ital(n.v), st)
            is N.Sym -> out += atom(n.v, st)
            is N.Punc -> out += atom(",", st, mr = .2f * F)
            is N.Text -> { val Ft = .82f * F; out += atom(n.v, st, f.body, PLEX_A, PLEX_D, F = Ft, ml = .3f * Ft, mr = .3f * Ft, auto = true) }
            is N.Rm -> out += inline(lays(n.c, st), st)
            is N.Grp -> nodes(n.c, st, out)
            is N.Op -> out += when {
                (n.raw == "-" || n.raw == "+" || n.v == "±") && isUnary(prev) -> atom(n.v, st, mr = .04f * F)
                n.rel -> atom(n.v, st, ml = .28f * F, mr = .28f * F)
                else -> atom(n.v, st, ml = .22f * F, mr = .22f * F)
            }
            is N.Fn -> out += atom(n.v, st, mr = .16f * F)
            is N.Del -> out += atom(n.v, st)
            is N.Frac -> out += frac(n, st)
            is N.Sqrt -> out += sqrt(n, st)
            is N.SS -> {
                node(n.b, prev, st, out)
                val afterInt = n.b is N.Big && n.b.int
                if (n.sup != null && n.sub != null) out += sBoth(n.sup, n.sub, st, afterInt)
                else if (n.sup != null) out += sUp(n.sup, st)
                else if (n.sub != null) out += sLo(n.sub, st)
            }
            is N.Over -> out += row(lays(n.c, st), 's', pt = .08f * F, bt = bw(.06f * F), col = st.col)
            is N.Vec -> {
                val colr = st.col
                out += row(lays(n.c, st), 's', pt = .3f * F, under = { x, y, ww, _ ->
                    drawRect(colr, Offset(x, y + .08f * F), Size(ww - .05f * F, .06f * F))
                    val p = Path().apply {
                        moveTo(x + ww - .26f * F, y - .02f * F); lineTo(x + ww, y + .11f * F); lineTo(x + ww - .26f * F, y + .24f * F); close()
                    }
                    drawPath(p, colr)
                })
            }
            is N.Lim -> {
                val s2 = st.copy(lh = 1.1f)
                val items = mutableListOf(atom("lim", s2))
                n.lo?.let { items += row(lays(it, s2.copy(F = .62f * F)), 'b') }
                out += col(items, 'c', mr = .18f * F, center = true)
            }
            is N.Big -> {
                if (n.int) {
                    val Fb = 1.55f * F
                    out += atom(n.v, st, F = Fb, lh = 1f, mr = .02f * Fb, center = true, ty = .04f * Fb)
                } else {
                    val s2 = st.copy(lh = 1.1f)
                    val items = mutableListOf<Lay>()
                    n.up?.let { items += row(lays(it, s2.copy(F = .62f * F)), 'b') }
                    items += atom(n.v, s2, F = 1.5f * F, lh = 1f)
                    n.lo?.let { items += row(lays(it, s2.copy(F = .62f * F)), 'b') }
                    out += col(items, 'c', mr = .18f * F, center = true)
                }
            }
            is N.LR -> out += lr(n, st)
            is N.Env -> out += env(n, st)
        }
    }

    private fun caret(st: Sty): Lay {
        val w = 2f * dp; val h = 1.15f * st.F; val pri = c.pri
        return Lay(w, h, h, 1f * dp, 1f * dp, mid = true, caret = true) { x, y, _, _, k ->
            if (k.caretOn) drawRect(pri, Offset(x, y), Size(w, h))
        }
    }

    private fun mbox(st: Sty): Lay {
        val w = .7f * st.F; val h = .9f * st.F; val ink = c.ink3; val sw = 1.5f * dp; val r = 3f * dp
        return Lay(w, h, h, .05f * st.F, .05f * st.F, mid = true) { x, y, _, _, _ ->
            drawRoundRect(
                ink, Offset(x + sw / 2, y + sw / 2), Size(w - sw, h - sw), CornerRadius(r - sw / 2),
                style = Stroke(sw, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2 * sw, sw))),
            )
        }
    }

    private fun frac(n: N.Frac, st: Sty): Lay {
        val Ff = st.F * (if (st.inFr) .86f else .92f)
        val s2 = st.copy(F = Ff, inFr = true)
        val pad = .18f * Ff; val g = .12f * Ff
        val num = row(lays(n.n, s2), 'b', justify = true, pl = pad, pr = pad, pb = g, bb = bw(.065f * Ff), col = st.col)
        val den = row(lays(n.d, s2), 'b', justify = true, pl = pad, pr = pad, pt = g)
        return col(listOf(num, den), 's', ml = .1f * Ff, mr = .1f * Ff, center = true, mid = true)
    }

    private fun sqrt(n: N.Sqrt, st: Sty): Lay {
        val F = st.F
        val sw = .62f * F
        val nat = sw * 40f / 12f
        val body = row(lays(n.b, st), 'b', pl = .08f * F, pt = .16f * F, pr = .12f * F, bt = bw(.065f * F), col = st.col)
        val idx = n.idx?.let { val si = st.copy(F = .55f * F); inline(lays(it, si), si) }
        val H = max(nat, body.h)
        val colr = st.col; val stroke = 1.4f * dp
        return Lay(sw + body.w, H, H, .06f * F, .06f * F, center = true, caret = body.caret || idx?.caret == true) { x, y, _, hh, k ->
            val p = Path().apply {
                moveTo(x + .5f / 12f * sw, y + 25f / 40f * hh); lineTo(x + 3.5f / 12f * sw, y + 23f / 40f * hh)
                lineTo(x + 7f / 12f * sw, y + 39f / 40f * hh); lineTo(x + 11.5f / 12f * sw, y + 1f / 40f * hh); lineTo(x + sw, y + 1f / 40f * hh)
            }
            drawPath(p, colr, style = Stroke(stroke, miter = 4f, cap = StrokeCap.Butt, join = StrokeJoin.Miter))
            body.draw(this, x + sw, y, body.w, hh, k)
            idx?.let { it.draw(this, x, y + .1f * .55f * F, it.w, it.h, k) }
        }
    }

    private fun sUp(g: List<N>, st: Sty): Lay {
        val Fu = if (st.inSBoth) st.F else .68f * st.F
        return row(lays(g, st.copy(F = Fu)), 'b', ml = .04f * Fu, ty = if (st.inSBoth) 0f else -.62f * Fu)
    }

    private fun sLo(g: List<N>, st: Sty): Lay {
        val Fl = if (st.inSBoth) st.F else .68f * st.F
        return row(lays(g, st.copy(F = Fl)), 'b', ty = if (st.inSBoth) 0f else .28f * Fl)
    }

    private fun sBoth(sup: List<N>, sub: List<N>, st: Sty, afterInt: Boolean): Lay {
        val Fb = st.F * (if (afterInt) .62f else .68f)
        val s2 = st.copy(F = Fb, lh = 1.05f, inSBoth = true)
        val up = row(lays(sup, s2), 'b', ml = .04f * Fb)
        val lo = row(lays(sub, s2), 'b')
        return if (afterInt) col(listOf(up, lo), 's', gap = .55f * Fb, ml = -.08f * Fb, mr = .28f * Fb, center = true, mid = true)
        else col(listOf(up, lo), 's', ml = .06f * Fb, center = true, mid = true)
    }

    private val DEL = mapOf(
        "(" to "M8 0 C2 6 2 34 8 40", ")" to "M2 0 C8 6 8 34 2 40", "[" to "M8 0 H3 V40 H8", "]" to "M2 0 H7 V40 H2", "|" to "M5 0 V40",
        "{" to "M8.5 0 C4.5 0 5 4 5 10 C5 16 5 19 1.5 20 C5 21 5 24 5 30 C5 36 4.5 40 8.5 40",
        "}" to "M1.5 0 C5.5 0 5 4 5 10 C5 16 5 19 8.5 20 C5 21 5 24 5 30 C5 36 5.5 40 1.5 40",
    )

    /** a delimiter svg (viewBox 0 0 10 40, preserveAspectRatio none, non-scaling 1.3 stroke) */
    private fun DrawScope.delim(d: String, x: Float, y: Float, w: Float, h: Float, colr: Color) {
        val src = DEL[d] ?: return
        val p = svgPath(src, x, y, w / 10f, h / 40f)
        drawPath(p, colr, style = Stroke(1.3f * dp, miter = 4f, cap = StrokeCap.Butt, join = StrokeJoin.Miter))
    }

    private fun lr(n: N.LR, st: Sty): Lay {
        val F = st.F
        val isTall = tall(n.c)
        val inner = row(lays(n.c, st), 'c', pl = .04f * F, pt = .05f * F, pr = .04f * F, pb = .05f * F)
        return lrBox(n.l, n.r, inner, isTall, st, centerInner = true)
    }

    /** `.lr`: [delim] [content] [delim], stretched to the taller of the content and the delimiters' natural height */
    private fun lrBox(l: String, r: String, inner: Lay, isTall: Boolean, st: Sty, centerInner: Boolean): Lay {
        val F = st.F
        val dw = (if (isTall) .4f else .32f) * F
        val hasL = l != "."; val hasR = r != "."
        val nat = if (hasL || hasR) dw * 4f else 0f
        val H = max(nat, inner.h)
        val pad = if (isTall) .1f * F else 0f
        val w = (if (hasL) dw else 0f) + inner.w + (if (hasR) dw else 0f)
        val base = pad + if (hasL) H else (if (centerInner) (H - inner.h) / 2f + inner.base else inner.base)
        val colr = st.col
        return Lay(w, H + 2 * pad, base, .04f * F, .04f * F, center = true, caret = inner.caret) { x, y, _, hh, k ->
            val ih = hh - 2 * pad
            var cx = x
            if (hasL) { delim(l, cx, y + pad, dw, ih, colr); cx += dw }
            inner.draw(this, cx, y + pad, inner.w, if (centerInner) ih else inner.h, k)
            cx += inner.w
            if (hasR) delim(r, cx, y + pad, dw, ih, colr)
        }
    }

    private fun env(n: N.Env, st: Sty): Lay {
        val F = st.F
        val cases = n.name == "cases"
        val cells = n.rows.map { r ->
            r.mapIndexed { j, cell ->
                val cs = if (cases && j > 0) st.copy(F = .9f * F, col = c.ink2) else st
                row(lays(cell, cs), 'b')
            }
        }
        val cols = cells.maxOfOrNull { it.size } ?: 0
        val colW = FloatArray(cols) { j -> cells.maxOf { r -> r.getOrNull(j)?.w ?: 0f } }
        val rowA = cells.map { r -> r.maxOfOrNull { it.base } ?: 0f }
        val rowH = cells.mapIndexed { i, r -> rowA[i] + (r.maxOfOrNull { it.h - it.base } ?: 0f) }
        val gr = (if (cases) .25f else .3f) * F
        val gc = (if (cases) .9f else .8f) * F
        val px = .2f * F; val py = .15f * F
        val gw = 2 * px + colW.sum() + gc * max(0, cols - 1)
        val gh = 2 * py + rowH.sum() + gr * max(0, cells.size - 1)
        val gbase = py + (rowA.firstOrNull() ?: 0f)
        val grid = Lay(gw, gh, gbase, caret = cells.any { r -> r.any { it.caret } }) { x, y, _, _, k ->
            var cy = y + py
            cells.forEachIndexed { i, r ->
                var cx = x + px
                r.forEachIndexed { j, cell ->
                    val dx = if (cases) 0f else (colW[j] - cell.w) / 2f
                    cell.draw(this, cx + dx, cy + rowA[i] - cell.base, cell.w, cell.h, k)
                    cx += colW[j] + gc
                }
                cy += rowH[i] + gr
            }
        }
        val L = mapOf("pmatrix" to "(", "bmatrix" to "[", "vmatrix" to "|", "cases" to "{", "matrix" to ".", "aligned" to ".")[n.name] ?: "."
        val R = mapOf("pmatrix" to ")", "bmatrix" to "]", "vmatrix" to "|")[n.name] ?: "."
        return lrBox(L, R, grid, true, st, centerInner = false)
    }

    /** .m-err: the source in red Inter .8em */
    fun err(src: String, st: Sty): Lay = atom(src, st, f.latin, INTER_A, INTER_D, F = .8f * st.F, col = c.bad)

    /** the whole `.m` (inline-flex, align-items center) */
    /** the `\hl` override of the layout in progress ([LocalHl]) */
    private var hl: HlStyle? = null

    fun layout(tex: String, F: Float, col: Color, weight: FontWeight? = null, hl: HlStyle? = null): Lay {
        val st = Sty(F, 1f, col, w = weight?.takeIf { it != FontWeight.Normal })
        this.hl = hl
        val items = try { lays(parseTex(tex), st) } catch (e: Exception) { listOf(err(tex, st)) } finally { this.hl = null }
        return row(items, 'c')
    }
}

/** a tiny SVG path reader (M L H V C Z, absolute) mapped through x0 + sx·x, y0 + sy·y */
internal fun svgPath(d: String, x0: Float, y0: Float, sx: Float, sy: Float): Path {
    val p = Path()
    val tok = Regex("""[MLHVCZmlhvcz]|-?\d*\.?\d+""").findAll(d).map { it.value }.toList()
    var i = 0
    var cmd = 'M'
    var cx = 0f; var cy = 0f
    fun num() = tok[i++].toFloat()
    while (i < tok.size) {
        val t = tok[i]
        if (t[0].isLetter()) { cmd = t[0]; i++; if (cmd == 'Z' || cmd == 'z') { p.close(); continue } }
        when (cmd) {
            'M' -> { cx = num(); cy = num(); p.moveTo(x0 + sx * cx, y0 + sy * cy); cmd = 'L' }
            'L' -> { cx = num(); cy = num(); p.lineTo(x0 + sx * cx, y0 + sy * cy) }
            'H' -> { cx = num(); p.lineTo(x0 + sx * cx, y0 + sy * cy) }
            'V' -> { cy = num(); p.lineTo(x0 + sx * cx, y0 + sy * cy) }
            'C' -> {
                val a = num(); val b = num(); val c2 = num(); val d2 = num(); cx = num(); cy = num()
                p.cubicTo(x0 + sx * a, y0 + sy * b, x0 + sx * c2, y0 + sy * d2, x0 + sx * cx, y0 + sy * cy)
            }
            'l' -> { cx += num(); cy += num(); p.lineTo(x0 + sx * cx, y0 + sy * cy) }
            'h' -> { cx += num(); p.lineTo(x0 + sx * cx, y0 + sy * cy) }
            'v' -> { cy += num(); p.lineTo(x0 + sx * cx, y0 + sy * cy) }
            else -> i++
        }
    }
    return p
}
