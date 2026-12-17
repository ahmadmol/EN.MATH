package com.ahmadmol.enmath.l3.sec.system

import com.ahmadmol.enmath.l3.ex.registerEx
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderSystem {
    @Test fun render() { installMath(); registerSystem(); L3Render.renderSections("system") }
}
