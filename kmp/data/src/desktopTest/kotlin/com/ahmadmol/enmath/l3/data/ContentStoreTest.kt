package com.ahmadmol.enmath.l3.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ahmadmol.enmath.l3.core.AssessmentRow
import com.ahmadmol.enmath.l3.core.Catalogue
import com.ahmadmol.enmath.l3.core.CourseRow
import com.ahmadmol.enmath.l3.core.ItemRow
import com.ahmadmol.enmath.l3.core.LessonRow
import com.ahmadmol.enmath.l3.core.StationRow
import com.ahmadmol.enmath.l3.core.UnitRow
import com.ahmadmol.enmath.l3.data.content.ContentDb
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull

/** specs/content-bank.md: a filled database gives the same rows back, and a fill that breaks leaves nothing behind */
class ContentStoreTest {
    private val item = ItemRow("t:a", "l1", "input", 2, "سؤال", "3", "original", "draft", listOf("خطوة 1", "خطوة 2"), listOf("تلميح"), listOf("4" to "راجع الجمع"))
    private fun rows(items: List<ItemRow>) = Catalogue(
        listOf(CourseRow("math-g9", "math", "g9", "رياضيات", "Maths", "open"), CourseRow("phys-g9", "physics", "g9", "فيزياء", "Physics", "soon")),
        listOf(UnitRow("u1", "math-g9", 1, "أ", "A")), listOf(LessonRow("l1", "u1", 1, "ب", "B", "هدف")),
        listOf(StationRow("g1", "math-g9", "l1", "LEARN", 1, null), StationRow("g3", "math-g9", "l1", "QUIZ", 2, 60)), items, listOf(AssessmentRow("g3", "math-g9", "QUIZ", listOf("l1"), 8, 60)),
    )
    private fun store() = ContentStore(JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { ContentDb.Schema.create(it) })

    @Test fun roundTrip() {
        val s = store(); assertNull(s.version())
        s.fill(rows(listOf(item, item.copy(key = "draft:b", level = 1, status = "approved"))), "7")
        assertEquals("7", s.version()); assertEquals(listOf("math", "physics"), s.courses().map { it.subject })
        assertEquals(listOf("t:a", "draft:b"), s.items("l1").map { it.key }); assertEquals(emptyList(), s.items("l2")); assertEquals(item, s.item("t:a")); assertNull(s.item("t:x"))
        assertEquals("l1", s.station("g9", "g1")!!.lesson); assertEquals(60, s.station("g9", "g3")!!.pass); assertNull(s.station("bac", "g1"))
    }

    @Test fun aBrokenFillLeavesNoVersion() {
        val s = store(); assertFails { s.fill(rows(listOf(item, item.copy(key = "t:c", level = 4))), "8") }
        assertNull(s.version()); assertEquals(emptyList(), s.items("l1"))
    }
}
