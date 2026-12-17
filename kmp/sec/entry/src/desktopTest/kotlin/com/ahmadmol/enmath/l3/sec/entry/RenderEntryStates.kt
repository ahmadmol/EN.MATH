package com.ahmadmol.enmath.l3.sec.entry

import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

/** the non-default states (visual QA against build/ref/<id>__<stage>__<state>.png) */
class RenderEntryStates {
    @Test fun render() {
        installMath(); registerEntry()
        L3Render.render("profile-new", "g9", state = "invalid-name")
        L3Render.render("placement", "g9", state = "success")
        L3Render.render("legacy-import", "g9", state = "error")
        L3Render.render("migrating", "g9", state = "success")
        L3Render.render("migrating", "g9", state = "error")
        L3Render.render("legacy-import", "g9", p = p("step" to 2), file = L3Render.out.resolve("legacy-import__g9__default_p.png"))
    }
}
