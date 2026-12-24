package com.ahmadmol.enmath.l3.data

import app.cash.sqldelight.db.SqlDriver
import com.ahmadmol.enmath.l3.core.Catalogue
import com.ahmadmol.enmath.l3.core.Content
import com.ahmadmol.enmath.l3.core.CourseRow
import com.ahmadmol.enmath.l3.core.ItemRow
import com.ahmadmol.enmath.l3.core.StationRow
import com.ahmadmol.enmath.l3.data.content.ContentDb
import com.ahmadmol.enmath.l3.data.content.Item

/** [Content] on SQLDelight (specs/content-bank.md): filled once per content version, then only read */
class ContentStore(driver: SqlDriver) : Content {
    private val q = ContentDb(driver).contentQueries
    // the content does not change while the app runs
    private val lists = HashMap<String, List<ItemRow>>()

    fun version(): String? = q.version().executeAsOneOrNull()

    /** everything or nothing: the version is written with the rows. The database must be empty. */
    fun fill(c: Catalogue, version: String) = q.transaction {
        c.courses.forEach { q.addCourse(it.id, it.subject, it.stage, it.ar, it.en, it.status) }
        c.units.forEach { q.addUnit(it.id, it.course, it.ord.toLong(), it.ar, it.en) }
        c.lessons.forEach { q.addLesson(it.id, it.unit, it.ord.toLong(), it.ar, it.en, it.goal) }
        c.stations.forEach { q.addStation(it.id, it.course, it.lesson, it.kind, it.ord.toLong(), it.pass?.toLong()) }
        c.items.forEach { i ->
            q.addItem(i.key, i.lesson, i.type, i.level.toLong(), i.text, i.answer, i.source, i.status)
            i.steps.forEachIndexed { n, s -> q.addStep(i.key, n + 1L, s) }
            i.hints.forEachIndexed { n, s -> q.addHint(i.key, n + 1L, s) }
            i.mistakes.forEachIndexed { n, (wrong, reply) -> q.addMistake(i.key, n + 1L, wrong, reply) }
        }
        c.assessments.forEach { q.addAssessment(it.id, it.course, it.kind, it.lessons.joinToString(","), it.questions.toLong(), it.pass.toLong()) }
        q.putVersion(version)
    }

    override fun courses() = q.courses().executeAsList().map { CourseRow(it.id, it.subject, it.stage, it.name_ar, it.name_en, it.status) }

    override fun station(stage: String, id: String) =
        q.stationOf(stage, id).executeAsOneOrNull()?.let { StationRow(it.id, it.course_id, it.lesson_id, it.kind, it.ord.toInt(), it.pass?.toInt()) }

    override fun items(lesson: String) = synchronized(lists) { lists.getOrPut(lesson) { q.itemsOf(lesson).executeAsList().map { it.row() } } }

    override fun item(key: String): ItemRow? = q.itemBy(key).executeAsOneOrNull()?.row()?.copy(
        steps = q.stepsOf(key).executeAsList(), hints = q.hintsOf(key).executeAsList(), mistakes = q.mistakesOf(key).executeAsList().map { it.wrong to it.reply },
    )

    private fun Item.row() = ItemRow(item_key, lesson_id, type, level.toInt(), body, answer, source, status)
}
