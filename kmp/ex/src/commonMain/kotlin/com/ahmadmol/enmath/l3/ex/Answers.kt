package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.l3.core.J

/**
 * The student's wrong answer in a form that can be saved and shown again (specs/progress-persistence.md):
 * "opt:2" the option picked, "tex:…" what was typed. It holds no text, so it follows the app's language.
 */
object Answers {
    /** an answer to show: maths ([tex]) or words ([text], a bilingual node) */
    class Ans(val tex: String? = null, val text: J? = null)

    /** the answer now on screen, null for the types whose answer has no short form (a table, an order, a drawing …) */
    fun of(q: J, s: QSt): String? = when (q["type"].str) {
        "choice", "strategy" -> (s.value as? Int)?.let { "opt:$it" }
        "tf" -> ((s.value as? List<*>)?.firstOrNull() as? Int)?.let { "opt:$it" }
        "input" -> s.fieldOrNull?.takeIf { !it.empty }?.let { "tex:" + it.tex() }
        else -> null
    }

    fun mine(q: J, saved: String?): Ans? {
        if (saved == null) return null
        if (saved.startsWith("tex:")) return Ans(tex = saved.drop(4))
        val i = saved.removePrefix("opt:").toIntOrNull() ?: return null
        return if (q["type"].str == "tf") trueFalse(i == 1) else opt(q["opts"][i])
    }

    fun right(q: J): Ans? = when (q["type"].str) {
        "choice", "strategy" -> q["opts"].list.firstOrNull { it["ok"].bool }?.let(::opt)
        "tf" -> trueFalse(q["answer"].bool)
        "input" -> (q["show"].strOrNull ?: q["accept"][0].strOrNull)?.let { Ans(tex = it) }
        else -> null
    }

    /** what the wrong answer means */
    fun why(q: J, saved: String?): J {
        val o = saved?.removePrefix("opt:")?.toIntOrNull()?.takeIf { q["type"].str != "tf" }?.let { q["opts"][it]["why"] }
        return listOfNotNull(o, q["whyBad"], q["whyTf"], q["whyReason"], q["whyLine"], q["okWhy"]).firstOrNull { !it.isNull } ?: J.NULL
    }

    private fun opt(o: J): Ans? = o["m"].strOrNull?.let { Ans(tex = it) } ?: o["t"].takeUnless { it.isNull }?.let { Ans(text = it) }
    private fun trueFalse(v: Boolean) = Ans(text = if (v) Items.ar("صح", "True") else Items.ar("خطأ", "False"))
}
