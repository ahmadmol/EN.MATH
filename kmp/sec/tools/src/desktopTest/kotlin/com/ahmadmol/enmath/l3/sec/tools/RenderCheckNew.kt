package com.ahmadmol.enmath.l3.sec.tools

import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import java.io.File
import kotlin.test.Test

/** «Check my work», typed line by line with real taps (no site reference): checked by eye under build/renders */
class RenderCheckNew {
    private val keys = mapOf(
        '1' to (87 to 1498), '2' to (240 to 1498), '3' to (393 to 1498), '5' to (240 to 1390), '6' to (393 to 1390),
        'x' to (393 to 1606), '-' to (546 to 1498), '+' to (546 to 1606), '=' to (68 to 982), '>' to (699 to 1606), // '>' = Add
    )

    @Test fun render() {
        installMath(); registerTools()
        // the field opens with 3(x-2)=2x+5: the first Add takes it as the problem
        for ((name, typed) in listOf(
            "good-so-far" to ">3x-6=2x+5>",
            "solved" to ">3x-6=2x+5>x=11>",
            "sign-slip" to ">3x-6=2x+5>3x-2x=5-6>",
        )) L3Render.render(
            "check-work", "g9", p = mapOf("mode" to "new"), file = File(L3Render.out, "check-new-${name}__g9.png"),
            taps = typed.map { keys.getValue(it) },
        )
    }
}
