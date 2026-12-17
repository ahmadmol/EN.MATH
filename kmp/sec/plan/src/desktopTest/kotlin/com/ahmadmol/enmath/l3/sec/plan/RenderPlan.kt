package com.ahmadmol.enmath.l3.sec.plan

import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderPlan {
    @Test fun render() {
        installMath(); registerPlan(); L3Render.renderSections("plan")
        // the demo states the prototype offers (frame.html &state=…)
        val only = System.getProperty("l3.only")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
        fun st(id: String, stage: String, state: String) { if (only == null || id in only) L3Render.render(id, stage, state = state) }
        st("plan", "g9", "empty"); st("plan", "g9", "loading")
        st("focus-run", "g9", "paused"); st("focus-run", "bac", "paused")
    }
}
