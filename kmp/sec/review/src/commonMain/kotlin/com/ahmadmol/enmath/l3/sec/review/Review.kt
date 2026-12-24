package com.ahmadmol.enmath.l3.sec.review

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Progress
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.Sp
import com.ahmadmol.enmath.l3.core.int
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ex.Answers
import com.ahmadmol.enmath.l3.ex.Items
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.ChipItem
import com.ahmadmol.enmath.l3.ui.Chips
import com.ahmadmol.enmath.l3.ui.Cmp
import com.ahmadmol.enmath.l3.ui.EmptyState
import com.ahmadmol.enmath.l3.ui.Foot
import com.ahmadmol.enmath.l3.ui.Grow
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Mg
import com.ahmadmol.enmath.l3.ui.Overline
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.SegBar
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlinx.coroutines.delay
import kotlin.math.exp
import kotlin.math.min

/*
 * EN.MATH L3 · review (SCR-REV-*), ported from js/screens/review.js: mistakes notebook, one mistake, smart review,
 * how review works, G8 error hunter. A mistake is fixed only by solving a NEW variant; "sure but wrong" comes first;
 * spacing 1 → 3 → 7 → 21 days; games never punish (the timer only removes a speed bonus).
 */

private typealias AE = Pair<String, String>
private fun m(tex: String) = "\$" + tex + "\$"
private fun extra(k: String, d: String): String = EM.st.extra[k] as? String ?: d

/* ═══════════ fixtures ═══════════ */

private class Opt(val m: String, val ok: Boolean = false, val why: AE? = null)
private class Twin(val q: String, val opts: List<Opt>)
private val TWINS = mapOf(
    "m1" to Twin("\\frac{1}{2}+\\frac{1}{3}", listOf(
        Opt("\\frac{5}{6}", true),
        Opt("\\frac{2}{5}", why = A("هذا الخطأ نفسه: جمعتَ البسطين والمقامين. وحّد المقامات: ${m("\\frac{3}{6}+\\frac{2}{6}")}", "The same slip: tops and bottoms added. Use ${m("\\frac{3}{6}+\\frac{2}{6}")}")),
        Opt("\\frac{1}{6}", why = A("ضربتَ الكسرين بدل جمعهما.", "You multiplied instead of adding.")),
    )),
    "m2" to Twin("\\sqrt{36+64}", listOf(
        Opt("10", true),
        Opt("14", why = A("الجذر لا يتوزع على الجمع: ${m("\\sqrt{100}=10")}", "A root does not split over a sum: ${m("\\sqrt{100}=10")}")),
        Opt("100", why = A("100 هو ما تحت الجذر. خذ جذره.", "100 is what is under the root. Take its root.")),
    )),
    "m3" to Twin("(x-3)^{2}", listOf(
        Opt("x^{2}-6x+9", true),
        Opt("x^{2}-9", why = A("الحد الأوسط ${m("-6x")} ناقص.", "The middle term ${m("-6x")} is missing.")),
        Opt("x^{2}+9", why = A("ينقص الحد الأوسط، والإشارة تبقى + للمربع.", "The middle term is missing.")),
    )),
    "m4" to Twin("\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}", listOf(
        Opt("6", true),
        Opt("0", why = A("${m("\\frac{0}{0}")} ليست صفرًا. حلّل: ${m("\\frac{(x-3)(x+3)}{x-3}")}", "${m("\\frac{0}{0}")} is not zero. Factor: ${m("\\frac{(x-3)(x+3)}{x-3}")}")),
        Opt("9", why = A("بعد الاختصار يبقى ${m("x+3")}، وعند ${m("x=3")} يساوي 6.", "After cancelling, ${m("x+3")} remains: 6 at ${m("x=3")}.")),
    )),
    "m5" to Twin("g(x)=x^{3}-x,\\ g'(1)", listOf(
        Opt("2", true),
        Opt("1", why = A("مشتق ${m("x^{3}")} هو ${m("3x^{2}")}، فالناتج ${m("3-1=2")}.", "${m("x^{3}")} differentiates to ${m("3x^{2}")}: ${m("3-1=2")}.")),
        Opt("0", why = A("هذه قيمة ${m("g(1)")} لا ${m("g'(1)")}.", "That is ${m("g(1)")}, not ${m("g'(1)")}.")),
    )),
    "m6" to Twin("f'(x)=\\frac{(x-2)(x+1)}{x^{2}+1},\\ x>2", listOf(
        Opt("+", true),
        Opt("-", why = A("على ${m("x>2")} العاملان موجبان والمقام موجب دائمًا.", "For ${m("x>2")} both factors are positive and the denominator always is.")),
        Opt("0", why = A("ينعدم عند 2 فقط، لا على المجال كله.", "It vanishes only at 2, not on the whole interval.")),
    )),
    "m7" to Twin("P(A\\cap B)=\\frac{1}{6},\\ P(B)=\\frac{1}{3},\\ P(A|B)", listOf(
        Opt("\\frac{1}{2}", true),
        Opt("\\frac{1}{18}", why = A("ضربتَ بدل أن تقسم: ${m("P(A|B)=\\frac{P(A\\cap B)}{P(B)}")}", "You multiplied instead of dividing: ${m("P(A|B)=\\frac{P(A\\cap B)}{P(B)}")}")),
        Opt("\\frac{1}{3}", why = A("هذه ${m("P(B)")} نفسها.", "That is ${m("P(B)")} itself.")),
    )),
)

private class Due(val n: AE, val l: Int, val w: AE)
private val DUE = mapOf(
    "g9" to listOf(
        Due(A("القاسم المشترك الأكبر", "Greatest common divisor"), 3, A("اليوم", "today")), Due(A("الأعداد العادية والعشرية", "Rationals & decimals"), 2, A("منذ يومين", "2 days ago")),
        Due(A("الأعداد الطبيعية والصحيحة", "Natural & whole numbers"), 4, A("منذ 3 أيام", "3 days ago")), Due(A("المتطابقات الشهيرة", "Notable identities"), 2, A("اليوم", "today")),
    ),
    "bac" to listOf(
        Due(A("عدم التعيين 0/0", "Indeterminate 0/0"), 2, A("اليوم", "today")), Due(A("قواعد الاشتقاق", "Derivative rules"), 2, A("منذ يومين", "2 days ago")),
        Due(A("المقارب الأفقي", "Horizontal asymptote"), 3, A("اليوم", "today")), Due(A("سلوك التابع عند ±∞", "Behaviour at ±∞"), 4, A("منذ 4 أيام", "4 days ago")),
        Due(A("الإثبات بالتدريج", "Proof by induction"), 3, A("أمس", "yesterday")),
    ),
)
private fun dueCount() = EM.progress?.due?.size ?: if (EM.isBac) 12 else 4
private fun dueText(n: Int) = EM.t("${com.ahmadmol.enmath.l3.core.count(n, "مهارة", "مهارتان", "مهارات", "مهارة")}", if (n == 1) "1 skill" else "$n skills")

/** a skill of the student's own review: its lesson and the question that brings it back */
private class Rev(val d: com.ahmadmol.enmath.l3.core.Due, val item: String)

/** the most skills one review brings back */
private const val REVIEW_ROUND = 3

/** the lessons to review now: the due ones, or, for a review station of the path, the ones that come back next */
private fun reviews(pr: Progress): List<Rev> = pr.due.ifEmpty { if (EM.openStation("review") != null) pr.schedule else emptyList() }.mapNotNull { d ->
    d.items.firstOrNull { !com.ahmadmol.enmath.l3.ex.Items.get(EM.st.stage, it).isNull }?.let { Rev(d, it) }
}

private fun inDays(n: Long): String = when {
    n <= 0L -> EM.t("اليوم", "today"); n == 1L -> EM.t("غدًا", "tomorrow"); n == 2L -> EM.t("بعد يومين", "in 2 days")
    n <= 10 -> EM.t("بعد $n أيام", "in $n days"); else -> EM.t("بعد $n يومًا", "in $n days")
}

private class Hunt(val lines: List<String>, val wrong: Int, val why: AE)
private val HUNT = mapOf(
    "g9" to listOf(
        Hunt(listOf("2(x+3)=10", "2x+3=10", "2x=7", "x=3.5"), 1, A("العدد 2 يُضرب في الحدين: ${m("2x+6=10")}، ومنه ${m("x=2")}.", "2 multiplies both terms: ${m("2x+6=10")}, so ${m("x=2")}.")),
        Hunt(listOf("\\frac{2}{3}+\\frac{1}{4}", "=\\frac{2+1}{3+4}", "=\\frac{3}{7}"), 1, A("لا نجمع المقامات بل نوحّدها: ${m("\\frac{8}{12}+\\frac{3}{12}=\\frac{11}{12}")}", "Denominators are not added: ${m("\\frac{8}{12}+\\frac{3}{12}=\\frac{11}{12}")}")),
        Hunt(listOf("(x-2)^{2}", "=x^{2}-2^{2}", "=x^{2}-4"), 1, A("نسي الحد الأوسط: ${m("(x-2)^{2}=x^{2}-4x+4")}", "The middle term is missing: ${m("(x-2)^{2}=x^{2}-4x+4")}")),
        Hunt(listOf("\\sqrt{9+16}", "=\\sqrt{9}+\\sqrt{16}", "=7"), 1, A("الجذر لا يتوزع على الجمع: ${m("\\sqrt{25}=5")}", "A root does not split over a sum: ${m("\\sqrt{25}=5")}")),
        Hunt(listOf("x^{2}-7x+12=0", "(x-3)(x-4)=0", "x=-3,\\ x=-4"), 2, A("من ${m("x-3=0")} نجد ${m("x=3")} لا ${m("-3")}.", "${m("x-3=0")} gives ${m("x=3")}, not ${m("-3")}.")),
    ),
    "bac" to listOf(
        Hunt(listOf("\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}", "=\\lim_{x\\to 3}\\frac{(x-3)(x+3)}{x-3}", "=\\lim_{x\\to 3}(x-3)=0"), 2, A("بعد الاختصار يبقى ${m("x+3")}، والنهاية 6.", "After cancelling, ${m("x+3")} remains: the limit is 6.")),
        Hunt(listOf("f(x)=x^{3}+2x", "f'(x)=3x^{2}+2x", "f'(2)=16"), 1, A("مشتق ${m("2x")} هو 2: ${m("f'(x)=3x^{2}+2")}", "The derivative of ${m("2x")} is 2: ${m("f'(x)=3x^{2}+2")}")),
        Hunt(listOf("f(x)=e^{2x}", "f'(x)=e^{2x}", "f'(0)=1"), 1, A("${m("(e^{u})'=u'e^{u}")}، أي ${m("f'(x)=2e^{2x}")}", "${m("(e^{u})'=u'e^{u}")}, so ${m("f'(x)=2e^{2x}")}")),
        Hunt(listOf("\\ln 6", "=\\ln 2+\\ln 3", "=\\ln 2\\times\\ln 3"), 2, A("${m("\\ln(ab)=\\ln a+\\ln b")}، لا جداءهما.", "${m("\\ln(ab)=\\ln a+\\ln b")}, not their product.")),
        Hunt(listOf("P(A|B)=\\frac{P(A\\cap B)}{P(B)}", "=\\frac{1}{4}\\times\\frac{1}{2}", "=\\frac{1}{8}"), 1, A("نقسم على ${m("P(B)")} لا نضرب: ${m("\\frac{1}{4}\\div\\frac{1}{2}=\\frac{1}{2}")}", "Divide by ${m("P(B)")}, do not multiply: ${m("\\frac{1}{4}\\div\\frac{1}{2}=\\frac{1}{2}")}")),
    ),
)

/** which unit each fixture mistake belongs to, with the unit's 3D object */
private val UNIT = mapOf(
    "m1" to ("fractions" to A("الأعداد والكسور", "Numbers & fractions")), "m2" to ("fractions" to A("الأعداد والكسور", "Numbers & fractions")),
    "m3" to ("algebra" to A("القوى والحساب بالرموز", "Powers & algebra")), "m4" to ("limit" to A("النهايات والاستمرار", "Limits & continuity")),
    "m5" to ("derivative" to A("الاشتقاق", "Derivatives")), "m6" to ("derivative" to A("الاشتقاق", "Derivatives")),
    "m7" to ("probability" to A("الاحتمالات", "Probability")),
)

/** EM.st.rvFixed: the mistakes fixed this session */
private val fixedSet = mutableStateMapOf<String, Boolean>()

/** [text], [mineT], [rightT]: a real mistake's question and answers in words (the maths ones are [q], [mine], [right]) */
private class Mk(
    val id: String, val skill: J, val q: String, val mine: String?, val right: String?, val why: J, val wh: J, val sure: Boolean, val fixed: Boolean,
    val live: Boolean = false, val text: J = J.NULL, val mineT: J? = null, val rightT: J? = null, val lesson: String? = null,
) {
    /** the unit of a real mistake: book id and unit */
    private val unit: Pair<String, J>? get() {
        val (b, n) = lesson?.split("-")?.takeIf { it.size == 3 } ?: return null
        return D["curriculum"][EM.st.stage].list.firstOrNull { it["id"].str == b }?.get("units")?.list?.firstOrNull { it["n"].str == n }?.let { b to it }
    }
    val unitArt: String get() = UNIT[id]?.first ?: unit?.let { (b, u) -> if (b == "alg" || b == "geo") "u-g9-$b-${u["n"].int}" else "u-bac-${u["n"].int}" } ?: "symbols"
    val unitName: String get() = UNIT[id]?.second?.let { EM.T(it) } ?: unit?.let { EM.T(it.second) } ?: EM.T(skill)
}
private fun plain(s: String) = s.replace("<b>", "").replace("</b>", "")
/** a mistake from the student's log, or null when its question is no longer in the app */
private fun liveMistake(x: J): Mk? {
    val key = x["item"].str
    val q = Items.get(EM.st.stage, key)
    if (q.isNull) return null
    val saved = x["mine"].strOrNull
    val a = Answers.mine(q, saved); val r = Answers.right(q)
    return Mk(key, x["skill"], q["math"].str, a?.tex, r?.tex, Answers.why(q, saved), x["when"], false, x["fixed"].bool, true, q["text"], a?.text, r?.text, x["lesson"].strOrNull)
}
private fun allMistakes(): List<Mk> = if (EM.progress != null) D["mistakes"][EM.st.stage].list.mapNotNull(::liveMistake) else D["mistakes"][EM.st.stage].list.map { x ->
    val id = x["id"].str
    Mk(id, x["skill"], x["q"].str, x["mine"].str, x["right"].str, x["why"], x["when"], x["sure"].bool, x["fixed"].bool || fixedSet[id] == true)
}

/* ═══════════ shared pieces ═══════════ */

/** .rv-ans: your answer (struck) → the right one, on bad / ok tints, equal heights */
@Composable
private fun RvAns(x: Mk) {
    val c = L3.c
    // a type whose answer has no short form shows its explanation only
    if (x.mine == null && x.mineT == null || x.right == null && x.rightT == null) return
    StretchRow(listOf(null, 20.dp, null), gap = 8.dp) { i ->
        when (i) {
            1 -> Box(contentAlignment = Alignment.Center) { Ic("chevF", size = 20.dp, color = c.ink3) }
            else -> {
                val mineSide = i == 0
                val (bg, fg) = if (mineSide) c.badCont to c.onBadCont else c.okCont to c.onOkCont
                val bd = if (mineSide) mix(c.bad, .2f) else mix(c.ok, .22f)
                Column(
                    Modifier.clip(r(12.dp)).background(bg).border(1.dp, bd, r(12.dp)).padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Tx(if (mineSide) EM.t("إجابتك", "You wrote") else EM.t("الصواب", "Right"), style = L3.t.micro.copy(fontWeight = FontWeight.W600, lineHeight = 1.55.em), color = fg, align = TextAlign.Center)
                    val tex = if (mineSide) x.mine else x.right
                    if (tex == null) Tx(
                        plain(EM.T(if (mineSide) x.mineT else x.rightT)), align = TextAlign.Center, color = fg,
                        style = L3.t.label.copy(textDecoration = if (mineSide) androidx.compose.ui.text.style.TextDecoration.LineThrough else null),
                    )
                    else if (mineSide) StruckM(tex, fg, mix(c.bad, .6f)) else M(tex, size = L3.t.sz(20f), color = fg)
                }
            }
        }
    }
}

/** maths with text-decoration: line-through (1.5px) */
@Composable
private fun StruckM(tex: String, color: Color, line: Color) {
    val ys = if ("\\frac" in tex) listOf(.27f, .73f) else listOf(.54f)
    Box(Modifier.drawWithContent {
        drawContent()
        ys.forEach { y -> drawLine(line, Offset(0f, size.height * y), Offset(size.width, size.height * y), 1.5.dp.toPx()) }
    }) { M(tex, size = L3.t.sz(20f), color = color) }
}

/** .rv-card: one mistake (a bad / ok stripe on the start edge) */
@Composable
private fun MkCard(x: Mk) {
    val c = L3.c
    val sh = r(16.dp)
    Box(
        Modifier.fillMaxWidth().fadeUp(0, dur = Mo.md).graphicsLayer { alpha = if (x.fixed) .82f else 1f }
            .elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh),
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 17.dp, top = 17.dp, bottom = 17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Tag(EM.T(x.skill), if (x.fixed) "ok" else "bad", if (x.fixed) "check" else "wrench")
                if (x.sure && !x.fixed) Tag(EM.t("كنت متأكدًا", "You were sure"), "acc", "target")
                Spacer(Modifier.weight(1f))
                Tx(EM.T(x.wh), style = L3.t.micro, color = c.ink3)
            }
            if (x.live) Tx(plain(EM.T(x.text)), style = L3.t.label)
            if (x.q.isNotEmpty()) Box(Modifier.fillMaxWidth().clip(r(12.dp)).background(c.surface2).padding(horizontal = 12.dp, vertical = 8.dp)) { MB(x.q, size = L3.t.sz(20f)) }
            RvAns(x)
            Tx(plain(EM.T(x.why)), style = L3.t.bodyS.copy(lineHeight = 1.65.em), color = c.ink2)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (x.fixed) Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Ic("shieldcheck", size = 18.dp, color = c.ok)
                    Tx(if (x.live) EM.t("أُصلح", "Fixed") else EM.t("أُصلح بصيغة جديدة", "Fixed on a new variant"), style = L3.t.labelS, color = c.ok)
                } else Btn(if (x.live) EM.t("أصلحه الآن", "Fix it now") else EM.t("أصلحه بصيغة جديدة", "Fix it on a new variant"), kind = "ton", size = "sm", icon = "wrench") {
                    if (x.live) EM.go("fix-round", p("go" to 1, "id" to x.id)) else EM.go("mistake", p("id" to x.id))
                }
                Grow()
                IBtn("chevF", label = EM.t("التفاصيل", "Details")) { EM.go("mistake", p("id" to x.id)) }
            }
        }
        Box(Modifier.matchParentSize().padding(start = 1.dp, top = 15.dp, bottom = 15.dp)) {
            Box(
                Modifier.align(Alignment.CenterStart).width(4.dp).fillMaxHeight().graphicsLayer { alpha = .85f }
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)).background(if (x.fixed) c.ok else c.bad),
            )
        }
    }
}

/** .rv-stats.stat3: three tiles that rise in (.25 / .33 / .41 s) and count up */
private class RvStat(val pre: String, val n: Int, val post: String, val l: String, val icon: String, val col: Color)

@Composable
private fun RvStats(items: List<RvStat>) {
    val c = L3.c
    val sh = r(16.dp)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { i, s ->
            Column(
                Modifier.weight(1f).fillMaxHeight().fadeUp(0, rise = 12.dp, dur = Mo.lg, delayMs = 250 + i * 80)
                    .elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(horizontal = 9.dp, vertical = 13.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Ic(s.icon, size = 20.dp, color = s.col)
                CountUp(s.n, L3.t.h2.copy(lineHeight = 1.1.em, fontFeatureSettings = "tnum", textAlign = TextAlign.Center), c.ink, prefix = s.pre, suffix = s.post, id = "rv-stat-$i")
                Tx(s.l, style = L3.t.micro.copy(lineHeight = 1.55.em), color = c.ink2, align = TextAlign.Center)
            }
        }
    }
}

/** .rv-rvis: the companion leans on the reward art (a soft pri glow behind both) */
@Composable
private fun RewardVis(art: String, artSize: androidx.compose.ui.unit.Dp) {
    val glow = mix(L3.c.pri, .18f)
    Row(
        Modifier.padding(top = 8.dp).drawBehind {
            val w = size.width * 1.16f; val h = size.height * 1.08f
            val cx = size.width / 2; val cy = h / 2
            ellipse(Offset(cx, cy), w / 2, h / 2, 0f to glow, 1f to Color.Transparent)
        },
        verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.zIndex(1f).layout { mm, cc ->
            val pl = mm.measure(cc)
            layout((pl.width - 16.dp.roundToPx()).coerceAtLeast(0), pl.height) { pl.placeRelative(0, 0) }
        }) { Cmp(EM.by("celebrate", "success"), 104.dp, force = true) }
        Ill(art, artSize, Modifier.popIn(100, 700, from = .5f, rise = 0.dp))
    }
}

/** the end screens (no top bar): body from the inset + 12, a column foot */
@Composable
private fun EndScreen(foot: @Composable ColumnScope.() -> Unit, body: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScrBody(Modifier.weight(1f), pad = PaddingValues(top = LocalInsets.current.top + 12.dp), content = body)
        Foot(content = foot)
    }
}

@Composable
private fun Celebrate(bottom: androidx.compose.ui.unit.Dp = 24.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(start = Sp.gutter, end = Sp.gutter, top = 24.dp, bottom = bottom),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), content = content,
    )
}

@Composable
private fun CelP(txt: String, maxW: androidx.compose.ui.unit.Dp = 255.dp) =
    Tx(txt, Modifier.widthIn(max = maxW), style = L3.t.bodyS, color = L3.c.ink2, align = TextAlign.Center)

/* ═══════════ SCR-REV-01 · mistakes notebook ═══════════ */

@Composable
private fun MistakesScreen(state: String) {
    val c = L3.c
    val title = EM.t("دفتر الأخطاء", "Mistakes notebook")
    if (state == "loading") { Page(title, large = true) { Skel("cards") }; return }
    val all = allMistakes()
    val open = all.filter { !it.fixed }
    if (state == "empty" || all.isEmpty()) {
        Page(title) {
            EmptyState(
                EM.t("دفترك نظيف", "Your notebook is clear"),
                EM.t("كل خطأ يظهر هنا مع ما تعنيه إجابتك، ويعود بصيغة جديدة حتى يُصلح. الخطأ جزء من التعلّم، لا علامة عليك.", "Every mistake appears here with what your answer meant, and returns as a new variant until fixed. Mistakes are part of learning, not a mark against you."),
                mood = "correct", art = { ArtHero { Ill("empty-notebook", 150.dp) } },
                btn = EM.t("عودة إلى المسار", "Back to the path"), onBtn = { EM.tab("home") },
            )
        }
        return
    }
    val f = extra("rvF", "open")
    val list = all.filter { x -> when (f) { "open" -> !x.fixed; "fixed" -> x.fixed; "sure" -> x.sure && !x.fixed; else -> true } }
        .sortedWith(compareBy<Mk> { it.fixed }.thenByDescending { it.sure })
    val sure = open.count { it.sure }
    val fixedN = all.size - open.size + if (EM.progress != null) 0 else 34
    val totalN = fixedN + open.size
    val groups = LinkedHashMap<String, Pair<String, MutableList<Mk>>>()
    list.forEach { x -> groups.getOrPut(x.unitName) { x.unitArt to mutableListOf() }.second.add(x) }
    Page(
        title, large = true, sub = EM.t("أخطاؤك مجانية: كل واحد منها درس صغير.", "Your mistakes are free: each one is a small lesson."),
        acts = { IBtn("help", label = EM.t("كيف تعمل المراجعة", "How review works")) { EM.go("review-method") } },
        foot = if (open.isEmpty()) null else ({
            val round = com.ahmadmol.enmath.l3.sec.player.FIX_ROUND
            Btn(if (EM.progress != null && open.size > round) EM.t("أصلح $round منها", "Fix $round of them") else EM.t("أصلحها كلها (${open.size})", "Fix them all (${open.size})"), block = true, size = "lg", icon = "wrench") { EM.go("fix-round") }
        }),
    ) {
        /* .rv-hero: progress to «fixed» */
        val glow = mix(c.ok, .14f)
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        Row(
            Modifier.padding(start = Sp.gutter, end = Sp.gutter, bottom = 12.dp).fillMaxWidth().clay(24.dp)
                .drawBehind { ellipse(Offset(if (rtl) 0f else size.width, 0f), size.width * 1.2f, size.height * 1.2f, 0f to glow, .6f to Color.Transparent) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Ill("notebook", 88.dp)
            Column(Modifier.weight(1f)) {
                OverlineLn(EM.t("التقدّم نحو «مُصلح»", "Progress to fixed"))
                Row(Modifier.padding(top = 2.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CountUp(fixedN, L3.t.display.copy(lineHeight = 1.1.em, fontFeatureSettings = "tnum"), c.ok, Modifier.alignByBaseline(), id = "rv-fixed")
                    Tx(EM.t("من $totalN خطأ", "of $totalN mistakes"), Modifier.alignByBaseline(), style = L3.t.labelS, color = c.ink2)
                }
                GBar(fixedN.toFloat() / totalN, c.ok, 8.dp)
            }
        }
        /* .rv-sum */
        val sumItems = listOf(
            Triple(open.size, EM.t("تنتظر الإصلاح", "waiting"), c.bad), Triple(sure, EM.t("كنت متأكدًا", "you were sure"), c.acc),
            Triple(fixedN, EM.t("أُصلحت حتى الآن", "fixed so far"), c.ok),
        )
        StretchRow(listOf(null, null, null), Modifier.padding(horizontal = Sp.gutter), gap = 8.dp) { i ->
            val (n, l, col) = sumItems[i]
            Column(Modifier.clay(16.dp).padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Tx("$n", style = L3.t.h2.copy(lineHeight = 1.1.em, fontFeatureSettings = "tnum"), color = col)
                Tx(l, style = L3.t.micro.copy(lineHeight = 1.55.em), color = c.ink2)
            }
        }
        /* .rv-entry */
        val ents = listOf(
            listOf("calendar", EM.t("المراجعة الذكية", "Smart review"), if (EM.progress == null) EM.t("${dueCount()} مهارات مستحقة", "${dueCount()} skills due") else if (dueCount() == 0) EM.t("لا شيء اليوم", "Nothing today") else "${dueText(dueCount())} · ${EM.t("اليوم", "today")}", "smart-review"),
            listOf("magnifier", EM.t("صيّاد الأخطاء", "Error hunter"), EM.t("أين السطر الخاطئ؟", "Which line is wrong?"), "error-hunter"),
        )
        StretchRow(listOf(null, null), Modifier.padding(horizontal = Sp.gutter).padding(top = 12.dp), gap = 12.dp) { i ->
            val (art, b, s, go) = ents[i]
            Row(
                Modifier.press(scale = .97f) { EM.go(go) }.heightIn(min = 64.dp).clay(16.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Ill(art, 44.dp)
                Column(Modifier.weight(1f)) {
                    Tx(b, style = L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.3.em))
                    Tx(s, Modifier.padding(top = 1.dp), style = L3.t.micro.copy(lineHeight = 1.35.em), color = c.ink2)
                }
            }
        }
        Chips(
            listOf(
                ChipItem("open", EM.t("غير مُصلحة", "To fix"), count = open.size), ChipItem("sure", EM.t("كنت متأكدًا", "Sure but wrong"), "target", sure),
                ChipItem("fixed", EM.t("مُصلحة", "Fixed")), ChipItem("all", EM.t("الكل", "All")),
            ),
            f, Modifier.padding(top = 16.dp),
        ) { EM.st.extra["rvF"] = it }
        if (list.isNotEmpty()) groups.forEach { (key, g) ->
            val inUnit = all.filter { it.unitName == key }
            val fx = inUnit.count { it.fixed }
            Row(
                Modifier.fillMaxWidth().padding(start = Sp.gutter, end = Sp.gutter, top = 20.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Ill(g.first, 44.dp)
                Column(Modifier.weight(1f)) {
                    Tx(key, style = L3.t.h3.copy(fontFamily = L3.f.display, lineHeight = 1.35.em))
                    Tx(EM.t("$fx من ${inUnit.size} مُصلحة", "$fx of ${inUnit.size} fixed"), Modifier.padding(top = 1.dp), style = L3.t.micro.copy(lineHeight = 1.55.em), color = c.ink3)
                }
                GBar(if (inUnit.isEmpty()) 0f else fx.toFloat() / inUnit.size, c.ok, 6.dp, Modifier.width(64.dp))
            }
            Column(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) { g.second.forEach { MkCard(it) } }
        } else {
            Row(
                Modifier.padding(start = Sp.gutter, end = Sp.gutter, top = 12.dp).fillMaxWidth().clip(r(16.dp)).background(c.surface2).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Ic("check", size = 20.dp, color = c.ok)
                Tx(EM.t("لا شيء في هذا التصنيف.", "Nothing in this filter."), style = L3.t.bodyS, color = c.ink2)
            }
        }
        if (sure > 0) Tx(
            EM.t("الأخطاء التي كنت متأكدًا منها تأتي أولًا: هي أكثر ما يستحق الإصلاح.", "Mistakes you were sure about come first: they matter most."),
            Modifier.padding(horizontal = Sp.gutter).padding(top = 16.dp), style = L3.t.micro, color = c.ink3,
        )
    }
}

/* ═══════════ SCR-REV-02 · one mistake ═══════════ */

@Composable
private fun MistakeScreen(pp: P, state: String) {
    val c = L3.c
    val all = allMistakes()
    val id = pp["id"]?.toString()
    val x = all.firstOrNull { it.id == id } ?: all.firstOrNull { !it.fixed } ?: all.firstOrNull()
    if (x == null) { MistakesScreen("empty"); return }
    if (x.live) { LiveMistake(x); return }
    val tw = TWINS.getValue(x.id)
    val done = state == "success" || fixedSet[x.id] == true
    var won by remember(x.id) { mutableStateOf(false) }
    val bad = remember(x.id) { mutableStateListOf<Int>() }
    var shakeN by remember(x.id) { mutableIntStateOf(0) }
    var why by remember(x.id) { mutableStateOf<AE?>(null) }
    Page(EM.T(x.skill)) {
        Column(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth()) {
            OverlineLn(EM.T(x.wh) + " · " + if (x.sure) EM.t("كنت متأكدًا", "you were sure") else EM.t("كنت تخمّن", "you guessed"))
            QMathBox(x.q)
            RvAns(x)
        }
        Column(Modifier.padding(horizontal = Sp.gutter).padding(top = 20.dp).fillMaxWidth()) {
            RvH3("magnifier", EM.t("ما تعنيه إجابتك", "What your answer means"))
            Tx(EM.T(x.why), style = L3.t.bodyS.copy(lineHeight = 1.65.em), color = c.ink2)
        }
        Column(Modifier.padding(horizontal = Sp.gutter).padding(top = 20.dp).fillMaxWidth()) {
            RvH3("puzzle", EM.t("صيغة جديدة لتصلحه", "A new variant to fix it"))
            Tx(EM.t("الخطأ يُعدّ مُصلحًا عندما تحل صيغة جديدة منه، لا السؤال نفسه.", "It counts as fixed when you solve a new variant, not the same question."), style = L3.t.bodyS, color = c.ink2)
            QMathBox(tw.q)
            StretchRow(listOf(null, null, null), gap = 8.dp) { i ->
                val o = tw.opts[i]
                val mark = if ((done || won) && o.ok) "ok" else if (i in bad) "bad" else ""
                val (bd, bg) = when (mark) { "ok" -> c.ok to c.okCont; "bad" -> c.bad to c.badCont; else -> c.line2 to c.surface }
                val sh = r(16.dp)
                Box(
                    Modifier.then(if (mark == "bad") Modifier.shake(shakeN.takeIf { it > 0 && bad.lastOrNull() == i }) else Modifier)
                        .press(enabled = !(done || won), scale = .975f) {
                            if (o.ok) { fixedSet[x.id] = true; won = true; why = null; EM.buzz(12) }
                            else { if (i !in bad) bad.add(i) else { bad.remove(i); bad.add(i) }; shakeN++; why = o.why }
                        }
                        .clip(sh).background(bg).border(if (mark == "") 1.5.dp else 2.5.dp, bd, sh).heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { M(o.m, size = L3.t.sz(20.8f)) }
            }
            // an empty [data-tw].mt3 has no height and its margin collapses into the next .rv-sec margin (20)
            Box(Modifier.then(if (won || done || why != null) Modifier.padding(top = 12.dp) else Modifier).fillMaxWidth()) {
                when {
                    won -> Row(Modifier.fadeUp(0, dur = Mo.md), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Cmp("correct", 60.dp)
                        Banner("shieldcheck", EM.t("أحسنت، أُصلح الخطأ. سيعود في المراجعة بعد 3 أيام لنتأكد أنه ثبت.", "Well done, the mistake is fixed. It returns in review in 3 days to check it stuck."), Modifier.weight(1f), "ok")
                    }
                    done -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Ill("shield", 56.dp)
                        Banner("shieldcheck", EM.t("أُصلح. سيعود في المراجعة بعد 3 أيام لنتأكد أنه ثبت.", "Fixed. It returns in review in 3 days to check it stuck."), Modifier.weight(1f), "ok")
                    }
                    why != null -> androidx.compose.runtime.key(shakeN) { Banner("bulb", EM.T(why), Modifier.fadeUp(0, dur = Mo.md), "hint") }
                }
            }
        }
        Column(Modifier.padding(horizontal = Sp.gutter).padding(top = 20.dp).fillMaxWidth()) {
            RvH3("book", EM.t("ارجع إلى الفكرة", "Back to the idea"))
            LiList(bare = true) {
                Li(EM.t("ملخص الدرس", "Lesson summary"), sub = EM.T(x.skill), icon = "book", sm = true) { EM.go("lesson-ref") }
                Li(EM.t("تدريب قصير على المهارة", "A short practice on the skill"), sub = EM.t("3 أسئلة · نحو 4 دقائق", "3 questions · about 4 min"), icon = "play", sm = true, tile = "acc") {
                    EM.go("smart-review", p("go" to 1))
                }
            }
        }
    }
}

/** one real mistake: the question, both answers, what it means, and the way to fix it (no written variants yet: the question itself returns) */
@Composable
private fun LiveMistake(x: Mk) {
    val c = L3.c
    Page(
        EM.T(x.skill),
        foot = if (x.fixed) null else ({ Btn(EM.t("أصلحه الآن", "Fix it now"), block = true, size = "lg", icon = "wrench") { EM.go("fix-round", p("go" to 1, "id" to x.id)) } }),
    ) {
        Column(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OverlineLn(EM.T(x.wh))
            Tx(plain(EM.T(x.text)), style = L3.t.h3)
            if (x.q.isNotEmpty()) QMathBox(x.q)
            RvAns(x)
        }
        Column(Modifier.padding(horizontal = Sp.gutter).padding(top = 20.dp).fillMaxWidth()) {
            RvH3("magnifier", EM.t("ما تعنيه إجابتك", "What your answer means"))
            Tx(plain(EM.T(x.why)), style = L3.t.bodyS.copy(lineHeight = 1.65.em), color = c.ink2)
            if (x.fixed) Banner("shieldcheck", EM.t("أُصلح هذا الخطأ.", "This mistake is fixed."), Modifier.padding(top = 20.dp), "ok")
        }
    }
}

/* ═══════════ SCR-REV-03 · smart review ═══════════ */

private fun stopReview(tries: List<com.ahmadmol.enmath.l3.core.Try>) = EM.dialog(
    EM.t("توقف المراجعة؟", "Stop reviewing?"), EM.t("ما راجعته محفوظ، والباقي يبقى مستحقًا.", "What you reviewed is saved; the rest stays due."), icon = "bookmark",
    actions = listOf(DlgAction(EM.t("توقف", "Stop"), act = {
        if (tries.isNotEmpty()) EM.finish("left", tries, 5 * tries.count { it.result == "ok" })
        EM.back()
    }), DlgAction(EM.t("تابع", "Keep going"), "pri")),
)

@Composable
private fun SmartReviewScreen(pp: P, state: String) {
    val c = L3.c
    val title = EM.t("المراجعة الذكية", "Smart review")
    val pr = EM.progress
    // read once: finishing the review changes the schedule under it
    val mine = remember { pr?.let(::reviews) }
    if (pr != null && mine != null && pp["done"] == null && mine.isNotEmpty()) { LiveReview(pp, pr, mine); return }
    if (pr != null && pp["done"] != null) { LiveReviewDone(pp, pr); return }
    if (state == "empty" || pr != null) {
        Page(title, close = true) {
            EmptyState(
                EM.t("لا مراجعة مستحقة اليوم", "Nothing due today"),
                EM.t("المهارات تعود في وقتها: بعد يوم، ثم 3، ثم 7، ثم 21 يومًا.", "Skills return on time: after 1, 3, 7, then 21 days.") + (if (pr == null) EM.t(" أقرب مراجعة غدًا.", " The next one is tomorrow.") else pr.schedule.firstOrNull()?.let { " " + EM.t("أقرب مراجعة", "The next one is") + " ${inDays(it.due - pr.today)}." }.orEmpty()),
                mood = "sleep", btn = EM.t("كيف تعمل المراجعة", "How review works"), btnKind = "ton", onBtn = { EM.go("review-method") },
            )
        }
        return
    }
    val due = DUE.getValue(EM.st.stage)
    val isDone = pp["done"] != null || state == "success"
    if (pp["go"] != null && !isDone) {
        val keys = if (EM.isBac) listOf("tf", "input", "categorize") else listOf("tf", "choice", "numline")
        com.ahmadmol.enmath.l3.sec.player.PlayerHost(keys, noFix = true, onExit = { stopReview(it) }, onDone = { ok, total, tries -> EM.finish("review", tries, ok * 5); EM.go("smart-review", p("done" to 1, "ok" to ok, "total" to total), replace = true, anim = "up") })
        return
    }
    if (isDone) {
        val ok = if (pp["ok"] != null) pp.int("ok") else 3
        val total = if (pp["total"] != null) pp.int("total") else 3
        EndScreen(foot = {
            Btn(EM.t("تم", "Done"), block = true, size = "lg") { EM.reset("home", emptyMap(), "down") }
            if (dueCount() > 3) Btn(EM.t("راجع ${dueCount() - 3} مهارات أخرى", "Review ${dueCount() - 3} more skills"), kind = "txt", block = true) { EM.go("smart-review", p("go" to 1)) }
        }) {
            Celebrate {
                RewardVis("star", 84.dp)
                Tx(EM.t("ثبّتّ ما تعلّمته", "You locked it in"), style = L3.t.h1, align = TextAlign.Center)
                CelP(EM.t("المهارات التي راجعتها تعود الآن بفواصل أطول.", "The skills you reviewed now come back at longer intervals."))
                RvStats(listOf(
                    RvStat("", ok, "/$total", EM.t("صحيحة", "correct"), "check", c.ok),
                    RvStat("", min(due.size, 3), "", EM.t("مهارات", "skills"), "refresh", c.pri),
                    RvStat("+", ok * 5, "", "XP", "star", c.gold),
                ))
            }
            Sec(EM.t("المراجعة القادمة", "Next review"))
            BList {
                val whenL = listOf(EM.t("بعد 7 أيام", "in 7 days"), EM.t("بعد 3 أيام", "in 3 days"), EM.t("بعد 21 يومًا", "in 21 days"))
                due.take(3).forEachIndexed { i, d ->
                    val up = i < ok
                    Li(
                        EM.T(d.n), lead = { Mg(min(4, d.l + if (up) 1 else 0), 30.dp) },
                        sub = if (up) "${EM.T(EM.MASTERY[d.l])} ← ${EM.T(EM.MASTERY[min(4, d.l + 1)])}" else EM.T(EM.MASTERY[d.l]),
                        chev = false, end = { PriTag(whenL[i]) },
                    )
                }
            }
        }
        return
    }
    Page(close = true, foot = { Btn(EM.t("ابدأ المراجعة", "Start reviewing"), block = true, size = "lg", icon = "play") { EM.go("smart-review", p("go" to 1)) } }) {
        Celebrate(bottom = 8.dp) {
            Box {
                ArtHero { Ill("calendar", 124.dp, Modifier.popIn(0, 600, from = .5f, rise = 0.dp)) }
                CountBadge(dueCount(), Modifier.align(Alignment.TopEnd).padding(top = 4.dp).offset(x = 6.dp))
            }
            OverlineB(title)
            Tx(EM.t("${dueCount()} مهارات حان وقت مراجعتها", "${dueCount()} skills are due"), style = L3.t.h1, align = TextAlign.Center)
            CelP(EM.t("المراجعة قبل أن تنسى تثبّت المهارة أكثر من إعادة الدرس كله.", "Reviewing just before you forget fixes a skill better than redoing the lesson."), 264.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetaTag("clock", EM.t("نحو 8 دقائق", "about 8 min"))
                MetaTag("refresh", EM.t("أسئلة بصيغ جديدة", "new variants"))
            }
        }
        Sec(EM.t("المستحقة", "Due"))
        BList {
            due.forEach { d ->
                Li(EM.T(d.n), lead = { Mg(d.l, 30.dp) }, sub = EM.T(EM.MASTERY[d.l]), chev = false, end = { Tx(EM.T(d.w), style = L3.t.micro, color = c.ink3) })
            }
        }
        if (dueCount() > due.size) Tx(
            EM.t("و${dueCount() - due.size} مهارات أخرى في الجلسات التالية.", "And ${dueCount() - due.size} more in the next sessions."),
            Modifier.padding(horizontal = Sp.gutter).padding(top = 8.dp), style = L3.t.micro, color = c.ink3,
        )
        WhyNow()
    }
}

/** the student's own review: what is due, then one question per skill */
@Composable
private fun LiveReview(pp: P, pr: Progress, mine: List<Rev>) {
    val c = L3.c
    val round = mine.take(REVIEW_ROUND)
    val onTime = remember { round.any { it.d.due <= pr.today } }
    if (pp["go"] != null) {
        fun own(ts: List<com.ahmadmol.enmath.l3.core.Try>) = ts.mapIndexed { i, t -> t.copy(lesson = round.getOrNull(i)?.d?.lesson) }
        com.ahmadmol.enmath.l3.sec.player.PlayerHost(remember { round.map { com.ahmadmol.enmath.l3.ex.Bank.twin(it.item) } }, noFix = true, onExit = { stopReview(own(it)) }, onDone = { ok, total, tries ->
            EM.finish("review", own(tries), ok * 5, gems = if (onTime) 5 else 0); if (onTime) com.ahmadmol.enmath.l3.core.Energy.fill()
            EM.go("smart-review", p("done" to 1, "ok" to ok, "total" to total, "early" to if (onTime) null else 1, "ls" to round.joinToString(",") { it.d.lesson }), replace = true, anim = "up")
        })
        return
    }
    val early = pr.due.isEmpty()
    Page(close = true, foot = { Btn(EM.t("ابدأ المراجعة", "Start reviewing"), block = true, size = "lg", icon = "play") { EM.go("smart-review", p("go" to 1)) } }) {
        Celebrate(bottom = 8.dp) {
            Box {
                ArtHero { Ill("calendar", 124.dp, Modifier.popIn(0, 600, from = .5f, rise = 0.dp)) }
                CountBadge(mine.size, Modifier.align(Alignment.TopEnd).padding(top = 4.dp).offset(x = 6.dp))
            }
            OverlineB(EM.t("المراجعة الذكية", "Smart review"))
            Tx(
                if (early) EM.t("مراجعة محطتك", "Your station's review")
                else EM.t("حان وقت مراجعة ${com.ahmadmol.enmath.l3.core.count(mine.size, "مهارة واحدة", "مهارتين", "مهارات", "مهارة")}", if (mine.size == 1) "One skill is due" else "${mine.size} skills are due"),
                style = L3.t.h1, align = TextAlign.Center,
            )
            CelP(EM.t("المراجعة قبل أن تنسى تثبّت المهارة أكثر من إعادة الدرس كله.", "Reviewing just before you forget fixes a skill better than redoing the lesson."), 264.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { MetaTag("refresh", EM.t("سؤال لكل مهارة", "one question per skill")) }
        }
        Sec(if (early) EM.t("نراجع الآن", "Reviewing now") else EM.t("المستحقة", "Due"))
        BList {
            round.forEach { r ->
                val l = pr.mastery(r.d.lesson)
                Li(EM.T(com.ahmadmol.enmath.l3.core.lessonName(EM.st.stage, r.d.lesson)), lead = { Mg(l, 30.dp) }, sub = EM.T(EM.MASTERY[l]), chev = false, end = {
                    Tx(if (early) inDays(r.d.due - pr.today) else EM.T(com.ahmadmol.enmath.l3.core.J.of(com.ahmadmol.enmath.l3.core.ago(pr.today - r.d.due))), style = L3.t.micro, color = c.ink3)
                })
            }
        }
        if (mine.size > round.size && !early) Tx(
            EM.t("والباقي في الجلسات التالية (${mine.size - round.size}).", "The rest in the next sessions (${mine.size - round.size})."),
            Modifier.padding(horizontal = Sp.gutter).padding(top = 8.dp), style = L3.t.micro, color = c.ink3,
        )
        WhyNow()
    }
}

/** the end of the student's own review: when each skill comes back */
@Composable
private fun LiveReviewDone(pp: P, pr: Progress) {
    val c = L3.c
    val ok = pp.int("ok"); val total = pp.int("total")
    val ls = pp["ls"]?.toString().orEmpty().split(",").filter { it.isNotEmpty() }
    val left = pr.due.size
    EndScreen(foot = {
        Btn(EM.t("تم", "Done"), block = true, size = "lg") { EM.reset("home", emptyMap(), "down") }
        if (left > 0) Btn(EM.t("راجع ${com.ahmadmol.enmath.l3.core.count(left, "مهارة أخرى", "مهارتين أخريين", "مهارات أخرى", "مهارة أخرى")}", "Review $left more"), kind = "txt", block = true) { EM.go("smart-review", p("go" to 1), replace = true) }
    }) {
        Celebrate {
            RewardVis("star", 84.dp)
            Tx(EM.t("ثبّتّ ما تعلّمته", "You locked it in"), style = L3.t.h1, align = TextAlign.Center)
            CelP(if (pp["early"] != null) EM.t("راجعت قبل الموعد، فيبقى موعد كل مهارة كما هو.", "You reviewed ahead of time, so each skill keeps its date.") else EM.t("ما أجبت عنه صحيحًا يعود بفاصل أطول، وما أخطأت فيه يعود غدًا.", "What you got right returns after a longer gap; what you missed returns tomorrow."))
            RvStats(listOf(
                RvStat("", ok, "/$total", EM.t("صحيحة", "correct"), "check", c.ok), RvStat("", ls.size, "", EM.t("مهارات", "skills"), "refresh", c.pri), RvStat("+", ok * 5, "", "XP", "star", c.gold),
            ))
        }
        if (ls.isNotEmpty()) Sec(EM.t("المراجعة القادمة", "Next review"))
        if (ls.isNotEmpty()) BList {
            ls.forEach { id ->
                val l = pr.mastery(id)
                Li(EM.T(com.ahmadmol.enmath.l3.core.lessonName(EM.st.stage, id)), lead = { Mg(l, 30.dp) }, sub = EM.T(EM.MASTERY[l]), chev = false, end = { pr.schedule.firstOrNull { it.lesson == id }?.let { PriTag(inDays(it.due - pr.today)) } })
            }
        }
    }
}

/** the link to «how review works» under the due list */
@Composable
private fun WhyNow() {
    val c = L3.c
    Row(
        Modifier.padding(start = Sp.gutter, end = Sp.gutter, top = 16.dp).fillMaxWidth().press(scale = .985f) { EM.go("review-method") }
            .clip(r(16.dp)).background(c.surface2).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic("help", size = 20.dp, color = c.pri)
        Tx(EM.t("لماذا هذه المهارات الآن؟", "Why these skills now?"), Modifier.weight(1f), style = L3.t.labelS)
        Ic("chevF", size = 18.dp, color = c.ink3)
    }
}

/** .rv-due .li .tag: a pri-soft tag */
@Composable
private fun PriTag(txt: String) {
    val c = L3.c
    Box(Modifier.height(24.dp).clip(r(8.dp)).background(c.priSoft).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
        Tx(txt, style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = c.pri, maxLines = 1, softWrap = false)
    }
}

/** .as-meta .tag: a 30 pill on the surface */
@Composable
private fun MetaTag(icon: String, txt: String) {
    val c = L3.c
    Row(
        Modifier.height(30.dp).clay(15.dp).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic(icon, size = 14.dp, color = c.ink2, sw = 2.2f)
        Tx(txt, style = L3.t.labelS, color = c.ink2, maxLines = 1, softWrap = false)
    }
}

/** .rv-cbadge: the due count on the calendar (pops in at .35 s) */
@Composable
private fun CountBadge(n: Int, modifier: Modifier) {
    val c = L3.c
    Box(
        modifier.popIn(350, 500, from = .5f, rise = 0.dp)
            .dropShadow(Pill, Shadow(radius = 16.dp, spread = (-8).dp, offset = DpOffset(0.dp, 8.dp), color = mix(c.acc, .8f)))
            .dropShadow(Pill, Shadow(radius = 0.dp, spread = 4.dp, color = c.bg))
            .height(40.dp).widthIn(min = 40.dp).clip(Pill).background(c.acc).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) { Plain("$n", L3.t.num(18.4f, 700, 1f), c.onAcc) }
}

/* ═══════════ SCR-REV-04 · how review works ═══════════ */

private const val CW = 320f
private const val CH = 150f
private const val CPAD = 24f
private const val CDAYS = 24f
private val REVIEWS = listOf(1f, 3f, 7f, 21f)
private val CS = listOf(.7f, 1.8f, 4.2f, 10f, 30f)
private fun csx(d: Float) = CPAD + d / CDAYS * (CW - 2 * CPAD)
private fun csy(r: Float) = CH - CPAD - r * (CH - 2 * CPAD - 8)

/** the remembering curve with reviews (drawn in, area fades in, review dots pop) */
@Composable
private fun CurveView() {
    val c = L3.c
    val still = Mo.still
    val draw = remember { Animatable(if (still) 1f else 0f) }
    val fade = remember { Animatable(if (still) 1f else 0f) }
    val dots = List(4) { remember { Animatable(if (still) 1f else 0f) } }
    LaunchedEffect(Unit) { if (!still) draw.animateTo(1f, tween(1400, easing = Mo.std)) }
    LaunchedEffect(Unit) { if (!still) { delay(500); fade.animateTo(1f, tween(1000, easing = Mo.std)) } }
    dots.forEachIndexed { i, a -> LaunchedEffect(Unit) { if (!still) { delay(500L + i * 140L); a.animateTo(1f, tween(400, easing = Mo.spring2)) } } }
    val tm = rememberTextMeasurer()
    val lbStyle = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W600, fontSize = 11.sp, color = c.ink2)
    val capStyle = TextStyle(fontFamily = L3.f.body, fontWeight = FontWeight.W500, fontSize = 10.5.sp, color = c.ink3)
    val cap = EM.t("ما تتذكره", "what you remember")
    val (curve, base) = remember {
        val p = Path(); var t0 = 0f; var first = true
        (REVIEWS + CDAYS).forEachIndexed { k, tEnd ->
            var x = t0
            while (x <= tEnd + 1e-6f) {
                val rr = .25f + .75f * exp(-(x - t0) / CS[k])
                if (first) { p.moveTo(csx(x), csy(rr)); first = false } else p.lineTo(csx(x), csy(rr))
                x += .25f
            }
            if (k < REVIEWS.size) p.lineTo(csx(tEnd), csy(1f))
            t0 = tEnd
        }
        val b = Path(); var x = 0f; var f2 = true
        while (x <= CDAYS + 1e-6f) { val y = csy(.08f + .92f * exp(-x / .9f)); if (f2) { b.moveTo(csx(x), y); f2 = false } else b.lineTo(csx(x), y); x += .25f }
        p to b
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(CW / CH)) {
            val k = size.width / CW
            scale(k, k, Offset.Zero) {
                drawLine(c.line2, Offset(CPAD, CH - CPAD), Offset(CW - CPAD, CH - CPAD), 1f)
                drawLine(c.line2, Offset(CPAD, CPAD - 6), Offset(CPAD, CH - CPAD), 1f)
                drawPath(base, c.ink3.copy(alpha = c.ink3.alpha * .7f), style = Stroke(1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))))
                val area = Path().apply { addPath(curve); lineTo(csx(CDAYS), csy(0f)); lineTo(csx(0f), csy(0f)); close() }
                drawPath(area, mix(c.pri, .10f).let { it.copy(alpha = it.alpha * fade.value) })
                val pm = PathMeasure().apply { setPath(curve, false) }
                val seg = Path()
                pm.getSegment(0f, pm.length * draw.value, seg, true)
                drawPath(seg, c.pri, style = Stroke(2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                REVIEWS.forEachIndexed { i, d ->
                    val s = dots[i].value
                    if (s > 0f) {
                        drawCircle(c.surface, 6f * s, Offset(csx(d), csy(1f)))
                        drawCircle(c.acc, 4f * s, Offset(csx(d), csy(1f)))
                    }
                }
            }
            REVIEWS.forEach { d ->
                val t = tm.measure("${d.toInt()}", lbStyle)
                drawText(t, topLeft = Offset(csx(d) * k - t.size.width / 2f, (CH - 8) * k - t.firstBaseline))
            }
            val ct = tm.measure(cap, capStyle)
            drawText(ct, topLeft = Offset((CW - CPAD) * k - ct.size.width, (CPAD - 10) * k - ct.firstBaseline))
        }
    }
}

@Composable
private fun ReviewMethodScreen() {
    val c = L3.c
    Page(
        EM.t("كيف تعمل المراجعة", "How review works"), large = true, sub = EM.t("ننسى بسرعة، والمراجعة في وقتها تبطئ النسيان.", "We forget fast; well-timed review slows it down."),
        foot = { if (EM.progress == null || dueCount() > 0) Btn(if (EM.progress == null) EM.t("راجع ${dueCount()} مهارات الآن", "Review ${dueCount()} skills now") else EM.t("راجع الآن: ${dueText(dueCount())}", "Review now: ${dueText(dueCount())}"), block = true, size = "lg", icon = "refresh") { EM.go("smart-review") } },
    ) {
        Column(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth().clay(16.dp).padding(16.dp)) {
            CurveView()
            Row(Modifier.padding(top = 8.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                listOf(true, false).forEach { with ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Canvas(Modifier.size(18.dp, 4.dp)) {
                            if (with) drawLine(c.pri, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 3.dp.toPx())
                            else drawLine(c.ink3, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())))
                        }
                        Tx(if (with) EM.t("مع المراجعة", "with review") else EM.t("بلا مراجعة", "without"), style = L3.t.micro, color = c.ink2)
                    }
                }
            }
        }
        Sec(EM.t("الفواصل", "The intervals"))
        Column(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth()) {
            val steps = listOf(
                A("بعد يوم", "After 1 day") to A("أول عودة سريعة، قبل أن تبهت الفكرة.", "A quick first return before the idea fades."),
                A("بعد 3 أيام", "After 3 days") to A("إن أجبت صحيحًا يطول الفاصل.", "Answer right and the gap grows."),
                A("بعد 7 أيام", "After 7 days") to A("المهارة صارت «ثابتة».", "The skill becomes Proficient."),
                A("بعد 21 يومًا", "After 21 days") to A("مراجعة الإتقان، ثم فواصل أطول.", "A mastery check, then longer gaps."),
            )
            val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            Box(Modifier.fillMaxWidth().drawBehind {
                val x = if (rtl) size.width - 14.dp.toPx() else 14.dp.toPx()
                drawLine(c.line, Offset(x, 14.dp.toPx()), Offset(x, size.height - 14.dp.toPx()), 2.dp.toPx())
            }) {
                Column(Modifier.fillMaxWidth()) {
                    steps.forEachIndexed { i, (h, s) ->
                        Box(Modifier.fillMaxWidth().fadeUp(0, dur = Mo.md)) {
                            Column(Modifier.fillMaxWidth().padding(start = 36.dp, top = 8.dp, bottom = 12.dp)) {
                                Tx(EM.T(h), style = L3.t.label)
                                Tx(EM.T(s), Modifier.padding(top = 4.dp), style = L3.t.bodyS, color = c.ink2)
                            }
                            Box(
                                Modifier.padding(top = 8.dp).offset(x = (-1).dp).size(30.dp)
                                    .dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 4.dp, color = c.bg)).clip(CircleShape).background(c.pri),
                                contentAlignment = Alignment.Center,
                            ) { Plain("${listOf(1, 3, 7, 21)[i]}", L3.t.num(12f, 700, 1f), c.onPri) }
                        }
                    }
                }
            }
            Tx(EM.t("إن أخطأت يعود الفاصل إلى البداية، دون أن تخسر شيئًا آخر.", "A miss resets the gap to the start, and nothing else is lost."), style = L3.t.micro, color = c.ink3)
        }
        Sec(EM.t("ثقتك تغيّر الخطة", "Your confidence shapes the plan"))
        Tx(EM.t("بعد بعض الأسئلة نسألك: هل أنت متأكد؟", "After some questions we ask: how sure are you?"), Modifier.padding(horizontal = Sp.gutter).padding(bottom = 12.dp), style = L3.t.bodyS, color = c.ink2)
        Row(Modifier.padding(horizontal = Sp.gutter).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(EM.t("متأكد", "Sure"), EM.t("ربما", "Maybe"), EM.t("أخمّن", "Guessing")).forEachIndexed { i, l ->
                val on = i == 0
                Row(
                    Modifier.weight(1f).heightIn(min = 44.dp).clip(Pill).background(if (on) c.priSoft else c.surface).border(1.5.dp, if (on) c.pri else c.line2, Pill),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (on) Ic("target", size = 18.dp, color = c.pri)
                    Tx(l, style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = if (on) c.pri else c.ink)
                }
            }
        }
        /* .rv-mx: right / wrong × sure / maybe / guess */
        val heads = listOf("", EM.t("متأكد", "Sure"), EM.t("ربما", "Maybe"), EM.t("أخمّن", "Guess"))
        val rows = listOf(
            EM.t("صح", "Right") to listOf(Triple("good", EM.t("ثابتة", "Solid"), EM.t("فاصل أطول", "longer gap")), Triple("", EM.t("تثبيت", "Firming"), EM.t("مراجعة قريبة", "review soon")), Triple("", EM.t("حظ", "Lucky"), EM.t("تعود قريبًا", "returns soon"))),
            EM.t("خطأ", "Wrong") to listOf(Triple("top", EM.t("الأهم", "Top priority"), EM.t("أول الإصلاح", "fixed first")), Triple("", EM.t("إصلاح", "Fix"), EM.t("صيغة جديدة", "new variant")), Triple("", EM.t("متوقع", "Expected"), EM.t("نعيد الشرح", "we re-teach"))),
        )
        val mxW = listOf(56.dp, null, null, null)
        Column(Modifier.padding(horizontal = Sp.gutter).padding(top = 16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StretchRow(mxW, gap = 6.dp) { i -> MxHead(heads[i]) }
            rows.forEach { (h, cells) ->
                StretchRow(mxW, gap = 6.dp) { i ->
                    if (i == 0) MxHead(h)
                    else {
                        val (cls, b, s) = cells[i - 1]
                        val (bg, fg) = when (cls) { "good" -> c.okCont to c.onOkCont; "top" -> c.badCont to c.onBadCont; else -> c.surface to c.ink }
                        val sh = r(12.dp)
                        Column(
                            Modifier.hl(sh, c).clip(sh).background(bg).then(if (cls == "") Modifier.border(1.dp, c.line, sh) else Modifier).heightIn(min = 64.dp).padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Tx(b, style = L3.t.labelS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em), color = fg, align = TextAlign.Center)
                            Tx(s, style = L3.t.micro.copy(lineHeight = 1.4.em), color = fg, align = TextAlign.Center)
                        }
                    }
                }
            }
        }
        Row(
            Modifier.padding(start = Sp.gutter, end = Sp.gutter, top = 16.dp).fillMaxWidth().clay(16.dp).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Ill("target", 56.dp)
            Column(Modifier.weight(1f)) {
                Tx(EM.t("دقة ثقتك", "Your calibration"), style = L3.t.label)
                Tx(EM.t("حين تقول «متأكد» تصيب في 86% من المرات", "When you say “sure” you are right 86% of the time"), Modifier.padding(top = 4.dp), style = L3.t.micro, color = c.ink2)
                GBar(.86f, c.ok, 8.dp, Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun MxHead(txt: String) {
    Box(Modifier.padding(4.dp), contentAlignment = Alignment.Center) {
        Tx(txt, style = L3.t.micro.copy(fontWeight = FontWeight.W700, lineHeight = 1.4.em), color = L3.c.ink2, align = TextAlign.Center)
    }
}

/* ═══════════ G8 · error hunter ═══════════ */

private const val ROUND_S = 40

private fun endHunt() = EM.dialog(
    EM.t("تنهي اللعبة؟", "End the game?"), EM.t("لا شيء يُخصم منك. تُحفظ الجولات التي أنهيتها.", "Nothing is taken from you. Finished rounds are kept."), icon = "game",
    actions = listOf(DlgAction(EM.t("أنهِ", "End"), act = { EM.back() }), DlgAction(EM.t("تابع", "Keep playing"), "pri")),
)

@Composable
private fun ErrorHunterScreen(pp: P, state: String) {
    val c = L3.c
    if (state == "success" || pp["done"] != null) {
        val found = if (pp["found"] != null) pp.int("found") else 5
        val quick = if (pp["quick"] != null) pp.int("quick") else 4
        EndScreen(foot = {
            Btn(EM.t("العب مجددًا", "Play again"), block = true, size = "lg", icon = "refresh") { EM.go("error-hunter", emptyMap()) }
            Btn(EM.t("تم", "Done"), kind = "txt", block = true) { EM.back() }
        }) {
            Celebrate {
                RewardVis(if (quick >= 4) "trophy" else "medal", 92.dp)
                OverlineB(EM.t("صيّاد الأخطاء", "Error hunter"))
                Tx(if (quick >= 4) EM.t("عين المصحح", "A marker’s eye") else EM.t("صيد موفق", "Good hunting"), style = L3.t.h1, align = TextAlign.Center)
                CelP(EM.t("اكتشاف أخطاء غيرك يدرّبك على اكتشاف أخطائك قبل المصحح.", "Spotting others’ mistakes trains you to catch your own before the marker does."))
                RvStats(listOf(
                    RvStat("", found, "/5", EM.t("أخطاء وجدتها", "found"), "search", c.ok),
                    RvStat("", quick, "", EM.t("من أول نظرة", "at first look"), "bolt", c.acc),
                    RvStat("+", found * 4 + quick * 2, "", "XP", "star", c.gold),
                ))
            }
            Row(
                Modifier.padding(horizontal = Sp.gutter).fillMaxWidth().clay(16.dp).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Ill("gem", 48.dp)
                Column(Modifier.weight(1f)) {
                    Tx("${EM.sgn(if (pp["gems"] != null) pp.int("gems") else 5)} ${EM.t("جواهر", "gems")}", style = L3.t.label)
                    Tx(EM.t("للتجميل فقط", "Cosmetic only"), style = L3.t.micro, color = c.ink2)
                }
            }
        }
        return
    }
    val R = HUNT.getValue(EM.st.stage)
    var k by remember { mutableIntStateOf(0) }
    var found by remember { mutableIntStateOf(0) }
    var quick by remember { mutableIntStateOf(0) }
    var tries by remember { mutableIntStateOf(0) }
    var left by remember { mutableIntStateOf(ROUND_S) }
    var solved by remember { mutableStateOf(false) }
    var badIdx by remember { mutableStateOf<Int?>(null) }
    var badSeq by remember { mutableIntStateOf(0) }
    val r = R[k]
    LaunchedEffect(k) {
        if (EM.st.static) return@LaunchedEffect
        while (left > 0) {
            delay(1000)
            if (solved) return@LaunchedEffect
            left--
        }
        EM.toast(EM.t("انتهت مكافأة السرعة. خذ وقتك، لا شيء يضيع.", "The speed bonus ended. Take your time; nothing is lost."), icon = "clock")
    }
    LaunchedEffect(badSeq) { if (badSeq > 0) { delay(700); badIdx = null } }
    val next = {
        if (solved) {
            if (k + 1 >= R.size) {
                val s = EM.finish("hunt", xp = found * 4 + quick * 2, gems = 5)
                EM.go("error-hunter", p("done" to 1, "found" to found, "quick" to quick, "gems" to (s?.gems ?: 5)), replace = true, anim = "up")
            }
            else { k++; tries = 0; solved = false; left = ROUND_S; badIdx = null }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            // .player-top (.scr.player: gap s3, inline-end s4); min-height 56 is border-box (76 with the inset)
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(top = LocalInsets.current.top, start = 8.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            IBtn("close", label = EM.t("خروج", "Exit")) { endHunt() }
            SegBar(R.indices.map { i -> if (i < k) "done" else if (i == k) "now" else "" }, Modifier.weight(1f))
            Box(Modifier.widthIn(min = 40.dp), contentAlignment = Alignment.Center) { Plain("${k + 1}/${R.size}", L3.t.num(13f, 700, 1.3f), c.ink2) }
        }
        val out = left <= 0
        val tw by animateFloatAsState(left.toFloat() / ROUND_S, if (left == ROUND_S) tween(0) else tween(1000, easing = LinearEasing), label = "eh")
        Box(Modifier.padding(start = Sp.gutter, end = Sp.gutter, top = 8.dp).fillMaxWidth().height(5.dp).clip(r(3.dp)).background(c.surface3)) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(tw.coerceIn(0f, 1f)).clip(r(3.dp)).background(if (out) c.ink3 else c.acc))
        }
        androidx.compose.runtime.key(k) {
            ScrBody(Modifier.weight(1f)) {
                Column(Modifier.padding(start = Sp.gutter, end = Sp.gutter, top = 16.dp).fillMaxWidth()) {
                    KindPill("search", EM.t("صيّاد الأخطاء", "Error hunter"))
                    Tx(EM.t("أين السطر الخاطئ؟", "Which line is wrong?"), Modifier.padding(top = 8.dp), style = L3.t.h2)
                    Column(Modifier.padding(top = 16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        r.lines.forEachIndexed { i, ln ->
                            val ok = solved && i == r.wrong
                            val bad = badIdx == i
                            val dim = solved && !ok
                            val sh = r(16.dp)
                            val (bd, bg) = when { ok -> c.ok to c.okCont; bad -> c.bad to c.badCont; else -> c.line to c.surface }
                            Row(
                                Modifier.fillMaxWidth().shake(if (bad) badSeq else null).graphicsLayer { alpha = if (dim) .55f else 1f }
                                    .press(enabled = !solved, scale = .975f) {
                                        if (i == r.wrong) {
                                            solved = true; found++; if (tries == 0 && left > 0) quick++
                                            EM.buzz(12)
                                        } else {
                                            tries++; badIdx = i; badSeq++
                                            EM.toast(EM.t("هذا السطر صحيح. تتبّع الانتقال من سطر إلى الذي يليه.", "That line is right. Follow how each line leads to the next."), icon = "search", ms = 2000)
                                        }
                                    }
                                    .elev(1, sh, c).hl(sh, c).clip(sh).background(bg).border(if (ok || bad) 2.5.dp else 1.5.dp, bd, sh)
                                    .heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.size(26.dp).clip(CircleShape).background(if (ok) c.ok else c.priSoft), contentAlignment = Alignment.Center) {
                                    Plain("${i + 1}", L3.t.num(12f, 700, 1f), if (ok) c.surface else c.pri)
                                }
                                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { M(ln, size = L3.t.sz(19.2f)) }
                            }
                        }
                    }
                    if (solved) Banner("check", Modifier.padding(top = 16.dp).fadeUp(0, dur = Mo.md), "ok") {
                        Tx("**${if (tries == 0) EM.t("من أول نظرة.", "At first look.") else EM.t("وجدته.", "Found it.")}** ${EM.T(r.why)}")
                    }
                }
            }
        }
        Foot {
            Btn(
                if (!solved) EM.t("اضغط السطر الخاطئ", "Tap the wrong line") else if (k == R.size - 1) EM.t("النتيجة", "See result") else EM.t("الجولة التالية", "Next round"),
                block = true, size = "lg", disabled = !solved,
            ) { next() }
        }
    }
}

/* ═══════════ registration ═══════════ */

/** registers the screens of js/screens/review.js */
fun registerReview() {
    EM.reg(ScreenDef("mistakes", "review", "دفتر الأخطاء", "Mistakes notebook", states = listOf("default", "empty", "loading"), ownLoading = true) { _, c -> MistakesScreen(c.state) })
    EM.reg(ScreenDef("mistake", "review", "خطأ واحد", "One mistake", states = listOf("default", "success")) { p, c -> MistakeScreen(p, c.state) })
    EM.reg(ScreenDef("smart-review", "review", "المراجعة الذكية", "Smart review", modal = true, states = listOf("default", "success", "empty")) { p, c -> SmartReviewScreen(p, c.state) })
    EM.reg(ScreenDef("review-method", "review", "كيف تعمل المراجعة", "How review works") { _, _ -> ReviewMethodScreen() })
    EM.reg(ScreenDef("error-hunter", "review", "صيّاد الأخطاء (G8)", "Error hunter (G8)", modal = true, cls = "player", states = listOf("default", "success")) { p, c -> ErrorHunterScreen(p, c.state) })
}
