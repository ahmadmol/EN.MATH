package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.itemBase
import com.ahmadmol.enmath.l3.math.installMath
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** a count whose noun has the wrong form: «12 أجزاء» for «12 جزءًا» */
private val WRONG_COUNT = Regex("""(?<![\d.])([012]|1[1-9]|[2-9]\d|\d{3,}) (أجزاء|خطوات|أعشار|مرات)|(?<![\d.])([1-9]|10|\d{3,}) (جزءًا|خطوة|عُشرًا|دفترًا|قلمًا)""")

class BankTest {
    @BeforeTest fun open() { installMath(); EM.drafts = true }
    @AfterTest fun close() { EM.drafts = false }

    private fun words(v: Any?): List<Pair<String, String>> = when (v) {
        is Map<*, *> -> if (v.keys == setOf("ar", "en")) listOf("${v["ar"]}" to "${v["en"]}") else v.values.flatMap(::words)
        is List<*> -> v.flatMap(::words)
        else -> emptyList()
    }

    @Test fun everyDrawIsAGradableQuestion() {
        val bad = ArrayList<String>()
        for (t in Bank.all) {
            val seen = HashSet<String>()
            for (seed in 1..25) try {
                val key = "${Bank.KEY}${t.id}:$seed"; val q = J.of(Bank.draw(t, seed)); val h = QT[q["type"].str]!!
                assertEquals(t.type, q["type"].str, key); assertEquals(4, q["hints"].size, key)
                words(q.raw).forEach { (ar, en) ->
                    assertTrue(ar.isNotBlank() && en.isNotBlank(), "$key blank"); assertTrue(ar.count { it == '$' } % 2 == 0 && en.count { it == '$' } % 2 == 0, "$key $ar")
                    assertTrue(ar[0] != '$' || ar.count { it == '$' } == 2 && ar.endsWith("$"), "$key starts with maths, so it is laid out left to right: $ar"); assertTrue("null" !in ar + en, key)
                    assertTrue(!WRONG_COUNT.containsMatchIn(ar), "$key wrong count: $ar")
                }
                val good = QSt(q); assertTrue(h.demo(q, good, true), key); assertEquals("ok", h.check(q, good).v, "$key right answer")
                val wrong = QSt(q); assertTrue(h.demo(q, wrong, false), "$key demo"); assertEquals("bad", h.check(q, wrong).v, "$key wrong answer")
                if (t.type in Keep.TYPES) { val b = QSt(q); Keep.put(q, b, Keep.of(q, good)!!); assertEquals("ok", h.check(q, b).v, "$key kept") }
                seen += "${q["text"].raw}${q["math"].raw}${q["items"].raw}${q["left"].raw}${q["parts"].raw}${q["lines"].raw}${q["opts"].raw}"
            } catch (e: Throwable) { bad += "${t.id}:$seed ${e.message?.take(200)} ${e.cause?.message.orEmpty().take(160)}"; break }
            if (seen.size in 1..5) bad += "${t.id} has only ${seen.size} different draws"
        }
        assertTrue(bad.isEmpty(), bad.joinToString("\n"))
    }

    @Test fun aLessonHasThreeLevelsAndThreeTypesOneOfThemHandsOn() {
        for (l in listOf("alg-1-1", "alg-1-2", "alg-1-3", "alg-1-4", "p1-2-1", "p1-2-2", "p1-2-3", "p1-2-7")) {
            val ts = Bank.lesson(l); assertTrue(ts.map { it.type }.distinct().size >= 3, l)
            for (n in 1..3) { assertTrue(ts.count { it.level == n } >= 2, "$l level $n"); }
            assertTrue(ts.any { it.handsOn }, l)
            val (b, u, k) = l.split('-'); assertTrue(!D["curriculum"][ts[0].stage].list.first { it["id"].str == b }["units"].list.first { it["n"].str == u }["lessons"][k.toInt() - 1].isNull, l)
        }
        assertEquals(Bank.all.size, Bank.all.map { it.id }.distinct().size)
    }

    @Test fun aKeyIsAlwaysTheSameQuestionAndATwinHasOtherNumbers() {
        for (t in Bank.all) {
            val key = Bank.key(t, Random(5)); val a = Items.get(t.stage, key)
            assertEquals("${a.raw}", "${J.of(Bank.draw(t, key.substringAfterLast(':').toInt())).raw}")
            val twin = Bank.twin(key, Random(9)); assertNotEquals(key, twin); assertEquals(itemBase(key), itemBase(twin)); assertNotEquals("${a.raw}", "${Items.get(t.stage, twin).raw}", t.id)
        }
        assertEquals("choice", Bank.twin("choice"))
    }

    @Test fun theLevelFollowsTheStudent() {
        fun lv(vararg xs: Boolean?): List<Int> { val past = ArrayList<Pair<Int, Boolean?>>(); return xs.map { x -> Bank.nextLevel(past).also { past += it to x } } + Bank.nextLevel(past) }
        assertEquals(listOf(1, 1, 1, 2, 2, 2, 3), lv(true, true, true, true, true, true))
        assertEquals(listOf(1, 1, 1, 2, 2, 1), lv(true, true, true, false, false))
        assertEquals(listOf(1, 1, 1, 1, 1, 1), lv(false, false, false, false, false))
        assertEquals(listOf(1, 1, 1, 1, 1, 1, 2), lv(true, true, null, true, true, true))
        assertEquals(listOf(1, 1, 1, 2, 2, 2, 2), lv(true, true, true, true, false, true))
    }

    @Test fun aRoundMixesTypesAndIncludesAHandsOnQuestion() {
        for (l in Bank.all.map { it.lesson }.distinct()) for (s in 1..30) {
            val used = ArrayList<String>(); val r = Random(s); val past = ArrayList<Pair<Int, Boolean?>>()
            repeat(6) { val k = Bank.next(listOf(l), Bank.nextLevel(past), used, r)!!; used += k; past += Bank.of(k)!!.level to r.nextBoolean() }
            val ts = used.map { Bank.of(it)!! }
            assertTrue(ts.map { it.type }.distinct().size >= 3 && ts.any { it.handsOn }, "$l $s ${ts.map { it.id }}")
        }
    }

    @Test fun aTestGoesFromEasyToHardInTypesThatCanBeKept() {
        val ts = Bank.test(listOf("alg-1-1", "alg-1-2"), 8, r = Random(3)).map { Bank.of(it)!! }
        assertEquals(8, ts.size); assertEquals(ts.map { it.level }.sorted(), ts.map { it.level }); assertEquals(setOf(1, 2, 3), ts.map { it.level }.toSet())
        assertTrue(ts.all { it.type in Keep.TYPES }); assertEquals(2, ts.map { it.lesson }.distinct().size); assertEquals(8, ts.map { it.id }.distinct().size)
        assertTrue(Bank.test(listOf("geo-1-1"), 8).isEmpty())
    }

    @Test fun everyTemplateHasAReviewLineAndDraftsStayClosedOutsideTestBuilds() {
        val lines = CONTENT_REVIEW.trim().lines().map { it.split('|') }
        assertEquals(Bank.all.map { it.id }.toSet() + "draft:*", lines.map { it[0] }.toSet())
        lines.forEach { assertTrue(it.size == 4 && it[1] in setOf("draft", "approved"), "$it"); if (it[1] == "approved") assertTrue(it[2].isNotBlank() && it[3].isNotBlank(), "an approval needs a name and a date: $it") }
        EM.drafts = false
        val closed = Bank.all.first { t -> lines.any { it[0] == t.id && it[1] == "draft" } }
        assertTrue(Items.get(closed.stage, Bank.key(closed)).isNull)
    }

    @Test fun theCatalogueHoldsEveryQuestionInALessonOfTheOutline() {
        val c = catalogue(); val lessons = c.lessons.map { it.id }.toSet(); val units = c.units.map { it.id }.toSet()
        assertEquals(c.lessons.size, lessons.size); assertEquals(c.items.size, c.items.map { it.key }.toSet().size)
        assertEquals(Bank.all.size + 192, c.items.size); assertTrue(c.items.all { it.lesson in lessons && it.level in 1..3 && it.type.isNotEmpty() && it.text.isNotBlank() && it.status == "draft" })
        assertTrue(c.lessons.all { it.unit in units } && c.stations.all { it.lesson == null || it.lesson in lessons }); assertEquals(26, c.stations.size)
        EM.drafts = false; assertTrue(catalogue().items.none { it.status == "draft" })
    }
}
