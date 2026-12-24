package com.ahmadmol.enmath.l3.sec.games

import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.count
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sqrt
import kotlin.random.Random

/*
 * The rounds of the hands-on games (specs/games.md): new numbers in every game, easier rounds first. Plain data, so the tests
 * can check every answer.
 */

private fun t(ar: String, en: String) = EM.t(ar, en)
private fun gcd(a: Int, b: Int): Int = if (b == 0) abs(a) else gcd(b, a % b)
private fun Random.of(a: Int, b: Int) = nextInt(a, b + 1)
private fun Random.nz(a: Int, b: Int): Int { while (true) { val v = of(a, b); if (v != 0) return v } }
private fun <T> Random.one(vararg xs: T): T = xs[nextInt(xs.size)]
private fun mn(v: Int) = m("$v")
private fun fr(a: Int, b: Int) = (if (a < 0) "-" else "") + "\\frac{${abs(a)}}{$b}"

/** a round of a hands-on game: what to do, and what it teaches when it is over */
internal sealed class Hand(val prompt: String, val why: String)

/* ── G1 · the car goes where the number is ── */

internal class RaceR(val tex: String, val v: Double, val lo: Int, val hi: Int, why: String) : Hand(t("اسحب السيارة إلى موضع العدد", "Drag the car to the number"), why) {
    /** the points of parking at [x]: the closer, the faster; 0 = not there yet */
    fun points(x: Double): Int { val d = abs(x - v) / (hi - lo); return if (d <= .02) 10 else if (d <= .045) 7 else if (d <= .08) 4 else 0 }
}

internal fun raceRounds(r: Random): List<RaceR> {
    fun frac(a: Int, b: Int, lo: Int, hi: Int): RaceR {
        val w = abs(a) / b; val left = if (a < 0) -w - 1 else w
        val where = if (abs(a) % b == 0) t("الكسر يساوي العدد ${mn(a / b)}.", "The fraction equals ${mn(a / b)}.")
        else t("العدد ${m(fr(a, b))} بين ${mn(left)} و${mn(left + 1)}: نقسم الوحدة إلى ${count(b, "جزء واحد", "جزأين", "أجزاء", "جزءًا")} ونعد ${abs(a) % b} بدءًا من ${mn(if (a < 0) -w else w)}.", "${m(fr(a, b))} is between ${mn(left)} and ${mn(left + 1)}: split the unit into $b and count ${abs(a) % b} from ${mn(if (a < 0) -w else w)}.")
        return RaceR(fr(a, b), a.toDouble() / b, lo, hi, where)
    }
    fun frac1(b: Int, from: Int, to: Int): Int { while (true) { val a = r.of(from, to); if (a % b != 0 && gcd(a, b) == 1) return a } }
    val b1 = r.one(2, 4, 5); val b2 = r.one(3, 4, 5); val b3 = r.one(2, 3, 4)
    val dec = r.nz(-19, 19).let { if (it % 10 == 0) it + 5 else it }
    val sq = r.one(2, 3, 5, 6, 7, 8); val fl = sqrt(sq.toDouble()).toInt()
    val add = r.one(-3, -2, -4)
    return listOf(
        frac(frac1(b1, 1, b1 - 1), b1, 0, 1),
        frac(frac1(b2, b2 + 1, 3 * b2 - 1), b2, 0, 3),
        frac(-frac1(b3, 1, 2 * b3 - 1), b3, -2, 2),
        RaceR(jn(dec / 10.0), dec / 10.0, -2, 2, t("العدد العشري ${m(jn(dec / 10.0))} يبعد ${count(abs(dec), "عُشرًا واحدًا", "عُشرين", "أعشار", "عُشرًا")} عن الصفر، ${if (dec < 0) "إلى اليسار" else "إلى اليمين"}.", "${m(jn(dec / 10.0))} is ${abs(dec)} ${if (abs(dec) == 1) "tenth" else "tenths"} ${if (dec < 0) "left" else "right"} of zero.")),
        RaceR("\\sqrt{$sq}", sqrt(sq.toDouble()), 0, 4, t("الجذر بين $fl و${fl + 1}، لأن $sq بين ${fl * fl} و${(fl + 1) * (fl + 1)}.", "The root is between $fl and ${fl + 1}, because $sq is between ${fl * fl} and ${(fl + 1) * (fl + 1)}.")),
        RaceR("\\pi-${-add}", PI + add, -2, 2, t("العدد π يساوي 3.14 تقريبًا، فنطرح منه ${-add}.", "π is about 3.14, so subtract ${-add} from it.")),
    )
}

/* ── G2 · the same operation on both pans ── */

/** a fraction in lowest terms */
internal class Rat(a: Long, b: Long = 1) {
    val n: Long; val d: Long
    init { var x = abs(a); var y = abs(b); while (y != 0L) { val z = x % y; x = y; y = z }; val s = if (b < 0) -1 else 1; n = s * a / maxOf(x, 1); d = s * b / maxOf(x, 1) }
    operator fun plus(o: Rat) = Rat(n * o.d + o.n * d, d * o.d)
    operator fun times(o: Rat) = Rat(n * o.n, d * o.d)
    override fun equals(other: Any?) = other is Rat && other.n == n && other.d == d
    override fun hashCode() = (31 * n + d).toInt()
    override fun toString() = (if (n < 0) "−" else "") + abs(n) + if (d == 1L) "" else "/$d"
    val v get() = n.toDouble() / d
}
private val Int.q get() = Rat(toLong())
private val ZERO = Rat(0); private val ONE = Rat(1)

/** p·x + q, what lies on a pan */
internal data class Pan(val p: Rat, val q: Rat) {
    fun at(x: Double) = p.v * x + q.v
    override fun toString(): String {
        if (p == ZERO) return "$q"
        val a = when { p == ONE -> "x"; p == Rat(-1) -> "−x"; p.n == 1L -> "x ÷ ${p.d}"; p.d != 1L -> "(${p})x"; else -> "${p}x" }
        return if (q == ZERO) a else if (q.n < 0) "$a − ${Rat(-q.n, q.d)}" else "$a + $q"
    }
}

/** an operation on a whole pan: add [n], add [n]·x, multiply or divide by [n] */
internal data class Op(val kind: Char, val n: Int) {
    fun on(s: Pan): Pan = when (kind) { '+' -> Pan(s.p, s.q + n.q); 'x' -> Pan(s.p + n.q, s.q); '*' -> Pan(s.p * n.q, s.q * n.q); else -> Pan(s.p * Rat(1, n.toLong()), s.q * Rat(1, n.toLong())) }
    val tex get() = when (kind) { '+' -> if (n < 0) "$n" else "+$n"; 'x' -> (if (n < 0) "-" else "+") + (if (abs(n) == 1) "" else "${abs(n)}") + "x"; '*' -> "\\times $n"; else -> if (n < 0) "\\div ($n)" else "\\div $n" }
}

/** [par] = the fewest operations */
internal class BalanceR(val l: Pan, val r: Pan, val x: Int, val par: Int, why: String) : Hand(t("اعزل ${m("x")}: ضع العملية نفسها على الكفتين", "Isolate ${m("x")}: put the same operation on both pans"), why)

internal fun solved(l: Pan, r: Pan) = (l.p == ONE && l.q == ZERO && r.p == ZERO) || (r.p == ONE && r.q == ZERO && l.p == ZERO)

/** the operations offered for the equation as it stands: the useful ones and two tempting ones */
internal fun opsFor(l: Pan, r: Pan): List<Op> {
    val out = LinkedHashSet<Op>()
    fun num(v: Rat) = if (v.d == 1L && v.n != 0L && abs(v.n) <= 99) v.n.toInt() else null
    // the pan that keeps x: the one with more of it
    val (a, b) = if (l.p.v >= r.p.v) l to r else r to l
    if (b.p != ZERO) num(b.p)?.let { out += Op('x', -it) }
    num(a.q)?.let { out += Op('+', -it); out += Op('+', it) }
    if (b.p != ZERO) num(b.q)?.let { out += Op('+', -it) }
    if (a.p.d != 1L) out += Op('*', a.p.d.toInt()) else num(a.p)?.takeIf { it != 1 }?.let { out += Op('/', it) }
    maxOf(a.q.d, b.q.d).takeIf { it in 2..99 }?.let { out += Op('*', it.toInt()) }
    if (a.p == ZERO || a.p == ONE) out += Op('/', 2)
    num(a.p)?.takeIf { it > 1 }?.let { out += Op('+', -it) }
    if (out.size < 4) out += Op('+', 1)
    return out.take(5)
}

internal fun balanceRounds(r: Random): List<BalanceR> {
    fun one(a: Int, b: Int, x: Int): BalanceR {
        val c = a * x + b
        return BalanceR(Pan(a.q, b.q), Pan(ZERO, c.q), x, 2, t("نضيف ${mn(-b)} إلى الطرفين فنجد ${m("${a}x=${c - b}")}، ثم نقسم على $a: ${m("x=$x")}.", "Add ${mn(-b)} to both sides: ${m("${a}x=${c - b}")}, then divide by $a: ${m("x=$x")}."))
    }
    val d = r.of(2, 5); val k = r.of(2, 5); val b = r.of(1, 9)
    val a = r.of(3, 6); val c = r.of(1, a - 2); val x = r.of(2, 6); val q = r.nz(-9, 9); val e = (a - c) * x + q
    val a2 = r.of(2, 4); val x2 = r.of(-6, -2); val b2 = r.of(1, 9)
    val a3 = r.of(4, 6); val x3 = r.of(2, 5); val c3 = 2; val q3 = r.of(-9, -1); val e3 = (a3 - c3) * x3 + q3
    fun both(a: Int, c: Int, q: Int, e: Int, x: Int): BalanceR {
        val par = 1 + (if (q != 0) 1 else 0) + (if (a - c != 1) 1 else 0)
        return BalanceR(Pan(a.q, q.q), Pan(c.q, e.q), x, par, t("نجمع حدود x في طرف واحد: ${m("${a - c}x=${e - q}")}، ومنه ${m("x=$x")}.", "Gather the x terms on one side: ${m("${a - c}x=${e - q}")}, so ${m("x=$x")}."))
    }
    return listOf(
        one(r.of(2, 4), r.of(1, 9), r.of(2, 6)),
        one(r.of(2, 5), -r.of(1, 9), r.of(3, 8)),
        BalanceR(Pan(Rat(1, d.toLong()), b.q), Pan(ZERO, (k + b).q), d * k, 2, t("نطرح $b من الطرفين، ثم نضرب في $d: ${m("x=${d * k}")}.", "Subtract $b from both sides, then multiply by $d: ${m("x=${d * k}")}.")),
        one(a2, b2, x2),
        both(a, c, q, e, x),
        both(a3, c3, q3, e3, x3),
    )
}

/* ── G3 · planks of one value ── */

internal class BridgeR(val a: Int, val b: Int, val planks: List<Pair<Int, Int>>) : Hand(
    t("ابنِ الجسر بثلاثة ألواح تساوي الكسر", "Build the bridge with three planks equal to"),
    t("الألواح الثلاثة هي ${m(fr(a, b))} مضروب بسطه ومقامه في العدد نفسه.", "The three planks are ${m(fr(a, b))} with top and bottom multiplied by the same number."),
) {
    fun fits(p: Pair<Int, Int>) = p.first * b == p.second * a
}

internal fun bridgeRounds(r: Random): List<BridgeR> {
    val seen = HashSet<Pair<Int, Int>>()
    return List(6) { i ->
        var a: Int; var b: Int
        do { b = r.of(2, if (i < 2) 4 else if (i < 4) 6 else 9); a = r.of(1, b - 1) } while (gcd(a, b) != 1 || !seen.add(a to b))
        val ks = (2..if (i < 2) 6 else 9).shuffled(r).take(3)
        val good = ks.map { a * it to b * it }
        val bad = LinkedHashSet<Pair<Int, Int>>()
        // added instead of multiplied, one part multiplied, off by one: the usual wrong planks
        while (bad.size < 3) {
            val k = r.of(2, 7)
            val p = when (r.nextInt(3)) { 0 -> a + k to b + k; 1 -> a * k + r.one(-1, 1) to b * k; else -> a * k to b * (k + 1) }
            if (p.first in 1 until p.second && p.first * b != p.second * a) bad += p
        }
        BridgeR(a, b, (good + bad).shuffled(r))
    }
}

/* ── G5 · turn the arm to the angle ── */

internal class AngleR(val k: Int, val ans: Int, val labels: List<String>, prompt: String, why: String, val hint: String) : Hand(prompt, why)

internal fun angleRounds(r: Random): List<AngleR> {
    var a: Int; var b: Int
    do { a = r.of(6, 16) * 5; b = r.of(6, 16) * 5 } while (a == b || 180 - a - b !in 30..110)
    val s = r.of(21, 30) * 5; val top = r.of(2, 10) * 10; val o = r.of(6, 16) * 10
    val sum = t("مجموع زوايا المثلث 180°.", "The angles of a triangle add up to 180°.")
    return listOf(
        AngleR(0, 180 - a - b, listOf("$a°", "$b°"), t("استنتج الزاوية المجهولة، ثم أدر الضلع إليها", "Deduce the missing angle, then turn the arm to it"), t("مجموع زوايا المثلث 180°: ⁦180 − $a − $b = ${180 - a - b}°⁩.", "Angles in a triangle sum to 180°: ⁦180 − $a − $b = ${180 - a - b}°⁩."), sum),
        AngleR(1, 180 - s, listOf("$s°"), t("استنتج الزاوية المجاورة، ثم أدر الضلع إليها", "Deduce the adjacent angle, then turn the arm to it"), t("زاويتان على مستقيم واحد مجموعهما 180°: ⁦180 − $s = ${180 - s}°⁩.", "Angles on a straight line sum to 180°: ⁦180 − $s = ${180 - s}°⁩."), t("الزاويتان على مستقيم واحد.", "The two angles are on one straight line.")),
        AngleR(2, (180 - top) / 2, listOf("$top°"), t("المثلث متساوي الساقين. أدر الضلع إلى زاوية القاعدة", "The triangle is isosceles. Turn the arm to a base angle"), t("زاويتا القاعدة متساويتان: ⁦(180 − $top) ÷ 2 = ${(180 - top) / 2}°⁩.", "Base angles are equal: ⁦(180 − $top) ÷ 2 = ${(180 - top) / 2}°⁩."), t("زاويتا القاعدة متساويتان، فاقسم ما يبقى على 2.", "The base angles are equal: halve what is left.")),
        AngleR(3, o / 2, listOf("$o°"), t("أدر الضلع إلى قياس الزاوية المحيطية", "Turn the arm to the inscribed angle"), t("المحيطية نصف المركزية التي تحصر القوس نفسه: ⁦$o ÷ 2 = ${o / 2}°⁩.", "An inscribed angle is half the central angle on the same arc: ⁦$o ÷ 2 = ${o / 2}°⁩."), t("قارن المحيطية بالمركزية على القوس نفسه.", "Compare it with the central angle on the same arc.")),
        AngleR(4, 120, emptyList(), t("أدر الضلع إلى زاوية السداسي المنتظم", "Turn the arm to the angle of a regular hexagon"), t("مجموع زوايا السداسي ⁦(6 − 2) × 180 = 720°⁩، وكل زاوية ⁦720 ÷ 6 = 120°⁩.", "A hexagon's angles sum to (6 − 2) × 180 = 720°; each is 720 ÷ 6 = 120°."), t("مجموع زوايا السداسي 720°.", "The angles of a hexagon add up to 720°.")),
    )
}

/* ── G6 · build the result from its digits ── */

internal class SprintR(val tex: String, val value: Double, val answer: String, val tiles: List<String>, why: String) : Hand(t("احسب ذهنيًا، وركّب الناتج", "Work it out in your head and build the result"), why)

internal fun sprintRounds(r: Random): List<SprintR> {
    fun q(tex: String, v: Double, ar: String, en: String): SprintR {
        val s = jn(v).replace("-", "−"); val own = s.map { "$it" }
        val more = (0..9).map { "$it" }.filter { it !in own }.shuffled(r).take(3) + if ("−" in own) emptyList() else listOf("−")
        return SprintR(tex, v, s, (own + more).shuffled(r), t(ar, en))
    }
    val b = r.of(3, 9); val a = r.of(1, b - 1); val k = r.of(1, 3)
    val h = r.of(2, 9) * 2; val s = r.of(6, 15); val p = r.of(3, 5); val pc = r.one(5, 15, 20, 25, 30); val of = r.of(2, 6) * 20
    val n = r.of(3, 9); val d = r.of(3, 6); val e = r.of(2, 5); val u = r.of(3, 9); val w = r.of(u + 2, 15)
    return listOf(
        q("${fr(a, b)}+${fr(k * b - a, b)}", k.toDouble(), "المقام واحد: نجمع البسطين فنجد ${k * b}، ثم نقسم على $b.", "Same bottom: the tops add to ${k * b}, then divide by $b."),
        q("\\sqrt{${s * s}}", s.toDouble(), "لأن ⁦$s × $s = ${s * s}⁩.", "Because $s × $s = ${s * s}."),
        q("0.5\\times ${jn(h / 10.0)}", h / 20.0, "نصف ${jn(h / 10.0)} هو ${jn(h / 20.0)}.", "Half of ${jn(h / 10.0)} is ${jn(h / 20.0)}."),
        q("$u-$w", (u - w).toDouble(), "العدد $w أكبر من $u بمقدار ${w - u}، فالناتج سالب.", "$w is ${w - u} more than $u, so the result is negative."),
        q("2^{$p}", (1 shl p).toDouble(), "نضرب 2 في نفسه $p مرات.", "Multiply 2 by itself $p times."),
        q("$pc\\%\\times $of", pc * of / 100.0, "نحسب ${m("\\frac{$pc}{100}\\times $of")}.", "Work out ${m("\\frac{$pc}{100}\\times $of")}."),
        q("(-$n)^{2}", (n * n).toDouble(), "سالب × سالب = موجب.", "Negative × negative is positive."),
        q("$e\\div\\frac{1}{$d}", (e * d).toDouble(), "القسمة على ${m("\\frac{1}{$d}")} ضرب في $d.", "Dividing by ${m("\\frac{1}{$d}")} is multiplying by $d."),
    )
}

/* ── G10 · hang the two missing links ── */

internal class ChainR(val seq: List<String>, val hidden: List<Int>, val tray: List<String>, why: String) : Hand(t("اكتشف القاعدة، وعلّق الحلقتين الناقصتين", "Find the rule and hang the two missing links"), why)

internal fun chainRounds(r: Random): List<ChainR> {
    fun c(v: List<Int>, near: List<Int>, hidden: List<Int>, ar: String, en: String): ChainR {
        val miss = hidden.map { v[it] }
        val more = (near + listOf(miss[0] + 1, miss[1] - 1, miss[1] + 2)).filter { it !in v }.distinct().take(3)
        return ChainR(v.map { "$it" }, hidden, (miss + more).map { "$it" }.shuffled(r), t(ar, en))
    }
    val s = r.of(2, 9); val d = r.of(3, 7); val a = List(6) { s + d * it }
    val q = r.of(2, 3); val g0 = r.of(1, 4); val g = generateSequence(g0) { it * q }.take(6).toList()
    val k = r.of(0, 3); val sq = List(6) { (it + 1 + k) * (it + 1 + k) }
    val f1 = r.of(1, 3); val f2 = r.of(f1, 4); val fib = arrayListOf(f1, f2).also { while (it.size < 7) it += it[it.size - 1] + it[it.size - 2] }
    val m0 = r.of(1, 3); val alt = generateSequence(m0) { it * -2 }.take(6).toList()
    val c0 = r.of(2, 3)
    return listOf(
        c(a, listOf(a[4] + d + 1, a[5] + d), listOf(4, 5), "نضيف $d كل مرة.", "Add $d each time."),
        c(g, listOf(g[4] + g[3], g[5] + g[4]), listOf(4, 5), "نضرب في $q كل مرة.", "Multiply by $q each time."),
        c(sq, listOf(sq[4] + 2, sq[5] - 2), listOf(3, 5), "مربعات أعداد متتالية تبدأ من ${k + 1}.", "Squares of consecutive numbers from ${k + 1}."),
        c(fib, listOf(fib[5] + 3, fib[6] + 2), listOf(4, 6), "كل حلقة مجموع الحلقتين قبلها.", "Each link is the sum of the two before it."),
        c(alt, listOf(-alt[4], -alt[5]), listOf(4, 5), "نضرب في ⁦−2⁩ كل مرة، فتتبدل الإشارة.", "Multiply by −2 each time, so the sign alternates."),
        ChainR(
            List(5) { "\\frac{1}{${pow(c0, it + 1)}}" }, listOf(3, 4),
            (listOf(4, 5).map { "\\frac{1}{${pow(c0, it)}}" } + listOf("\\frac{1}{${c0 * 4 + 1}}", "\\frac{${c0}}{${pow(c0, 3) + 1}}", "\\frac{1}{${c0 * 5 + 2}}")).shuffled(r),
            t("نقسم على $c0 كل مرة.", "Divide by $c0 each time."),
        ),
    )
}
private fun pow(a: Int, n: Int): Int { var p = 1; repeat(n) { p *= a }; return p }

/* ── G7 · the maze: roll the ball to the derivative's door ── */

/** [open] = the pairs of neighbouring cells without a wall between them; cells are numbered row by row, the doors are above the first row */
internal class Maze(val cols: Int, val rows: Int, val open: Set<Pair<Int, Int>>, val start: Int) {
    fun joined(a: Int, b: Int) = (minOf(a, b) to maxOf(a, b)) in open
    fun near(a: Int) = listOfNotNull((a - 1).takeIf { a % cols > 0 }, (a + 1).takeIf { a % cols < cols - 1 }, (a - cols).takeIf { a >= cols }, (a + cols).takeIf { a < cols * (rows - 1) }).filter { joined(a, it) }
    /** the cells the ball rolls through to [b]: a quick finger may skip one, but a wall is never crossed; empty = it stays */
    fun move(a: Int, b: Int): List<Int> = path(a, b).takeIf { it.size in 2..3 }?.drop(1).orEmpty()
    fun path(a: Int, b: Int): List<Int> {
        val from = HashMap<Int, Int>().apply { put(a, a) }; val q = ArrayDeque(listOf(a))
        while (q.isNotEmpty()) { val c = q.removeFirst(); if (c == b) break; near(c).forEach { if (it !in from) { from[it] = c; q += it } } }
        if (b !in from) return emptyList()
        return generateSequence(b) { c -> from[c].takeIf { it != c } }.toList().reversed()
    }
}

internal fun maze(r: Random, cols: Int = 6, rows: Int = 5): Maze {
    val open = HashSet<Pair<Int, Int>>(); val seen = HashSet<Int>(); val st = ArrayDeque<Int>()
    val start = cols * (rows - 1) + r.nextInt(cols); seen += start; st += start
    while (st.isNotEmpty()) {
        val c = st.last()
        val next = listOfNotNull((c - 1).takeIf { c % cols > 0 }, (c + 1).takeIf { c % cols < cols - 1 }, (c - cols).takeIf { c >= cols }, (c + cols).takeIf { c < cols * (rows - 1) }).filter { it !in seen }
        if (next.isEmpty()) { st.removeLast(); continue }
        val n = next[r.nextInt(next.size)]; seen += n; open += minOf(c, n) to maxOf(c, n); st += n
    }
    return Maze(cols, rows, open, start)
}

/** [doors] left to right; [f] and [df] are the function and its derivative, for the tests */
internal class MazeR(val tex: String, val doors: List<String>, val right: Int, val maze: Maze, why: String, val f: (Double) -> Double, val df: (Double) -> Double) :
    Hand(t("اسحب الكرة إلى باب المشتق الصحيح", "Drag the ball to the door of the right derivative"), why)

internal fun mazeRounds(r: Random): List<MazeR> {
    fun q(tex: String, ans: String, w1: String, w2: String, ar: String, en: String, f: (Double) -> Double, df: (Double) -> Double): MazeR {
        val ds = listOf(ans, w1, w2).shuffled(r)
        return MazeR(tex, ds, ds.indexOf(ans), maze(r), t(ar, en), f, df)
    }
    val n = r.of(3, 6); val a = r.of(2, 6); val b = r.of(2, 9); val k = r.of(2, 5); val c = r.of(2, 6); val e = r.of(2, 5)
    fun p(x: Double, n: Int): Double { var v = 1.0; repeat(n) { v *= x }; return v }
    return listOf(
        q("x^{$n}", "${n}x^{${n - 1}}", "x^{${n - 1}}", "${n}x^{$n}", "مشتق ${m("x^{n}")} هو ${m("nx^{n-1}")}.", "The derivative of ${m("x^{n}")} is ${m("nx^{n-1}")}.", { p(it, n) }, { n * p(it, n - 1) }),
        q("${a}x^{2}-${b}x", "${2 * a}x-$b", "${2 * a}x", "${a}x-$b", "نشتق حدًّا حدًّا، ومشتق ${m("${b}x")} هو $b.", "Term by term; the derivative of ${m("${b}x")} is $b.", { a * it * it - b * it }, { 2.0 * a * it - b }),
        q("$c\\ln x", "\\frac{$c}{x}", "\\frac{1}{${c}x}", "$c e^{x}", "مشتق ${m("\\ln x")} هو ${m("\\frac{1}{x}")}، والعامل يبقى.", "The derivative of ${m("\\ln x")} is ${m("\\frac{1}{x}")}; the factor stays.", { c * ln(it) }, { c / it }),
        q("e^{${k}x}", "${k}e^{${k}x}", "e^{${k}x}", "${k}xe^{${k}x}", "مشتق ${m("e^{u}")} هو ${m("u'e^{u}")}.", "The derivative of ${m("e^{u}")} is ${m("u'e^{u}")}.", { exp(k * it) }, { k * exp(k * it) }),
        q("\\frac{$e}{x}", "-\\frac{$e}{x^{2}}", "\\frac{$e}{x^{2}}", "$e\\ln x", "مشتق ${m("\\frac{1}{x}")} هو ${m("-\\frac{1}{x^{2}}")}.", "The derivative of ${m("\\frac{1}{x}")} is ${m("-\\frac{1}{x^{2}}")}.", { e / it }, { -e / (it * it) }),
        q("xe^{x}", "(x+1)e^{x}", "e^{x}", "xe^{x}", "جداء: ${m("u'v+uv'=e^{x}+xe^{x}")}.", "A product: ${m("u'v+uv'=e^{x}+xe^{x}")}.", { it * exp(it) }, { (it + 1) * exp(it) }),
    )
}

/* ── G9 · each formula to its curve ── */

internal class Curve(val tex: String, val tip: String, val f: (Double) -> Double)
internal class GraphR(val curves: List<Curve>, val order: List<Int>, why: String) : Hand(t("اسحب كل صيغة إلى منحناها", "Drag each formula to its curve"), why)

internal fun graphRounds(r: Random): List<GraphR> {
    fun q(ar: String, en: String, vararg c: Curve) = GraphR(c.toList().shuffled(r), c.indices.shuffled(r), t(ar, en))
    fun c(tex: String, ar: String, en: String, f: (Double) -> Double) = Curve(tex, t(ar, en), f)
    val a = r.of(1, 2); val b = r.of(1, 3); val k = r.of(1, 2)
    return listOf(
        q("نقرأ الرأس واتجاه الفتحة.", "Read the vertex and which way it opens.",
            c("x^{2}-$a", "الرأس عند ⁦(0, −$a)⁩ والفتحة للأعلى.", "Vertex at (0, −$a), opening up.") { it * it - a },
            c("(x-$b)^{2}", "الرأس على محور الفواصل عند $b.", "The vertex is on the x-axis at $b.") { (it - b) * (it - b) },
            c("-x^{2}+$a", "الفتحة للأسفل.", "It opens down.") { -it * it + a }),
        q("إشارة العامل تقرر الربعين.", "The sign of the factor decides the quadrants.",
            c("\\frac{1}{x}", "موجب من أجل x الموجب وسالب من أجل x السالب.", "Positive for positive x, negative for negative x.") { 1 / it },
            c("-\\frac{1}{x}", "سالب من أجل x الموجب.", "Negative for positive x.") { -1 / it },
            c("\\frac{1}{x^{2}}", "موجب دائمًا.", "Always positive.") { 1 / (it * it) }),
        q("الأسّي معرّف على كل الأعداد، واللوغاريتم على الموجبة فقط.", "The exponential is defined everywhere, the logarithm only for positive x.",
            c("e^{x}", "متزايد ويمر بالنقطة ⁦(0, 1)⁩.", "Increasing, through (0, 1).") { exp(it) },
            c("e^{-x}", "متناقص ويمر بالنقطة ⁦(0, 1)⁩.", "Decreasing, through (0, 1).") { exp(-it) },
            c("\\ln x", "معرّف من أجل x الموجب فقط.", "Defined for positive x only.") { ln(it) }),
        q("الإضافة إلى x تزيح المنحنى أفقيًا، والإضافة إلى f(x) تزيحه شاقوليًا.", "Adding to x shifts sideways; adding to f(x) shifts up or down.",
            c("\\ln x+$k", "يمر بالنقطة ⁦(1, $k)⁩.", "Through (1, $k).") { ln(it) + k },
            c("\\ln(x+$k)", "مقاربه الشاقولي عند ⁦−$k⁩.", "Its vertical asymptote is at −$k.") { ln(it + k) },
            c("-\\ln x", "متناقص ويمر بالنقطة ⁦(1, 0)⁩.", "Decreasing, through (1, 0).") { -ln(it) }),
        q("ننظر إلى القيم القصوى والنهاية عند اللانهاية.", "Look at the turning points and the limit at infinity.",
            c("x^{3}-3x", "عظمى محلية عند ⁦−1⁩ وصغرى عند 1.", "Local maximum at −1, minimum at 1.") { it * it * it - 3 * it },
            c("-x^{3}+3x", "صغرى محلية عند ⁦−1⁩ وعظمى عند 1.", "Local minimum at −1, maximum at 1.") { -it * it * it + 3 * it },
            c("x^{3}", "متزايد دائمًا.", "Always increasing.") { it * it * it }),
    )
}

internal fun handRounds(g: String, r: Random): List<Hand> = when (g) {
    "g1" -> raceRounds(r); "g2" -> balanceRounds(r); "g3" -> bridgeRounds(r); "g5" -> angleRounds(r); "g6" -> sprintRounds(r)
    "g10" -> chainRounds(r); "g7" -> mazeRounds(r); else -> graphRounds(r)
}

/** how to play, where the hands-on game differs from the site's (specs/games.md) */
internal val HAND_RULES: Map<String, List<Pair<String, String>>> = mapOf(
    "g1" to listOf("يظهر عدد: كسر أو عشري أو جذر." to "A number appears: a fraction, decimal or root.", "اسحب السيارة إلى موضعه على المستقيم." to "Drag the car to its place on the line.", "كلما اقتربت زادت سرعتك. الخطأ يعطيك تلميحًا ولا يُنهي اللعبة." to "The closer you park, the faster you go. A miss gives a hint and never ends the game."),
    "g2" to listOf("على كل كفة طرف من المعادلة." to "Each pan holds one side of the equation.", "اسحب عملية إلى كفة، ثم ضع العملية نفسها على الأخرى." to "Drag an operation to one pan, then the same one to the other.", "تنتهي الجولة عندما يبقى x وحده على كفة." to "The round ends when x is alone on a pan."),
    "g3" to listOf("على اللافتة كسر، وأمامك ستة ألواح." to "The sign shows a fraction, and you have six planks.", "اسحب الألواح الثلاثة التي تساويه لتبني الجسر." to "Drag the three planks equal to it to build the bridge.", "الضرب التبادلي يكشف تساوي كسرين." to "Cross-multiplying shows whether two fractions are equal."),
    "g5" to listOf("شكل هندسي فيه زاوية مجهولة." to "A figure with one unknown angle.", "استنتجها من خواص الشكل، ثم أدر الضلع إلى قياسها." to "Deduce it from the figure, then turn the arm to it.", "خمسة ألغاز تزداد صعوبة." to "Five puzzles, each a little harder."),
    "g6" to listOf("احسب ذهنيًا، ثم اسحب الأرقام لتركيب الناتج." to "Work it out, then drag the digits to build the result.", "الشريط الذهبي يمنح نقاطًا إضافية للسرعة." to "The gold bar gives bonus points for speed.", "يمكنك إيقاف المؤقت، وعندها تأتي النقاط الإضافية من الدقة." to "You can turn the timer off: the bonus then comes from accuracy."),
    "g10" to listOf("سلسلة أعداد تتبع قاعدة." to "A chain of numbers follows a rule.", "اكتشف القاعدة واسحب الحلقتين الناقصتين إلى مكانهما." to "Find the rule and drag the two missing links into place.", "القاعدة قد تكون جمعًا أو ضربًا أو مربعات." to "The rule may add, multiply or square."),
    "g7" to listOf("في كل غرفة تابع وثلاثة أبواب." to "Each room has a function and three doors.", "اسحب الكرة في الممرات إلى باب المشتق الصحيح." to "Drag the ball through the corridors to the right derivative.", "الباب الخطأ يريك القاعدة، ثم تعود إلى البداية." to "A wrong door shows you the rule, then you start the room again."),
    "g9" to listOf("تظهر ثلاث صيغ وثلاثة منحنيات." to "Three formulas and three curves appear.", "اسحب كل صيغة إلى منحناها." to "Drag each formula to its curve.", "انتبه للنهايات والتقاطع مع المحورين." to "Watch the limits and where it crosses the axes."),
)
