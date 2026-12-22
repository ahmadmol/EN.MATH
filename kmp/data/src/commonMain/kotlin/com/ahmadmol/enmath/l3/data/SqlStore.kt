package com.ahmadmol.enmath.l3.data

import app.cash.sqldelight.db.SqlDriver
import com.ahmadmol.enmath.l3.core.Saved
import com.ahmadmol.enmath.l3.core.Session
import com.ahmadmol.enmath.l3.core.Store
import com.ahmadmol.enmath.l3.core.Try
import com.ahmadmol.enmath.l3.data.db.L3Db

/**
 * [Store] on SQLDelight: the single-row tables `profile` and `settings` (specs/profile-persistence.md), and the
 * progress log `session` + `attempt` with the small choices in `pref` (specs/progress-persistence.md).
 */
class SqlStore(driver: SqlDriver) : Store {
    private val db = L3Db(driver)

    override fun load(): Saved? {
        val p = db.profileQueries.get().executeAsOneOrNull() ?: return null
        val s = db.settingsQueries.get().executeAsOneOrNull() ?: return null
        return Saved(
            onboarded = p.onboarded != 0L, name = p.name, stage = p.stage,
            avatar = mapOf("g9" to p.avatar_g9, "bac" to p.avatar_bac),
            gems = mapOf("g9" to p.gems_g9.toInt(), "bac" to p.gems_bac.toInt()),
            owned = mapOf("g9" to p.owned_g9.toList(), "bac" to p.owned_bac.toList()),
            goal = mapOf("g9" to p.goal_g9.toInt(), "bac" to p.goal_bac.toInt()),
            examMonth = p.exam_month.toInt(), examDay = p.exam_day.toInt(), examUnknown = p.exam_unknown != 0L,
            remind = p.remind != 0L, remindAt = p.remind_at,
            theme = s.theme, lang = s.lang, textScale = s.text_scale.toFloat(), motion = s.motion,
            sound = s.sound != 0L, haptics = s.haptics != 0L,
            prefs = db.prefQueries.all().executeAsList().associate { it.key to it.value_ },
        )
    }

    override fun save(s: Saved) = db.transaction {
        db.profileQueries.put(
            onboarded = s.onboarded.l, name = s.name, stage = s.stage,
            avatar_g9 = s.avatar["g9"].orEmpty(), avatar_bac = s.avatar["bac"].orEmpty(),
            gems_g9 = (s.gems["g9"] ?: 0).toLong(), gems_bac = (s.gems["bac"] ?: 0).toLong(),
            owned_g9 = s.owned["g9"].orEmpty().joinToString(SEP), owned_bac = s.owned["bac"].orEmpty().joinToString(SEP),
            goal_g9 = (s.goal["g9"] ?: 10).toLong(), goal_bac = (s.goal["bac"] ?: 25).toLong(),
            exam_month = s.examMonth.toLong(), exam_day = s.examDay.toLong(), exam_unknown = s.examUnknown.l,
            remind = s.remind.l, remind_at = s.remindAt,
        )
        db.settingsQueries.put(
            theme = s.theme, lang = s.lang, text_scale = s.textScale.toDouble(), motion = s.motion,
            sound = s.sound.l, haptics = s.haptics.l,
        )
        db.prefQueries.clear()
        s.prefs.forEach { (k, v) -> db.prefQueries.put(k, v) }
    }

    override fun sessions(): List<Session> = db.transactionWithResult {
        val tries = db.progressQueries.attempts().executeAsList().groupBy { it.session_id }
        db.progressQueries.sessions().executeAsList().map { s ->
            Session(
                stage = s.stage, day = s.day, kind = s.kind, sid = s.sid, minutes = s.minutes.toInt(), xp = s.xp.toInt(), gems = s.gems.toInt(),
                tries = tries[s.id].orEmpty().map { t ->
                    Try(t.item, t.result, first = t.first_try != 0L, hinted = t.hinted != 0L, twin = t.twin != 0L, mine = t.mine, lesson = t.lesson)
                },
                item = s.item, score = s.score?.toInt(),
            )
        }
    }

    override fun add(s: Session) = db.transaction {
        db.progressQueries.addSession(s.stage, s.day, s.kind, s.sid, s.minutes.toLong(), s.xp.toLong(), s.gems.toLong(), s.item, s.score?.toLong())
        val id = db.progressQueries.lastSession().executeAsOne()
        s.tries.forEach { t -> db.progressQueries.addAttempt(id, t.item, t.result, t.first.l, t.hinted.l, t.twin.l, t.mine, t.lesson) }
    }

    override fun clear() = db.transaction { db.progressQueries.clearAttempts(); db.progressQueries.clearSessions() }

    override fun replaceAll(s: Saved, log: List<Session>) = db.transaction { clear(); save(s); log.forEach { add(it) } }

    private val Boolean.l get() = if (this) 1L else 0L
    private fun String.toList() = if (isEmpty()) emptyList() else split(SEP)

    private companion object { const val SEP = "," }
}
