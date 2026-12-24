package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.l3.core.J

/**
 * An answer as one line of text, so a test left half way can be saved and opened again (specs/progress-persistence.md).
 * Covers the types the quizzes, the unit tests and the exam use; the others give null and open empty.
 */
object Keep {
    /** the types whose answer can be kept: the only ones a test may use */
    val TYPES = setOf("choice", "strategy", "tf", "input", "blanks", "order", "match", "finderr", "categorize", "numline", "plot", "table", "multi")

    fun of(q: J, s: QSt): String? = when (q["type"].str) {
        "input" -> s.fieldOrNull?.takeIf { !it.empty }?.save()
        // half an answer is kept too: the statement judged, without its reason yet
        "tf" -> (s.scratch["tf"] as? TfUi)?.takeIf { it.a != null || it.r != null }?.let { "${it.a ?: ""},${it.r ?: ""}" }
        "finderr" -> (s.scratch["finderr"] as? FindUi)?.takeIf { it.ln != null || it.fx != null }?.let { "${it.ln ?: ""},${it.fx ?: ""}" }
        "choice", "strategy", "numline" -> s.value?.toString()
        "blanks", "order", "plot" -> (s.value as? List<*>)?.joinToString(",") { it?.toString() ?: "" }
        "match", "categorize", "multi", "table" -> (s.value as? Map<*, *>)?.takeIf { it.isNotEmpty() }?.entries?.joinToString(",") { "${it.key}=${it.value}" }
        else -> null
    }

    /** puts a saved answer back; what no longer fits the question is ignored */
    fun put(q: J, s: QSt, text: String) { try { fill(q, s, text) } catch (e: RuntimeException) { s.reset() } }

    private fun fill(q: J, s: QSt, text: String) {
        fun ints() = text.split(',').map { it.toIntOrNull() }
        fun pairs() = text.split(',').map { it.substringBeforeLast('=') to it.substringAfterLast('=') }
        fun intPairs() = pairs().associate { it.first.toInt() to it.second.toInt() }
        when (q["type"].str) {
            "input" -> { s.field.load(text); s.value = s.field.lin(); s.ready = !s.field.empty }
            "choice", "strategy" -> { val i = text.toInt(); require(i in q["opts"].list.indices); s.value = i; s.ready = true }
            "tf" -> { val (a, r) = ints(); s.ui("tf") { TfUi() }.let { it.a = a; it.r = r }; if (a != null && r != null) { s.value = listOf(a, r); s.ready = true } }
            "finderr" -> { val (l, f) = ints(); s.ui("finderr") { FindUi() }.let { it.ln = l; it.fx = f }; if (l != null && f != null) { s.value = listOf(l, f); s.ready = true } }
            "numline" -> { val x = text.toDouble(); s.ui("numline") { NumUi(x) }.x = x; s.value = x; s.ready = true }
            "blanks" -> { val l = ints(); val u = s.ui("blanks") { BlanksUi(l.size) }; l.forEachIndexed { i, v -> u.slots[i] = v }; s.value = l; s.ready = l.all { it != null } }
            "order" -> { val l = ints().map { it!! }; require(l.size == q["items"].size); s.value = l; s.ready = true }
            "plot" -> { val l = ints().map { it!! }; require(l.size == 2); s.ui("plot") { PlotUi() }.p = l; s.value = l; s.ready = true }
            "match" -> { val m = intPairs(); s.ui("match") { MatchUi() }.pairs.putAll(m); s.value = m; s.ready = m.size == q["left"].size }
            "categorize" -> {
                val m = intPairs(); val n = q["items"].size
                val u = s.ui("categorize") { CatUi(n, q["buckets"].size) }
                m.forEach { (i, b) -> require(i in 0 until n); u.pool.remove(i); u.bins[b].add(i) }
                s.value = u.put(); s.ready = m.size == n
            }
            "multi" -> { val m = intPairs(); s.ui("multi") { MultiUi() }.ans.putAll(m); s.value = m; s.ready = m.size == q["parts"].size }
            "table" -> {
                val m = pairs().toMap(); s.ui("table") { TableUi() }.v.putAll(m); s.value = m
                s.ready = m.size == q["table"]["rows"].list.sumOf { r -> r["cells"].list.count { it.str == "?" } }
            }
        }
    }
}
