package com.ahmadmol.enmath.l3.sec.tools

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3Theme
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.installMath
import kotlin.test.Test
import kotlin.test.assertEquals

/** Looking at the curve in the graph lab must not send the student back to the first step of the study. */
class StudyBackTest {
    private fun at() = EM.cur().kept["study"] as StudyAt

    @Test fun comingBackKeepsTheStep() {
        installMath(); registerTools()
        EM.st.static = true; EM.st.lang = "ar"; EM.st.theme = "light"; EM.st.stage = "bac"
        EM.boot("fn-study", p("view" to studyOf("x^2-4x+3").view!!))
        var ns = 0L
        val sc = ImageComposeScene(786, 1704, Density(2f)) {
            L3Theme { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { val e = EM.cur(); key(e.key) { EM.screens.getValue(e.id).render(e.p, EM.ctx()) } } }
        }
        try {
            fun frames() = repeat(3) { ns += 200_000_000; sc.render(ns) }
            fun next() { for (t in listOf(PointerEventType.Press, PointerEventType.Release)) { ns += 20_000_000; sc.sendPointerEvent(t, Offset(316f, 1624f), timeMillis = ns / 1_000_000); sc.render(ns) }; frames() }
            frames(); next(); assertEquals(1, at().k)
            // the limits ask for a prediction first
            at().ans[1] = 2; frames(); next(); assertEquals(2, at().k)
            EM.go("graph-lab"); frames(); assertEquals("graph-lab", EM.cur().id)
            EM.back(); frames()
            assertEquals("fn-study", EM.cur().id); assertEquals(2, at().k); assertEquals(2, at().seen); assertEquals(2, at().ans[1])
            next(); assertEquals(3, at().k)
            // another function starts at its first step
            EM.go("fn-study", p("view" to studyOf("x^3-3x+1").view!!), replace = true); frames(); assertEquals(0, at().k)
        } finally { sc.close() }
    }
}
