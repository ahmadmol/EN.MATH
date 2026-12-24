package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.calculus.LimitPoint
import com.ahmadmol.enmath.core.math.calculus.LimitValue
import com.ahmadmol.enmath.core.math.calculus.Side
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.itemBase
import kotlin.math.abs
import kotlin.random.Random

/**
 * Question templates (specs/content-bank.md): each one draws its own numbers from a seed, so a mistake comes back with other numbers.
 * The key of a drawn question is "t:<template>:<seed>": the log, the fix round, the reviews and an open test find the same question again.
 *
 * A template states facts about its numbers ([Draw.same], [Draw.limit]) and the maths engine checks them: a draw it cannot confirm is not used.
 */
class Template internal constructor(
    val id: String,
    /** the curriculum lesson, "alg-1-2" */
    val lesson: String,
    /** 1 easy · 2 medium · 3 hard */
    val level: Int,
    val type: String,
    internal val make: Draw.() -> Map<String, Any?>,
) {
    val stage: String get() = if (lesson.startsWith("p")) "bac" else "g9"
    /** answered by moving something, not by picking an option */
    val handsOn: Boolean get() = type in HANDS_ON

    internal companion object { val HANDS_ON = setOf("numline", "fraction", "balance", "order", "match", "categorize", "graph", "plot", "blanks", "construct") }
}

/** the TeX a question shows, as the engine reads it: \frac{a}{b} → ((a)/(b)), \sqrt{a} → sqrt(a), x^{2} → x^(2) */
internal fun engineText(tex: String): String {
    val sb = StringBuilder(); var i = 0
    fun group(): String {
        var depth = 0; val from = i + 1
        while (true) { when (tex[i]) { '{' -> depth++; '}' -> if (--depth == 0) { i++; return engineText(tex.substring(from, i - 1)) } }; i++ }
    }
    while (i < tex.length) when {
        tex.startsWith("\\frac{", i) -> { i += 5; val a = group(); val b = group(); sb.append("((").append(a).append(")/(").append(b).append("))") }
        tex.startsWith("\\sqrt{", i) -> { i += 5; sb.append("sqrt(").append(group()).append(")") }
        tex.startsWith("\\times", i) -> { i += 6; sb.append("*") }
        tex.startsWith("\\ln x", i) -> { i += 5; sb.append("ln(x)") }
        tex.startsWith("^{", i) -> { i++; sb.append("^(").append(group()).append(")") }
        else -> sb.append(tex[i++])
    }
    return sb.toString()
}

private fun equal(a: String, b: String) = MathEngine.equivalent(engineText(a), engineText(b)).isEquivalent

/** a draw the engine did not confirm */
internal class NotProved(what: String) : RuntimeException(what)

/** one draw of a template: its random numbers and the facts the engine must confirm */
internal class Draw(seed: Int) {
    val r = Random(seed * 7919 + 17)
    fun int(a: Int, b: Int) = r.nextInt(a, b + 1)
    fun <T> pick(vararg xs: T): T = xs[r.nextInt(xs.size)]
    fun <T> pick(xs: List<T>): T = xs[r.nextInt(xs.size)]
    /** a number of a..b, never 0 */
    fun nz(a: Int, b: Int): Int { while (true) { val v = int(a, b); if (v != 0) return v } }

    fun same(a: String, b: String) { if (!equal(a, b)) throw NotProved("$a = $b") }
    fun differ(a: String, b: String) { if (equal(a, b)) throw NotProved("$a ≠ $b") }
    fun check(ok: Boolean, what: String) { if (!ok) throw NotProved(what) }

    /** lim of [f] at [at] ("+inf", "-inf" or a number) is [value] (the same names, or an expression) */
    fun limit(f: String, at: String, value: String, side: Side = Side.BOTH) {
        val p = when (at) { "+inf" -> LimitPoint.PlusInfinity; "-inf" -> LimitPoint.MinusInfinity; else -> LimitPoint.At(MathEngine.expression(engineText(at))) }
        val out = MathEngine.limit(engineText(f), "x", p, side) as? Outcome.Solved ?: throw NotProved("lim $f at $at: no answer")
        val ok = when (val v = out.value) {
            LimitValue.PlusInfinity -> value == "+inf"
            LimitValue.MinusInfinity -> value == "-inf"
            LimitValue.DoesNotExist -> value == "none"
            is LimitValue.Finite -> !value.endsWith("inf") && value != "none" && Equivalence.check(MathEngine.expression(engineText(value)), v.value).isEquivalent
        }
        if (!ok) throw NotProved("lim $f at $at = $value, engine: ${out.value}")
    }
}

object Bank {
    const val KEY = "t:"

    val all: List<Template> by lazy { g9Templates() + bacTemplates() }
    private val byId by lazy { all.associateBy { it.id } }

    private val approved: Set<String> by lazy {
        CONTENT_REVIEW.lines().map { it.trim().split('|') }.filter { it.size >= 2 && it[1] == "approved" }.mapTo(HashSet()) { it[0] }
    }
    /** what may be shown now: everything in a test build, approved questions only otherwise */
    fun open(t: Template) = EM.drafts || t.id in approved

    fun of(key: String): Template? = if (key.startsWith(KEY)) byId[itemBase(key).removePrefix(KEY)] else null
    fun lessonOf(key: String): String? = of(key)?.lesson

    /** the questions of a lesson that may be shown; fewer than three types or an empty level is no lesson yet */
    fun lesson(id: String?): List<Template> = listed(id).takeIf { l -> l.map { it.type }.distinct().size >= 3 && (1..3).all { n -> l.any { it.level == n } } }.orEmpty()

    /** the content database lists a lesson's questions; until it is filled the list is the bundled one */
    private fun listed(id: String?): List<Template> =
        EM.content?.let { c -> id?.let { l -> c.items(l).filter { it.key.startsWith(KEY) && (EM.drafts || it.status == "approved") }.mapNotNull { of(it.key + ":1") } } }
            ?: all.filter { it.lesson == id && open(it) }

    fun statusOf(t: Template) = if (t.id in approved) "approved" else "draft"

    private val drawn = LinkedHashMap<String, J>()

    /** the question of [key]; null when its template is gone or closed */
    fun item(key: String): J = synchronized(drawn) {
        drawn.getOrPut(key) {
            val t = of(key)
            val seed = key.substringAfterLast(':').toIntOrNull()
            if (t == null || seed == null || !open(t)) return J.NULL
            if (drawn.size > 200) drawn.keys.first().let { drawn.remove(it) }
            J.of(draw(t, seed))
        }
    }

    /** the first draw from [seed] on that the engine confirms: always the same one for a seed */
    internal fun draw(t: Template, seed: Int): Map<String, Any?> {
        var last: Throwable? = null
        for (k in 0 until TRIES) try { return t.make(Draw(seed + k * 100_003)) } catch (e: RuntimeException) { last = e }
        throw IllegalStateException("${t.id}:$seed", last)
    }
    private const val TRIES = 60
    private const val SEEDS = 9999

    fun key(t: Template, r: Random = Random.Default) = "$KEY${t.id}:${r.nextInt(1, SEEDS + 1)}"

    /** the same question with other numbers; a question without a template is its own twin */
    fun twin(key: String, r: Random = Random.Default): String {
        val t = of(key) ?: return key
        val was = item(key)
        repeat(20) { val k = key(t, r); if (k != key && !same(was, item(k))) return k }
        return key(t, r)
    }
    private fun same(a: J, b: J) = a["text"].raw == b["text"].raw && a["math"].raw == b["math"].raw && a["left"].raw == b["left"].raw && a["parts"].raw == b["parts"].raw && a["lines"].raw == b["lines"].raw && a["items"].raw == b["items"].raw

    /* ── the ladder (PATH-4, PATH-5) ── */

    /**
     * The level of the next question after the answers [past] (level, right on the first attempt; null = right later or with help):
     * a station starts at 1, three right in a row raise the level by one, two wrong in a row lower it by one.
     */
    fun nextLevel(past: List<Pair<Int, Boolean?>>): Int {
        var level = 1; var good = 0; var bad = 0
        past.forEach { (_, ok) ->
            when (ok) { true -> { good++; bad = 0 }; false -> { bad++; good = 0 }; null -> { good = 0; bad = 0 } }
            if (good == 3) { level = minOf(3, level + 1); good = 0 }
            if (bad == 2) { level = maxOf(1, level - 1); bad = 0 }
        }
        return level
    }

    /** a question of [lessons] at [level]: the type and the template used least so far ([used] keys), then by chance */
    fun next(lessons: List<String>, level: Int, used: List<String>, r: Random = Random.Default, only: (Template) -> Boolean = { true }): String? {
        val pool = lessons.flatMap { lesson(it) }.filter(only)
        val at = pool.filter { it.level == level }.ifEmpty { pool.minByOrNull { abs(it.level - level) }?.let { b -> pool.filter { it.level == b.level } }.orEmpty() }
        val seen = used.mapNotNull { of(it) }
        // a lesson has at least one hands-on question: when none came yet, half-way through is the time
        val hand = if (seen.size >= 2 && seen.none { it.handsOn }) at.filter { it.handsOn } else emptyList()
        val t = hand.ifEmpty { at }.shuffled(r).minWithOrNull(compareBy({ t -> seen.count { it.id == t.id } }, { t -> seen.count { it.lesson == t.lesson } }, { t -> seen.count { it.type == t.type } })) ?: return null
        return key(t, r)
    }

    /** a test of [n] questions over [lessons], easy to hard, in types whose answer can be kept when the test is left */
    fun test(lessons: List<String>, n: Int, from: Int = 1, r: Random = Random.Default): List<String> {
        val open = lessons.filter { lesson(it).isNotEmpty() }
        if (open.isEmpty()) return emptyList()
        val out = ArrayList<String>()
        for (i in 0 until n) out += next(open, from + i * (4 - from) / n, out, r) { it.type in Keep.TYPES } ?: return emptyList()
        return out
    }
}

/* ═══════════ how a template writes its question ═══════════ */

internal typealias W = Pair<String, String>
internal fun w(ar: String, en: String): W = ar to en
private fun W.j() = mapOf("ar" to first, "en" to second)
private fun List<W>.j() = map { it.j() }

/** the four hints every question has: a nudge, the method, a worked step, the full solution */
internal fun h(a: W, b: W, c: W, d: W) = listOf(a, b, c, d)

/** an option: maths [m] or words [t]; wrong ones say why */
internal class O(val m: String? = null, val t: W? = null, val ok: Boolean = false, val why: W? = null, val form: Boolean = false) {
    fun j() = buildMap<String, Any?> { m?.let { put("m", it) }; t?.let { put("t", it.j()) }; if (ok) put("ok", true); if (form) put("form", true); why?.let { put("why", it.j()) } }
}
internal fun right(m: String) = O(m = m, ok = true)
internal fun right(t: W) = O(t = t, ok = true)
internal fun wrong(m: String, ar: String, en: String) = O(m = m, why = ar to en)
internal fun wrong(t: W, ar: String, en: String) = O(t = t, why = ar to en)

private fun q(type: String, kind: W, text: W, math: String?, hints: List<W>, ok: W, bad: W? = null, more: Map<String, Any?> = emptyMap()) = buildMap<String, Any?> {
    put("type", type); put("kind", kind.j()); put("text", text.j()); if (math != null) put("math", math)
    putAll(more)
    if (bad != null) put("whyBad", bad.j())
    put("okWhy", ok.j()); put("hints", hints.j())
}

internal fun Draw.choice(text: W, math: String?, opts: List<O>, ok: W, hints: List<W>, grid: Boolean = opts.all { it.m != null && it.m.length < 18 }): Map<String, Any?> {
    check(opts.count { it.ok } == 1, "one right option")
    check(opts.map { it.m ?: it.t }.distinct().size == opts.size, "options differ")
    return q("choice", w("اختيار من متعدد", "Multiple choice"), text, math, hints, ok, more = mapOf("grid" to grid, "opts" to opts.shuffled(r).map { it.j() }))
}

internal fun Draw.tf(text: W, math: String?, answer: Boolean, reasons: List<O>, whyTf: W, ok: W, hints: List<W>): Map<String, Any?> {
    check(reasons.count { it.ok } == 1, "one right reason")
    return q("tf", w("صح أم خطأ مع السبب", "True / false with reason"), text, math, hints, ok, more = mapOf("answer" to answer, "reasons" to reasons.shuffled(r).map { it.j() }, "whyTf" to whyTf.j()))
}

/** [show] = the answer as it is written; [mis] = a wrong value and what it means */
internal fun Draw.input(text: W, math: String?, accept: String, show: String, bad: W, ok: W, hints: List<W>, mis: List<Pair<String, W>> = emptyList(), reduced: W? = null, tabs: List<String>? = null): Map<String, Any?> {
    val far = mis.filter { !equal(it.first, accept) }.distinctBy { it.first }
    return q("input", w("إدخال رياضي", "Math input"), text, math, hints, ok, bad, buildMap {
        put("accept", listOf(accept)); put("show", show)
        if (reduced != null) { put("form", "reduced"); put("whyForm", reduced.j()) }
        if (tabs != null) put("tabs", tabs)
        put("mis", far.map { mapOf("v" to it.first, "why" to it.second.j()) })
    })
}

/** [parts] with "_" for each gap; [right] fills them in order; [extra] = the wrong tokens */
internal fun Draw.blanks(text: W, parts: List<String>, right: List<String>, extra: List<String>, bad: W, ok: W, hints: List<W>): Map<String, Any?> {
    check(parts.count { it == "_" } == right.size, "gaps")
    // a token is used once: two gaps with the same answer have two tokens, and either would be right
    check(right.distinct().size == right.size && extra.none { it in right } && extra.distinct().size == extra.size, "tokens differ")
    val tokens = (right + extra).shuffled(r)
    return q("blanks", w("أكمل الفراغ", "Fill the blanks"), text, null, hints, ok, bad, mapOf("parts" to parts, "tokens" to tokens, "answer" to right.map { tokens.indexOf(it) }))
}

/** a permutation that is not the solved order */
private fun Draw.mixed(n: Int): List<Int> { while (true) { val l = (0 until n).shuffled(r); if (l != (0 until n).toList()) return l } }

internal fun Draw.order(text: W, math: String?, lines: List<String>, bad: W, ok: W, hints: List<W>, kind: W = w("رتّب الخطوات", "Order the steps")): Map<String, Any?> {
    check(lines.distinct().size == lines.size, "lines differ")
    return q("order", kind, text, math, hints, ok, bad, mapOf("items" to lines.map { mapOf("m" to it) }, "shuffle" to mixed(lines.size)))
}

internal fun Draw.match(text: W, pairs: List<Pair<String, String>>, bad: W, ok: W, hints: List<W>): Map<String, Any?> {
    check(pairs.map { it.second }.distinct().size == pairs.size && pairs.map { it.first }.distinct().size == pairs.size, "pairs differ")
    return q("match", w("طابق الأزواج", "Match pairs"), text, null, hints, ok, bad, mapOf("left" to pairs.map { mapOf("m" to it.first) }, "right" to pairs.map { mapOf("m" to it.second) }, "rightOrder" to mixed(pairs.size)))
}

internal fun Draw.sort(text: W, buckets: List<W>, items: List<Pair<String, Int>>, bad: W, ok: W, hints: List<W>, math: String? = null): Map<String, Any?> {
    check(items.map { it.first }.distinct().size == items.size && buckets.indices.all { b -> items.any { it.second == b } }, "items")
    return q("categorize", w("صنّف", "Categorize"), text, math, hints, ok, bad, mapOf("buckets" to buckets.j(), "items" to items.shuffled(r).map { mapOf("m" to it.first, "b" to it.second) }))
}

internal fun Draw.line(text: W, math: String, min: Int, max: Int, parts: Int, answer: Double, bad: W, ok: W, hints: List<W>): Map<String, Any?> {
    check(answer >= min && answer <= max && answer != 0.0, "on the line")
    return q("numline", w("مستقيم الأعداد", "Number line"), text, math, hints, ok, bad, mapOf("min" to min, "max" to max, "step" to 1.0 / parts, "start" to 0, "tick" to 1, "answer" to answer))
}

/** [wrong] = the index of the wrong line */
internal fun Draw.findErr(lines: List<String>, wrong: Int, fixes: List<O>, whyLine: W, whyFix: W, ok: W, hints: List<W>): Map<String, Any?> {
    check(fixes.count { it.ok } == 1 && fixes.map { it.m }.distinct().size == fixes.size && lines.distinct().size == lines.size, "fixes")
    return q("finderr", w("اكتشف الخطأ", "Find the error"), w("في هذا الحل سطر خاطئ. اضغطه ثم اختر تصحيحه.", "One line is wrong. Tap it, then pick its fix."), null, hints, ok,
        more = mapOf("lines" to lines, "wrong" to wrong, "fixes" to fixes.shuffled(r).map { it.j() }, "whyLine" to whyLine.j(), "whyFix" to whyFix.j()))
}

internal fun shade(text: W, n0: Int, need: Int, a: Int, b: Int, form: W, bad: W, ok: W, hints: List<W>): Map<String, Any?> =
    q("fraction", w("نموذج الكسر", "Fraction model"), text, null, hints, ok, bad, mapOf("n0" to n0, "need" to need, "answer" to listOf(a, b), "whyForm" to form.j()))

/* ── numbers as TeX ── */

internal fun gcdOf(a: Int, b: Int): Int = if (b == 0) abs(a) else gcdOf(b, a % b)
internal fun fr(a: Int, b: Int) = "${if (a < 0) "-" else ""}\\frac{${abs(a)}}{$b}"
/** a/b reduced, an integer without its denominator */
internal fun red(a: Int, b: Int): String { val g = gcdOf(a, b); val s = if (b < 0) -1 else 1; val n = s * a / g; val d = s * b / g; return if (d == 1) "$n" else fr(n, d) }
/** +3, −3 after a term; nothing for 0 */
internal fun sg(n: Int) = if (n == 0) "" else if (n > 0) "+$n" else "$n"
/** a polynomial in x, highest power first */
internal fun poly(vararg cs: Int): String {
    val sb = StringBuilder()
    cs.forEachIndexed { i, c ->
        if (c == 0) return@forEachIndexed
        val p = cs.size - 1 - i
        val x = when (p) { 0 -> ""; 1 -> "x"; else -> "x^{$p}" }
        val k = if (p > 0 && abs(c) == 1) "" else "${abs(c)}"
        sb.append(if (c < 0) "-" else if (sb.isEmpty()) "" else "+").append(k).append(x)
    }
    return if (sb.isEmpty()) "0" else sb.toString()
}
/** inline maths in a sentence */
internal fun m(tex: String) = "$" + tex + "$"
