package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.ahmadmol.enmath.l3.core.EM

/* ═══════════ catalogue (games.js GAMES) ═══════════ */

internal class Gm(
    val id: String, val stage: String, val icon: String, val tint: String,
    val ar: String, val en: String, val skill: Pair<String, String>, val best: Int,
    val rules: List<Pair<String, String>>, val go: String? = null,
) {
    val title: String get() = EM.t(ar, en)
    val skillT: String get() = if (id == "g3" && EM.progress != null) EM.t("الكسور المتكافئة", "Equivalent fractions") else EM.t(skill.first, skill.second)
}

private fun A(ar: String, en: String) = ar to en

internal val GAMES: Map<String, Gm> = linkedMapOf(
    "g1" to Gm("g1", "g9", "numline", "pri", "سباق خط الأعداد", "Number-line race", A("موقع الأعداد على المستقيم", "Placing numbers on the line"), 50,
        listOf(A("يظهر عدد: كسر أو عشري أو جذر.", "A number appears: a fraction, decimal or root."), A("اختر النقطة التي تمثّله على المستقيم.", "Pick the point that shows it on the line."), A("ست جولات. الخطأ يشرح نفسه ولا يُنهي اللعبة.", "Six rounds. A wrong pick explains itself and never ends the game."))),
    "g2" to Gm("g2", "g9", "balance", "acc", "ميزان المعادلات", "Equation balance", A("حل معادلات الدرجة الأولى", "Solving linear equations"), 40,
        listOf(A("على كل كفة طرف من المعادلة.", "Each pan holds one side of the equation."), A("اختر قيمة x التي توازن الكفتين.", "Pick the value of x that balances the pans."), A("راقب الميزان: يميل نحو الطرف الأثقل.", "Watch the beam: it tips toward the heavier side."))),
    "g3" to Gm("g3", "g9", "gm-ship", "hint", "سفينة الكسور", "Fraction ship", A("مقارنة الكسور", "Comparing fractions"), 60,
        listOf(A("أمام السفينة بوابتان، على كل منهما كسر.", "Two gates ahead, each with a fraction."), A("قُد السفينة نحو الكسر الأكبر، أو اختر «متساويان».", "Steer toward the larger fraction, or pick \"equal\"."), A("الضرب التبادلي أسرع طريقة للمقارنة.", "Cross-multiplying is the quickest check."))),
    "g5" to Gm("g5", "g9", "compass", "gold", "ألغاز الإنشاء", "Construction puzzles", A("الزوايا في المثلث والدائرة", "Angles in triangles and circles"), 40,
        listOf(A("شكل هندسي فيه زاوية مجهولة.", "A figure with one unknown angle."), A("استنتجها من خواص الشكل، لا بالقياس.", "Deduce it from the figure, not by measuring."), A("خمسة ألغاز تزداد صعوبة.", "Five puzzles, each a little harder."))),
    "g6" to Gm("g6", "g9", "bolt", "gem", "سباق الحساب الذهني", "Mental maths sprint", A("الحساب بالكسور والقوى والجذور", "Fractions, powers and roots"), 95,
        listOf(A("ثماني عمليات قصيرة تُحسب ذهنيًا.", "Eight short calculations, done in your head."), A("الشريط الذهبي يمنح نقاطًا إضافية للسرعة فقط.", "The gold bar only adds bonus points for speed."), A("لا شيء يُخصم إذا تأخرت.", "Nothing is taken away if you are slow."))),
    "g10" to Gm("g10", "g9", "gm-chain", "ok", "سلسلة الأعداد", "Number chain", A("اكتشاف القاعدة في متتالية", "Spotting a sequence rule"), 50,
        listOf(A("سلسلة أعداد تتبع قاعدة.", "A chain of numbers follows a rule."), A("اكتشف القاعدة واختر الحلقة التالية.", "Find the rule and pick the next link."), A("القاعدة قد تكون جمعًا أو ضربًا أو مربعات.", "The rule may add, multiply or square."))),
    "g4" to Gm("g4", "bac", "target", "acc", "مطاردة التوابع", "Function chase", A("حل f(x) = k بيانيًا وجبريًا", "Solving f(x) = k graphically and algebraically"), 40,
        listOf(A("نقطة تتحرك على منحنى التابع.", "A point moves along the curve."), A("حرّكها حتى تلتقط الخط الأفقي y = k.", "Move it until it catches the line y = k."), A("محاولتان لكل جولة، ثم يظهر الحل.", "Two tries per round, then the answer shows."))),
    "g7" to Gm("g7", "bac", "gm-maze", "hint", "متاهة المشتقات", "Derivative maze", A("قواعد الاشتقاق", "Derivative rules"), 50,
        listOf(A("في كل غرفة تابع وثلاثة أبواب.", "Each room has a function and three doors."), A("افتح باب المشتق الصحيح لتتقدم.", "Open the door with the right derivative to move on."), A("الباب الخطأ يريك القاعدة، ثم تتابع.", "A wrong door shows you the rule, then you carry on."))),
    "g9" to Gm("g9", "bac", "graph", "pri", "مطابقة الرسم", "Graph match", A("قراءة منحنيات التوابع المرجعية", "Reading reference curves"), 40,
        listOf(A("يظهر تابع بصيغته.", "A function appears by its formula."), A("اختر منحناه من ثلاثة منحنيات.", "Pick its curve from three."), A("انتبه للنهايات والتقاطع مع المحورين.", "Watch the limits and where it crosses the axes."))),
    "g8" to Gm("g8", "bac", "search", "bad", "صيّاد الأخطاء", "Error hunter", A("اكتشاف الخطأ في حل مكتوب", "Finding the error in a written solution"), 0, emptyList(), go = "error-hunter"),
)

internal fun stageGames(): List<String> = GAMES.keys.filter { GAMES.getValue(it).stage == EM.st.stage }

/** EM.st.gameBest[g] ?? GAMES[g].best */
internal fun best(g: String): Int = EM.progress?.best(g) ?: (EM.st.extra["gameBest:$g"] as? Int) ?: GAMES.getValue(g).best
internal fun setBest(g: String, v: Int) { EM.st.extra["gameBest:$g"] = v }

/** games spend one energy when a round is finished */
internal fun energy(): Int = com.ahmadmol.enmath.l3.core.Energy.now()

internal val ROUNDS_N = mapOf("g1" to 6, "g2" to 6, "g3" to 6, "g5" to 5, "g6" to 8, "g10" to 6, "g4" to 5, "g7" to 6, "g9" to 5)
internal fun maxP(g: String) = (ROUNDS_N[g] ?: 1) * (if (g == "g6") 15 else 10)
internal fun medalTier(g: String): Int {
    val b = best(g)
    if (GAMES.getValue(g).go != null || ROUNDS_N[g] == null || b == 0) return 0
    val r = b.toDouble() / maxP(g)
    return if (r >= .9) 3 else if (r >= .7) 2 else 1
}
internal val MEDAL = listOf("ميدالية برونزية" to "Bronze medal", "ميدالية فضية" to "Silver medal", "ميدالية ذهبية" to "Gold medal")
internal fun pct(g: String): Float = (best(g).toFloat() / maxP(g)).coerceIn(0f, 1f).let { kotlin.math.round(it * 100f) / 100f }

/** game-intro / game-result fall back to the stage's featured game */
internal fun featG() = if (EM.isBac) "g9" else "g1"

/* ═══════════ materials (art.js EMA.P: light, base, shade, deep) ═══════════ */

private fun hx(s: String): Color = Color(0xFF000000L or s.removePrefix("#").toLong(16))
private fun m4(a: String, b: String, c: String, d: String) = listOf(hx(a), hx(b), hx(c), hx(d))

internal val PAL: Map<String, List<Color>> = mapOf(
    "jade" to m4("#6FDCC0", "#17A889", "#0C7360", "#085244"),
    "mint" to m4("#C9F3E7", "#8EDDC8", "#56B79E", "#2F8A73"),
    "saffron" to m4("#FFE19A", "#F6AE2D", "#C9790C", "#94560A"),
    "coral" to m4("#FFB5A3", "#F47657", "#C24A31", "#8E3120"),
    "rose" to m4("#FFC1D8", "#EE7FAF", "#BF4C80", "#8A2F5A"),
    "indigo" to m4("#A9B4FF", "#5A69E0", "#3640A6", "#232B75"),
    "plum" to m4("#C7A3D6", "#8A5DA0", "#613D74", "#41274F"),
    "navy" to m4("#6377A3", "#33456F", "#1F2C4C", "#141D33"),
    "sky" to m4("#B5E2FF", "#5BB4F0", "#2E7FC0", "#1D5A8C"),
    "brass" to m4("#FFEBB0", "#E4BA55", "#AE8227", "#7A5A17"),
    "camel" to m4("#F1D6A6", "#CFA466", "#9E7640", "#6E5029"),
    "cream" to m4("#FFFFFF", "#F6EFE0", "#DCCDAE", "#B8A682"),
    "paper" to m4("#FFFFFF", "#F3F5F8", "#D3DAE3", "#AEB8C6"),
    "slate" to m4("#C5CED8", "#8C99A8", "#5E6B7A", "#414C59"),
)
internal fun pc(m: String, i: Int): Color = PAL.getValue(m)[i]
internal val INK = hx("#2A323A")
internal val WH = Color.White

/** per game: the art material and its accent material */
internal val GCM = mapOf("g1" to "sky", "g2" to "coral", "g3" to "indigo", "g5" to "saffron", "g6" to "rose", "g10" to "jade", "g4" to "coral", "g7" to "plum", "g9" to "sky", "g8" to "indigo")
internal val GC2M = mapOf("g1" to "coral", "g2" to "jade", "g3" to "saffron", "g5" to "indigo", "g6" to "saffron", "g10" to "saffron", "g4" to "saffron", "g7" to "saffron", "g9" to "coral", "g8" to "coral")

/** the game's tint (--gc, --gcl, --gcd, --gcx, --gc2, --gc2d) */
internal class GC(val g: String) {
    private val p = PAL.getValue(GCM[g] ?: "sky")
    private val q = PAL.getValue(GC2M[g] ?: "coral")
    val gc = p[1]; val gcl = p[0]; val gcd = p[2]; val gcx = p[3]; val gc2 = q[1]; val gc2d = q[2]
}

internal val LocalGc = compositionLocalOf { GC("g1") }
internal object Tint {
    val c: GC @Composable @ReadOnlyComposable get() = LocalGc.current
}

/* ═══════════ round engine: the prototype's seeded generator ═══════════ */

/** rng(seed): Park–Miller, as the prototype (static renders use seed 7) */
internal class Rng(seed: Long) {
    private var s = seed
    fun next(): Double { s = (s * 16807L) % 2147483647L; return (s - 1).toDouble() / 2147483646.0 }
}
internal fun <T> shuffle(a: List<T>, r: Rng): List<T> = a.map { r.next() to it }.sortedBy { it.first }.map { it.second }
