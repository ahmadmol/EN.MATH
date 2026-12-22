package com.ahmadmol.enmath.l3.sec.learn

import com.ahmadmol.enmath.l3.ex.registerEx
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderLearn {
    @Test fun render() {
        installMath(); registerLearn(); L3Render.renderSections("learn")
        if (System.getProperty("l3states") != null) {
            // the non-default states (no site reference: checked by eye)
            for ((id, st) in listOf("cur" to "empty", "cur" to "error", "cur" to "loading", "search" to "empty", "saved" to "empty", "files" to "offline", "files" to "error"))
                L3Render.render(id, "g9", state = st)
            L3Render.render("unit", "g9", state = "soon", p = mapOf("b" to 0, "u" to 5))
            L3Render.render("search", "bac", state = "q", p = mapOf("q" to "نهاية"))
        }
    }
}

class RenderDrafts {
    /** the draft bank (test builds only, no site reference): checked by eye under build/renders */
    @Test fun render() {
        installMath(); registerLearn()
        com.ahmadmol.enmath.l3.core.EM.drafts = true
        try {
            L3Render.render("unit", "g9", p = mapOf("b" to 0, "u" to 0), file = java.io.File(L3Render.out, "draft-unit__g9.png"))
            L3Render.render("draft-lesson", "g9", p = mapOf("id" to "G9-A-U01-L01"), file = java.io.File(L3Render.out, "draft-lesson-1__g9.png"))
            L3Render.render("draft-lesson", "g9", p = mapOf("id" to "G9-A-U05-L02"), file = java.io.File(L3Render.out, "draft-lesson-2__g9.png"))
        } finally { com.ahmadmol.enmath.l3.core.EM.drafts = false }
    }
}
