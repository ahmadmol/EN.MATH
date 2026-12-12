package com.ahmadmol.enmath.core.data

import android.content.Context
import com.ahmadmol.enmath.core.data.legacy.LegacyImporter
import com.ahmadmol.enmath.core.data.store.EventEnvelope
import org.json.JSONObject

/** One compared field for MIGRATION_REPORT.md: the value read from the legacy file and the value in Room. */
data class FieldLine(val profile: String, val family: String, val field: String, val source: String, val target: String) {
    val equal get() = source == target

    fun tsv() = listOf(profile.take(8), family, field, source.take(80), target.take(80), if (equal) "OK" else "MISMATCH").joinToString("\t")
}

/**
 * Reads each legacy document independently (SharedPreferences + org.json, not the importer's code) and lists
 * every typed field next to the Room value derived from it.
 */
class FieldComparison(private val context: Context, private val graph: DataGraph) {
    private val lines = mutableListOf<FieldLine>()
    private lateinit var profile: String
    private lateinit var family: String

    private fun eq(field: String, source: Any?, target: Any?) {
        lines += FieldLine(profile, family, field, source.toString(), target.toString())
    }

    private fun raw(file: String, key: String): String? = context.getSharedPreferences(file, Context.MODE_PRIVATE).getString(key, null)

    private fun JSONObject.list(key: String) = optJSONArray(key)?.let { a -> (0 until a.length()).map { a.get(it) } }.orEmpty()

    private fun JSONObject.objs(key: String) = list(key).map { it as JSONObject }

    private fun JSONObject.map(key: String) = optJSONObject(key)?.let { o ->
        o.keys().asSequence().associateWith { o.get(it).toString() }
    }.orEmpty()

    suspend fun compareAll(ids: List<String>): List<FieldLine> {
        val db = graph.database
        val registry = JSONObject(raw(LegacyImporter.REGISTRY, "registry")!!)
        val profiles = registry.objs("profiles").associateBy { it.getString("id") }
        for (id in ids) {
            profile = id
            val p = profiles.getValue(id)
            val row = db.profiles().byId(id)!!
            family = "registry"
            eq("id", p.getString("id"), row.id)
            eq("name", p.getString("name"), row.displayName)
            eq("stage", p.getString("stage"), row.stage)
            eq("guest", p.getBoolean("guest"), row.isGuest)
            eq("wallet", p.optString("wallet").ifEmpty { null }, row.legacyWalletKey)
            eq("source", p.optString("source").ifEmpty { null }, row.legacySource)

            val documents = db.migration().documents(id).associateBy { it.sourceKey }
            val files = java.io.File(context.applicationInfo.dataDir, "shared_prefs").list()!!.map { it.removeSuffix(".xml") }.filter {
                id in
                    it
            }
            for (file in files.sorted()) {
                val all = context.getSharedPreferences(file, Context.MODE_PRIVATE).all
                for ((key, value) in all) {
                    family = "document"
                    eq("$file/$key verbatim", value, documents["$file/$key"]?.json)
                    eq("$file/$key status", "IMPORTED", documents["$file/$key"]?.status)
                }
            }
            val events = db.events().events(id).associateBy { it.commandId }
            val responses = db.events().responses(id).groupBy { r -> events.values.first { it.id == r.eventId }.commandId }
            raw("enmath_learner_$id", "snapshot")?.let { JSONObject(it) }?.let { snap ->
                family = "learner"
                val product = snap.getJSONObject("product")
                for (a in product.objs("attempts")) {
                    val e = events[a.getString("command")]
                    eq("attempt ${a.getString("command")} type", "PRACTICE_SUBMITTED", e?.type)
                    eq("attempt time", a.getLong("time"), e?.occurredAt)
                    eq("attempt edition", a.getString("edition"), e?.contentVersion)
                    eq("attempt payload", a.toString(), e?.let { EventEnvelope.decode(it.payload).data })
                    eq(
                        "attempt answers",
                        a.map("answers").toSortedMap(),
                        responses[a.getString("command")].orEmpty().associate {
                            it.itemId to
                                it.response
                        }.toSortedMap()
                    )
                }
                val commands = product.list("learning_commands").map { it.toString() }.toSet()
                for (lesson in snap.list("completed").map { it.toString() }) {
                    val command = if ("lesson:$lesson" in commands) "lesson:$lesson" else "legacy-completed:$lesson"
                    eq("completed $lesson", "LESSON_COMPLETED", events[command]?.type)
                }
                eq("every learning command has an event", commands.sorted(), commands.filter { it in events }.sorted())
                val saved = product.list("problems").map { it.toString() }.toSet()
                val history = db.state().solver(id).associateBy { it.id }
                for (h in product.objs("history")) {
                    eq(
                        "solver ${h.getString("id")}",
                        listOf(
                            h.getString("expression"),
                            h.getString("topic"),
                            h.getLong("time"),
                            h.getString("id") in saved
                        ),
                        history[h.getString("id")]?.let {
                            listOf(it.expression, it.type, it.savedAt, it.bookmarked)
                        }
                    )
                }
            }
            val planFile = files.firstOrNull { it.startsWith("enmath_plan_v1_") }
            planFile?.let { JSONObject(raw(it, "plan")!!) }?.let { plan ->
                family = "plan"
                val tasks = db.state().tasks(id).associateBy { it.taskId }
                for (t in plan.objs("tasks")) {
                    val r = tasks[t.getString("id")]
                    eq("task ${t.getString("id")} title", t.getString("title"), r?.title)
                    for (f in listOf("period", "mode")) eq("task $f", t.getString(f), r?.let { if (f == "period") it.period else it.mode })
                    eq("task start", t.getLong("start"), r?.start)
                    eq(
                        "task numbers",
                        listOf(t.getInt("target"), t.getInt("minutes"), t.getInt("done"), t.getInt("spent")),
                        r?.let {
                            listOf(it.target, it.minutes, it.done, it.spent)
                        }
                    )
                    eq("task closed", t.getBoolean("closed"), r?.closed)
                    eq("task json", t.toString(), r?.json)
                }
            }
            raw("enmath_focus_v1_$id", "document")?.let { JSONObject(it) }?.let { focus ->
                family = "focus"
                val rows = db.state().focus(id).associateBy { it.sessionId }
                for (s in listOfNotNull(focus.optJSONObject("active")) + focus.objs("history")) {
                    val r = rows[s.getString("id")]
                    eq("session ${s.getString("id").takeLast(4)} status", s.getString("status"), r?.status)
                    eq(
                        "planned/accumulated",
                        listOf(s.getLong("plannedFocusMs"), s.getLong("accumulatedFocusMs")),
                        r?.let {
                            listOf(it.plannedFocusMs, it.accumulatedFocusMs)
                        }
                    )
                    eq("created", s.getLong("createdAtWall"), r?.createdAt)
                    eq("finished", if (s.has("finishedAtWall")) s.getLong("finishedAtWall") else null, r?.finishedAt)
                    eq("json", s.toString(), r?.json)
                }
            }
            raw("enmath_g9_study_v1_$id", "study")?.let { JSONObject(it) }?.let { study ->
                family = "g9-study"
                val drafts = db.state().drafts(id).associateBy { it.sessionId }
                study.optJSONObject("draft")?.let { d ->
                    val r = drafts[d.getString("id")]
                    eq("draft ${d.getString("id")} cursor", d.getInt("index"), r?.cursor)
                    eq("draft answers", d.toString(), r?.answersJson)
                    eq("draft started", d.getLong("started"), r?.updatedAt)
                }
                for (a in study.objs("attempts")) {
                    val e = events[a.getString("id")]
                    eq("attempt ${a.getString("id")} at", a.getLong("at"), e?.occurredAt)
                    eq("attempt payload", a.toString(), e?.let { EventEnvelope.decode(it.payload).data })
                    val hints = a.list("hints").map { it.toString() }.toSet()
                    eq(
                        "attempt answers+hints",
                        a.map("answers").mapValues { (k, v) ->
                            v to (k in hints)
                        }.toSortedMap(),
                        responses[a.getString("id")].orEmpty().associate {
                            it.itemId to
                                (it.response to (it.hintsUsed == 1))
                        }.toSortedMap()
                    )
                }
                val saved = db.state().files(id).associateBy { it.fileId }
                for (f in study.objs("files")) {
                    val r = saved[f.getString("id")]
                    eq(
                        "file ${f.getString("id")}",
                        listOf(f.getString("uri"), f.getString("name"), f.getString("mime"), f.toString()),
                        r?.let {
                            listOf(it.uri, it.name, it.mime, it.json)
                        }
                    )
                }
            }
            raw("enmath_g9_nature_pilot_v1_$id", "practice")?.let { JSONObject(it) }?.let { nature ->
                family = "nature"
                val drafts = db.state().drafts(id).associateBy { it.sessionId }
                nature.optJSONObject("draft")?.let { d ->
                    val r = drafts[d.getString("id")]
                    eq("draft position", d.getInt("position"), r?.cursor)
                    eq("draft json", d.toString(), r?.answersJson)
                    eq("draft station", "nature:${nature.getString("lesson")}", r?.stationId)
                }
                val mistakes = db.events().mistakes(id)
                for (a in nature.objs("attempts")) {
                    val e = events[a.getString("id")]
                    eq("attempt finished", a.getLong("finishedAt"), e?.occurredAt)
                    eq("attempt payload", a.toString(), e?.let { EventEnvelope.decode(it.payload).data })
                    eq(
                        "attempt answers",
                        a.map("answers").toSortedMap(),
                        responses[a.getString("id")].orEmpty().associate {
                            it.itemId to
                                it.response
                        }.toSortedMap()
                    )
                    eq(
                        "missed -> mistakes",
                        a.map("missed").filterValues {
                            it != "0"
                        }.keys.sorted(),
                        mistakes.filter { it.eventId == e?.id }.map { it.itemId }.sorted()
                    )
                }
            }
            raw("enmath_student_experience_v1_$id", "document")?.let { JSONObject(it) }?.let { exp ->
                family = "experience"
                eq("avatar -> companionId", exp.optString("avatar").ifEmpty { null }, row.companionId)
            }
        }
        profile = "device"
        family = "settings"
        val demo = context.getSharedPreferences(LegacyImporter.DEMO, Context.MODE_PRIVATE)
        val s = graph.settings.current()
        eq("theme", demo.getString("theme", null), s.theme.name)
        eq("language", demo.getString("language", null), s.language.name)
        eq("onboarded", demo.getBoolean("onboarded", false), s.onboarded)
        eq("active profile", registry.getString("active"), graph.profiles.activeScope()?.profileId?.value)
        return lines
    }
}
