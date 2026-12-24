package com.ahmadmol.enmath.l3.sec.assess

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ahmadmol.enmath.l3.core.lessonName
import com.ahmadmol.enmath.l3.core.lessonOf
import com.ahmadmol.enmath.l3.ex.Bank
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.ex.Items

/* Fixtures of js/screens/assess.js: skills, question sets, the BAC mock exam (6 questions, 200 marks), its parts,
   the demo attempt behind 141/200 and the self-marking scheme. */

internal typealias AE = Pair<String, String>

/** a bilingual text; § marks inline maths ($…$ for Tx) */
internal fun A(ar: String, en: String): AE = ar.replace('§', '$') to en.replace('§', '$')
internal fun tr(ar: String, en: String) = EM.t(ar, en)
internal fun tr(a: AE?) = EM.T(a)
internal fun aj(a: AE) = mapOf("ar" to a.first, "en" to a.second)

/** EM.n / EM.pct / EM.sgn inside Tx: Inter tabular figures, LTR isolated */
internal fun nT(v: Any) = "`$v`"
internal fun pctT(v: Int) = "`⁦$v%⁩`"
internal fun sgnT(v: Int) = "`⁦${EM.sgn(v)}⁩`"

internal val SKILL: Map<String, Map<String, AE>> = mapOf(
    "g9" to mapOf(
        "choice" to A("اختزال الكسور", "Reducing fractions"), "input" to A("الكسور العشرية", "Decimals as fractions"), "tf" to A("الجذر التربيعي", "Square roots"),
        "blanks" to A("المتطابقات الشهيرة", "Notable identities"), "order" to A("حل المعادلات", "Solving equations"), "match" to A("الكسور المتكافئة", "Equivalent fractions"),
        "finderr" to A("نقل الحدود", "Moving terms"), "strategy" to A("معادلات الدرجة الثانية", "Quadratic equations"), "categorize" to A("الأعداد العادية", "Rational numbers"),
        "numline" to A("الكسور على المستقيم", "Fractions on a line"), "plot" to A("الإحداثيات", "Coordinates"), "graph" to A("معادلة مستقيم", "Equation of a line"),
        "fraction" to A("نموذج الكسر", "Fraction models"), "balance" to A("المعادلات الخطية", "Linear equations"), "steps" to A("خطوات الحل", "Solution steps"),
        "construct" to A("محور قطعة مستقيمة", "Perpendicular bisector"), "table" to A("جدول الإشارات", "Sign tables"), "multi" to A("دراسة تابع", "Function study"),
    ),
    "bac" to mapOf(
        "input" to A("عدم التعيين 0/0", "Indeterminate 0/0"), "choice" to A("تحليل البسط والمقام", "Factoring limits"), "tf" to A("قواعد الاشتقاق", "Derivative rules"),
        "finderr" to A("الاختصار", "Cancelling"), "order" to A("خطوات دراسة التابع", "Function-study steps"), "match" to A("مشتقات التوابع المألوفة", "Standard derivatives"),
        "strategy" to A("الضرب بالمرافق", "Conjugates"), "categorize" to A("حالات عدم التعيين", "Indeterminate forms"), "numline" to A("التابع الأسي", "Exponential function"),
        "plot" to A("القيم الحدية", "Extreme values"), "graph" to A("التوابع التربيعية", "Quadratic functions"), "steps" to A("حساب النهايات", "Computing limits"),
        "table" to A("إشارة المشتق", "Sign of the derivative"), "multi" to A("دراسة تابع", "Function study"),
    ),
)

internal fun skillOf(k: String): AE = Bank.lessonOf(k)?.let { lessonName(EM.st.stage, it) }?.let { it["ar"].str to it["en"].str } ?: SKILL[EM.st.stage]?.get(k) ?: SKILL["g9"]?.get(k) ?: (k to k)

internal val SETS: Map<String, Map<String, List<String>>> = mapOf(
    "quiz" to mapOf(
        "g9" to listOf("choice", "input", "tf", "match", "numline", "categorize", "order", "blanks"),
        "bac" to listOf("input", "choice", "tf", "finderr", "categorize", "strategy", "table"),
    ),
    "unit" to mapOf(
        "g9" to listOf("choice", "input", "tf", "blanks", "order", "match", "finderr", "strategy", "categorize", "numline", "plot", "table"),
        "bac" to listOf("input", "choice", "tf", "finderr", "order", "match", "strategy", "categorize", "numline", "plot", "table", "multi"),
    ),
    "testout" to mapOf(
        "g9" to listOf("input", "finderr", "strategy", "blanks", "table", "plot", "match", "categorize"),
        "bac" to listOf("multi", "table", "finderr", "strategy", "steps", "match", "input", "plot"),
    ),
)

internal fun setFor(kind: String): List<String> = SETS.getValue(kind).getValue(EM.st.stage)

/**
 * The questions of a test of the path (specs/content-bank.md): drawn from the lessons it covers, easy to hard, with new numbers at
 * every attempt. The attempt that was left keeps its own; without questions that may be shown it is the site's set.
 */
internal fun setFor(kind: String, sid: String?): List<String> {
    val key = Open.key(kind, sid)
    if (key == null || sid == null) return setFor(kind)
    Open.keys(key)?.takeIf { l -> l.none { itemOf(it).isNull } }?.let { return it }
    return Open.drawn.getOrPut(key) {
        Bank.test(lessonsOf(kind, sid), if (kind == "unit") com.ahmadmol.enmath.l3.ex.UNIT_QUESTIONS else com.ahmadmol.enmath.l3.ex.QUIZ_QUESTIONS, from = if (kind == "testout") 2 else 1).ifEmpty { setFor(kind) }
    }
}

/** a quiz covers the lessons since the quiz before it; a unit test and a test-out cover the whole unit */
private fun lessonsOf(kind: String, sid: String): List<String> {
    val secs = D["path"][EM.st.stage]["sections"].list
    val all = secs.mapNotNull { s -> lessonOf(D.root, EM.st.stage, s["stations"][0]["id"].str) }
    if (kind != "quiz") return all.distinct()
    val at = secs.indexOfFirst { s -> s["stations"].list.any { it["id"].str == sid } }
    val before = (0 until at).lastOrNull { i -> secs[i]["stations"].list.any { it["kind"].str == "QUIZ" } } ?: -1
    return all.subList(before + 1, at + 1).distinct()
}

/** EM.items[stage][k] || EM.items.g9[k] */
internal fun itemOf(k: String): J = Items.get(EM.st.stage, k).let { if (it.isNull) Items.get("g9", k) else it }

/** EM.findStation (home.js): a station of either stage's path by id */
internal fun findStation(id: String?): J? {
    if (id.isNullOrEmpty()) return null
    for (st in listOf("g9", "bac")) for (sec in D["path"][st]["sections"].list) for (s in sec["stations"].list) if (s["id"].str == id) return s
    return null
}

internal fun titleOf(sid: String?, fb: AE): String = findStation(sid)?.let { EM.T(it) } ?: tr(fb)

/* ═══════════ the runner's question model ═══════════ */

/** one question of a run; [parts] are its answer areas (one for quiz items, 2–5 for exam questions) */
internal class RQ(
    val n: Int, val key: String? = null, val topic: AE? = null, val marks: Int = 0, val text: AE? = null, val math: String? = null,
    val parts: List<RP>,
)

internal class RP(val k: AE? = null, val marks: Int = 0, val prompt: AE? = null, val item: J, val lose: AE? = null)

private val TABS = listOf("123", "fx", "lim")
private fun inp(accept: String, show: String, math: String? = null): J = J.of(
    buildMap { put("type", "input"); if (math != null) put("math", math); put("accept", listOf(accept)); put("show", show); put("tabs", TABS) },
)
private fun choiceM(vararg ms: String, grid: Boolean = false): J = J.of(
    buildMap {
        put("type", "choice"); if (grid) put("grid", true)
        put("opts", ms.mapIndexed { i, m -> if (i == 0) mapOf("m" to m, "ok" to true) else mapOf("m" to m) })
    },
)
private fun choiceT(vararg ts: AE): J = J.of(
    mapOf("type" to "choice", "opts" to ts.mapIndexed { i, a -> if (i == 0) mapOf("t" to aj(a), "ok" to true) else mapOf("t" to aj(a)) }),
)
private val NO = "" to ""

/** BAC mock exam: 6 questions, 200 marks (Syrian scientific-stream shape), DRAFT items */
internal val EXAM: List<RQ> by lazy {
    listOf(
        RQ(
            1, topic = A("النهايات", "Limits"), marks = 30, text = A("احسب النهايتين الآتيتين.", "Compute the two limits."), parts = listOf(
                RP(A("أ", "a"), 15, NO, inp("2", "2", "\\lim_{x\\to+\\infty}\\frac{2x^{2}-3x}{x^{2}+1}"),
                    A("عند اللانهاية نأخذ الحدين الأعلى درجة: §\\frac{2x^{2}}{x^{2}}=2§", "At infinity keep the leading terms: §\\frac{2x^{2}}{x^{2}}=2§")),
                RP(A("ب", "b"), 15, NO, inp("4", "4", "\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}"),
                    A("§\\frac{0}{0}§ حالة عدم تعيين: حلّل البسط ثم اختصر.", "§\\frac{0}{0}§ is indeterminate: factor, then cancel.")),
            ),
        ),
        RQ(
            2, topic = A("المتتاليات", "Sequences"), marks = 30, text = A("لتكن المتتالية المعرفة بـ", "Let the sequence be defined by"),
            math = "u_{0}=2,\\quad u_{n+1}=\\frac{1}{2}u_{n}+3", parts = listOf(
                RP(A("أ", "a"), 10, A("احسب §u_{1}§.", "Compute §u_{1}§."), inp("4", "4"),
                    A("§u_{1}=\\frac{1}{2}\\times 2+3=4§", "§u_{1}=\\frac{1}{2}\\times 2+3=4§")),
                RP(A("ب", "b"), 10, A("إذا كانت متقاربة، فما نهايتها؟", "If it converges, what is its limit?"), inp("6", "6"),
                    A("النهاية تحقق §l=\\frac{1}{2}l+3§، أي §l=6§.", "The limit satisfies §l=\\frac{1}{2}l+3§, so §l=6§.")),
                RP(A("ج", "c"), 10, A("المتتالية §v_{n}=u_{n}-6§:", "The sequence §v_{n}=u_{n}-6§ is:"),
                    choiceT(A("هندسية أساسها ½", "geometric, ratio ½"), A("حسابية أساسها 3", "arithmetic, difference 3"), A("ثابتة", "constant")),
                    A("§v_{n+1}=\\frac{1}{2}v_{n}§، فهي هندسية لا حسابية.", "§v_{n+1}=\\frac{1}{2}v_{n}§: geometric, not arithmetic.")),
            ),
        ),
        RQ(
            3, topic = A("الاشتقاق", "Derivatives"), marks = 30, text = A("ليكن التابع", "Let"), math = "f(x)=x^{3}+2x", parts = listOf(
                RP(A("أ", "a"), 15, A("احسب §f'(2)§.", "Compute §f'(2)§."), inp("14", "14"),
                    A("§f'(x)=3x^{2}+2§، ومنه §f'(2)=14§.", "§f'(x)=3x^{2}+2§, so §f'(2)=14§.")),
                RP(A("ب", "b"), 15, A("معادلة المماس عند §x=0§:", "The tangent at §x=0§:"), choiceM("y=2x", "y=2x+1", "y=x"),
                    A("المماس §y=f'(0)\\,x+f(0)=2x§، لا §y=2x+1§.", "The tangent is §y=f'(0)\\,x+f(0)=2x§, not §y=2x+1§.")),
            ),
        ),
        RQ(
            4, topic = A("الأعداد العقدية", "Complex numbers"), marks = 30, text = A("ليكن العدد العقدي", "Let the complex number be"), math = "z=3+4i", parts = listOf(
                RP(A("أ", "a"), 15, A("احسب §|z|§.", "Compute §|z|§."), inp("5", "5"),
                    A("§|z|=\\sqrt{3^{2}+4^{2}}=5§", "§|z|=\\sqrt{3^{2}+4^{2}}=5§")),
                RP(A("ب", "b"), 15, A("مرافق §z§ هو:", "The conjugate of §z§ is:"), choiceM("3-4i", "-3+4i", "-3-4i", "4+3i", grid = true),
                    A("المرافق يغيّر إشارة الجزء التخيلي فقط.", "The conjugate flips the imaginary part only.")),
            ),
        ),
        RQ(
            5, topic = A("الاحتمالات", "Probability"), marks = 30, text = A("حادثتان A وB حيث", "A and B are events with"),
            math = "P(A)=\\frac{1}{3},\\ P(B)=\\frac{1}{2},\\ P(A\\cap B)=\\frac{1}{4}", parts = listOf(
                RP(A("أ", "a"), 15, A("احسب §P(A|B)§.", "Compute §P(A|B)§."), inp("1/2", "\\frac{1}{2}"),
                    A("§P(A|B)=\\frac{P(A\\cap B)}{P(B)}=\\frac{1}{2}§", "§P(A|B)=\\frac{P(A\\cap B)}{P(B)}=\\frac{1}{2}§")),
                RP(A("ب", "b"), 15, A("احسب §P(A\\cup B)§.", "Compute §P(A\\cup B)§."), inp("7/12", "\\frac{7}{12}"),
                    A("نسيت طرح §P(A\\cap B)§: §\\frac{1}{3}+\\frac{1}{2}-\\frac{1}{4}=\\frac{7}{12}§", "§P(A\\cap B)§ must be subtracted: §\\frac{1}{3}+\\frac{1}{2}-\\frac{1}{4}=\\frac{7}{12}§")),
            ),
        ),
        RQ(
            6, topic = A("مسألة: دراسة تابع", "Problem: function study"), marks = 50, text = A("ليكن التابع f المعرّف بالعلاقة", "Let f be defined by"),
            math = "f(x)=x-1+\\frac{4}{x+1}", parts = listOf(
                RP(A("أ", "a"), 5, A("مجموعة التعريف:", "The domain:"), choiceM("\\mathbb{R}\\setminus\\{-1\\}", "\\mathbb{R}", "]-1,+\\infty["),
                    A("المقام ينعدم عند §x=-1§.", "The denominator vanishes at §x=-1§.")),
                RP(A("ب", "b"), 10, A("المشتق §f'(x)§:", "§f'(x)§ equals:"), choiceM("\\frac{(x-1)(x+3)}{(x+1)^{2}}", "1-\\frac{4}{x+1}", "\\frac{4}{(x+1)^{2}}"),
                    A("§f'(x)=1-\\frac{4}{(x+1)^{2}}=\\frac{(x-1)(x+3)}{(x+1)^{2}}§", "§f'(x)=1-\\frac{4}{(x+1)^{2}}=\\frac{(x-1)(x+3)}{(x+1)^{2}}§")),
                RP(A("ج", "c"), 15, A("أكمل إشارة §f'(x)§:", "Complete the sign of §f'(x)§:"), J.of(
                    mapOf(
                        "type" to "table",
                        "table" to mapOf(
                            "xs" to listOf("-\\infty", "-3", "-1", "1", "+\\infty"),
                            "rows" to listOf(mapOf("label" to "f'(x)", "cells" to listOf("", "?", "0", "?", "||", "?", "0", "?", ""))),
                        ),
                        "answer" to mapOf("0:1" to "+", "0:3" to "-", "0:5" to "-", "0:7" to "+"),
                    ),
                ), A("نسيت القيمة الممنوعة §-1§ في جدول الإشارات.", "The forbidden value §-1§ is missing from the table.")),
                RP(A("د", "d"), 10, A("معادلة المماس عند §x=0§:", "The tangent at §x=0§:"), choiceM("y=-3x+3", "y=3x-3", "y=-3x"),
                    A("§f(0)=3§ و§f'(0)=-3§، فالمماس §y=-3x+3§.", "§f(0)=3§ and §f'(0)=-3§, so §y=-3x+3§.")),
                RP(A("هـ", "e"), 10, A("المقارب المائل للخط البياني:", "The oblique asymptote:"), choiceM("y=x-1", "y=x+1", "x=-1"),
                    A("لم تبرهن أن §f(x)-(x-1)=\\frac{4}{x+1}\\to 0§.", "You did not show §f(x)-(x-1)=\\frac{4}{x+1}\\to 0§.")),
            ),
        ),
    )
}

/** the demo attempt behind "141/200" (Mock exam 2): what was lost, part by part */
internal val DEMO_LOST = mapOf("2:2" to 10, "3:1" to 15, "5:1" to 15, "6:2" to 15, "6:4" to 4)

internal class XPart(val k: Int, val name: AE, val qs: List<Int>, val min: Int)

internal val PARTS = listOf(
    XPart(1, A("التحليل: النهايات والمتتاليات", "Analysis: limits & sequences"), listOf(1, 2), 50),
    XPart(2, A("الاشتقاق والعقديات والاحتمال", "Derivatives, complex numbers, probability"), listOf(3, 4, 5), 70),
    XPart(3, A("المسألة: دراسة تابع", "The problem: function study"), listOf(6), 60),
)

internal fun partOf(k: Int): XPart? = PARTS.firstOrNull { it.k == k }

/** self-marking with an official-style scheme (Q6-c, the variation table) */
internal class Crit(val m: Int, val s: AE, val tex: String? = null)

internal val SCHEME = listOf(
    Crit(2, A("حساب §f'(x)§ وكتابته بالشكل المحلَّل", "Computing §f'(x)§ in factored form"), "f'(x)=\\frac{(x-1)(x+3)}{(x+1)^{2}}"),
    Crit(2, A("دراسة إشارة §f'§ على كل مجال", "Sign of §f'§ on each interval")),
    Crit(1, A("القيمة الممنوعة §-1§ مكتوبة في الجدول", "The forbidden value §-1§ shown in the table")),
    Crit(2, A("النهايات عند الأطراف وعند §-1§ من الجهتين", "Limits at the ends and at §-1§ from each side")),
    Crit(1, A("القيمتان الحديتان", "The two extreme values"), "f(-3)=-6,\\ f(1)=2"),
)

/* ═══════════ results handed from a run to its result screen ═══════════ */

internal class QuizLast(val kind: String, val keys: List<String>, val results: List<String>, val sid: String?)
internal class ExamLast(val qs: List<RQ>, val results: List<List<String>>, val per: List<Int>, val got: Int, val total: Int, val part: Int?)

internal var LAST: QuizLast? = null
internal var LASTEXAM: ExamLast? = null

/** the last exam in the student's log; without a log this session's, null = the demo attempt */
internal fun lastExam(): ExamLast? = if (EM.progress == null) LASTEXAM else EM.progress?.sessions?.lastOrNull { it.kind == "exam" }?.let { s ->
    val part = s.item?.toIntOrNull()
    val qs = partOf(part ?: 0)?.let { x -> EXAM.filter { it.n in x.qs } } ?: EXAM
    val by = s.tries.associate { it.item to it.result }
    val results = qs.map { q -> q.parts.indices.map { by["exam:${q.n}:$it"] ?: "none" } }
    val per = qs.mapIndexed { i, q -> q.parts.indices.sumOf { j -> if (results[i][j] == "ok") q.parts[j].marks else 0 } }
    ExamLast(qs, results, per, per.sum(), qs.sumOf { it.parts.sumOf { p -> p.marks } }, part)
}

/** «Mock exam n»: the one the student takes next */
internal fun nextExam(): String = (EM.progress?.exams?.size?.plus(1) ?: 3).let { tr("امتحان تجريبي $it", "Mock exam $it") }

/** EM.st.asTicks: the self-marking ticks */
internal var asTicks: List<Boolean>
    get() = (EM.st.extra["asTicks"] as? List<*>)?.map { it == true } ?: listOf(true, true, false, true, true)
    set(v) { EM.st.extra["asTicks"] = v }

/** a point of the estimated-mark history */
internal class HPt(val v: Int, val l: String, val name: String)

internal fun history(): List<HPt> {
    EM.progress?.let { pr -> return pr.exams.mapIndexed { i, s -> HPt(s.score ?: 0, com.ahmadmol.enmath.l3.core.dateName(s.day).let { tr(it.first, it.second) }, tr("امتحان تجريبي ${i + 1}", "Mock exam ${i + 1}")) } }
    val h = D["exams"].list.map { HPt(it["score"].int, EM.T(it["date"]), EM.T(it)) }.toMutableList()
    LASTEXAM?.let { h.add(HPt(it.got, tr("اليوم", "Today"), tr("امتحان تجريبي 3", "Mock exam 3"))) }
    return h
}

/** the live runner (quiz-review reads it) */
internal var RUN by mutableStateOf<Run?>(null)
