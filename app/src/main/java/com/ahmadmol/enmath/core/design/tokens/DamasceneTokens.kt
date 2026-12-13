// Design direction B, "Damascene geometry" (D-023, applied under DESIGN-B-1213).
// Values come from UI_UX_DESIGNER/level_02_research_driven_redesign/prototypes/app/css/dir-b.css.
package com.ahmadmol.enmath.core.design.tokens

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.ahmadmol.enmath.core.model.StudyStage

/** Semantic B tokens. Translucent CSS values (line, hl-2) are flattened over paper so contrast can be measured. */
@Immutable
data class DamascenePalette(
    val dark: Boolean,
    val bg: Color,
    val paper: Color,
    val ink: Color,
    val ink2: Color,
    val line: Color,
    /** Component borders: at least 3:1 on paper. */
    val outline: Color,
    val pri: Color,
    val onPri: Color,
    val pri2: Color,
    val hl2: Color,
    val gold: Color,
    val gold2: Color,
    val onGold: Color,
    val hl: Color,
    val onHl: Color,
    val red: Color,
    val ok: Color,
    val okBg: Color,
    val badBg: Color,
    /** REVIEW_DUE ring and icon: amber, at least 3:1 on paper. */
    val review: Color,
    /** Star lattice stroke (gold at 14% light, 8% dark). */
    val star: Color,
)

object DamasceneTokens {
    private val G9Light = DamascenePalette(
        dark = false,
        bg = Color(0xFFF5EFE3), paper = Color(0xFFFFFCF5), ink = Color(0xFF1C2830), ink2 = Color(0xFF5C6468),
        line = Color(0xFFE5DAC2), outline = Color(0xFF857559), pri = Color(0xFF0D5C63), onPri = Color(0xFFFFF8EA), pri2 = Color(0xFF083F44),
        hl2 = Color(0xFFCFE7DF), gold = Color(0xFFA87B22), gold2 = Color(0xFFE3C46B), onGold = Color(0xFF3A2A00),
        hl = Color(0xFFF3DFA6), onHl = Color(0xFF3D2C05), red = Color(0xFF9C4120), ok = Color(0xFF0A6B4E),
        okBg = Color(0xFFDCEFE5), badBg = Color(0xFFF7E1D7), review = Color(0xFFB5651D),
        star = Color(0xFFA87B22).copy(alpha = .14f),
    )
    private val G9Dark = DamascenePalette(
        dark = true,
        bg = Color(0xFF0D1A21), paper = Color(0xFF13252E), ink = Color(0xFFF2EADA), ink2 = Color(0xFFBDB6A6),
        line = Color(0xFF34413A), outline = Color(0xFF8C8471), pri = Color(0xFF4DBDB3), onPri = Color(0xFF062226), pri2 = Color(0xFF9EE3DB),
        hl2 = Color(0xFF1D4046), gold = Color(0xFFE3C46B), gold2 = Color(0xFFF4DE9A), onGold = Color(0xFF2A1F00),
        hl = Color(0xFF3D453A), onHl = Color(0xFFF4DE9A), red = Color(0xFFF09A73), ok = Color(0xFF7FDDB9),
        okBg = Color(0xFF1B3A3A), badBg = Color(0xFF332A2C), review = Color(0xFFF0A35E),
        star = Color(0xFFE3C46B).copy(alpha = .08f),
    )
    private val BacLight = G9Light.copy(pri = Color(0xFF25306E), pri2 = Color(0xFF171F4D), hl2 = Color(0xFFDADDF2))
    // Bac dark takes C's night palette as its reference (D-023): deep indigo, gold E8C872, violet line.
    private val BacDark = G9Dark.copy(
        bg = Color(0xFF0E1230), paper = Color(0xFF161B40), pri = Color(0xFF8FA0FF), onPri = Color(0xFF0B1030),
        pri2 = Color(0xFFC9D1FF), hl2 = Color(0xFF29305F), gold = Color(0xFFE8C872), line = Color(0xFF353A63), outline = Color(0xFF8C88A8),
        hl = Color(0xFF3A3A4A), okBg = Color(0xFF1A3240), badBg = Color(0xFF33263A),
        star = Color(0xFFE8C872).copy(alpha = .08f),
    )

    fun palette(dark: Boolean, stage: StudyStage?): DamascenePalette = when {
        stage == StudyStage.BAC && dark -> BacDark
        stage == StudyStage.BAC -> BacLight
        dark -> G9Dark
        else -> G9Light
    }

    /** Material roles mapped from the B tokens. Every text pair here is at least 4.5:1. */
    fun colorScheme(p: DamascenePalette): ColorScheme {
        val base = if (p.dark) darkColorScheme() else lightColorScheme()
        return if (p.dark) base.copy(
            primary = p.pri, onPrimary = p.onPri, primaryContainer = p.hl2, onPrimaryContainer = p.pri2,
            inversePrimary = p.pri2,
            secondary = p.gold, onSecondary = p.onGold, secondaryContainer = p.hl, onSecondaryContainer = p.onHl,
            tertiary = p.gold, onTertiary = p.onGold, tertiaryContainer = p.hl, onTertiaryContainer = p.onHl,
            error = p.red, onError = Color(0xFF2B0F05), errorContainer = p.badBg, onErrorContainer = Color(0xFFFFDCCD),
            background = p.bg, onBackground = p.ink, surface = p.paper, onSurface = p.ink,
            surfaceVariant = lift(p.paper, .10f), onSurfaceVariant = p.ink2, surfaceTint = p.pri,
            outline = p.outline, outlineVariant = p.line,
            surfaceContainerLowest = p.bg, surfaceContainerLow = lift(p.paper, .02f), surfaceContainer = lift(p.paper, .05f),
            surfaceContainerHigh = lift(p.paper, .08f), surfaceContainerHighest = lift(p.paper, .11f),
            surfaceBright = lift(p.paper, .14f), surfaceDim = p.bg,
        ) else base.copy(
            primary = p.pri, onPrimary = p.onPri, primaryContainer = p.hl2, onPrimaryContainer = p.pri2,
            inversePrimary = Color(0xFF9EE3DB),
            secondary = Color(0xFF7A5A14), onSecondary = p.onPri, secondaryContainer = p.hl, onSecondaryContainer = p.onHl,
            tertiary = Color(0xFF7A5A14), onTertiary = p.onPri, tertiaryContainer = p.hl, onTertiaryContainer = p.onHl,
            error = p.red, onError = p.onPri, errorContainer = p.badBg, onErrorContainer = Color(0xFF5A230F),
            background = p.bg, onBackground = p.ink, surface = p.paper, onSurface = p.ink,
            surfaceVariant = Color(0xFFEFE7D7), onSurfaceVariant = p.ink2, surfaceTint = p.pri,
            outline = p.outline, outlineVariant = p.line,
            surfaceContainerLowest = p.paper, surfaceContainerLow = Color(0xFFFBF6EC), surfaceContainer = Color(0xFFF7F1E5),
            surfaceContainerHigh = Color(0xFFF1EADC), surfaceContainerHighest = Color(0xFFEBE3D2),
            surfaceBright = p.paper, surfaceDim = Color(0xFFE6DCC8),
        )
    }

    private fun lift(c: Color, by: Float) = Color(
        red = c.red + (1f - c.red) * by, green = c.green + (1f - c.green) * by, blue = c.blue + (1f - c.blue) * by, alpha = 1f,
    )
}

val LocalDamascene = staticCompositionLocalOf { DamasceneTokens.palette(dark = false, stage = StudyStage.G9) }
