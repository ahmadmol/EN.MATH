package com.ahmadmol.enmath.core.math.grade

import java.io.InputStreamReader

/**
 * Message keys whose Arabic wording (a term, a feedback text, or a method that may be outside a stage's curriculum)
 * awaits review by a qualified Syrian mathematics teacher (GRADING_POLICY.md, rule TEACHER-REVIEW). The list is
 * `i18n/review_needed.tsv`; no entry has been reviewed yet. Content QA and debug builds may mark these texts.
 */
object ReviewNeeded {
    enum class Category { TERM, FEEDBACK, CURRICULUM }

    /** One flagged key: its Arabic text exactly as in the bundle, why it is uncertain, and a suggestion to check. */
    data class Entry(val key: String, val category: Category, val arabic: String, val why: String, val suggestion: String)

    val entries: List<Entry> by lazy {
        val stream = ReviewNeeded::class.java.getResourceAsStream("/com/ahmadmol/enmath/core/math/i18n/review_needed.tsv")
            ?: return@lazy emptyList()
        stream.use { s ->
            InputStreamReader(s, Charsets.UTF_8).readLines()
                .filter { it.isNotBlank() && !it.startsWith("#") && !it.startsWith("key\t") }
                .map { line ->
                    val c = line.split('\t')
                    require(c.size == 5) { "review_needed.tsv: 5 columns expected in $line" }
                    Entry(c[0], Category.valueOf(c[1].uppercase()), c[2], c[3], c[4])
                }
        }
    }

    fun needsReview(key: String): Boolean = entries.any { it.key == key }
}
