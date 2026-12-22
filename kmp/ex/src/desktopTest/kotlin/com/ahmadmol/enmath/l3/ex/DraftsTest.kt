package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.math.installMath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DraftsTest {
    @Test fun theWholeBankIsThere() {
        assertEquals(10, Drafts.root["units"].list.size)
        assertEquals(32, Drafts.root["lessons"].list.size)
        assertEquals(192, Drafts.root["questions"].list.size)
        Drafts.root["lessons"].list.forEach { assertEquals(6, Drafts.questions(it["id"].str).size, it["id"].str) }
        assertTrue(Drafts.root["status"].str.startsWith("DRAFT"))
    }

    @Test fun everyCurriculumUnitHasItsDraftLessons() {
        for (b in D["curriculum"]["g9"].list) for (u in b["units"].list)
            assertTrue(Drafts.lessons(b["id"].str, u["n"].int).isNotEmpty(), "${b["id"].str} unit ${u["n"].int}")
    }

    @Test fun onlyGradableQuestionsPlay() {
        val qs = Drafts.root["questions"].list
        val auto = qs.filter { it.has("item") }
        assertEquals(85, auto.size)
        // free answers stay with a teacher; the one choice question with broken options is kept out
        assertTrue(qs.filter { it["inter"].str in setOf("fill_blank", "error_correction", "worked_problem") }.none { it.has("item") })
        assertEquals(listOf("G9-A-U05-L02-Q01"), qs.filter { it["grade"].str == "malformed" }.map { it["id"].str })
    }

    @Test fun theRightAnswerIsGradedRightAndAWrongOneWrong() {
        installMath()
        for (q in Drafts.root["questions"].list.filter { it.has("item") }) {
            val key = Drafts.KEY + q["id"].str
            val item = Items.get("g9", key)
            val h = QT[item["type"].str]!!
            if (item["type"].str == "choice") assertEquals(1, item["opts"].list.count { it["ok"].bool }, key)
            val good = QSt(item).also { assertTrue(h.demo(item, it, true), key) }
            assertEquals("ok", h.check(item, good).v, "$key right answer")
            val bad = QSt(item).also { assertTrue(h.demo(item, it, false), key) }
            assertEquals("bad", h.check(item, bad).v, "$key wrong answer")
        }
    }
}
