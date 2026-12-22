package com.ahmadmol.enmath.l3.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** the reminder's rules (specs/reminders.md) */
class NotesTest {
    private val day = 20809L  // Tuesday 2026-12-22
    private val at = 17 * 60 + 30
    private fun saved(remind: Boolean = true, stage: String = "g9", lang: String = "ar", prefs: Map<String, String> = emptyMap()) = Saved(
        onboarded = true, name = "نور", stage = stage, avatar = emptyMap(), gems = emptyMap(), owned = emptyMap(), goal = emptyMap(), examMonth = 4, examDay = 20,
        examUnknown = false, remind = remind, remindAt = "17:30", theme = "light", lang = lang, textScale = 1f, motion = "full", sound = true, haptics = true, prefs = prefs,
    )
    private fun ses(d: Long, kind: String = "station", stage: String = "g9") = Session(stage, d, kind, if (stage == "g9") "g1" else "b1", tries = listOf(Try("q", "ok", first = true)))
    private val all = mapOf("days:g9" to "1111111")

    @Test fun aStudyDayGetsOneReminderAndAFinishedDayNone() {
        val n = assertNotNull(noteFor(saved(), listOf(ses(day - 1)), day, at))
        assertEquals("daily", n.kind); assertTrue("الأعداد العادية والعشرية" in n.text, n.text)
        assertEquals(null, noteFor(saved(), listOf(ses(day - 1), ses(day)), day, at))
        // the other stage counts too; a purchase is not studying
        assertEquals(null, noteFor(saved(), listOf(ses(day - 1), ses(day, stage = "bac")), day, at))
        assertNotNull(noteFor(saved(), listOf(ses(day - 1), ses(day, "buy")), day, at))
    }

    @Test fun itStaysSilentWhenItShould() {
        val log = listOf(ses(day - 1))
        assertEquals(null, noteFor(saved(remind = false), log, day, at))
        assertEquals(null, noteFor(saved(), emptyList(), day, at))
        assertEquals(null, noteFor(saved().copy(onboarded = false), log, day, at))
        // an alarm the phone held back until the night, and a day that is not a study day
        assertEquals(null, noteFor(saved(), log, day, 22 * 60 + 5)); assertEquals(null, noteFor(saved(), log, day, 3 * 60))
        assertEquals(null, noteFor(saved(prefs = mapOf("days:g9" to "1110111")), log, day, at))
        assertEquals(REMIND_TO, remindMinute("23:30")); assertEquals(REMIND_FROM, remindMinute("02:00")); assertEquals(at, remindMinute("17:30"))
    }

    @Test fun anAbsenceGetsThreeNotesThenSilence() {
        val log = listOf(ses(day))
        fun kinds(p: Map<String, String>) = (1L..30L).mapNotNull { d -> noteFor(saved(prefs = p), log, day + d, at)?.let { d.toInt() to it.kind } }
        assertEquals(listOf(1 to "daily", 2 to "away1", 4 to "away3", 8 to "away7"), kinds(all))
        // study days only (Tuesday, Saturday): each note waits for the next one
        assertEquals(listOf(4 to "away3", 11 to "away7"), kinds(mapOf("days:g9" to "1001000")))
    }

    @Test fun theBirthdayIsGreetedOnceAYear() {
        val p = all + ("birth" to "12-22")
        val n = assertNotNull(noteFor(saved(prefs = p), listOf(ses(day)), day, at))
        assertEquals("birthday", n.kind); assertTrue("نور" in n.title)
        assertEquals(1, (0L..364L).count { isBirthday("12-22", day + it) })
        assertTrue(isBirthday("2-29", 20879L - 11 + 0) || (20860L..20890L).count { isBirthday("2-29", it) } == 1)
        assertEquals(null, birthOf("13-1")); assertEquals(null, birthOf("4-31")); assertEquals(null, birthOf(null)); assertEquals(2 to 29, birthOf("2-29"))
    }

    @Test fun theBaccalaureateCountsTheDays() {
        val n = assertNotNull(noteFor(saved(stage = "bac", lang = "en", prefs = mapOf("days:bac" to "1111111")), listOf(ses(day - 1, stage = "bac")), day, at))
        assertEquals("149 days to the exam", n.title)
    }
}
