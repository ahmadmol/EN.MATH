package com.ahmadmol.enmath.core.design

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.R
import com.ahmadmol.enmath.core.model.Language
import com.ahmadmol.enmath.core.model.StudyStage

/*
 * EN.MATH · Level 03 design system for the student app.
 * Source of truth: UI_UX_DESIGNER/level_03_professional_redesign (css/tokens.css, css/app.css, js/art-char.js).
 * Every value below maps 1:1 to a prototype token; names follow the token names (--pri → pri, --acc-cont → accCont).
 * Presentation only: no data, grading or navigation behaviour lives here.
 */

/* ───────────────────────── Colour ───────────────────────── */

@Immutable
data class L3Palette(
    val dark: Boolean,
    val bac: Boolean,
    val bg: Color, val surface: Color, val surface2: Color, val surface3: Color, val scrim: Color,
    val line: Color, val line2: Color,
    val ink: Color, val ink2: Color, val ink3: Color, val inkInv: Color,
    val pri: Color, val onPri: Color, val pri2: Color, val priCont: Color, val onPriCont: Color, val priSoft: Color,
    val acc: Color, val onAcc: Color, val accCont: Color, val onAccCont: Color,
    val gold: Color, val goldCont: Color, val gem: Color, val gemCont: Color,
    val ok: Color, val okCont: Color, val onOkCont: Color,
    val bad: Color, val badCont: Color, val onBadCont: Color,
    val hint: Color, val hintCont: Color, val onHintCont: Color,
    val mathInk: Color, val grid: Color, val axis: Color, val curve: Color, val curve2: Color,
)

object L3Palettes {
    /** G9 · light · "Jade studio": warm paper, jade ink, saffron energy. */
    val G9Light = L3Palette(
        dark = false, bac = false,
        bg = Color(0xFFF6F4EE), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFEFECE4), surface3 = Color(0xFFE5E1D6), scrim = Color(0x700E1614),
        line = Color(0xFFE3DFD4), line2 = Color(0xFFCDC8BA),
        ink = Color(0xFF15201D), ink2 = Color(0xFF48554F), ink3 = Color(0xFF66726D), inkInv = Color(0xFFF6F4EE),
        pri = Color(0xFF0B7A66), onPri = Color.White, pri2 = Color(0xFF086453), priCont = Color(0xFFD3EFE6), onPriCont = Color(0xFF053A30), priSoft = Color(0xFFEAF6F1),
        acc = Color(0xFFE07F0B), onAcc = Color.White, accCont = Color(0xFFFCEAD2), onAccCont = Color(0xFF5A3200),
        gold = Color(0xFFB07C12), goldCont = Color(0xFFF6E7C3), gem = Color(0xFFC2367A), gemCont = Color(0xFFF9DFEB),
        ok = Color(0xFF157F4D), okCont = Color(0xFFDCF2E5), onOkCont = Color(0xFF08402A),
        bad = Color(0xFFC2412A), badCont = Color(0xFFFBE3DC), onBadCont = Color(0xFF5E1608),
        hint = Color(0xFF6650C8), hintCont = Color(0xFFECE7FB), onHintCont = Color(0xFF2C1F70),
        mathInk = Color(0xFF101A17), grid = Color(0xFFE9E5DA), axis = Color(0xFF8D9893), curve = Color(0xFF0B7A66), curve2 = Color(0xFFE07F0B),
    )

    /** G9 · dark · "Night lab": deep green-black, luminous jade. */
    val G9Dark = L3Palette(
        dark = true, bac = false,
        bg = Color(0xFF0C1311), surface = Color(0xFF131C19), surface2 = Color(0xFF1A2522), surface3 = Color(0xFF23302C), scrim = Color(0x99000000),
        line = Color(0xFF24312D), line2 = Color(0xFF34443F),
        ink = Color(0xFFE7EFEC), ink2 = Color(0xFFA8B6B1), ink3 = Color(0xFF8A9893), inkInv = Color(0xFF0C1311),
        pri = Color(0xFF52D1B3), onPri = Color(0xFF00382D), pri2 = Color(0xFF79DEC6), priCont = Color(0xFF0F3D34), onPriCont = Color(0xFFBDF1E3), priSoft = Color(0xFF11231F),
        acc = Color(0xFFFFB04A), onAcc = Color(0xFF3D2200), accCont = Color(0xFF3A2A12), onAccCont = Color(0xFFFFDDB0),
        gold = Color(0xFFE8C25A), goldCont = Color(0xFF3A3015), gem = Color(0xFFFF7DB4), gemCont = Color(0xFF3D1A2B),
        ok = Color(0xFF5ED394), okCont = Color(0xFF12392A), onOkCont = Color(0xFFB9F2D2),
        bad = Color(0xFFFF8C75), badCont = Color(0xFF46201A), onBadCont = Color(0xFFFFD3C9),
        hint = Color(0xFFB5A6FF), hintCont = Color(0xFF2A2452), onHintCont = Color(0xFFE2DBFF),
        mathInk = Color(0xFFF1F6F4), grid = Color(0xFF1E2A27), axis = Color(0xFF6E7D78), curve = Color(0xFF52D1B3), curve2 = Color(0xFFFFB04A),
    )

    /** Bac · light · "Ink & brass": cool paper, indigo ink, brass. */
    val BacLight = L3Palette(
        dark = false, bac = true,
        bg = Color(0xFFF3F3F7), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFEAEBF2), surface3 = Color(0xFFDFE0EA), scrim = Color(0x750C0E1E),
        line = Color(0xFFE0E1EA), line2 = Color(0xFFC8CAD8),
        ink = Color(0xFF141831), ink2 = Color(0xFF464B66), ink3 = Color(0xFF626782), inkInv = Color(0xFFF3F3F7),
        pri = Color(0xFF3443A6), onPri = Color.White, pri2 = Color(0xFF283589), priCont = Color(0xFFDFE3FA), onPriCont = Color(0xFF141E63), priSoft = Color(0xFFEEF0FC),
        acc = Color(0xFF9C6E1C), onAcc = Color.White, accCont = Color(0xFFF3E7CC), onAccCont = Color(0xFF3F2A00),
        gold = Color(0xFF9C6E1C), goldCont = Color(0xFFF3E7CC), gem = Color(0xFFB0306E), gemCont = Color(0xFFF7DEEA),
        ok = Color(0xFF157F4D), okCont = Color(0xFFDCF2E5), onOkCont = Color(0xFF08402A),
        bad = Color(0xFFBE3D2A), badCont = Color(0xFFFAE2DC), onBadCont = Color(0xFF5E1608),
        hint = Color(0xFF6650C8), hintCont = Color(0xFFECE7FB), onHintCont = Color(0xFF2C1F70),
        mathInk = Color(0xFF0F1330), grid = Color(0xFFE6E7EF), axis = Color(0xFF8A8EA5), curve = Color(0xFF3443A6), curve2 = Color(0xFFC2410C),
    )

    /** Bac · dark · "Midnight study". */
    val BacDark = L3Palette(
        dark = true, bac = true,
        bg = Color(0xFF090C18), surface = Color(0xFF111527), surface2 = Color(0xFF181D33), surface3 = Color(0xFF212740), scrim = Color(0x9E000000),
        line = Color(0xFF232A45), line2 = Color(0xFF333B5C),
        ink = Color(0xFFE6E8F6), ink2 = Color(0xFFA7ABC7), ink3 = Color(0xFF868BAA), inkInv = Color(0xFF090C18),
        pri = Color(0xFFA5AFFF), onPri = Color(0xFF131A57), pri2 = Color(0xFFC3CAFF), priCont = Color(0xFF252E6E), onPriCont = Color(0xFFDEE2FF), priSoft = Color(0xFF141936),
        acc = Color(0xFFE3B860), onAcc = Color(0xFF3A2700), accCont = Color(0xFF3A2F17), onAccCont = Color(0xFFFBE3B0),
        gold = Color(0xFFE3B860), goldCont = Color(0xFF3A2F17), gem = Color(0xFFFF86BC), gemCont = Color(0xFF3D1A2C),
        ok = Color(0xFF5ED394), okCont = Color(0xFF12392A), onOkCont = Color(0xFFB9F2D2),
        bad = Color(0xFFFF8F7A), badCont = Color(0xFF46211B), onBadCont = Color(0xFFFFD4CA),
        hint = Color(0xFFB5A6FF), hintCont = Color(0xFF2A2452), onHintCont = Color(0xFFE2DBFF),
        mathInk = Color(0xFFF0F2FB), grid = Color(0xFF1A2038), axis = Color(0xFF6B7194), curve = Color(0xFFA5AFFF), curve2 = Color(0xFFFF9F6B),
    )

    /** A student without a stage yet (entry, onboarding) sees the G9 studio palette, as in the prototype. */
    fun of(stage: StudyStage?, dark: Boolean): L3Palette = when (stage) {
        StudyStage.BAC -> if (dark) BacDark else BacLight
        else -> if (dark) G9Dark else G9Light
    }
}

val LocalL3 = staticCompositionLocalOf { L3Palettes.G9Light }

/** Level 03 tokens for the current stage and theme: `L3.c.pri`, `L3.c.accCont`… */
object L3 {
    val c: L3Palette @Composable get() = LocalL3.current

    /* spacing (4-pt grid) */
    val s0 = 2.dp; val s1 = 4.dp; val s2 = 8.dp; val s3 = 12.dp; val s4 = 16.dp; val s5 = 20.dp
    val s6 = 24.dp; val s7 = 32.dp; val s8 = 40.dp; val s9 = 56.dp
    val gutter = 20.dp

    /* shape */
    val rXs = RoundedCornerShape(8.dp)
    val rSm = RoundedCornerShape(12.dp)
    val rMd = RoundedCornerShape(16.dp)
    val rLg = RoundedCornerShape(24.dp)
    val rXl = RoundedCornerShape(32.dp)
    val rFull = RoundedCornerShape(50)

    /* touch */
    val hit = 48.dp
    val hitPri = 56.dp

    /* motion (ms) — the prototype's --d-* and --e-* */
    const val dXs = 90; const val dSm = 160; const val dMd = 240; const val dLg = 320; const val dXl = 480; const val dReward = 900
}

/** Material roles from the Level 03 palette, so every existing Material component follows the design. */
fun l3ColorScheme(p: L3Palette): ColorScheme =
    if (p.dark) darkColorScheme(
        primary = p.pri, onPrimary = p.onPri, primaryContainer = p.priCont, onPrimaryContainer = p.onPriCont, inversePrimary = p.pri2,
        secondary = p.acc, onSecondary = p.onAcc, secondaryContainer = p.accCont, onSecondaryContainer = p.onAccCont,
        tertiary = p.hint, onTertiary = p.inkInv, tertiaryContainer = p.hintCont, onTertiaryContainer = p.onHintCont,
        error = p.bad, onError = p.inkInv, errorContainer = p.badCont, onErrorContainer = p.onBadCont,
        background = p.bg, onBackground = p.ink, surface = p.surface, onSurface = p.ink,
        surfaceVariant = p.surface2, onSurfaceVariant = p.ink2, surfaceTint = p.pri,
        inverseSurface = p.ink, inverseOnSurface = p.bg, outline = p.line2, outlineVariant = p.line, scrim = p.scrim,
        surfaceBright = p.surface3, surfaceDim = p.bg,
        surfaceContainerLowest = p.bg, surfaceContainerLow = p.surface, surfaceContainer = p.surface,
        surfaceContainerHigh = p.surface2, surfaceContainerHighest = p.surface3,
    ) else lightColorScheme(
        primary = p.pri, onPrimary = p.onPri, primaryContainer = p.priCont, onPrimaryContainer = p.onPriCont, inversePrimary = p.pri2,
        secondary = p.acc, onSecondary = p.onAcc, secondaryContainer = p.accCont, onSecondaryContainer = p.onAccCont,
        tertiary = p.hint, onTertiary = Color.White, tertiaryContainer = p.hintCont, onTertiaryContainer = p.onHintCont,
        error = p.bad, onError = Color.White, errorContainer = p.badCont, onErrorContainer = p.onBadCont,
        background = p.bg, onBackground = p.ink, surface = p.surface, onSurface = p.ink,
        surfaceVariant = p.surface2, onSurfaceVariant = p.ink2, surfaceTint = p.pri,
        inverseSurface = p.ink, inverseOnSurface = p.bg, outline = p.line2, outlineVariant = p.line, scrim = p.scrim,
        surfaceBright = p.surface, surfaceDim = p.surface3,
        surfaceContainerLowest = p.surface, surfaceContainerLow = p.priSoft, surfaceContainer = p.surface2,
        surfaceContainerHigh = p.surface2, surfaceContainerHighest = p.surface3,
    )

/* ───────────────────────── Type ───────────────────────── */

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
object L3Fonts {
    /** Readex Pro (variable): display and titles. */
    val display = FontFamily(
        Font(R.font.readex_pro, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
        Font(R.font.readex_pro, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
        Font(R.font.readex_pro, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
        Font(R.font.readex_pro, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    )

    /** IBM Plex Sans Arabic: body text, labels, buttons. */
    val body = FontFamily(
        Font(R.font.ibm_plex_arabic, FontWeight.Normal),
        Font(R.font.ibm_plex_arabic_medium, FontWeight.Medium),
        Font(R.font.ibm_plex_arabic_semibold, FontWeight.SemiBold),
        Font(R.font.ibm_plex_arabic_bold, FontWeight.Bold),
    )

    /** Inter (variable): English text and Latin numerals. */
    val latin = FontFamily(
        Font(R.font.inter, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
        Font(R.font.inter, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
        Font(R.font.inter, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
        Font(R.font.inter, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    )

    /** STIX Two Math: mathematics. */
    val math = FontFamily(Font(R.font.stix_two_math, FontWeight.Normal))
}

/** The prototype type scale (--t-*), mapped onto the Material roles the screens already use. */
fun l3Typography(language: Language): androidx.compose.material3.Typography {
    val display = if (language == Language.Arabic) L3Fonts.display else L3Fonts.latin
    val body = if (language == Language.Arabic) L3Fonts.body else L3Fonts.latin
    fun t(f: FontFamily, size: Int, lh: Float, w: FontWeight) = TextStyle(fontFamily = f, fontSize = size.sp, lineHeight = (size * lh).sp, fontWeight = w)
    return androidx.compose.material3.Typography(
        displayLarge = t(display, 40, 1.1f, FontWeight.SemiBold),   // --t-hero
        displayMedium = t(display, 36, 1.15f, FontWeight.SemiBold),
        displaySmall = t(display, 32, 1.2f, FontWeight.SemiBold),   // --t-display
        headlineLarge = t(display, 28, 1.25f, FontWeight.SemiBold),
        headlineMedium = t(display, 24, 1.3f, FontWeight.SemiBold), // --t-h1
        headlineSmall = t(display, 22, 1.3f, FontWeight.SemiBold),
        titleLarge = t(display, 20, 1.35f, FontWeight.SemiBold),    // --t-h2
        titleMedium = t(display, 17, 1.4f, FontWeight.SemiBold),    // --t-h3
        titleSmall = t(body, 15, 1.35f, FontWeight.SemiBold),
        bodyLarge = t(body, 16, 1.6f, FontWeight.Normal),           // --t-body
        bodyMedium = t(body, 14, 1.55f, FontWeight.Normal),         // --t-body-s
        bodySmall = t(body, 12, 1.4f, FontWeight.Normal),
        labelLarge = t(body, 15, 1.3f, FontWeight.SemiBold),        // --t-label
        labelMedium = t(body, 13, 1.3f, FontWeight.Medium),         // --t-label-s
        labelSmall = t(body, 12, 1.3f, FontWeight.Medium),          // --t-micro (the floor)
    )
}

val L3MathStyle: TextStyle get() = TextStyle(fontFamily = L3Fonts.math, fontSize = 26.sp, lineHeight = 34.sp)

/* ───────────────────────── Shapes ───────────────────────── */

/** The octagonal "tile" of the prototype (stations, medals, the mark): corners cut by [cut] of the short side. */
class OctagonShape(private val cut: Float = 0.28f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val c = minOf(size.width, size.height) * cut
        val r = c * 0.35f
        val p = Path().apply {
            moveTo(c, 0f)
            lineTo(size.width - c, 0f)
            quadraticTo(size.width - c + r, 0f, size.width - c + r * 1.2f, r * 0.6f)
            lineTo(size.width - r * 0.6f, c - r * 1.2f)
            quadraticTo(size.width, c - r, size.width, c)
            lineTo(size.width, size.height - c)
            quadraticTo(size.width, size.height - c + r, size.width - r * 0.6f, size.height - c + r * 1.2f)
            lineTo(size.width - c + r * 1.2f, size.height - r * 0.6f)
            quadraticTo(size.width - c + r, size.height, size.width - c, size.height)
            lineTo(c, size.height)
            quadraticTo(c - r, size.height, c - r * 1.2f, size.height - r * 0.6f)
            lineTo(r * 0.6f, size.height - c + r * 1.2f)
            quadraticTo(0f, size.height - c + r, 0f, size.height - c)
            lineTo(0f, c)
            quadraticTo(0f, c - r, r * 0.6f, c - r * 1.2f)
            lineTo(c - r * 1.2f, r * 0.6f)
            quadraticTo(c - r, 0f, c, 0f)
            close()
        }
        return Outline.Generic(p)
    }
}

/* ───────────────────────── Depth ───────────────────────── */

/** --e1 / --e2 / --e3 plus the premium top highlight (--hl) for raised surfaces. */
fun Modifier.l3Elevation(level: Int, shape: Shape, palette: L3Palette): Modifier = when (level) {
    0 -> this
    1 -> this.shadow(if (palette.dark) 0.dp else 2.dp, shape, ambientColor = Color(0x14101420), spotColor = Color(0x1A101420))
    2 -> this.shadow(if (palette.dark) 10.dp else 12.dp, shape, ambientColor = Color(0x1F101420), spotColor = if (palette.dark) Color(0x99000000) else Color(0x33101420))
    else -> this.shadow(24.dp, shape, ambientColor = Color(0x29101420), spotColor = if (palette.dark) Color(0xB3000000) else Color(0x47101420))
}

/** The 1-px inner top highlight the prototype puts on raised cards and buttons. */
fun Modifier.l3TopHighlight(alpha: Float = 0.55f): Modifier = drawBehind {
    drawRect(
        Brush.verticalGradient(0f to Color.White.copy(alpha = alpha * 0.22f), 0.45f to Color.Transparent),
        size = Size(size.width, size.height),
    )
}

/* ───────────────────────── Components ───────────────────────── */

/** Pressed-state physics shared by tappable Level 03 surfaces: scale .97 with a soft spring. */
@Composable
fun Modifier.l3Press(interaction: MutableInteractionSource): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val reduce = LocalReducedMotion.current
    val s by animateFloatAsState(
        if (pressed && !reduce) 0.97f else 1f,
        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "press",
    )
    return this.graphicsLayer { scaleX = s; scaleY = s }
}

enum class L3ButtonKind { Primary, Tonal, Quiet, Accent }

/** The Level 03 button: 56-dp, r16, raised primary with a top sheen and a tinted shadow; press = spring scale. */
@Composable
fun L3Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: L3ButtonKind = L3ButtonKind.Primary,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val p = L3.c
    val interaction = remember { MutableInteractionSource() }
    val shape = L3.rMd
    val (bg, fg) = when (kind) {
        L3ButtonKind.Primary -> p.pri to p.onPri
        L3ButtonKind.Accent -> p.acc to p.onAcc
        L3ButtonKind.Tonal -> p.priCont to p.onPriCont
        L3ButtonKind.Quiet -> Color.Transparent to p.pri
    }
    val alpha = if (enabled) 1f else 0.42f
    val raised = kind == L3ButtonKind.Primary || kind == L3ButtonKind.Accent
    Box(
        modifier
            .heightIn(min = L3.hitPri)
            .l3Press(interaction)
            .graphicsLayer { this.alpha = alpha }
            .then(
                if (raised && enabled) Modifier.shadow(
                    if (p.dark) 6.dp else 10.dp, shape,
                    ambientColor = bg.copy(alpha = 0.35f), spotColor = bg.copy(alpha = if (p.dark) 0.5f else 0.55f),
                ) else Modifier
            )
            .clip(shape)
            .background(
                if (raised) Brush.verticalGradient(listOf(lerpColor(bg, Color.White, 0.10f), bg, lerpColor(bg, Color.Black, 0.06f)))
                else Brush.verticalGradient(listOf(bg, bg))
            )
            .then(if (kind == L3ButtonKind.Quiet) Modifier.border(1.5.dp, p.line2, shape) else Modifier)
            .then(if (raised) Modifier.l3TopHighlight() else Modifier)
            .clickable(interaction, indication = androidx.compose.material3.ripple(color = fg), enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = L3.s5, vertical = L3.s3),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge.copy(color = fg, textAlign = TextAlign.Center)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(L3.s2)) {
                    leading?.invoke()
                    Text(text)
                    trailing?.invoke()
                }
            }
        }
    }
}

/** The Level 03 card: surface, r16, 1-px line in light, e1 depth (e2 when [raised]); tappable cards press. */
@Composable
fun L3Card(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    raised: Boolean = false,
    tint: Color? = null,
    shape: Shape = L3.rMd,
    padding: PaddingValues = PaddingValues(L3.s4),
    content: @Composable BoxScope.() -> Unit,
) {
    val p = L3.c
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .then(if (onClick != null) Modifier.l3Press(interaction) else Modifier)
            .l3Elevation(if (raised) 2 else 1, shape, p)
            .clip(shape)
            .background(tint ?: p.surface)
            .border(BorderStroke(1.dp, if (p.dark) p.line else p.line.copy(alpha = 0.9f)), shape)
            .then(if (onClick != null) Modifier.clickable(interaction, indication = androidx.compose.material3.ripple(), role = Role.Button, onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

enum class L3Tone { Neutral, Primary, Accent, Ok, Bad, Hint, Gold, Gem }

@Composable
fun l3ToneColors(tone: L3Tone): Pair<Color, Color> {
    val p = L3.c
    return when (tone) {
        L3Tone.Neutral -> p.surface2 to p.ink2
        L3Tone.Primary -> p.priCont to p.onPriCont
        L3Tone.Accent -> p.accCont to p.onAccCont
        L3Tone.Ok -> p.okCont to p.onOkCont
        L3Tone.Bad -> p.badCont to p.onBadCont
        L3Tone.Hint -> p.hintCont to p.onHintCont
        L3Tone.Gold -> p.goldCont to p.gold
        L3Tone.Gem -> p.gemCont to p.gem
    }
}

/** Tag / chip: r8, label-s, tonal container. */
@Composable
fun L3Tag(text: String, tone: L3Tone = L3Tone.Neutral, modifier: Modifier = Modifier, leading: (@Composable () -> Unit)? = null) {
    val (bg, fg) = l3ToneColors(tone)
    Row(
        modifier.clip(L3.rXs).background(bg).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            leading?.invoke()
            Text(text, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
        }
    }
}

/** A thin rounded progress track (the path, lessons, games). */
@Composable
fun L3Progress(value: Float, modifier: Modifier = Modifier, color: Color = L3.c.pri, track: Color = L3.c.surface3, height: Dp = 8.dp) {
    val v by animateFloatAsState(value.coerceIn(0f, 1f), tween(L3.dLg, easing = FastOutSlowInEasing), label = "progress")
    Box(modifier.height(height).clip(L3.rFull).background(track)) {
        Box(
            Modifier.fillMaxWidth(v).height(height).clip(L3.rFull)
                .background(Brush.verticalGradient(listOf(lerpColor(color, Color.White, 0.18f), color)))
        )
    }
}

/** The octagonal clay tile used for stations, medals and the mark: base, lit top face and a soft specular. */
@Composable
fun L3Tile(
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    lifted: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val shape = remember { OctagonShape() }
    val depth = size * 0.08f
    Box(modifier.size(size + depth), contentAlignment = Alignment.TopCenter) {
        // base (the tile's side)
        Box(
            Modifier.size(size).graphicsLayer { translationY = depth.toPx() }
                .then(if (lifted) Modifier.shadow(size * 0.12f, shape, spotColor = color.copy(alpha = 0.45f), ambientColor = color.copy(alpha = 0.25f)) else Modifier)
                .clip(shape).background(lerpColor(color, Color.Black, 0.22f))
        )
        // top face
        Box(
            Modifier.size(size).clip(shape)
                .background(Brush.linearGradient(listOf(lerpColor(color, Color.White, 0.22f), color, lerpColor(color, Color.Black, 0.06f)), start = Offset.Zero, end = Offset.Infinite))
                .drawBehind {
                    // specular
                    drawCircle(Color.White.copy(alpha = 0.28f), radius = this.size.minDimension * 0.22f, center = Offset(this.size.width * 0.32f, this.size.height * 0.26f))
                },
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

fun lerpColor(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t,
)

/* ───────────────────────── Characters ───────────────────────── */

/** The four Level 03 characters (rendered 3D stills, 720 px, transparent). */
enum class L3Kind(val key: String) { G9F("g9f"), G9M("g9m"), BacM("bacm"), BacF("bacf") }

/** The 12 states + idle of the prototype. */
enum class L3Mood { Idle, Welcome, Study, Think, Focus, Cheer, Correct, Wrong, Retry, Success, Celebrate, Achieve, Rest }

object L3Characters {
    fun nameAr(kind: L3Kind) = when (kind) { L3Kind.G9F -> "لين"; L3Kind.G9M -> "يزن"; L3Kind.BacM -> "كريم"; L3Kind.BacF -> "سلمى" }
    fun nameEn(kind: L3Kind) = when (kind) { L3Kind.G9F -> "Leen"; L3Kind.G9M -> "Yazan"; L3Kind.BacM -> "Karim"; L3Kind.BacF -> "Salma" }

    /** Saved companion ids keep working: each maps to the stage's girl or boy. */
    fun isGirl(savedId: String?) = savedId == "lama" || savedId == "sara"
    fun kindFor(savedId: String?, stage: StudyStage?): L3Kind {
        val girl = savedId == null || isGirl(savedId)
        return if (stage == StudyStage.BAC) (if (girl) L3Kind.BacF else L3Kind.BacM) else (if (girl) L3Kind.G9F else L3Kind.G9M)
    }

    @DrawableRes
    fun drawable(kind: L3Kind, mood: L3Mood): Int = when (kind) {
        L3Kind.G9F -> when (mood) {
            L3Mood.Idle -> R.drawable.l3_char_g9f_idle; L3Mood.Welcome -> R.drawable.l3_char_g9f_welcome; L3Mood.Study -> R.drawable.l3_char_g9f_study
            L3Mood.Think -> R.drawable.l3_char_g9f_think; L3Mood.Focus -> R.drawable.l3_char_g9f_focus; L3Mood.Cheer -> R.drawable.l3_char_g9f_cheer
            L3Mood.Correct -> R.drawable.l3_char_g9f_correct; L3Mood.Wrong -> R.drawable.l3_char_g9f_wrong; L3Mood.Retry -> R.drawable.l3_char_g9f_retry
            L3Mood.Success -> R.drawable.l3_char_g9f_success; L3Mood.Celebrate -> R.drawable.l3_char_g9f_celebrate; L3Mood.Achieve -> R.drawable.l3_char_g9f_achieve
            L3Mood.Rest -> R.drawable.l3_char_g9f_rest
        }
        L3Kind.G9M -> when (mood) {
            L3Mood.Idle -> R.drawable.l3_char_g9m_idle; L3Mood.Welcome -> R.drawable.l3_char_g9m_welcome; L3Mood.Study -> R.drawable.l3_char_g9m_study
            L3Mood.Think -> R.drawable.l3_char_g9m_think; L3Mood.Focus -> R.drawable.l3_char_g9m_focus; L3Mood.Cheer -> R.drawable.l3_char_g9m_cheer
            L3Mood.Correct -> R.drawable.l3_char_g9m_correct; L3Mood.Wrong -> R.drawable.l3_char_g9m_wrong; L3Mood.Retry -> R.drawable.l3_char_g9m_retry
            L3Mood.Success -> R.drawable.l3_char_g9m_success; L3Mood.Celebrate -> R.drawable.l3_char_g9m_celebrate; L3Mood.Achieve -> R.drawable.l3_char_g9m_achieve
            L3Mood.Rest -> R.drawable.l3_char_g9m_rest
        }
        L3Kind.BacM -> when (mood) {
            L3Mood.Idle -> R.drawable.l3_char_bacm_idle; L3Mood.Welcome -> R.drawable.l3_char_bacm_welcome; L3Mood.Study -> R.drawable.l3_char_bacm_study
            L3Mood.Think -> R.drawable.l3_char_bacm_think; L3Mood.Focus -> R.drawable.l3_char_bacm_focus; L3Mood.Cheer -> R.drawable.l3_char_bacm_cheer
            L3Mood.Correct -> R.drawable.l3_char_bacm_correct; L3Mood.Wrong -> R.drawable.l3_char_bacm_wrong; L3Mood.Retry -> R.drawable.l3_char_bacm_retry
            L3Mood.Success -> R.drawable.l3_char_bacm_success; L3Mood.Celebrate -> R.drawable.l3_char_bacm_celebrate; L3Mood.Achieve -> R.drawable.l3_char_bacm_achieve
            L3Mood.Rest -> R.drawable.l3_char_bacm_rest
        }
        L3Kind.BacF -> when (mood) {
            L3Mood.Idle -> R.drawable.l3_char_bacf_idle; L3Mood.Welcome -> R.drawable.l3_char_bacf_welcome; L3Mood.Study -> R.drawable.l3_char_bacf_study
            L3Mood.Think -> R.drawable.l3_char_bacf_think; L3Mood.Focus -> R.drawable.l3_char_bacf_focus; L3Mood.Cheer -> R.drawable.l3_char_bacf_cheer
            L3Mood.Correct -> R.drawable.l3_char_bacf_correct; L3Mood.Wrong -> R.drawable.l3_char_bacf_wrong; L3Mood.Retry -> R.drawable.l3_char_bacf_retry
            L3Mood.Success -> R.drawable.l3_char_bacf_success; L3Mood.Celebrate -> R.drawable.l3_char_bacf_celebrate; L3Mood.Achieve -> R.drawable.l3_char_bacf_achieve
            L3Mood.Rest -> R.drawable.l3_char_bacf_rest
        }
    }
}

/**
 * A Level 03 character. [bust] crops to head and shoulders (avatars, small slots).
 * Motion follows the prototype: idle breathing; a one-shot pop / rise / shake / jump for event moods;
 * BAC is calmer (slower, no jump loop). Reduced motion shows the still image.
 */
@Composable
fun L3Character(
    kind: L3Kind,
    mood: L3Mood = L3Mood.Idle,
    size: Dp = 120.dp,
    modifier: Modifier = Modifier,
    bust: Boolean = false,
    animate: Boolean = true,
    contentDescription: String? = null,
) {
    // Leen and Yazan: the approved poses with the site's motion (L3G9Character.kt). BAC continues below unchanged.
    if (isG9(kind)) { L3G9Character(kind, mood, size, modifier, bust, animate, contentDescription); return }
    val reduce = LocalReducedMotion.current
    val calm = kind == L3Kind.BacM || kind == L3Kind.BacF
    val live = animate && !reduce
    val event = remember(kind, mood) { Animatable(if (live && mood in eventMoods) 0f else 1f) }
    LaunchedEffect(kind, mood, live) {
        if (live && mood in eventMoods) event.animateTo(1f, tween(if (mood == L3Mood.Wrong) 560 else 640, easing = LinearEasing))
        else event.snapTo(1f)
    }
    val loop = if (live) rememberInfiniteTransition(label = "character") else null
    val breathe = loop?.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(if (calm || mood == L3Mood.Rest) 3000 else 2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe",
    )
    val jump = if (live && mood == L3Mood.Celebrate && !calm) loop?.animateFloat(
        0f, 1f, infiniteRepeatable(keyframes { durationMillis = 1300; 0f at 0; 1f at 390; 0f at 715; 0.25f at 910; 0f at 1300 }), label = "jump",
    ) else null
    val tilt = if (live && mood == L3Mood.Think) loop?.animateFloat(
        0f, 1f, infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "tilt",
    ) else null
    val desc = contentDescription
    Box(
        modifier.size(size)
            // A bust is framed in its own tinted circle so it never spills over neighbouring text.
            .then(if (bust) Modifier.clip(androidx.compose.foundation.shape.CircleShape).background(LocalL3.current.priSoft) else Modifier)
            .then(if (desc != null) Modifier.semantics { this.contentDescription = desc } else Modifier),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Image(
            painter = painterResource(L3Characters.drawable(kind, mood)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = (if (bust) Modifier.requiredSize(size * 1.34f).graphicsLayer { translationY = (size * 0.24f).toPx() } else Modifier.fillMaxSize())
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0.92f)
                    val b = breathe?.value ?: 0f
                    var sx = 1f + 0.012f * b
                    var sy = 1f - 0.006f * b
                    var ty = -0.01f * b * size.toPx()
                    var tx = 0f
                    var rot = 0f
                    var a = 1f
                    val e = event.value
                    when (mood) {
                        L3Mood.Correct, L3Mood.Cheer, L3Mood.Success, L3Mood.Achieve -> {
                            // ch3-pop: .86 → 1.04 → 1
                            val s = if (e < 0.6f) 0.86f + (1.04f - 0.86f) * (e / 0.6f) else 1.04f - 0.04f * ((e - 0.6f) / 0.4f)
                            sx *= s; sy *= s; ty += (1f - e) * 0.04f * size.toPx()
                        }
                        L3Mood.Welcome -> { ty += (1f - easeOut(e)) * 0.10f * size.toPx(); a = e.coerceIn(0f, 1f) }
                        L3Mood.Wrong -> {
                            val k = kotlin.math.sin(e * kotlin.math.PI.toFloat() * 3f) * (1f - e)
                            tx = -0.03f * k * size.toPx(); rot = -2f * k
                        }
                        else -> Unit
                    }
                    jump?.value?.let { j -> ty -= 0.06f * j * size.toPx(); sx *= 1f + 0.02f * j; sy *= 1f - 0.02f * j }
                    tilt?.value?.let { t -> rot += -1.6f * t }
                    scaleX = sx; scaleY = sy; translationY = ty; translationX = tx; rotationZ = rot; alpha = a
                },
        )
    }
}

private val eventMoods = setOf(L3Mood.Correct, L3Mood.Cheer, L3Mood.Success, L3Mood.Achieve, L3Mood.Welcome, L3Mood.Wrong)
private fun easeOut(t: Float) = 1f - (1f - t) * (1f - t) * (1f - t)
