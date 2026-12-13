package com.ahmadmol.enmath

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.ahmadmol.enmath.core.design.tokens.DamasceneTokens
import com.ahmadmol.enmath.core.model.StudyStage
import org.junit.Assert.assertTrue
import org.junit.Test

/** Direction B contrast rules (DESIGN_SYSTEM_DRAFT.md): text 4.5:1 on paper and bg; pri, gold, review, outline 3:1 on paper. */
class DamasceneTokensTest {
    private fun ratio(a: Color, b: Color) = (maxOf(a.luminance(), b.luminance()) + .05f) / (minOf(a.luminance(), b.luminance()) + .05f)

    @Test fun everyStageAndThemeMeetsTheContrastRules() {
        for (stage in StudyStage.entries) for (dark in listOf(false, true)) {
            val p = DamasceneTokens.palette(dark, stage)
            for (surface in listOf(p.paper, p.bg)) for (text in listOf(p.ink, p.ink2, p.red, p.ok))
                assertTrue("$stage dark=$dark text", ratio(text, surface) >= 4.5f)
            for (mark in listOf(p.pri, p.gold, p.review, p.outline)) assertTrue("$stage dark=$dark mark", ratio(mark, p.paper) >= 3f)
            assertTrue("$stage dark=$dark on-pri", ratio(p.onPri, p.pri) >= 4.5f)
            assertTrue("$stage dark=$dark completed icon", ratio(p.pri2, p.hl2) >= 4.5f)
            assertTrue("$stage dark=$dark mastered icon", ratio(p.onGold, p.gold) >= 3f)
        }
    }
}
