package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.int
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.ITile
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

internal fun resG(p: P): String = p.str("g").takeIf { it in GAMES && GAMES.getValue(it).go == null } ?: featG()

/** a counter that counts up once (900 ms, ease-out cubic, staggered); the final value at once when still */
@Composable
private fun countUp(to: Int, i: Int): Int {
    val still = Mo.still || to == 0
    val a = remember(to) { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(to) { if (!still) { delay((260 + i * 140).toLong()); a.animateTo(1f, tween(900, easing = LinearEasing)) } }
    return kotlin.math.round(to * (1 - (1 - a.value).toDouble().pow(3))).toInt()
}

@Composable
internal fun Result(p: P) {
    val g = resG(p)
    val ok = p.int("ok", 5); val total = p.int("total", 6)
    val pts = if (p["pts"] != null) p.int("pts") else ok * 10
    val prev = if (p["prev"] != null) p.int("prev") else GAMES.getValue(g).best
    val rec = pts > prev
    LaunchedEffect(Unit) {
        if (rec && p["pts"] != null) setBest(g, pts)
        if (ok.toFloat() / total >= .8f) { delay(240); EM.confetti() }
    }
    val e = energy()
    val bac = EM.isBac
    val r = ok.toFloat() / total
    val tier = if (ok == total) 3 else if (r >= .5f) 2 else 1
    val head = if (ok == total) EM.t("جولة كاملة", "A perfect round") else if (ok * 2 >= total) EM.t("أحسنت", "Nicely done") else EM.t("جولة مفيدة", "A useful round")
    val mood = if (tier == 3) (if (bac) "success" else "celebrate") else if (tier == 2) "success" else "retry"
    val c = L3.c
    PlayFrame(g, top = false, foot = {
        if (e > 0) GmPri(EM.t("العب مرة أخرى", "Play again"), "refresh") { EM.go("game-$g", replace = true, anim = "up") }
        else GmPri(EM.t("تابع التعلّم", "Keep learning"), "book") { EM.go("lesson") }
        Btn(EM.t("كل الألعاب", "All games"), kind = "txt", block = true) { EM.reset("games", anim = "down") }
    }) {
        val gc = Tint.c
        Column(
            Modifier.fillMaxWidth().padding(top = 12.dp + 24.dp, start = 20.dp, end = 20.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Stage(g, tier, mood)
            // a flex item of .celebrate: blockified, one 12 × 1.55 line
            Tx(GAMES.getValue(g).title.let { if (EM.st.lang == "en") it.uppercase() else it }, style = L3.t.overline.copy(lineHeight = 1.55.em), color = c.ink3)
            Tx(head, style = L3.t.h1)
            if (!bac) Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                for (k in 1..3) {
                    val s = if (k == 2) 40.dp else 34.dp
                    Canvas(Modifier.offset(y = if (k == 2) (-6).dp else 0.dp).size(s).kf("gm-in", 600, Mo.spring2, g, delayMs = listOf(350, 500, 650)[k - 1])) {
                        val kk = size.width / 24f
                        scale(kk, kk, Offset.Zero) { drawPath(svgPath("M12 2.6l2.7 5.8 6.3.7-4.7 4.3 1.3 6.2L12 16.5l-5.6 3.1 1.3-6.2L3 9.1l6.3-.7z"), if (k <= tier) c.gold else c.surface3) }
                    }
                }
            }
            if (rec) Tag(EM.t("أفضل نتيجة جديدة", "New personal best"), cls = "gold", icon = "crown")
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Ring(ok.toFloat() / total, 96.dp, 9.dp, cls = if (ok == total) "gold" else "", value = if (ok == total) null else gc.gc) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // "5/6" is one number run for the bidi algorithm (EN CS EN): it reads left to right in Arabic too
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row {
                                    Tx("${countUp(ok, 0)}", Modifier.alignByBaseline(), style = L3.t.num(25.6f, 600, 1f).copy(fontFamily = L3.f.display))
                                    Tx("/$total", Modifier.alignByBaseline(), style = L3.t.num(12.8f, 600, 1f).copy(fontFamily = L3.f.display), color = c.ink3)
                                }
                            }
                            Tx(EM.t("صحيحة", "correct"), Modifier.padding(top = 4.dp), style = L3.t.micro.copy(fontSize = 11.sp, fontWeight = FontWeight.W400), color = c.ink2)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatRow("star", c.gold, "${countUp(pts, 1)}", EM.t("نقطة", "points"))
                        StatRow("trophy", c.pri, "${countUp(maxOf(prev, pts), 2)}", EM.t("الأفضل", "best"))
                        StatRow("gem", c.gem, sgnLtr(p.int("gems", 5)), EM.t("جواهر", "gems"))
                    }
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoCard("target", "", GAMES.getValue(g).skillT,
                if (ok == total) EM.t("تدريب ثابت. المهارة تقترب من «ثابتة».", "Solid practice. The skill is nearing \"proficient\".") else if (EM.progress != null) EM.t("الخطأ هنا تدريب فقط، ولا يدخل دفتر أخطائك.", "A miss here is only practice; it does not go into your notebook.") else EM.t("ما أخطأت فيه أُضيف إلى مراجعتك القادمة.", "What you missed was added to your next review."))
            InfoCard("bolt", "acc", EM.t("بقيت $e طاقة", "$e energy left"), EM.t("تعود واحدة كل 30 دقيقة. التعلّم لا يحتاجها.", "One returns every 30 minutes. Learning never needs it."))
        }
    }
}

@Composable
private fun StatRow(icon: String, col: Color, v: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Ic(icon, size = 20.dp, color = col)
        Tx(v, Modifier.widthIn(min = 37.dp), style = L3.t.num(17f, 600, 1f).copy(fontFamily = L3.f.display))
        Tx(label, style = L3.t.labelS.copy(fontWeight = FontWeight.W400), color = L3.c.ink2)
    }
}

@Composable
private fun InfoCard(icon: String, tone: String, title: String, sub: String) {
    Card(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ITile(icon, tone = tone)
            Column(Modifier.weight(1f)) {
                Tx(title, style = L3.t.label)
                Tx(sub, style = L3.t.micro, color = L3.c.ink2)
            }
        }
    }
}

/** .gm-rs: the cover surface as a stage — rays, the character, the medal by score */
@Composable
private fun Stage(g: String, tier: Int, mood: String) {
    val c = L3.c; val gc = Tint.c; val bac = EM.isBac
    val sh = RoundedCornerShape(32.dp)
    val spin: State<Float> = if (Mo.still || bac) remember { mutableFloatStateOf(0f) }
    else rememberInfiniteTransition(label = "rays").animateFloat(0f, 360f, infiniteRepeatable(tween(40000, easing = LinearEasing)), label = "spin")
    var m = Modifier.widthIn(max = 360.dp).fillMaxWidth().height(if (bac) 168.dp else 196.dp)
    m = if (bac) m.elev(1, sh, c).hl(sh, c) else m.shadowCss(sh, 0f, 22f, 40f, -26f, gc.gcx)
    val rayCol = when { bac -> gc.gc.a(.12f); c.dark -> Color.White.a(.07f); else -> Color.White.a(.2f) }
    CvBox(g, m.then(if (bac) Modifier.border(1.dp, c.line, sh) else Modifier.insetCss(sh, 0f, 1f, 0f, Color.White.a(.3f))), sh, mid = { rays(rayCol, spin.value) }) {
        Box(Modifier.kf("fade-up", Mo.xl, Mo.dec, g)) { Cmp(mood, if (bac) 104.dp else 128.dp, crop = "half") }
        Box(Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 14.dp).kf("gm-in", 800, Mo.spring2, g, delayMs = 250)) {
            Medal(tier, g, if (bac) 62.dp else 76.dp)
        }
    }
}

/** the rays: a 380 circle at (50 %, 58 %), 9° wedges every 22°, faded out from 18 % to 72 % of its radius */
private fun DrawScope.rays(col: Color, deg: Float) {
    val k = density
    val cx = size.width / 2; val cy = size.height * .58f; val R = 190 * k
    drawIntoCanvas { cv ->
        cv.saveLayer(Rect(0f, 0f, size.width, size.height), Paint())
        val p = Path()
        var a = 0f
        while (a < 360f) {
            val a0 = (a - 90f + deg) * PI.toFloat() / 180f; val a1 = (minOf(a + 9f, 360f) - 90f + deg) * PI.toFloat() / 180f
            p.moveTo(cx, cy); p.lineTo(cx + R * cos(a0), cy + R * sin(a0)); p.lineTo(cx + R * cos(a1), cy + R * sin(a1)); p.close()
            a += 22f
        }
        drawPath(p, col)
        drawRect(Brush.radialGradient(0f to Color.Black, .18f to Color.Black, .72f to Color.Transparent, 1f to Color.Transparent, center = Offset(cx, cy), radius = R), blendMode = BlendMode.DstIn)
        cv.restore()
    }
}
