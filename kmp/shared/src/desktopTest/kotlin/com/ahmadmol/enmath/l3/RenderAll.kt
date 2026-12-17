package com.ahmadmol.enmath.l3

import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

/** renders every registered screen (all sections) */
class RenderAll {
    @Test fun render() { registerAll(); L3Render.renderSections(*EM.SEC.keys.toTypedArray()) }
}
