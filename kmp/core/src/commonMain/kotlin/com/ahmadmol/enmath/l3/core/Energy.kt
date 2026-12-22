package com.ahmadmol.enmath.l3.core

/**
 * Game energy, 0..5 (the rules on the site's energy sheet): a finished game spends one, one comes back every 30 minutes, and a
 * review on time fills one. Kept as "<energy>@<minute it was counted>", so it also fills while the app is closed. Without a
 * student's log (desktop renders) it is the site's sample: 4.
 */
object Energy {
    const val MAX = 5
    const val GAP = 30
    private const val KEY = "energy"
    /** minutes since 1970; tests set it */
    var clock: () -> Long = { kotlin.time.Clock.System.now().toEpochMilliseconds() / 60_000 }

    private fun read(): Pair<Int, Long> {
        val (n, at) = EM.st.prefs[KEY]?.split("@")?.takeIf { it.size == 2 } ?: return MAX to clock()
        val t = at.toLongOrNull() ?: return MAX to clock()
        val gone = (clock() - t).coerceAtLeast(0)
        val now = minOf(MAX.toLong(), (n.toIntOrNull() ?: MAX) + gone / GAP).toInt()
        // the time already waited for the next one is kept
        return now to if (now == MAX) clock() else clock() - gone % GAP
    }
    private fun write(n: Int, at: Long) { EM.st.prefs[KEY] = "${n.coerceIn(0, MAX)}@$at" }

    fun now(): Int = if (EM.progress == null) (EM.st.extra[KEY] as? Number)?.toInt() ?: 4 else read().first
    /** minutes until the next one */
    fun next(): Int = if (EM.progress == null) 18 else (GAP - (clock() - read().second)).toInt().coerceIn(1, GAP)
    fun spend() { if (EM.progress == null) EM.st.extra[KEY] = maxOf(0, now() - 1) else read().let { (n, t) -> write(n - 1, t) } }
    fun fill() { if (EM.progress != null) read().let { (n, t) -> write(n + 1, t) } }
}
