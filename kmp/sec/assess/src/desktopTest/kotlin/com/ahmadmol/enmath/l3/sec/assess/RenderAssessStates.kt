package com.ahmadmol.enmath.l3.sec.assess

import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

/** the demo states of the assessment screens (-Pl3only filters by id) */
class RenderAssessStates {
    @Test fun states() {
        installMath(); registerAssess()
        val only = System.getProperty("l3.only")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
        val runs = listOf(
            Triple("quiz", "g9", "loading"),
            Triple("unit-result", "g9", "partial"), Triple("unit-result", "bac", "partial"),
            Triple("testout", "g9", "locked"), Triple("testout", "bac", "locked"),
            Triple("exams", "bac", "loading"),
            Triple("exam", "bac", "warn"), Triple("exam", "bac", "expired"), Triple("exam", "bac", "restored"),
            Triple("exam-history", "bac", "empty"),
        )
        for ((id, stage, state) in runs) if (only == null || id in only) L3Render.render(id, stage, state = state)
        if (only == null || "unit-test" in only) {
            L3Render.render("unit-test", "g9", p = p("go" to 1), file = L3Render.out.resolve("unit-test__g9__go.png"))
            L3Render.render("unit-test", "bac", p = p("go" to 1), file = L3Render.out.resolve("unit-test__bac__go.png"))
        }
        if (only == null || "marking-sim" in only) L3Render.render("marking-sim", "bac", p = p("graded" to 1), file = L3Render.out.resolve("marking-sim__bac__graded.png"))
        if (only == null || "exam-intro" in only) L3Render.render("exam-intro", "bac", p = p("part" to 2), file = L3Render.out.resolve("exam-intro__bac__part.png"))
    }
}
