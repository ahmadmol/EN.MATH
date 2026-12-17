package com.ahmadmol.enmath.l3.sec.entry

import com.ahmadmol.enmath.l3.ex.registerEx
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderEntry {
    @Test fun render() { installMath(); registerEntry(); L3Render.renderSections("entry") }
}
