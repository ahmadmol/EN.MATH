package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.l3.math.MField
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** an answer of an open test comes back exactly (specs/progress-persistence.md) */
class KeepTest {
    /** the types the quizzes, the unit tests and the exam use (AssessData) */
    private val kept = setOf("choice", "strategy", "tf", "input", "blanks", "order", "match", "finderr", "categorize", "numline", "plot", "table", "multi")

    @Test fun everyAnswerComesBackAsItWas() {
        val seen = mutableSetOf<String>()
        for (stage in listOf("g9", "bac")) for (k in Items.keys(stage)) for (right in listOf(true, false)) {
            val q = Items.get(stage, k); val type = q["type"].str; if (type !in kept) continue
            val a = QSt(q); if (QT[type]?.demo(q, a, right) != true) continue
            val text = Keep.of(q, a); assertTrue(text != null && '\n' !in text, "$stage/$k $text")
            val b = QSt(q); Keep.put(q, b, text)
            assertEquals(text, Keep.of(q, b), "$stage/$k"); assertTrue(b.ready, "$stage/$k ready")
            assertEquals(QT[type]!!.check(q, a).v, QT[type]!!.check(q, b).v, "$stage/$k verdict")
            seen += type
        }
        assertEquals(kept, seen)
    }

    @Test fun aTypedExpressionKeepsItsStructure() {
        val a = MField(); a.set(listOf("3", "frac", "8", "right", "+", "√", "2", "right", "xⁿ", "<", "pow", "2", "right", "|x|"))
        val b = MField(); b.load(a.save())
        assertEquals(a.lin(), b.lin()); assertEquals(a.tex(), b.tex())
        b.press("del"); b.press("7"); assertEquals(a.lin().removeSuffix("|x|") + "7", b.lin())
        MField().let { it.load(""); assertTrue(it.empty) }
    }

    @Test fun textThatNoLongerFitsIsIgnored() {
        val q = Items.get("g9", "choice"); val s = QSt(q)
        Keep.put(q, s, "99"); assertEquals(null, s.value); Keep.put(q, s, "x"); assertTrue(!s.ready)
    }
}
