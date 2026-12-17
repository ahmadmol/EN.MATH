package com.ahmadmol.enmath.l3.sec.system

import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

/** the non-default states (visual QA against build/ref/<id>__<stage>__<state>.png) */
class RenderSystemStates {
    @Test fun render() {
        installMath(); registerSystem()
        L3Render.render("sys-update", "g9", state = "success")
    }
}
