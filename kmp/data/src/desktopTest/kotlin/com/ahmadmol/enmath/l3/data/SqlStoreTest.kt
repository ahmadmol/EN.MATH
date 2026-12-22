package com.ahmadmol.enmath.l3.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ahmadmol.enmath.l3.core.Saved
import com.ahmadmol.enmath.l3.core.Session
import com.ahmadmol.enmath.l3.core.Try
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
        prefs = mapOf("days:g9" to "1111000", "look:g9" to "fr-sky|rm-plain|"),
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
        val next = sami.copy(name = null, onboarded = true, stage = "g9", examUnknown = true, gems = mapOf("g9" to 95, "bac" to 70), prefs = mapOf("energy" to "3@29000000"))
        s.save(next)
        assertEquals(next, s.load())
    }
}

/** specs/progress-persistence.md: the log round trip, and a device that still has the first schema */
class ProgressStoreTest {
    private val a = Session("g9", 20809, "station", "g1", 6, 25, 10, listOf(
        Try("input", "ok", first = true, lesson = "alg-1-1"),
        Try("choice", "bad", hinted = true, mine = "opt:1", lesson = "alg-1-1"),
        Try("choice", "ok", first = true, twin = true, lesson = "alg-1-1"),
    ))
    private val b = Session("bac", 20810, "focus", minutes = 25)

    @Test fun logKeepsItsOrderAndAnswers() {
        val s = SqlStore(JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { L3Db.Schema.create(it) })
        assertEquals(emptyList(), s.sessions())
        s.add(a); s.add(b); s.add(a)
        assertEquals(listOf(a, b, a), s.sessions())
    }

    /** specs/backup.md: a restored backup replaces both the profile and the log */
    @Test fun aRestoredBackupReplacesEverything() {
        val s = SqlStore(JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { L3Db.Schema.create(it) })
        val p = Saved(
            onboarded = true, name = "نور", stage = "g9", avatar = mapOf("g9" to "g9f", "bac" to "bacm"), gems = mapOf("g9" to 5, "bac" to 0), owned = mapOf("g9" to emptyList(), "bac" to emptyList()),
            goal = mapOf("g9" to 10, "bac" to 25), examMonth = 4, examDay = 20, examUnknown = false, remind = true, remindAt = "17:30", theme = "light", lang = "ar", textScale = 1f,
            motion = "full", sound = true, haptics = true, prefs = mapOf("birth" to "4-12"),
        )
        s.save(p.copy(name = "قديم", prefs = mapOf("days:g9" to "1111111"))); s.add(b)
        s.replaceAll(p, listOf(a, a))
        assertEquals(p, s.load()); assertEquals(listOf(a, a), s.sessions())
    }

    @Test fun whatASessionWasAboutIsKept() {
        val s = SqlStore(JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { L3Db.Schema.create(it) })
        val x = listOf(Session("g9", 20809, "game", minutes = 3, gems = 5, item = "g1", score = 40), Session("g9", 20809, "buy", gems = -60, item = "shield"), a)
        x.forEach(s::add); assertEquals(x, s.sessions())
        s.clear(); assertEquals(emptyList(), s.sessions())
        s.add(a); assertEquals(listOf(a), s.sessions())
    }

    /** version 2 is on test phones: its log stays, and the new fields are empty */
    @Test fun migrationKeepsTheLog() {
        val d = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        L3Db.Schema.migrate(d, 1, 2)
        d.execute(null, "INSERT INTO session (stage, day, kind, sid, minutes, xp, gems) VALUES ('g9', 20809, 'station', 'g1', 6, 25, 10)", 0)
        d.execute(null, "INSERT INTO attempt (session_id, item, result, first_try, hinted, twin, mine, lesson) VALUES (1, 'input', 'ok', 1, 0, 0, NULL, 'alg-1-1')", 0)
        L3Db.Schema.migrate(d, 2, L3Db.Schema.version)
        val s = SqlStore(d)
        assertEquals(listOf(a.copy(tries = a.tries.take(1))), s.sessions())
        s.add(a); assertEquals(a, s.sessions().last())
    }

    /** the two tables as version 1 created them on the phones, with a student in them */
    @Test fun migrationKeepsTheProfile() {
        val d = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        d.execute(null, """CREATE TABLE profile (id INTEGER NOT NULL PRIMARY KEY CHECK (id = 1), onboarded INTEGER NOT NULL DEFAULT 0, name TEXT, stage TEXT NOT NULL,
            avatar_g9 TEXT NOT NULL, avatar_bac TEXT NOT NULL, gems_g9 INTEGER NOT NULL, gems_bac INTEGER NOT NULL, owned_g9 TEXT NOT NULL, owned_bac TEXT NOT NULL,
            goal_g9 INTEGER NOT NULL, goal_bac INTEGER NOT NULL, exam_month INTEGER NOT NULL, exam_day INTEGER NOT NULL, exam_unknown INTEGER NOT NULL DEFAULT 0,
            remind INTEGER NOT NULL DEFAULT 1, remind_at TEXT NOT NULL)""", 0)
        d.execute(null, """CREATE TABLE settings (id INTEGER NOT NULL PRIMARY KEY CHECK (id = 1), theme TEXT NOT NULL, lang TEXT NOT NULL, text_scale REAL NOT NULL,
            motion TEXT NOT NULL, sound INTEGER NOT NULL, haptics INTEGER NOT NULL)""", 0)
        d.execute(null, "INSERT INTO profile VALUES (1, 1, 'سامي', 'g9', 'g9m', 'bacm', 95, 85, 'nuqta', '', 10, 25, 4, 20, 0, 1, '17:30')", 0)
        d.execute(null, "INSERT INTO settings VALUES (1, 'dark', 'ar', 1.15, 'full', 1, 1)", 0)
        L3Db.Schema.migrate(d, 1, L3Db.Schema.version)
        val s = SqlStore(d)
        assertEquals("سامي", s.load()?.name)
        assertEquals(95, s.load()?.gems?.get("g9"))
        s.add(a)
        assertEquals(listOf(a), s.sessions())
    }
}
