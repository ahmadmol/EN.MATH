package com.ahmadmol.enmath.l3.core

/*
 * The week's plan of a student with a log (specs/progress-persistence.md): what was done on the days behind, what comes next on
 * the path today, and one station on each study day ahead. Nothing is stored: it follows the log and the chosen study days.
 */

/** a line of the plan; [go] + [p] = the screen that does it */
class PlanTask(val icon: String, val title: Pair<String, String>, val min: Int, val ok: Boolean, val go: String = "", val p: P = emptyMap())

/** [missed]: a study day behind us with no activity */
class PlanDay(val day: Long, val done: Boolean = false, val today: Boolean = false, val rest: Boolean = false, val missed: Boolean = false, val items: List<PlanTask> = emptyList())

/** where a station of the path leads (EM.stationTarget) */
fun stationRoute(s: J): Pair<String, P> {
    val id = s["id"].str
    if (s["state"].str == "LOCKED") return "station" to p("id" to id)
    return when (s["kind"].str) {
        "QUIZ" -> "quiz-start" to p("sid" to id); "UNIT_TEST" -> "unit-test" to p("sid" to id)
        "GAME" -> "game-intro" to p("g" to s["game"].str); "MILESTONE" -> "reward" to p("kind" to "milestone")
        "REVIEW" -> "smart-review" to emptyMap(); "FIX" -> "fix-round" to p("sid" to id)
        else -> "lesson" to p("sid" to id)
    }
}

/** what finishing a station of [kind] gives for certain: XP and gems, null = none, or it depends on the answers */
fun stationReward(kind: String): Pair<Int?, Int?> = when (kind) {
    "PRACTICE" -> 10 to 5; "QUIZ" -> null to 10; "UNIT_TEST" -> 50 to 15; "GAME" -> null to 5; "REVIEW", "FIX" -> null to null
    else -> 10 to 10
}

private val KIND_ICON = mapOf("QUIZ" to "clipcheck", "UNIT_TEST" to "clipcheck", "GAME" to "game", "REVIEW" to "refresh", "FIX" to "wrench")

/** Arabic counts of a noun: one, two, 3–10, 11 and more */
fun count(n: Int, one: String, two: String, few: String, many: String): String = when (n) { 1 -> one; 2 -> two; in 3..10 -> "$n $few"; else -> "$n $many" }
fun fixTitle(n: Int) = "إصلاح ${count(n, "خطأ واحد", "خطأين", "أخطاء", "خطأ")}" to if (n == 1) "Fix one mistake" else "Fix $n mistakes"
fun reviewTitle(n: Int) = "مراجعة ${count(n, "مهارة واحدة", "مهارتين", "مهارات", "مهارة")}" to if (n == 1) "Review one skill" else "Review $n skills"

/** [path] = the live path of the stage; [days] = the study days, Saturday first; [goal] = minutes a day */
fun planWeek(pr: Progress, path: J, days: List<Boolean>, goal: Int): List<PlanDay> {
    val all = path["sections"].list.flatMap { it["stations"].list }
    fun station(s: J) = stationRoute(s).let { (go, p) -> PlanTask(KIND_ICON[s["kind"].str] ?: "book", s.ae, s["min"].int, false, go, p) }
    fun done(day: Long): List<PlanTask> = pr.sessions.filter { it.day == day && it.kind != "buy" && it.kind != "quests" }.map { s ->
        val st = s.sid?.let { id -> all.firstOrNull { it["id"].str == id } }
        val (icon, name) = when (s.kind) {
            "quiz" -> "clipcheck" to ("اختبار قصير" to "Quiz"); "unit" -> "clipcheck" to ("اختبار الوحدة" to "Unit test"); "testout" -> "clipcheck" to ("اختبار التخطي" to "Test out")
            "review" -> "refresh" to ("مراجعة ذكية" to "Smart review"); "fix" -> "wrench" to ("جولة الإصلاح" to "Fix round")
            "game" -> "game" to ("لعبة" to "Game"); "hunt" -> "game" to ("صيّاد الأخطاء" to "Error hunter"); "focus" -> "timer" to ("جلسة تركيز" to "Focus session")
            "exam" -> "timer" to ("امتحان تجريبي" to "Mock exam"); "draft" -> "notebook" to ("تدريب على المسودة" to "Draft practice")
            "left" -> "book" to ("تدريب لم يكتمل" to "Unfinished practice"); else -> "book" to ("محطة" to "Station")
        }
        PlanTask(icon, if (st != null && s.kind != "left") st.ae else name, s.minutes, true)
    }.groupBy { it.title }.values.map { g -> PlanTask(g[0].icon, g[0].title, g.sumOf { it.min }, true) }

    val todo = all.filter { it["state"].str in listOf("CURRENT", "AVAILABLE", "LOCKED") && it["kind"].str != "MILESTONE" }.sortedBy { it["state"].str != "CURRENT" }
    val ahead = todo.drop(1).iterator()
    val i0 = Progress.weekday(pr.today)
    return (0..6).map { i ->
        val day = pr.weekStart + i
        when {
            i < i0 -> done(day).let { l -> PlanDay(day, done = l.isNotEmpty(), rest = l.isEmpty() && !days[i], missed = l.isEmpty() && days[i], items = l) }
            i == i0 -> {
                val next = buildList {
                    todo.firstOrNull()?.let { add(station(it)) }
                    if (pr.due.isNotEmpty() && none { it.icon == "refresh" }) add(PlanTask("refresh", reviewTitle(pr.due.size), 5, false, "smart-review"))
                    if (pr.open.isNotEmpty() && none { it.icon == "wrench" }) add(PlanTask("wrench", fixTitle(pr.open.size), 5, false, "fix-round"))
                }
                PlanDay(day, today = true, items = done(day) + next)
            }
            !days[i] -> PlanDay(day, rest = true)
            else -> {
                val n = pr.schedule.count { it.due == day }
                val l = listOfNotNull(if (ahead.hasNext()) station(ahead.next()) else null, if (n > 0) PlanTask("refresh", reviewTitle(n), 5, false, "smart-review") else null)
                PlanDay(day, items = l.ifEmpty { listOf(PlanTask("notebook", "دراسة حرة" to "Free study", goal, false, "focus")) })
            }
        }
    }
}
