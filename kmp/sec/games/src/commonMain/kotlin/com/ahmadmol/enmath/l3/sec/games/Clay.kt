package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.round
import kotlin.math.sin

/* The art.js school in Canvas: key light top-left, deep-tone extrusion, contact shadows, no outlines.
   Fills are the prototype's shared gradients (url(#ar|av|ad|ah-<mat>), a-shadow, a-gold-glow), drawn in the shape's
   bounding box exactly like SVG objectBoundingBox gradients. Coordinates are the SVG's own (viewBox units). */

internal sealed interface Fl
internal class FS(val c: Color) : Fl
internal class FG(val m: String, val k: Char) : Fl
internal object FShadow : Fl
internal object FGold : Fl

internal fun fl(m: String, k: Char = 'r'): Fl = FG(m, k)
internal val Color.f: Fl get() = FS(this)

private val pathCache = HashMap<String, Path>()
internal fun svgPath(d: String): Path = pathCache.getOrPut(d) { PathParser().parsePathString(d).toPath() }

/** number for generated path data (no exponents) */
internal fun n(v: Float): String = (round(v * 100f) / 100f).let { if (it == -0f) 0f else it }.toString()

internal class Clay(val d: DrawScope, private val tm: TextMeasurer?, private val math: FontFamily?, private val latin: FontFamily?) {

    private fun unitBrush(f: Fl): Brush = when (f) {
        is FG -> {
            val (l, b, s) = PAL.getValue(f.m)
            when (f.k) {
                'v' -> Brush.linearGradient(0f to l, .42f to b, 1f to s, start = Offset(0f, 0f), end = Offset(0f, 1f))
                'd' -> Brush.linearGradient(0f to l, .5f to b, 1f to s, start = Offset(.1f, 0f), end = Offset(.9f, 1f))
                'h' -> Brush.linearGradient(0f to s, .28f to l, .62f to b, 1f to s, start = Offset(0f, 0f), end = Offset(1f, 0f))
                // radial cx .36 cy .3 r .82, focus .32/.24 (focus approximated at the centre's light side)
                else -> Brush.radialGradient(0f to l, .5f to b, 1f to s, center = Offset(.345f, .275f), radius = .82f)
            }
        }
        FShadow -> Brush.radialGradient(0f to Color.Black.copy(alpha = .3f), .55f to Color.Black.copy(alpha = .12f), 1f to Color.Black.copy(alpha = 0f), center = Offset(.5f, .5f), radius = .5f)
        FGold -> Brush.radialGradient(0f to Color(0xFFFFE7A0).copy(alpha = .9f), 1f to Color(0xFFFFE7A0).copy(alpha = 0f), center = Offset(.5f, .5f), radius = .5f)
        is FS -> androidx.compose.ui.graphics.SolidColor(f.c)
    }

    /** fill a path with a colour or a bounding-box gradient */
    fun fill(p: Path, f: Fl, a: Float = 1f) {
        if (a <= 0f) return
        if (f is FS) { d.drawPath(p, f.c, alpha = a); return }
        val b = p.getBounds()
        if (b.width <= 0f || b.height <= 0f) return
        val q = Path().apply { addPath(p, Offset(-b.left, -b.top)) }
        q.transform(Matrix().apply { scale(1f / b.width, 1f / b.height) })
        d.withTransform({ translate(b.left, b.top); scale(b.width, b.height, Offset.Zero) }) { drawPath(q, unitBrush(f), alpha = a) }
    }

    fun rr(x: Float, y: Float, w: Float, h: Float, r: Float) = Path().apply { addRoundRect(RoundRect(x, y, x + w, y + h, CornerRadius(r.coerceAtMost(minOf(w, h) / 2)))) }
    fun R(x: Float, y: Float, w: Float, h: Float, r: Float, f: Fl, a: Float = 1f) = fill(rr(x, y, w, h, r), f, a)
    fun R(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color, a: Float = 1f) = R(x, y, w, h, r, FS(c), a)
    fun RS(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color, sw: Float, a: Float = 1f) =
        d.drawPath(rr(x, y, w, h, r), c, alpha = a, style = Stroke(sw))
    fun E(x: Float, y: Float, rx: Float, ry: Float, f: Fl, a: Float = 1f) = fill(Path().apply { addOval(Rect(x - rx, y - ry, x + rx, y + ry)) }, f, a)
    fun E(x: Float, y: Float, rx: Float, ry: Float, c: Color, a: Float = 1f) = E(x, y, rx, ry, FS(c), a)
    fun C(x: Float, y: Float, r: Float, f: Fl, a: Float = 1f) = E(x, y, r, r, f, a)
    fun C(x: Float, y: Float, r: Float, c: Color, a: Float = 1f) = E(x, y, r, r, FS(c), a)
    fun CS(x: Float, y: Float, r: Float, c: Color, sw: Float, a: Float = 1f, dash: FloatArray? = null) =
        d.drawCircle(c, r, Offset(x, y), alpha = a, style = Stroke(sw, pathEffect = dash?.let { PathEffect.dashPathEffect(it) }))
    fun Pa(p: String, f: Fl, a: Float = 1f, tx: Float = 0f, ty: Float = 0f) {
        if (tx != 0f || ty != 0f) d.translate(tx, ty) { this@Clay.fill(svgPath(p), f, a) } else fill(svgPath(p), f, a)
    }
    fun Pa(p: String, c: Color, a: Float = 1f, tx: Float = 0f, ty: Float = 0f) = Pa(p, FS(c), a, tx, ty)
    fun Ln(p: String, c: Color, w: Float = 2f, a: Float = 1f, dash: FloatArray? = null, tx: Float = 0f, ty: Float = 0f) {
        val st = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash?.let { PathEffect.dashPathEffect(it) })
        if (tx != 0f || ty != 0f) d.translate(tx, ty) { drawPath(svgPath(p), c, alpha = a, style = st) } else d.drawPath(svgPath(p), c, alpha = a, style = st)
    }

    /** SVG <text>: [anchor] -1 start · 0 middle · 1 end; y is the baseline */
    fun Tx(x: Float, y: Float, s: String, c: Color, fs: Float, ital: Boolean = false, w: Int = 400, a: Float = 1f, anchor: Int = 0, lat: Boolean = false, halo: Color? = null, haloW: Float = 0f) {
        val m = tm ?: return
        val px = fs / (d.density * d.fontScale)
        val st = TextStyle(fontFamily = if (lat) latin else math, fontSize = px.sp, fontStyle = if (ital) FontStyle.Italic else FontStyle.Normal, fontWeight = FontWeight(w), color = c, textDirection = TextDirection.Ltr)
        val lr = m.measure(s, st, softWrap = false)
        val x0 = when (anchor) { 0 -> x - lr.size.width / 2f; 1 -> x - lr.size.width; else -> x }
        val tl = Offset(x0, y - lr.firstBaseline)
        if (halo != null) d.drawText(lr, color = halo, topLeft = tl, alpha = a, drawStyle = Stroke(haloW, join = StrokeJoin.Round))
        // Fill and the colour explicitly: on Android the layout keeps the halo call's stroke and colour otherwise
        d.drawText(lr, color = c, topLeft = tl, alpha = a, drawStyle = Fill)
    }

    fun rot(a: Float, x: Float, y: Float, block: () -> Unit) { d.rotate(a, Offset(x, y)) { block() } }
    fun mv(x: Float, y: Float, block: () -> Unit) { d.translate(x, y) { block() } }

    /* ── kit (games.js art kit) ── */
    fun sh(x: Float, y: Float, rx: Float, ry: Float, k: Float = 1f) = E(x, y, rx, ry, FShadow, k)
    fun hiE(x: Float, y: Float, rx: Float, ry: Float, a: Float = -35f, o: Float = .5f) = rot(a, x, y) { E(x, y, rx, ry, WH, o) }
    fun hiC(x: Float, y: Float, w: Float, h: Float, o: Float = .45f) = R(x, y, w, h, h / 2, WH, o)
    fun ball(x: Float, y: Float, r: Float, m: String, o: Float = .55f) { C(x, y, r, fl(m)); hiE(x - r * .34f, y - r * .42f, r * .34f, r * .19f, -35f, o) }
    fun slab(x: Float, y: Float, w: Float, h: Float, m: String, dd: Float = 4f, r: Float = 7f, k: Char = 'd') { R(x + dd * .7f, y + dd, w, h, r, pc(m, 3)); R(x, y, w, h, r, fl(m, k)) }
    fun tile(x: Float, y: Float, s: Float, m: String, inner: () -> Unit = {}) { slab(x, y, s, s, m, s * .13f, s * .27f); hiC(x + s * .2f, y + s * .1f, s * .38f, s * .1f); inner() }
    fun tileT(x: Float, y: Float, s: Float, m: String, tx: String, col: Color = WH, fs: Float = s * .55f, ital: Boolean = false) =
        tile(x, y, s, m) { Tx(x + s / 2, y + s / 2 + fs * .34f, tx, col, fs, ital) }
    fun fracT(x: Float, y: Float, s: Float, m: String, a: String, b: String, col: Color = WH) {
        val fs = s * .36f
        tile(x, y, s, m) { Tx(x + s / 2, y + s * .44f, a, col, fs); R(x + s * .3f, y + s * .5f, s * .4f, max(1.2f, s * .05f), .6f, col); Tx(x + s / 2, y + s * .87f, b, col, fs) }
    }
    fun spk(x: Float, y: Float, s: Float, c: Color, a: Float = 1f) {
        val q = s * .17f
        Pa("M${n(x)} ${n(y - s)}Q${n(x + q)} ${n(y - q)} ${n(x + s)} ${n(y)}Q${n(x + q)} ${n(y + q)} ${n(x)} ${n(y + s)}Q${n(x - q)} ${n(y + q)} ${n(x - s)} ${n(y)}Q${n(x - q)} ${n(y - q)} ${n(x)} ${n(y - s)}Z", c, a)
    }
    fun crv(p: String, m: String, w: Float = 3.4f) { Ln(p, pc(m, 3), w, tx = .8f, ty = 1.3f); Ln(p, pc(m, 1), w) }
    fun head(x: Float, y: Float, ang: Float, s: Float, c: Color, a: Float = 1f) {
        val r = ang * PI.toFloat() / 180f; val ux = cos(r); val uy = sin(r); val bx = x - ux * s; val by = y - uy * s; val w = s * .58f
        Pa("M${n(x)} ${n(y)}L${n(bx - uy * w)} ${n(by + ux * w)}L${n(bx + uy * w)} ${n(by - ux * w)}Z", c, a)
    }
    fun check(x: Float, y: Float, s: Float, col: Color = WH, w: Float = 2f) = Ln("M${n(x - s)} ${n(y)}l${n(s * .7f)} ${n(s * .7f)} ${n(s * 1.3f)} ${n(-s * 1.4f)}", col, w)
    fun pin(x: Float, tip: Float, r: Float, m: String) {
        val cy = tip - r * 2
        val p = "M${n(x)} ${n(tip)}C${n(x - r * .45f)} ${n(tip - r * .8f)} ${n(x - r)} ${n(cy + r * .8f)} ${n(x - r)} ${n(cy)}A${n(r)} ${n(r)} 0 1 1 ${n(x + r)} ${n(cy)}C${n(x + r)} ${n(cy + r * .8f)} ${n(x + r * .45f)} ${n(tip - r * .8f)} ${n(x)} ${n(tip)}Z"
        Pa(p, pc(m, 3), tx = 1.6f, ty = 2f); Pa(p, fl(m)); C(x, cy, r * .4f, fl("cream")); hiE(x - r * .48f, cy - r * .45f, r * .32f, r * .17f, -40f, .55f)
    }
    fun coin(x: Float, y: Float, r: Float, m: String, face: String, tx: String, tc: Color, fs: Float) {
        C(x + r * .13f, y + r * .18f, r, pc(m, 3)); C(x, y, r, fl(m)); C(x, y, r * .72f, pc(m, 3), .35f); C(x + r * .03f, y + r * .04f, r * .68f, fl(face))
        hiE(x - r * .45f, y - r * .52f, r * .3f, r * .13f, -38f, .6f); Tx(x, y + fs * .34f, tx, tc, fs)
    }
    fun link(x1: Float, y1: Float, x2: Float, y2: Float, m: String, h: Float = 9f, w: Float = 3.2f) {
        val cx = (x1 + x2) / 2; val cy = (y1 + y2) / 2; val len = hypot(x2 - x1, y2 - y1); val a = atan2(y2 - y1, x2 - x1) * 180f / PI.toFloat()
        rot(a, cx, cy) {
            mv(.6f, 1f) { RS(cx - len / 2, cy - h / 2, len, h, h / 2, pc(m, 3), w) }
            RS(cx - len / 2, cy - h / 2, len, h, h / 2, pc(m, 1), w)
        }
    }
    fun doorD(x: Float, y: Float, w: Float, h: Float) = "M${n(x)} ${n(y + h)}V${n(y + w / 2)}a${n(w / 2)} ${n(w / 2)} 0 0 1 ${n(w)} 0V${n(y + h)}z"
    fun door(x: Float, y: Float, w: Float, h: Float, m: String) { Pa(doorD(x, y, w, h), pc(m, 3), tx = 1f, ty = 1.2f); Pa(doorD(x, y, w, h), fl(m, 'v')); C(x + w * .74f, y + h * .62f, .9f, pc("saffron", 0)) }
}

internal fun starD(x: Float, y: Float, r1: Float, r2: Float): String =
    "M" + (0 until 10).joinToString("L") { i -> val r = if (i % 2 == 1) r2 else r1; val a = (-90f + i * 36f) * PI.toFloat() / 180f; "${n(x + r * cos(a))} ${n(y + r * sin(a))}" } + "Z"

/* ═══════════ medal: ribbon in the game's two materials, a bronze / silver / gold disc with an embossed star (viewBox 60 × 76) ═══════════ */
internal fun Clay.medal(tier: Int, g: String) {
    val met = listOf("camel", "slate", "brass")[(tier - 1).coerceIn(0, 2)]; val a = GCM[g] ?: "indigo"; val b = GC2M[g] ?: "saffron"; val st = starD(30f, 51f, 9f, 4f)
    sh(30f, 73f, 15f, 2.4f, .7f)
    Pa("M16 2h11l8 30H24z", fl(a, 'v')); Pa("M44 2H33l-8 30h11z", fl(b, 'v')); Pa("M27 2h6l-3 9z", pc(a, 3), .45f)
    C(32.2f, 53f, 19f, pc(met, 3)); C(30f, 50.5f, 19f, fl(met)); C(30f, 50.5f, 14f, pc(met, 2), .6f); C(30.5f, 51.2f, 13f, fl(met))
    Pa(st, pc(met, 3), .45f, .7f, 1f); Pa(st, pc(met, 0))
    hiE(22.5f, 40f, 6f, 2.6f, -35f, .6f)
}

/* ═══════════ intro how-to diagrams: three per game (viewBox 64 × 44); [cur] is the themed neutral ink ═══════════ */
private const val AXP = "M4 38H60M14 42V4"
private const val MC = "M6 36Q32 -8 58 36"

private fun Clay.miniBal(tilt: Float, a: String, b: String, ok: Boolean = false, down: Boolean = false) {
    fun pan(x: Float) { Ln("M${n(x)} 14L${n(x - 7)} 25M${n(x)} 14L${n(x + 7)} 25", pc("slate", 2), .8f); Pa("M${n(x - 8)} 25h16a8 4 0 0 1-16 0z", fl("brass", 'v')) }
    sh(32f, 41f, 15f, 2f); R(24f, 36f, 16f, 4f, 2f, fl("brass", 'v')); R(30.5f, 14f, 3f, 23f, 1.5f, fl("slate", 'h'))
    rot(tilt, 32f, 14f) { R(8f, 12f, 48f, 3.6f, 1.8f, fl("brass", 'v')); pan(13f); pan(51f); tileT(7.5f, 13f, 11f, "jade", a, WH, 8f, true); tileT(45.5f, 13f, 11f, "coral", b, WH, 7f) }
    ball(32f, 13.8f, 2.8f, "brass")
    if (ok) { ball(56f, 6f, 5f, "jade", .4f); check(56f, 6.3f, 2.2f, WH, 1.5f) }
    if (down) { Ln("M60 26v8", pc("coral", 1), 1.6f); head(60f, 38f, 90f, 3.6f, pc("coral", 1)) }
}

private fun Clay.miniBoat(x: Float, y: Float) {
    Pa("M${n(x)} ${n(y + 12)}h24l-4 6.5H${n(x + 4)}z", fl("coral", 'd')); R(x + 11, y, 1.8f, 12.5f, .9f, pc("camel", 2))
    Pa("M${n(x + 13.4f)} ${n(y + 1)}l8 11h-8z", fl("cream", 'd')); Pa("M${n(x + 10.4f)} ${n(y + 3)}l-6.5 9h6.5z", pc("saffron", 1))
}

private fun Clay.card9(x: Float, y: Float, p: String, m: String, sel: Boolean = false) = mv(x, y) {
    if (sel) RS(-2f, -2f, 22f, 30f, 5f, pc("jade", 1), 1.6f)
    slab(0f, 0f, 18f, 26f, "paper", 1.8f, 4f); crv(p, m, 1.6f)
}

internal fun Clay.step(g: String, k: Int, cur: Color) {
    val ax = { Ln(AXP, cur, 1f, .32f) }
    when (g) {
        "g1" -> when (k) {
            0 -> { fracT(4f, 8f, 24f, "saffron", "3", "4", INK); tileT(32f, 12f, 15f, "sky", "√2", WH, 7f); tileT(50f, 8f, 12f, "coral", ".5", WH, 6f) }
            1 -> { R(5f, 31f, 54f, 7f, 3.5f, pc("slate", 0)); R(4f, 29f, 54f, 7f, 3.5f, fl("cream", 'v')); listOf(10f, 24f, 52f).forEach { C(it, 32.5f, 2.4f, pc("slate", 2)) }; sh(38f, 30f, 5f, 1.2f); pin(38f, 30f, 7.5f, "coral") }
            else -> {
                listOf("jade", "jade", "coral", "jade", "", "slate").forEachIndexed { i, m -> val x = 8f + i * 9.6f; if (m.isNotEmpty()) ball(x, 30f, 3.6f, m, .5f) else CS(x, 30f, 3.8f, pc("sky", 1), 2f) }
                C(27.2f, 13f, 5.2f, fl("saffron")); R(25f, 17.6f, 4.4f, 3.4f, 1.2f, pc("slate", 2)); Ln("M27.2 4.4v-1.8M20.4 8.6l-1.5-1M34 8.6l1.5-1", pc("saffron", 2), 1.2f)
            }
        }
        "g2" -> when (k) { 0 -> miniBal(0f, "x", "5"); 1 -> miniBal(0f, "x", "5", ok = true); else -> miniBal(9f, "x", "9", down = true) }
        "g3" -> when (k) {
            0 -> { E(32f, 40f, 28f, 3f, pc("sky", 0)); listOf(Triple(18f, "2", "3"), Triple(46f, "3", "5")).forEach { (x, a, b) -> R(x - 1, 20f, 2f, 20f, 1f, pc("slate", 2)); fracT(x - 10, 2f, 20f, "cream", a, b, pc("indigo", 2)) } }
            1 -> { E(32f, 40f, 28f, 3f, pc("sky", 0)); miniBoat(4f, 20f); R(54f, 14f, 2f, 26f, 1f, pc("slate", 2)); Pa("M56 14l7 3-7 3z", pc("coral", 1)); Ln("M32 19Q41 9 48 12.5", pc("coral", 1), 1.6f, dash = floatArrayOf(2f, 2.6f)); head(51.6f, 14.6f, 32f, 4f, pc("coral", 1)) }
            else -> {
                Tx(18f, 16f, "2", cur, 11f); R(13f, 19.5f, 10f, 1.4f, .7f, cur); Tx(18f, 33f, "3", cur, 11f)
                Tx(46f, 16f, "3", cur, 11f); R(41f, 19.5f, 10f, 1.4f, .7f, cur); Tx(46f, 33f, "5", cur, 11f)
                Ln("M24 11L40 30M24 30L40 11", pc("coral", 1), 1.6f, .85f)
            }
        }
        "g5" -> when (k) {
            0 -> { Pa("M8 38L56 38L38 7Z", pc("indigo", 0), .45f); Ln("M8 38L56 38L38 7Z", pc("indigo", 1), 2f); Ln("M32.4 12.8A8 8 0 0 0 42 13.9", pc("coral", 1), 1.8f); Tx(38f, 28f, "?", pc("coral", 2), 10f, w = 700) }
            1 -> {
                Pa("M6 38L42 38L28 10Z", pc("indigo", 0), .45f); Ln("M6 38L42 38L28 10Z", pc("indigo", 1), 1.8f); Ln("M13 38A7 7 0 0 0 10.3 32.5M35 38A7 7 0 0 1 38.9 31.7", pc("saffron", 2), 1.6f)
                Tx(28f, 31f, "?", pc("coral", 2), 8f, w = 700); slab(44f, 14f, 18f, 12f, "cream", 1.6f, 3.5f); Tx(53f, 22.6f, "180°", INK, 6.4f)
            }
            else -> { for (i in 0..4) slab(5f + i * 11, 36f - (8 + i * 6), 8f, 8f + i * 6, if (i == 4) "saffron" else "brass", 1.6f, 2.4f, 'v'); spk(60f, 4f, 2.6f, pc("saffron", 1)) }
        }
        "g6" -> when (k) {
            0 -> for (i in 0..7) slab(7f + (i % 4) * 13, 8f + floor(i / 4f) * 15, 9f, 10f, if (i < 2) "jade" else "rose", 1.6f, 3f, 'v')
            1 -> { R(4f, 27f, 56f, 8f, 4f, cur, .14f); R(4f, 27f, 36f, 8f, 4f, fl("saffron", 'v')); hiC(7f, 28f, 18f, 2f, .5f); tileT(42f, 4f, 18f, "saffron", "+5", INK, 7.5f) }
            else -> {
                C(25.5f, 26f, 13f, pc("rose", 3)); C(24f, 24f, 13f, fl("rose")); C(24f, 24f, 10f, fl("cream")); Ln("M24 24V16.5M24 24l4.2 2.8", INK, 1.6f)
                R(21.5f, 7f, 5f, 4.4f, 1.5f, fl("slate", 'v')); ball(49f, 30f, 7f, "jade", .4f); check(49f, 30.5f, 3f, WH, 1.8f)
            }
        }
        "g10" -> when (k) {
            0 -> { link(12f, 24f, 32f, 21f, "jade", 6f, 2.2f); link(32f, 21f, 52f, 24f, "jade", 6f, 2.2f); coin(12f, 24f, 8.5f, "jade", "cream", "2", INK, 8f); coin(32f, 21f, 8.5f, "jade", "cream", "6", INK, 8f); coin(52f, 24f, 8.5f, "jade", "cream", "18", INK, 7f) }
            1 -> {
                link(12f, 24f, 32f, 21f, "jade", 6f, 2.2f); link(32f, 21f, 52f, 24f, "saffron", 6f, 2.2f); coin(12f, 24f, 8.5f, "jade", "cream", "6", INK, 8f); coin(32f, 21f, 8.5f, "jade", "cream", "18", INK, 7f)
                C(52f, 24f, 14f, FGold, .9f); coin(52f, 24f, 9f, "saffron", "cream", "?", pc("saffron", 3), 9f)
            }
            else -> { tileT(4f, 13f, 17f, "jade", "+", WH, 12f); tileT(23.5f, 13f, 17f, "indigo", "×", WH, 12f); tileT(43f, 13f, 17f, "saffron", "x²", INK, 9f, true) }
        }
        "g4" -> when (k) {
            0 -> { ax(); crv(MC, "indigo", 2.2f); ball(19f, 19.5f, 3.8f, "coral"); Ln("M24 12.6Q28 9.4 32.5 8.6", pc("coral", 1), 1.3f, dash = floatArrayOf(1.6f, 2f)); head(36f, 8.4f, -4f, 3.4f, pc("coral", 1)) }
            1 -> { ax(); Ln("M4 24H60", pc("saffron", 2), 1.4f, dash = floatArrayOf(3f, 2.4f)); crv(MC, "indigo", 2.2f); CS(49.5f, 24f, 7.5f, pc("coral", 1), 1.1f, .55f); ball(49.5f, 24f, 3.8f, "coral") }
            else -> { CS(10f, 22f, 4.6f, pc("coral", 1), 1.8f); ball(23f, 22f, 4.8f, "coral"); Ln("M32 22H40", cur, 1.6f, .5f); head(44f, 22f, 0f, 4f, cur, .5f); ball(54f, 22f, 6.5f, "jade", .4f); check(54f, 22.4f, 2.8f, WH, 1.7f) }
        }
        "g7" -> {
            slab(4f, 5f, 56f, 35f, "cream", 2f, 6f)
            when (k) {
                0 -> listOf(10f, 26.5f, 43f).forEach { door(it, 17f, 11f, 22f, "plum") }
                1 -> { door(10f, 17f, 11f, 22f, "plum"); door(43f, 17f, 11f, 22f, "plum"); C(32f, 28f, 10f, FGold, .9f); Pa(doorD(26.5f, 17f, 11f, 22f), fl("saffron", 'v')); Pa("M26.5 39V22.5L22.5 24.5V40.5Z", pc("plum", 1)); ball(32f, 9.5f, 3.6f, "jade", .4f) }
                else -> { door(10f, 17f, 11f, 22f, "coral"); tileT(25f, 11f, 14f, "plum", "f′", WH, 8f, true); Ln("M43 28H52", pc("saffron", 2), 1.8f); head(56f, 28f, 0f, 4f, pc("saffron", 2)) }
            }
        }
        "g9" -> when (k) {
            0 -> { slab(10f, 9f, 44f, 26f, "indigo", 3f, 8f); hiC(15f, 10.6f, 16f, 2f, .45f); Tx(32f, 26.5f, "f(x)", WH, 12f, true) }
            1 -> { card9(4f, 10f, "M3 21Q9 -3 15 21", "coral"); card9(42f, 10f, "M3 7C6 18 9 22 15 22", "plum"); card9(23f, 7f, "M3 22C8 21 11 16 12 10S14 4 15 3", "indigo", true) }
            else -> { ax(); crv("M16 43C17 32 22 22 58 14", "indigo", 2f); ball(16.8f, 38f, 2.8f, "coral"); head(60.5f, 13.6f, -12f, 4f, pc("indigo", 1)) }
        }
    }
}

/* ═══════════ G3 · the clay sailboat (viewBox 64 × 56) ═══════════ */
internal fun Clay.boat() {
    E(33f, 51.5f, 25f, 3.4f, FShadow)
    R(29.4f, 5f, 3.2f, 36f, 1.6f, fl("camel", 'h'))
    Pa("M33 8l17 30H33z", fl("cream", 'd'))
    Pa("M33 23.5h8.8l4.2 7.5H33zM33 32.5h13.9l3.1 5.5H33z", Color(0xFFF6AE2D))
    Pa("M28 12L15 38h13z", fl("cream", 'd'))
    Pa("M31.6 5l9 2.8-9 2.8z", Color(0xFFF47657))
    Pa("M8 41.5h52l-7.5 12H15.5z", Color(0xFF8E3120))
    Pa("M6 39h52l-7.5 12H13.5z", fl("coral", 'd'))
    R(12f, 40.6f, 22f, 2.2f, 1.1f, WH, .5f)
}

/* ═══════════ G2 · brass balance on a slate post (viewBox 320 × 176) ═══════════ */
internal class BalInk(val str: Color, val math: Color, val v: Color, val okCont: Color, val ok: Color)

internal fun Clay.balance(l: String, r: String, tilt: Float, lv: String?, rv: String?, ok: Boolean, ink: BalInk, fit: Boolean = false) {
    E(160f, 161f, 74f, 5f, FShadow)
    R(156f, 58f, 8f, 96f, 4f, fl("slate", 'h'))
    R(112f, 150f, 96f, 11f, 5.5f, fl("brass", 'v'))
    rot(tilt, 160f, 58f) {
        Ln("M66 62L20 104M66 62l46 42M254 62l-46 42M254 62l46 42", ink.str, 1.5f)
        R(24f, 53f, 272f, 9f, 4.5f, fl("brass", 'v'))
        R(34f, 54.6f, 90f, 2.2f, 1.1f, WH, .45f)
        for (p in listOf("M14 104h104l-10 14H24z", "M202 104h104l-10 14H212z")) {
            if (ok) { Pa(p, ink.okCont); d.drawPath(svgPath(p), ink.ok, style = Stroke(1.5f)) } else Pa(p, fl("brass", 'v'))
        }
        fun fs(t: String) = if (fit && t.length > 8) 17f else 21f
        Tx(66f, 96f, l, ink.math, fs(l), ital = true, w = 600)
        Tx(254f, 96f, r, ink.math, fs(r), ital = true, w = 600)
        if (lv != null && rv != null) { Tx(66f, 138f, "= $lv", ink.v, 15f, w = 600, lat = true); Tx(254f, 138f, "= $rv", ink.v, 15f, w = 600, lat = true) }
    }
    C(160f, 58f, 8f, fl("brass", 'r'))
}

/** the octagon of the identity on a 100 box (ui.OCT) */
internal val OCT: Path by lazy { com.ahmadmol.enmath.l3.ui.octPath() }

/** clamp a float list for size helpers */
internal fun Size.fit(vw: Float, vh: Float): Float = minOf(width / vw, height / vh)
