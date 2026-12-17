package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Colors
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.sec.games.res.Res
import com.ahmadmol.enmath.l3.sec.games.res.allDrawableResources
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Tx
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/* ═══════════ CSS gradient helpers ═══════════ */

/** linear-gradient(<deg>, …) over a w × h box */
internal fun cssLinear(deg: Float, w: Float, h: Float, vararg stops: Pair<Float, Color>): Brush {
    val a = deg * PI.toFloat() / 180f
    val dx = sin(a); val dy = -cos(a)
    val len = abs(w * dx) + abs(h * dy)
    val c = Offset(w / 2, h / 2)
    return Brush.linearGradient(*stops, start = c - Offset(dx, dy) * (len / 2), end = c + Offset(dx, dy) * (len / 2))
}

/** radial-gradient(rx ry at cx cy, …) painted over the whole box */
internal fun DrawScope.ellipseGrad(cx: Float, cy: Float, rx: Float, ry: Float, vararg stops: Pair<Float, Color>) {
    if (rx <= 0f || ry <= 0f) return
    val k = ry / rx
    withTransform({ scale(1f, k, Offset(cx, cy)) }) {
        val top = cy - (cy + 10f) / k; val bot = cy + (size.height - cy + 10f) / k
        drawRect(Brush.radialGradient(*stops, center = Offset(cx, cy), radius = rx), Offset(-10f, top), Size(size.width + 20f, bot - top))
    }
}

/** background: linear-gradient(<deg>, …) over the element's own box */
internal fun Modifier.bgLinear(deg: Float, vararg stops: Pair<Float, Color>): Modifier = drawBehind { drawRect(cssLinear(deg, size.width, size.height, *stops)) }

/** keep a colour, fade alpha (CSS "transparent" endpoints) */
internal fun Color.a(v: Float) = copy(alpha = alpha * v)

/* ═══════════ motion vocabulary: CSS keyframes as functions of progress ═══════════ */

internal class KF(val at: Float, val tx: Float = 0f, val ty: Float = 0f, val rot: Float = 0f, val sx: Float = 1f, val sy: Float = 1f, val op: Float = 1f)
internal class Pose(val tx: Float = 0f, val ty: Float = 0f, val rot: Float = 0f, val sx: Float = 1f, val sy: Float = 1f, val op: Float = 1f)

internal val E_SPRING2: Easing = Mo.spring2
internal val E_EASE: Easing = androidx.compose.animation.core.CubicBezierEasing(.25f, .1f, .25f, 1f)
internal val E_EASEOUT: Easing = androidx.compose.animation.core.CubicBezierEasing(0f, 0f, .58f, 1f)

internal class Anim(val ms: Int, val ease: Easing, val kf: List<KF>)

private fun kfs(vararg k: KF) = k.toList()
internal val KEYS: Map<String, List<KF>> = mapOf(
    "gm-pts" to kfs(KF(0f), KF(.4f, sx = 1.12f, sy = 1.12f), KF(1f)),
    "gm-hop" to kfs(KF(0f), KF(.35f, ty = -7f), KF(.65f, ty = 1f), KF(1f)),
    "gm-slide" to kfs(KF(0f), KF(.25f, tx = -7f), KF(.5f, tx = 5f), KF(.75f, tx = -2f), KF(1f)),
    "gm-thud" to kfs(KF(0f, ty = -6f), KF(.45f, ty = 1f, sx = 1.04f, sy = .92f), KF(.75f, sx = .98f, sy = 1.03f), KF(1f)),
    "gm-tip" to kfs(KF(0f), KF(.3f, rot = -3f), KF(.65f, rot = 2f), KF(1f)),
    "gm-bob" to kfs(KF(0f), KF(.3f, ty = -5f, rot = -1f), KF(.65f, ty = 2f, rot = 1f), KF(1f)),
    "gm-rock" to kfs(KF(0f), KF(.25f, rot = -3.5f), KF(.6f, rot = 3f), KF(.85f, rot = -1f), KF(1f)),
    "gm-snap" to kfs(KF(0f, rot = -8f, sx = .94f, sy = .94f), KF(.6f, rot = 2f, sx = 1.03f, sy = 1.03f), KF(1f)),
    "gm-dash" to kfs(KF(0f), KF(.3f, tx = 10f), KF(.6f, tx = -3f), KF(1f)),
    "gm-stut" to kfs(KF(0f), KF(.25f, tx = -4f), KF(.5f, tx = 4f), KF(.75f, tx = -2f), KF(1f)),
    "gm-link" to kfs(KF(0f, sx = 1.22f, sy = .82f), KF(.55f, sx = .95f, sy = 1.06f), KF(1f)),
    "gm-jig" to kfs(KF(0f), KF(.25f, rot = -4f), KF(.5f, rot = 4f), KF(.75f, rot = -2f), KF(1f)),
    "gm-rattle" to kfs(KF(0f), KF(.25f, tx = -2f, rot = -2f), KF(.75f, tx = 2f, rot = 2f), KF(1f)),
    "gm-lift" to kfs(KF(0f), KF(.4f, ty = -6f), KF(1f)),
    "gm-drop" to kfs(KF(0f, ty = -18f, sx = .6f, sy = .6f, op = 0f), KF(.6f, ty = 2f, sx = 1.15f, sy = 1.15f), KF(1f)),
    "gm-wob" to kfs(KF(0f), KF(.3f, tx = -3f), KF(.6f, tx = 3f), KF(1f)),
    "gm-in" to kfs(KF(0f, rot = -18f, sx = .3f, sy = .3f, op = 0f), KF(.6f, rot = 4f, sx = 1.1f, sy = 1.1f), KF(1f)),
    "gm-rise" to kfs(KF(0f, ty = 14f, sx = .96f, sy = .96f, op = 0f), KF(1f)),
    "fade-up" to kfs(KF(0f, ty = 10f, op = 0f), KF(1f)),
    "pop" to kfs(KF(0f, sx = .6f, sy = .6f, op = 0f), KF(1f)),
    "shake" to kfs(KF(0f), KF(.2f, tx = -6f), KF(.4f, tx = 6f), KF(.6f, tx = -4f), KF(.8f, tx = 3f), KF(1f)),
)

/** the pose of a keyframe animation at progress [t] (0…1); CSS eases each segment with the animation's timing function */
internal fun pose(name: String, t: Float, ease: Easing): Pose {
    val k = KEYS[name] ?: return Pose()
    if (t >= 1f) return Pose()
    val i = k.indexOfLast { it.at <= t }.coerceAtLeast(0)
    val a = k[i]; val b = k.getOrElse(i + 1) { k.last() }
    val span = (b.at - a.at).takeIf { it > 0f } ?: 1f
    val e = ease.transform(((t - a.at) / span).coerceIn(0f, 1f))
    fun l(x: Float, y: Float) = x + (y - x) * e
    return Pose(l(a.tx, b.tx), l(a.ty, b.ty), l(a.rot, b.rot), l(a.sx, b.sx), l(a.sy, b.sy), l(a.op, b.op))
}

/** apply a pose (dp translations) through a graphics layer */
internal fun Modifier.pose(p: () -> Pose, ox: Float = .5f, oy: Float = .5f): Modifier = graphicsLayer {
    val q = p()
    translationX = q.tx * density; translationY = q.ty * density; rotationZ = q.rot; scaleX = q.sx; scaleY = q.sy; alpha = q.op
    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(ox, oy)
}

/* ═══════════ background motifs (one per game, drawn in the context's ink) ═══════════ */

/** draw the game's motif over w × h (in dp units, scaled by density) */
internal fun DrawScope.motif(g: String, c: Color) {
    val k = density
    val w = size.width / k; val h = size.height / k
    scale(k, k, Offset.Zero) {
        fun tiles(tw: Float, th: Float, ox: Float, oy: Float, f: (Float, Float) -> Unit) {
            var y = oy - ceil(oy / th) * th
            while (y < h) { var x = ox - ceil(ox / tw) * tw; while (x < w) { f(x, y); x += tw }; y += th }
        }
        when (g) {
            "g1" -> tiles(18f, 40f, 0f, 14f) { x, y -> drawRect(c, Offset(x, y), Size(2f, 9f)); drawRect(c, Offset(x, y), Size(18f, 2f)) }
            "g2" -> tiles(16f, 16f, 0f, 0f) { x, y -> drawCircle(c, 2.05f, Offset(x + 8f, y + 8f)) }
            "g3" -> tiles(22f, 11f, 0f, 0f) { x, y -> drawArc(c, 180f, 180f, false, Offset(x + 11f - 8.25f, y + 11f - 8.25f), Size(16.5f, 16.5f), style = Stroke(2f)) }
            "g5" -> {
                tiles(14f, 14f, 0f, 0f) { x, y -> drawRect(c, Offset(x, y), Size(14f, 1f)); drawRect(c, Offset(x, y), Size(1f, 14f)) }
                tiles(56f, 56f, 0f, 0f) { x, y -> drawRect(c, Offset(x, y), Size(56f, 1.5f)); drawRect(c, Offset(x, y), Size(1.5f, 56f)) }
            }
            "g6" -> stripes(w, h, -62f, 44f, listOf(16f to 18f, 24f to 25f), c)
            "g10" -> {
                tiles(22f, 22f, 0f, 0f) { x, y -> drawCircle(c, 5.75f, Offset(x + 11f, y + 11f), style = Stroke(2f)) }
                tiles(22f, 22f, 11f, 0f) { x, y -> drawCircle(c, 5.75f, Offset(x + 11f, y + 11f), style = Stroke(2f)) }
            }
            "g4" -> {
                val cx = w * .78f; val cy = h * .3f
                val far = maxOf(hypot(cx, cy), hypot(w - cx, cy), hypot(cx, h - cy), hypot(w - cx, h - cy))
                var r = 15.9f; while (r < far + 30f) { drawCircle(c, r, Offset(cx, cy), style = Stroke(1.8f)); r += 30f }
            }
            "g7" -> {
                tiles(28f, 28f, 0f, 0f) { x, y -> drawRect(c, Offset(x, y), Size(2f, 15f)) }
                tiles(28f, 28f, 14f, 14f) { x, y -> drawRect(c, Offset(x, y), Size(15f, 2f)) }
            }
            "g9" -> tiles(12f, 12f, 0f, 0f) { x, y -> drawRect(c, Offset(x, y), Size(12f, 1f)); drawRect(c, Offset(x, y), Size(1f, 12f)) }
            "g8" -> tiles(12f, 12f, 0f, 0f) { x, y -> drawCircle(c, 1.55f, Offset(x + 6f, y + 6f)) }
        }
    }
}

/** repeating-linear-gradient stripes: [bands] are (from, to) within each [period] along the CSS angle */
internal fun DrawScope.stripes(w: Float, h: Float, deg: Float, period: Float, bands: List<Pair<Float, Float>>, c: Color) {
    val a = deg * PI.toFloat() / 180f
    val dx = sin(a); val dy = -cos(a)
    val len = abs(w * dx) + abs(h * dy)
    val s0 = Offset(w / 2, h / 2) - Offset(dx, dy) * (len / 2)
    val px = -dy; val py = dx
    val big = len + w + h
    var t = 0f
    while (t < len) {
        for ((f, e) in bands) {
            val m = t + (f + e) / 2
            if (m > len + 2f) continue
            val o = s0 + Offset(dx, dy) * m
            drawLine(c, o - Offset(px, py) * big, o + Offset(px, py) * big, strokeWidth = e - f)
        }
        t += period
    }
}

/** .gm-mo.gm-bgm: the motif behind the HUD, masked to fade out downward (340 tall) */
@Composable
internal fun GmBgm(g: String) {
    val c = L3.c; val gc = Tint.c
    val ink = gc.gc.a(if (c.dark) (if (EM.isBac) .08f else .10f) else if (EM.isBac) .11f else .15f)
    Canvas(Modifier.fillMaxWidth().height(340.dp).graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        motif(g, ink)
        drawRect(Brush.verticalGradient(0f to Color.Black, .45f to Color.Black.copy(alpha = .5f), 1f to Color.Transparent), blendMode = BlendMode.DstIn)
    }
}

/** .scr.gm-play: the screen wears the game's tint, fading into the page */
internal fun Modifier.gmPlayBg(gc: GC, c: L3Colors): Modifier = drawBehind {
    val bac = EM.isBac
    val top = mix(gc.gc, if (bac) .06f else .13f, c.bg)
    val end = (if (bac) 220.dp else 300.dp).toPx()
    drawRect(c.bg)
    drawRect(Brush.verticalGradient(0f to top, 1f to c.bg, startY = 0f, endY = end), size = Size(size.width, minOf(end, size.height)))
}

/* ═══════════ the cover surface (.gm-cv): material gradient, motif, spotlight; BAC is a calm tint ═══════════ */

internal fun DrawScope.cvBase(g: String, gc: GC, c: L3Colors) {
    val w = size.width; val h = size.height; val bac = EM.isBac
    when {
        !bac && !c.dark -> ellipseGrad(w * .2f, 0f, w * 1.3f, h * 1.05f, 0f to mix(gc.gcl, .85f, Color.White), .56f to gc.gc, 1f to gc.gcd)
        !bac && c.dark -> ellipseGrad(w * .2f, 0f, w * 1.3f, h * 1.05f, 0f to mix(gc.gc, .5f, c.surface), .62f to mix(gc.gcd, .46f, c.surface), 1f to mix(gc.gcx, .5f, c.bg))
        !c.dark -> drawRect(cssLinear(165f, w, h, 0f to mix(gc.gcl, .4f, c.surface), 1f to mix(gc.gc, .18f, c.surface)))
        else -> drawRect(cssLinear(165f, w, h, 0f to mix(gc.gc, .22f, c.surface), 1f to mix(gc.gcd, .16f, c.surface)))
    }
    val mo = when { bac && c.dark -> Color.White.a(.05f); bac -> gc.gcd.a(.15f); c.dark -> Color.White.a(.09f); else -> Color.White.a(.3f) }
    motif(g, mo)
}

internal fun DrawScope.cvSpot(c: L3Colors) {
    val a = when { EM.isBac && c.dark -> .05f; EM.isBac -> .5f; c.dark -> .12f; else -> .34f }
    ellipseGrad(size.width * .5f, size.height * .66f, size.width * .52f, size.height * .6f, 0f to Color.White.a(a), .72f to Color.White.a(0f))
}

/** a .gm-cv container: [mid] draws between the motif and the spotlight (result rays) */
@Composable
internal fun CvBox(g: String, modifier: Modifier, shape: Shape, mid: (DrawScope.() -> Unit)? = null, content: @Composable BoxScope.() -> Unit) {
    val c = L3.c; val gc = GC(g)
    Box(
        modifier.clip(shape).drawBehind { cvBase(g, gc, c); mid?.invoke(this); cvSpot(c) },
        contentAlignment = Alignment.BottomCenter, content = content,
    )
}

/** the composed clay cover of a game (rasterised from the prototype's SVG, viewBox 200 × 120) */
@Composable
internal fun Cover(g: String, width: Dp, modifier: Modifier = Modifier) {
    val res = Res.allDrawableResources["gm_cover_$g"] ?: return
    Image(painterResource(res), null, modifier.size(width, width * .6f), contentScale = ContentScale.Fit)
}

/* ═══════════ title lockup: octagon emblem + name + the game's signature stroke ═══════════ */

/** emblem ink per context: "" (default), "feat" (featured card), */
@Composable
internal fun Emb(g: String, size: Dp = 40.dp, icon: Dp = 20.dp, ctx: String = "", modifier: Modifier = Modifier) {
    val c = L3.c; val gc = GC(g); val bac = EM.isBac
    val d = when { bac -> mix(gc.gc, .34f, c.line); ctx == "feat" -> Color.Black.a(.28f); else -> gc.gcx }
    val sOp = when { bac && c.dark -> .06f; bac -> .55f; else -> .3f }
    val fg = when { bac && c.dark -> gc.gcl; bac -> gc.gcd; else -> Color.White }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val k = this.size.width / 100f
            scale(k, k, Offset.Zero) {
                val cl = Clay(this, null, null, null)
                translate(4f, 6f) { drawPath(OCT, d) }
                if (bac) drawPath(OCT, mix(gc.gc, .2f, c.surface)) else cl.fill(OCT, fl(GCM[g] ?: "sky", 'd'))
                translate(14f, 7f) { scale(.72f, .3f, Offset.Zero) { drawPath(OCT, Color.White, alpha = sOp) } }
            }
        }
        Ic(GAMES.getValue(g).icon, Modifier.offset(y = -(icon / 10)), size = icon, color = fg)
    }
}

internal val SIG = mapOf(
    "g1" to "M2 5H70M2 1.5v7M19 3v4M36 1.5v7M53 3v4M70 1.5v7", "g2" to "M8 3.5H64M36 3.5V9M30 9h12M2 8.5l6-5 6 5M58 8.5l6-5 6 5",
    "g3" to "M2 6q5.7-5 11.3 0t11.3 0 11.3 0 11.3 0 11.3 0 11.3 0", "g5" to "M4 9Q36 -3 68 9M36 9V3", "g6" to "M2 3h34M14 7h42M44 3h26",
    "g10" to listOf(8, 19, 30, 41, 52, 63).joinToString("") { x -> "M${x - 6} 5a6 3.4 0 1 0 12 0a6 3.4 0 1 0-12 0" }, "g4" to "M2 5h50M56 5a4 4 0 1 0 8 0a4 4 0 1 0-8 0",
    "g7" to "M2 8V2h13v6h13V2h13v6h13V2h14", "g9" to "M2 9C20 9 26 1 36 5S54 1 70 1", "g8" to "M2 6q3-4 6 0t6 0 6 0 6 0 6 0 6 0 6 0 6 0 6 0 6 0 6 0",
)

/** .gm-sig (viewBox 72 × 10, stroke 2, fitted) */
@Composable
internal fun Sig(g: String, color: Color, w: Dp = 64.dp, h: Dp = 9.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(w, h)) {
        val k = minOf(size.width / 72f, size.height / 10f)
        translate((size.width - 72f * k) / 2, (size.height - 10f * k) / 2) {
            scale(k, k, Offset.Zero) {
                drawPath(svgPath(SIG[g] ?: SIG.getValue("g1")), color, style = Stroke(2f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
            }
        }
    }
}

@Composable
internal fun sigInk(g: String, ctx: String = ""): Color {
    val c = L3.c; val gc = GC(g); val bac = EM.isBac
    return when {
        bac && c.dark -> gc.gc
        bac -> gc.gcd
        ctx == "feat" -> mix(gc.gcl, .7f, Color.White)
        else -> gc.gc
    }
}

/** lockup(g, {h, kick, sub, c}) */
@Composable
internal fun Lockup(g: String, kick: String? = null, sub: String? = null, center: Boolean = false, ctx: String = "", titleColor: Color = L3.c.ink, subColor: Color = L3.c.ink2) {
    val t = L3.t
    // .gm-lt is a flex column: its .overline (text-transform none) and .gm-sub are blockified and keep the body's 1.55
    val kickS = t.overline.copy(lineHeight = 1.55.em)
    val subS = t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.55.em)
    val title = @Composable { al: TextAlign? ->
        Tx(GAMES.getValue(g).title, style = t.h1.copy(lineHeight = 1.22.em), color = titleColor, align = al)
    }
    if (center) Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Emb(g, 48.dp, 24.dp, ctx)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (kick != null) Tx(kick, style = kickS, color = L3.c.ink3, align = TextAlign.Center)
            title(TextAlign.Center)
            Sig(g, sigInk(g, ctx), modifier = Modifier.padding(top = 4.dp))
            if (sub != null) Tx(sub, Modifier.padding(top = 2.dp), style = subS, color = subColor, align = TextAlign.Center)
        }
    } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Emb(g, 40.dp, 20.dp, ctx)
        Column(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (kick != null) Tx(kick, style = kickS, color = L3.c.ink3)
            title(null)
            Sig(g, sigInk(g, ctx), modifier = Modifier.padding(top = 4.dp))
            if (sub != null) Tx(sub, Modifier.padding(top = 2.dp), style = subS, color = subColor)
        }
    }
}

/** medal(tier, g, size): width [size], height size × 76 / 60 */
@Composable
internal fun Medal(tier: Int, g: String, size: Dp, modifier: Modifier = Modifier) {
    if (tier <= 0) return
    Canvas(modifier.size(size, size * 76f / 60f)) {
        val k = this.size.width / 60f
        scale(k, k, Offset.Zero) { Clay(this, null, null, null).medal(tier, g) }
    }
}

/** a .gm-pr fill from --gc to --gcd (left → right over the fill) */
@Composable
internal fun GmPrGc(pct: Float, g: String, track: Color, solid: Color? = null, modifier: Modifier = Modifier) {
    val gc = GC(g)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.height(5.dp)) {
        val r = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
        drawRoundRect(track, cornerRadius = r)
        val w = size.width * pct
        if (w > 0f) translate(if (rtl) size.width - w else 0f, 0f) {
            if (solid != null) drawRoundRect(solid, size = Size(w, size.height), cornerRadius = r)
            else drawRoundRect(Brush.horizontalGradient(listOf(gc.gc, gc.gcd), 0f, w), size = Size(w, size.height), cornerRadius = r)
        }
    }
}

/** the step diagram of the intro (64 × 44) */
@Composable
internal fun StepArt(g: String, k: Int, cur: Color) {
    val tm = rememberTextMeasurer()
    val f = L3.f
    Canvas(Modifier.size(64.dp, 44.dp)) {
        scale(density, density, Offset.Zero) { Clay(this, tm, f.math, f.latin).step(g, k, cur) }
    }
}

/** infinite float (.ill.anim .fl / a-float) used for decorative bobbing; 0 when still */
@Composable
internal fun floatY(ms: Int = 4000, amp: Float = 3.5f): () -> Float {
    if (Mo.still) return { 0f }
    val inf = rememberInfiniteTransition(label = "fl")
    val v by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(ms / 2, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse), label = "fl")
    return { -amp * v }
}

