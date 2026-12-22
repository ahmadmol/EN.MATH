package com.ahmadmol.enmath.l3.core

/*
 * The reminder of the day (specs/reminders.md). It is decided when the alarm rings, from what is saved, so it works with the app
 * closed: at most one a day, none after a day's work is done, none at night, and it goes quiet when the student stays away.
 */

class Note(val kind: String, val title: String, val text: String)

/** the hours a reminder may arrive in: minutes from midnight */
val REMIND_FROM = 8 * 60
val REMIND_TO = 21 * 60 + 30
/** a phone may hold an alarm back; later than this it is dropped */
private const val TOO_LATE = 22 * 60

/** "17:30" → minutes from midnight, within the hours a reminder may arrive in */
fun remindMinute(at: String): Int {
    val (h, m) = at.split(':').map { it.toIntOrNull() ?: 0 }.let { (it.getOrNull(0) ?: 0) to (it.getOrNull(1) ?: 0) }
    return (h * 60 + m).coerceIn(REMIND_FROM, REMIND_TO)
}

/** days without study before each comeback note; after the last one the app stays quiet until the student returns */
private val AWAY = listOf(1, 3, 7)

/** the note for [day] at [minute], null = say nothing */
fun noteFor(saved: Saved, log: List<Session>, day: Long, minute: Int): Note? {
    if (!saved.remind || !saved.onboarded || minute !in REMIND_FROM until TOO_LATE) return null
    val t = { ar: String, en: String -> if (saved.lang == "ar") ar else en }
    if (isBirthday(saved.prefs["birth"], day)) return birthdayNote(saved.name, t)
    val last = log.filter { it.isStudy }.maxOfOrNull { it.day } ?: return null
    if (last >= day) return null
    val days = studyDaysOf(saved.prefs, saved.stage)
    fun study(d: Long) = days[Progress.weekday(d)]
    if (!study(day)) return null
    val pr = Progress(log.filter { it.stage == saved.stage }, day)
    val next = nextStation(pr, saved.stage)
    val away = (day - last - 1).toInt()
    if (away == 0) return dailyNote(saved.stage, pr, next, examFields(day, saved.examMonth, saved.examDay, saved.examUnknown)["examDays"] as? Int, t)
    // one note per step of [AWAY], on the first study day that reaches it
    val step = AWAY.lastOrNull { away >= it } ?: return null
    if ((last + 1 + step until day).any { study(it) }) return null
    val name = next?.let { "«${t(it["ar"].str, it["en"].str)}»" }
    return when (step) {
        1 -> Note("away1", t("نكمل من حيث توقفت؟", "Pick up where you left off?"), if (name != null) t("$name جاهزة، وخمس دقائق تكفي للبداية.", "$name is ready, and five minutes is enough to start.") else t("خمس دقائق تكفي للبداية.", "Five minutes is enough to start."))
        3 -> Note("away3", t("مراجعة قصيرة تعيدك إلى الجو", "A short review gets you back in"), t("ما تعلمته محفوظ. ابدأ بخمس دقائق مراجعة.", "What you learned is saved. Start with a five-minute review."))
        else -> Note("away7", t("مكانك على المسار محفوظ", "Your place on the path is saved"), t("تقدّمك كما تركته. لن نرسل تذكيرًا آخر حتى تعود.", "Your progress is as you left it. No more reminders until you are back."))
    }
}

/** the note of an ordinary study day */
fun dailyNote(stage: String, pr: Progress, next: J?, examDays: Int?, t: (String, String) -> String): Note {
    val station = next?.let { s -> "«${t(s["ar"].str, s["en"].str)}»" + (s["min"].int.takeIf { it > 0 }?.let { " · " + t(count(it, "دقيقة", "دقيقتان", "دقائق", "دقيقة"), "$it min") } ?: "") }
    val streak = if (stage == "g9" && pr.streak >= 2) " " + t("سلسلتك ${count(pr.streak, "يوم", "يومان", "أيام", "يومًا")}.", "Your streak is ${pr.streak} days.") else ""
    return Note(
        "daily",
        if (stage == "bac" && examDays != null) t("بقي ${count(examDays, "يوم واحد", "يومان", "أيام", "يومًا")} حتى الامتحان", "$examDays days to the exam") else t("محطتك التالية تنتظرك", "Your next station is waiting"),
        (if (station != null) "$station." else t("مراجعة قصيرة اليوم؟", "A short review today?")) + streak,
    )
}

private fun birthdayNote(name: String?, t: (String, String) -> String) = Note(
    "birthday", name?.takeIf { it.isNotBlank() }.let { if (it == null) t("عيد ميلاد سعيد!", "Happy birthday!") else t("عيد ميلاد سعيد يا $it!", "Happy birthday, $it!") },
    t("نتمنى لك سنة جميلة. اليوم يومك، والمسار ينتظرك متى شئت.", "Have a lovely year. Today is yours; the path will wait."),
)

/** an activity counts as studying: a purchase or the day's reward does not */
val Session.isStudy get() = kind != "buy" && kind != "quests"

/** the study days of a week, Saturday first */
internal fun studyDaysOf(prefs: Map<String, String>, stage: String): List<Boolean> =
    (prefs["days:$stage"]?.takeIf { it.length == 7 } ?: if (stage == "bac") "1111010" else "1111110").map { it == '1' }

/* ── the birthday: day and month only, "M-D" ── */

fun isBirthday(birth: String?, day: Long): Boolean {
    val (m, d) = birthOf(birth) ?: return false
    val (y, m1, d1) = Progress.civil(day)
    val leap = y % 4 == 0 && (y % 100 != 0 || y % 400 == 0)
    return m == m1 && (if (m == 2 && d == 29 && !leap) 28 else d) == d1
}
fun birthOf(birth: String?): Pair<Int, Int>? = birth?.split('-')?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 2 && it[0] in 1..12 && it[1] in 1..daysIn(it[0]) }?.let { it[0] to it[1] }
fun daysIn(month: Int) = when (month) { 2 -> 29; 4, 6, 9, 11 -> 30; else -> 31 }
