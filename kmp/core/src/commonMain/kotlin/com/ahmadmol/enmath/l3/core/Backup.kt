package com.ahmadmol.enmath.l3.core

/*
 * The backup file (specs/backup.md): one JSON text with the student's choices and their whole log, so a restored copy gives the
 * same numbers. The student saves and picks it with the system's file picker; the app sends it nowhere.
 */

/** a backup that was read and checked; [day] = when it was made */
class Backup(val saved: Saved, val log: List<Session>, val day: Long) {
    fun text(): String = buildString {
        json(this, linkedMapOf(
            "app" to APP, "version" to VERSION, "day" to day, "date" to Progress.civil(day).let { (y, m, d) -> "$y-${two(m)}-${two(d)}" },
            "saved" to with(saved) {
                linkedMapOf(
                    "onboarded" to onboarded, "name" to name, "stage" to stage, "avatar" to avatar, "gems" to gems, "owned" to owned, "goal" to goal,
                    "examMonth" to examMonth, "examDay" to examDay, "examUnknown" to examUnknown, "remind" to remind, "remindAt" to remindAt, "theme" to theme,
                    "lang" to lang, "textScale" to textScale, "motion" to motion, "sound" to sound, "haptics" to haptics, "prefs" to prefs.filterKeys(::travels),
                )
            },
            "log" to log.map { s ->
                linkedMapOf(
                    "stage" to s.stage, "day" to s.day, "kind" to s.kind, "sid" to s.sid, "minutes" to s.minutes, "xp" to s.xp, "gems" to s.gems, "item" to s.item, "score" to s.score,
                    "tries" to s.tries.map { t -> linkedMapOf("item" to t.item, "result" to t.result, "first" to t.first, "hinted" to t.hinted, "twin" to t.twin, "mine" to t.mine, "lesson" to t.lesson).filterValues { it != null && it != false } },
                ).filterValues { it != null }
            },
        ))
    }

    /** this backup added to what is on the device: both logs, once each; the device's own choices stay */
    fun mergedInto(now: Saved, log0: List<Session>): Backup {
        // nothing studied here yet (a new phone): the backup as it is
        if (log0.isEmpty()) return this
        val left = log0.groupingBy { it }.eachCount().toMutableMap()
        val extra = log.filter { s -> val n = left[s] ?: 0; if (n > 0) left[s] = n - 1; n == 0 }
        val stages = listOf("g9", "bac")
        return Backup(
            now.copy(
                name = now.name ?: saved.name,
                gems = stages.associateWith { g -> ((now.gems[g] ?: 0) + extra.filter { it.stage == g }.sumOf { it.gems }).coerceAtLeast(0) },
                owned = stages.associateWith { g -> (now.owned[g].orEmpty() + saved.owned[g].orEmpty()).distinct() },
                prefs = saved.prefs.filterKeys(::travels) + now.prefs,
            ),
            (log0 + extra).sortedBy { it.day }, day,
        )
    }

    companion object {
        const val APP = "enmath-l3"
        const val VERSION = 1
        private const val MAX_LOG = 200_000
        private fun two(n: Int) = n.toString().padStart(2, '0')
        fun fileName(day: Long) = Progress.civil(day).let { (y, m, d) -> "enmath-backup-$y-${two(m)}-${two(d)}.json" }
        /** an open test and the permission question belong to the phone, not to the student */
        private fun travels(key: String) = !key.startsWith("run:") && key != "askedNotify"

        /** null = not a backup of this app, damaged, or made by a newer version. Nothing is changed by reading it. */
        fun read(text: String, today: Long): Backup? = try { parse(J.parse(text), today) } catch (e: Throwable) { null }

        private fun parse(j: J, today: Long): Backup? {
            if (j["app"].str != APP || j["version"].int !in 1..VERSION || !j["saved"].isMap || !j["log"].isList) return null
            val s = j["saved"]; val stages = listOf("g9", "bac")
            fun one(k: String, vararg of: String) = s[k].str.takeIf { it in of } ?: of[0]
            fun <T> per(k: String, f: (J) -> T): Map<String, T> = stages.filter { s[k].has(it) }.associateWith { f(s[k][it]) }
            val saved = Saved(
                onboarded = s["onboarded"].bool, name = s["name"].strOrNull?.take(20), stage = one("stage", "g9", "bac"),
                avatar = per("avatar") { it.str }.filter { (g, a) -> a in listOf("${g}f", "${g}m") }, gems = per("gems") { it.int.coerceAtLeast(0) },
                owned = per("owned") { l -> l.list.map { it.str }.filter { it.isNotEmpty() && ',' !in it } }, goal = per("goal") { it.int.coerceIn(5, 180) },
                examMonth = s["examMonth"].int.coerceIn(0, 11), examDay = s["examDay"].int.coerceIn(1, 31), examUnknown = s["examUnknown"].bool,
                remind = s["remind"].bool, remindAt = s["remindAt"].str.takeIf { TIME.matches(it) } ?: "17:30", theme = one("theme", "light", "dark"), lang = one("lang", "ar", "en"),
                textScale = s["textScale"].dbl.toFloat().coerceIn(.7f, 1.6f), motion = one("motion", "full", "reduced"), sound = s["sound"].bool, haptics = s["haptics"].bool,
                prefs = s["prefs"].entries.associate { it.first to it.second.str }.filterKeys(::travels),
            )
            val log = j["log"].list
            if (log.size > MAX_LOG) return null
            return Backup(saved, log.mapNotNull { l ->
                val day = l["day"].dbl.toLong()
                // a day that has not come yet (the clock of the other phone was wrong) would break the streak
                if (l["stage"].str !in stages || l["kind"].str.isEmpty() || day !in 1..today) return@mapNotNull null
                Session(
                    l["stage"].str, day, l["kind"].str, l["sid"].strOrNull, l["minutes"].int.coerceIn(0, 1440), l["xp"].int.coerceAtLeast(0), l["gems"].int,
                    l["tries"].list.map { t -> Try(t["item"].str, t["result"].str.takeIf { RESULT.matches(it) } ?: "none", t["first"].bool, t["hinted"].bool, t["twin"].bool, t["mine"].strOrNull, t["lesson"].strOrNull) },
                    l["item"].strOrNull, l["score"].takeUnless { it.isNull }?.int,
                )
            }, j["day"].dbl.toLong())
        }
        private val TIME = Regex("([01]\\d|2[0-3]):[0-5]\\d")
        // kept as written, also a value of an older version: a changed one would make a merge add the activity twice
        private val RESULT = Regex("[a-z]{1,16}")
    }
}

/** writes maps, lists, texts, numbers and booleans as JSON (read back with [J.parse]) */
internal fun json(b: StringBuilder, v: Any?) {
    when (v) {
        null -> b.append("null")
        is Map<*, *> -> { b.append('{'); var c = ""; v.forEach { (k, x) -> b.append(c); json(b, k.toString()); b.append(':'); json(b, x); c = "," }; b.append('}') }
        is List<*> -> { b.append('['); v.forEachIndexed { i, x -> if (i > 0) b.append(','); json(b, x) }; b.append(']') }
        is Boolean, is Number -> b.append(v.toString())
        else -> {
            b.append('"')
            for (ch in v.toString()) when {
                ch == '"' || ch == '\\' -> b.append('\\').append(ch)
                ch == '\n' -> b.append("\\n")
                ch < ' ' || ch == '\u2028' || ch == '\u2029' -> b.append("\\u").append(ch.code.toString(16).padStart(4, '0'))
                else -> b.append(ch)
            }
            b.append('"')
        }
    }
}
