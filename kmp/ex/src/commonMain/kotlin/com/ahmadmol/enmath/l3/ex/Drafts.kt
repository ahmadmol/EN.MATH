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

    /** the player keys of the questions the app grades on its own */
    fun playable(lessonId: String): List<String> = questions(lessonId).filter { it.has("item") }.map { KEY + it["id"].str }

    /** the player item of a draft key ("draft:<id>") */
    fun item(key: String): J = question(key.removePrefix(KEY))["item"]
}
