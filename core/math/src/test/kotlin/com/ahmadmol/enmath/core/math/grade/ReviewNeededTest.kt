package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The list of texts awaiting a Syrian teacher's review stays in step with the bundles (rule TEACHER-REVIEW). */
class ReviewNeededTest {
    private val i18n = File("src/main/resources/com/ahmadmol/enmath/core/math/i18n")

    /** Raw `key=value` text of the Arabic bundles, as written (escapes kept). */
    private val rawArabic: Map<String, String> by lazy {
        listOf("grade_ar.properties", "messages_ar.properties").flatMap { f ->
            File(i18n, f).readLines(Charsets.UTF_8).filter { '=' in it && !it.startsWith("#") }
                .map { it.substringBefore('=') to it.substringAfter('=') }
        }.toMap()
    }

    @Test fun everyFlaggedKeyExistsAndQuotesTheCurrentArabicText() {
        val entries = ReviewNeeded.entries
        assertTrue(entries.size >= 20)
        assertEquals("one entry per key", entries.size, entries.map { it.key }.toSet().size)
        for (e in entries) {
            for (lang in Lang.entries) assertTrue("${e.key} ${lang.code}", MathText.has(e.key, lang))
            // When the wording changes, the entry must be updated (or removed once a teacher approves it).
            assertEquals(e.key, rawArabic[e.key], e.arabic)
            assertTrue(e.key, e.why.isNotBlank() && e.suggestion.isNotBlank())
        }
    }

    @Test fun textsAddedForTheGradingPolicyAndTheNewErrorClassesAreFlagged() {
        val required = listOf(
            "grade.unsolved_part",
            "grade.exam.pending",
            "grade.exam.dependency_trivial",
            "grade.exam.dependency_simplified",
            "grade.exam.follow_through",
            "grade.misc.qf_denom",
            "grade.misc.coord_swap"
        )
        for (k in required) assertTrue(k, ReviewNeeded.needsReview(k))
    }
}
