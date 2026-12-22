package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.l3.core.J

/**
 * The Grade 9 draft question bank from `main` (tools/import_g9_draft.py → DraftJson.kt).
 * DRAFT, NOT READY FOR STUDENT PUBLICATION: shown only in test builds (EM.drafts), never to students.
 *
 * A question with an "item" can be played and graded by the player (Items.get("g9", "draft:<id>"));
 * one with "grade" = "teacher" or "malformed" is shown with its model answer only.
 */
object Drafts {
    const val KEY = "draft:"

    val root: J by lazy { J.parse(DRAFT_JSON) }
    private val byId: Map<String, J> by lazy { root["questions"].list.associateBy { it["id"].str } }

    /** the draft lessons of a curriculum unit: [book] is the curriculum's book id ("alg" / "geo"), [n] the unit number */
    fun lessons(book: String, n: Int): List<J> {
        val unit = root["units"].list.firstOrNull { it["book"].str == book && it["n"].int == n } ?: return emptyList()
        return root["lessons"].list.filter { it["unit"].str == unit["id"].str }
    }

    fun lesson(id: String): J = root["lessons"].list.firstOrNull { it["id"].str == id } ?: J.of(null)
    fun questions(lessonId: String): List<J> = root["questions"].list.filter { it["lesson"].str == lessonId }
    fun question(id: String): J = byId[id] ?: J.of(null)

    /**
     * The two geometry units whose lessons the bank and the app's curriculum outline split differently: bank lesson → outline lesson,
     * 0 = the outline does not list it. The bank follows the book; the outline is the site's.
     */
    private val RENUMBERED = mapOf("geo-1" to listOf(0, 1, 2, 0), "geo-4" to listOf(0, 1, 2))

    /** the curriculum's id of a draft lesson ("alg-1-3"), null when the app's outline does not list that lesson */
    fun curriculumId(lessonId: String): String? {
        val l = lesson(lessonId)
        val u = root["units"].list.firstOrNull { it["id"].str == l["unit"].str } ?: return null
        val unit = "${u["book"].str}-${u["n"].int}"
        val n = RENUMBERED[unit]?.getOrNull(l["n"].int - 1) ?: l["n"].int
        return if (n == 0) null else "$unit-$n"
    }

    /** the player keys of the questions the app grades on its own */
    fun playable(lessonId: String): List<String> = questions(lessonId).filter { it.has("item") }.map { KEY + it["id"].str }

    /** the player item of a draft key ("draft:<id>") */
    fun item(key: String): J = question(key.removePrefix(KEY))["item"]
}
