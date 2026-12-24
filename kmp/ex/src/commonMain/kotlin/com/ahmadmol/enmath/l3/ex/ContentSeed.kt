package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.l3.core.AssessmentRow
import com.ahmadmol.enmath.l3.core.Catalogue
import com.ahmadmol.enmath.l3.core.CourseRow
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.ItemRow
import com.ahmadmol.enmath.l3.core.J
import com.ahmadmol.enmath.l3.core.LessonRow
import com.ahmadmol.enmath.l3.core.Progress
import com.ahmadmol.enmath.l3.core.StationRow
import com.ahmadmol.enmath.l3.core.UnitRow
import com.ahmadmol.enmath.l3.core.lessonOf

/** a station or test may ask this many questions (specs/content-bank.md) */
const val QUIZ_QUESTIONS = 8
const val UNIT_QUESTIONS = 12

/**
 * The bundled content as the rows of the content database (specs/content-bank.md): the outline of both grades, the path, the templates
 * and, in test builds, the Grade 9 draft bank. Unapproved questions are left out of every other build.
 */
fun catalogue(): Catalogue {
    val courses = ArrayList<CourseRow>(); val units = ArrayList<UnitRow>(); val lessons = ArrayList<LessonRow>()
    val stations = ArrayList<StationRow>(); val items = ArrayList<ItemRow>(); val tests = ArrayList<AssessmentRow>()
    val goals = Drafts.root["lessons"].list.associate { (Drafts.curriculumId(it["id"].str) ?: it["id"].str) to it["goal"].str }

    for ((stage, ar, en) in listOf(Triple("g9", "رياضيات التاسع", "Grade 9 maths"), Triple("bac", "رياضيات البكالوريا العلمي", "Baccalaureate maths"))) {
        val course = "math-$stage"
        courses += CourseRow(course, "math", stage, ar, en, "open")
        for (b in D.root["curriculum"][stage].list) for (u in b["units"].list) {
            val unit = "${b["id"].str}-${u["n"].str}"
            units += UnitRow(unit, course, u["n"].int, u["ar"].str, u["en"].str)
            u["lessons"].list.forEachIndexed { i, l -> val id = "$unit-${i + 1}"; lessons += LessonRow(id, unit, i + 1, l[0].str, l[1].str, goals[id].orEmpty()) }
        }
        val path = D.root["path"][stage]["sections"].list.flatMap { it["stations"].list }
        path.forEachIndexed { i, s ->
            val kind = s["kind"].str; val id = s["id"].str
            stations += StationRow(id, course, lessonOf(D.root, stage, id), kind, i + 1, Progress.passMark(kind))
            if (kind == "QUIZ" || kind == "UNIT_TEST") tests += AssessmentRow(id, course, kind, path.take(i).mapNotNull { lessonOf(D.root, stage, it["id"].str) }.distinct(), if (kind == "QUIZ") QUIZ_QUESTIONS else UNIT_QUESTIONS, Progress.passMark(kind) ?: 0)
        }
    }

    Bank.all.filter { Bank.open(it) }.forEach { t ->
        // the row shows one draw as an example: the numbers are new every time the question is asked
        val q = J.of(Bank.draw(t, 1))
        items += ItemRow(
            Bank.KEY + t.id, t.lesson, t.type, t.level, q["text"]["ar"].str + (q["math"].str.takeIf { it.isNotEmpty() }?.let { " \$$it\$" } ?: ""),
            q["okWhy"]["ar"].str, "original", Bank.statusOf(t), hints = q["hints"].list.map { it["ar"].str }, mistakes = mistakes(q),
        )
    }
    if (EM.drafts) for (l in Drafts.root["lessons"].list) {
        val own = l["id"].str; val id = Drafts.curriculumId(own) ?: own
        if (id == own) Drafts.root["units"].list.first { it["id"].str == l["unit"].str }.let { u -> lessons += LessonRow(own, "${u["book"].str}-${u["n"].int}", 100 + l["n"].int, l["name"].str, l["name"].str, l["goal"].str) }
        Drafts.questions(own).forEach { q ->
            items += ItemRow(Drafts.KEY + q["id"].str, id, q["item"]["type"].str.ifEmpty { q["inter"].str }, q["diff"].int, q["prompt"].str, q["answer"].str, "g9_original_draft_v1", "draft", steps = listOf(q["expl"].str).filter { it.isNotEmpty() }, mistakes = mistakes(q["item"]))
        }
    }
    return Catalogue(courses, units, lessons, stations, items, tests)
}

private fun mistakes(q: J): List<Pair<String, String>> =
    q["mis"].list.map { it["v"].str to it["why"]["ar"].str } + (q["opts"].list + q["reasons"].list).filter { !it["ok"].bool && it.has("why") }.map { o -> o["m"].str.ifEmpty { o["t"]["ar"].str } to o["why"]["ar"].str }
