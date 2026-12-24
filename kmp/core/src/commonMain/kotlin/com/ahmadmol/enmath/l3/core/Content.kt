package com.ahmadmol.enmath.l3.core

/*
 * The content database (specs/content-bank.md): courses, units, lessons, stations and questions, read by subject and kept apart from
 * the student's data. It is filled from the content bundled with the app and only read afterwards.
 */

/** one subject for one grade: a second subject is a new row, not new code */
data class CourseRow(val id: String, val subject: String, val stage: String, val ar: String, val en: String, val status: String)
data class UnitRow(val id: String, val course: String, val ord: Int, val ar: String, val en: String)
data class LessonRow(val id: String, val unit: String, val ord: Int, val ar: String, val en: String, val goal: String = "")
/** [pass] = the % that opens the next station, null when it only has to be finished */
data class StationRow(val id: String, val course: String, val lesson: String?, val kind: String, val ord: Int, val pass: Int?)
/** a question: a template ("t:<id>", new numbers every time) or a fixed one ("draft:<id>"); [status] draft | approved */
data class ItemRow(
    val key: String, val lesson: String, val type: String, val level: Int, val text: String, val answer: String, val source: String, val status: String,
    val steps: List<String> = emptyList(), val hints: List<String> = emptyList(),
    /** a common wrong answer and what the student is told */
    val mistakes: List<Pair<String, String>> = emptyList(),
)
data class AssessmentRow(val id: String, val course: String, val kind: String, val lessons: List<String>, val questions: Int, val pass: Int)

class Catalogue(
    val courses: List<CourseRow>, val units: List<UnitRow>, val lessons: List<LessonRow>, val stations: List<StationRow>,
    val items: List<ItemRow>, val assessments: List<AssessmentRow>,
)

/** what the screens read from the content database */
interface Content {
    fun courses(): List<CourseRow>
    fun station(stage: String, id: String): StationRow?
    /** the questions of a lesson, without their steps, hints and mistakes */
    fun items(lesson: String): List<ItemRow>
    /** one question with everything around it */
    fun item(key: String): ItemRow?
}
