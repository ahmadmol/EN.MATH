package com.ahmadmol.enmath.l3.sec.me

import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderMe {
    @Test fun render() {
        installMath(); registerMe(); L3Render.renderSections("me")
        // the demo states (frame.html &state=…) and the Me hub's other segments
        val only = System.getProperty("l3.only")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
        fun on(id: String) = only == null || id in only
        if (on("me")) L3Render.render("me", "g9", state = "loading")
        if (on("privacy")) L3Render.render("privacy", "g9", state = "success")
        if (on("me")) for (seg in listOf("plan", "ach")) for (stage in listOf("g9", "bac")) {
            EM.st.extra["meSeg"] = seg
            L3Render.render("me", stage, file = L3Render.out.resolve("me__${stage}__seg-$seg.png"))
        }
        EM.st.extra["meSeg"] = "progress"
    }
}
