package com.ahmadmol.enmath.l3.sec.review

import com.ahmadmol.enmath.l3.ex.registerEx
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderReview {
    @Test fun render() {
        installMath(); registerReview(); L3Render.renderSections("review")
        if (System.getProperty("l3states") != null) {
            // the non-default states (no site reference: checked by eye)
            for ((id, st) in listOf("mistakes" to "empty", "mistake" to "success", "smart-review" to "success", "smart-review" to "empty", "error-hunter" to "success"))
                L3Render.render(id, "g9", state = st)
            L3Render.render("smart-review", "bac", state = "go", p = mapOf("go" to 1))
        }
    }
}
