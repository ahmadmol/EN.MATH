package com.ahmadmol.enmath.core.data.legacy

import com.ahmadmol.enmath.core.data.ArabicMojibake
import com.ahmadmol.enmath.core.data.db.FocusSessionEntity
import com.ahmadmol.enmath.core.data.db.PlannerTaskEntity
import com.ahmadmol.enmath.core.data.db.SavedFileEntity
import com.ahmadmol.enmath.core.data.db.SessionDraftEntity
import com.ahmadmol.enmath.core.data.db.SolverHistoryEntity
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.model.store.ItemResponse
import com.ahmadmol.enmath.core.model.store.LearningEvent
import com.ahmadmol.enmath.core.model.store.MistakeRecord
import org.json.JSONObject

/** The legacy storage families (S00 fixtures README) and the key each one stores its JSON document under. */
internal enum class Family(val prefix: String, val key: String, val stageSuffix: Boolean = false) {
    LEARNER("enmath_learner_", "snapshot"),
    PLAN("enmath_plan_v1_", "plan", stageSuffix = true),
    FOCUS("enmath_focus_v1_", "document"),
    G9_STUDY("enmath_g9_study_v1_", "study"),
    NATURE("enmath_g9_nature_pilot_v1_", "practice"),
    SOURCE_WORKSPACE("enmath_source_workspace_v1_", "workspace", stageSuffix = true),
    STUDENT_EXPERIENCE("enmath_student_experience_v1_", "document")
    ;

    fun matches(file: String, profileId: String): Boolean =
        if (stageSuffix) file.startsWith("$prefix${profileId}_") else file == "$prefix$profileId"
}

/**
 * The exact SharedPreferences file names (without `.xml`) the legacy store writes for one profile: every
 * family, and every stage of the stage-scoped ones. The deletion eraser in :app deletes these names only,
 * never a prefix or substring match, so another profile's or a shared file survives even if its name
 * contains this id (DECISIONS 2026-12-09, decision 3).
 */
object LegacyProfileFiles {
    fun names(profileId: String): List<String> = Family.entries.flatMap { family ->
        if (family.stageSuffix) {
            StudyStage.entries.map { "${family.prefix}${profileId}_${it.name}" }
        } else {
            listOf("${family.prefix}$profileId")
        }
    }
}

/** Highest legacy document version this importer understands. Every family wrote version 1. */
internal const val LEGACY_VERSION = 1

/** Result of reading one document tolerantly (E02 step 5). */
internal sealed interface Parsed {
    data class Ok(val doc: JSONObject) : Parsed

    data class Newer(val version: Int) : Parsed

    data class Corrupt(val reason: String) : Parsed
}

/**
 * Unknown fields are ignored; a missing `version` is read as 1 (every writer has always written it);
 * a higher version is not interpreted, only preserved; an owner that is not this profile is never attributed.
 */
internal fun parse(raw: String, owner: String): Parsed = try {
    val o = JSONObject(raw)
    val version = o.optInt("version", LEGACY_VERSION)
    when {
        version > LEGACY_VERSION -> Parsed.Newer(version)
        version < 1 -> Parsed.Corrupt("version $version")
        o.has("owner") && o.getString("owner") != owner -> Parsed.Corrupt("owner mismatch")
        else -> Parsed.Ok(o)
    }
} catch (e: Exception) {
    Parsed.Corrupt(e.javaClass.simpleName)
}

/** Typed rows derived from one profile's documents. Each mapper reads only fields that exist. */
internal class Derived {
    val events = mutableListOf<Triple<LearningEvent, List<ItemResponse>, List<MistakeRecord>>>()
    val drafts = mutableListOf<SessionDraftEntity>()
    val tasks = mutableListOf<PlannerTaskEntity>()
    val focus = mutableListOf<FocusSessionEntity>()
    val solver = mutableListOf<SolverHistoryEntity>()
    val files = mutableListOf<SavedFileEntity>()
    var companionId: String? = null
    var reducedMotion: Boolean? = null
}

internal fun JSONObject.objects(key: String): List<JSONObject> = optJSONArray(key)?.let { a ->
    (0 until a.length()).map(a::getJSONObject)
}.orEmpty()

internal fun JSONObject.strings(key: String): List<String> = optJSONArray(key)?.let { a ->
    (0 until a.length()).map(a::getString)
}.orEmpty()

internal fun JSONObject.stringMap(key: String): Map<String, String> =
    optJSONObject(key)?.let { o -> o.keys().asSequence().associateWith { o.get(it).toString() } }.orEmpty()

internal fun JSONObject.intMap(key: String): Map<String, Int> =
    optJSONObject(key)?.let { o -> o.keys().asSequence().associateWith { o.optInt(it) } }.orEmpty()

private fun JSONObject.longOrNull(key: String): Long? = if (has(key) && !isNull(key)) optLong(key) else null

internal object LegacyMappers {
    fun learner(p: String, o: JSONObject, out: Derived) {
        val product = o.optJSONObject("product") ?: JSONObject()
        val commands = product.strings("learning_commands")
        val receipts = product.stringMap("command_receipts")
        val refs = product.stringMap("completion_refs")
        val covered = mutableSetOf<String>()
        product.objects("attempts").forEach { a ->
            val command = a.optString("command").ifEmpty { "legacy-attempt:${a.optString("set")}:${a.optLong("time")}" }
            covered += command
            val answers = a.stringMap("answers")
            out.events += Triple(
                LearningEvent(command, "PRACTICE_SUBMITTED", a.toString(), a.optString("edition"), a.optLong("time")),
                answers.map { (item, answer) -> ItemResponse(itemId = item, response = answer, verdict = null) },
                emptyList()
            )
        }
        o.strings("completed").forEach { lesson ->
            val command = "lesson:$lesson".takeIf { it in commands } ?: "legacy-completed:$lesson"
            covered += command
            val payload = JSONObject().put("lessonId", lesson).put("ref", refs[lesson] ?: JSONObject.NULL)
            out.events +=
                Triple(LearningEvent(command, "LESSON_COMPLETED", payload.toString(), refs[lesson].orEmpty(), 0), emptyList(), emptyList())
        }
        (commands - covered).forEach { command ->
            val payload = JSONObject().put("receipt", receipts[command] ?: JSONObject.NULL)
            out.events += Triple(LearningEvent(command, "LEGACY_COMMAND", payload.toString(), "", 0), emptyList(), emptyList())
        }
        val saved = product.strings("problems").toSet()
        product.objects("history").forEach { h ->
            val id = h.getString("id")
            out.solver += SolverHistoryEntity(p, id, h.getString("expression"), h.optString("topic"), h.optLong("time"), id in saved)
        }
    }

    fun plan(p: String, o: JSONObject, out: Derived) {
        o.objects("tasks").forEach { t ->
            out.tasks += PlannerTaskEntity(
                profileId = p, taskId = t.getString("id"), title = ArabicMojibake.repair(t.optString("title")),
                period = t.optString("period"), start = t.optLong("start"), mode = t.optString("mode"),
                target = t.optInt("target"), minutes = t.optInt("minutes"), done = t.optInt("done"), spent = t.optInt("spent"),
                closed = t.optBoolean("closed"), json = t.toString()
            )
        }
    }

    fun focus(p: String, o: JSONObject, out: Derived) {
        (listOfNotNull(o.optJSONObject("active")) + o.objects("history")).forEach { s ->
            out.focus += FocusSessionEntity(
                profileId = p,
                sessionId = s.getString("id"),
                status = s.optString("status"),
                plannedFocusMs = s.optLong("plannedFocusMs"),
                accumulatedFocusMs = s.optLong("accumulatedFocusMs"),
                createdAt = s.optLong("createdAtWall"),
                finishedAt = s.longOrNull("finishedAtWall"),
                json = s.toString()
            )
        }
    }

    fun g9Study(p: String, o: JSONObject, out: Derived) {
        val version = listOf(o.optString("edition"), o.optString("revision")).filter(String::isNotEmpty).joinToString("|")
        o.optJSONObject("draft")?.let { d ->
            out.drafts += SessionDraftEntity(
                p,
                d.getString("id"),
                "g9-study:${o.optString("revision")}",
                d.optInt("index"),
                d.toString(),
                d.optLong("started")
            )
        }
        o.objects("attempts").forEach { a ->
            val hints = a.strings("hints").toSet()
            val responses = a.stringMap("answers").map { (item, answer) ->
                ItemResponse(
                    itemId = item,
                    response = answer,
                    verdict = null,
                    hintsUsed = if (item in
                        hints
                    ) {
                        1
                    } else {
                        0
                    },
                    independent = item !in hints
                )
            }
            out.events +=
                Triple(LearningEvent(a.getString("id"), "G9_STUDY_ATTEMPT", a.toString(), version, a.optLong("at")), responses, emptyList())
        }
        o.objects("files").forEach { f ->
            out.files += SavedFileEntity(p, f.getString("id"), f.optString("uri"), f.optString("name"), f.optString("mime"), f.toString())
        }
    }

    /** A Nature attempt is only finished once every question passed, so each stored answer is the correct one. */
    fun nature(p: String, o: JSONObject, out: Derived) {
        val lesson = o.optString("lesson")
        o.optJSONObject("draft")?.let { d ->
            out.drafts +=
                SessionDraftEntity(p, d.getString("id"), "nature:$lesson", d.optInt("position"), d.toString(), d.optLong("startedAt"))
        }
        o.objects("attempts").forEach { a ->
            val hints = a.strings("hints").toSet()
            val missed = a.intMap("missed")
            val finished = a.optLong("finishedAt")
            val responses = a.stringMap("answers").map { (item, answer) ->
                ItemResponse(
                    itemId = item,
                    response = answer,
                    verdict = "CORRECT",
                    hintsUsed = if (item in hints) 1 else 0,
                    independent = item !in hints && (missed[item] ?: 0) == 0
                )
            }
            val mistakes = missed.filterValues { it > 0 }.keys.sorted().map { item ->
                MistakeRecord(item, lesson, null, a.optLong("startedAt"), finished)
            }
            out.events +=
                Triple(
                    LearningEvent(a.getString("id"), "NATURE_ATTEMPT", a.toString(), o.optString("edition"), finished),
                    responses,
                    mistakes
                )
        }
    }

    fun studentExperience(o: JSONObject, out: Derived) {
        out.companionId = o.optString("avatar").ifEmpty { null }
        if (o.has("reducedMotion")) out.reducedMotion = o.optBoolean("reducedMotion")
    }

    fun profiles(registry: JSONObject): List<LegacyProfile> = registry.objects("profiles").map { o ->
        LegacyProfile(
            id = o.getString("id"),
            name = o.optString("name"),
            stage = o.optString("stage"),
            guest = o.optBoolean("guest"),
            wallet = o.optString("wallet").ifEmpty { null },
            source = o.optString("source").ifEmpty { null },
            json = o.toString()
        )
    }
}

internal data class LegacyProfile(
    val id: String,
    val name: String,
    val stage: String,
    val guest: Boolean,
    val wallet: String?,
    val source: String?,
    val json: String
) {
    val displayName: String get() = ArabicMojibake.repair(name).trim().ifBlank { if (guest) "Guest" else "Local student" }
}
