package com.ahmadmol.enmath.l3.sec.assess

import com.ahmadmol.enmath.l3.ex.registerEx
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderAssess {
    @Test fun render() { installMath(); registerAssess(); L3Render.renderSections("assess") }
}
