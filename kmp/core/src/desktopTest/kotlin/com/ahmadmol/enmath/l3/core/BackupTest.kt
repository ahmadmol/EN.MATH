package com.ahmadmol.enmath.l3.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** the backup file (specs/backup.md) */
class BackupTest {
    private val day = 20809L
    private val saved = Saved(
        onboarded = true, name = "نور \"ن\" \\ \n", stage = "bac", avatar = mapOf("g9" to "g9m", "bac" to "bacf"), gems = mapOf("g9" to 35, "bac" to 0),
        owned = mapOf("g9" to listOf("najma", "fr-sky"), "bac" to emptyList()), goal = mapOf("g9" to 15, "bac" to 45), examMonth = 5, examDay = 3, examUnknown = false,
        remind = true, remindAt = "20:00", theme = "dark", lang = "ar", textScale = 1.15f, motion = "reduced", sound = false, haptics = true,
        prefs = mapOf("days:g9" to "1111000", "birth" to "4-12"),
    )
    private val log = listOf(
        Session("g9", day - 3, "station", "g1", 6, 35, 10, listOf(Try("choice", "bad", mine = "opt:1", lesson = "alg-1-1"), Try("input", "ok", first = true, hinted = true))),
        Session("g9", day - 2, "buy", gems = -20, item = "fr-sky"),
        Session("bac", day, "exam", minutes = 170, tries = listOf(Try("exam:1:0", "none"), Try("exam:1:1", "invalid")), item = "full", score = 0),
    )

    @Test fun aRestoredCopyIsTheSame() {
        val open = saved.copy(prefs = saved.prefs + ("run:g9:quiz:g3" to "x\n1\n0\n") + ("askedNotify" to "1"))
        val b = assertNotNull(Backup.read(Backup(open, log, day).text(), day))
        // an open test and the phone's own question stay behind
        assertEquals(saved, b.saved); assertEquals(log, b.log); assertEquals(day, b.day)
        assertEquals("enmath-backup-2026-12-22.json", Backup.fileName(day))
    }

    @Test fun anotherFileIsRefused() {
        val good = Backup(saved, log, day).text()
        for (t in listOf("", "x", "{}", "[1,2", "{\"app\":\"other\",\"version\":1,\"saved\":{},\"log\":[]}", good.dropLast(20), good.replace("\"version\":1", "\"version\":2"), "[".repeat(200_000)))
            assertEquals(null, Backup.read(t, day), t.take(40))
    }

    @Test fun damagedValuesAreCorrected() {
        val t = Backup(saved, log + Session("g9", day + 9, "station", "g2"), day).text()
            .replace("\"theme\":\"dark\"", "\"theme\":\"pink\"").replace("20:00", "99:00").replace("\"textScale\":1.15", "\"textScale\":40")
        val b = assertNotNull(Backup.read(t, day))
        assertEquals("light", b.saved.theme); assertEquals("17:30", b.saved.remindAt); assertEquals(1.6f, b.saved.textScale)
        assertEquals(3, b.log.size)  // a day that has not come yet is left out
    }

    @Test fun mergingAddsWhatIsMissingOnce() {
        val here = listOf(log[0], Session("g9", day - 1, "station", "g2", xp = 10, gems = 10))
        val m = Backup(saved, log, day).mergedInto(saved.copy(name = "ليان", stage = "g9", gems = mapOf("g9" to 50, "bac" to 0), owned = mapOf("g9" to listOf("pin")), prefs = mapOf("days:g9" to "1111111")), here)
        assertEquals(listOf(log[0], log[1], here[1], log[2]), m.log)
        assertEquals("ليان", m.saved.name); assertEquals("g9", m.saved.stage); assertEquals(30, m.saved.gems["g9"])
        assertEquals(listOf("pin", "najma", "fr-sky"), m.saved.owned["g9"]); assertEquals(mapOf("days:g9" to "1111111", "birth" to "4-12"), m.saved.prefs)
        // the same file again changes nothing, and a phone without a log takes the copy as it is
        assertEquals(m.log, Backup(saved, log, day).mergedInto(m.saved, m.log).log)
        assertEquals(saved, Backup(saved, log, day).mergedInto(saved.copy(name = "x"), emptyList()).saved)
    }
}
