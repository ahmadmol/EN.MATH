package com.ahmadmol.enmath.l3.sec.tools

import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderTools {
    @Test fun render() {
        installMath(); registerTools()
        L3Render.renderSections("tools")
        // the demo states of the section (-Pl3only filters them too)
        val only = System.getProperty("l3.only")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
        for ((id, state) in listOf("tools" to "disabled", "solver" to "loading", "solver" to "unsupported", "tool-history" to "empty")) {
            if (only == null || id in only) for (stage in listOf("g9", "bac")) L3Render.render(id, stage, state = state)
        }
    }
}
