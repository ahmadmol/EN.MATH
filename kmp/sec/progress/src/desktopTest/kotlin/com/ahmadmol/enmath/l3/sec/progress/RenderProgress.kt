package com.ahmadmol.enmath.l3.sec.progress

import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderProgress {
    @Test fun render() {
        installMath(); registerProgress(); L3Render.renderSections("progress")
        // the states and parameters captured from the prototype (kmp/build/ref)
        val only = System.getProperty("l3.only")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
        fun want(id: String) = only == null || id in only
        if (want("stats")) L3Render.render("stats", "g9", state = "empty")
        if (want("achievements")) L3Render.render("achievements", "g9", state = "empty")
        if (want("achievement")) L3Render.render("achievement", "g9", p = mapOf("id" to "a2"), file = L3Render.out.resolve("achievement__g9__a2.png"))
        // shop before reward: the milestone gives the dawn room for free
        if (want("shop")) for (cat in listOf("room", "badge", "theme", "util")) {
            L3Render.render("shop", "g9", p = mapOf("cat" to cat), file = L3Render.out.resolve("shop__g9__$cat.png"))
        }
        if (want("reward")) {
            L3Render.render("reward", "g9", state = "mastery")
            L3Render.render("reward", "g9", state = "milestone")
            L3Render.render("reward", "bac", state = "milestone")
        }
    }
}
