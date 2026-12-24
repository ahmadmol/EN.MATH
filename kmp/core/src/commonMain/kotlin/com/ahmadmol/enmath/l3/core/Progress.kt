package com.ahmadmol.enmath.l3.core

import kotlin.math.roundToInt

/*
 * The student's progress (specs/progress-persistence.md): a log of finished activities, and the rules that turn it into
 * numbers. Pure Kotlin: no UI, no clock (the day is passed in), no storage.
 */

/** one answered question. [result]: ok | bad | help (the full solution was shown) | none (left empty in a quiz) */
data class Try(
    val item: String,
    val result: String,
    /** right on the first attempt */
    val first: Boolean = false,
    /** a hint was opened: recorded, but not counted for mastery */
    val hinted: Boolean = false,
    /** answered as a twin or in a fix round: a right answer fixes the mistake */
    val twin: Boolean = false,
    /** the wrong answer the student gave (ex/Answers.kt), null when the type has none to show */
    val mine: String? = null,
    /** the curriculum lesson: "<book>-<unit>-<lesson>", e.g. "alg-1-3" */
    val lesson: String? = null,
)

/** the question behind an item key: the draws of a template ("t:<template>:<seed>") are one question with other numbers */
fun itemBase(item: String): String = if (item.startsWith("t:")) item.substringBeforeLast(':') else item

/**
 * One finished activity. [kind]: station | quiz | unit | testout | review | fix | game | hunt | focus | exam | draft | left (closed
 * before its end: its answers count, the station does not) | buy (the shop: [gems] is negative) | quests (the reward of the day's three quests). [item]: the game, the exam ("full" or its
 * part) or what was bought; [score]: a game's points or an exam's estimated mark. [day] = days since 1970-01-01 in the student's time zone.
 */
data class Session(
    val stage: String,
    val day: Long,
    val kind: String,
    val sid: String? = null,
    val minutes: Int = 0,
    val xp: Int = 0,
    val gems: Int = 0,
    val tries: List<Try> = emptyList(),
    val item: String? = null,
    val score: Int? = null,
)

/** a lesson's place in the review schedule: [step] on-time successes, back on day [due]; its questions, the one not seen longest first */
class Due(val lesson: String, val step: Int, val due: Long, val items: List<String>)

/** a question in the mistakes notebook */
data class Mistake(val item: String, val mine: String?, val lesson: String?, val day: Long, val fixed: Boolean)

/** the numbers of one stage's log on day [today] */
class Progress(val sessions: List<Session>, val today: Long) {
    val xp = sessions.sumOf { it.xp }
    val level = levelOf(xp)
    /** the total XP at which the next level starts */
    val nextXp = xpAt(level + 1)

    /** days with a station, quiz, test, review or fix round */
    val studyDays: Set<Long> = sessions.filter { it.kind in STUDY }.mapTo(HashSet()) { it.day }
    /** study days in a row, ending today or yesterday; a shield covers a missed day without adding to it */
    val streak: Int
    val longest: Int
    /** shields bought and not used yet (at most [SHIELDS]) */
    val shields: Int
    /** the missed days a shield covered */
    val shielded: Set<Long>
    /** the day the streak first reached a week */
    private val fullWeek: Long?
    init {
        val bought = sessions.filter { it.kind == "buy" && it.item == SHIELD }.groupingBy { it.day }.eachCount()
        var n = 0; var best = 0; var held = 0; var week: Long? = null
        val covered = HashSet<Long>()
        (studyDays + bought.keys).minOrNull()?.let { from ->
            for (d in from..today) {
                if (d in studyDays) n++ else if (d < today) { if (n > 0 && held > 0) { held--; covered += d } else n = 0 }
                held = minOf(SHIELDS, held + (bought[d] ?: 0))
                best = maxOf(best, n)
                if (n >= 7 && week == null) week = d
            }
        }
        streak = n; longest = best; shields = held; shielded = covered; fullWeek = week
    }

    val weekStart = today - weekday(today)
    /** minutes per day of this week, Saturday first */
    val week: List<Int> = (0..6).map { i -> sessions.filter { it.day == weekStart + i }.sumOf { it.minutes } }
    /** minutes of the last [n] weeks, oldest first */
    fun weeks(n: Int): List<Int> = (n - 1 downTo 0).map { k -> (weekStart - 7 * k).let { a -> sessions.filter { it.day in a..a + 6 }.sumOf { it.minutes } } }
    val weekDays = studyDays.count { it in weekStart..today }

    val gemsToday = sessions.filter { it.day == today && it.gems > 0 }.sumOf { it.gems }
    val gemsWeek = sessions.filter { it.day in weekStart..today && it.gems > 0 }.sumOf { it.gems }
    /** how many of [n] gems the daily and weekly caps leave */
    fun allowGems(n: Int) = minOf(n, GEMS_DAY - gemsToday, GEMS_WEEK - gemsWeek).coerceAtLeast(0)

    // a mock exam is marked by its own scheme: its answers feed the exam report only
    private val practice = sessions.filter { it.kind != "exam" }
    private val tries = practice.flatMap { it.tries }
    val answered = tries.size
    /** % right, and % right on the first attempt */
    val accuracy = share(tries.count { it.result == "ok" }, answered)
    val firstTry = share(tries.count { it.first }, answered)

    /** newest first; one entry per question */
    val mistakes: List<Mistake>
    /** mistakes fixed today */
    val fixedToday: Int
    /** the day of every fix, oldest first */
    private val fixes: List<Long>
    val fixedWeek: Int
    init {
        val m = LinkedHashMap<String, Mistake>()
        val fixed = ArrayList<Long>()
        practice.forEach { s ->
            s.tries.forEach { t ->
                // a mistake is fixed on the same question with other numbers too
                val key = itemBase(t.item)
                if (t.result == "ok") {
                    val was = m[key]
                    if (t.twin && was != null && !was.fixed) { m[key] = was.copy(fixed = true); fixed += s.day }
                } else {
                    val was = m.remove(key)
                    m[key] = Mistake(t.item, t.mine ?: was?.mine, t.lesson ?: was?.lesson, s.day, false)
                }
            }
        }
        mistakes = m.values.reversed()
        fixes = fixed
        fixedToday = fixed.count { it == today }
        fixedWeek = fixed.count { it >= weekStart }
    }
    val open = mistakes.filter { !it.fixed }

    /** stations finished at least once */
    val stations: Set<String> = sessions.filter { it.kind != "left" }.mapNotNullTo(HashSet()) { it.sid }
    /** stations opened at least once: they never lock again */
    val opened: Set<String> = sessions.mapNotNullTo(HashSet()) { it.sid }
    /** stations finished other than by skipping them with a test-out */
    val worked: Set<String> = sessions.filter { it.kind != "left" && it.kind != "testout" }.mapNotNullTo(HashSet()) { it.sid }
    /** every finished run of a station or a test: % of its own questions right on the first attempt and without a hint; null = it had none */
    private val runs: Map<String, List<Pair<String, Int?>>>
    init {
        val r = HashMap<String, MutableList<Pair<String, Int?>>>()
        val part = HashMap<String, List<Try>>()
        sessions.forEach { s ->
            val sid = s.sid ?: return@forEach
            if (s.kind == "left") { part[sid] = part[sid].orEmpty() + s.tries; return@forEach }
            // a station goes on from where it was left; a test starts again
            val own = (part.remove(sid).orEmpty().takeIf { s.kind == "station" }.orEmpty() + s.tries).filter { !it.twin }
            r.getOrPut(sid) { ArrayList() } += s.kind to if (own.isEmpty()) null else share(own.count { it.first && !it.hinted }, own.size)
        }
        runs = r
    }
    /** the best % in the tests of a station, null = none handed in */
    fun bestScore(sid: String): Int? = runs[sid]?.filter { it.first in TESTS }?.mapNotNull { it.second }?.maxOrNull()
    /** the station of [kind] is done and opens the next one: a test needs its pass mark, the rest only needs to be finished */
    fun passed(sid: String, kind: String): Boolean = passMark(kind).let { need -> if (need == null || runs[sid]?.any { it.first == "testout" } == true) sid in stations else (bestScore(sid) ?: 0) >= need }
    /** 0..3 stars, the best run counts; null = the station has none (a game has medals; a review and a fix round have no mark) */
    fun stars(sid: String, kind: String): Int? = if (kind !in STARRED) null else if (!passed(sid, kind)) 0 else (runs[sid].orEmpty().maxOfOrNull { it.second ?: 0 } ?: 0).let { starsOf(it) }
    /** the answers of a station closed before its end, since it was last finished: it goes on from there */
    fun unfinished(sid: String): List<Try> =
        sessions.drop(sessions.indexOfLast { it.sid == sid && it.kind != "left" } + 1).filter { it.sid == sid && it.kind == "left" }.flatMap { it.tries }
    /** the answers of a station's last full run, with the parts it was left in */
    fun answers(sid: String): List<Try> {
        val i = sessions.indexOfLast { it.sid == sid && it.kind != "left" }
        if (i < 0) return emptyList()
        if (sessions[i].kind != "station") return sessions[i].tries
        val from = sessions.subList(0, i).indexOfLast { it.sid == sid && it.kind != "left" } + 1
        return sessions.subList(from, i).filter { it.sid == sid }.flatMap { it.tries } + sessions[i].tries
    }
    /** the most points in a game */
    fun best(game: String): Int = sessions.filter { it.kind == "game" && it.item == game }.maxOfOrNull { it.score ?: 0 } ?: 0
    /** the full mock exams, oldest first */
    val exams = sessions.filter { it.kind == "exam" && it.item == "full" }
    fun countToday(vararg kinds: String) = sessions.count { it.day == today && it.kind in kinds }
    fun minutesToday(kind: String) = sessions.filter { it.day == today && it.kind == kind }.sumOf { it.minutes }

    private val byLesson: Map<String, List<Pair<Long, Try>>> =
        practice.flatMap { s -> s.tries.mapNotNull { t -> t.lesson?.let { Triple(it, s.day, t) } } }.groupBy({ it.first }, { it.second to it.third })

    /** mastery of a lesson, 0..3 (EM.MASTERY); 4 needs a real unit test */
    fun mastery(lesson: String): Int {
        val all = byLesson[lesson] ?: return 0
        val own = all.filter { !it.second.hinted && it.second.result != "help" }
        val last = own.takeLast(WINDOW)
        if (last.size < WINDOW) return 1
        val right = last.count { it.second.result == "ok" }.toDouble() / WINDOW
        val days = own.filter { it.second.first }.mapTo(HashSet()) { it.first }.size
        return if (right >= .85 && days >= 2) 3 else if (right >= .70) 2 else 1
    }

    /** % right in the last independent tries of a lesson (0 with none) */
    fun recent(lesson: String): Int {
        val own = byLesson[lesson].orEmpty().filter { !it.second.hinted && it.second.result != "help" }.takeLast(WINDOW)
        return share(own.count { it.second.result == "ok" }, own.size)
    }

    /** when each practised lesson comes back (the site's «How review works»): the soonest first */
    val schedule: List<Due> = byLesson.map { (lesson, all) ->
        var step = 0; var due = 0L
        all.groupBy({ it.first }, { it.second }).entries.sortedBy { it.key }.forEach { (d, ts) ->
            val right = ts.count { it.result == "ok" && !it.hinted } >= .7 * ts.size
            if (!right) { step = 0; due = d + 1 }
            else if (step == 0 || d >= due) { step++; due = d + GAPS[minOf(step, GAPS.size) - 1] }  // practising early changes nothing
        }
        Due(lesson, step, due, all.withIndex().groupBy { itemBase(it.value.second.item) }.values.sortedBy { it.last().index }.map { it.last().value.second.item })
    }.sortedBy { it.due }
    val due = schedule.filter { it.due <= today }

    /** progress of each achievement of the site: how much of what, and the day it was earned */
    internal fun achieved(id: String, unit1: List<Int>): Triple<Int, Int, Long?>? = when (id) {
        "a1" -> Triple(minOf(fixes.size, 50), 50, fixes.getOrNull(49))
        "a2" -> Triple(0, 1, null)  // "mastered" needs a real unit test, see the spec
        "a3" -> Triple(minOf(longest, 7), 7, fullWeek)
        "a4" -> sessions.filter { it.kind == "focus" }.groupBy { it.day }.mapValues { e -> e.value.sumOf { it.minutes } }
            .let { m -> Triple(minOf(m.values.maxOrNull() ?: 0, 60), 60, m.filterValues { it >= 60 }.keys.minOrNull()) }
        "a5" -> Triple(unit1.count { it >= 4 }, unit1.size, null)
        "a6" -> sessions.filter { it.kind == "review" }.flatMap { s -> s.tries.map { s.day } }.let { Triple(minOf(it.size, 20), 20, it.getOrNull(19)) }
        "a7" -> Triple(minOf(exams.size, 1), 1, exams.firstOrNull()?.day)
        "a8" -> {
            var n = 0; var best = 0; var at: Long? = null
            practice.forEach { s -> s.tries.forEach { t -> n = if (t.first) n + 1 else 0; best = maxOf(best, n); if (n == 10 && at == null) at = s.day } }
            Triple(minOf(best, 10), 10, at)
        }
        else -> null
    }

    companion object {
        /** the shop's streak shield */
        const val SHIELD = "shield"
        const val SHIELDS = 3
        /** days until a skill returns: 1, 3, 7, 21, then longer */
        private val GAPS = listOf(1, 3, 7, 21, 42)
        const val GEMS_DAY = 40
        const val GEMS_WEEK = 120
        private const val WINDOW = 6
        /* the path's rules (owner decision 2026-12-22, specs/product-requirements.md) */
        /** the % that passes a test of the path and opens the next station; null = finishing is enough */
        fun passMark(kind: String): Int? = when (kind) { "QUIZ" -> 60; "UNIT_TEST" -> 70; else -> null }
        /** the stars of a finished station: 90 % three, 70 % two, else one */
        fun starsOf(pct: Int) = if (pct >= 90) 3 else if (pct >= 70) 2 else 1
        /** stations with stars */
        private val STARRED = setOf("LEARN", "PRACTICE", "CHALLENGE", "QUIZ", "UNIT_TEST")
        /** they never hold the path back */
        val OPTIONAL = setOf("GAME", "CHALLENGE")
        private val TESTS = setOf("quiz", "unit", "testout")
        private val STUDY = setOf("station", "quiz", "unit", "testout", "review", "fix", "exam", "draft")

        /** the total XP at which level [n] starts (provisional, see the spec) */
        fun xpAt(n: Int) = 15 * (n - 1) * (n + 6)
        fun levelOf(xp: Int): Int { var n = 1; while (xp >= xpAt(n + 1)) n++; return n }
        /** 0 = Saturday … 6 = Friday (1970-01-01 was a Thursday) */
        fun weekday(day: Long): Int = (day + 5).mod(7L).toInt()
        fun share(a: Int, of: Int) = if (of == 0) 0 else (a * 100.0 / of).roundToInt()

        /** year, month (1..12), day of month (Howard Hinnant's civil_from_days) */
        fun civil(day: Long): Triple<Int, Int, Int> {
            val z = day + 719468
            val era = z.floorDiv(146097L)
            val doe = z - era * 146097
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val m = (if (mp < 10) mp + 3 else mp - 9).toInt()
            return Triple((yoe + era * 400 + if (m <= 2) 1 else 0).toInt(), m, (doy - (153 * mp + 2) / 5 + 1).toInt())
        }
    }
}

/* ═══════════ the demo tree with the student's numbers put in ═══════════ */

@Suppress("UNCHECKED_CAST")
private fun J.map(): Map<String, Any?> = raw as? Map<String, Any?> ?: emptyMap()
private fun ae(ar: String, en: String) = mapOf("ar" to ar, "en" to en)

val MONTHS = listOf(
    "كانون الثاني" to "January", "شباط" to "February", "آذار" to "March", "نيسان" to "April", "أيار" to "May", "حزيران" to "June",
    "تموز" to "July", "آب" to "August", "أيلول" to "September", "تشرين الأول" to "October", "تشرين الثاني" to "November", "كانون الأول" to "December",
)
private val WEEKDAYS = listOf("السبت" to "Sat", "الأحد" to "Sun", "الاثنين" to "Mon", "الثلاثاء" to "Tue", "الأربعاء" to "Wed", "الخميس" to "Thu", "الجمعة" to "Fri")

/** «22 كانون الأول» · "22 Dec" */
fun dateName(day: Long): Pair<String, String> = Progress.civil(day).let { (_, m, d) -> "$d ${MONTHS[m - 1].first}" to "$d ${MONTHS[m - 1].second.take(3)}" }
/** «19 – 25 كانون الأول», or with both months when they differ */
fun rangeName(a: Long, b: Long): Pair<String, String> =
    if (Progress.civil(a).second != Progress.civil(b).second) dateName(a).let { x -> dateName(b).let { y -> "${x.first} – ${y.first}" to "${x.second} – ${y.second}" } }
    else dateName(b).let { y -> Progress.civil(a).third.let { "$it – ${y.first}" to "$it – ${y.second}" } }

/** the next [d]/[m] (1..12) from [today] on */
fun nextDate(today: Long, m: Int, d: Int): Long = (today..today + 370).firstOrNull { Progress.civil(it).let { c -> c.second == m && c.third == d } } ?: today

/** the exam date the student chose (St.examM counts from 0), in the demo student's fields */
internal fun examFields(today: Long, m0: Int, d: Int, unknown: Boolean): Map<String, Any?> {
    val at = nextDate(today, m0 + 1, d)
    val y = Progress.civil(at).first
    val (ar, en) = dateName(at); val w = WEEKDAYS[Progress.weekday(at)]
    return mapOf("examDays" to (at - today).toInt(), "examDate" to if (unknown) ae("$ar $y (تقديري)", "$en $y (estimate)") else ae("${w.first} $ar $y", "${w.second} $en $y"))
}

/** the site's achievements with the student's own progress; one about the Grade 9 fractions unit is left out for the Baccalaureate */
internal fun liveAchievements(demo: J, stage: String, pr: Progress): List<J> {
    val n = if (stage == "g9") demo["curriculum"]["g9"][0]["units"][0]["lessons"].size else 0
    val unit1 = List(n) { pr.mastery("alg-1-${it + 1}") }
    return demo["achievements"].list.filter { (stage == "bac" || !it["bac"].bool) && !(stage == "bac" && it["id"].str == "a5") }.map { a ->
        val (have, of, day) = pr.achieved(a["id"].str, unit1) ?: return@map a
        J.of(a.map() - "done" - "date" + mapOf("p" to listOf(have, of), "done" to (have >= of)) + if (day == null) emptyMap() else mapOf("date" to dateName(day).let { ae(it.first, it.second) }))
    }
}

/** the units on the skill map, in the order of its art */
private val MAP_UNITS = mapOf(
    "g9" to listOf("alg" to 1, "alg" to 2, "alg" to 3, "geo" to 1),
    "bac" to listOf(1, 2, 3, 5, 7, 11).map { (if (it <= 7) "p1" else "p2") to it },
)

/** the sections whose lesson is not simply the one with their number: the path skips lessons 4 to 6 of the limits unit and goes to continuity */
private val SECTION_LESSON = mapOf("bac" to mapOf(3 to 7))

/** the curriculum lesson a station of the path belongs to: the path's unit, the station's section */
fun lessonOf(demo: J, stage: String, sid: String?): String? {
    if (sid == null) return null
    val path = demo["path"][stage]
    val si = path["sections"].list.indexOfFirst { s -> s["stations"].list.any { it["id"].str == sid } }
    if (si < 0) return null
    val n = path["unit"]["n"].int
    val b = demo["curriculum"][stage].list.firstOrNull { b -> b["units"].list.any { it["n"].int == n } } ?: return null
    return "${b["id"].str}-$n-${SECTION_LESSON[stage]?.get(si) ?: (si + 1)}"
}

/** the top-level entries of the data tree that come from the student's log; the rest stays demo data */
fun liveData(demo: J, by: Map<String, Progress>): Map<String, J> {
    val students = LinkedHashMap(demo["students"].map())
    val curriculum = LinkedHashMap(demo["curriculum"].map())
    val path = LinkedHashMap(demo["path"].map())
    val skills = LinkedHashMap(demo["skills"].map())
    val quests = LinkedHashMap(demo["quests"].map())
    val mistakes = LinkedHashMap(demo["mistakes"].map())
    val minutes = LinkedHashMap(demo["week"]["minutes"].map())
    by.forEach { (stage, pr) ->
        val books = liveBooks(demo["curriculum"][stage], pr)
        val levels = books.flatMap { b -> b["units"].list.flatMap { u -> u["lessons"].list.map { it[2].int } } }
        curriculum[stage] = books.map { it.raw }
        val units = books.flatMap { it["units"].list }
        val before = Progress(pr.sessions.filter { it.day < pr.weekStart }, pr.weekStart - 1)
        val unitsBefore = liveBooks(demo["curriculum"][stage], before).flatMap { it["units"].list }
        fun firm(us: List<J>) = us.sumOf { u -> u["lessons"].list.count { it[2].int >= 3 } }
        val ready = readiness(units)
        students[stage] = demo["students"][stage].map() + mapOf(
            "xp" to pr.xp, "xpTo" to pr.nextXp, "level" to pr.level, "streak" to pr.streak, "longest" to pr.longest, "days" to pr.studyDays.size,
            "rhythm" to listOf(minOf(pr.weekDays, 5), 5), "accuracy" to pr.accuracy, "firstTry" to pr.firstTry, "shields" to pr.shields,
            "readiness" to ready, "readinessDelta" to ready - readiness(unitsBefore),
            "weekFirm" to (firm(units) - firm(unitsBefore)).coerceAtLeast(0),
            "skills" to mapOf(
                "mastered" to levels.count { it == 4 }, "proficient" to levels.count { it == 3 }, "familiar" to levels.count { it == 2 },
                "started" to levels.count { it == 1 }, "none" to levels.count { it == 0 },
            ),
        )
        path[stage] = livePath(demo["path"][stage], pr)
        skills[stage] = MAP_UNITS.getValue(stage).mapNotNull { (book, n) ->
            val u = books.firstOrNull { it["id"].str == book }?.get("units")?.list?.firstOrNull { it["n"].int == n } ?: return@mapNotNull null
            val ls = u["lessons"].list
            mapOf(
                "u" to ae(u["ar"].str, u["en"].str), "w" to u["w"].int, "s" to ls.map { it[2].int },
                "names" to ls.map { ae(it[0].str, it[1].str) }, "recent" to ls.indices.map { pr.recent("$book-$n-${it + 1}") },
            )
        }
        // a quest with nothing to do today (no open mistake, no due skill) does not block the others, once something was studied
        val studied = pr.countToday("station", "quiz", "unit", "draft", "review", "fix") > 0
        val rewarded = pr.sessions.any { it.kind == "quests" && it.day == pr.today }
        val tasks = demo["quests"][stage].list.map { q ->
            val of = q["of"].int
            val done = when (q["icon"].str) {
                "check" -> pr.countToday("station", "quiz", "unit", "draft")
                "wrench" -> pr.fixedToday
                "refresh" -> pr.countToday("review")
                else -> if (pr.minutesToday("focus") >= 25) 1 else 0
            }
            val idle = studied && done < of && when (q["icon"].str) { "wrench" -> pr.open.isEmpty(); "refresh" -> pr.due.isEmpty(); else -> false }
            q.map() + mapOf("done" to if (idle || rewarded) of else minOf(done, of), "idle" to idle)
        }
        quests[stage] = tasks
        students[stage] = students[stage] as Map<*, *> + mapOf("dailyDone" to tasks.count { it["done"] as Int >= (it["of"] as Number).toInt() }, "dailyGoal" to tasks.size)
        mistakes[stage] = pr.mistakes.map { m ->
            mapOf("id" to m.item, "item" to m.item, "mine" to m.mine, "fixed" to m.fixed, "lesson" to m.lesson, "when" to ago(pr.today - m.day), "skill" to lessonName(demo["curriculum"][stage], m.lesson))
        }
        minutes[stage] = pr.week
    }
    val today = by.values.first().today
    return mapOf(
        "students" to J.of(students), "curriculum" to J.of(curriculum), "path" to J.of(path), "skills" to J.of(skills), "quests" to J.of(quests),
        "mistakes" to J.of(mistakes), "week" to J.of(demo["week"].map() + mapOf("today" to Progress.weekday(today), "minutes" to minutes)),
    )
}

private fun liveBooks(books: J, pr: Progress): List<J> = books.list.map { b ->
    J.of(b.map() + ("units" to b["units"].list.map { u ->
        val ls = u["lessons"].list.mapIndexed { i, l -> listOf(l[0].str, l[1].str, pr.mastery("${b["id"].str}-${u["n"].int}-${i + 1}")) }
        u.map() + mapOf("lessons" to ls, "p" to if (ls.isEmpty()) 0.0 else ls.count { it[2] as Int >= 3 }.toDouble() / ls.size)
    }))
}

private fun readiness(units: List<J>): Int {
    val w = units.sumOf { it["w"].dbl }
    return if (w == 0.0) 0 else (units.sumOf { it["w"].dbl * it["p"].dbl } / w * 100).roundToInt()
}

/** the questions of a station (PlyProgressTest checks it against the player's stations) */
const val STATION_QUESTIONS = 4
/** the questions of the station (kind, id): the player sets it, because a station of the question bank asks more */
var stationQuestions: (String, String) -> Int = { _, _ -> STATION_QUESTIONS }

/** the station the student is on, null = the whole path is done */
internal fun nextStation(pr: Progress, stage: String): J? =
    J.of(livePath(D.root["path"][stage], pr))["sections"].list.flatMap { it["stations"].list }.firstOrNull { it["state"].str == "CURRENT" && it["kind"].str != "MILESTONE" }

private fun livePath(path: J, pr: Progress): Map<String, Any?> {
    val all = path["sections"].list.flatMap { it["stations"].list }
    fun done(s: J) = pr.passed(s["id"].str, s["kind"].str) || (s["kind"].str == "FIX" && pr.open.isEmpty())
    // only what comes after the last station worked on can hold the student back: what an older rule opened stays open
    val reached = all.indexOfLast { it["id"].str in pr.worked }.coerceAtLeast(0)
    /** the station that must be passed to go on */
    val gate = (reached..all.lastIndex).firstOrNull { !done(all[it]) && all[it]["kind"].str !in Progress.OPTIONAL } ?: all.size
    // the last station stays current when everything is done: there is no next unit on the path yet
    val cur = (reached..minOf(gate, all.lastIndex)).firstOrNull { !done(all[it]) } ?: all.indices.firstOrNull { !done(all[it]) } ?: all.lastIndex
    val at = all.withIndex().associate { (i, s) -> s["id"].str to i }
    return path.map() + ("sections" to path["sections"].list.map { sec ->
        sec.map() + ("stations" to sec["stations"].list.map { s ->
            val id = s["id"].str
            val i = at.getValue(id); val kind = s["kind"].str
            val state = when { i == cur -> "CURRENT"; done(s) -> "COMPLETED"; i <= gate || id in pr.opened -> "AVAILABLE"; else -> "LOCKED" }
            val m = LinkedHashMap(s.map())
            listOf("progress", "score", "gain").forEach { m.remove(it) }
            m["state"] = state
            // a station closed before its end: how much of it is answered
            if (s["kind"].str in listOf("LEARN", "PRACTICE", "CHALLENGE")) pr.unfinished(id).filter { !it.twin }.takeIf { it.isNotEmpty() }?.let { m["progress"] = minOf(1.0, it.size.toDouble() / stationQuestions(kind, id)) }
            if (s["kind"].str == "FIX") m["count"] = pr.open.size
            pr.answers(id).takeIf { it.isNotEmpty() }?.let { l ->
                val ok = l.count { it.result == "ok" }
                m["right"] = "$ok/${l.size}"; m["first"] = l.count { it.first }; m["wrong"] = l.size - ok
                if (s["kind"].str == "QUIZ" || s["kind"].str == "UNIT_TEST") m["score"] = "$ok/${l.size}"
            }
            pr.stars(id, kind)?.takeIf { it > 0 || (state != "LOCKED" && id in pr.stations) }?.let { m["stars"] = it }
            // a test handed in below its pass mark: what it still needs
            if (state != "LOCKED" && !done(s)) pr.bestScore(id)?.let { m["best"] = it; m["need"] = Progress.passMark(kind) }
            if (state == "LOCKED" && gate < all.size && i > gate) Progress.passMark(all[gate]["kind"].str)?.let { n ->
                m["why"] = ae("تُفتح عندما تنجح في «${all[gate]["ar"].str}» بنسبة $n% أو أكثر.", "Opens when you score $n% or more in “${all[gate]["en"].str}”.")
            }
            m
        })
    })
}

/** the name of a lesson of [stage] (a bilingual node) */
fun lessonName(stage: String, key: String?): J = J.of(lessonName(D.root["curriculum"][stage], key))

private fun lessonName(books: J, key: String?): Map<String, String> {
    val (b, u, n) = key?.split("-")?.takeIf { it.size == 3 } ?: return ae("سؤال من تدريبك", "From your practice")
    val l = books.list.firstOrNull { it["id"].str == b }?.get("units")?.list?.firstOrNull { it["n"].str == u }?.get("lessons")?.get((n.toIntOrNull() ?: 0) - 1)
    return if (l == null || l.isNull) ae("سؤال من تدريبك", "From your practice") else ae(l[0].str, l[1].str)
}

/** how long ago, for lists (a bilingual node) */
fun ago(d: Long): Map<String, String> = when {
    d <= 0 -> ae("اليوم", "Today"); d == 1L -> ae("أمس", "Yesterday"); d == 2L -> ae("قبل يومين", "2 days ago")
    d <= 10 -> ae("قبل $d أيام", "$d days ago"); else -> ae("قبل $d يومًا", "$d days ago")
}
