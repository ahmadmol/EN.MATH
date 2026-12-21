package com.ahmadmol.enmath.l3.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ahmadmol.enmath.l3.core.Saved
import com.ahmadmol.enmath.l3.data.db.L3Db
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** specs/profile-persistence.md: save → load round trip, empty database, a second save replaces the first */
class SqlStoreTest {
    private fun store() = SqlStore(JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { L3Db.Schema.create(it) })

    private val sami = Saved(
        onboarded = true, name = "سامي", stage = "bac",
        avatar = mapOf("g9" to "g9f", "bac" to "bacm"), gems = mapOf("g9" to 120, "bac" to 70),
        owned = mapOf("g9" to listOf("nuqta", "pin"), "bac" to emptyList()), goal = mapOf("g9" to 10, "bac" to 40),
        examMonth = 6, examDay = 3, examUnknown = false, remind = false, remindAt = "18:00",
        theme = "dark", lang = "en", textScale = 1.15f, motion = "reduced", sound = false, haptics = true,
    )

    @Test fun emptyDatabaseGivesNothing() = assertNull(store().load())

    @Test fun roundTrip() {
        val s = store()
        s.save(sami)
        assertEquals(sami, s.load())
    }

    @Test fun secondSaveReplacesTheFirst() {
        val s = store()
        s.save(sami)
        val next = sami.copy(name = null, onboarded = true, stage = "g9", examUnknown = true, gems = mapOf("g9" to 95, "bac" to 70))
        s.save(next)
        assertEquals(next, s.load())
    }
}
